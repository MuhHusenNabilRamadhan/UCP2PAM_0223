package com.example.ternakku

import android.app.Application
import com.example.ternakku.repositori.ContainerApp
import com.example.ternakku.repositori.DefaultContainerApp

class AplikasiTernak : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}