package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.modeldata.*

interface RepositoryAuth {
    suspend fun login(email: String, password: String): LoginResponse
    suspend fun register(username: String, email: String, password: String): RegisterResponse
    suspend fun logout()
}

class JaringanRepositoryAuth(
    private val api: ServiceApiTernak,
    private val tokenManager: TokenManager
) : RepositoryAuth {

    override suspend fun login(email: String, password: String): LoginResponse {
        val res = api.login(LoginRequest(email, password))
        tokenManager.simpanSesi(res.token, res.user?.username ?: "", email)
        return res
    }

    override suspend fun register(
        username: String, email: String, password: String
    ): RegisterResponse = api.register(RegisterRequest(username, email, password))

    // JWT stateless: logout cukup menghapus token di aplikasi
    override suspend fun logout() = tokenManager.hapusSesi()
}