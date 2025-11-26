package com.recipescaler.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import com.recipescaler.domain.model.UnitSystem
import com.recipescaler.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

class SettingsDataStore(private val context: Context) {

    private val Context.dataStore: DataStore<UserPreferences> by dataStore(
        fileName = "user_preferences.json",
        serializer = UserPreferencesSerializer
    )

    val userPreferences: Flow<UserPreferences> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(UserPreferences())
            } else {
                throw exception
            }
        }

    suspend fun setTheme(theme: Int) {
        context.dataStore.updateData { prefs ->
            prefs.copy(theme = theme)
        }
    }

    suspend fun setUnitSystem(system: UnitSystem) {
        context.dataStore.updateData { prefs ->
            prefs.copy(defaultUnitSystem = system)
        }
    }

    suspend fun setPremium(isPremium: Boolean) {
        context.dataStore.updateData { prefs ->
            prefs.copy(isPremium = isPremium)
        }
    }
}

object UserPreferencesSerializer : Serializer<UserPreferences> {
    override val defaultValue: UserPreferences = UserPreferences()

    override suspend fun readFrom(input: InputStream): UserPreferences {
        return try {
            Json.decodeFromString(
                UserPreferences.serializer(),
                input.readBytes().decodeToString()
            )
        } catch (e: SerializationException) {
            defaultValue
        }
    }

    override suspend fun writeTo(t: UserPreferences, output: OutputStream) {
        output.write(
            Json.encodeToString(UserPreferences.serializer(), t)
                .encodeToByteArray()
        )
    }
}