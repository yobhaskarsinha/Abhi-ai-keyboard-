package com.example.ui

import android.app.Application
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppContainer
import com.example.core.ImeSetupStatus
import com.example.core.ImeSystemUtils
import com.example.data.provider.gemini.AiGenerationRequest
import com.example.data.provider.gemini.GeminiResult
import com.example.data.repository.AppUserState
import com.example.domain.model.AiSuggestion
import com.example.domain.model.AiToolType
import com.example.domain.model.ContextCategory
import com.example.domain.model.DiscoveredGeminiModel
import com.example.domain.model.GeminiModelOption
import com.example.domain.model.KeyboardPreferences
import com.example.domain.model.LanguageOption
import com.example.domain.model.PrivacySettings
import com.example.domain.model.ProviderErrorType
import com.example.domain.model.ProviderType
import com.example.domain.model.ToneProfile
import com.example.domain.model.WritingSample
import com.example.domain.model.WritingStyleProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ToolExecutionState {
  data object Idle : ToolExecutionState

  data object Loading : ToolExecutionState

  data class Success(val suggestions: List<AiSuggestion>) : ToolExecutionState

  data class Error(val errorType: ProviderErrorType, val message: String) : ToolExecutionState
}

data class VoiceUiState(
  val isListening: Boolean = false,
  val transcript: String = "",
  val errorMessage: String? = null,
)

sealed interface LiveModelsUiState {
  data object Idle : LiveModelsUiState

  data object Loading : LiveModelsUiState

  data class Loaded(val models: List<DiscoveredGeminiModel>) : LiveModelsUiState

  data class Error(val message: String) : LiveModelsUiState
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
  private val container = AppContainer.get(application)
  private val repo = container.preferencesRepository
  private val gemini = container.geminiApiClient

