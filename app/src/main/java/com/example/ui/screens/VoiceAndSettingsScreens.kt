package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Preview
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.IconButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.ImeSetupStatus
import com.example.data.repository.AppUserState
import com.example.domain.model.KeyboardInputMode
import com.example.domain.model.KeyboardPreferences
import com.example.domain.model.KeyboardThemeMode
import com.example.domain.model.LanguageOption
import com.example.domain.model.ProviderConnectionState
import com.example.ui.VoiceUiState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.components.AbhiBrandMark
import com.example.ui.components.AbhiCard
import com.example.ui.components.AbhiCenteredTopBar
import com.example.ui.components.AbhiCircleIconButton
import com.example.ui.components.AbhiPrimaryButton
import com.example.ui.components.AbhiScreenHeader
import com.example.ui.components.AbhiSecondaryButton
import com.example.ui.components.AbhiSectionLabel
import com.example.ui.components.AbhiSettingsRow
import com.example.ui.components.AbhiStatusBadge
import com.example.ui.components.AbhiSwitchRow
import com.example.ui.components.StatusTone
import com.example.ui.components.pastelAtmosphere
import com.example.ui.theme.AbhiTheme
import com.example.ui.theme.GradientEnd
import com.example.ui.theme.GradientStart
import kotlin.math.roundToInt

@Composable
fun VoiceInstructionsScreen(
  voiceState: VoiceUiState,
  onStartVoice: () -> Unit,
  onStopVoice: () -> Unit,
  onTranscriptChange: (String) -> Unit,
  onApplyInstruction: (String) -> Unit,
  onBack: () -> Unit,
) {
  val colors = AbhiTheme.colors
  val context = LocalContext.current
  var hasMicPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
        PackageManager.PERMISSION_GRANTED
    )
  }
  var permissionDeniedNotice by remember { mutableStateOf(false) }

  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasMicPermission = granted
      permissionDeniedNotice = !granted
      if (granted) {
        onStartVoice()
      }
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
        title = "Voice Instructions",
        subtitle = "Say how you want your message to sound. Microphone starts only when you tap.",
        onBack = {
          onStopVoice()
          onBack()
        },
      )

      AbhiCard {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Box(
            modifier =
              Modifier.size(72.dp)
                .clip(CircleShape)
                .background(if (voiceState.isListening) colors.errorSoft else colors.purpleSoft),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (voiceState.isListening) Icons.Outlined.Stop else Icons.Outlined.Mic,
              contentDescription = null,
              tint = if (voiceState.isListening) colors.error else colors.purple,
              modifier = Modifier.size(32.dp),
            )
          }
          Spacer(Modifier.height(12.dp))
          Text(
            text =
              when {
                voiceState.isListening -> "Listening... Speak your instruction"
                hasMicPermission -> "Ready when you tap Start recording"
                else -> "Microphone permission is requested only when you tap below"
              },
            style = MaterialTheme.typography.titleSmall,
            color = colors.textPrimary,
          )
          Spacer(Modifier.height(14.dp))
          if (voiceState.isListening) {
            AbhiPrimaryButton(
              text = "Stop recording",
              onClick = onStopVoice,
              icon = Icons.Outlined.Stop,
              modifier = Modifier.fillMaxWidth().testTag("voice_stop_button"),
            )
          } else {
            AbhiPrimaryButton(
              text = "Start recording",
              onClick = {
                if (hasMicPermission) {
                  onStartVoice()
                } else {
                  permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
              },
              icon = Icons.Outlined.Mic,
              modifier = Modifier.fillMaxWidth().testTag("voice_start_button"),
            )
          }
        }
      }

      if (permissionDeniedNotice) {
        AbhiCard {
          Text(
            text = "Microphone permission was denied",
            style = MaterialTheme.typography.titleSmall,
            color = colors.warning,
          )
          Spacer(Modifier.height(4.dp))
          Text(
            text = "You can still type any instruction in the text box below without microphone access.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
          )
        }
      }

      if (!voiceState.errorMessage.isNullOrBlank()) {
        AbhiCard {
          Text(voiceState.errorMessage, style = MaterialTheme.typography.bodySmall, color = colors.error)
        }
      }

      AbhiCard {
        OutlinedTextField(
          value = voiceState.transcript,
          onValueChange = onTranscriptChange,
          modifier = Modifier.fillMaxWidth().testTag("voice_transcript_input"),
          label = { Text("Editable instruction") },
          placeholder = { Text("Type or dictate: e.g., Reply in Hinglish and make it shorter") },
          minLines = 2,
          maxLines = 4,
        )
        Spacer(Modifier.height(12.dp))
        AbhiPrimaryButton(
          text = "Use instruction in AI Assistant",
          onClick = {
            onStopVoice()
            onApplyInstruction(voiceState.transcript.trim())
          },
          enabled = voiceState.transcript.isNotBlank(),
          modifier = Modifier.fillMaxWidth().testTag("voice_use_instruction"),
        )
      }

      AbhiCard {
        Text("Example commands", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
        Spacer(Modifier.height(8.dp))
        listOf(
            "Make it funny.",
            "Reply in Hinglish.",
            "Make it shorter.",
            "Add a little teasing.",
            "Sound more polite.",
            "Give me three different replies.",
          )
          .forEach { example ->
            Surface(
              modifier =
                Modifier.fillMaxWidth()
                  .padding(vertical = 3.dp)
                  .clip(MaterialTheme.shapes.small)
                  .clickable { onTranscriptChange(example) },
              color = colors.surfaceSubtle,
              shape = MaterialTheme.shapes.small,
            ) {
              Text(
                text = example,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textPrimary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
              )
            }
          }
      }
    }
  }
}

