package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.modeldata.*

interface RepositoryKatalog {
    suspend fun getHewan(): List<Hewan>
    suspend fun getHewanById(id: Int): Hewan
    suspend fun tambahHewan(data: HewanRequest)
    suspend fun updateHewan(id: Int, data: HewanRequest)
    suspend fun hapusHewan(id: Int)
}

class JaringanRepositoryKatalog(
    private val api: ServiceApiTernak
) : RepositoryKatalog {

    override suspend fun getHewan(): List<Hewan> = api.getHewan().data

    override suspend fun getHewanById(id: Int): Hewan =
        api.getHewanById(id).data ?: throw Exception("Hewan tidak ditemukan")

    override suspend fun tambahHewan(data: HewanRequest) {
        api.tambahHewan(data)
    }

    override suspend fun updateHewan(id: Int, data: HewanRequest) {
        api.updateHewan(id, data)
    }

    override suspend fun hapusHewan(id: Int) {
        api.hapusHewan(id)
    }
}