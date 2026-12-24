package com.example.ime

import android.view.inputmethod.EditorInfo
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.automirrored.outlined.KeyboardReturn
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.KeyboardCapslock
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.AppUserState
import com.example.domain.model.AiSuggestion
import com.example.domain.model.AiToolType
import com.example.domain.model.BuiltInTones
import com.example.domain.model.KeyboardInputMode
import com.example.domain.model.KeyboardThemeMode
import com.example.domain.model.LanguageOption
import com.example.domain.model.ToneProfile
import com.example.ui.theme.AbhiKeyboardTheme
import com.example.ui.theme.AbhiTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AbhiImeKeyboardRoot(
  appState: AppUserState,
  layoutMode: ImeLayoutMode,
  shiftState: ShiftState,
  composingWord: String,
  editorInfo: EditorInfo?,
  panelState: ImeAiPanelState,
  onKeyChar: (String) -> Unit,
  onBackspace: () -> Unit,
  onSpace: () -> Unit,
  onEnter: () -> Unit,
  onToggleShift: (Boolean) -> Unit,
  onChangeLayoutMode: (ImeLayoutMode) -> Unit,
  onCycleInputMode: () -> Unit,
  onSwitchIme: () -> Unit,
  onSelectTransliteration: (String) -> Unit,
  onInsertHinglishChip: (String) -> Unit,
  onToolbarAction: (AiToolType, ToneProfile?) -> Unit,
  onOpenVoice: () -> Unit,
  onStartVoiceListening: () -> Unit,
  onStopVoiceListening: () -> Unit,
  onVoiceTranscriptChange: (String) -> Unit,
  onSubmitVoiceInstruction: () -> Unit,
  onDismissAiPanel: () -> Unit,
  onUpdatePreviewContext: (String) -> Unit,
  onUpdatePreviewInstruction: (String) -> Unit,
  onUpdatePreviewTone: (ToneProfile) -> Unit,
  onUpdatePreviewLanguage: (LanguageOption) -> Unit,
  onConfirmAiGenerate: (ImeAiPanelState.ContextPreview) -> Unit,
  onInsertSuggestion: (AiSuggestion, Long) -> Unit,
  onCopySuggestion: (AiSuggestion) -> Unit,
  onStartEditSuggestion: (AiSuggestion) -> Unit,
  onUpdateEditedSuggestion: (String) -> Unit,
  onCommitEditedSuggestion: () -> Unit,
  onCancelEditSuggestion: () -> Unit,
  onRegenerate: (ImeAiPanelState.Results) -> Unit,
  onOpenCompanionApp: () -> Unit,
) {
  val isDark =
    when (appState.keyboardPreferences.themeMode) {
      KeyboardThemeMode.LIGHT -> false
      KeyboardThemeMode.DARK -> true
      KeyboardThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

  AbhiKeyboardTheme(darkTheme = isDark) {
    val colors = AbhiTheme.colors
    val kbBrush =
      if (colors.isDark) {
        Brush.verticalGradient(listOf(Color(0xFF171620), Color(0xFF121218)))
      } else {
        Brush.linearGradient(listOf(Color(0xFFDCE8FF), Color(0xFFE9DDFC), Color(0xFFF6DDF2)))
      }
    val keyHeight = (46f * appState.keyboardPreferences.keyHeightScale.coerceIn(0.85f, 1.15f)).dp

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .background(kbBrush)
          .navigationBarsPadding()
          .padding(top = 4.dp, bottom = 6.dp)
    ) {
      if (appState.keyboardPreferences.showAiToolbar) {
        AiToolbarStrip(
          appState = appState,
          onToolbarAction = onToolbarAction,
          onOpenVoice = onOpenVoice,
        )
      }

      AnimatedVisibility(
        visible = panelState !is ImeAiPanelState.Idle,
        enter = fadeIn(tween(200)) + slideInVertically(tween(220)) { -it / 4 },
        exit = fadeOut(tween(150)) + slideOutVertically(tween(160)) { -it / 4 },
      ) {
        ImeAiPanelContainer(
          appState = appState,
          panelState = panelState,
          onDismiss = onDismissAiPanel,
          onUpdatePreviewContext = onUpdatePreviewContext,
          onUpdatePreviewInstruction = onUpdatePreviewInstruction,
          onUpdatePreviewTone = onUpdatePreviewTone,
          onUpdatePreviewLanguage = onUpdatePreviewLanguage,
          onConfirmGenerate = onConfirmAiGenerate,
          onInsertSuggestion = onInsertSuggestion,
          onCopySuggestion = onCopySuggestion,
          onStartEditSuggestion = onStartEditSuggestion,
          onUpdateEditedSuggestion = onUpdateEditedSuggestion,
          onCommitEditedSuggestion = onCommitEditedSuggestion,
          onCancelEditSuggestion = onCancelEditSuggestion,
          onRegenerate = onRegenerate,
          onStartVoice = onStartVoiceListening,
          onStopVoice = onStopVoiceListening,
          onVoiceTranscriptChange = onVoiceTranscriptChange,
          onSubmitVoice = onSubmitVoiceInstruction,
          onOpenCompanionApp = onOpenCompanionApp,
        )
      }
      if (panelState is ImeAiPanelState.Idle) {
        LanguageCandidateStrip(
          inputMode = appState.keyboardPreferences.activeInputMode,
          composingWord = composingWord,
          layoutMode = layoutMode,
          onSelectTransliteration = onSelectTransliteration,
          onInsertHinglishChip = onInsertHinglishChip,
          onToggleDevanagariDirect = {
            onChangeLayoutMode(
              if (layoutMode == ImeLayoutMode.DEVANAGARI_DIRECT) ImeLayoutMode.ALPHABET
              else ImeLayoutMode.DEVANAGARI_DIRECT
            )
          },
        )
      }

      when (layoutMode) {
        ImeLayoutMode.ALPHABET ->
          AlphabetKeyboardBody(
            shiftState = shiftState,
            inputMode = appState.keyboardPreferences.activeInputMode,
            editorInfo = editorInfo,
            keyHeight = keyHeight,
            onKeyChar = onKeyChar,
            onToggleShift = onToggleShift,
            onBackspace = onBackspace,
            onSpace = onSpace,
            onEnter = onEnter,
            onSwitchSymbols = { onChangeLayoutMode(ImeLayoutMode.NUMBERS) },
            onOpenEmoji = { onChangeLayoutMode(ImeLayoutMode.EMOJI) },
            onCycleInputMode = onCycleInputMode,
            onSwitchIme = onSwitchIme,
          )
        ImeLayoutMode.NUMBERS ->
          NumbersKeyboardBody(
            inputMode = appState.keyboardPreferences.activeInputMode,
            editorInfo = editorInfo,
            keyHeight = keyHeight,
            onKeyChar = onKeyChar,
            onBackspace = onBackspace,
            onSpace = onSpace,
            onEnter = onEnter,
            onSwitchAlphabet = { onChangeLayoutMode(ImeLayoutMode.ALPHABET) },
            onSwitchSymbols = { onChangeLayoutMode(ImeLayoutMode.SYMBOLS) },
            onSwitchIme = onSwitchIme,
          )
        ImeLayoutMode.SYMBOLS ->
          SymbolsKeyboardBody(
            inputMode = appState.keyboardPreferences.activeInputMode,
            editorInfo = editorInfo,
            keyHeight = keyHeight,
            onKeyChar = onKeyChar,
            onBackspace = onBackspace,
            onSpace = onSpace,
            onEnter = onEnter,
            onSwitchAlphabet = { onChangeLayoutMode(ImeLayoutMode.ALPHABET) },
            onSwitchNumbers = { onChangeLayoutMode(ImeLayoutMode.NUMBERS) },
            onSwitchIme = onSwitchIme,
          )
        ImeLayoutMode.DEVANAGARI_DIRECT ->
          DevanagariKeyboardBody(
            editorInfo = editorInfo,
            keyHeight = keyHeight,
            onKeyChar = onKeyChar,
            onBackspace = onBackspace,
            onSpace = onSpace,
            onEnter = onEnter,
            onSwitchAlphabet = { onChangeLayoutMode(ImeLayoutMode.ALPHABET) },
            onSwitchSymbols = { onChangeLayoutMode(ImeLayoutMode.NUMBERS) },
            onSwitchIme = onSwitchIme,
          )
        ImeLayoutMode.EMOJI ->
          EmojiKeyboardBody(
            keyHeight = keyHeight,
            onSelectEmoji = onKeyChar,
            onBackspace = onBackspace,
            onBackToLetters = { onChangeLayoutMode(ImeLayoutMode.ALPHABET) },
          )
      }
    }
  }
}

