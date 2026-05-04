package com.example.faculty.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


val  Context.dataStore by preferencesDataStore("user_prefs")

class TokenManager(private val context: Context) {

    companion object {
      val TOKEN_KEY = stringPreferencesKey("auth_token")
    }

    suspend fun saveToken(token: String){
        context.dataStore.edit {
            prefs -> prefs[TOKEN_KEY] = token
        }
    }

    fun getToken(): Flow<String?> {
           return context.dataStore.data.map {
               prefs -> prefs[TOKEN_KEY]
           }
    }

    suspend fun clearToken(){
        context.dataStore.edit {
            prefs -> prefs.remove(TOKEN_KEY)
        }
    }
}