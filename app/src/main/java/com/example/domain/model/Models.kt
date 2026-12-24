package com.example.domain.model

import com.squareup.moshi.JsonClass

enum class LanguageOption(val label: String, val shortLabel: String) {
  AUTO("Auto-detect", "Auto"),
  ENGLISH("English", "EN"),
  HINDI("Hindi (Devanagari)", "HI"),
  HINGLISH("Hinglish (Hindi + English)", "Hinglish"),
  MIXED("Mixed Hindi-English", "Mixed"),
}

enum class KeyboardInputMode(val label: String, val shortTag: String) {
  ENGLISH("English QWERTY", "EN"),
  HINGLISH("Hinglish", "HING"),
  HINDI("Hindi (Devanagari)", "HI"),
}

enum class KeyboardThemeMode(val label: String) {
  LIGHT("Soft Light"),
  DARK("Obsidian Dark"),
  SYSTEM("Follow System"),
}

enum class ProviderType(val displayName: String) {
  GEMINI("Google Gemini (BYOK)"),
  OPENAI("OpenAI (Backend Proxy)"),
}

enum class GeminiModelOption(
  val modelId: String,
  val displayName: String,
  val tierLabel: String,
  val summary: String,
) {
  GEMINI_3_5_FLASH_LITE(
    modelId = "gemini-3.5-flash-lite",
    displayName = "Gemini 3.5 Flash-Lite",
    tierLabel = "Default · Free tier",
    summary = "Lowest latency & free-tier eligible. Replaces deprecated 2.0/2.5 Flash for fast typing replies.",
  ),
  GEMINI_3_8_FLASH(
    modelId = "gemini-3.8-flash",
    displayName = "Gemini 3.8 Flash",
    tierLabel = "Free tier",
    summary = "Higher intelligence & free-tier eligible. Replaces deprecated 2.5 Pro for nuanced tone & translation.",
  ),
  GEMINI_4_HYDROGEN(
    modelId = "gemini-4-hydrogen",
    displayName = "Gemini 4 Hydrogen",
    tierLabel = "Gemini 4",
    summary = "Latest fast Gemini 4 model with 1M context. Availability & billing depend on your AI Studio tier.",
  );

  companion object {
    fun fromIdOrLegacy(id: String?): GeminiModelOption =
      when (id?.trim()) {
        "gemini-3.5-flash-lite",
        "gemini-2.5-flash",
        "gemini-2.0-flash",
        "gemini-2.0-flash-001",
        "gemini-2.0-flash-lite" -> GEMINI_3_5_FLASH_LITE
        "gemini-3.8-flash",
        "gemini-2.5-pro" -> GEMINI_3_8_FLASH
        "gemini-4-hydrogen" -> GEMINI_4_HYDROGEN
        else -> GEMINI_3_5_FLASH_LITE
      }

    fun isLegacyDeprecatedId(id: String?): Boolean =
      id?.trim() in
        setOf(
          "gemini-2.0-flash",
          "gemini-2.0-flash-001",
          "gemini-2.0-flash-lite",
          "gemini-2.5-flash",
          "gemini-2.5-pro",
        )
  }
}

data class DiscoveredGeminiModel(
  val modelId: String,
  val displayName: String,
  val description: String,
  val inputTokenLimit: Int? = null,
  val outputTokenLimit: Int? = null,
)

enum class ProviderErrorType {
  INVALID_KEY,
  QUOTA_EXCEEDED,
  MODEL_UNAVAILABLE,
  NETWORK_ERROR,
  MALFORMED_RESPONSE,
  BACKEND_UNCONFIGURED,
  PRIVACY_BLOCKED,
}

sealed interface ProviderConnectionState {
  data object NotConfigured : ProviderConnectionState

  data class KeySavedUntested(val maskedKey: String) : ProviderConnectionState

  data object Testing : ProviderConnectionState

  data class Connected(val modelId: String, val testedAtEpochMs: Long) : ProviderConnectionState

  data class Error(val errorType: ProviderErrorType, val message: String) : ProviderConnectionState
}

enum class EmojiPreference(val label: String) {
  NONE("None"),
  SUBTLE("Subtle (1–2)"),
  EXPRESSIVE("Expressive"),
}

