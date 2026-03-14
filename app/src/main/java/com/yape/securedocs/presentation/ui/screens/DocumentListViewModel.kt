package com.yape.securedocs.presentation.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yape.securedocs.domain.model.Document
import com.yape.securedocs.domain.model.DocumentType
import com.yape.securedocs.domain.usecase.GetDocumentsUseCase
import com.yape.securedocs.domain.usecase.SaveDocumentUseCase
import com.yape.securedocs.domain.usecase.DeleteDocumentUseCase
import com.yape.securedocs.domain.usecase.GetLocationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.InputStream
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class DocumentListViewModel @Inject constructor(
    private val getDocumentsUseCase: GetDocumentsUseCase,
    private val saveDocumentUseCase: SaveDocumentUseCase,
    private val deleteDocumentUseCase: DeleteDocumentUseCase,
    private val getLocationUseCase: GetLocationUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DocumentListUiState())
    val uiState: StateFlow<DocumentListUiState> = _uiState.asStateFlow()

    private var allDocuments: List<Document> = emptyList()

    init {
        loadDocuments()
    }

    private fun loadDocuments() {
        viewModelScope.launch {
            getDocumentsUseCase().collectLatest { docs ->
                allDocuments = docs
                applyFilter(_uiState.value.filterType)
            }
        }
    }

    fun deleteDocument(id: String) {
        viewModelScope.launch {
            deleteDocumentUseCase(id)
        }
    }

    fun setFilter(type: DocumentType?) {
        applyFilterAndSort(type, _uiState.value.sortOrder)
    }

    fun setSort(order: SortOrder) {
        applyFilterAndSort(_uiState.value.filterType, order)
    }

    private fun applyFilter(type: DocumentType?) {
        applyFilterAndSort(type, _uiState.value.sortOrder)
    }

    private fun applyFilterAndSort(type: DocumentType?, order: SortOrder) {
        val filtered = if (type == null) allDocuments else allDocuments.filter { it.type == type }
        val sorted = when (order) {
            SortOrder.NAME_ASC -> filtered.sortedBy { it.name.lowercase() }
            SortOrder.DATE_ASC -> filtered.sortedBy { it.dateAdded }
            SortOrder.DATE_DESC -> filtered.sortedByDescending { it.dateAdded }
        }
        _uiState.value = _uiState.value.copy(
            documents = sorted,
            filterType = type,
            sortOrder = order
        )
    }

    fun addDocument(name: String, inputStream: InputStream, type: DocumentType) {
        viewModelScope.launch {
            val location = getLocationUseCase()
            val newDoc = Document(
                id = UUID.randomUUID().toString(),
                name = name,
                type = type,
                filePath = "", // Managed by repository
                dateAdded = System.currentTimeMillis(),
                locationName = location
            )
            saveDocumentUseCase(newDoc, inputStream)
        }
    }
}

enum class SortOrder { NAME_ASC, DATE_ASC, DATE_DESC }

data class DocumentListUiState(
    val documents: List<Document> = emptyList(),
    val filterType: DocumentType? = null,
    val sortOrder: SortOrder = SortOrder.DATE_DESC
)