@Composable
private fun AiToolbarStrip(
  appState: AppUserState,
  onToolbarAction: (AiToolType, ToneProfile?) -> Unit,
  onOpenVoice: () -> Unit,
) {
  val colors = AbhiTheme.colors
  val tonesById = remember(appState.allTones) { appState.allTones.associateBy { it.id } }

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 8.dp, vertical = 4.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    ToolbarPill(
      label = "AI Reply",
      icon = Icons.Outlined.AutoAwesome,
      highlighted = true,
      testTag = "ime_chip_ai_reply",
      onClick = { onToolbarAction(AiToolType.AI_REPLY, null) },
    )
    ToolbarPill(
      label = "Funny",
      highlighted = false,
      testTag = "ime_chip_funny",
      onClick = {
        onToolbarAction(
          AiToolType.REWRITE,
          tonesById["tone_funny"] ?: BuiltInTones.defaults.first(),
        )
      },
    )
    ToolbarPill(
      label = "Teasing",
      highlighted = false,
      testTag = "ime_chip_teasing",
      onClick = {
        onToolbarAction(
          AiToolType.REWRITE,
          tonesById["tone_teasing"] ?: BuiltInTones.defaults.first(),
        )
      },
    )
    ToolbarPill(
      label = "Friendly",
      highlighted = false,
      testTag = "ime_chip_friendly",
      onClick = {
        onToolbarAction(
          AiToolType.REWRITE,
          tonesById["tone_friendly"] ?: BuiltInTones.defaults.first(),
        )
      },
    )
    ToolbarPill(
      label = appState.activeTone.name,
      highlighted = false,
      testTag = "ime_chip_custom_tone",
      onClick = { onToolbarAction(AiToolType.REWRITE, appState.activeTone) },
    )
    ToolbarPill(
      label = "Rewrite",
      highlighted = false,
      testTag = "ime_chip_rewrite",
      onClick = { onToolbarAction(AiToolType.REWRITE, null) },
    )
    ToolbarPill(
      label = "Translate",
      highlighted = false,
      testTag = "ime_chip_translate",
      onClick = { onToolbarAction(AiToolType.TRANSLATE, null) },
    )
    ToolbarPill(
      label = "Shorten",
      highlighted = false,
      testTag = "ime_chip_shorten",
      onClick = { onToolbarAction(AiToolType.SHORTEN, null) },
    )
    ToolbarPill(
      label = "Expand",
      highlighted = false,
      testTag = "ime_chip_expand",
      onClick = { onToolbarAction(AiToolType.EXPAND, null) },
    )
    ToolbarPill(
      label = "Voice",
      icon = Icons.Outlined.Mic,
      highlighted = false,
      testTag = "ime_chip_voice",
      onClick = onOpenVoice,
    )
    if (appState.privacySettings.privacyModeEnabled) {
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = colors.warningSoft,
      ) {
        Text(
          text = "Privacy Mode",
          style = MaterialTheme.typography.labelSmall,
          color = colors.warning,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
      }
    }
  }
}

