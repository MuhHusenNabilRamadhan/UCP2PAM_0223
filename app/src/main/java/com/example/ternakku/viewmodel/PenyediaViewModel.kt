package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.AplikasiTernak

fun CreationExtras.aplikasiTernak(): AplikasiTernak =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiTernak

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            val c = aplikasiTernak().container
            LoginViewModel(c.repositoryAuth)
        }
        initializer {
            val c = aplikasiTernak().container
            RegisterViewModel(c.repositoryAuth)
        }
        initializer {
            val c = aplikasiTernak().container
            DashboardViewModel(c.repositoryKatalog, c.repositoryAuth)
        }
        initializer {
            val c = aplikasiTernak().container
            HomeViewModel(c.repositoryKatalog, c.repositoryAuth)
        }
        initializer {
            val c = aplikasiTernak().container
            DetailViewModel(createSavedStateHandle(), c.repositoryKatalog, c.repositoryAuth)
        }
        initializer {
            val c = aplikasiTernak().container
            EntryViewModel(c.repositoryKatalog, c.repositoryAuth)
        }
        initializer {
            val c = aplikasiTernak().container
            EditViewModel(createSavedStateHandle(), c.repositoryKatalog, c.repositoryAuth)
        }
        initializer {
            val c = aplikasiTernak().container
            ProfilViewModel(c.tokenManager, c.repositoryAuth)
        }
    }
}