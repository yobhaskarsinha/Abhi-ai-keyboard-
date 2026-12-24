package com.example.ime

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.core.AppContainer
import com.example.core.ImeSystemUtils
import com.example.data.provider.gemini.AiGenerationRequest
import com.example.data.provider.gemini.GeminiResult
import com.example.data.repository.AppUserState
import com.example.domain.model.AiSuggestion
import com.example.domain.model.AiToolType
import com.example.domain.model.ContextInspection
import com.example.domain.model.ContextSource
import com.example.domain.model.KeyboardInputMode
import com.example.domain.model.LanguageOption
import com.example.domain.model.ProviderErrorType
import com.example.domain.model.ToneProfile
import com.example.privacy.ContextPolicyInspector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

enum class ImeLayoutMode {
  ALPHABET,
  NUMBERS,
  SYMBOLS,
  DEVANAGARI_DIRECT,
  EMOJI,
}

enum class ShiftState {
  OFF,
  SINGLE,
  CAPS_LOCK,
}

sealed interface ImeAiPanelState {
  data object Idle : ImeAiPanelState

  data class ContextPreview(
    val toolType: AiToolType,
    val tone: ToneProfile,
    val inspection: ContextInspection,
    val editableContext: String,
    val customInstruction: String,
    val targetLanguage: LanguageOption,
    val requestedSessionId: Long,
  ) : ImeAiPanelState

  data class VoiceInput(
    val isListening: Boolean,
    val transcript: String,
    val errorMessage: String? = null,
    val needsMicPermission: Boolean = false,
    val requestedSessionId: Long,
  ) : ImeAiPanelState

  data class Loading(
    val toolType: AiToolType,
    val requestedSessionId: Long,
  ) : ImeAiPanelState

  data class Results(
    val toolType: AiToolType,
    val tone: ToneProfile,
    val suggestions: List<AiSuggestion>,
    val targetLanguage: LanguageOption,
    val lastContextUsed: String,
    val lastInstructionUsed: String,
    val requestedSessionId: Long,
    val statusNotice: String? = null,
  ) : ImeAiPanelState

  data class EditSuggestion(
    val previousResults: Results,
    val suggestionId: String,
    val editedText: String,
  ) : ImeAiPanelState

  data class Error(
    val title: String,
    val message: String,
    val canRetry: Boolean,
    val showOpenSettings: Boolean,
    val lastToolType: AiToolType? = null,
  ) : ImeAiPanelState
}

