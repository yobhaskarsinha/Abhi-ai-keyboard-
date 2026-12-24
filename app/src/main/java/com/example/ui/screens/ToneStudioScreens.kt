package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.repository.AppUserState
import com.example.domain.model.BuiltInTones
import com.example.domain.model.ContextCategory
import com.example.domain.model.EmojiPreference
import com.example.domain.model.LanguageOption
import com.example.domain.model.ReplyLength
import com.example.domain.model.ToneProfile
import com.example.ui.components.AbhiCard
import com.example.ui.components.AbhiCircleIconButton
import com.example.ui.components.AbhiEmptyState
import com.example.ui.components.AbhiPrimaryButton
import com.example.ui.components.AbhiScreenHeader
import com.example.ui.components.AbhiSecondaryButton
import com.example.ui.components.AbhiSectionLabel
import com.example.ui.components.AbhiStatusBadge
import com.example.ui.components.StatusTone
import com.example.ui.components.pastelAtmosphere
import com.example.ui.theme.AbhiTheme
import kotlin.math.roundToInt

@Composable
fun ToneStudioScreen(
  appState: AppUserState,
  onSelectTone: (String) -> Unit,
  onSelectContextCategory: (ContextCategory) -> Unit,
  onAssignToneToContext: (ContextCategory, String) -> Unit,
  onCreateCustomTone: () -> Unit,
  onEditCustomTone: (String) -> Unit,
  onDeleteCustomTone: (String) -> Unit,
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
      title = "Tone Studio",
      subtitle = "Choose how your messages should sound across chats, study groups, and work.",
      trailingContent = {
        AbhiCircleIconButton(
          icon = Icons.Outlined.Add,
          contentDescription = "Create custom tone",
          onClick = onCreateCustomTone,
          modifier = Modifier.testTag("tone_create_button"),
        )
      },
    )

    // Context profiles card
    AbhiCard {
      Text("Context profiles", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
      Spacer(Modifier.height(4.dp))
      Text(
        text = "Switch context presets to apply your preferred tone for that situation.",
        style = MaterialTheme.typography.bodySmall,
        color = colors.textSecondary,
      )
      Spacer(Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ContextCategory.entries.forEach { category ->
          val assignedId =
            appState.contextAssignments.firstOrNull { it.category == category }?.toneId
          val assignedName = appState.allTones.firstOrNull { it.id == assignedId }?.name ?: "Friendly"
          FilterChip(
            selected = appState.activeContextCategory == category,
            onClick = { onSelectContextCategory(category) },
            label = { Text("${category.label} · $assignedName") },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = colors.purpleSoft,
                selectedLabelColor = colors.purple,
              ),
          )
        }
      }
      Spacer(Modifier.height(6.dp))
      Text(
        text =
          "Currently active: ${appState.activeTone.name} for ${appState.activeContextCategory.label}. Tap any tone below to assign it.",
        style = MaterialTheme.typography.labelSmall,
        color = colors.textTertiary,
      )
    }

    // Custom tones section
    AbhiSectionLabel("Custom tones")
    if (appState.customTones.isEmpty()) {
      AbhiEmptyState(
        icon = Icons.Outlined.Palette,
        title = "No custom tones yet",
        description =
          "Create a custom tone with your own humour, formality, emoji style, and example messages.",
        actionLabel = "Create custom tone",
        onAction = onCreateCustomTone,
      )
    } else {
      appState.customTones.forEach { tone ->
        ToneItemCard(
          tone = tone,
          isSelected = tone.id == appState.activeToneId,
          onSelect = {
            onSelectTone(tone.id)
            onAssignToneToContext(appState.activeContextCategory, tone.id)
          },
          onEdit = { onEditCustomTone(tone.id) },
          onDelete = { onDeleteCustomTone(tone.id) },
        )
      }
    }

    // Built-in tones section
    AbhiSectionLabel("Built-in tones")
    BuiltInTones.defaults.forEach { tone ->
      ToneItemCard(
        tone = tone,
        isSelected = tone.id == appState.activeToneId,
        onSelect = {
          onSelectTone(tone.id)
          onAssignToneToContext(appState.activeContextCategory, tone.id)
        },
        onEdit = null,
        onDelete = null,
      )
    }
  }
}

