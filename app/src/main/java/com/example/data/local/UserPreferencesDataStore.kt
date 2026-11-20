package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.AudienceGroup
import com.example.model.SkillLevel
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.smartLifePreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "smart_life_preferences"
)

data class UserPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val audience: AudienceGroup = AudienceGroup.ALL_AGES,
    val preferredLevel: SkillLevel = SkillLevel.BEGINNER,
    val favouriteSubjects: Set<String> = emptySet(),
    val parentalConsentConfirmed: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val largeTextEnabled: Boolean = false,
    val learnerName: String = "Learner"
)

class UserPreferencesDataStore(private val context: Context) {

    private object Keys {
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val AUDIENCE_ID = stringPreferencesKey("audience_id")
        val PREFERRED_LEVEL = stringPreferencesKey("preferred_level")
        val FAVOURITE_SUBJECTS = stringSetPreferencesKey("favourite_subjects")
        val PARENTAL_CONSENT_CONFIRMED = booleanPreferencesKey("parental_consent_confirmed")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LARGE_TEXT = booleanPreferencesKey("large_text_enabled")
        val LEARNER_NAME = stringPreferencesKey("learner_name")
    }

    val preferencesFlow: Flow<UserPreferences> = context.smartLifePreferencesDataStore.data.map { prefs ->
        val levelId = prefs[Keys.PREFERRED_LEVEL]
        val level = SkillLevel.entries.firstOrNull { it.id == levelId } ?: SkillLevel.BEGINNER
        UserPreferences(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE]),
            audience = AudienceGroup.fromId(prefs[Keys.AUDIENCE_ID]),
            preferredLevel = level,
            favouriteSubjects = prefs[Keys.FAVOURITE_SUBJECTS] ?: emptySet(),
            parentalConsentConfirmed = prefs[Keys.PARENTAL_CONSENT_CONFIRMED] ?: false,
            themeMode = ThemeMode.fromId(prefs[Keys.THEME_MODE]),
            largeTextEnabled = prefs[Keys.LARGE_TEXT] ?: false,
            learnerName = prefs[Keys.LEARNER_NAME]?.takeIf { it.isNotBlank() } ?: "Learner"
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.smartLifePreferencesDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = language.code
        }
    }

    suspend fun setAudience(audience: AudienceGroup) {
        context.smartLifePreferencesDataStore.edit { prefs ->
            prefs[Keys.AUDIENCE_ID] = audience.id
            if (audience != AudienceGroup.CHILDREN) {
                prefs[Keys.PARENTAL_CONSENT_CONFIRMED] = false
            }
        }
    }

    suspend fun setPreferredLevel(level: SkillLevel) {
        context.smartLifePreferencesDataStore.edit { prefs ->
            prefs[Keys.PREFERRED_LEVEL] = level.id
        }
    }

    suspend fun setFavouriteSubjects(subjectIds: Set<String>) {
        context.smartLifePreferencesDataStore.edit { prefs ->
            prefs[Keys.FAVOURITE_SUBJECTS] = subjectIds.take(16).toSet()
        }
    }

    suspend fun toggleFavouriteSubject(subjectId: String) {
        context.smartLifePreferencesDataStore.edit { prefs ->
            val current = prefs[Keys.FAVOURITE_SUBJECTS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(subjectId)) {
                current.remove(subjectId)
            }
            prefs[Keys.FAVOURITE_SUBJECTS] = current.take(16).toSet()
        }
    }

    suspend fun setParentalConsentConfirmed(confirmed: Boolean) {
        context.smartLifePreferencesDataStore.edit { prefs ->
            prefs[Keys.PARENTAL_CONSENT_CONFIRMED] = confirmed
        }
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        context.smartLifePreferencesDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.id
        }
    }

    suspend fun setLargeTextEnabled(enabled: Boolean) {
        context.smartLifePreferencesDataStore.edit { prefs ->
            prefs[Keys.LARGE_TEXT] = enabled
        }
    }

    suspend fun setLearnerName(name: String) {
        context.smartLifePreferencesDataStore.edit { prefs ->
            prefs[Keys.LEARNER_NAME] = name.trim().ifBlank { "Learner" }
        }
    }

    suspend fun applyCloudProfilePreferences(
        learnerName: String,
        language: AppLanguage,
        preferredLevel: SkillLevel,
        audience: AudienceGroup,
        favouriteSubjects: Set<String>,
        parentalConsentConfirmed: Boolean,
        largeTextEnabled: Boolean,
        themeMode: ThemeMode
    ) {
        context.smartLifePreferencesDataStore.edit { prefs ->
            prefs[Keys.LEARNER_NAME] = learnerName.trim().ifBlank { "Learner" }
            prefs[Keys.LANGUAGE_CODE] = language.code
            prefs[Keys.PREFERRED_LEVEL] = preferredLevel.id
            prefs[Keys.AUDIENCE_ID] = audience.id
            prefs[Keys.FAVOURITE_SUBJECTS] = favouriteSubjects.take(16).toSet()
            prefs[Keys.PARENTAL_CONSENT_CONFIRMED] = parentalConsentConfirmed
            prefs[Keys.LARGE_TEXT] = largeTextEnabled
            prefs[Keys.THEME_MODE] = themeMode.id
        }
    }

    suspend fun resetProfileSettings() {
        context.smartLifePreferencesDataStore.edit { prefs ->
            prefs[Keys.LEARNER_NAME] = "Learner"
            prefs[Keys.AUDIENCE_ID] = AudienceGroup.ALL_AGES.id
            prefs[Keys.PREFERRED_LEVEL] = SkillLevel.BEGINNER.id
            prefs[Keys.FAVOURITE_SUBJECTS] = emptySet()
            prefs[Keys.PARENTAL_CONSENT_CONFIRMED] = false
        }
    }
}
