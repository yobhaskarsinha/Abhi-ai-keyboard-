package com.example.data.provider.gemini

import com.example.domain.model.AiSuggestion
import com.example.domain.model.AiToolType
import com.example.domain.model.DiscoveredGeminiModel
import com.example.domain.model.LanguageOption
import com.example.domain.model.ProviderErrorType
import com.example.domain.model.ToneProfile
import com.example.domain.model.WritingStyleProfile
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

sealed interface GeminiResult<out T> {
  data class Success<T>(val value: T) : GeminiResult<T>

  data class Failure(val errorType: ProviderErrorType, val message: String) : GeminiResult<Nothing>
}

data class AiGenerationRequest(
  val toolType: AiToolType,
  val inputText: String,
  val userInstruction: String = "",
  val targetLanguage: LanguageOption = LanguageOption.AUTO,
  val sourceLanguage: LanguageOption = LanguageOption.AUTO,
  val tone: ToneProfile,
  val writingProfile: WritingStyleProfile? = null,
  val desiredCount: Int = 3,
)

data class ConnectionCheckResult(
  val requestedModelId: String,
  val servedModelVersion: String?,
  val message: String,
)

class GeminiApiClient {

  // Never attach an HTTP logging interceptor here so x-goog-api-key and user text are never logged.
  private val httpClient: OkHttpClient =
    OkHttpClient.Builder()
      .connectTimeout(15, TimeUnit.SECONDS)
      .readTimeout(45, TimeUnit.SECONDS)
      .writeTimeout(15, TimeUnit.SECONDS)
      .build()

  suspend fun listAvailableModels(apiKey: String): GeminiResult<List<DiscoveredGeminiModel>> =
    withContext(Dispatchers.IO) {
      val trimmedKey = apiKey.trim()
      if (trimmedKey.isEmpty()) {
        return@withContext GeminiResult.Failure(
          ProviderErrorType.INVALID_KEY,
          "Enter a Gemini API key first to load live available models.",
        )
      }

      val request =
        Request.Builder()
          .url("https://generativelanguage.googleapis.com/v1beta/models?pageSize=100")
          .addHeader("x-goog-api-key", trimmedKey)
          .get()
          .build()

      try {
        httpClient.newCall(request).execute().use { response ->
          val bodyText = response.body?.string().orEmpty()
          if (!response.isSuccessful) {
            return@withContext mapHttpError(response.code, bodyText, "models.list")
          }
          val models = parseModelsList(bodyText)
          if (models.isEmpty()) {
            GeminiResult.Failure(
              ProviderErrorType.MODEL_UNAVAILABLE,
              "No generateContent-capable models were returned for this API key.",
            )
          } else {
            GeminiResult.Success(models)
          }
        }
      } catch (_: IOException) {
        GeminiResult.Failure(
          ProviderErrorType.NETWORK_ERROR,
          "Unable to reach Gemini. Check your internet connection and try again.",
        )
      } catch (_: Exception) {
        GeminiResult.Failure(
          ProviderErrorType.MALFORMED_RESPONSE,
          "Unexpected error while reading Gemini model list.",
        )
      }
    }

