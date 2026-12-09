package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.R
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.Pesan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.modeldata.isSesiHabis
import com.example.ternakku.modeldata.pesanError
import com.example.ternakku.modeldata.toDetailHewan
import com.example.ternakku.modeldata.toHewanRequest
import com.example.ternakku.repositori.RepositoryAuth
import com.example.ternakku.repositori.RepositoryKatalog
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repo: RepositoryKatalog,
    private val repoAuth: RepositoryAuth
) : ViewModel() {

    private val idHewan: Int = checkNotNull(savedStateHandle["id"])

    var uiState by mutableStateOf(UIStateHewan())
        private set
    var tampilError by mutableStateOf(false)
        private set
    var isLoading by mutableStateOf(true)
        private set
    var gagalMuat by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<Pesan?>(null)
        private set
    var sesiHabis by mutableStateOf(false)
        private set

    val errors: ErrorForm
        get() = hitungError(uiState.detailHewan, tampilError)

    init { muatData() }

    fun muatData() {
        viewModelScope.launch {
            isLoading = true
            gagalMuat = false
            errorMessage = null
            try {
                val detail = repo.getHewanById(idHewan).toDetailHewan()
                uiState = UIStateHewan(detail, validasiHewan(detail))
            } catch (e: Exception) {
                if (isSesiHabis(e)) {
                    repoAuth.logout()
                    sesiHabis = true
                }
                gagalMuat = true
                errorMessage = pesanError(e)
            } finally {
                isLoading = false
            }
        }
    }

    fun updateState(detail: DetailHewan) {
        uiState = UIStateHewan(detail, validasiHewan(detail))
        errorMessage = null
    }

    fun simpan(onSukses: () -> Unit) {
        tampilError = true
        if (hitungError(uiState.detailHewan, true).adaError) {
            errorMessage = Pesan(R.string.pesan_periksa_kolom)
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                repo.updateHewan(idHewan, uiState.detailHewan.toHewanRequest())
                onSukses()
            } catch (e: Exception) {
                if (isSesiHabis(e)) {
                    repoAuth.logout()
                    sesiHabis = true
                }
                errorMessage = pesanError(e)
            } finally {
                isLoading = false
            }
        }
    }
}