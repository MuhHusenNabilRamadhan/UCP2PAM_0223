package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repositori.RepositoryAuth
import com.example.ternakku.repositori.TokenManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfilViewModel(
    tokenManager: TokenManager,
    private val repoAuth: RepositoryAuth
) : ViewModel() {

    val username: StateFlow<String> = tokenManager.usernameFlow
        .map { it ?: "" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val email: StateFlow<String> = tokenManager.emailFlow
        .map { it ?: "" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun logout(onSelesai: () -> Unit) {
        viewModelScope.launch {
            repoAuth.logout()
            onSelesai()
        }
    }
}