  suspend fun testConnection(apiKey: String, modelId: String): GeminiResult<ConnectionCheckResult> =
    withContext(Dispatchers.IO) {
      val trimmedKey = apiKey.trim()
      if (trimmedKey.isEmpty()) {
        return@withContext GeminiResult.Failure(
          ProviderErrorType.INVALID_KEY,
          "Enter a Gemini API key first.",
        )
      }

      val cleanModelId = modelId.removePrefix("models/").trim()
      val payload =
        JSONObject().apply {
          put(
            "contents",
            JSONArray().apply {
              put(
                JSONObject().apply {
                  put("role", "user")
                  put(
                    "parts",
                    JSONArray().apply {
                      put(JSONObject().apply { put("text", "Respond with OK") })
                    },
                  )
                }
              )
            },
          )
          // Allow headroom for reasoning/thinking tokens on Gemini 3.x and Gemini 4 models.
          put("generationConfig", JSONObject().apply { put("maxOutputTokens", 128) })
        }

      executeRequest(trimmedKey, cleanModelId, payload) { bodyText ->
        val blockReason = extractBlockReason(bodyText)
        if (!blockReason.isNullOrBlank()) {
          return@executeRequest GeminiResult.Failure(
            ProviderErrorType.MALFORMED_RESPONSE,
            "Gemini blocked the test prompt ($blockReason).",
          )
        }
        val text = extractPrimaryText(bodyText)
        if (text.isNullOrBlank()) {
          GeminiResult.Failure(
            ProviderErrorType.MALFORMED_RESPONSE,
            "Gemini returned an empty response for '$cleanModelId'.",
          )
        } else {
          val servedVersion =
            runCatching { JSONObject(bodyText).optString("modelVersion").takeIf { it.isNotBlank() } }
              .getOrNull()
          val detail =
            if (!servedVersion.isNullOrBlank() && servedVersion != cleanModelId) {
              "Connected to $cleanModelId (served as $servedVersion)"
            } else {
              "Connected to $cleanModelId"
            }
          GeminiResult.Success(
            ConnectionCheckResult(
              requestedModelId = cleanModelId,
              servedModelVersion = servedVersion,
              message = detail,
            )
          )
        }
      }
    }

  suspend fun generateSuggestions(
    apiKey: String,
    modelId: String,
    request: AiGenerationRequest,
  ): GeminiResult<List<AiSuggestion>> =
    withContext(Dispatchers.IO) {
      val trimmedKey = apiKey.trim()
      if (trimmedKey.isEmpty()) {
        return@withContext GeminiResult.Failure(
          ProviderErrorType.INVALID_KEY,
          "Add your Gemini API key in Settings to use AI tools.",
        )
      }

      val cleanModelId = modelId.removePrefix("models/").trim()
      val count = request.desiredCount.coerceIn(3, 5)
      val systemPrompt = buildSystemInstruction(request, count)
      val userPrompt = buildUserPrompt(request, count)

      val responseSchema =
        JSONObject().apply {
          put("type", "OBJECT")
          put(
            "properties",
            JSONObject().apply {
              put(
                "suggestions",
                JSONObject().apply {
                  put("type", "ARRAY")
                  put(
                    "items",
                    JSONObject().apply {
                      put("type", "OBJECT")
                      put(
                        "properties",
                        JSONObject().apply {
                          put("text", JSONObject().put("type", "STRING"))
                          put("toneLabel", JSONObject().put("type", "STRING"))
                          put("languageLabel", JSONObject().put("type", "STRING"))
                        },
                      )
                      put("required", JSONArray(listOf("text", "toneLabel", "languageLabel")))
                    },
                  )
                },
              )
            },
          )
          put("required", JSONArray(listOf("suggestions")))
        }

      // Omit deprecated temperature/topP/topK: unsupported on Gemini 3.5 Flash-Lite, newer 3.x, and Gemini 4.
      val payload =
        JSONObject().apply {
          put(
            "systemInstruction",
            JSONObject().apply {
              put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
            },
          )
          put(
            "contents",
            JSONArray().put(
              JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
              }
            ),
          )
          put(
            "generationConfig",
            JSONObject().apply {
              put("maxOutputTokens", 2048)
              put("responseMimeType", "application/json")
              put("responseSchema", responseSchema)
            },
          )
        }

