package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.core.ConnectivityObserver
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val AI_TAG = "LearnDeanAI"

data class PracticeQuestion(
    val number: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class GeneratedFlashcardItem(
    val question: String,
    val answer: String
)

enum class ClassroomLessonStage(
    val stepNumber: Int,
    val title: String,
    val instruction: String
) {
    INTRODUCTION(
        1,
        "Lesson Introduction & Subtopic",
        "Introduce the subject, topic, clear subtopic focus, learning objectives, and prerequisite concepts on the chalkboard."
    ),
    EXPLANATION(
        2,
        "Core Explanation & Worked Examples",
        "Teach the core principles step-by-step with clear definitions, mathematical expressions/formulas, Nigerian real-world examples (using ₦ where financial), and 2 worked examples."
    ),
    GUIDED_LEARNING(
        3,
        "Guided Practice & Check",
        "Guide the learner through 2 interactive check-for-understanding problems with step-by-step solutions and common exam pitfalls to avoid."
    ),
    ASSIGNMENT_SUMMARY(
        4,
        "Assignment & Lesson Summary",
        "Give a focused take-home practice assignment (3 short tasks) followed by a concise lesson summary wrapping up everything learned today."
    )
}

class LearnDeanAiRepository(
    private val connectivityObserver: ConnectivityObserver
) {
    private val textTeacherModel by lazy {
        Firebase.ai.generativeModel(modelName = "gemini-3.8-flash")
    }

    private val practiceModel by lazy {
        val questionSchema = Schema.obj(
            properties = mapOf(
                "question" to Schema.string("Question stem"),
                "options" to Schema.array(Schema.string(), "Exactly 4 answer choices A, B, C, D"),
                "correctIndex" to Schema.integer("Zero-based index (0..3) of the correct option"),
                "explanation" to Schema.string("Clear explanation of why the correct option is right")
            )
        )
        val rootSchema = Schema.obj(
            properties = mapOf(
                "questions" to Schema.array(questionSchema, "Generated practice questions")
            )
        )
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = rootSchema
            }
        )
    }

    private val flashcardModel by lazy {
        val cardSchema = Schema.obj(
            properties = mapOf(
                "question" to Schema.string("Active-recall prompt or question"),
                "answer" to Schema.string("Concise, accurate answer")
            )
        )
        val rootSchema = Schema.obj(
            properties = mapOf(
                "cards" to Schema.array(cardSchema, "List of flashcards")
            )
        )
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = rootSchema
            }
        )
    }

    private fun requireOnline() {
        if (!connectivityObserver.isCurrentlyOnline()) {
            throw IllegalStateException(
                "You are currently offline. Connect to the internet to run AI lessons, AI Practice generation, or AI summaries. Your previously saved lessons and notes remain available offline."
            )
        }
    }

    fun streamClassroomStage(
        subject: String,
        topic: String,
        subtopic: String,
        examOrLevel: String,
        stage: ClassroomLessonStage,
        priorBoardContent: String,
        learnerQuestion: String? = null
    ): Flow<String> = flow {
        requireOnline()
        val prompt = buildString {
            appendLine("You are Teacher Dean, an experienced, encouraging Nigerian classroom teacher.")
            appendLine("Target level/exam: $examOrLevel")
            appendLine("Subject: $subject")
            appendLine("Topic: $topic")
            if (subtopic.isNotBlank()) appendLine("Subtopic: $subtopic")
            appendLine()
            if (!learnerQuestion.isNullOrBlank()) {
                appendLine("The learner raised their hand and asked: \"$learnerQuestion\"")
                appendLine("Respond directly on the chalkboard, clarify with a clear example, and keep them engaged in the lesson.")
            } else {
                appendLine("Current Teaching Stage (${stage.stepNumber}/4): ${stage.title}")
                appendLine("Teaching Task: ${stage.instruction}")
                appendLine("Rules:")
                appendLine("- Write cleanly as chalkboard notes using plain text headings ([OBJECTIVES], [KEY CONCEPT], [DIAGRAM], [EXAMPLE 1], [EXAMPLE 2], [GUIDED CHECK], [EXAM PITFALLS], [SUMMARY], [ASSIGNMENT]), bullet points, and clear Unicode math symbols (², ³, √, ×, ÷, π, Δ, →) and ₦ for Naira.")
                appendLine("- When explaining processes, circuits, geometry, or cycles, include a tidy ASCII schematic inside a [DIAGRAM] block.")
                appendLine("- Do NOT skip teaching and jump straight to a summary unless this is Stage 4.")
                appendLine("- Keep tone warm, authoritative, age-appropriate for $examOrLevel.")
                if (priorBoardContent.isNotBlank()) {
                    appendLine("Previous chalkboard context (do not repeat verbatim, build smoothly upon it):")
                    appendLine(priorBoardContent.takeLast(1600))
                }
            }
        }

        val accumulated = StringBuilder()
        withTimeout(60_000L) {
            textTeacherModel.generateContentStream(prompt).collect { chunk ->
                val text = chunk.text.orEmpty()
                if (text.isNotEmpty()) {
                    accumulated.append(text)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException("AI Classroom returned an empty response. Please try again.")
        }
    }

    suspend fun generatePracticeQuestions(
        examType: String,
        schoolLevel: String,
        subject: String,
        topic: String,
        difficulty: String,
        questionCount: Int
    ): Result<List<PracticeQuestion>> {
        return try {
            requireOnline()
            val clampedCount = questionCount.coerceIn(1, 60)
            // Generate in chunks of up to 20 to stay reliable & fast under 60s timeout
            val allQuestions = mutableListOf<PracticeQuestion>()
            var remaining = clampedCount
            var batchIndex = 1
            while (remaining > 0) {
                val batchSize = remaining.coerceAtMost(20)
                val prompt = """
                    Generate $batchSize original multiple-choice practice questions (batch $batchIndex) tailored to:
                    - Examination / Standard: $examType
                    - School Level: $schoolLevel
                    - Subject: $subject
                    - Topic: $topic
                    - Difficulty: $difficulty
                    Requirements:
                    - Generate fresh original questions directly from the curriculum objectives (do NOT copy from a fixed past-question bank).
                    - Each question MUST have 4 distinct options and 1 accurate correctIndex (0 to 3).
                    - Include a clear, concise educational explanation for each question.
                    - Use Nigerian context and ₦ where financial calculations apply.
                """.trimIndent()

                val response = withTimeout(60_000L) {
                    practiceModel.generateContent(prompt)
                }
                val jsonText = response.text ?: throw IllegalStateException("AI Practice returned empty output.")
                val root = JSONObject(jsonText)
                val arr = root.getJSONArray("questions")
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val optsJson = obj.getJSONArray("options")
                    val opts = (0 until optsJson.length()).map { optsJson.getString(it) }
                    if (opts.size >= 2) {
                        val correctIdx = obj.optInt("correctIndex", 0).coerceIn(0, opts.lastIndex)
                        allQuestions.add(
                            PracticeQuestion(
                                number = allQuestions.size + 1,
                                question = obj.getString("question"),
                                options = opts,
                                correctIndex = correctIdx,
                                explanation = obj.optString("explanation", "Review the topic principles to verify this answer.")
                            )
                        )
                    }
                }
                remaining -= batchSize
                batchIndex++
            }
            if (allQuestions.isEmpty()) {
                Result.failure(IllegalStateException("No practice questions could be generated."))
            } else {
                Result.success(allQuestions)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Practice generation timed out", e)
            Result.failure(IllegalStateException("Practice generation timed out after 60 seconds. Try fewer questions or retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Practice generation failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateFlashcards(
        examOrLevel: String,
        subject: String,
        topic: String,
        count: Int = 8
    ): Result<List<GeneratedFlashcardItem>> {
        return try {
            requireOnline()
            val clamped = count.coerceIn(3, 20)
            val prompt = """
                Create $clamped high-yield active-recall flashcards for a Nigerian student studying:
                Level/Exam: $examOrLevel
                Subject: $subject
                Topic: $topic
                Keep each question crisp and focused on one concept, formula, or definition; keep each answer accurate and memorable.
            """.trimIndent()
            val response = withTimeout(60_000L) {
                flashcardModel.generateContent(prompt)
            }
            val jsonText = response.text ?: throw IllegalStateException("AI returned empty flashcard output.")
            val arr = JSONObject(jsonText).getJSONArray("cards")
            val items = (0 until arr.length()).map { idx ->
                val item = arr.getJSONObject(idx)
                GeneratedFlashcardItem(
                    question = item.getString("question"),
                    answer = item.getString("answer")
                )
            }
            Result.success(items)
        } catch (e: TimeoutCancellationException) {
            Result.failure(IllegalStateException("Flashcard generation timed out. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Flashcard generation failed", e)
            Result.failure(e)
        }
    }

    suspend fun summarizeNote(
        fileName: String,
        subject: String,
        examOrLevel: String,
        extractedText: String?,
        bitmap: Bitmap?
    ): Result<String> {
        return try {
            requireOnline()
            val response = withTimeout(60_000L) {
                if (bitmap != null) {
                    textTeacherModel.generateContent(
                        content {
                            image(bitmap)
                            text(
                                "Summarize these handwritten or photographed study notes ($fileName) for $subject ($examOrLevel). " +
                                    "Extract key definitions, formulas, and 3 quick revision questions."
                            )
                        }
                    )
                } else {
                    val snippet = extractedText?.take(15000).orEmpty()
                    val prompt = if (snippet.isNotBlank()) {
                        "Summarize the following study notes ($fileName) for $subject ($examOrLevel) into structured key points, formulas, and 3 revision prompts:\n\n$snippet"
                    } else {
                        "Provide a structured study checklist and revision guide for the uploaded document '$fileName' under $subject ($examOrLevel)."
                    }
                    textTeacherModel.generateContent(prompt)
                }
            }
            val summary = response.text?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Summary generation returned empty text.")
            Result.success(summary)
        } catch (e: TimeoutCancellationException) {
            Result.failure(IllegalStateException("Note analysis timed out. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Note summarization failed", e)
            Result.failure(e)
        }
    }

    suspend fun generatePracticeQuestionsFromNote(
        fileName: String,
        subject: String,
        examOrLevel: String,
        noteSourceText: String,
        questionCount: Int = 8
    ): Result<List<PracticeQuestion>> {
        return try {
            requireOnline()
            val clampedCount = questionCount.coerceIn(3, 20)
            val contextExcerpt = noteSourceText.take(12000).ifBlank {
                "Student study note titled '$fileName' under $subject ($examOrLevel)."
            }
            val prompt = """
                Generate $clampedCount original multiple-choice practice questions directly grounded in this student's uploaded study note:
                Note File: $fileName
                Subject: $subject
                Level / Exam: $examOrLevel
                
                Note Content / Summary:
                $contextExcerpt
                
                Requirements:
                - Every question must test key concepts, formulas, definitions, or reasoning from the note.
                - Each question MUST have 4 distinct options and 1 accurate correctIndex (0 to 3).
                - Include a clear educational explanation citing the concept.
            """.trimIndent()

            val response = withTimeout(60_000L) {
                practiceModel.generateContent(prompt)
            }
            val jsonText = response.text ?: throw IllegalStateException("AI Practice returned empty output.")
            val arr = JSONObject(jsonText).getJSONArray("questions")
            val questions = mutableListOf<PracticeQuestion>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val optsJson = obj.getJSONArray("options")
                val opts = (0 until optsJson.length()).map { optsJson.getString(it) }
                if (opts.size >= 2) {
                    questions.add(
                        PracticeQuestion(
                            number = questions.size + 1,
                            question = obj.getString("question"),
                            options = opts,
                            correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, opts.lastIndex),
                            explanation = obj.optString("explanation", "Review your uploaded note summary for details.")
                        )
                    )
                }
            }
            if (questions.isEmpty()) {
                Result.failure(IllegalStateException("Could not generate practice questions from this note."))
            } else {
                Result.success(questions)
            }
        } catch (e: TimeoutCancellationException) {
            Result.failure(IllegalStateException("Practice generation timed out. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Note practice generation failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateFlashcardsFromNote(
        fileName: String,
        subject: String,
        examOrLevel: String,
        noteSourceText: String,
        count: Int = 6
    ): Result<List<GeneratedFlashcardItem>> {
        return try {
            requireOnline()
            val clamped = count.coerceIn(3, 15)
            val contextExcerpt = noteSourceText.take(12000).ifBlank {
                "Student study note titled '$fileName' under $subject ($examOrLevel)."
            }
            val prompt = """
                Create $clamped high-yield active-recall flashcards based on this student's uploaded note:
                Note File: $fileName
                Subject: $subject
                Level / Exam: $examOrLevel
                
                Note Content / Summary:
                $contextExcerpt
            """.trimIndent()
            val response = withTimeout(60_000L) {
                flashcardModel.generateContent(prompt)
            }
            val jsonText = response.text ?: throw IllegalStateException("AI returned empty flashcard output.")
            val arr = JSONObject(jsonText).getJSONArray("cards")
            val items = (0 until arr.length()).map { idx ->
                val item = arr.getJSONObject(idx)
                GeneratedFlashcardItem(
                    question = item.getString("question"),
                    answer = item.getString("answer")
                )
            }
            Result.success(items)
        } catch (e: TimeoutCancellationException) {
            Result.failure(IllegalStateException("Flashcard generation timed out. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Note flashcard generation failed", e)
            Result.failure(e)
        }
    }
}