@Composable
private fun ToneItemCard(
  tone: ToneProfile,
  isSelected: Boolean,
  onSelect: () -> Unit,
  onEdit: (() -> Unit)?,
  onDelete: (() -> Unit)?,
) {
  val colors = AbhiTheme.colors
  AbhiCard(highlighted = isSelected, onClick = onSelect) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(tone.name, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
          if (isSelected) {
            Spacer(Modifier.width(8.dp))
            AbhiStatusBadge("Active", StatusTone.ACCENT)
          }
        }
        Spacer(Modifier.height(4.dp))
        Text(tone.description, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
        Spacer(Modifier.height(6.dp))
        Text(
          text =
            "${tone.preferredLanguage.shortLabel} · ${tone.replyLength.label} · Emoji: ${tone.emojiPreference.label}",
          style = MaterialTheme.typography.labelSmall,
          color = colors.textTertiary,
        )
      }
      Row(verticalAlignment = Alignment.CenterVertically) {
        if (onEdit != null) {
          IconButton(onClick = onEdit) {
            Icon(Icons.Outlined.Edit, contentDescription = "Edit ${tone.name}", tint = colors.textSecondary)
          }
        }
        if (onDelete != null) {
          IconButton(onClick = onDelete) {
            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete ${tone.name}", tint = colors.error)
          }
        }
        if (isSelected && onEdit == null) {
          Icon(
            Icons.Outlined.CheckCircle,
            contentDescription = "Selected",
            tint = colors.purple,
            modifier = Modifier.padding(8.dp),
          )
        }
      }
    }
  }
}

