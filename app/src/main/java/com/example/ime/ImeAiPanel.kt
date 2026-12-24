package com.example.ime

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.repository.AppUserState
import com.example.domain.model.AiSuggestion
import com.example.domain.model.ContextSource
import com.example.domain.model.LanguageOption
import com.example.domain.model.ToneProfile
import com.example.ui.theme.AbhiTheme

@Composable
fun ImeAiPanelContainer(
  appState: AppUserState,
  panelState: ImeAiPanelState,
  onDismiss: () -> Unit,
  onUpdatePreviewContext: (String) -> Unit,
  onUpdatePreviewInstruction: (String) -> Unit,
  onUpdatePreviewTone: (ToneProfile) -> Unit,
  onUpdatePreviewLanguage: (LanguageOption) -> Unit,
  onConfirmGenerate: (ImeAiPanelState.ContextPreview) -> Unit,
  onInsertSuggestion: (AiSuggestion, Long) -> Unit,
  onCopySuggestion: (AiSuggestion) -> Unit,
  onStartEditSuggestion: (AiSuggestion) -> Unit,
  onUpdateEditedSuggestion: (String) -> Unit,
  onCommitEditedSuggestion: () -> Unit,
  onCancelEditSuggestion: () -> Unit,
  onRegenerate: (ImeAiPanelState.Results) -> Unit,
  onStartVoice: () -> Unit,
  onStopVoice: () -> Unit,
  onVoiceTranscriptChange: (String) -> Unit,
  onSubmitVoice: () -> Unit,
  onOpenCompanionApp: () -> Unit,
) {
  val colors = AbhiTheme.colors
  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 180.dp, max = 300.dp)
        .padding(horizontal = 8.dp, vertical = 6.dp),
    shape = RoundedCornerShape(18.dp),
    color = colors.surface,
    border = BorderStroke(1.dp, colors.border),
    shadowElevation = 2.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
      when (panelState) {
        is ImeAiPanelState.Idle -> Unit
        is ImeAiPanelState.ContextPreview ->
          ContextPreviewContent(
            appState = appState,
            state = panelState,
            onDismiss = onDismiss,
            onUpdateContext = onUpdatePreviewContext,
            onUpdateInstruction = onUpdatePreviewInstruction,
            onUpdateTone = onUpdatePreviewTone,
            onUpdateLanguage = onUpdatePreviewLanguage,
            onConfirmGenerate = { onConfirmGenerate(panelState) },
          )
        is ImeAiPanelState.VoiceInput ->
          VoicePanelContent(
            state = panelState,
            onDismiss = onDismiss,
            onStartVoice = onStartVoice,
            onStopVoice = onStopVoice,
            onTranscriptChange = onVoiceTranscriptChange,
            onSubmit = onSubmitVoice,
            onOpenCompanionApp = onOpenCompanionApp,
          )
        is ImeAiPanelState.Loading ->
          LoadingPanelContent(toolTitle = panelState.toolType.title, onDismiss = onDismiss)
        is ImeAiPanelState.Results ->
          ResultsPanelContent(
            state = panelState,
            onDismiss = onDismiss,
            onInsert = { sug -> onInsertSuggestion(sug, panelState.requestedSessionId) },
            onCopy = onCopySuggestion,
            onEdit = onStartEditSuggestion,
            onRegenerate = { onRegenerate(panelState) },
          )
        is ImeAiPanelState.EditSuggestion ->
          EditSuggestionContent(
            state = panelState,
            onChange = onUpdateEditedSuggestion,
            onCommit = onCommitEditedSuggestion,
            onCancel = onCancelEditSuggestion,
          )
        is ImeAiPanelState.Error ->
          ErrorPanelContent(
            state = panelState,
            onDismiss = onDismiss,
            onOpenCompanionApp = onOpenCompanionApp,
          )
      }
    }
  }
}

