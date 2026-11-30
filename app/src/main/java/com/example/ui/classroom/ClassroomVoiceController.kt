package com.example.ui.classroom

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

data class TtsVoiceOption(
    val name: String,
    val label: String,
    val localeTag: String,
    val isNigerian: Boolean
)

data class VoiceControllerState(
    val isTtsReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val availableVoices: List<TtsVoiceOption> = emptyList(),
    val selectedVoiceName: String = "",
    val isSpeechRecognitionAvailable: Boolean = false,
    val isListening: Boolean = false,
    val voiceStatusMessage: String? = null
)

class ClassroomVoiceController(context: Context) {
    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(
        VoiceControllerState(
            isSpeechRecognitionAvailable = SpeechRecognizer.isRecognitionAvailable(appContext)
        )
    )
    val state: StateFlow<VoiceControllerState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var rawVoices: Map<String, Voice> = emptyMap()

    init {
        initTts()
    }

    private fun initTts() {
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts ?: return@TextToSpeech
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _state.value = _state.value.copy(isSpeaking = true)
                        }

                        override fun onDone(utteranceId: String?) {
                            _state.value = _state.value.copy(isSpeaking = false)
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _state.value = _state.value.copy(isSpeaking = false)
                        }
                    })
                    loadGenuineVoices(engine)
                } else {
                    _state.value = _state.value.copy(
                        isTtsReady = false,
                        voiceStatusMessage = "Text-to-Speech engine is unavailable on this device."
                    )
                }
            }
        }.onFailure {
            _state.value = _state.value.copy(
                isTtsReady = false,
                voiceStatusMessage = "Unable to initialize Text-to-Speech."
            )
        }
    }

    private fun loadGenuineVoices(engine: TextToSpeech) {
        val installed = runCatching { engine.voices.orEmpty() }.getOrElse { emptySet() }
        // Only surface genuine installed English voices that are not network-broken
        val englishVoices = installed
            .filter { voice ->
                voice.locale.language.equals("en", ignoreCase = true) &&
                    !voice.isNetworkConnectionRequired
            }
            .sortedWith(
                compareByDescending<Voice> { it.locale.country.equals("NG", ignoreCase = true) }
                    .thenBy { it.locale.toLanguageTag() }
                    .thenBy { it.name }
            )
            .take(8)

        rawVoices = englishVoices.associateBy { it.name }
        val options = englishVoices.mapIndexed { idx, voice ->
            val isNg = voice.locale.country.equals("NG", ignoreCase = true)
            val regionLabel = when {
                isNg -> "Nigerian English (en-NG)"
                voice.locale.country.isNotBlank() -> "English (${voice.locale.country})"
                else -> "English"
            }
            TtsVoiceOption(
                name = voice.name,
                label = "$regionLabel • Voice ${idx + 1}",
                localeTag = voice.locale.toLanguageTag(),
                isNigerian = isNg
            )
        }

        val defaultVoice = options.firstOrNull { it.isNigerian }?.name
            ?: options.firstOrNull()?.name.orEmpty()

        _state.value = _state.value.copy(
            isTtsReady = true,
            availableVoices = options,
            selectedVoiceName = _state.value.selectedVoiceName.ifBlank { defaultVoice },
            voiceStatusMessage = if (options.none { it.isNigerian }) {
                "No Nigerian (en-NG) offline TTS voice installed on this device; showing genuine available English voices."
            } else null
        )
    }

    fun selectVoice(voiceName: String) {
        val engine = tts ?: return
        val voice = rawVoices[voiceName]
        if (voice != null) {
            engine.voice = voice
            _state.value = _state.value.copy(selectedVoiceName = voiceName)
        }
    }

    fun previewVoice(option: TtsVoiceOption) {
        selectVoice(option.name)
        speak(
            "Hello! Welcome to LearnDean AI Classroom. Today we are mastering our subject step by step."
        )
    }

    fun speak(text: String) {
        val engine = tts
        if (engine == null || !_state.value.isTtsReady) {
            _state.value = _state.value.copy(
                voiceStatusMessage = "Voice playback is unavailable on this device."
            )
            return
        }
        val cleaned = text
            .replace("[", "")
            .replace("]", "")
            .replace("₦", "Naira ")
            .take(3500)
        if (cleaned.isBlank()) return

        val selected = rawVoices[_state.value.selectedVoiceName]
        if (selected != null) {
            engine.voice = selected
        } else {
            engine.language = Locale("en", "NG")
        }
        val utteranceId = UUID.randomUUID().toString()
        engine.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stopSpeaking() {
        runCatching { tts?.stop() }
        _state.value = _state.value.copy(isSpeaking = false)
    }

    fun startListening(
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            onError("Speech recognition service is not available on this device.")
            return
        }
        stopListening()
        runCatching {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
            speechRecognizer = recognizer
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _state.value = _state.value.copy(isListening = true, voiceStatusMessage = "Listening…")
                }

                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    _state.value = _state.value.copy(isListening = false)
                }

                override fun onError(error: Int) {
                    _state.value = _state.value.copy(isListening = false, voiceStatusMessage = null)
                    onError("Could not capture speech (code $error). You can type your question instead.")
                }

                override fun onResults(results: Bundle?) {
                    _state.value = _state.value.copy(isListening = false, voiceStatusMessage = null)
                    val spoken = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    if (spoken.isNotBlank()) onResult(spoken)
                }

                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-NG")
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            recognizer.startListening(intent)
        }.onFailure {
            _state.value = _state.value.copy(isListening = false)
            onError("Speech recognition could not start on this device.")
        }
    }

    fun stopListening() {
        runCatching {
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
        }
        speechRecognizer = null
        _state.value = _state.value.copy(isListening = false)
    }

    fun release() {
        stopSpeaking()
        stopListening()
        runCatching { tts?.shutdown() }
        tts = null
    }
}