class AbhiAiKeyboardService :
  InputMethodService(),
  LifecycleOwner,
  ViewModelStoreOwner,
  SavedStateRegistryOwner {

  private val lifecycleRegistry = LifecycleRegistry(this)
  private val _viewModelStore = ViewModelStore()
  private val savedStateRegistryController = SavedStateRegistryController.create(this)

  override val lifecycle: Lifecycle
    get() = lifecycleRegistry

  override val viewModelStore: ViewModelStore
    get() = _viewModelStore

  override val savedStateRegistry: SavedStateRegistry
    get() = savedStateRegistryController.savedStateRegistry

  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  private lateinit var container: AppContainer

  private var appState by mutableStateOf(AppUserState())
  private var keyboardLayoutMode by mutableStateOf(ImeLayoutMode.ALPHABET)
  private var shiftState by mutableStateOf(ShiftState.SINGLE)
  private var composingRoman by mutableStateOf("")
  private var activeEditorSessionId by mutableLongStateOf(0L)
  private var activeEditorInfo by mutableStateOf<EditorInfo?>(null)
  private var aiPanelState by mutableStateOf<ImeAiPanelState>(ImeAiPanelState.Idle)
  private var lastSpaceTapMs = 0L
  private var activeAiJob: Job? = null
  private var speechRecognizer: SpeechRecognizer? = null

  override fun onCreate() {
    super.onCreate()
    savedStateRegistryController.performRestore(null)
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
    container = AppContainer.get(applicationContext)
    serviceScope.launch {
      container.preferencesRepository.appState.collect { state ->
        appState = state
      }
    }
  }

  override fun onCreateInputView(): View {
    val decorView = window?.window?.decorView
    if (decorView != null) {
      decorView.setViewTreeLifecycleOwner(this)
      decorView.setViewTreeViewModelStoreOwner(this)
      decorView.setViewTreeSavedStateRegistryOwner(this)
    }

    return ComposeView(this).apply {
      setViewTreeLifecycleOwner(this@AbhiAiKeyboardService)
      setViewTreeViewModelStoreOwner(this@AbhiAiKeyboardService)
      setViewTreeSavedStateRegistryOwner(this@AbhiAiKeyboardService)
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent {
        AbhiImeKeyboardRoot(
          appState = appState,
          layoutMode = keyboardLayoutMode,
          shiftState = shiftState,
          composingWord = composingRoman,
          editorInfo = activeEditorInfo,
          panelState = aiPanelState,
          onKeyChar = ::handleCharacterKey,
          onBackspace = ::handleBackspace,
          onSpace = ::handleSpace,
          onEnter = ::handleEnter,
          onToggleShift = ::handleShiftToggle,
          onChangeLayoutMode = { mode ->
            commitComposingIfNeeded()
            keyboardLayoutMode = mode
          },
          onCycleInputMode = ::cycleInputMode,
          onSwitchIme = ::switchSystemIme,
          onSelectTransliteration = ::commitTransliteratedWord,
          onInsertHinglishChip = { chip ->
            performHaptic()
            currentInputConnection?.commitText("$chip ", 1)
          },
          onToolbarAction = ::handleToolbarAction,
          onOpenVoice = ::openVoicePanel,
          onStartVoiceListening = ::startVoiceListening,
          onStopVoiceListening = ::stopVoiceListening,
          onVoiceTranscriptChange = { newText ->
            val current = aiPanelState
            if (current is ImeAiPanelState.VoiceInput) {
              aiPanelState = current.copy(transcript = newText)
            }
          },
          onSubmitVoiceInstruction = ::submitVoiceInstruction,
          onDismissAiPanel = {
            activeAiJob?.cancel()
            stopVoiceListening()
            aiPanelState = ImeAiPanelState.Idle
          },
          onUpdatePreviewContext = { newCtx ->
            val current = aiPanelState
            if (current is ImeAiPanelState.ContextPreview) {
              aiPanelState = current.copy(editableContext = newCtx)
            }
          },
          onUpdatePreviewInstruction = { newInstr ->
            val current = aiPanelState
            if (current is ImeAiPanelState.ContextPreview) {
              aiPanelState = current.copy(customInstruction = newInstr)
            }
          },
          onUpdatePreviewTone = { newTone ->
            val current = aiPanelState
            if (current is ImeAiPanelState.ContextPreview) {
              aiPanelState = current.copy(tone = newTone)
            }
          },
          onUpdatePreviewLanguage = { newLang ->
            val current = aiPanelState
            if (current is ImeAiPanelState.ContextPreview) {
              aiPanelState = current.copy(targetLanguage = newLang)
            }
          },
          onConfirmAiGenerate = ::executeAiGenerationFromPreview,
          onInsertSuggestion = ::insertSuggestionSafely,
          onCopySuggestion = ::copySuggestionToClipboard,
          onStartEditSuggestion = { suggestion ->
            val current = aiPanelState
            if (current is ImeAiPanelState.Results) {
              aiPanelState =
                ImeAiPanelState.EditSuggestion(
                  previousResults = current,
                  suggestionId = suggestion.id,
                  editedText = suggestion.text,
                )
            }
          },
          onUpdateEditedSuggestion = { text ->
            val current = aiPanelState
            if (current is ImeAiPanelState.EditSuggestion) {
              aiPanelState = current.copy(editedText = text)
            }
          },
          onCommitEditedSuggestion = {
            val current = aiPanelState
            if (current is ImeAiPanelState.EditSuggestion) {
              val tempSuggestion =
                AiSuggestion(
                  id = current.suggestionId,
                  text = current.editedText,
                  toneLabel = current.previousResults.tone.name,
                  languageLabel = current.previousResults.targetLanguage.shortLabel,
                )
              insertSuggestionSafely(tempSuggestion, current.previousResults.requestedSessionId)
            }
          },
          onCancelEditSuggestion = {
            val current = aiPanelState
            if (current is ImeAiPanelState.EditSuggestion) {
              aiPanelState = current.previousResults
            }
          },
          onRegenerate = ::regenerateFromResults,
          onOpenCompanionApp = ::openCompanionApp,
        )
      }
    }
  }

  override fun onWindowShown() {
    super.onWindowShown()
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
  }

  override fun onWindowHidden() {
    super.onWindowHidden()
    commitComposingIfNeeded()
    stopVoiceListening()
    activeAiJob?.cancel()
    // Invalidate any pending insertion bound to previous window visibility
    activeEditorSessionId++
    if (aiPanelState is ImeAiPanelState.Loading) {
      aiPanelState = ImeAiPanelState.Idle
    }
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
  }

  override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
    super.onStartInput(attribute, restarting)
    activeEditorSessionId++
    activeEditorInfo = attribute
    composingRoman = ""
    if (!restarting) {
      activeAiJob?.cancel()
      aiPanelState = ImeAiPanelState.Idle
    }
    updateAutoCapState(attribute)
  }

  override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
    super.onStartInputView(info, restarting)
    activeEditorInfo = info
    updateAutoCapState(info)
  }

  override fun onFinishInput() {
    super.onFinishInput()
    composingRoman = ""
    activeAiJob?.cancel()
    activeEditorSessionId++
  }

  override fun onDestroy() {
    stopVoiceListening()
    speechRecognizer?.destroy()
    speechRecognizer = null
    serviceScope.cancel()
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    _viewModelStore.clear()
    super.onDestroy()
  }

  private fun updateAutoCapState(info: EditorInfo?) {
    if (!appState.keyboardPreferences.autoCapitalization || info == null) {
      shiftState = ShiftState.OFF
      return
    }
    val capsMode =
      currentInputConnection?.getCursorCapsMode(info.inputType) ?: 0
    shiftState = if (capsMode != 0) ShiftState.SINGLE else ShiftState.OFF
  }

  private fun handleCharacterKey(rawChar: String) {
    performHaptic()
    val ic = currentInputConnection ?: return

    if (
      appState.keyboardPreferences.activeInputMode == KeyboardInputMode.HINDI &&
        keyboardLayoutMode == ImeLayoutMode.ALPHABET &&
        rawChar.length == 1 &&
        rawChar[0].isLetter()
    ) {
      composingRoman += rawChar.lowercase()
      val preview = HindiTransliterator.transliterateWord(composingRoman)
      ic.setComposingText(preview, 1)
      return
    }

    commitComposingIfNeeded()
    val outChar =
      when (shiftState) {
        ShiftState.OFF -> rawChar
        ShiftState.SINGLE -> {
          shiftState = ShiftState.OFF
          rawChar.uppercase()
        }
        ShiftState.CAPS_LOCK -> rawChar.uppercase()
      }
    ic.commitText(outChar, 1)
  }

  private fun handleBackspace() {
    performHaptic()
    val ic = currentInputConnection ?: return
    if (composingRoman.isNotEmpty()) {
      composingRoman = composingRoman.dropLast(1)
      if (composingRoman.isEmpty()) {
        ic.commitText("", 1)
      } else {
        ic.setComposingText(HindiTransliterator.transliterateWord(composingRoman), 1)
      }
      return
    }

    val selected = ic.getSelectedText(0)
    if (!selected.isNullOrEmpty()) {
      ic.commitText("", 1)
    } else {
      ic.deleteSurroundingText(1, 0)
    }
    updateAutoCapState(activeEditorInfo)
  }

  private fun handleSpace() {
    performHaptic()
    val ic = currentInputConnection ?: return
    if (composingRoman.isNotEmpty()) {
      val converted = HindiTransliterator.transliterateWord(composingRoman)
      ic.commitText("$converted ", 1)
      composingRoman = ""
      return
    }

    val now = System.currentTimeMillis()
    if (
      appState.keyboardPreferences.doubleSpacePeriod &&
        now - lastSpaceTapMs < 380L
    ) {
      val before = ic.getTextBeforeCursor(2, 0)?.toString().orEmpty()
      if (before.endsWith(" ") && before.length >= 2 && before[before.length - 2].isLetterOrDigit()) {
        ic.deleteSurroundingText(1, 0)
        ic.commitText(". ", 1)
        lastSpaceTapMs = 0L
        updateAutoCapState(activeEditorInfo)
        return
      }
    }
    lastSpaceTapMs = now
    ic.commitText(" ", 1)
    updateAutoCapState(activeEditorInfo)
  }

  private fun handleEnter() {
    performHaptic()
    commitComposingIfNeeded()
    val ic = currentInputConnection ?: return
    val info = activeEditorInfo
    val action = (info?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
    val hasNoEnterAction = ((info?.imeOptions ?: 0) and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0

    if (
      !hasNoEnterAction &&
        action != EditorInfo.IME_ACTION_NONE &&
        action != EditorInfo.IME_ACTION_UNSPECIFIED
    ) {
      ic.performEditorAction(action)
    } else {
      ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
      ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
    }
  }

  private fun handleShiftToggle(longPress: Boolean) {
    performHaptic()
    shiftState =
      if (longPress) {
        if (shiftState == ShiftState.CAPS_LOCK) ShiftState.OFF else ShiftState.CAPS_LOCK
      } else {
        when (shiftState) {
          ShiftState.OFF -> ShiftState.SINGLE
          ShiftState.SINGLE -> ShiftState.CAPS_LOCK
          ShiftState.CAPS_LOCK -> ShiftState.OFF
        }
      }
  }

  private fun commitComposingIfNeeded() {
    if (composingRoman.isNotEmpty()) {
      val converted = HindiTransliterator.transliterateWord(composingRoman)
      currentInputConnection?.commitText(converted, 1)
      composingRoman = ""
    }
  }

  private fun commitTransliteratedWord(word: String) {
    performHaptic()
    currentInputConnection?.commitText("$word ", 1)
    composingRoman = ""
  }

  private fun cycleInputMode() {
    performHaptic()
    commitComposingIfNeeded()
    val modes = KeyboardInputMode.entries
    val next = modes[(modes.indexOf(appState.keyboardPreferences.activeInputMode) + 1) % modes.size]
    serviceScope.launch {
      container.preferencesRepository.updateKeyboardPreferences { it.copy(activeInputMode = next) }
    }
  }

  private fun switchSystemIme() {
    performHaptic()
    val switched =
      runCatching {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            switchToNextInputMethod(false)
          } else {
            @Suppress("DEPRECATION")
            switchToNextInputMethod(false)
          }
        }
        .getOrDefault(false)
    if (!switched) {
      ImeSystemUtils.showInputMethodPicker(this)
    }
  }

  private fun handleToolbarAction(toolType: AiToolType, overrideTone: ToneProfile? = null) {
    performHaptic()
    commitComposingIfNeeded()

    val privacy = appState.privacySettings
    if (privacy.privacyModeEnabled || !privacy.aiFeaturesEnabled) {
      aiPanelState =
        ImeAiPanelState.Error(
          title = "Privacy Mode is active",
          message =
            "AI context processing is paused in Privacy Centre. You can keep typing normally or turn off Privacy Mode in Settings.",
          canRetry = false,
          showOpenSettings = true,
        )
      return
    }

    val rawKey = container.preferencesRepository.getRawGeminiKey()
    if (rawKey.isNullOrBlank()) {
      aiPanelState =
        ImeAiPanelState.Error(
          title = "Gemini API key required",
          message =
            "Add your own Gemini API key in the ABHI AI KEYBOARD app to use AI tools. Normal typing works anytime.",
          canRetry = false,
          showOpenSettings = true,
        )
      return
    }

    val sessionSnapshot = activeEditorSessionId
    val inspection =
      ContextPolicyInspector.inspectCurrentField(
        inputConnection = currentInputConnection,
        editorInfo = activeEditorInfo,
        allowSurroundingText = privacy.allowSurroundingTextContext,
      )

    if (inspection.isProtectedField) {
      aiPanelState =
        ImeAiPanelState.Error(
          title = "Protected text field",
          message =
            inspection.reasonIfUnavailable
              ?: "Password and sensitive fields cannot share context with AI.",
          canRetry = false,
          showOpenSettings = false,
        )
      return
    }

    val selectedTone = overrideTone ?: appState.activeTone
    val previewState =
      ImeAiPanelState.ContextPreview(
        toolType = toolType,
        tone = selectedTone,
        inspection = inspection,
        editableContext = inspection.rawText,
        customInstruction = "",
        targetLanguage = appState.preferredOutputLanguage,
        requestedSessionId = sessionSnapshot,
      )

    if (!privacy.requireExplicitConsentBeforeSend && inspection.rawText.isNotBlank()) {
      executeAiGenerationFromPreview(previewState)
    } else {
      aiPanelState = previewState
    }
  }

  private fun executeAiGenerationFromPreview(preview: ImeAiPanelState.ContextPreview) {
    if (preview.editableContext.isBlank() && preview.customInstruction.isBlank()) {
      aiPanelState =
        ImeAiPanelState.Error(
          title = "Context or instruction needed",
          message =
            "There's no conversation context available here. Add the message you want to reply to, or type a writing instruction.",
          canRetry = true,
          showOpenSettings = false,
          lastToolType = preview.toolType,
        )
      return
    }

    runAiGeneration(
      toolType = preview.toolType,
      tone = preview.tone,
      contextText = preview.editableContext,
      instruction = preview.customInstruction,
      targetLanguage = preview.targetLanguage,
      requestedSessionId = preview.requestedSessionId,
    )
  }

  private fun regenerateFromResults(results: ImeAiPanelState.Results) {
    runAiGeneration(
      toolType = results.toolType,
      tone = results.tone,
      contextText = results.lastContextUsed,
      instruction = results.lastInstructionUsed,
      targetLanguage = results.targetLanguage,
      requestedSessionId = results.requestedSessionId,
    )
  }

  private fun runAiGeneration(
    toolType: AiToolType,
    tone: ToneProfile,
    contextText: String,
    instruction: String,
    targetLanguage: LanguageOption,
    requestedSessionId: Long,
  ) {
    val apiKey = container.preferencesRepository.getRawGeminiKey()
    if (apiKey.isNullOrBlank()) {
      aiPanelState =
        ImeAiPanelState.Error(
          title = "Gemini API key missing",
          message = "Add your Gemini API key in Settings first.",
          canRetry = false,
          showOpenSettings = true,
        )
      return
    }

    activeAiJob?.cancel()
    aiPanelState = ImeAiPanelState.Loading(toolType, requestedSessionId)

    activeAiJob =
      serviceScope.launch {
        val modelId = appState.activeModelId
        val result =
          container.geminiApiClient.generateSuggestions(
            apiKey = apiKey,
            modelId = modelId,
            request =
              AiGenerationRequest(
                toolType = toolType,
                inputText = contextText,
                userInstruction = instruction,
                targetLanguage = targetLanguage,
                tone = tone,
                writingProfile = appState.activeWritingProfile,
                desiredCount = 4,
              ),
          )

        when (result) {
          is GeminiResult.Success -> {
            aiPanelState =
              ImeAiPanelState.Results(
                toolType = toolType,
                tone = tone,
                suggestions = result.value,
                targetLanguage = targetLanguage,
                lastContextUsed = contextText,
                lastInstructionUsed = instruction,
                requestedSessionId = requestedSessionId,
              )
          }
          is GeminiResult.Failure -> {
            container.preferencesRepository.logTechnicalError(
              provider = "Gemini",
              model = modelId,
              summary = result.message,
            )
            aiPanelState =
              ImeAiPanelState.Error(
                title =
                  when (result.errorType) {
                    ProviderErrorType.INVALID_KEY -> "Invalid Gemini key"
                    ProviderErrorType.QUOTA_EXCEEDED -> "Quota exceeded"
                    ProviderErrorType.MODEL_UNAVAILABLE -> "Model unavailable"
                    ProviderErrorType.NETWORK_ERROR -> "No internet connection"
                    else -> "Generation failed"
                  },
                message = result.message,
                canRetry = true,
                showOpenSettings =
                  result.errorType == ProviderErrorType.INVALID_KEY ||
                    result.errorType == ProviderErrorType.MODEL_UNAVAILABLE,
                lastToolType = toolType,
              )
          }
        }
      }
  }

  private fun insertSuggestionSafely(suggestion: AiSuggestion, requestedSessionId: Long) {
    performHaptic()
    val ic: InputConnection? = currentInputConnection
    if (ic == null || requestedSessionId != activeEditorSessionId) {
      aiPanelState =
        ImeAiPanelState.Error(
          title = "Original text field changed",
          message =
            "The text field lost focus or changed before insertion. Copy the suggestion or open AI Reply in the active field.",
          canRetry = false,
          showOpenSettings = false,
        )
      return
    }
    if (com.example.privacy.SensitiveFieldDetector.isProtectedEditor(activeEditorInfo)) {
      aiPanelState =
        ImeAiPanelState.Error(
          title = "Protected field",
          message = "Cannot insert AI suggestions into a password field.",
          canRetry = false,
          showOpenSettings = false,
        )
      return
    }

    commitComposingIfNeeded()
    val committed = ic.commitText(suggestion.text, 1)
    if (committed) {
      aiPanelState = ImeAiPanelState.Idle
    } else {
      aiPanelState =
        ImeAiPanelState.Error(
          title = "Could not insert",
          message = "The host app rejected insertion. Try copying the suggestion instead.",
          canRetry = false,
          showOpenSettings = false,
        )
    }
  }

  private fun copySuggestionToClipboard(suggestion: AiSuggestion) {
    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("ABHI AI KEYBOARD Suggestion", suggestion.text))
    val current = aiPanelState
    if (current is ImeAiPanelState.Results) {
      aiPanelState = current.copy(statusNotice = "Copied to clipboard")
    }
  }

  private fun openVoicePanel() {
    performHaptic()
    val privacy = appState.privacySettings
    if (privacy.privacyModeEnabled || !privacy.aiFeaturesEnabled) {
      aiPanelState =
        ImeAiPanelState.Error(
          title = "Privacy Mode is active",
          message = "Disable Privacy Mode in Settings to process voice instructions with AI.",
          canRetry = false,
          showOpenSettings = true,
        )
      return
    }
    val hasMic =
      checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) ==
        android.content.pm.PackageManager.PERMISSION_GRANTED
    aiPanelState =
      ImeAiPanelState.VoiceInput(
        isListening = false,
        transcript = "",
        needsMicPermission = !hasMic,
        requestedSessionId = activeEditorSessionId,
      )
  }

  private fun startVoiceListening() {
    val current = aiPanelState as? ImeAiPanelState.VoiceInput ?: return
    val hasMic =
      checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) ==
        android.content.pm.PackageManager.PERMISSION_GRANTED
    if (!hasMic) {
      aiPanelState =
        current.copy(
          isListening = false,
          needsMicPermission = true,
          errorMessage = "Microphone permission is needed for voice input. Grant it in the app or type your instruction below.",
        )
      return
    }
    if (!SpeechRecognizer.isRecognitionAvailable(this)) {
      aiPanelState =
        current.copy(
          isListening = false,
          errorMessage = "Speech recognition service is unavailable on this device. Type your instruction below.",
        )
      return
    }

    stopVoiceListening()
    speechRecognizer =
      SpeechRecognizer.createSpeechRecognizer(this).apply {
        setRecognitionListener(
          object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
              val state = aiPanelState as? ImeAiPanelState.VoiceInput ?: return
              aiPanelState = state.copy(isListening = true, errorMessage = null)
            }

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {}

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
              val state = aiPanelState as? ImeAiPanelState.VoiceInput ?: return
              aiPanelState = state.copy(isListening = false)
            }

            override fun onError(error: Int) {
              val state = aiPanelState as? ImeAiPanelState.VoiceInput ?: return
              val msg =
                when (error) {
                  SpeechRecognizer.ERROR_NO_MATCH,
                  SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected. Try again or type below."
                  SpeechRecognizer.ERROR_NETWORK,
                  SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                    "Speech recognition needs a network connection."
                  SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                    "Microphone permission is required."
                  else -> "Voice capture stopped. You can type your instruction below."
                }
              aiPanelState = state.copy(isListening = false, errorMessage = msg)
            }

            override fun onResults(results: Bundle?) {
              val state = aiPanelState as? ImeAiPanelState.VoiceInput ?: return
              val text =
                results
                  ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                  ?.firstOrNull()
                  .orEmpty()
              aiPanelState = state.copy(isListening = false, transcript = text, errorMessage = null)
            }

            override fun onPartialResults(partialResults: Bundle?) {
              val state = aiPanelState as? ImeAiPanelState.VoiceInput ?: return
              val text =
                partialResults
                  ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                  ?.firstOrNull()
                  .orEmpty()
              if (text.isNotBlank()) {
                aiPanelState = state.copy(transcript = text)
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
    aiPanelState = current.copy(isListening = true, errorMessage = null)
    speechRecognizer?.startListening(intent)
  }

  private fun stopVoiceListening() {
    runCatching { speechRecognizer?.stopListening() }
    val current = aiPanelState
    if (current is ImeAiPanelState.VoiceInput && current.isListening) {
      aiPanelState = current.copy(isListening = false)
    }
  }

  private fun submitVoiceInstruction() {
    val current = aiPanelState as? ImeAiPanelState.VoiceInput ?: return
    stopVoiceListening()
    val instruction = current.transcript.trim()
    if (instruction.isEmpty()) {
      aiPanelState = current.copy(errorMessage = "Enter or dictate an instruction first.")
      return
    }
    val inspection =
      ContextPolicyInspector.inspectCurrentField(
        inputConnection = currentInputConnection,
        editorInfo = activeEditorInfo,
        allowSurroundingText = appState.privacySettings.allowSurroundingTextContext,
      )
    val preview =
      ImeAiPanelState.ContextPreview(
        toolType = AiToolType.CUSTOM_INSTRUCTION,
        tone = appState.activeTone,
        inspection = inspection,
        editableContext = inspection.rawText,
        customInstruction = instruction,
        targetLanguage = appState.preferredOutputLanguage,
        requestedSessionId = current.requestedSessionId,
      )
    aiPanelState = preview
  }

  private fun openCompanionApp() {
    val intent =
      Intent(this, MainActivity::class.java).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    startActivity(intent)
  }

  private fun performHaptic() {
    if (!appState.keyboardPreferences.hapticFeedback) return
    runCatching {
      val vibrator =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
          vm?.defaultVibrator
        } else {
          @Suppress("DEPRECATION")
          getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator?.vibrate(VibrationEffect.createOneShot(12L, VibrationEffect.DEFAULT_AMPLITUDE))
      } else {
        @Suppress("DEPRECATION")
        vibrator?.vibrate(12L)
      }
    }
  }
}