@Composable
private fun ToolbarPill(
  label: String,
  icon: ImageVector? = null,
  highlighted: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  val colors = AbhiTheme.colors
  Surface(
    modifier =
      Modifier.clip(RoundedCornerShape(999.dp)).clickable(onClick = onClick).testTag(testTag),
    shape = RoundedCornerShape(999.dp),
    color = if (highlighted) colors.purple else colors.surface,
    border = if (highlighted) null else BorderStroke(1.dp, colors.border),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (highlighted) Color.White else colors.purple,
          modifier = Modifier.size(14.dp),
        )
        Spacer(Modifier.width(5.dp))
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Medium,
        color = if (highlighted) Color.White else colors.textPrimary,
      )
    }
  }
}

@Composable
private fun LanguageCandidateStrip(
  inputMode: KeyboardInputMode,
  composingWord: String,
  layoutMode: ImeLayoutMode,
  onSelectTransliteration: (String) -> Unit,
  onInsertHinglishChip: (String) -> Unit,
  onToggleDevanagariDirect: () -> Unit,
) {
  val colors = AbhiTheme.colors
  if (inputMode == KeyboardInputMode.ENGLISH && layoutMode != ImeLayoutMode.DEVANAGARI_DIRECT) return

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 8.dp, vertical = 3.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (inputMode == KeyboardInputMode.HINDI) {
      Surface(
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onToggleDevanagariDirect),
        color = colors.purpleSoft,
        shape = RoundedCornerShape(8.dp),
      ) {
        Text(
          text = if (layoutMode == ImeLayoutMode.DEVANAGARI_DIRECT) "ABC→हि" else "अ आ इ",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.SemiBold,
          color = colors.purple,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
      }
      HindiTransliterator.candidatesFor(composingWord).forEach { candidate ->
        Surface(
          modifier =
            Modifier.clip(RoundedCornerShape(8.dp)).clickable {
              onSelectTransliteration(candidate)
            },
          color = colors.surface,
          border = BorderStroke(1.dp, colors.border),
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = candidate,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textPrimary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }
    } else if (inputMode == KeyboardInputMode.HINGLISH) {
      HindiTransliterator.hinglishQuickWords.forEach { word ->
        Surface(
          modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onInsertHinglishChip(word) },
          color = colors.surface,
          border = BorderStroke(1.dp, colors.border),
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = word,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textPrimary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun AlphabetKeyboardBody(
  shiftState: ShiftState,
  inputMode: KeyboardInputMode,
  editorInfo: EditorInfo?,
  keyHeight: Dp,
  onKeyChar: (String) -> Unit,
  onToggleShift: (Boolean) -> Unit,
  onBackspace: () -> Unit,
  onSpace: () -> Unit,
  onEnter: () -> Unit,
  onSwitchSymbols: () -> Unit,
  onOpenEmoji: () -> Unit,
  onCycleInputMode: () -> Unit,
  onSwitchIme: () -> Unit,
) {
  val row1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
  val row2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
  val row3 = listOf("z", "x", "c", "v", "b", "n", "m")
  val isUpper = shiftState != ShiftState.OFF

  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      row1.forEach { ch ->
        val label = if (isUpper) ch.uppercase() else ch
        KeyCap(label = label, height = keyHeight, modifier = Modifier.weight(1f)) {
          onKeyChar(label)
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      row2.forEach { ch ->
        val label = if (isUpper) ch.uppercase() else ch
        KeyCap(label = label, height = keyHeight, modifier = Modifier.weight(1f)) {
          onKeyChar(label)
        }
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      ShiftKeyCap(
        shiftState = shiftState,
        height = keyHeight,
        modifier = Modifier.weight(1.45f),
        onTap = { onToggleShift(false) },
        onLongPress = { onToggleShift(true) },
      )
      row3.forEach { ch ->
        val label = if (isUpper) ch.uppercase() else ch
        KeyCap(label = label, height = keyHeight, modifier = Modifier.weight(1f)) {
          onKeyChar(label)
        }
      }
      BackspaceKeyCap(
        height = keyHeight,
        modifier = Modifier.weight(1.45f),
        onBackspace = onBackspace,
      )
    }

    BottomFunctionRow(
      leftLabel = "?123",
      inputMode = inputMode,
      editorInfo = editorInfo,
      keyHeight = keyHeight,
      onLeftAction = onSwitchSymbols,
      onComma = { onKeyChar(",") },
      onOpenEmoji = onOpenEmoji,
      onCycleInputMode = onCycleInputMode,
      onSwitchIme = onSwitchIme,
      onSpace = onSpace,
      onPeriod = { onKeyChar(".") },
      onEnter = onEnter,
    )
  }
}

@Composable
private fun NumbersKeyboardBody(
  inputMode: KeyboardInputMode,
  editorInfo: EditorInfo?,
  keyHeight: Dp,
  onKeyChar: (String) -> Unit,
  onBackspace: () -> Unit,
  onSpace: () -> Unit,
  onEnter: () -> Unit,
  onSwitchAlphabet: () -> Unit,
  onSwitchSymbols: () -> Unit,
  onSwitchIme: () -> Unit,
) {
  val row1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
  val row2 = listOf("@", "#", "₹", "_", "&", "-", "+", "(", ")", "/")
  val row3 = listOf("*", "\"", "'", ":", ";", "!", "?")

  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      row1.forEach { ch ->
        KeyCap(label = ch, height = keyHeight, modifier = Modifier.weight(1f)) { onKeyChar(ch) }
      }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      row2.forEach { ch ->
        KeyCap(label = ch, height = keyHeight, modifier = Modifier.weight(1f)) { onKeyChar(ch) }
      }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      SpecialTextKeyCap(
        label = "=\\<",
        height = keyHeight,
        modifier = Modifier.weight(1.45f),
        onClick = onSwitchSymbols,
      )
      row3.forEach { ch ->
        KeyCap(label = ch, height = keyHeight, modifier = Modifier.weight(1f)) { onKeyChar(ch) }
      }
      BackspaceKeyCap(
        height = keyHeight,
        modifier = Modifier.weight(1.45f),
        onBackspace = onBackspace,
      )
    }
    BottomFunctionRow(
      leftLabel = "ABC",
      inputMode = inputMode,
      editorInfo = editorInfo,
      keyHeight = keyHeight,
      onLeftAction = onSwitchAlphabet,
      onComma = { onKeyChar(",") },
      onOpenEmoji = null,
      onCycleInputMode = null,
      onSwitchIme = onSwitchIme,
      onSpace = onSpace,
      onPeriod = { onKeyChar(".") },
      onEnter = onEnter,
    )
  }
}

@Composable
private fun SymbolsKeyboardBody(
  inputMode: KeyboardInputMode,
  editorInfo: EditorInfo?,
  keyHeight: Dp,
  onKeyChar: (String) -> Unit,
  onBackspace: () -> Unit,
  onSpace: () -> Unit,
  onEnter: () -> Unit,
  onSwitchAlphabet: () -> Unit,
  onSwitchNumbers: () -> Unit,
  onSwitchIme: () -> Unit,
) {
  val row1 = listOf("~", "`", "|", "•", "√", "π", "÷", "×", "§", "Δ")
  val row2 = listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\")
  val row3 = listOf("%", "©", "®", "™", "✓", "[", "]")

  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      row1.forEach { ch ->
        KeyCap(label = ch, height = keyHeight, modifier = Modifier.weight(1f)) { onKeyChar(ch) }
      }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      row2.forEach { ch ->
        KeyCap(label = ch, height = keyHeight, modifier = Modifier.weight(1f)) { onKeyChar(ch) }
      }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      SpecialTextKeyCap(
        label = "?123",
        height = keyHeight,
        modifier = Modifier.weight(1.45f),
        onClick = onSwitchNumbers,
      )
      row3.forEach { ch ->
        KeyCap(label = ch, height = keyHeight, modifier = Modifier.weight(1f)) { onKeyChar(ch) }
      }
      BackspaceKeyCap(
        height = keyHeight,
        modifier = Modifier.weight(1.45f),
        onBackspace = onBackspace,
      )
    }
    BottomFunctionRow(
      leftLabel = "ABC",
      inputMode = inputMode,
      editorInfo = editorInfo,
      keyHeight = keyHeight,
      onLeftAction = onSwitchAlphabet,
      onComma = { onKeyChar("<") },
      onOpenEmoji = null,
      onCycleInputMode = null,
      onSwitchIme = onSwitchIme,
      onSpace = onSpace,
      onPeriod = { onKeyChar(">") },
      onEnter = onEnter,
    )
  }
}

@Composable
private fun DevanagariKeyboardBody(
  editorInfo: EditorInfo?,
  keyHeight: Dp,
  onKeyChar: (String) -> Unit,
  onBackspace: () -> Unit,
  onSpace: () -> Unit,
  onEnter: () -> Unit,
  onSwitchAlphabet: () -> Unit,
  onSwitchSymbols: () -> Unit,
  onSwitchIme: () -> Unit,
) {
  val vowels = listOf("अ", "आ", "इ", "ई", "उ", "ऊ", "ए", "ऐ", "ओ", "औ")
  val row1 = listOf("ा", "ि", "ी", "ु", "ू", "े", "ै", "ो", "ौ", "ं")
  val row2 = listOf("क", "ख", "ग", "च", "ज", "त", "द", "न", "प", "ब")
  val row3 = listOf("म", "य", "र", "ल", "व", "स", "ह", "्")

  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
    verticalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
      vowels.forEach { ch ->
        KeyCap(label = ch, height = keyHeight * 0.84f, modifier = Modifier.weight(1f)) {
          onKeyChar(ch)
        }
      }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
      row1.forEach { ch ->
        KeyCap(label = ch, height = keyHeight * 0.88f, modifier = Modifier.weight(1f)) {
          onKeyChar(ch)
        }
      }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
      row2.forEach { ch ->
        KeyCap(label = ch, height = keyHeight * 0.88f, modifier = Modifier.weight(1f)) {
          onKeyChar(ch)
        }
      }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
      SpecialTextKeyCap(
        label = "ABC",
        height = keyHeight * 0.88f,
        modifier = Modifier.weight(1.3f),
        onClick = onSwitchAlphabet,
      )
      row3.forEach { ch ->
        KeyCap(label = ch, height = keyHeight * 0.88f, modifier = Modifier.weight(1f)) {
          onKeyChar(ch)
        }
      }
      BackspaceKeyCap(
        height = keyHeight * 0.88f,
        modifier = Modifier.weight(1.3f),
        onBackspace = onBackspace,
      )
    }
    BottomFunctionRow(
      leftLabel = "?123",
      inputMode = KeyboardInputMode.HINDI,
      editorInfo = editorInfo,
      keyHeight = keyHeight * 0.9f,
      onLeftAction = onSwitchSymbols,
      onComma = { onKeyChar(",") },
      onOpenEmoji = null,
      onCycleInputMode = onSwitchAlphabet,
      onSwitchIme = onSwitchIme,
      onSpace = onSpace,
      onPeriod = { onKeyChar("।") },
      onEnter = onEnter,
    )
  }
}

