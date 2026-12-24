package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.secure.SecureKeyStore
import com.example.domain.model.BuiltInTones
import com.example.domain.model.ContextCategory
import com.example.domain.model.ContextProfileAssignment
import com.example.domain.model.GeminiModelOption
import com.example.domain.model.KeyboardInputMode
import com.example.domain.model.KeyboardPreferences
import com.example.domain.model.KeyboardThemeMode
import com.example.domain.model.LanguageOption
import com.example.domain.model.PrivacySettings
import com.example.domain.model.ProviderConnectionState
import com.example.domain.model.ProviderErrorType
import com.example.domain.model.ProviderType
import com.example.domain.model.TechnicalErrorEntry
import com.example.domain.model.ToneProfile
import com.example.domain.model.WritingSample
import com.example.domain.model.WritingStyleProfile
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.appDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "abhi_keyboard_prefs")

data class AppUserState(
  val onboardingCompleted: Boolean = false,
  val localDisplayName: String = "",
  val selectedProvider: ProviderType = ProviderType.GEMINI,
  val selectedGeminiModel: GeminiModelOption = GeminiModelOption.GEMINI_3_5_FLASH_LITE,
  val customGeminiModelId: String? = null,
  val customGeminiModelDisplayName: String? = null,
  val preferredOutputLanguage: LanguageOption = LanguageOption.AUTO,
  val activeToneId: String = "tone_friendly",
  val activeContextCategory: ContextCategory = ContextCategory.GENERAL,
  val activeWritingProfileId: String? = null,
  val writingStyleGlobalEnabled: Boolean = true,
  val customTones: List<ToneProfile> = emptyList(),
  val writingProfiles: List<WritingStyleProfile> = emptyList(),
  val contextAssignments: List<ContextProfileAssignment> = defaultContextAssignments(),
  val privacySettings: PrivacySettings = PrivacySettings(),
  val keyboardPreferences: KeyboardPreferences = KeyboardPreferences(),
  val recentErrors: List<TechnicalErrorEntry> = emptyList(),
  val providerConnectionState: ProviderConnectionState = ProviderConnectionState.NotConfigured,
) {
  val activeModelId: String
    get() = customGeminiModelId?.takeIf { it.isNotBlank() } ?: selectedGeminiModel.modelId

  val activeModelDisplayName: String
    get() =
      customGeminiModelDisplayName?.takeIf {
        !customGeminiModelId.isNullOrBlank() && it.isNotBlank()
      } ?: customGeminiModelId?.takeIf { it.isNotBlank() } ?: selectedGeminiModel.displayName

  val allTones: List<ToneProfile>
    get() = BuiltInTones.defaults + customTones

  val activeTone: ToneProfile
    get() = allTones.firstOrNull { it.id == activeToneId } ?: BuiltInTones.defaults.first()

  val activeWritingProfile: WritingStyleProfile?
    get() =
      if (!writingStyleGlobalEnabled) null
      else writingProfiles.firstOrNull { it.id == activeWritingProfileId && it.isEnabled }
}

private fun defaultContextAssignments(): List<ContextProfileAssignment> =
  listOf(
    ContextProfileAssignment(ContextCategory.GENERAL, "tone_friendly"),
    ContextProfileAssignment(ContextCategory.FRIENDS, "tone_funny"),
    ContextProfileAssignment(ContextCategory.STUDY_GROUP, "tone_short_direct"),
    ContextProfileAssignment(ContextCategory.PROFESSIONAL, "tone_professional"),
  )

