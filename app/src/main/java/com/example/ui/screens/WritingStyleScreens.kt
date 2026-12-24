package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.repository.AppUserState
import com.example.domain.model.WritingSample
import com.example.domain.model.WritingStyleProfile
import com.example.ui.components.AbhiCard
import com.example.ui.components.AbhiCircleIconButton
import com.example.ui.components.AbhiEmptyState
import com.example.ui.components.AbhiPrimaryButton
import com.example.ui.components.AbhiScreenHeader
import com.example.ui.components.AbhiSecondaryButton
import com.example.ui.components.AbhiSectionLabel
import com.example.ui.components.AbhiStatusBadge
import com.example.ui.components.AbhiSwitchRow
import com.example.ui.components.StatusTone
import com.example.ui.components.pastelAtmosphere
import com.example.ui.theme.AbhiTheme

@Composable
fun WritingStyleScreen(
  appState: AppUserState,
  onToggleGlobalEnabled: (Boolean) -> Unit,
  onSelectActiveProfile: (String?) -> Unit,
  onSaveProfile: (WritingStyleProfile) -> Unit,
  onDeleteProfile: (String) -> Unit,
) {
  val colors = AbhiTheme.colors
  var selectedProfileForEdit by remember { mutableStateOf<WritingStyleProfile?>(null) }
  var showCreateDialog by remember { mutableStateOf(false) }
  var newProfileName by remember { mutableStateOf("") }

  if (selectedProfileForEdit != null) {
    val liveProfile =
      appState.writingProfiles.firstOrNull { it.id == selectedProfileForEdit?.id }
        ?: selectedProfileForEdit!!
    WritingProfileDetailScreen(
      profile = liveProfile,
      isActive = appState.activeWritingProfileId == liveProfile.id,
      onActivate = { onSelectActiveProfile(liveProfile.id) },
      onSave = onSaveProfile,
      onDelete = {
        onDeleteProfile(liveProfile.id)
        selectedProfileForEdit = null
      },
      onBack = { selectedProfileForEdit = null },
    )
    return
  }

  Box(modifier = Modifier.fillMaxSize().pastelAtmosphere(colors.isDark), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 760.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .statusBarsPadding()
          .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      AbhiScreenHeader(
        title = "My Writing Style",
        subtitle = "Use examples you choose to make replies feel more like your own words.",
        trailingContent = {
          AbhiCircleIconButton(
            icon = Icons.Outlined.Add,
            contentDescription = "New writing profile",
            onClick = { showCreateDialog = true },
            modifier = Modifier.testTag("style_new_profile_button"),
          )
        },
      )

      AbhiCard {
        AbhiSwitchRow(
          title = "Apply my writing style",
          subtitle =
            "Combines your active writing profile with any selected tone when generating suggestions.",
          checked = appState.writingStyleGlobalEnabled,
          onCheckedChange = onToggleGlobalEnabled,
          testTag = "style_global_switch",
        )
        Spacer(Modifier.height(8.dp))
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(colors.blueSoft)
              .padding(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Outlined.Shield, contentDescription = null, tint = colors.blue, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text(
            text =
              "Only examples you explicitly add here are used. The keyboard never silently learns from other apps.",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textPrimary,
          )
        }
      }

      AbhiSectionLabel("Your writing profiles")

      if (appState.writingProfiles.isEmpty()) {
        AbhiEmptyState(
          icon = Icons.Outlined.PersonOutline,
          title = "No examples added yet",
          description = "Add messages you wrote yourself to create a personal writing-style profile.",
          actionLabel = "Create writing profile",
          onAction = { showCreateDialog = true },
        )
      } else {
        appState.writingProfiles.forEach { profile ->
          val isActive = appState.activeWritingProfileId == profile.id
          AbhiCard(
            highlighted = isActive,
            onClick = { selectedProfileForEdit = profile },
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(profile.name, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                  if (isActive) {
                    Spacer(Modifier.width(8.dp))
                    AbhiStatusBadge("Active", StatusTone.ACCENT)
                  }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                  text = "${profile.samples.size} samples (${profile.samples.count { it.selected }} selected)",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textSecondary,
                )
              }
              Row {
                IconButton(onClick = { selectedProfileForEdit = profile }) {
                  Icon(Icons.Outlined.Edit, contentDescription = "Edit profile", tint = colors.textSecondary)
                }
                IconButton(onClick = { onDeleteProfile(profile.id) }) {
                  Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete profile", tint = colors.error)
                }
              }
            }
          }
        }
      }
    }
  }

  if (showCreateDialog) {
    AlertDialog(
      onDismissRequest = { showCreateDialog = false },
      title = { Text("Create writing profile") },
      text = {
        OutlinedTextField(
          value = newProfileName,
          onValueChange = { newProfileName = it },
          label = { Text("Profile name") },
          placeholder = { Text("e.g., My Everyday Chat") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        AbhiPrimaryButton(
          text = "Create",
          onClick = {
            val clean = newProfileName.trim().ifBlank { "Personal Style" }
            val created = WritingStyleProfile(id = "style_${System.currentTimeMillis()}", name = clean)
            onSaveProfile(created)
            onSelectActiveProfile(created.id)
            newProfileName = ""
            showCreateDialog = false
            selectedProfileForEdit = created
          },
        )
      },
      dismissButton = {
        TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun WritingProfileDetailScreen(
  profile: WritingStyleProfile,
  isActive: Boolean,
  onActivate: () -> Unit,
  onSave: (WritingStyleProfile) -> Unit,
  onDelete: () -> Unit,
  onBack: () -> Unit,
) {
  val colors = AbhiTheme.colors
  var profileName by remember(profile.id) { mutableStateOf(profile.name) }
  var newSampleText by remember { mutableStateOf("") }
  var editingSample by remember { mutableStateOf<WritingSample?>(null) }
  var editingSampleText by remember { mutableStateOf("") }
  var sentenceLengthNote by remember(profile.id) { mutableStateOf(profile.sentenceLengthNote) }
  var hinglishPattern by remember(profile.id) { mutableStateOf(profile.hinglishMixingPattern) }
  var emojiHabits by remember(profile.id) { mutableStateOf(profile.emojiHabits) }
  var commonExpressions by remember(profile.id) { mutableStateOf(profile.commonExpressions) }
  var punctuationStyle by remember(profile.id) { mutableStateOf(profile.punctuationStyle) }

  fun persistMetadata() {
    onSave(
      profile.copy(
        name = profileName.trim().ifBlank { profile.name },
        sentenceLengthNote = sentenceLengthNote,
        hinglishMixingPattern = hinglishPattern,
        emojiHabits = emojiHabits,
        commonExpressions = commonExpressions,
        punctuationStyle = punctuationStyle,
      )
    )
  }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .pastelAtmosphere(colors.isDark)
        .verticalScroll(rememberScrollState())
        .statusBarsPadding()
        .padding(horizontal = 20.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    AbhiScreenHeader(
      title = profile.name,
      subtitle = "Manage your sample messages and editable style preferences.",
      onBack = {
        persistMetadata()
        onBack()
      },
      trailingContent = {
        if (!isActive) {
          AbhiSecondaryButton(text = "Set active", onClick = onActivate)
        } else {
          AbhiStatusBadge("Active", StatusTone.SUCCESS)
        }
      },
    )

    AbhiCard {
      OutlinedTextField(
        value = profileName,
        onValueChange = { profileName = it },
        label = { Text("Profile name") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
      )
      Spacer(Modifier.height(10.dp))
      AbhiSwitchRow(
        title = "Enable this profile",
        subtitle = "Include selected samples and notes in AI writing prompts.",
        checked = profile.isEnabled,
        onCheckedChange = { enabled -> onSave(profile.copy(isEnabled = enabled)) },
      )
    }

    AbhiCard {
      Text("Add sample message", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
      Spacer(Modifier.height(6.dp))
      OutlinedTextField(
        value = newSampleText,
        onValueChange = { newSampleText = it },
        modifier = Modifier.fillMaxWidth().testTag("style_add_sample_input"),
        label = { Text("Paste a message you wrote") },
        placeholder = { Text("e.g., Haan bhai, 7 baje milte hain cafe pe 😄") },
        maxLines = 3,
      )
      Spacer(Modifier.height(10.dp))
      AbhiPrimaryButton(
        text = "Add example",
        onClick = {
          val trimmed = newSampleText.trim()
          if (trimmed.isNotEmpty()) {
            val sample = WritingSample(id = "smp_${System.currentTimeMillis()}", text = trimmed)
            onSave(profile.copy(samples = profile.samples + sample))
            newSampleText = ""
          }
        },
        enabled = newSampleText.isNotBlank(),
        modifier = Modifier.fillMaxWidth().testTag("style_add_sample_button"),
      )
    }

    AbhiSectionLabel("Your examples (${profile.samples.size})")
    if (profile.samples.isEmpty()) {
      AbhiCard {
        Text(
          text = "No examples added yet. Add 2–5 messages you wrote yourself so AI matches your phrasing.",
          style = MaterialTheme.typography.bodySmall,
          color = colors.textSecondary,
        )
      }
    } else {
      profile.samples.forEach { sample ->
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = colors.surface,
          border = BorderStroke(1.dp, colors.border),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Checkbox(
              checked = sample.selected,
              onCheckedChange = { checked ->
                val updated =
                  profile.samples.map { if (it.id == sample.id) it.copy(selected = checked) else it }
                onSave(profile.copy(samples = updated))
              },
            )
            Text(
              text = sample.text,
              style = MaterialTheme.typography.bodyMedium,
              color = colors.textPrimary,
              modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
            )
            IconButton(
              onClick = {
                editingSample = sample
                editingSampleText = sample.text
              }
            ) {
              Icon(Icons.Outlined.Edit, contentDescription = "Edit example", tint = colors.textSecondary)
            }
            IconButton(
              onClick = {
                val updated = profile.samples.filterNot { it.id == sample.id }
                onSave(profile.copy(samples = updated))
              }
            ) {
              Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete example", tint = colors.error)
            }
          }
        }
      }
    }

    AbhiSectionLabel("Editable style summary")
    AbhiCard {
      Text(
        text = "Adjust these preferences directly. No hidden model training occurs.",
        style = MaterialTheme.typography.labelSmall,
        color = colors.textSecondary,
      )
      Spacer(Modifier.height(10.dp))
      OutlinedTextField(
        value = sentenceLengthNote,
        onValueChange = { sentenceLengthNote = it },
        label = { Text("Sentence length") },
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(
        value = hinglishPattern,
        onValueChange = { hinglishPattern = it },
        label = { Text("Hindi-English mixing pattern") },
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(
        value = emojiHabits,
        onValueChange = { emojiHabits = it },
        label = { Text("Emoji habits") },
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(
        value = commonExpressions,
        onValueChange = { commonExpressions = it },
        label = { Text("Common expressions") },
        placeholder = { Text("e.g., arre, sounds good, scene kya hai") },
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(
        value = punctuationStyle,
        onValueChange = { punctuationStyle = it },
        label = { Text("Punctuation style") },
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(12.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        AbhiSecondaryButton(
          text = "Delete profile",
          onClick = onDelete,
          modifier = Modifier.weight(1f),
        )
        AbhiPrimaryButton(
          text = "Save changes",
          onClick = {
            persistMetadata()
            onBack()
          },
          modifier = Modifier.weight(1f),
        )
      }
    }
  }

  if (editingSample != null) {
    AlertDialog(
      onDismissRequest = { editingSample = null },
      title = { Text("Edit sample") },
      text = {
        OutlinedTextField(
          value = editingSampleText,
          onValueChange = { editingSampleText = it },
          modifier = Modifier.fillMaxWidth(),
          maxLines = 4,
        )
      },
      confirmButton = {
        AbhiPrimaryButton(
          text = "Save",
          onClick = {
            val target = editingSample!!
            val updated =
              profile.samples.map {
                if (it.id == target.id) it.copy(text = editingSampleText.trim()) else it
              }
            onSave(profile.copy(samples = updated))
            editingSample = null
          },
        )
      },
      dismissButton = { TextButton(onClick = { editingSample = null }) { Text("Cancel") } },
    )
  }
}