      executeRequest(trimmedKey, cleanModelId, payload) { bodyText ->
        parseSuggestionsResponse(bodyText, request)
      }
    }

  private fun <T> executeRequest(
    apiKey: String,
    modelId: String,
    payload: JSONObject,
    onSuccessBody: (String) -> GeminiResult<T>,
  ): GeminiResult<T> {
    val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelId:generateContent"
    val httpRequest =
      Request.Builder()
        .url(url)
        .addHeader("x-goog-api-key", apiKey)
        .addHeader("Content-Type", "application/json")
        .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
        .build()

    return try {
      httpClient.newCall(httpRequest).execute().use { response ->
        val bodyText = response.body?.string().orEmpty()
        if (response.isSuccessful) {
          onSuccessBody(bodyText)
        } else {
          mapHttpError(response.code, bodyText, modelId)
        }
      }
    } catch (_: IOException) {
      GeminiResult.Failure(
        ProviderErrorType.NETWORK_ERROR,
        "Unable to reach Gemini. Check your internet connection and try again.",
      )
    } catch (_: Exception) {
      GeminiResult.Failure(
        ProviderErrorType.MALFORMED_RESPONSE,
        "Unexpected error while communicating with Gemini.",
      )
    }
  }

  private fun mapHttpError(code: Int, bodyText: String, modelId: String): GeminiResult.Failure {
    val apiMessage =
      runCatching {
          JSONObject(bodyText).optJSONObject("error")?.optString("message").orEmpty()
        }
        .getOrDefault("")
    val lower = apiMessage.lowercase()

    return when {
      code == 401 || code == 403 || lower.contains("api key") || lower.contains("permission") ->
        GeminiResult.Failure(
          ProviderErrorType.INVALID_KEY,
          "Gemini rejected this API key. Verify the key or create a new one in Google AI Studio.",
        )
      code == 429 || lower.contains("quota") || lower.contains("rate limit") ->
        GeminiResult.Failure(
          ProviderErrorType.QUOTA_EXCEEDED,
          "Your Gemini API quota or rate limit was exceeded. Check your billing or try later.",
        )
      code == 404 || lower.contains("not found") || lower.contains("deprecated") ->
        GeminiResult.Failure(
          ProviderErrorType.MODEL_UNAVAILABLE,
          "Model '$modelId' is unavailable or deprecated for this key. Fetch live models or switch to Gemini 3.5 Flash-Lite / 3.8 Flash.",
        )
      code == 400 ->
        GeminiResult.Failure(
          ProviderErrorType.MALFORMED_RESPONSE,
          apiMessage.ifBlank { "The request could not be processed by Gemini." },
        )
      else ->
        GeminiResult.Failure(
          ProviderErrorType.MALFORMED_RESPONSE,
          apiMessage.ifBlank { "Gemini returned HTTP $code." },
        )
    }
  }

  private fun extractBlockReason(rawResponse: String): String? =
    runCatching {
        val root = JSONObject(rawResponse)
        val promptBlock = root.optJSONObject("promptFeedback")?.optString("blockReason").orEmpty()
        if (promptBlock.isNotBlank() && promptBlock != "BLOCK_REASON_UNSPECIFIED") {
          return@runCatching promptBlock
        }
        val finishReason =
          root.optJSONArray("candidates")?.optJSONObject(0)?.optString("finishReason").orEmpty()
        if (finishReason == "SAFETY" || finishReason == "RECITATION" || finishReason == "BLOCKLIST") {
          finishReason
        } else {
          null
        }
      }
      .getOrNull()

  private fun extractPrimaryText(rawResponse: String): String? {
    return runCatching {
        val root = JSONObject(rawResponse)
        val candidates = root.optJSONArray("candidates") ?: return@runCatching null
        if (candidates.length() == 0) return@runCatching null
        val content = candidates.getJSONObject(0).optJSONObject("content") ?: return@runCatching null
        val parts = content.optJSONArray("parts") ?: return@runCatching null
        // Skip internal reasoning/thought parts emitted by thinking models (Gemini 3.x / 4).
        val textBuilder = StringBuilder()
        for (i in 0 until parts.length()) {
          val part = parts.optJSONObject(i) ?: continue
          if (part.optBoolean("thought", false)) continue
          val text = part.optString("text")
          if (text.isNotEmpty()) {
            textBuilder.append(text)
          }
        }
        textBuilder.toString().takeIf { it.isNotBlank() }
      }
      .getOrNull()
  }

  private fun stripJsonFence(text: String): String {
    val trimmed = text.trim()
    if (!trimmed.startsWith("```")) return trimmed
    return trimmed
      .removePrefix("```json")
      .removePrefix("```JSON")
      .removePrefix("```")
      .removeSuffix("```")
      .trim()
  }

  private fun parseSuggestionsResponse(
    rawResponse: String,
    request: AiGenerationRequest,
  ): GeminiResult<List<AiSuggestion>> {
    val blockReason = extractBlockReason(rawResponse)
    if (!blockReason.isNullOrBlank()) {
      return GeminiResult.Failure(
        ProviderErrorType.MALFORMED_RESPONSE,
        "Gemini could not generate suggestions due to content policy ($blockReason).",
      )
    }

    val primaryText =
      extractPrimaryText(rawResponse)
        ?: return GeminiResult.Failure(
          ProviderErrorType.MALFORMED_RESPONSE,
          "No suggestion text was returned by Gemini.",
        )

    val cleanedJson = stripJsonFence(primaryText)
    return runCatching {
        val jsonObj = JSONObject(cleanedJson)
        val arr = jsonObj.getJSONArray("suggestions")
        val list = buildList {
          for (i in 0 until arr.length()) {
            val item = arr.getJSONObject(i)
            val text = item.optString("text").trim()
            if (text.isNotEmpty()) {
              add(
                AiSuggestion(
                  id = "sug_${System.currentTimeMillis()}_$i",
                  text = text,
                  toneLabel = item.optString("toneLabel").ifBlank { request.tone.name },
                  languageLabel =
                    item.optString("languageLabel").ifBlank { request.targetLanguage.shortLabel },
                )
              )
            }
          }
        }
        if (list.isEmpty()) {
          GeminiResult.Failure(
            ProviderErrorType.MALFORMED_RESPONSE,
            "Gemini returned empty suggestions. Try rephrasing your input.",
          )
        } else {
          GeminiResult.Success(list.take(5))
        }
      }
      .getOrElse {
        // Fallback if model returned plain text instead of strict JSON
        val cleaned = cleanedJson.trim()
        if (cleaned.isNotEmpty()) {
          GeminiResult.Success(
            listOf(
              AiSuggestion(
                id = "sug_${System.currentTimeMillis()}_0",
                text = cleaned,
                toneLabel = request.tone.name,
                languageLabel = request.targetLanguage.shortLabel,
              )
            )
          )
        } else {
          GeminiResult.Failure(
            ProviderErrorType.MALFORMED_RESPONSE,
            "Unable to read Gemini's response format.",
          )
        }
      }
  }

  private fun buildSystemInstruction(request: AiGenerationRequest, count: Int): String {
    val tone = request.tone
    val style = request.writingProfile
    return buildString {
      appendLine("You are the writing assistant inside Abhi Thakur AI Keyboard.")
      appendLine(
        "Generate $count distinct, natural, ready-to-insert message options. Never include markdown wrappers, commentary, or explanations outside JSON."
      )
      appendLine(
        "Safety & honesty rules: Keep every suggestion respectful, age-appropriate, and non-explicit. Preserve names, dates, facts, and intended meaning."
      )
      appendLine(
        "Language guide: Support English, Hindi (Devanagari script), and Hinglish (natural Romanized Hindi-English mix). When translating, sound conversational rather than literal."
      )
      appendLine("--- TONE PROFILE ---")
      appendLine("Tone: ${tone.name} (${tone.description})")
      appendLine("Humour level (0-1): ${"%.2f".format(tone.humourLevel)}")
      appendLine("Formality level (0-1): ${"%.2f".format(tone.formalityLevel)}")
      appendLine("Emoji preference: ${tone.emojiPreference.label}")
      appendLine("Length preference: ${tone.replyLength.label}")
      appendLine("Vocabulary: ${tone.vocabularyPreference}")
      if (tone.customInstructions.isNotBlank()) {
        appendLine("Tone instructions: ${tone.customInstructions}")
      }
      if (tone.sampleMessages.isNotEmpty()) {
        appendLine("Tone examples: ${tone.sampleMessages.joinToString(" | ")}")
      }
      if (style != null && style.isEnabled) {
        val activeSamples = style.samples.filter { it.selected }
        appendLine("--- USER WRITING STYLE (${style.name}) ---")
        appendLine("Sentence length: ${style.sentenceLengthNote}")
        appendLine("Hindi-English mix: ${style.hinglishMixingPattern}")
        appendLine("Emoji habits: ${style.emojiHabits}")
        appendLine("Punctuation: ${style.punctuationStyle}")
        if (style.commonExpressions.isNotBlank()) {
          appendLine("Common expressions: ${style.commonExpressions}")
        }
        if (activeSamples.isNotEmpty()) {
          appendLine(
            "User-supplied style samples: ${activeSamples.take(6).joinToString(" | ") { it.text }}"
          )
        }
      }
    }
  }

  private fun buildUserPrompt(request: AiGenerationRequest, count: Int): String {
    val taskLine =
      when (request.toolType) {
        AiToolType.AI_REPLY -> "Write $count conversational replies to the provided context."
        AiToolType.HUMANIZE -> "Humanize the text so it sounds natural and authentic ($count options)."
        AiToolType.TRANSLATE ->
          "Translate naturally from ${request.sourceLanguage.label} to ${request.targetLanguage.label} ($count natural phrasings)."
        AiToolType.REWRITE -> "Rewrite the text using the active tone and style ($count options)."
        AiToolType.GRAMMAR_POLISH ->
          "Correct grammar, spelling, and clarity while preserving the user's meaning ($count clean versions)."
        AiToolType.SHORTEN -> "Shorten the text while keeping the core meaning ($count concise options)."
        AiToolType.EXPAND -> "Expand the text thoughtfully with helpful clarity ($count options)."
        AiToolType.CUSTOM_INSTRUCTION ->
          "Follow the user's writing instruction to produce $count ready-to-use text options."
      }
    return buildString {
      appendLine("Task: $taskLine")
      appendLine("Target output language: ${request.targetLanguage.label}")
      if (request.userInstruction.isNotBlank()) {
        appendLine("User instruction: ${request.userInstruction.trim()}")
      }
      if (request.inputText.isNotBlank()) {
        appendLine("Text / context provided by user:")
        appendLine(request.inputText.trim())
      }
    }
  }

  companion object {
    val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    /** Parses the official REST `GET /v1beta/models` response into live generateContent models. */
    fun parseModelsList(rawJson: String): List<DiscoveredGeminiModel> {
      val root = runCatching { JSONObject(rawJson) }.getOrNull() ?: return emptyList()
      val arr = root.optJSONArray("models") ?: return emptyList()
      val results = mutableListOf<DiscoveredGeminiModel>()
      for (i in 0 until arr.length()) {
        val obj = arr.optJSONObject(i) ?: continue
        val methods = obj.optJSONArray("supportedGenerationMethods") ?: continue
        val supportsGenerateContent =
          (0 until methods.length()).any { methods.optString(it) == "generateContent" }
        if (!supportsGenerateContent) continue
        val rawName = obj.optString("name").trim()
        if (rawName.isEmpty()) continue
        val modelId = rawName.removePrefix("models/")
        // Filter out non-text image/audio/tts/video-only models if clearly labeled? Keep gemini text models first.
        val lowerId = modelId.lowercase()
        if (lowerId.contains("imagen") || lowerId.contains("veo") || lowerId.contains("embedding")) {
          continue
        }
        results +=
          DiscoveredGeminiModel(
            modelId = modelId,
            displayName = obj.optString("displayName").ifBlank { modelId },
            description = obj.optString("description").trim(),
            inputTokenLimit = obj.optInt("inputTokenLimit").takeIf { it > 0 },
            outputTokenLimit = obj.optInt("outputTokenLimit").takeIf { it > 0 },
          )
      }
      return results.sortedByDescending { modelSortScore(it.modelId) }
    }

    private fun modelSortScore(modelId: String): Int {
      val lower = modelId.lowercase()
      return when {
        lower == "gemini-3.5-flash-lite" -> 100
        lower == "gemini-3.8-flash" -> 95
        lower == "gemini-4-hydrogen" -> 92
        lower.startsWith("gemini-4") -> 90
        lower.startsWith("gemini-3.8") -> 85
        lower.startsWith("gemini-3.6") -> 80
        lower.startsWith("gemini-3.5") -> 78
        lower.startsWith("gemini-3") -> 70
        lower.startsWith("gemini-2.5") -> 30
        lower.startsWith("gemini-2.0") -> 10
        else -> 40
      }
    }
  }
}