@Composable
private fun EmojiKeyboardBody(
  keyHeight: Dp,
  onSelectEmoji: (String) -> Unit,
  onBackspace: () -> Unit,
  onBackToLetters: () -> Unit,
) {
  val colors = AbhiTheme.colors
  val categories =
    remember {
      listOf(
        "Faces" to listOf("😀", "😂", "😅", "😊", "😉", "😍", "🥰", "😎", "🤔", "😴", "😭", "🤯", "🥳", "🙃"),
        "Hands" to listOf("👍", "👎", "👏", "🙌", "🙏", "🤝", "✌️", "🤞", "🫶", "💪", "👌", "🫡"),
        "Hearts" to listOf("❤️", "💜", "💙", "✨", "🔥", "🎉", "💯", "🌟", "☕", "🚀", "📌", "✅"),
      )
    }
  var selectedCategory by remember { mutableStateOf(0) }

  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      categories.forEachIndexed { index, (name, _) ->
        Surface(
          modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable { selectedCategory = index },
          color = if (selectedCategory == index) colors.purpleSoft else colors.surface,
          shape = RoundedCornerShape(999.dp),
        ) {
          Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            color = if (selectedCategory == index) colors.purple else colors.textSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }
    }

    val emojis = categories[selectedCategory].second
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      emojis.chunked(7).forEach { rowEmojis ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          rowEmojis.forEach { emoji ->
            KeyCap(label = emoji, height = keyHeight, modifier = Modifier.weight(1f)) {
              onSelectEmoji(emoji)
            }
          }
          repeat(7 - rowEmojis.size) { Spacer(Modifier.weight(1f)) }
        }
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      SpecialTextKeyCap(
        label = "ABC",
        height = keyHeight,
        modifier = Modifier.weight(1.5f),
        onClick = onBackToLetters,
      )
      Spacer(Modifier.weight(3f))
      BackspaceKeyCap(
        height = keyHeight,
        modifier = Modifier.weight(1.5f),
        onBackspace = onBackspace,
      )
    }
  }
}

