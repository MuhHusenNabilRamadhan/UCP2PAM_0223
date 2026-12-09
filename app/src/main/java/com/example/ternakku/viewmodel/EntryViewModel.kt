package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.R
import com.example.ternakku.modeldata.DAFTAR_JENIS
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.Pesan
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
    val nama: Pesan? = null,
    val jenis: Pesan? = null,
    val tanggal: Pesan? = null,
    val harga: Pesan? = null
) {
    val adaError: Boolean
        get() = nama != null || jenis != null || tanggal != null || harga != null
}

// Cari jenis hewan yang disebut di dalam nama (null jika tidak ada)
fun jenisDiNama(nama: String): String? {
    val kata = nama.lowercase().split(Regex("[^a-z]+")).filter { it.isNotBlank() }
    return DAFTAR_JENIS.firstOrNull { j -> kata.contains(j.lowercase()) }
}

// wajib = true: kolom kosong juga dianggap error (setelah tombol simpan ditekan)
fun hitungError(d: DetailHewan, wajib: Boolean): ErrorForm {
    val nama = when {
        d.nama.isBlank() -> if (wajib) Pesan(R.string.err_nama_wajib) else null
        d.nama.trim().length < 3 -> Pesan(R.string.err_nama_min)
        else -> null
    }
    val jenis = when {
        d.jenis.isBlank() -> if (wajib) Pesan(R.string.err_jenis_wajib) else null
        else -> {
            val disebut = jenisDiNama(d.nama)
            if (disebut != null && !disebut.equals(d.jenis.trim(), ignoreCase = true))
                Pesan(R.string.err_jenis_beda, listOf(disebut, d.jenis))
            else null
        }
    }
    val tanggal = when {
        d.tanggalLahir.isBlank() -> null // opsional
        !Regex("""^\d{4}-\d{2}-\d{2}$""").matches(d.tanggalLahir.trim()) ->
            Pesan(R.string.err_tanggal_format)
        else -> {
            val f = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            val tgl = try { f.parse(d.tanggalLahir.trim()) } catch (e: Exception) { null }
            when {
                tgl == null -> Pesan(R.string.err_tanggal_format)
                tgl.after(Date()) -> Pesan(R.string.err_tanggal_masa_depan)
                else -> null
            }
        }
    }
    val harga = when {
        d.harga.isBlank() -> if (wajib) Pesan(R.string.err_harga_wajib) else null
        d.harga.toIntOrNull() == null -> Pesan(R.string.err_harga_angka)
        d.harga.toInt() <= 0 -> Pesan(R.string.err_harga_nol)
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
    var errorMessage by mutableStateOf<Pesan?>(null)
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
            errorMessage = Pesan(R.string.pesan_periksa_kolom)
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