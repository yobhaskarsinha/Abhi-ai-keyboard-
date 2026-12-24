package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Spellcheck
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.AppUserState
import com.example.domain.model.AiSuggestion
import com.example.domain.model.AiToolType
import com.example.domain.model.LanguageOption
import com.example.domain.model.ProviderErrorType
import com.example.domain.model.ReplyLength
import com.example.domain.model.ToneProfile
import com.example.domain.model.WritingStyleProfile
import com.example.ui.ToolExecutionState
import com.example.ui.components.AbhiBrandMark
import com.example.ui.components.AbhiCard
import com.example.ui.components.AbhiCenteredTopBar
import com.example.ui.components.AbhiCircleIconButton
import com.example.ui.components.AbhiGlowSendButton
import com.example.ui.components.AbhiLuminousOrb
import com.example.ui.components.AbhiPrimaryButton
import com.example.ui.components.AbhiScreenHeader
import com.example.ui.components.AbhiSecondaryButton
import com.example.ui.components.AbhiStatusBadge
import com.example.ui.components.EditorialAccentHeadline
import com.example.ui.components.StaggeredReveal
import com.example.ui.components.StatusTone
import com.example.ui.components.assistantAtmosphere
import com.example.ui.components.pastelAtmosphere
import com.example.ui.theme.AbhiTheme

@Composable
fun AiToolsHubScreen(
  appState: AppUserState,
  onOpenTool: (AiToolType) -> Unit,
  onOpenVoice: () -> Unit,
) {
  val colors = AbhiTheme.colors
  Column(
    modifier =
      Modifier.fillMaxSize()
        .pastelAtmosphere(colors.isDark)
        .verticalScroll(rememberScrollState())
        .statusBarsPadding()
        .padding(horizontal = 20.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    AbhiScreenHeader(
      title = "AI Writing Tools",
      subtitle = "Refine drafts, translate naturally, or craft replies in your chosen tone.",
    )

    // Featured AI Writing Assistant card (inspired by center reference screen)
    StaggeredReveal(delayMillis = 20) {
      AbhiCard(
        highlighted = true,
        onClick = { onOpenTool(AiToolType.CUSTOM_INSTRUCTION) },
        modifier = Modifier.testTag("ai_hub_assistant_card"),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          AbhiLuminousOrb(size = 44.dp)
          Spacer(Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            EditorialAccentHeadline(
              prefix = "What's on ",
              accentWord = "your",
              suffix = " mind?",
              fontSize = 18.sp,
              textAlign = androidx.compose.ui.text.style.TextAlign.Start,
            )
            Spacer(Modifier.height(2.dp))
            Text(
              text = "Open AI Writing Assistant for custom instructions and multi-option drafts.",
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary,
            )
          }
        }
      }
    }

    val toolEntries =
      listOf(
        Triple(AiToolType.AI_REPLY, Icons.Outlined.AutoAwesome, "Paste received message context & generate 3–5 replies."),
        Triple(AiToolType.HUMANIZE, Icons.Outlined.AutoFixHigh, "Make stiff or robotic writing sound warm and natural."),
        Triple(AiToolType.TRANSLATE, Icons.Outlined.Translate, "Natural conversational English, Hindi, and Hinglish translation."),
        Triple(AiToolType.REWRITE, Icons.Outlined.EditNote, "Transform text into any built-in or custom tone."),
        Triple(AiToolType.GRAMMAR_POLISH, Icons.Outlined.Spellcheck, "Fix grammar, spelling, and clarity while keeping your voice."),
      )

    toolEntries.forEachIndexed { idx, (type, icon, desc) ->
      StaggeredReveal(delayMillis = 70 + idx * 50) {
        ToolRowCard(
          title = type.title,
          description = desc,
          icon = icon,
          onClick = { onOpenTool(type) },
        )
      }
    }

    StaggeredReveal(delayMillis = 320) {
      ToolRowCard(
        title = "Voice Instructions",
        description = "Dictate how you want a reply to sound (microphone starts only on tap).",
        icon = Icons.Outlined.Mic,
        onClick = onOpenVoice,
      )
    }
  }
}