@Composable
private fun BottomFunctionRow(
  leftLabel: String,
  inputMode: KeyboardInputMode,
  editorInfo: EditorInfo?,
  keyHeight: Dp,
  onLeftAction: () -> Unit,
  onComma: () -> Unit,
  onOpenEmoji: (() -> Unit)?,
  onCycleInputMode: (() -> Unit)?,
  onSwitchIme: () -> Unit,
  onSpace: () -> Unit,
  onPeriod: () -> Unit,
  onEnter: () -> Unit,
) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
    SpecialTextKeyCap(
      label = leftLabel,
      height = keyHeight,
      modifier = Modifier.weight(1.35f),
      onClick = onLeftAction,
    )
    KeyCap(label = ",", height = keyHeight, modifier = Modifier.weight(0.85f), onClick = onComma)

    if (onOpenEmoji != null) {
      SpecialIconKeyCap(
        icon = Icons.Outlined.SentimentSatisfied,
        contentDescription = "Emoji picker",
        height = keyHeight,
        modifier = Modifier.weight(0.95f),
        onClick = onOpenEmoji,
      )
    }

    SpecialIconKeyCap(
      icon = Icons.Outlined.Language,
      contentDescription = "Switch keyboard or language",
      height = keyHeight,
      modifier = Modifier.weight(0.95f),
      onClick = { onCycleInputMode?.invoke() ?: onSwitchIme() },
      onLongClick = onSwitchIme,
    )

    SpaceKeyCap(
      label = "${inputMode.shortTag} · ABHI AI KEYBOARD",
      height = keyHeight,
      modifier = Modifier.weight(3.2f),
      onClick = onSpace,
      onLongClick = onSwitchIme,
    )

    KeyCap(label = ".", height = keyHeight, modifier = Modifier.weight(0.85f), onClick = onPeriod)

    EnterActionKeyCap(
      editorInfo = editorInfo,
      height = keyHeight,
      modifier = Modifier.weight(1.45f),
      onClick = onEnter,
    )
  }
}