@Composable
fun SettingsScreen(
  appState: AppUserState,
  imeStatus: ImeSetupStatus,
  onOpenProviderSettings: () -> Unit,
  onOpenKeyboardSetup: () -> Unit,
  onOpenKeyboardPreview: () -> Unit,
  onOpenToneStudio: () -> Unit,
  onOpenWritingStyle: () -> Unit,
  onOpenVoiceInstructions: () -> Unit,
  onOpenPrivacyCentre: () -> Unit,
  onOpenUsageAi: () -> Unit,
  onOpenAbout: () -> Unit,
  onUpdateKeyboardPrefs: ((KeyboardPreferences) -> KeyboardPreferences) -> Unit,
  onUpdateOutputLanguage: (LanguageOption) -> Unit,
  onUpdateDisplayName: (String) -> Unit,
  onClearWritingExamples: () -> Unit,
  onClearLocalAiData: () -> Unit,
) {
  val colors = AbhiTheme.colors
  var showLanguageDialog by remember { mutableStateOf(false) }
  var showThemeDialog by remember { mutableStateOf(false) }
  var showTypingPrefsDialog by remember { mutableStateOf(false) }
  var showDisplayNameDialog by remember { mutableStateOf(false) }
  var showDeleteConfirm by remember { mutableStateOf<String?>(null) }

  val providerStatusLabel =
    when (appState.providerConnectionState) {
      is ProviderConnectionState.Connected -> "Connected"
      is ProviderConnectionState.KeySavedUntested -> "Untested"
      is ProviderConnectionState.Testing -> "Testing"
      is ProviderConnectionState.Error -> "Error"
      is ProviderConnectionState.NotConfigured -> "Not set"
    }

  Box(modifier = Modifier.fillMaxSize().pastelAtmosphere(colors.isDark), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 760.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .statusBarsPadding()
          .padding(horizontal = 20.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Exact Right Reference Phone Header: circular white left button, centered "Settings", circular white right button
      AbhiCenteredTopBar(
        title = "Settings",
        leftContent = {
          AbhiCircleIconButton(
            icon = Icons.Outlined.Keyboard,
            contentDescription = "Keyboard Setup",
            onClick = onOpenKeyboardSetup,
            modifier = Modifier.testTag("settings_header_keyboard"),
          )
        },
        rightContent = {
          AbhiCircleIconButton(
            icon = Icons.Outlined.Shield,
            contentDescription = "Privacy Centre",
            onClick = onOpenPrivacyCentre,
            modifier = Modifier.testTag("settings_header_privacy"),
          )
        },
      )

      // Exact Right Reference Phone dark hero summary card on light pastel canvas (100% real data)
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF141418),
        shadowElevation = 6.dp,
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              AbhiBrandMark(size = 46.dp, modifier = Modifier.clip(CircleShape))
              Spacer(Modifier.width(12.dp))
              Column {
                Text(
                  text = appState.localDisplayName.ifBlank { "ABHI AI KEYBOARD" },
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = Color.White,
                )
                Text(
                  text = "Local workspace · No account",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFA0A2B0),
                )
              }
            }
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = Color(0xFF1F2028),
              border =
                BorderStroke(
                  1.dp,
                  Brush.linearGradient(listOf(GradientStart.copy(alpha = 0.7f), GradientEnd.copy(alpha = 0.7f))),
                ),
              modifier =
                Modifier.clip(RoundedCornerShape(999.dp))
                  .clickable { showDisplayNameDialog = true },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Outlined.Edit,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(13.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                  text = "Edit",
                  style = MaterialTheme.typography.labelMedium,
                  color = Color.White,
                )
              }
            }
          }
          Spacer(Modifier.height(16.dp))
          HorizontalDivider(color = Color(0xFF282934))
          Spacer(Modifier.height(14.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = if (imeStatus.isReady) "Ready" else if (imeStatus.isEnabledInSystem) "Select" else "Setup",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
              )
              Spacer(Modifier.height(2.dp))
              Text(
                text = "System Keyboard",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFA0A2B0),
              )
            }
            VerticalDivider(
              modifier = Modifier.height(34.dp),
              color = Color(0xFF282934),
            )
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = providerStatusLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
              )
              Spacer(Modifier.height(2.dp))
              Text(
                text = "Gemini BYOK",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFA0A2B0),
              )
            }
          }
        }
      }

      // Group 1 — AI Provider
      AbhiSectionLabel("AI Provider")
      GroupedCard {
        AbhiSettingsRow(
          title = "Gemini API Key",
          subtitle = "Bring your own Google Gemini key",
          statusText = providerStatusLabel,
          icon = Icons.Outlined.Key,
          testTag = "settings_gemini_key",
          onClick = onOpenProviderSettings,
        )
        HorizontalDivider(color = colors.border)
        AbhiSettingsRow(
          title = "Selected Model",
          subtitle = appState.activeModelDisplayName,
          icon = Icons.Outlined.AutoAwesome,
          onClick = onOpenProviderSettings,
        )
        HorizontalDivider(color = colors.border)
        AbhiSettingsRow(
          title = "Optional OpenAI",
          subtitle = "Backend proxy required (not configured)",
          statusText = "Unavailable",
          icon = Icons.Outlined.Tune,
          onClick = onOpenProviderSettings,
        )
      }

      // Group 2 — Keyboard
      AbhiSectionLabel("Keyboard")
      GroupedCard {
        AbhiSettingsRow(
          title = "Keyboard Setup",
          subtitle = "Enable & select in Android settings",
          statusText = if (imeStatus.isReady) "Ready" else "Setup",
          icon = Icons.Outlined.Keyboard,
          testTag = "settings_keyboard_setup",
          onClick = onOpenKeyboardSetup,
        )
        HorizontalDivider(color = colors.border)
        AbhiSettingsRow(
          title = "Keyboard Preview",
          subtitle = "Try the layout and AI toolbar safely",
          icon = Icons.Outlined.Preview,
          onClick = onOpenKeyboardPreview,
        )
        HorizontalDivider(color = colors.border)
        AbhiSettingsRow(
          title = "Language Preferences",
          subtitle = "Typing: ${appState.keyboardPreferences.activeInputMode.label}",
          statusText = appState.preferredOutputLanguage.shortLabel,
          icon = Icons.Outlined.Language,
          onClick = { showLanguageDialog = true },
        )
        HorizontalDivider(color = colors.border)
        AbhiSettingsRow(
          title = "Keyboard Theme",
          subtitle = "Keycap surface and contrast style",
          statusText = appState.keyboardPreferences.themeMode.label,
          icon = Icons.Outlined.Palette,
          onClick = { showThemeDialog = true },
        )
        HorizontalDivider(color = colors.border)
        AbhiSettingsRow(
          title = "Typing & AI Toolbar",
          subtitle = "Haptics, auto-caps, key height, AI bar",
          icon = Icons.Outlined.Tune,
          onClick = { showTypingPrefsDialog = true },
        )
      }

      // Group 3 — Personalisation
      AbhiSectionLabel("Personalisation")
      GroupedCard {
        AbhiSettingsRow(
          title = "Tone Studio",
          subtitle = "Active: ${appState.activeTone.name}",
          icon = Icons.Outlined.Palette,
          onClick = onOpenToneStudio,
        )
        HorizontalDivider(color = colors.border)
        AbhiSettingsRow(
          title = "My Writing Style",
          subtitle = "${appState.writingProfiles.size} profiles saved locally",
          icon = Icons.Outlined.PersonOutline,
          onClick = onOpenWritingStyle,
        )
        HorizontalDivider(color = colors.border)
        AbhiSettingsRow(
          title = "Voice Instructions",
          subtitle = "Dictate writing instructions on tap",
          icon = Icons.Outlined.Mic,
          onClick = onOpenVoiceInstructions,
        )
        HorizontalDivider(color = colors.border)
        AbhiSettingsRow(
          title = "Local Display Name",
          subtitle = appState.localDisplayName.ifBlank { "Optional local label (no account needed)" },
          icon = Icons.Outlined.PersonOutline,
          onClick = { showDisplayNameDialog = true },
        )
      }

      // Group 4 — Privacy
      AbhiSectionLabel("Privacy")
      GroupedCard {
        AbhiSettingsRow(
          title = "Privacy Centre",
          subtitle = "Privacy Mode, context consent & permissions",
          statusText = if (appState.privacySettings.privacyModeEnabled) "Mode ON" else "Active",
          icon = Icons.Outlined.Shield,
          testTag = "settings_privacy_centre",
          onClick = onOpenPrivacyCentre,
        )
        HorizontalDivider(color = colors.border)
        AbhiSettingsRow(
          title = "Delete Writing Examples",
          subtitle = "Remove all saved writing-style profiles",
          icon = Icons.Outlined.DeleteOutline,
          onClick = { showDeleteConfirm = "examples" },
        )
        HorizontalDivider(color = colors.border)
        AbhiSettingsRow(
          title = "Clear Local AI Data",
          subtitle = "Clear verification timestamp and error logs",
          icon = Icons.Outlined.DeleteOutline,
          onClick = { showDeleteConfirm = "ai_data" },
        )
      }

      // Group 5 — About
      AbhiSectionLabel("About & Diagnostics")
      GroupedCard {
        AbhiSettingsRow(
          title = "Usage & AI Settings",
          subtitle = "Provider status, model, and technical errors",
          icon = Icons.Outlined.BarChart,
          onClick = onOpenUsageAi,
        )
        HorizontalDivider(color = colors.border)
        AbhiSettingsRow(
          title = "About App",
          subtitle = "Version info, privacy policy & open-source notices",
          icon = Icons.Outlined.Info,
          onClick = onOpenAbout,
        )
        HorizontalDivider(color = colors.border)
        AbhiSettingsRow(
          title = "Privacy Policy",
          subtitle = "Review how context and keys are handled",
          icon = Icons.Outlined.Policy,
          onClick = onOpenAbout,
        )
      }

      Spacer(Modifier.height(16.dp))
    }
  }

  if (showLanguageDialog) {
    AlertDialog(
      onDismissRequest = { showLanguageDialog = false },
      title = { Text("Language preferences") },
      text = {
        Column {
          Text("Keyboard typing mode", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
          KeyboardInputMode.entries.forEach { mode ->
            Row(
              modifier =
                Modifier.fillMaxWidth().clickable {
                  onUpdateKeyboardPrefs { it.copy(activeInputMode = mode) }
                },
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(
                selected = appState.keyboardPreferences.activeInputMode == mode,
                onClick = { onUpdateKeyboardPrefs { it.copy(activeInputMode = mode) } },
              )
              Text(mode.label, style = MaterialTheme.typography.bodyMedium)
            }
          }
          Spacer(Modifier.height(10.dp))
          Text("Default AI output language", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
          LanguageOption.entries.forEach { lang ->
            Row(
              modifier = Modifier.fillMaxWidth().clickable { onUpdateOutputLanguage(lang) },
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(
                selected = appState.preferredOutputLanguage == lang,
                onClick = { onUpdateOutputLanguage(lang) },
              )
              Text(lang.label, style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
      },
      confirmButton = {
        AbhiPrimaryButton(text = "Done", onClick = { showLanguageDialog = false })
      },
    )
  }

  if (showThemeDialog) {
    AlertDialog(
      onDismissRequest = { showThemeDialog = false },
      title = { Text("Keyboard theme") },
      text = {
        Column {
          KeyboardThemeMode.entries.forEach { mode ->
            Row(
              modifier =
                Modifier.fillMaxWidth().clickable {
                  onUpdateKeyboardPrefs { it.copy(themeMode = mode) }
                },
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(
                selected = appState.keyboardPreferences.themeMode == mode,
                onClick = { onUpdateKeyboardPrefs { it.copy(themeMode = mode) } },
              )
              Text(mode.label, style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
      },
      confirmButton = {
        AbhiPrimaryButton(text = "Done", onClick = { showThemeDialog = false })
      },
    )
  }

  if (showTypingPrefsDialog) {
    val kb = appState.keyboardPreferences
    AlertDialog(
      onDismissRequest = { showTypingPrefsDialog = false },
      title = { Text("Typing & AI toolbar") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          AbhiSwitchRow(
            title = "Show AI toolbar on keyboard",
            subtitle = "Display quick AI Reply, tone, and Rewrite chips above keys",
            checked = kb.showAiToolbar,
            onCheckedChange = { v -> onUpdateKeyboardPrefs { it.copy(showAiToolbar = v) } },
          )
          AbhiSwitchRow(
            title = "Haptic feedback",
            subtitle = "Subtle key press vibration",
            checked = kb.hapticFeedback,
            onCheckedChange = { v -> onUpdateKeyboardPrefs { it.copy(hapticFeedback = v) } },
          )
          AbhiSwitchRow(
            title = "Auto-capitalization",
            subtitle = "Capitalize first letter of sentences",
            checked = kb.autoCapitalization,
            onCheckedChange = { v -> onUpdateKeyboardPrefs { it.copy(autoCapitalization = v) } },
          )
          AbhiSwitchRow(
            title = "Double-space period",
            subtitle = "Insert period + space on quick double tap",
            checked = kb.doubleSpacePeriod,
            onCheckedChange = { v -> onUpdateKeyboardPrefs { it.copy(doubleSpacePeriod = v) } },
          )
          Spacer(Modifier.height(6.dp))
          Text(
            text = "Key height scale: ${(kb.keyHeightScale * 100).roundToInt()}%",
            style = MaterialTheme.typography.labelMedium,
          )
          Slider(
            value = kb.keyHeightScale,
            onValueChange = { s -> onUpdateKeyboardPrefs { it.copy(keyHeightScale = s) } },
            valueRange = 0.85f..1.15f,
          )
        }
      },
      confirmButton = {
        AbhiPrimaryButton(text = "Done", onClick = { showTypingPrefsDialog = false })
      },
    )
  }

  if (showDisplayNameDialog) {
    var nameInput by remember { mutableStateOf(appState.localDisplayName) }
    AlertDialog(
      onDismissRequest = { showDisplayNameDialog = false },
      title = { Text("Local display name") },
      text = {
        OutlinedTextField(
          value = nameInput,
          onValueChange = { nameInput = it },
          label = { Text("Your name (stored locally only)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        AbhiPrimaryButton(
          text = "Save",
          onClick = {
            onUpdateDisplayName(nameInput)
            showDisplayNameDialog = false
          },
        )
      },
      dismissButton = { TextButton(onClick = { showDisplayNameDialog = false }) { Text("Cancel") } },
    )
  }

  if (showDeleteConfirm != null) {
    val isExamples = showDeleteConfirm == "examples"
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = null },
      title = { Text(if (isExamples) "Delete all writing examples?" else "Clear local AI data?") },
      text = {
        Text(
          if (isExamples) {
            "This permanently removes all saved writing-style profiles and samples from this device."
          } else {
            "This clears cached verification timestamps and recent technical error logs."
          }
        )
      },
      confirmButton = {
        AbhiPrimaryButton(
          text = "Delete",
          onClick = {
            if (isExamples) onClearWritingExamples() else onClearLocalAiData()
            showDeleteConfirm = null
          },
        )
      },
      dismissButton = { TextButton(onClick = { showDeleteConfirm = null }) { Text("Cancel") } },
    )
  }
}

@Composable
private fun GroupedCard(content: @Composable () -> Unit) {
  val colors = AbhiTheme.colors
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = colors.surface.copy(alpha = 0.96f),
    border = BorderStroke(1.dp, colors.border.copy(alpha = 0.85f)),
    shadowElevation = 1.dp,
  ) {
    Column { content() }
  }
}
