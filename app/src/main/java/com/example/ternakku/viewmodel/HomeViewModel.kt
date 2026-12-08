package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.isSesiHabis
import com.example.ternakku.modeldata.pesanError
import com.example.ternakku.repositori.RepositoryAuth
import com.example.ternakku.repositori.RepositoryKatalog
import kotlinx.coroutines.launch

sealed interface StatusHome {
    object Loading : StatusHome
    data class Success(val data: List<Hewan>) : StatusHome
    data class Error(val pesan: String) : StatusHome
}

class HomeViewModel(
    private val repo: RepositoryKatalog,
    private val repoAuth: RepositoryAuth
) : ViewModel() {

    var status by mutableStateOf<StatusHome>(StatusHome.Loading)
        private set
    var kataCari by mutableStateOf("")
    var filterJenis by mutableStateOf("Semua")
    var sesiHabis by mutableStateOf(false)
        private set

    // Dipanggil dari view setiap layar tampil. Loading hanya muncul saat data belum ada.
    fun muatData() {
        viewModelScope.launch {
            if (status !is StatusHome.Success) status = StatusHome.Loading
            status = try {
                StatusHome.Success(repo.getHewan())
            } catch (e: Exception) {
                if (isSesiHabis(e)) {
                    repoAuth.logout()
                    sesiHabis = true
                }
                StatusHome.Error(pesanError(e))
            }
        }
    }

    fun hasilFilter(data: List<Hewan>): List<Hewan> {
        val q = kataCari.trim().lowercase()
        return data.filter { h ->
            val cocokJenis = filterJenis == "Semua" ||
                    h.jenis.equals(filterJenis, ignoreCase = true)
            val cocokCari = q.isEmpty() ||
                    h.nama.lowercase().contains(q) ||
                    h.jenis.lowercase().contains(q) ||
                    h.status.lowercase().contains(q)
            cocokJenis && cocokCari
        }
    }
}