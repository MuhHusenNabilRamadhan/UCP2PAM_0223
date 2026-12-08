package com.example.ternakku.modeldata

import com.google.gson.Gson
import retrofit2.HttpException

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

// Ambil pesan error dari backend ({ message }) atau pesan bawaan jika gagal koneksi
fun pesanError(e: Throwable): String = when (e) {
    is HttpException -> try {
        Gson().fromJson(e.response()?.errorBody()?.string(), ErrorBody::class.java)
            ?.message ?: "Terjadi kesalahan (${e.code()})"
    } catch (ex: Exception) {
        "Terjadi kesalahan (${e.code()})"
    }
    is java.io.IOException -> "Tidak dapat terhubung ke server"
    else -> e.message ?: "Terjadi kesalahan"
}

// Backend memberi 401 (token kosong) atau 403 (token salah/kedaluwarsa)
fun isSesiHabis(e: Throwable): Boolean =
    e is HttpException && (e.code() == 401 || e.code() == 403)

// ===== VALIDASI INPUT AKUN =====
private val REGEX_EMAIL_GMAIL =
    Regex("^[A-Za-z0-9](?:[A-Za-z0-9._+-]*[A-Za-z0-9])?@gmail\\.com$")

fun pesanEmailError(email: String, wajib: Boolean): String? {
    val e = email.trim()
    return when {
        e.isBlank() -> if (wajib) "Email wajib diisi" else null
        !e.lowercase().endsWith("@gmail.com") -> "Email harus berakhiran @gmail.com"
        !REGEX_EMAIL_GMAIL.matches(e.lowercase()) ->
            "Format email tidak valid, contoh nama@gmail.com"
        else -> null
    }
}

fun pesanUsernameError(username: String, wajib: Boolean): String? {
    val u = username.trim()
    return when {
        u.isBlank() -> if (wajib) "Nama pengguna wajib diisi" else null
        !u.all { it.isLetter() || it == ' ' } ->
            "Nama pengguna hanya boleh huruf, tanpa angka atau simbol"
        u.length < 3 -> "Nama pengguna minimal 3 karakter"
        u.length > 30 -> "Nama pengguna maksimal 30 karakter"
        else -> null
    }
}