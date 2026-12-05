package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.HewanFormState
import com.example.ternakku.repositori.HewanRepository
import com.example.ternakku.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch

data class EditUiState(
    val formState: HewanFormState = HewanFormState(),
    val isLoadingInitial: Boolean = true,
    val initialLoadError: String? = null,
    val isSubmitting: Boolean = false,
    val submitError: String? = null,
    val isUpdated: Boolean = false
)

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    var uiState by mutableStateOf(EditUiState())
        private set

    init {
        loadHewan()
    }

    fun loadHewan() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoadingInitial = true, initialLoadError = null)
            hewanRepository.getHewanById(hewanId)
                .onSuccess { hewan ->
                    uiState = uiState.copy(
                        formState = HewanFormState.fromHewan(hewan),
                        isLoadingInitial = false
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoadingInitial = false,
                        initialLoadError = err.message ?: "Gagal memuat data ternak"
                    )
                }
        }
    }

    fun updateForm(newState: HewanFormState) {
        uiState = uiState.copy(formState = newState, submitError = null)
    }

    fun updateHewan() {
        val validationError = uiState.formState.validate()
        if (validationError != null) {
            uiState = uiState.copy(submitError = validationError)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, submitError = null)
            hewanRepository.updateHewan(hewanId, uiState.formState.toRequest())
                .onSuccess {
                    uiState = uiState.copy(isSubmitting = false, isUpdated = true)
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isSubmitting = false,
                        submitError = err.message ?: "Gagal memperbarui data ternak"
                    )
                }
        }
    }

    fun consumeUpdated() {
        uiState = uiState.copy(isUpdated = false)
    }
}
