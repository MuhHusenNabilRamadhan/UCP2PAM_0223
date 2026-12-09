package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Pesan
import com.example.ternakku.modeldata.pesanEmailError
import com.example.ternakku.modeldata.pesanError
import com.example.ternakku.modeldata.pesanPasswordError
import com.example.ternakku.modeldata.pesanUsernameError
import com.example.ternakku.repositori.RepositoryAuth
import kotlinx.coroutines.launch

class RegisterViewModel(private val repo: RepositoryAuth) : ViewModel() {
    var username by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var tampilError by mutableStateOf(false)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<Pesan?>(null)
        private set

    val usernameError: Pesan?
        get() = pesanUsernameError(username, tampilError)

    val emailError: Pesan?
        get() = pesanEmailError(email, tampilError)

    val passwordError: Pesan?
        get() = pesanPasswordError(password, tampilError)

    fun register(onSukses: () -> Unit) {
        tampilError = true
        if (usernameError != null || emailError != null || passwordError != null) return
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                repo.register(username.trim(), email.trim(), password)
                onSukses()
            } catch (e: Exception) {
                errorMessage = pesanError(e)
            } finally {
                isLoading = false
            }
        }
    }

    fun hapusError() { errorMessage = null }
}