@Composable
private fun KeyCap(
  label: String,
  height: Dp,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val colors = AbhiTheme.colors
  Surface(
    modifier = modifier.height(height).clip(RoundedCornerShape(9.dp)).clickable(onClick = onClick),
    shape = RoundedCornerShape(9.dp),
    color = if (colors.isDark) colors.surface else Color.White.copy(alpha = 0.88f),
    border = if (colors.isDark) null else BorderStroke(0.75.dp, Color.White.copy(alpha = 0.94f)),
    shadowElevation = 0.75.dp,
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = label,
        fontSize = 18.sp,
        fontWeight = FontWeight.Normal,
        color = colors.textPrimary,
      )
    }
  }
}

@Composable
private fun SpecialTextKeyCap(
  label: String,
  height: Dp,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val colors = AbhiTheme.colors
  val specialBg = if (colors.isDark) Color(0xFF282834) else Color(0xFFECEBF8).copy(alpha = 0.84f)
  Surface(
    modifier = modifier.height(height).clip(RoundedCornerShape(9.dp)).clickable(onClick = onClick),
    shape = RoundedCornerShape(9.dp),
    color = specialBg,
    border = if (colors.isDark) null else BorderStroke(0.75.dp, Color.White.copy(alpha = 0.85f)),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = label,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = colors.textPrimary,
      )
    }
  }
}

