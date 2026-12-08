package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.modeldata.isSesiHabis
import com.example.ternakku.modeldata.pesanError
import com.example.ternakku.modeldata.toHewanRequest
import com.example.ternakku.repositori.RepositoryAuth
import com.example.ternakku.repositori.RepositoryKatalog
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ===== Validasi form (dipakai Entry dan Edit) =====
data class ErrorForm(
    val nama: String? = null,
    val jenis: String? = null,
    val tanggal: String? = null,
    val harga: String? = null
) {
    val adaError: Boolean
        get() = nama != null || jenis != null || tanggal != null || harga != null
}

// wajib = true: kolom kosong juga dianggap error (setelah tombol simpan ditekan)
fun hitungError(d: DetailHewan, wajib: Boolean): ErrorForm {
    val nama = when {
        d.nama.isBlank() -> if (wajib) "Nama ternak wajib diisi" else null
        d.nama.trim().length < 3 -> "Nama minimal 3 karakter"
        else -> null
    }
    val jenis = when {
        d.jenis.isBlank() -> if (wajib) "Jenis wajib diisi atau dipilih" else null
        else -> null
    }
    val tanggal = when {
        d.tanggalLahir.isBlank() -> null // opsional
        !Regex("""^\d{4}-\d{2}-\d{2}$""").matches(d.tanggalLahir.trim()) ->
            "Format harus yyyy-mm-dd, contoh 2024-01-12"
        else -> {
            val f = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            val tgl = try { f.parse(d.tanggalLahir.trim()) } catch (e: Exception) { null }
            when {
                tgl == null -> "Tanggal tidak valid"
                tgl.after(Date()) -> "Tanggal lahir tidak boleh di masa depan"
                else -> null
            }
        }
    }
    val harga = when {
        d.harga.isBlank() -> if (wajib) "Harga wajib diisi" else null
        d.harga.toIntOrNull() == null -> "Harga terlalu besar atau bukan angka"
        d.harga.toInt() <= 0 -> "Harga harus lebih dari 0"
        else -> null
    }
    return ErrorForm(nama, jenis, tanggal, harga)
}

fun validasiHewan(d: DetailHewan): Boolean =
    !hitungError(d, true).adaError &&
            (d.status == "tersedia" || d.status == "terjual")

class EntryViewModel(
    private val repo: RepositoryKatalog,
    private val repoAuth: RepositoryAuth
) : ViewModel() {

    var uiState by mutableStateOf(UIStateHewan())
        private set
    var tampilError by mutableStateOf(false)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var sesiHabis by mutableStateOf(false)
        private set

    val errors: ErrorForm
        get() = hitungError(uiState.detailHewan, tampilError)

    fun updateState(detail: DetailHewan) {
        uiState = UIStateHewan(detail, validasiHewan(detail))
        errorMessage = null
    }

    fun simpan(onSukses: () -> Unit) {
        tampilError = true
        if (hitungError(uiState.detailHewan, true).adaError) {
            errorMessage = "Periksa kolom yang berwarna merah"
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                repo.tambahHewan(uiState.detailHewan.toHewanRequest())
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