enum class ReplyLength(val label: String) {
  SHORT("Short"),
  MEDIUM("Balanced"),
  DETAILED("Detailed"),
}

enum class ContextCategory(val label: String) {
  GENERAL("General"),
  FRIENDS("Friends"),
  STUDY_GROUP("Study Group"),
  PROFESSIONAL("Professional"),
}

@JsonClass(generateAdapter = true)
data class ToneProfile(
  val id: String,
  val name: String,
  val description: String,
  val isBuiltIn: Boolean,
  val preferredLanguage: LanguageOption = LanguageOption.AUTO,
  val humourLevel: Float = 0.3f,
  val formalityLevel: Float = 0.4f,
  val emojiPreference: EmojiPreference = EmojiPreference.SUBTLE,
  val replyLength: ReplyLength = ReplyLength.MEDIUM,
  val vocabularyPreference: String = "Natural conversational",
  val sampleMessages: List<String> = emptyList(),
  val customInstructions: String = "",
  val contextCategory: ContextCategory = ContextCategory.GENERAL,
)

@JsonClass(generateAdapter = true)
data class WritingSample(
  val id: String,
  val text: String,
  val selected: Boolean = true,
  val createdAtMs: Long = System.currentTimeMillis(),
)

@JsonClass(generateAdapter = true)
data class WritingStyleProfile(
  val id: String,
  val name: String,
  val samples: List<WritingSample> = emptyList(),
  val sentenceLengthNote: String = "Medium, conversational sentences",
  val hinglishMixingPattern: String = "Natural Hindi-English mix where fitting",
  val emojiHabits: String = "Occasional warm emoji",
  val commonExpressions: String = "",
  val punctuationStyle: String = "Relaxed, clean punctuation",
  val formalityNote: String = "Approachable and casual",
  val humourNote: String = "Light observational humour",
  val isEnabled: Boolean = true,
)

@JsonClass(generateAdapter = true)
data class PrivacySettings(
  val privacyModeEnabled: Boolean = false,
  val aiFeaturesEnabled: Boolean = true,
  val allowSurroundingTextContext: Boolean = true,
  val requireExplicitConsentBeforeSend: Boolean = true,
  val storeTechnicalErrorHistory: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class KeyboardPreferences(
  val activeInputMode: KeyboardInputMode = KeyboardInputMode.ENGLISH,
  val showAiToolbar: Boolean = true,
  val hapticFeedback: Boolean = true,
  val autoCapitalization: Boolean = true,
  val doubleSpacePeriod: Boolean = true,
  val themeMode: KeyboardThemeMode = KeyboardThemeMode.LIGHT,
  val keyHeightScale: Float = 1.0f,
)

@JsonClass(generateAdapter = true)
data class TechnicalErrorEntry(
  val id: String,
  val timestampMs: Long,
  val provider: String,
  val model: String,
  val errorSummary: String,
)

@JsonClass(generateAdapter = true)
data class ContextProfileAssignment(
  val category: ContextCategory,
  val toneId: String,
)

enum class AiToolType(val title: String, val subtitle: String) {
  AI_REPLY("AI Reply", "Create natural replies from context you choose."),
  HUMANIZE("Humanize Text", "Make writing sound more natural."),
  TRANSLATE("Translate", "Translate between Hindi, English, and Hinglish."),
  REWRITE("Rewrite", "Change tone and wording."),
  GRAMMAR_POLISH("Grammar & Polish", "Improve clarity and correctness."),
  SHORTEN("Shorten", "Make the message concise."),
  EXPAND("Expand", "Add helpful detail without fluff."),
  CUSTOM_INSTRUCTION("AI Writing Assistant", "Tell AI how you want the text to sound."),
}

data class AiSuggestion(
  val id: String,
  val text: String,
  val toneLabel: String,
  val languageLabel: String,
)

enum class ContextSource {
  SURROUNDING_CURSOR,
  MANUAL,
  PROTECTED_FIELD,
  UNAVAILABLE,
}

data class ContextInspection(
  val source: ContextSource,
  val rawText: String,
  val isProtectedField: Boolean = false,
  val reasonIfUnavailable: String? = null,
)