@Composable
private fun SpecialIconKeyCap(
  icon: ImageVector,
  contentDescription: String,
  height: Dp,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
  onLongClick: (() -> Unit)? = null,
) {
  val colors = AbhiTheme.colors
  val specialBg = if (colors.isDark) Color(0xFF282834) else Color(0xFFECEBF8).copy(alpha = 0.84f)
  Surface(
    modifier =
      modifier
        .height(height)
        .clip(RoundedCornerShape(9.dp))
        .pointerInput(onClick, onLongClick) {
          detectTapGestures(
            onTap = { onClick() },
            onLongPress = { onLongClick?.invoke() },
          )
        },
    shape = RoundedCornerShape(9.dp),
    color = specialBg,
    border = if (colors.isDark) null else BorderStroke(0.75.dp, Color.White.copy(alpha = 0.85f)),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = colors.textPrimary,
        modifier = Modifier.size(19.dp),
      )
    }
  }
}

@Composable
private fun ShiftKeyCap(
  shiftState: ShiftState,
  height: Dp,
  modifier: Modifier = Modifier,
  onTap: () -> Unit,
  onLongPress: () -> Unit,
) {
  val colors = AbhiTheme.colors
  val bg =
    when (shiftState) {
      ShiftState.OFF -> if (colors.isDark) Color(0xFF282834) else Color(0xFFECEBF8).copy(alpha = 0.84f)
      ShiftState.SINGLE -> colors.purpleSoft
      ShiftState.CAPS_LOCK -> colors.purple
    }
  val tint =
    when (shiftState) {
      ShiftState.OFF -> colors.textPrimary
      ShiftState.SINGLE -> colors.purple
      ShiftState.CAPS_LOCK -> Color.White
    }

  Surface(
    modifier =
      modifier
        .height(height)
        .clip(RoundedCornerShape(9.dp))
        .pointerInput(Unit) {
          detectTapGestures(onTap = { onTap() }, onLongPress = { onLongPress() })
        },
    shape = RoundedCornerShape(9.dp),
    color = bg,
    border =
      if (!colors.isDark && shiftState == ShiftState.OFF) {
        BorderStroke(0.75.dp, Color.White.copy(alpha = 0.85f))
      } else null,
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = Icons.Outlined.KeyboardCapslock,
        contentDescription = "Shift",
        tint = tint,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

@Composable
private fun BackspaceKeyCap(
  height: Dp,
  modifier: Modifier = Modifier,
  onBackspace: () -> Unit,
) {
  val colors = AbhiTheme.colors
  val specialBg = if (colors.isDark) Color(0xFF282834) else Color(0xFFECEBF8).copy(alpha = 0.84f)
  val scope = rememberCoroutineScope()

  Surface(
    modifier =
      modifier
        .height(height)
        .clip(RoundedCornerShape(9.dp))
        .pointerInput(Unit) {
          detectTapGestures(
            onPress = {
              onBackspace()
              val repeatJob =
                scope.launch {
                  delay(360)
                  while (true) {
                    onBackspace()
                    delay(55)
                  }
                }
              tryAwaitRelease()
              repeatJob.cancel()
            }
          )
        },
    shape = RoundedCornerShape(9.dp),
    color = specialBg,
    border = if (colors.isDark) null else BorderStroke(0.75.dp, Color.White.copy(alpha = 0.85f)),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = Icons.AutoMirrored.Outlined.Backspace,
        contentDescription = "Delete",
        tint = colors.textPrimary,
        modifier = Modifier.size(19.dp),
      )
    }
  }
}