@Composable
private fun PanelHeader(title: String, subtitle: String? = null, onDismiss: () -> Unit) {
  val colors = AbhiTheme.colors
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
      Icon(
        imageVector = Icons.Outlined.AutoAwesome,
        contentDescription = null,
        tint = colors.purple,
        modifier = Modifier.size(18.dp),
      )
      Spacer(Modifier.width(8.dp))
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = colors.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
    IconButton(onClick = onDismiss, modifier = Modifier.testTag("ime_panel_close")) {
      Icon(
        imageVector = Icons.Outlined.Close,
        contentDescription = "Close AI panel",
        tint = colors.textSecondary,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

@Composable
private fun ContextPreviewContent(
  appState: AppUserState,
  state: ImeAiPanelState.ContextPreview,
  onDismiss: () -> Unit,
  onUpdateContext: (String) -> Unit,
  onUpdateInstruction: (String) -> Unit,
  onUpdateTone: (ToneProfile) -> Unit,
  onUpdateLanguage: (LanguageOption) -> Unit,
  onConfirmGenerate: () -> Unit,
) {
  val colors = AbhiTheme.colors
  Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
    PanelHeader(
      title = "${state.toolType.title} · Context Preview",
      subtitle = "Provider: Google Gemini (${appState.activeModelDisplayName})",
      onDismiss = onDismiss,
    )

    val sourceNotice =
      when (state.inspection.source) {
        ContextSource.SURROUNDING_CURSOR ->
          "Only text around your active cursor is shown below. Full app chat history is never accessed."
        ContextSource.UNAVAILABLE ->
          state.inspection.reasonIfUnavailable
            ?: "No field text detected. Paste the message you want to reply to or add an instruction."
        ContextSource.MANUAL -> "Using the context you manually entered."
        ContextSource.PROTECTED_FIELD -> "Protected field."
      }

    Box(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(colors.blueSoft)
          .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Outlined.Lock,
          contentDescription = null,
          tint = colors.blue,
          modifier = Modifier.size(14.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
          text = sourceNotice,
          style = MaterialTheme.typography.labelSmall,
          color = colors.textPrimary,
        )
      }
    }

    Spacer(Modifier.height(8.dp))

    OutlinedTextField(
      value = state.editableContext,
      onValueChange = onUpdateContext,
      modifier = Modifier.fillMaxWidth().testTag("ime_context_input"),
      label = { Text("Context sent to Gemini (editable)") },
      placeholder = { Text("Paste message or text to process...") },
      maxLines = 3,
      textStyle = MaterialTheme.typography.bodySmall,
    )

    Spacer(Modifier.height(6.dp))

    OutlinedTextField(
      value = state.customInstruction,
      onValueChange = onUpdateInstruction,
      modifier = Modifier.fillMaxWidth().testTag("ime_instruction_input"),
      label = { Text("Instruction (optional)") },
      placeholder = { Text("e.g., Make it witty in Hinglish") },
      singleLine = true,
      textStyle = MaterialTheme.typography.bodySmall,
    )

    Spacer(Modifier.height(6.dp))

    // Quick tone & language selectors
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      appState.allTones.take(6).forEach { tone ->
        FilterChip(
          selected = tone.id == state.tone.id,
          onClick = { onUpdateTone(tone) },
          label = { Text(tone.name, style = MaterialTheme.typography.labelSmall) },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = colors.purpleSoft,
              selectedLabelColor = colors.purple,
            ),
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      listOf(LanguageOption.AUTO, LanguageOption.ENGLISH, LanguageOption.HINGLISH, LanguageOption.HINDI)
        .forEach { lang ->
          FilterChip(
            selected = lang == state.targetLanguage,
            onClick = { onUpdateLanguage(lang) },
            label = { Text(lang.shortLabel, style = MaterialTheme.typography.labelSmall) },
          )
        }
    }

    Spacer(Modifier.height(8.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.End,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      TextButton(onClick = onDismiss) { Text("Cancel") }
      Spacer(Modifier.width(8.dp))
      Button(
        onClick = onConfirmGenerate,
        modifier = Modifier.testTag("ime_confirm_generate_button"),
        colors = ButtonDefaults.buttonColors(containerColor = colors.purple),
      ) {
        Text("Send & Generate")
      }
    }
  }
}

@Composable
private fun VoicePanelContent(
  state: ImeAiPanelState.VoiceInput,
  onDismiss: () -> Unit,
  onStartVoice: () -> Unit,
  onStopVoice: () -> Unit,
  onTranscriptChange: (String) -> Unit,
  onSubmit: () -> Unit,
  onOpenCompanionApp: () -> Unit,
) {
  val colors = AbhiTheme.colors
  Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
    PanelHeader(
      title = "Voice Instruction",
      subtitle = "Only active while you tap Start Mic",
      onDismiss = onDismiss,
    )

    if (!state.errorMessage.isNullOrBlank()) {
      Text(
        text = state.errorMessage,
        style = MaterialTheme.typography.bodySmall,
        color = colors.error,
        modifier = Modifier.padding(bottom = 6.dp),
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (state.needsMicPermission) {
        OutlinedButton(onClick = onOpenCompanionApp) {
          Icon(Icons.Outlined.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Grant Mic in App")
        }
      } else if (state.isListening) {
        Button(
          onClick = onStopVoice,
          colors = ButtonDefaults.buttonColors(containerColor = colors.error),
        ) {
          Icon(Icons.Outlined.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Listening... Tap to Stop")
        }
      } else {
        Button(
          onClick = onStartVoice,
          colors = ButtonDefaults.buttonColors(containerColor = colors.purple),
        ) {
          Icon(Icons.Outlined.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Start Mic")
        }
      }
    }

    Spacer(Modifier.height(8.dp))
    OutlinedTextField(
      value = state.transcript,
      onValueChange = onTranscriptChange,
      modifier = Modifier.fillMaxWidth(),
      label = { Text("Editable instruction") },
      placeholder = { Text("e.g., Make it shorter and reply in Hinglish") },
      maxLines = 2,
      textStyle = MaterialTheme.typography.bodySmall,
    )

    Spacer(Modifier.height(8.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
      TextButton(onClick = onDismiss) { Text("Cancel") }
      Spacer(Modifier.width(8.dp))
      Button(
        onClick = onSubmit,
        colors = ButtonDefaults.buttonColors(containerColor = colors.purple),
      ) {
        Text("Review & Apply")
      }
    }
  }
}

@Composable
private fun LoadingPanelContent(toolTitle: String, onDismiss: () -> Unit) {
  val colors = AbhiTheme.colors
  Column(modifier = Modifier.fillMaxWidth()) {
    PanelHeader(title = toolTitle, subtitle = "Generating options with Gemini...", onDismiss = onDismiss)
    Box(
      modifier = Modifier.fillMaxWidth().height(110.dp),
      contentAlignment = Alignment.Center,
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator(color = colors.purple, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(10.dp))
        Text(
          text = "Crafting suggestions. You choose before inserting.",
          style = MaterialTheme.typography.bodySmall,
          color = colors.textSecondary,
        )
      }
    }
  }
}

@Composable
private fun ResultsPanelContent(
  state: ImeAiPanelState.Results,
  onDismiss: () -> Unit,
  onInsert: (AiSuggestion) -> Unit,
  onCopy: (AiSuggestion) -> Unit,
  onEdit: (AiSuggestion) -> Unit,
  onRegenerate: () -> Unit,
) {
  val colors = AbhiTheme.colors
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "${state.toolType.title} · ${state.tone.name}",
          style = MaterialTheme.typography.titleSmall,
          color = colors.textPrimary,
        )
        if (!state.statusNotice.isNullOrBlank()) {
          Text(
            text = state.statusNotice,
            style = MaterialTheme.typography.labelSmall,
            color = colors.success,
          )
        }
      }
      IconButton(onClick = onRegenerate, modifier = Modifier.testTag("ime_regenerate_button")) {
        Icon(
          imageVector = Icons.Outlined.Refresh,
          contentDescription = "Regenerate suggestions",
          tint = colors.purple,
          modifier = Modifier.size(20.dp),
        )
      }
      IconButton(onClick = onDismiss) {
        Icon(
          imageVector = Icons.Outlined.Close,
          contentDescription = "Close suggestions",
          tint = colors.textSecondary,
          modifier = Modifier.size(20.dp),
        )
      }
    }

    Column(
      modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      state.suggestions.forEachIndexed { index, suggestion ->
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          color = colors.surfaceSubtle,
          border = BorderStroke(1.dp, colors.border),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text(
              text = suggestion.text,
              style = MaterialTheme.typography.bodyMedium,
              color = colors.textPrimary,
            )
            Spacer(Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "${suggestion.toneLabel} · ${suggestion.languageLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
              )
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                  onClick = { onCopy(suggestion) },
                  modifier = Modifier.testTag("ime_copy_suggestion_$index"),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "Copy suggestion",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp),
                  )
                }
                IconButton(
                  onClick = { onEdit(suggestion) },
                  modifier = Modifier.testTag("ime_edit_suggestion_$index"),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit suggestion",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp),
                  )
                }
                Surface(
                  modifier =
                    Modifier.clip(RoundedCornerShape(999.dp))
                      .clickable { onInsert(suggestion) }
                      .testTag("ime_insert_suggestion_$index"),
                  color = colors.purple,
                  shape = RoundedCornerShape(999.dp),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Check,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onPrimary,
                      modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                      text = "Insert",
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.SemiBold,
                      color = MaterialTheme.colorScheme.onPrimary,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun EditSuggestionContent(
  state: ImeAiPanelState.EditSuggestion,
  onChange: (String) -> Unit,
  onCommit: () -> Unit,
  onCancel: () -> Unit,
) {
  val colors = AbhiTheme.colors
  Column(modifier = Modifier.fillMaxWidth()) {
    PanelHeader(title = "Edit before inserting", onDismiss = onCancel)
    OutlinedTextField(
      value = state.editedText,
      onValueChange = onChange,
      modifier = Modifier.fillMaxWidth(),
      maxLines = 4,
      textStyle = MaterialTheme.typography.bodyMedium,
    )
    Spacer(Modifier.height(8.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
      TextButton(onClick = onCancel) { Text("Back") }
      Spacer(Modifier.width(8.dp))
      Button(
        onClick = onCommit,
        colors = ButtonDefaults.buttonColors(containerColor = colors.purple),
      ) {
        Text("Insert Edited")
      }
    }
  }
}

@Composable
private fun ErrorPanelContent(
  state: ImeAiPanelState.Error,
  onDismiss: () -> Unit,
  onOpenCompanionApp: () -> Unit,
) {
  val colors = AbhiTheme.colors
  Column(modifier = Modifier.fillMaxWidth()) {
    PanelHeader(title = state.title, onDismiss = onDismiss)
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(colors.errorSoft)
          .padding(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Outlined.ErrorOutline,
        contentDescription = null,
        tint = colors.error,
        modifier = Modifier.size(18.dp),
      )
      Spacer(Modifier.width(8.dp))
      Text(
        text = state.message,
        style = MaterialTheme.typography.bodySmall,
        color = colors.textPrimary,
      )
    }
    Spacer(Modifier.height(10.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
      if (state.showOpenSettings) {
        OutlinedButton(onClick = onOpenCompanionApp) {
          Icon(Icons.Outlined.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Open App Settings")
        }
        Spacer(Modifier.width(8.dp))
      }
      Button(
        onClick = onDismiss,
        colors = ButtonDefaults.buttonColors(containerColor = colors.purple),
      ) {
        Text("Back to Keyboard")
      }
    }
  }
}
