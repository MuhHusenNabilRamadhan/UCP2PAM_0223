package com.example.ternakku.modeldata

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.ternakku.R
import com.google.gson.Gson
import retrofit2.HttpException

// ===== PESAN (ID string resource atau teks dari backend) =====
data class Pesan(
    @StringRes val id: Int = 0,
    val args: List<Any> = emptyList(),
    val teks: String? = null
)

@Composable
fun Pesan.muat(): String = teks ?: stringResource(id, *args.toTypedArray())

// Nilai jenis dikirim ke backend, jadi bukan string resource
val DAFTAR_JENIS = listOf("Sapi", "Kambing", "Domba", "Ayam", "Babi", "Kuda")

// ===== AUTH =====
data class LoginRequest(val email: String, val password: String)

data class UserLogin(val id: String = "", val username: String = "")

data class LoginResponse(
    val message: String = "",
    val token: String = "",
    val user: UserLogin? = null
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class UserData(
    val id: String = "",
    val username: String = "",
    val email: String = ""
)

data class RegisterResponse(
    val message: String = "",
    val data: UserData? = null
)

// ===== HEWAN =====
data class HewanListResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: List<Hewan> = emptyList()
)

data class HewanResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: Hewan? = null
)

data class BasicResponse(
    val success: Boolean? = null,
    val message: String = ""
)

// ===== HELPER ERROR =====
private data class ErrorBody(val message: String? = null)

fun pesanError(e: Throwable): Pesan = when (e) {
    is HttpException -> {
        val dariBackend = try {
            Gson().fromJson(e.response()?.errorBody()?.string(), ErrorBody::class.java)?.message
        } catch (ex: Exception) {
            null
        }
        if (dariBackend != null) Pesan(teks = dariBackend)
        else Pesan(R.string.pesan_error_kode, listOf(e.code()))
    }
    is java.io.IOException -> Pesan(R.string.pesan_koneksi)
    is NoSuchElementException -> Pesan(R.string.pesan_tidak_ditemukan)
    else -> e.message?.let { Pesan(teks = it) } ?: Pesan(R.string.pesan_error_umum)
}

// Backend memberi 401 (token kosong) atau 403 (token salah/kedaluwarsa)
fun isSesiHabis(e: Throwable): Boolean =
    e is HttpException && (e.code() == 401 || e.code() == 403)

// ===== VALIDASI INPUT AKUN =====
private val REGEX_EMAIL_GMAIL =
    Regex("^[A-Za-z0-9](?:[A-Za-z0-9._+-]*[A-Za-z0-9])?@gmail\\.com$")

fun pesanEmailError(email: String, wajib: Boolean): Pesan? {
    val e = email.trim()
    return when {
        e.isBlank() -> if (wajib) Pesan(R.string.err_email_wajib) else null
        !e.lowercase().endsWith("@gmail.com") -> Pesan(R.string.err_email_gmail)
        !REGEX_EMAIL_GMAIL.matches(e.lowercase()) -> Pesan(R.string.err_email_format)
        else -> null
    }
}

fun pesanUsernameError(username: String, wajib: Boolean): Pesan? {
    val u = username.trim()
    return when {
        u.isBlank() -> if (wajib) Pesan(R.string.err_username_wajib) else null
        !u.all { it.isLetter() || it == ' ' } -> Pesan(R.string.err_username_huruf)
        u.length < 3 -> Pesan(R.string.err_username_min)
        u.length > 30 -> Pesan(R.string.err_username_max)
        else -> null
    }
}

fun pesanPasswordError(password: String, wajib: Boolean): Pesan? = when {
    password.isBlank() -> if (wajib) Pesan(R.string.err_password_wajib) else null
    password.length < 6 -> Pesan(R.string.err_password_min)
    else -> null
}