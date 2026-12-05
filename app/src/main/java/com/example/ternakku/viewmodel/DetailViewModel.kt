package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.repositori.HewanRepository
import com.example.ternakku.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.launch

sealed interface StatusUiDetail {
    data object Loading : StatusUiDetail
    data class Success(val hewan: Hewan) : StatusUiDetail
    data class Error(val message: String) : StatusUiDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository
) : ViewModel() {

    val hewanId: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var uiState: StatusUiDetail by mutableStateOf(StatusUiDetail.Loading)
        private set

    var isDeleting by mutableStateOf(false)
        private set

    var deleteError by mutableStateOf<String?>(null)
        private set

    var isDeleted by mutableStateOf(false)
        private set

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            uiState = StatusUiDetail.Loading
            hewanRepository.getHewanById(hewanId)
                .onSuccess { hewan ->
                    uiState = StatusUiDetail.Success(hewan)
                }
                .onFailure { err ->
                    uiState = StatusUiDetail.Error(err.message ?: "Gagal memuat detail ternak")
                }
        }
    }

    fun deleteHewan() {
        viewModelScope.launch {
            isDeleting = true
            deleteError = null
            hewanRepository.deleteHewan(hewanId)
                .onSuccess {
                    isDeleting = false
                    isDeleted = true
                }
                .onFailure { err ->
                    isDeleting = false
                    deleteError = err.message ?: "Gagal menghapus data ternak"
                }
        }
    }

    fun clearDeleteError() {
        deleteError = null
    }
}