class AppPreferencesRepository(
  private val context: Context,
  private val secureKeyStore: SecureKeyStore,
) {
  private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

  private val toneListAdapter =
    moshi.adapter<List<ToneProfile>>(
      Types.newParameterizedType(List::class.java, ToneProfile::class.java)
    )
  private val writingProfileListAdapter =
    moshi.adapter<List<WritingStyleProfile>>(
      Types.newParameterizedType(List::class.java, WritingStyleProfile::class.java)
    )
  private val contextAssignmentAdapter =
    moshi.adapter<List<ContextProfileAssignment>>(
      Types.newParameterizedType(List::class.java, ContextProfileAssignment::class.java)
    )
  private val privacyAdapter = moshi.adapter(PrivacySettings::class.java)
  private val keyboardAdapter = moshi.adapter(KeyboardPreferences::class.java)
  private val errorListAdapter =
    moshi.adapter<List<TechnicalErrorEntry>>(
      Types.newParameterizedType(List::class.java, TechnicalErrorEntry::class.java)
    )

  private val _connectionState =
    MutableStateFlow<ProviderConnectionState>(initialConnectionState())
  val connectionState: StateFlow<ProviderConnectionState> = _connectionState.asStateFlow()

  private fun initialConnectionState(): ProviderConnectionState {
    val masked = secureKeyStore.getMaskedGeminiKey()
    return if (masked != null) {
      ProviderConnectionState.KeySavedUntested(masked)
    } else {
      ProviderConnectionState.NotConfigured
    }
  }

  val appState: Flow<AppUserState> =
    combine(context.appDataStore.data, _connectionState) { prefs, connState ->
      val customTones =
        prefs[KEY_CUSTOM_TONES]?.let { runCatching { toneListAdapter.fromJson(it) }.getOrNull() }
          ?: emptyList()
      val writingProfiles =
        prefs[KEY_WRITING_PROFILES]?.let {
          runCatching { writingProfileListAdapter.fromJson(it) }.getOrNull()
        } ?: emptyList()
      val assignments =
        prefs[KEY_CONTEXT_ASSIGNMENTS]?.let {
          runCatching { contextAssignmentAdapter.fromJson(it) }.getOrNull()
        } ?: defaultContextAssignments()
      val privacy =
        prefs[KEY_PRIVACY_SETTINGS]?.let {
          runCatching { privacyAdapter.fromJson(it) }.getOrNull()
        } ?: PrivacySettings()
      val keyboard =
        prefs[KEY_KEYBOARD_PREFS]?.let {
          runCatching { keyboardAdapter.fromJson(it) }.getOrNull()
        } ?: KeyboardPreferences()
      val errors =
        prefs[KEY_RECENT_ERRORS]?.let {
          runCatching { errorListAdapter.fromJson(it) }.getOrNull()
        } ?: emptyList()

      val selectedProvider =
        prefs[KEY_PROVIDER]?.let { name -> ProviderType.entries.firstOrNull { it.name == name } }
          ?: ProviderType.GEMINI

      val storedModelId = prefs[KEY_GEMINI_MODEL]
      val selectedModel = GeminiModelOption.fromIdOrLegacy(storedModelId)
      val customModelId =
        prefs[KEY_CUSTOM_GEMINI_MODEL_ID]?.takeIf {
          it.isNotBlank() && !GeminiModelOption.isLegacyDeprecatedId(it)
        }
      val customModelName =
        prefs[KEY_CUSTOM_GEMINI_MODEL_NAME]?.takeIf { customModelId != null && it.isNotBlank() }
      val effectiveModelId = customModelId ?: selectedModel.modelId

      val outputLanguage =
        prefs[KEY_OUTPUT_LANGUAGE]?.let { name ->
          LanguageOption.entries.firstOrNull { it.name == name }
        } ?: LanguageOption.AUTO

      val activeCategory =
        prefs[KEY_ACTIVE_CONTEXT]?.let { name ->
          ContextCategory.entries.firstOrNull { it.name == name }
        } ?: ContextCategory.GENERAL

      // Sync tested state if persisted and key still exists
      val lastTestedAt = prefs[KEY_LAST_TESTED_AT] ?: 0L
      val lastTestedModel = prefs[KEY_LAST_TESTED_MODEL]
      val effectiveConnectionState =
        when {
          selectedProvider == ProviderType.OPENAI ->
            ProviderConnectionState.Error(
              ProviderErrorType.BACKEND_UNCONFIGURED,
              "OpenAI requires a configured backend proxy with server-side credentials.",
            )
          !secureKeyStore.hasGeminiKey() -> ProviderConnectionState.NotConfigured
          connState is ProviderConnectionState.KeySavedUntested &&
            lastTestedAt > 0L &&
            (lastTestedModel == effectiveModelId ||
              lastTestedModel?.startsWith("$effectiveModelId →") == true) ->
            ProviderConnectionState.Connected(lastTestedModel ?: effectiveModelId, lastTestedAt)
          else -> connState
        }

      AppUserState(
        onboardingCompleted = prefs[KEY_ONBOARDING_DONE] ?: false,
        localDisplayName = prefs[KEY_LOCAL_DISPLAY_NAME] ?: "",
        selectedProvider = selectedProvider,
        selectedGeminiModel = selectedModel,
        customGeminiModelId = customModelId,
        customGeminiModelDisplayName = customModelName,
        preferredOutputLanguage = outputLanguage,
        activeToneId = prefs[KEY_ACTIVE_TONE_ID] ?: "tone_friendly",
        activeContextCategory = activeCategory,
        activeWritingProfileId = prefs[KEY_ACTIVE_WRITING_PROFILE_ID],
        writingStyleGlobalEnabled = prefs[KEY_WRITING_STYLE_ENABLED] ?: true,
        customTones = customTones,
        writingProfiles = writingProfiles,
        contextAssignments = assignments,
        privacySettings = privacy,
        keyboardPreferences = keyboard,
        recentErrors = errors,
        providerConnectionState = effectiveConnectionState,
      )
    }

  suspend fun getCurrentState(): AppUserState = appState.first()

  suspend fun setOnboardingCompleted(completed: Boolean) {
    context.appDataStore.edit { it[KEY_ONBOARDING_DONE] = completed }
  }

  suspend fun setLocalDisplayName(name: String) {
    context.appDataStore.edit { it[KEY_LOCAL_DISPLAY_NAME] = name.trim() }
  }

  suspend fun setSelectedProvider(provider: ProviderType) {
    context.appDataStore.edit { it[KEY_PROVIDER] = provider.name }
    refreshKeyConnectionState()
  }

  suspend fun setSelectedGeminiModel(model: GeminiModelOption) {
    context.appDataStore.edit {
      it[KEY_GEMINI_MODEL] = model.modelId
      it.remove(KEY_CUSTOM_GEMINI_MODEL_ID)
      it.remove(KEY_CUSTOM_GEMINI_MODEL_NAME)
      it.remove(KEY_LAST_TESTED_AT)
      it.remove(KEY_LAST_TESTED_MODEL)
    }
    refreshKeyConnectionState()
  }

  suspend fun setCustomGeminiModel(modelId: String, displayName: String) {
    val cleanId = modelId.removePrefix("models/").trim()
    if (cleanId.isEmpty()) return
    val preset = GeminiModelOption.entries.firstOrNull { it.modelId == cleanId }
    if (preset != null) {
      setSelectedGeminiModel(preset)
      return
    }
    context.appDataStore.edit {
      it[KEY_CUSTOM_GEMINI_MODEL_ID] = cleanId
      it[KEY_CUSTOM_GEMINI_MODEL_NAME] = displayName.trim().ifBlank { cleanId }
      it.remove(KEY_LAST_TESTED_AT)
      it.remove(KEY_LAST_TESTED_MODEL)
    }
    refreshKeyConnectionState()
  }

  suspend fun setPreferredOutputLanguage(language: LanguageOption) {
    context.appDataStore.edit { it[KEY_OUTPUT_LANGUAGE] = language.name }
  }

  suspend fun setActiveTone(toneId: String) {
    context.appDataStore.edit { it[KEY_ACTIVE_TONE_ID] = toneId }
  }

  suspend fun setActiveContextCategory(category: ContextCategory) {
    context.appDataStore.edit { prefs ->
      prefs[KEY_ACTIVE_CONTEXT] = category.name
      val assignments =
        prefs[KEY_CONTEXT_ASSIGNMENTS]?.let {
          runCatching { contextAssignmentAdapter.fromJson(it) }.getOrNull()
        } ?: defaultContextAssignments()
      val assignedToneId = assignments.firstOrNull { it.category == category }?.toneId
      if (assignedToneId != null) {
        prefs[KEY_ACTIVE_TONE_ID] = assignedToneId
      }
    }
  }

  suspend fun assignToneToContext(category: ContextCategory, toneId: String) {
    context.appDataStore.edit { prefs ->
      val current =
        prefs[KEY_CONTEXT_ASSIGNMENTS]?.let {
          runCatching { contextAssignmentAdapter.fromJson(it) }.getOrNull()
        } ?: defaultContextAssignments()
      val updated =
        current.filterNot { it.category == category } +
          ContextProfileAssignment(category, toneId)
      prefs[KEY_CONTEXT_ASSIGNMENTS] = contextAssignmentAdapter.toJson(updated)
    }
  }

  suspend fun saveCustomTone(tone: ToneProfile) {
    context.appDataStore.edit { prefs ->
      val current =
        prefs[KEY_CUSTOM_TONES]?.let { runCatching { toneListAdapter.fromJson(it) }.getOrNull() }
          ?: emptyList()
      val updated =
        if (current.any { it.id == tone.id }) {
          current.map { if (it.id == tone.id) tone else it }
        } else {
          current + tone
        }
      prefs[KEY_CUSTOM_TONES] = toneListAdapter.toJson(updated)
    }
  }

  suspend fun deleteCustomTone(toneId: String) {
    context.appDataStore.edit { prefs ->
      val current =
        prefs[KEY_CUSTOM_TONES]?.let { runCatching { toneListAdapter.fromJson(it) }.getOrNull() }
          ?: emptyList()
      val updated = current.filterNot { it.id == toneId }
      prefs[KEY_CUSTOM_TONES] = toneListAdapter.toJson(updated)
      if (prefs[KEY_ACTIVE_TONE_ID] == toneId) {
        prefs[KEY_ACTIVE_TONE_ID] = "tone_friendly"
      }
    }
  }

  suspend fun setWritingStyleGlobalEnabled(enabled: Boolean) {
    context.appDataStore.edit { it[KEY_WRITING_STYLE_ENABLED] = enabled }
  }

  suspend fun setActiveWritingProfile(profileId: String?) {
    context.appDataStore.edit { prefs ->
      if (profileId == null) prefs.remove(KEY_ACTIVE_WRITING_PROFILE_ID)
      else prefs[KEY_ACTIVE_WRITING_PROFILE_ID] = profileId
    }
  }

  suspend fun saveWritingProfile(profile: WritingStyleProfile) {
    context.appDataStore.edit { prefs ->
      val current =
        prefs[KEY_WRITING_PROFILES]?.let {
          runCatching { writingProfileListAdapter.fromJson(it) }.getOrNull()
        } ?: emptyList()
      val updated =
        if (current.any { it.id == profile.id }) {
          current.map { if (it.id == profile.id) profile else it }
        } else {
          current + profile
        }
      prefs[KEY_WRITING_PROFILES] = writingProfileListAdapter.toJson(updated)
      if (prefs[KEY_ACTIVE_WRITING_PROFILE_ID] == null) {
        prefs[KEY_ACTIVE_WRITING_PROFILE_ID] = profile.id
      }
    }
  }

  suspend fun deleteWritingProfile(profileId: String) {
    context.appDataStore.edit { prefs ->
      val current =
        prefs[KEY_WRITING_PROFILES]?.let {
          runCatching { writingProfileListAdapter.fromJson(it) }.getOrNull()
        } ?: emptyList()
      val updated = current.filterNot { it.id == profileId }
      prefs[KEY_WRITING_PROFILES] = writingProfileListAdapter.toJson(updated)
      if (prefs[KEY_ACTIVE_WRITING_PROFILE_ID] == profileId) {
        val nextId = updated.firstOrNull()?.id
        if (nextId != null) prefs[KEY_ACTIVE_WRITING_PROFILE_ID] = nextId
        else prefs.remove(KEY_ACTIVE_WRITING_PROFILE_ID)
      }
    }
  }

  suspend fun clearAllWritingProfiles() {
    context.appDataStore.edit { prefs ->
      prefs.remove(KEY_WRITING_PROFILES)
      prefs.remove(KEY_ACTIVE_WRITING_PROFILE_ID)
    }
  }

  suspend fun updatePrivacySettings(transform: (PrivacySettings) -> PrivacySettings) {
    context.appDataStore.edit { prefs ->
      val current =
        prefs[KEY_PRIVACY_SETTINGS]?.let {
          runCatching { privacyAdapter.fromJson(it) }.getOrNull()
        } ?: PrivacySettings()
      prefs[KEY_PRIVACY_SETTINGS] = privacyAdapter.toJson(transform(current))
    }
  }

  suspend fun updateKeyboardPreferences(transform: (KeyboardPreferences) -> KeyboardPreferences) {
    context.appDataStore.edit { prefs ->
      val current =
        prefs[KEY_KEYBOARD_PREFS]?.let {
          runCatching { keyboardAdapter.fromJson(it) }.getOrNull()
        } ?: KeyboardPreferences()
      prefs[KEY_KEYBOARD_PREFS] = keyboardAdapter.toJson(transform(current))
    }
  }

  suspend fun saveGeminiApiKey(key: String) {
    secureKeyStore.saveGeminiKey(key)
    context.appDataStore.edit {
      it.remove(KEY_LAST_TESTED_AT)
      it.remove(KEY_LAST_TESTED_MODEL)
    }
    refreshKeyConnectionState()
  }

  suspend fun removeGeminiApiKey() {
    secureKeyStore.clearGeminiKey()
    context.appDataStore.edit {
      it.remove(KEY_LAST_TESTED_AT)
      it.remove(KEY_LAST_TESTED_MODEL)
    }
    _connectionState.value = ProviderConnectionState.NotConfigured
  }

  fun setConnectionTesting() {
    _connectionState.value = ProviderConnectionState.Testing
  }

  suspend fun recordConnectionSuccess(modelId: String) {
    val now = System.currentTimeMillis()
    context.appDataStore.edit {
      it[KEY_LAST_TESTED_AT] = now
      it[KEY_LAST_TESTED_MODEL] = modelId
    }
    _connectionState.value = ProviderConnectionState.Connected(modelId, now)
  }

  suspend fun recordConnectionError(
    errorType: ProviderErrorType,
    message: String,
    modelId: String,
  ) {
    context.appDataStore.edit {
      it.remove(KEY_LAST_TESTED_AT)
      it.remove(KEY_LAST_TESTED_MODEL)
    }
    _connectionState.value = ProviderConnectionState.Error(errorType, message)
    logTechnicalError("Gemini", modelId, message)
  }

  suspend fun logTechnicalError(provider: String, model: String, summary: String) {
    val currentPrivacy = getCurrentState().privacySettings
    if (!currentPrivacy.storeTechnicalErrorHistory) return
    context.appDataStore.edit { prefs ->
      val existing =
        prefs[KEY_RECENT_ERRORS]?.let {
          runCatching { errorListAdapter.fromJson(it) }.getOrNull()
        } ?: emptyList()
      val entry =
        TechnicalErrorEntry(
          id = "err_${System.currentTimeMillis()}",
          timestampMs = System.currentTimeMillis(),
          provider = provider,
          model = model,
          errorSummary = summary.take(160),
        )
      val trimmed = (listOf(entry) + existing).take(15)
      prefs[KEY_RECENT_ERRORS] = errorListAdapter.toJson(trimmed)
    }
  }

  suspend fun clearLocalAiData() {
    context.appDataStore.edit { prefs ->
      prefs.remove(KEY_RECENT_ERRORS)
      prefs.remove(KEY_LAST_TESTED_AT)
      prefs.remove(KEY_LAST_TESTED_MODEL)
    }
  }

  fun getMaskedGeminiKey(): String? = secureKeyStore.getMaskedGeminiKey()

  fun getRawGeminiKey(): String? = secureKeyStore.getGeminiKey()

  private fun refreshKeyConnectionState() {
    val masked = secureKeyStore.getMaskedGeminiKey()
    _connectionState.value =
      if (masked != null) {
        ProviderConnectionState.KeySavedUntested(masked)
      } else {
        ProviderConnectionState.NotConfigured
      }
  }

  private companion object {
    val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_completed")
    val KEY_LOCAL_DISPLAY_NAME = stringPreferencesKey("local_display_name")
    val KEY_PROVIDER = stringPreferencesKey("selected_provider")
    val KEY_GEMINI_MODEL = stringPreferencesKey("selected_gemini_model")
    val KEY_CUSTOM_GEMINI_MODEL_ID = stringPreferencesKey("custom_gemini_model_id")
    val KEY_CUSTOM_GEMINI_MODEL_NAME = stringPreferencesKey("custom_gemini_model_name")
    val KEY_OUTPUT_LANGUAGE = stringPreferencesKey("preferred_output_language")
    val KEY_ACTIVE_TONE_ID = stringPreferencesKey("active_tone_id")
    val KEY_ACTIVE_CONTEXT = stringPreferencesKey("active_context_category")
    val KEY_ACTIVE_WRITING_PROFILE_ID = stringPreferencesKey("active_writing_profile_id")
    val KEY_WRITING_STYLE_ENABLED = booleanPreferencesKey("writing_style_global_enabled")
    val KEY_CUSTOM_TONES = stringPreferencesKey("custom_tones_json")
    val KEY_WRITING_PROFILES = stringPreferencesKey("writing_profiles_json")
    val KEY_CONTEXT_ASSIGNMENTS = stringPreferencesKey("context_assignments_json")
    val KEY_PRIVACY_SETTINGS = stringPreferencesKey("privacy_settings_json")
    val KEY_KEYBOARD_PREFS = stringPreferencesKey("keyboard_prefs_json")
    val KEY_RECENT_ERRORS = stringPreferencesKey("recent_errors_json")
    val KEY_LAST_TESTED_AT = longPreferencesKey("last_tested_at")
    val KEY_LAST_TESTED_MODEL = stringPreferencesKey("last_tested_model")
  }
}
