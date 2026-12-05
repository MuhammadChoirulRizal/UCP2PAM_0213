package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.HewanFormState
import com.example.ternakku.repositori.HewanRepository
import kotlinx.coroutines.launch

data class EntryUiState(
    val formState: HewanFormState = HewanFormState(),
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false
)

class EntryViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    var uiState by mutableStateOf(EntryUiState())
        private set

    fun updateForm(newState: HewanFormState) {
        uiState = uiState.copy(formState = newState, errorMessage = null)
    }

    fun saveHewan() {
        val validationError = uiState.formState.validate()
        if (validationError != null) {
            uiState = uiState.copy(errorMessage = validationError)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null)
            hewanRepository.createHewan(uiState.formState.toRequest())
                .onSuccess {
                    uiState = uiState.copy(isSubmitting = false, isSaved = true)
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isSubmitting = false,
                        errorMessage = err.message ?: "Gagal menyimpan data ternak"
                    )
                }
        }
    }

    fun consumeSaved() {
        uiState = uiState.copy(isSaved = false)
    }
}