@Composable
private fun ToolRowCard(
  title: String,
  description: String,
  icon: ImageVector,
  onClick: () -> Unit,
) {
  val colors = AbhiTheme.colors
  AbhiCard(onClick = onClick) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(colors.purpleSoft),
        contentAlignment = Alignment.Center,
      ) {
        Icon(imageVector = icon, contentDescription = null, tint = colors.purple)
      }
      Spacer(Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(text = title, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
        Spacer(Modifier.height(2.dp))
        Text(text = description, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
      }
    }
  }
}

@Composable
fun AiToolWorkbenchScreen(
  toolType: AiToolType,
  appState: AppUserState,
  toolState: ToolExecutionState,
  prefilledInstruction: String,
  onConsumePrefilledInstruction: () -> Unit,
  onRunTool: (
    toolType: AiToolType,
    inputText: String,
    instruction: String,
    sourceLanguage: LanguageOption,
    targetLanguage: LanguageOption,
    tone: ToneProfile,
    writingProfile: WritingStyleProfile?,
  ) -> Unit,
  onResetResult: () -> Unit,
  onOpenVoice: () -> Unit,
  onOpenProviderSettings: () -> Unit,
  onBack: () -> Unit,
) {
  val colors = AbhiTheme.colors
  val context = LocalContext.current

  var inputText by remember(toolType) { mutableStateOf("") }
  var instructionText by remember(toolType) { mutableStateOf("") }
  var sourceLanguage by remember(toolType) { mutableStateOf(LanguageOption.AUTO) }
  var targetLanguage by remember(toolType) {
    mutableStateOf(
      if (toolType == AiToolType.TRANSLATE && appState.preferredOutputLanguage == LanguageOption.AUTO) {
        LanguageOption.HINGLISH
      } else {
        appState.preferredOutputLanguage
      }
    )
  }
  var selectedTone by remember(toolType, appState.activeToneId) { mutableStateOf(appState.activeTone) }
  var selectedStyle by remember(toolType, appState.activeWritingProfileId) {
    mutableStateOf(appState.activeWritingProfile)
  }
  var selectedLength by remember(toolType) { mutableStateOf(selectedTone.replyLength) }
  var showConsentDialog by remember { mutableStateOf(false) }
  var copiedNotice by remember { mutableStateOf<String?>(null) }
  var editingSuggestion by remember { mutableStateOf<AiSuggestion?>(null) }
  var editedSuggestionText by remember { mutableStateOf("") }

  LaunchedEffect(prefilledInstruction) {
    if (prefilledInstruction.isNotBlank()) {
      instructionText = prefilledInstruction
      onConsumePrefilledInstruction()
    }
  }

  LaunchedEffect(toolType) { onResetResult() }

  fun submitWithConsentCheck() {
    val effectiveTone = selectedTone.copy(replyLength = selectedLength)
    if (appState.privacySettings.requireExplicitConsentBeforeSend) {
      showConsentDialog = true
    } else {
      onRunTool(
        toolType,
        inputText,
        instructionText,
        sourceLanguage,
        targetLanguage,
        effectiveTone,
        selectedStyle,
      )
    }
  }

  var showOptionalContext by remember(toolType) { mutableStateOf(false) }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .then(
          if (toolType == AiToolType.CUSTOM_INSTRUCTION) {
            Modifier.assistantAtmosphere()
          } else {
            Modifier.pastelAtmosphere(colors.isDark)
          }
        ),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 760.dp)
          .fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (toolType == AiToolType.CUSTOM_INSTRUCTION) {
        // Exact Center Reference Phone Header: circular white left button, centered "ABHI AI KEYBOARD", circular white close button
        AbhiCenteredTopBar(
          title = "ABHI AI KEYBOARD",
          leftContent = {
            AbhiCircleIconButton(
              icon = Icons.Outlined.Tune,
              contentDescription = "Toggle context and tone options",
              onClick = { showOptionalContext = !showOptionalContext },
              tint = if (showOptionalContext) colors.purple else colors.textPrimary,
              modifier = Modifier.testTag("assistant_context_toggle"),
            )
          },
          rightContent = {
            AbhiCircleIconButton(
              icon = Icons.Outlined.Close,
              contentDescription = "Close",
              onClick = onBack,
              modifier = Modifier.testTag("header_back_button"),
            )
          },
        )
      } else {
        AbhiScreenHeader(
          title =
            when (toolType) {
              AiToolType.TRANSLATE -> "Translate naturally"
              AiToolType.REWRITE -> "Rewrite in any style"
              else -> toolType.title
            },
          subtitle =
            when (toolType) {
              AiToolType.HUMANIZE -> "Make your writing sound more natural while keeping your meaning."
              AiToolType.TRANSLATE -> "Keep the meaning, tone, and conversational feel."
              AiToolType.REWRITE -> "Change the way it sounds without changing what you mean."
              AiToolType.GRAMMAR_POLISH -> "Make your message clearer, cleaner, and easier to read."
              AiToolType.AI_REPLY -> "Paste a message you received to draft 3–5 reply choices."
              else -> toolType.subtitle
            },
          onBack = onBack,
        )
      }

      Column(
        modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        if (toolType == AiToolType.CUSTOM_INSTRUCTION) {
          if (toolState is ToolExecutionState.Idle || toolState is ToolExecutionState.Loading) {
            Spacer(Modifier.weight(0.55f))
            StaggeredReveal(delayMillis = 30) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                AbhiLuminousOrb(size = 132.dp)
                Spacer(Modifier.height(6.dp))
                EditorialAccentHeadline(
                  prefix = "What's on ",
                  accentWord = "your",
                  suffix = " mind?",
                  fontSize = 30.sp,
                  textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                  text = "Share ideas and let ABHI AI KEYBOARD create personalized\nactions for everyday tasks.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = colors.textSecondary,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.padding(horizontal = 16.dp),
                )
              }
            }
            Spacer(Modifier.weight(0.45f))
          }

          if (showOptionalContext || inputText.isNotBlank()) {
            AbhiCard {
              OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.fillMaxWidth().testTag("tool_input_field"),
                label = { Text("Optional context or draft to edit") },
                placeholder = { Text("Paste a message or draft here...") },
                minLines = 2,
                maxLines = 4,
              )
              Spacer(Modifier.height(10.dp))
              Text("Tone", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
              Spacer(Modifier.height(6.dp))
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                appState.allTones.take(10).forEach { tone ->
                  FilterChip(
                    selected = tone.id == selectedTone.id,
                    onClick = { selectedTone = tone },
                    label = { Text(tone.name) },
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.purpleSoft,
                        selectedLabelColor = colors.purple,
                      ),
                  )
                }
              }
            }
          }
        } else {
        // Translate language pair bar
        if (toolType == AiToolType.TRANSLATE) {
          AbhiCard {
            Text("Language pair", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
            Spacer(Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("From", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                LanguageChipRow(
                  options = listOf(LanguageOption.AUTO, LanguageOption.ENGLISH, LanguageOption.HINDI, LanguageOption.HINGLISH),
                  selected = sourceLanguage,
                  onSelect = { sourceLanguage = it },
                )
              }
              IconButton(
                onClick = {
                  if (sourceLanguage != LanguageOption.AUTO) {
                    val tmp = sourceLanguage
                    sourceLanguage = targetLanguage
                    targetLanguage = tmp
                  }
                }
              ) {
                Icon(Icons.Outlined.SwapHoriz, contentDescription = "Swap languages", tint = colors.purple)
              }
            }
            Spacer(Modifier.height(6.dp))
            Text("To", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
            LanguageChipRow(
              options = listOf(LanguageOption.ENGLISH, LanguageOption.HINDI, LanguageOption.HINGLISH, LanguageOption.MIXED),
              selected = targetLanguage,
              onSelect = { targetLanguage = it },
            )
            Spacer(Modifier.height(6.dp))
            Text(
              text = "Hinglish produces natural mixed Hindi-English writing in Roman script.",
              style = MaterialTheme.typography.labelSmall,
              color = colors.textTertiary,
            )
          }
        }

        // Standard workbench input card
        AbhiCard {
          OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            modifier = Modifier.fillMaxWidth().testTag("tool_input_field"),
            label = {
              Text(
                when (toolType) {
                  AiToolType.AI_REPLY -> "Message / context you want to reply to"
                  else -> "Your text"
                }
              )
            },
            placeholder = {
              Text(
                when (toolType) {
                  AiToolType.AI_REPLY -> "Paste the message you received..."
                  AiToolType.TRANSLATE -> "Enter English, Hindi, or Hinglish text..."
                  else -> "Paste or write your message..."
                }
              )
            },
            minLines = 3,
            maxLines = 6,
          )

          if (toolType != AiToolType.GRAMMAR_POLISH) {
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
              value = instructionText,
              onValueChange = { instructionText = it },
              modifier = Modifier.fillMaxWidth().testTag("tool_instruction_field"),
              label = { Text("Instruction (optional)") },
              placeholder = { Text("e.g., Keep it warm and short in Hinglish") },
              trailingIcon = {
                IconButton(onClick = onOpenVoice) {
                  Icon(Icons.Outlined.Mic, contentDescription = "Voice instruction", tint = colors.purple)
                }
              },
              singleLine = true,
            )
          }

          if (toolType != AiToolType.TRANSLATE && toolType != AiToolType.GRAMMAR_POLISH) {
            Spacer(Modifier.height(12.dp))
            Text("Tone", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
            Spacer(Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              appState.allTones.forEach { tone ->
                FilterChip(
                  selected = tone.id == selectedTone.id,
                  onClick = { selectedTone = tone },
                  label = { Text(tone.name) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = colors.purpleSoft,
                      selectedLabelColor = colors.purple,
                    ),
                )
              }
            }

            if (toolType == AiToolType.REWRITE || toolType == AiToolType.HUMANIZE) {
              Spacer(Modifier.height(8.dp))
              Text("Output language & length", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
              LanguageChipRow(
                options = listOf(LanguageOption.AUTO, LanguageOption.ENGLISH, LanguageOption.HINGLISH, LanguageOption.HINDI),
                selected = targetLanguage,
                onSelect = { targetLanguage = it },
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReplyLength.entries.forEach { len ->
                  FilterChip(
                    selected = selectedLength == len,
                    onClick = { selectedLength = len },
                    label = { Text(len.label) },
                  )
                }
              }
            }

            if (appState.writingProfiles.isNotEmpty()) {
              Spacer(Modifier.height(8.dp))
              Text("Writing style profile", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                FilterChip(
                  selected = selectedStyle == null,
                  onClick = { selectedStyle = null },
                  label = { Text("None") },
                )
                appState.writingProfiles.forEach { prof ->
                  FilterChip(
                    selected = selectedStyle?.id == prof.id,
                    onClick = { selectedStyle = prof },
                    label = { Text(prof.name) },
                  )
                }
              }
            }
          }

          Spacer(Modifier.height(14.dp))
          val canSubmit = inputText.isNotBlank() || instructionText.isNotBlank()
          AbhiPrimaryButton(
            text =
              when (toolType) {
                AiToolType.HUMANIZE -> "Humanize"
                AiToolType.TRANSLATE -> "Translate"
                AiToolType.REWRITE -> "Rewrite"
                AiToolType.GRAMMAR_POLISH -> "Polish"
                AiToolType.AI_REPLY -> "Generate replies"
                else -> "Generate"
              },
            onClick = ::submitWithConsentCheck,
            enabled = canSubmit && toolState !is ToolExecutionState.Loading,
            modifier = Modifier.fillMaxWidth().testTag("tool_submit_button"),
            icon = Icons.Outlined.Send,
          )
        }
      }

      // Output states
      when (toolState) {
        is ToolExecutionState.Idle -> {
          if (toolType != AiToolType.CUSTOM_INSTRUCTION && inputText.isBlank() && instructionText.isBlank()) {
            AbhiCard {
              Text(
                text = "Enter text or an instruction above to generate options. Results never send automatically.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
              )
            }
          }
        }
        is ToolExecutionState.Loading -> {
          AbhiCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
              CircularProgressIndicator(modifier = Modifier.size(22.dp), color = colors.purple, strokeWidth = 2.5.dp)
              Spacer(Modifier.width(12.dp))
              Text("Generating suggestions with Gemini...", style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
            }
          }
        }
        is ToolExecutionState.Error -> {
          AbhiCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = colors.error)
              Spacer(Modifier.width(10.dp))
              Text(toolState.message, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              if (toolState.errorType == ProviderErrorType.INVALID_KEY ||
                toolState.errorType == ProviderErrorType.BACKEND_UNCONFIGURED
              ) {
                AbhiPrimaryButton(
                  text = "Open AI Settings",
                  onClick = onOpenProviderSettings,
                  modifier = Modifier.weight(1f),
                )
              }
              AbhiSecondaryButton(
                text = "Retry",
                onClick = ::submitWithConsentCheck,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
        is ToolExecutionState.Success -> {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Suggestions", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            Row(verticalAlignment = Alignment.CenterVertically) {
              if (copiedNotice != null) {
                AbhiStatusBadge(copiedNotice!!, StatusTone.SUCCESS)
                Spacer(Modifier.width(8.dp))
              }
              IconButton(onClick = ::submitWithConsentCheck) {
                Icon(Icons.Outlined.Refresh, contentDescription = "Regenerate", tint = colors.purple)
              }
            }
          }

          if (inputText.isNotBlank() &&
            (toolType == AiToolType.HUMANIZE || toolType == AiToolType.REWRITE || toolType == AiToolType.GRAMMAR_POLISH)
          ) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = colors.surfaceSubtle,
              border = BorderStroke(1.dp, colors.border),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text("Original", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                Spacer(Modifier.height(4.dp))
                Text(inputText, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
              }
            }
          }

          toolState.suggestions.forEachIndexed { idx, suggestion ->
            val displaySuggestion =
              if (editingSuggestion?.id == suggestion.id) {
                suggestion.copy(text = editedSuggestionText)
              } else {
                suggestion
              }
            StaggeredReveal(delayMillis = idx * 60, key = suggestion.id) {
              AbhiCard {
                if (editingSuggestion?.id == suggestion.id) {
                  OutlinedTextField(
                    value = editedSuggestionText,
                    onValueChange = { editedSuggestionText = it },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 5,
                  )
                  Spacer(Modifier.height(8.dp))
                  Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = { editingSuggestion = null }) { Text("Done editing") }
                  }
                } else {
                  Text(
                    text = displaySuggestion.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textPrimary,
                  )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "${displaySuggestion.toneLabel} · ${displaySuggestion.languageLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                  )
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                      onClick = {
                        editingSuggestion = suggestion
                        editedSuggestionText = displaySuggestion.text
                      }
                    ) {
                      Icon(Icons.Outlined.Edit, contentDescription = "Edit suggestion", tint = colors.textSecondary)
                    }
                    IconButton(
                      onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("ABHI AI KEYBOARD Result", displaySuggestion.text))
                        copiedNotice = "Copied option ${idx + 1}"
                      }
                    ) {
                      Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy suggestion", tint = colors.purple)
                    }
                  }
                }
              }
            }
          }

          Text(
            text = "In the companion app, copy any suggestion to paste into another app. Use the keyboard toolbar inside other apps for direct insertion.",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textTertiary,
          )
        }
      }
      } // End scrollable main column

      if (toolType == AiToolType.CUSTOM_INSTRUCTION) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
                "Create a Custom Action",
                "Reply in Hinglish",
                "Make this funnier",
                "Make it shorter",
                "Sound more polite",
                "Rewrite professionally",
              )
              .forEach { chip ->
                val active = instructionText == chip
                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color = if (active) colors.purpleSoft else Color.White.copy(alpha = 0.90f),
                  border = BorderStroke(1.dp, if (active) colors.purple.copy(alpha = 0.35f) else Color.White),
                  shadowElevation = 2.dp,
                  onClick = { instructionText = chip },
                ) {
                  Text(
                    text = chip,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = if (active) colors.purple else colors.textPrimary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                  )
                }
              }
          }

          Surface(
            shape = RoundedCornerShape(999.dp),
            color = Color.White.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, Color.White),
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth(),
          ) {
            OutlinedTextField(
              value = instructionText,
              onValueChange = { instructionText = it },
              modifier = Modifier.fillMaxWidth().testTag("tool_instruction_field"),
              placeholder = { Text("Chat with ABHI AI KEYBOARD...", color = colors.textTertiary) },
              leadingIcon = {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = colors.textTertiary)
              },
              trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  IconButton(onClick = onOpenVoice) {
                    Icon(Icons.Outlined.Mic, contentDescription = "Voice instruction", tint = colors.textSecondary)
                  }
                  val canSend = inputText.isNotBlank() || instructionText.isNotBlank()
                  AbhiGlowSendButton(
                    onClick = ::submitWithConsentCheck,
                    enabled = canSend && toolState !is ToolExecutionState.Loading,
                    contentDescription = "Generate",
                    modifier = Modifier.padding(end = 2.dp).testTag("tool_submit_button"),
                  )
                }
              },
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = Color.Transparent,
                  unfocusedBorderColor = Color.Transparent,
                  focusedContainerColor = Color.Transparent,
                  unfocusedContainerColor = Color.Transparent,
                ),
              shape = RoundedCornerShape(999.dp),
              singleLine = true,
            )
          }
        }
      }
    }
  }

  if (showConsentDialog) {
    AlertDialog(
      onDismissRequest = { showConsentDialog = false },
      icon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = colors.purple) },
      title = { Text("Send context to Google Gemini?") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text =
              "Destination: Google Gemini (${appState.activeModelDisplayName}) using your personal API key.",
            style = MaterialTheme.typography.bodySmall,
          )
          val preview = (inputText + "\n" + instructionText).trim().take(240)
          Surface(
            color = colors.surfaceSubtle,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = preview.ifBlank { "(Empty)" },
              style = MaterialTheme.typography.bodySmall,
              modifier = Modifier.padding(10.dp),
            )
          }
          Text(
            text = "Purpose: Generate ${toolType.title} suggestions for you to review.",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
          )
        }
      },
      confirmButton = {
        AbhiPrimaryButton(
          text = "Continue",
          onClick = {
            showConsentDialog = false
            onRunTool(
              toolType,
              inputText,
              instructionText,
              sourceLanguage,
              targetLanguage,
              selectedTone.copy(replyLength = selectedLength),
              selectedStyle,
            )
          },
        )
      },
      dismissButton = {
        TextButton(onClick = { showConsentDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun LanguageChipRow(
  options: List<LanguageOption>,
  selected: LanguageOption,
  onSelect: (LanguageOption) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    options.forEach { option ->
      FilterChip(
        selected = option == selected,
        onClick = { onSelect(option) },
        label = { Text(option.shortLabel, style = MaterialTheme.typography.labelSmall) },
      )
    }
  }
}
