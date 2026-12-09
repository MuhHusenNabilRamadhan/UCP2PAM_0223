package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.Pesan
import com.example.ternakku.modeldata.isSesiHabis
import com.example.ternakku.modeldata.pesanError
import com.example.ternakku.repositori.RepositoryAuth
import com.example.ternakku.repositori.RepositoryKatalog
import kotlinx.coroutines.launch

data class RingkasanTernak(
    val total: Int = 0,
    val tersedia: Int = 0,
    val terjual: Int = 0,
    val terbaru: List<Hewan> = emptyList()
)

sealed interface StatusDashboard {
    object Loading : StatusDashboard
    data class Success(val ringkasan: RingkasanTernak) : StatusDashboard
    data class Error(val pesan: Pesan) : StatusDashboard
}

class DashboardViewModel(
    private val repo: RepositoryKatalog,
    private val repoAuth: RepositoryAuth
) : ViewModel() {

    var status by mutableStateOf<StatusDashboard>(StatusDashboard.Loading)
        private set
    var sesiHabis by mutableStateOf(false)
        private set

    fun muatData() {
        viewModelScope.launch {
            if (status !is StatusDashboard.Success) status = StatusDashboard.Loading
            status = try {
                val data = repo.getHewan()
                StatusDashboard.Success(
                    RingkasanTernak(
                        total = data.size,
                        tersedia = data.count { it.status == "tersedia" },
                        terjual = data.count { it.status == "terjual" },
                        terbaru = data.take(4)
                    )
                )
            } catch (e: Exception) {
                if (isSesiHabis(e)) {
                    repoAuth.logout()
                    sesiHabis = true
                }
                StatusDashboard.Error(pesanError(e))
            }
        }
    }
}