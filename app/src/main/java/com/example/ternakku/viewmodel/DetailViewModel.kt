package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.Pesan
import com.example.ternakku.modeldata.isSesiHabis
import com.example.ternakku.modeldata.pesanError
import com.example.ternakku.repositori.RepositoryAuth
import com.example.ternakku.repositori.RepositoryKatalog
import kotlinx.coroutines.launch

sealed interface StatusDetail {
    object Loading : StatusDetail
    data class Success(val hewan: Hewan) : StatusDetail
    data class Error(val pesan: Pesan) : StatusDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repo: RepositoryKatalog,
    private val repoAuth: RepositoryAuth
) : ViewModel() {

    val idHewan: Int = checkNotNull(savedStateHandle["id"])

    var status by mutableStateOf<StatusDetail>(StatusDetail.Loading)
        private set
    var sesiHabis by mutableStateOf(false)
        private set
    var errorHapus by mutableStateOf<Pesan?>(null)
        private set

    fun muatData() {
        viewModelScope.launch {
            if (status !is StatusDetail.Success) status = StatusDetail.Loading
            status = try {
                StatusDetail.Success(repo.getHewanById(idHewan))
            } catch (e: Exception) {
                if (isSesiHabis(e)) {
                    repoAuth.logout()
                    sesiHabis = true
                }
                StatusDetail.Error(pesanError(e))
            }
        }
    }

    fun hapus(onSukses: () -> Unit) {
        viewModelScope.launch {
            try {
                repo.hapusHewan(idHewan)
                onSukses()
            } catch (e: Exception) {
                if (isSesiHabis(e)) {
                    repoAuth.logout()
                    sesiHabis = true
                }
                errorHapus = pesanError(e)
            }
        }
    }
}