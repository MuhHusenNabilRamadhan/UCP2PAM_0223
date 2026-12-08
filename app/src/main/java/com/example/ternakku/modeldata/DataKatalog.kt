package com.example.ternakku.modeldata

import com.google.gson.annotations.SerializedName

data class Hewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Int = 0,
    val status: String = "tersedia"
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

// State form untuk Entry dan Edit (semua String agar mudah diikat ke TextField)
data class DetailHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia"
)

fun Hewan.toDetailHewan() = DetailHewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir ?: "",
    harga = harga.toString(),
    status = status
)

fun DetailHewan.toHewanRequest() = HewanRequest(
    nama = nama.trim(),
    jenis = jenis.trim(),
    tanggalLahir = tanggalLahir.trim().ifBlank { null },
    harga = harga.toIntOrNull() ?: 0,
    status = status
)