@Composable
private fun SpaceKeyCap(
  label: String,
  height: Dp,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
) {
  val colors = AbhiTheme.colors
  Surface(
    modifier =
      modifier
        .height(height)
        .clip(RoundedCornerShape(9.dp))
        .pointerInput(Unit) {
          detectTapGestures(onTap = { onClick() }, onLongPress = { onLongClick() })
        },
    shape = RoundedCornerShape(9.dp),
    color = if (colors.isDark) colors.surface else Color.White.copy(alpha = 0.88f),
    border = if (colors.isDark) null else BorderStroke(0.75.dp, Color.White.copy(alpha = 0.94f)),
    shadowElevation = 0.75.dp,
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = colors.textSecondary,
      )
    }
  }
}

@Composable
private fun EnterActionKeyCap(
  editorInfo: EditorInfo?,
  height: Dp,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val colors = AbhiTheme.colors
  val action = (editorInfo?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
  val label =
    when (action) {
      EditorInfo.IME_ACTION_SEND -> "Send"
      EditorInfo.IME_ACTION_SEARCH -> "Search"
      EditorInfo.IME_ACTION_NEXT -> "Next"
      EditorInfo.IME_ACTION_DONE -> "Done"
      EditorInfo.IME_ACTION_GO -> "Go"
      else -> null
    }

  Surface(
    modifier = modifier.height(height).clip(RoundedCornerShape(9.dp)).clickable(onClick = onClick),
    shape = RoundedCornerShape(9.dp),
    color = colors.purple,
  ) {
    Box(contentAlignment = Alignment.Center) {
      if (label != null) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
          color = Color.White,
        )
      } else {
        Icon(
          imageVector = Icons.AutoMirrored.Outlined.KeyboardReturn,
          contentDescription = "Enter",
          tint = Color.White,
          modifier = Modifier.size(19.dp),
        )
      }
    }
  }
}