@Composable
fun CustomToneEditorScreen(
  existingTone: ToneProfile?,
  onSaveTone: (ToneProfile) -> Unit,
  onBack: () -> Unit,
) {
  val colors = AbhiTheme.colors
  var name by remember(existingTone) { mutableStateOf(existingTone?.name ?: "") }
  var description by remember(existingTone) { mutableStateOf(existingTone?.description ?: "") }
  var preferredLanguage by remember(existingTone) {
    mutableStateOf(existingTone?.preferredLanguage ?: LanguageOption.AUTO)
  }
  var humourLevel by remember(existingTone) { mutableFloatStateOf(existingTone?.humourLevel ?: 0.4f) }
  var formalityLevel by remember(existingTone) {
    mutableFloatStateOf(existingTone?.formalityLevel ?: 0.35f)
  }
  var emojiPref by remember(existingTone) {
    mutableStateOf(existingTone?.emojiPreference ?: EmojiPreference.SUBTLE)
  }
  var replyLength by remember(existingTone) {
    mutableStateOf(existingTone?.replyLength ?: ReplyLength.MEDIUM)
  }
  var vocabulary by remember(existingTone) {
    mutableStateOf(existingTone?.vocabularyPreference ?: "Natural conversational")
  }
  var sampleText by remember(existingTone) {
    mutableStateOf(existingTone?.sampleMessages?.joinToString("\n") ?: "")
  }
  var customInstructions by remember(existingTone) {
    mutableStateOf(existingTone?.customInstructions ?: "")
  }
  var contextCategory by remember(existingTone) {
    mutableStateOf(existingTone?.contextCategory ?: ContextCategory.GENERAL)
  }
  var validationError by remember { mutableStateOf<String?>(null) }

  fun buildProfile(asNewCopy: Boolean): ToneProfile {
    val samples = sampleText.lines().map { it.trim() }.filter { it.isNotEmpty() }
    val id =
      if (asNewCopy || existingTone == null) "custom_${System.currentTimeMillis()}" else existingTone.id
    return ToneProfile(
      id = id,
      name = if (asNewCopy) "${name.trim()} (Copy)" else name.trim(),
      description = description.trim().ifBlank { "Custom tone profile" },
      isBuiltIn = false,
      preferredLanguage = preferredLanguage,
      humourLevel = humourLevel,
      formalityLevel = formalityLevel,
      emojiPreference = emojiPref,
      replyLength = replyLength,
      vocabularyPreference = vocabulary.trim().ifBlank { "Natural conversational" },
      sampleMessages = samples,
      customInstructions = customInstructions.trim(),
      contextCategory = contextCategory,
    )
  }

  Box(modifier = Modifier.fillMaxSize().pastelAtmosphere(colors.isDark), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 720.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .statusBarsPadding()
          .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      AbhiScreenHeader(
        title = if (existingTone == null) "Create custom tone" else "Edit tone",
        subtitle = "Fine-tune how AI adapts your tone. All outputs stay respectful and age-appropriate.",
        onBack = onBack,
      )

      AbhiCard {
        OutlinedTextField(
          value = name,
          onValueChange = {
            name = it
            validationError = null
          },
          modifier = Modifier.fillMaxWidth().testTag("tone_editor_name"),
          label = { Text("Tone name") },
          placeholder = { Text("e.g., Chill College Friend") },
          isError = validationError != null,
          supportingText = validationError?.let { msg -> { Text(msg) } },
          singleLine = true,
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          modifier = Modifier.fillMaxWidth(),
          label = { Text("Description") },
          placeholder = { Text("When should this tone be used?") },
          maxLines = 2,
        )
        Spacer(Modifier.height(12.dp))
        Text("Context category", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ContextCategory.entries.forEach { cat ->
            FilterChip(
              selected = contextCategory == cat,
              onClick = { contextCategory = cat },
              label = { Text(cat.label) },
            )
          }
        }
        Spacer(Modifier.height(8.dp))
        Text("Preferred language", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          LanguageOption.entries.forEach { lang ->
            FilterChip(
              selected = preferredLanguage == lang,
              onClick = { preferredLanguage = lang },
              label = { Text(lang.shortLabel) },
            )
          }
        }
      }

      // Accessible Sliders with visible labels and values
      AbhiCard {
        LabeledSliderSetting(
          label = "Humour level",
          value = humourLevel,
          valueDescription =
            when {
              humourLevel < 0.25f -> "Serious (${(humourLevel * 100).roundToInt()}%)"
              humourLevel < 0.65f -> "Light wit (${(humourLevel * 100).roundToInt()}%)"
              else -> "Playful & funny (${(humourLevel * 100).roundToInt()}%)"
            },
          onValueChange = { humourLevel = it },
        )
        Spacer(Modifier.height(12.dp))
        LabeledSliderSetting(
          label = "Formality level",
          value = formalityLevel,
          valueDescription =
            when {
              formalityLevel < 0.3f -> "Casual (${(formalityLevel * 100).roundToInt()}%)"
              formalityLevel < 0.7f -> "Balanced (${(formalityLevel * 100).roundToInt()}%)"
              else -> "Formal (${(formalityLevel * 100).roundToInt()}%)"
            },
          onValueChange = { formalityLevel = it },
        )
        Spacer(Modifier.height(12.dp))
        Text("Emoji preference", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          EmojiPreference.entries.forEach { pref ->
            FilterChip(
              selected = emojiPref == pref,
              onClick = { emojiPref = pref },
              label = { Text(pref.label) },
            )
          }
        }
        Spacer(Modifier.height(8.dp))
        Text("Reply length", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ReplyLength.entries.forEach { len ->
            FilterChip(
              selected = replyLength == len,
              onClick = { replyLength = len },
              label = { Text(len.label) },
            )
          }
        }
      }

      AbhiCard {
        OutlinedTextField(
          value = vocabulary,
          onValueChange = { vocabulary = it },
          modifier = Modifier.fillMaxWidth(),
          label = { Text("Vocabulary preference") },
          placeholder = { Text("e.g., Simple Hinglish, warm expressions") },
          singleLine = true,
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = sampleText,
          onValueChange = { sampleText = it },
          modifier = Modifier.fillMaxWidth(),
          label = { Text("Sample messages (one per line)") },
          placeholder = { Text("Arre haan bhai, bilkul!\nSounds good, let's catch up at 6.") },
          minLines = 3,
          maxLines = 5,
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = customInstructions,
          onValueChange = { customInstructions = it },
          modifier = Modifier.fillMaxWidth(),
          label = { Text("Custom instructions") },
          placeholder = { Text("Any extra guidance for Gemini...") },
          minLines = 2,
          maxLines = 4,
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        if (existingTone != null) {
          AbhiSecondaryButton(
            text = "Duplicate",
            onClick = {
              if (name.isBlank()) {
                validationError = "Enter a tone name."
                return@AbhiSecondaryButton
              }
              onSaveTone(buildProfile(asNewCopy = true))
              onBack()
            },
            modifier = Modifier.weight(1f),
            icon = Icons.Outlined.ContentCopy,
          )
        }
        AbhiPrimaryButton(
          text = "Save tone",
          onClick = {
            if (name.isBlank()) {
              validationError = "Enter a tone name."
              return@AbhiPrimaryButton
            }
            onSaveTone(buildProfile(asNewCopy = false))
            onBack()
          },
          modifier = Modifier.weight(1.3f).testTag("tone_editor_save"),
        )
      }
    }
  }
}

@Composable
private fun LabeledSliderSetting(
  label: String,
  value: Float,
  valueDescription: String,
  onValueChange: (Float) -> Unit,
) {
  val colors = AbhiTheme.colors
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(label, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
      Surface(shape = RoundedCornerShape(999.dp), color = colors.purpleSoft) {
        Text(
          text = valueDescription,
          style = MaterialTheme.typography.labelSmall,
          color = colors.purple,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
    }
    Slider(
      value = value,
      onValueChange = onValueChange,
      modifier =
        Modifier.fillMaxWidth().semantics {
          contentDescription = "$label: $valueDescription"
        },
    )
  }
}
