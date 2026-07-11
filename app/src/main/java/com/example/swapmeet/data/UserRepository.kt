package com.example.swapmeet.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.swapmeet.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserRepository(private val dataStore: DataStore<Preferences>) {

    private val USER_ID = stringPreferencesKey("user_id")
    private val USER_NAME = stringPreferencesKey("user_name")
    private val USER_EMAIL = stringPreferencesKey("user_email")
    private val USER_PHONE = stringPreferencesKey("user_phone")

    val userFlow: Flow<User?> = dataStore.data.map { prefs ->
        val id = prefs[USER_ID] ?: return@map null
        val name = prefs[USER_NAME] ?: return@map null
        val email = prefs[USER_EMAIL] ?: return@map null
        User(
            id = id,
            name = name,
            email = email,
            phone = prefs[USER_PHONE] ?: "",
        )
    }

    suspend fun signIn(name: String, email: String, phone: String): User {
        val id = java.util.UUID.randomUUID().toString()
        dataStore.edit { prefs ->
            prefs[USER_ID] = id
            prefs[USER_NAME] = name
            prefs[USER_EMAIL] = email
            prefs[USER_PHONE] = phone
        }
        return User(id = id, name = name, email = email, phone = phone)
    }

    suspend fun updateProfile(name: String, email: String, phone: String) {
        dataStore.edit { prefs ->
            prefs[USER_NAME] = name
            prefs[USER_EMAIL] = email
            prefs[USER_PHONE] = phone
        }
    }

    suspend fun signOut() {
        dataStore.edit { it.clear() }
    }
}
