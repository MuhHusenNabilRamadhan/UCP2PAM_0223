package com.example.ternakku.repositori

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore by preferencesDataStore(name = "ternakku_prefs")

class TokenManager(private val context: Context) {

    private val keyToken = stringPreferencesKey("jwt_token")
    private val keyUsername = stringPreferencesKey("username")
    private val keyEmail = stringPreferencesKey("email")

    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[keyToken] }
    val usernameFlow: Flow<String?> = context.dataStore.data.map { it[keyUsername] }
    val emailFlow: Flow<String?> = context.dataStore.data.map { it[keyEmail] }

    suspend fun simpanSesi(token: String, username: String, email: String) {
        context.dataStore.edit {
            it[keyToken] = token
            it[keyUsername] = username
            it[keyEmail] = email
        }
    }

    suspend fun hapusSesi() {
        context.dataStore.edit { it.clear() }
    }

    suspend fun getToken(): String? = context.dataStore.data.first()[keyToken]

    fun getTokenBlocking(): String? = runBlocking { getToken() }
}