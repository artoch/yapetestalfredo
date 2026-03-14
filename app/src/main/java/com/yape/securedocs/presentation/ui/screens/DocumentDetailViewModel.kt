package com.yape.securedocs.presentation.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yape.securedocs.domain.model.AccessLog
import com.yape.securedocs.domain.model.Document
import com.yape.securedocs.domain.repository.DocumentRepository
import com.yape.securedocs.domain.usecase.DeleteDocumentUseCase
import com.yape.securedocs.domain.usecase.GetDecryptedFileUseCase
import com.yape.securedocs.domain.usecase.LogAccessUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class DocumentDetailViewModel @Inject constructor(
    private val repository: DocumentRepository,
    private val getDecryptedFileUseCase: GetDecryptedFileUseCase,
    private val logAccessUseCase: LogAccessUseCase,
    private val deleteDocumentUseCase: DeleteDocumentUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DocumentDetailUiState())
    val uiState: StateFlow<DocumentDetailUiState> = _uiState.asStateFlow()

    fun loadDocumentAndLogs(docId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val doc = repository.getDocumentById(docId)
            val logs = repository.getAccessLogs(docId)
            _uiState.value = _uiState.value.copy(document = doc, accessLogs = logs, isLoading = false)
        }
    }

    fun documentAuthenticated() {
        val document = _uiState.value.document ?: return
        viewModelScope.launch {
            logAccessUseCase(document.id)
            val logs = repository.getAccessLogs(document.id) // refreshing logs
            val file = getDecryptedFileUseCase(document)
            _uiState.value = _uiState.value.copy(
                isAuthenticated = true,
                decryptedFile = file,
                accessLogs = logs
            )
        }
    }

    fun cleanupAndClose() {
        _uiState.value.decryptedFile?.let {
            if (it.exists()) {
                it.delete()
            }
        }
        _uiState.value = _uiState.value.copy(decryptedFile = null, isAuthenticated = false)
    }

    fun removeDocument() {
        val document = _uiState.value.document ?: return
        viewModelScope.launch {
            deleteDocumentUseCase(document.id)
            cleanupAndClose()
        }
    }

    override fun onCleared() {
        super.onCleared()
        cleanupAndClose()
    }
}

data class DocumentDetailUiState(
    val document: Document? = null,
    val decryptedFile: File? = null,
    val isAuthenticated: Boolean = false,
    val isLoading: Boolean = false,
    val accessLogs: List<AccessLog> = emptyList()
)