  val appState: StateFlow<AppUserState> =
    repo.appState.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = AppUserState(),
    )

  private val _imeSetupStatus =
    MutableStateFlow(ImeSystemUtils.checkSetupStatus(application))
  val imeSetupStatus: StateFlow<ImeSetupStatus> = _imeSetupStatus.asStateFlow()

  private val _toolState = MutableStateFlow<ToolExecutionState>(ToolExecutionState.Idle)
  val toolState: StateFlow<ToolExecutionState> = _toolState.asStateFlow()

  private val _voiceUiState = MutableStateFlow(VoiceUiState())
  val voiceUiState: StateFlow<VoiceUiState> = _voiceUiState.asStateFlow()

  private val _pendingAssistantInstruction = MutableStateFlow("")
  val pendingAssistantInstruction: StateFlow<String> = _pendingAssistantInstruction.asStateFlow()

  private val _liveModelsState = MutableStateFlow<LiveModelsUiState>(LiveModelsUiState.Idle)
  val liveModelsState: StateFlow<LiveModelsUiState> = _liveModelsState.asStateFlow()

  private var speechRecognizer: SpeechRecognizer? = null

  fun refreshImeStatus() {
    _imeSetupStatus.value = ImeSystemUtils.checkSetupStatus(getApplication())
  }

  fun completeOnboarding() {
    viewModelScope.launch { repo.setOnboardingCompleted(true) }
  }

  fun setLocalDisplayName(name: String) {
    viewModelScope.launch { repo.setLocalDisplayName(name) }
  }

  fun setSelectedProvider(provider: ProviderType) {
    viewModelScope.launch { repo.setSelectedProvider(provider) }
  }

  fun setSelectedModel(model: GeminiModelOption) {
    viewModelScope.launch { repo.setSelectedGeminiModel(model) }
  }

  fun setCustomGeminiModel(model: DiscoveredGeminiModel) {
    viewModelScope.launch { repo.setCustomGeminiModel(model.modelId, model.displayName) }
  }

  fun fetchLiveGeminiModels(overrideUnsavedKey: String? = null) {
    viewModelScope.launch {
      val keyToUse = overrideUnsavedKey?.trim()?.takeIf { it.isNotEmpty() } ?: repo.getRawGeminiKey()
      if (keyToUse.isNullOrBlank()) {
        _liveModelsState.value =
          LiveModelsUiState.Error("Enter and save a Gemini API key first to check live models.")
        return@launch
      }
      _liveModelsState.value = LiveModelsUiState.Loading
      when (val result = gemini.listAvailableModels(keyToUse)) {
        is GeminiResult.Success -> _liveModelsState.value = LiveModelsUiState.Loaded(result.value)
        is GeminiResult.Failure -> _liveModelsState.value = LiveModelsUiState.Error(result.message)
      }
    }
  }

  fun setPreferredOutputLanguage(language: LanguageOption) {
    viewModelScope.launch { repo.setPreferredOutputLanguage(language) }
  }

  fun setActiveTone(toneId: String) {
    viewModelScope.launch { repo.setActiveTone(toneId) }
  }

  fun setActiveContextCategory(category: ContextCategory) {
    viewModelScope.launch { repo.setActiveContextCategory(category) }
  }

  fun assignToneToContext(category: ContextCategory, toneId: String) {
    viewModelScope.launch { repo.assignToneToContext(category, toneId) }
  }

  fun saveCustomTone(tone: ToneProfile) {
    viewModelScope.launch {
      repo.saveCustomTone(tone)
      repo.setActiveTone(tone.id)
    }
  }

  fun deleteCustomTone(toneId: String) {
    viewModelScope.launch { repo.deleteCustomTone(toneId) }
  }

  fun setWritingStyleGlobalEnabled(enabled: Boolean) {
    viewModelScope.launch { repo.setWritingStyleGlobalEnabled(enabled) }
  }

  fun setActiveWritingProfile(profileId: String?) {
    viewModelScope.launch { repo.setActiveWritingProfile(profileId) }
  }

  fun saveWritingProfile(profile: WritingStyleProfile) {
    viewModelScope.launch { repo.saveWritingProfile(profile) }
  }

  fun addSampleToProfile(profile: WritingStyleProfile, sampleText: String) {
    val trimmed = sampleText.trim()
    if (trimmed.isEmpty()) return
    val newSample =
      WritingSample(
        id = "smp_${System.currentTimeMillis()}",
        text = trimmed,
        selected = true,
      )
    saveWritingProfile(profile.copy(samples = profile.samples + newSample))
  }

  fun deleteWritingProfile(profileId: String) {
    viewModelScope.launch { repo.deleteWritingProfile(profileId) }
  }

  fun clearAllWritingProfiles() {
    viewModelScope.launch { repo.clearAllWritingProfiles() }
  }

  fun updatePrivacySettings(transform: (PrivacySettings) -> PrivacySettings) {
    viewModelScope.launch { repo.updatePrivacySettings(transform) }
  }

  fun updateKeyboardPreferences(transform: (KeyboardPreferences) -> KeyboardPreferences) {
    viewModelScope.launch { repo.updateKeyboardPreferences(transform) }
  }

  fun saveGeminiKey(key: String) {
    viewModelScope.launch { repo.saveGeminiApiKey(key) }
  }

  fun removeGeminiKey() {
    viewModelScope.launch { repo.removeGeminiApiKey() }
  }

  fun clearLocalAiData() {
    viewModelScope.launch { repo.clearLocalAiData() }
  }

  fun getMaskedGeminiKey(): String? = repo.getMaskedGeminiKey()

  fun testGeminiConnection(overrideUnsavedKey: String? = null) {
    viewModelScope.launch {
      val keyToUse = overrideUnsavedKey?.trim()?.takeIf { it.isNotEmpty() } ?: repo.getRawGeminiKey()
      val activeModelId = repo.getCurrentState().activeModelId
      if (keyToUse.isNullOrBlank()) {
        repo.recordConnectionError(
          ProviderErrorType.INVALID_KEY,
          "Enter and save a Gemini API key first.",
          activeModelId,
        )
        return@launch
      }
      if (overrideUnsavedKey != null && overrideUnsavedKey.trim().isNotEmpty()) {
        repo.saveGeminiApiKey(overrideUnsavedKey.trim())
      }
      repo.setConnectionTesting()
      when (val result = gemini.testConnection(keyToUse, activeModelId)) {
        is GeminiResult.Success -> {
          val verifiedLabel =
            result.value.servedModelVersion?.takeIf {
              it.isNotBlank() && it != result.value.requestedModelId
            }?.let { "${result.value.requestedModelId} → $it" } ?: result.value.requestedModelId
          repo.recordConnectionSuccess(verifiedLabel)
        }
        is GeminiResult.Failure ->
          repo.recordConnectionError(result.errorType, result.message, activeModelId)
      }
    }
  }

  fun resetToolResult() {
    _toolState.value = ToolExecutionState.Idle
  }

  fun setPendingAssistantInstruction(instruction: String) {
    _pendingAssistantInstruction.value = instruction
  }

  fun runAiTool(
    toolType: AiToolType,
    inputText: String,
    instruction: String = "",
    sourceLanguage: LanguageOption = LanguageOption.AUTO,
    targetLanguage: LanguageOption = appState.value.preferredOutputLanguage,
    tone: ToneProfile = appState.value.activeTone,
    writingProfile: WritingStyleProfile? = appState.value.activeWritingProfile,
  ) {
    viewModelScope.launch {
      val current = repo.getCurrentState()
      if (current.privacySettings.privacyModeEnabled || !current.privacySettings.aiFeaturesEnabled) {
        _toolState.value =
          ToolExecutionState.Error(
            ProviderErrorType.PRIVACY_BLOCKED,
            "Privacy Mode is active or AI features are turned off in Privacy Centre.",
          )
        return@launch
      }
      if (current.selectedProvider == ProviderType.OPENAI) {
        _toolState.value =
          ToolExecutionState.Error(
            ProviderErrorType.BACKEND_UNCONFIGURED,
            "OpenAI requires a secure backend proxy with server-side credentials. Select Gemini (BYOK) in Settings.",
          )
        return@launch
      }
      val apiKey = repo.getRawGeminiKey()
      if (apiKey.isNullOrBlank()) {
        _toolState.value =
          ToolExecutionState.Error(
            ProviderErrorType.INVALID_KEY,
            "No Gemini API key configured. Add your own key in AI Provider Settings.",
          )
        return@launch
      }

      _toolState.value = ToolExecutionState.Loading
      val modelId = current.activeModelId
      val result =
        gemini.generateSuggestions(
          apiKey = apiKey,
          modelId = modelId,
          request =
            AiGenerationRequest(
              toolType = toolType,
              inputText = inputText,
              userInstruction = instruction,
              sourceLanguage = sourceLanguage,
              targetLanguage = targetLanguage,
              tone = tone,
              writingProfile = writingProfile,
              desiredCount = 4,
            ),
        )

      when (result) {
        is GeminiResult.Success -> _toolState.value = ToolExecutionState.Success(result.value)
        is GeminiResult.Failure -> {
          repo.logTechnicalError("Gemini", modelId, result.message)
          _toolState.value = ToolExecutionState.Error(result.errorType, result.message)
        }
      }
    }
  }

  fun startVoiceRecognition() {
    val context = getApplication<Application>()
    if (!SpeechRecognizer.isRecognitionAvailable(context)) {
      _voiceUiState.update {
        it.copy(
          isListening = false,
          errorMessage =
            "Speech recognition is unavailable on this device. You can type your instruction below.",
        )
      }
      return
    }
    stopVoiceRecognition()
    speechRecognizer =
      SpeechRecognizer.createSpeechRecognizer(context).apply {
        setRecognitionListener(
          object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
              _voiceUiState.update { it.copy(isListening = true, errorMessage = null) }
            }

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {}

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
              _voiceUiState.update { it.copy(isListening = false) }
            }

            override fun onError(error: Int) {
              val msg =
                when (error) {
                  SpeechRecognizer.ERROR_NO_MATCH,
                  SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                    "No speech was detected. Try again or type your instruction."
                  SpeechRecognizer.ERROR_NETWORK,
                  SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                    "Voice recognition requires an active network connection."
                  SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                    "Microphone permission was denied."
                  else -> "Could not capture speech. You can type your instruction instead."
                }
              _voiceUiState.update { it.copy(isListening = false, errorMessage = msg) }
            }

            override fun onResults(results: Bundle?) {
              val text =
                results
                  ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                  ?.firstOrNull()
                  .orEmpty()
              _voiceUiState.update {
                it.copy(isListening = false, transcript = text, errorMessage = null)
              }
            }

            override fun onPartialResults(partialResults: Bundle?) {
              val text =
                partialResults
                  ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                  ?.firstOrNull()
                  .orEmpty()
              if (text.isNotBlank()) {
                _voiceUiState.update { it.copy(transcript = text) }
              }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
          }
        )
      }

    val intent =
      Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
      }
    _voiceUiState.update { it.copy(isListening = true, errorMessage = null) }
    speechRecognizer?.startListening(intent)
  }

  fun stopVoiceRecognition() {
    runCatching { speechRecognizer?.stopListening() }
    _voiceUiState.update { it.copy(isListening = false) }
  }

  fun updateVoiceTranscript(text: String) {
    _voiceUiState.update { it.copy(transcript = text) }
  }

  override fun onCleared() {
    runCatching { speechRecognizer?.destroy() }
    speechRecognizer = null
    super.onCleared()
  }
}
