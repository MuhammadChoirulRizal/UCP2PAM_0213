package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.repositori.TernakKuApplication

fun CreationExtras.ternakKuApplication(): TernakKuApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TernakKuApplication

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            val container = ternakKuApplication().container
            LoginViewModel(
                authRepository = container.authRepository,
                sessionManager = container.sessionManager
            )
        }
        initializer {
            val container = ternakKuApplication().container
            RegisterViewModel(
                authRepository = container.authRepository
            )
        }
        initializer {
            val container = ternakKuApplication().container
            HomeViewModel(
                hewanRepository = container.hewanRepository,
                authRepository = container.authRepository,
                sessionManager = container.sessionManager
            )
        }
        initializer {
            val container = ternakKuApplication().container
            EntryViewModel(
                hewanRepository = container.hewanRepository
            )
        }
        initializer {
            val container = ternakKuApplication().container
            DetailViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                hewanRepository = container.hewanRepository
            )
        }
        initializer {
            val container = ternakKuApplication().container
            EditViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                hewanRepository = container.hewanRepository
            )
        }
    }
}
