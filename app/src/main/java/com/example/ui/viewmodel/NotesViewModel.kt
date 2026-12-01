package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.LearnDeanAiRepository
import com.example.data.local.CachedNoteEntity
import com.example.data.local.LearnDeanDao
import com.example.data.model.ActivityType
import com.example.data.model.NoteUploadStatus
import com.example.data.model.StudyActivity
import com.example.data.model.UploadedNote
import com.example.data.repository.LearnDeanFirestoreRepository
import com.example.ui.notes.ImportedNoteFile
import com.example.ui.notes.NotesFileHelper
import com.example.ui.notifications.StudyNotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class NotesUiState(
    val selectedSubject: String = "Mathematics",
    val selectedExamOrLevel: String = "JAMB UTME",
    val isUploading: Boolean = false,
    val summarizingNoteId: String? = null,
    val uploadProgress: Float = 0f,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

class NotesViewModel(
    private val currentUserId: String,
    private val aiRepository: LearnDeanAiRepository,
    private val firestoreRepo: LearnDeanFirestoreRepository,
    private val dao: LearnDeanDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotesUiState())
    val uiState: StateFlow<NotesUiState> = _uiState.asStateFlow()

    val localNotes: StateFlow<List<CachedNoteEntity>> = dao.observeNotes(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun setMetadataDefaults(subject: String, examOrLevel: String) {
        _uiState.value = _uiState.value.copy(
            selectedSubject = subject,
            selectedExamOrLevel = examOrLevel
        )
    }

    fun importUris(context: Context, uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isUploading = true,
                uploadProgress = 0.15f,
                errorMessage = null,
                statusMessage = "Importing ${uris.size} file(s)…"
            )
            var successCount = 0
            var failedCount = 0
            uris.forEachIndexed { idx, uri ->
                val copied = NotesFileHelper.copyUriToNotesStorage(context, uri)
                copied.onSuccess { imported ->
                    val synced = persistImportedFile(context, imported)
                    if (synced) successCount++ else failedCount++
                }.onFailure {
                    failedCount++
                }
                _uiState.value = _uiState.value.copy(
                    uploadProgress = (idx + 1).toFloat() / uris.size.toFloat()
                )
            }
            _uiState.value = _uiState.value.copy(
                isUploading = false,
                uploadProgress = 0f,
                statusMessage = if (successCount > 0) {
                    "$successCount note(s) saved & synced to your account."
                } else null,
                errorMessage = if (failedCount > 0) {
                    "$failedCount file(s) could not be synced. Check your connection and tap Retry."
                } else null
            )
            if (successCount > 0) {
                StudyNotificationHelper.postStudyNotification(
                    context,
                    "LearnDean Notes Saved",
                    "$successCount study file(s) ready in Notes Upload."
                )
            }
        }
    }

    fun importCapturedPhoto(context: Context, photoFile: File) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isUploading = true,
                uploadProgress = 0.4f,
                errorMessage = null
            )
            val imported = NotesFileHelper.importLocalFile(
                context,
                photoFile,
                "Captured_Note_${System.currentTimeMillis()}.jpg"
            )
            imported.onSuccess { item ->
                val synced = persistImportedFile(context, item)
                _uiState.value = _uiState.value.copy(
                    isUploading = false,
                    uploadProgress = 0f,
                    statusMessage = if (synced) "Captured note saved and synced." else null,
                    errorMessage = if (!synced) "Captured locally, but cloud sync failed. Tap Retry." else null
                )
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isUploading = false,
                    uploadProgress = 0f,
                    errorMessage = err.localizedMessage ?: "Failed to save captured photo."
                )
            }
        }
    }

    private suspend fun persistImportedFile(context: Context, imported: ImportedNoteFile): Boolean {
        val current = _uiState.value
        val now = System.currentTimeMillis()
        // Save local Room record first so file is never lost
        val entity = CachedNoteEntity(
            id = imported.noteId,
            userId = currentUserId,
            fileName = imported.fileName,
            mimeType = imported.mimeType,
            fileExtension = imported.extension,
            fileSizeBytes = imported.sizeBytes,
            localFilePath = imported.localFile.absolutePath,
            subject = current.selectedSubject,
            examOrLevel = current.selectedExamOrLevel,
            uploadStatus = NoteUploadStatus.LOCAL_ONLY.name,
            extractedSummary = "",
            updatedAtMillis = now
        )
        dao.upsertNote(entity)

        val syncRes = firestoreRepo.saveNoteMetadata(
            noteId = imported.noteId,
            note = UploadedNote(
                id = imported.noteId,
                userId = currentUserId,
                fileName = imported.fileName,
                mimeType = imported.mimeType,
                fileExtension = imported.extension,
                fileSizeBytes = imported.sizeBytes,
                subject = current.selectedSubject,
                examOrLevel = current.selectedExamOrLevel,
                uploadStatus = NoteUploadStatus.SYNCED.name,
                storagePath = "local_device/${imported.noteId}"
            )
        )
        return if (syncRes.isSuccess) {
            dao.upsertNote(entity.copy(uploadStatus = NoteUploadStatus.SYNCED.name))
            firestoreRepo.logStudyActivity(
                StudyActivity(
                    userId = currentUserId,
                    activityType = ActivityType.NOTES.name,
                    title = "Uploaded ${imported.fileName}",
                    subject = current.selectedSubject,
                    examOrLevel = current.selectedExamOrLevel,
                    minutesSpent = 2L
                )
            )
            true
        } else {
            dao.upsertNote(entity.copy(uploadStatus = NoteUploadStatus.FAILED.name))
            false
        }
    }

    fun retrySync(note: CachedNoteEntity) {
        viewModelScope.launch {
            val res = firestoreRepo.saveNoteMetadata(
                noteId = note.id,
                note = UploadedNote(
                    id = note.id,
                    userId = currentUserId,
                    fileName = note.fileName,
                    mimeType = note.mimeType,
                    fileExtension = note.fileExtension,
                    fileSizeBytes = note.fileSizeBytes,
                    subject = note.subject,
                    examOrLevel = note.examOrLevel,
                    uploadStatus = NoteUploadStatus.SYNCED.name,
                    extractedSummary = note.extractedSummary.takeIf { it.isNotBlank() },
                    storagePath = "local_device/${note.id}"
                )
            )
            if (res.isSuccess) {
                dao.upsertNote(note.copy(uploadStatus = NoteUploadStatus.SYNCED.name))
                _uiState.value = _uiState.value.copy(
                    statusMessage = "Synced \"${note.fileName}\" successfully.",
                    errorMessage = null
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Retry failed for \"${note.fileName}\". Verify network connection."
                )
            }
        }
    }

    fun generateAiSummaryForNote(note: CachedNoteEntity) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                summarizingNoteId = note.id,
                errorMessage = null
            )
            val file = File(note.localFilePath)
            val text = NotesFileHelper.extractTextIfPlainText(file, note.fileExtension)
            val bitmap = NotesFileHelper.decodeSampledBitmapIfImage(file, note.fileExtension)

            val res = aiRepository.summarizeNote(
                fileName = note.fileName,
                subject = note.subject,
                examOrLevel = note.examOrLevel,
                extractedText = text,
                bitmap = bitmap
            )
            res.onSuccess { summary ->
                val updated = note.copy(
                    extractedSummary = summary,
                    updatedAtMillis = System.currentTimeMillis()
                )
                dao.upsertNote(updated)
                firestoreRepo.saveNoteMetadata(
                    noteId = note.id,
                    note = UploadedNote(
                        id = note.id,
                        userId = currentUserId,
                        fileName = note.fileName,
                        mimeType = note.mimeType,
                        fileExtension = note.fileExtension,
                        fileSizeBytes = note.fileSizeBytes,
                        subject = note.subject,
                        examOrLevel = note.examOrLevel,
                        uploadStatus = NoteUploadStatus.SYNCED.name,
                        extractedSummary = summary
                    )
                )
                _uiState.value = _uiState.value.copy(
                    summarizingNoteId = null,
                    statusMessage = "AI study summary ready for \"${note.fileName}\"."
                )
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    summarizingNoteId = null,
                    errorMessage = err.localizedMessage ?: "Failed to summarize note."
                )
            }
        }
    }

    fun renameNote(note: CachedNoteEntity, newNameInput: String) {
        val cleaned = newNameInput.trim()
        if (cleaned.isEmpty()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Note title cannot be empty.")
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            dao.renameNote(currentUserId, note.id, cleaned, now)
            val syncRes = firestoreRepo.renameNoteMetadata(note.id, cleaned)
            _uiState.value = if (syncRes.isSuccess) {
                _uiState.value.copy(statusMessage = "Renamed note to \"$cleaned\".", errorMessage = null)
            } else {
                _uiState.value.copy(statusMessage = "Renamed locally; cloud sync will retry when online.")
            }
        }
    }

    fun extractReadableNoteText(note: CachedNoteEntity): String {
        val file = File(note.localFilePath)
        val rawText = NotesFileHelper.extractTextIfPlainText(file, note.fileExtension).orEmpty()
        return rawText.ifBlank { note.extractedSummary }
    }

    fun deleteNote(noteId: String, localPath: String) {
        viewModelScope.launch {
            runCatching { File(localPath).delete() }
            dao.deleteNote(currentUserId, noteId)
            firestoreRepo.deleteNoteMetadata(noteId)
            _uiState.value = _uiState.value.copy(statusMessage = "Note removed.")
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(statusMessage = null, errorMessage = null)
    }
}
