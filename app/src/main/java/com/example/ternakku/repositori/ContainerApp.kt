package com.example.ternakku.repositori

import android.content.Context
import com.example.ternakku.apiservice.AuthInterceptor
import com.example.ternakku.apiservice.ServiceApiTernak
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

interface ContainerApp {
    val tokenManager: TokenManager
    val repositoryAuth: RepositoryAuth
    val repositoryKatalog: RepositoryKatalog
}

class DefaultContainerApp(context: Context) : ContainerApp {

    // GANTI sesuai backend. Wajib diakhiri "/".
    // Emulator + backend lokal : "http://10.0.2.2:3000/api/v1/"
    // Backend di-deploy (Vercel): "https://nama-project.vercel.app/api/v1/"
    private val baseUrl = "http://10.0.2.2:3000/api/v1/"

    override val tokenManager = TokenManager(context.applicationContext)

    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor { tokenManager.getTokenBlocking() })
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val api: ServiceApiTernak = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttp)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ServiceApiTernak::class.java)

    override val repositoryAuth: RepositoryAuth =
        JaringanRepositoryAuth(api, tokenManager)

    override val repositoryKatalog: RepositoryKatalog =
        JaringanRepositoryKatalog(api)
}