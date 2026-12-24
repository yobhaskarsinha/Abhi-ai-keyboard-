package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.data.repository.AppUserState
import com.example.domain.model.DiscoveredGeminiModel
import com.example.domain.model.GeminiModelOption
import com.example.domain.model.PrivacySettings
import com.example.domain.model.ProviderConnectionState
import com.example.domain.model.ProviderType
import com.example.ui.LiveModelsUiState
import com.example.ui.components.AbhiBrandMark
import com.example.ui.components.AbhiCard
import com.example.ui.components.AbhiPrimaryButton
import com.example.ui.components.AbhiScreenHeader
import com.example.ui.components.AbhiSecondaryButton
import com.example.ui.components.AbhiSectionLabel
import com.example.ui.components.AbhiStatusBadge
import com.example.ui.components.AbhiSwitchRow
import com.example.ui.components.StatusTone
import com.example.ui.components.pastelAtmosphere
import com.example.ui.theme.AbhiTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProviderSettingsScreen(
  appState: AppUserState,
  maskedKey: String?,
  liveModelsState: LiveModelsUiState,
  onSelectProvider: (ProviderType) -> Unit,
  onSelectModel: (GeminiModelOption) -> Unit,
  onSelectLiveModel: (DiscoveredGeminiModel) -> Unit,
  onFetchLiveModels: (String?) -> Unit,
  onSaveKey: (String) -> Unit,
  onTestConnection: (String?) -> Unit,
  onRemoveKey: () -> Unit,
  onBack: () -> Unit,
) {
  val colors = AbhiTheme.colors
  var keyInput by remember { mutableStateOf("") }
  var showKeyText by remember { mutableStateOf(false) }
  var keySavedBanner by remember { mutableStateOf<String?>(null) }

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
        title = "Connect Gemini",
        subtitle = "Use your own Gemini API key to power AI features.",
        onBack = onBack,
      )

      // Provider selection
      AbhiCard {
        Text("AI Provider", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        Spacer(Modifier.height(8.dp))
        ProviderType.entries.forEach { provider ->
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onSelectProvider(provider) }
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            RadioButton(
              selected = appState.selectedProvider == provider,
              onClick = { onSelectProvider(provider) },
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(provider.displayName, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
              Text(
                text =
                  if (provider == ProviderType.GEMINI) {
                    "Bring Your Own Key — connects directly over TLS to Google Gemini."
                  } else {
                    "Requires a configured backend proxy with server-side credentials."
                  },
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
              )
            }
          }
        }
      }

      if (appState.selectedProvider == ProviderType.OPENAI) {
        AbhiCard {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = colors.warning)
            Spacer(Modifier.width(10.dp))
            Text("OpenAI backend unavailable", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
          }
          Spacer(Modifier.height(8.dp))
          Text(
            text =
              "OpenAI API keys are never embedded in the APK. A secure backend proxy is required to route OpenAI requests, and a ChatGPT subscription does not automatically include API quota. No backend proxy is configured in this build.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
          )
        }
      } else {
        // Gemini BYOK Card
        AbhiCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Your Gemini API key", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            ProviderBadge(appState.providerConnectionState, appState.selectedProvider)
          }
          Spacer(Modifier.height(8.dp))
          if (maskedKey != null) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = colors.surfaceSubtle,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column {
                  Text("Saved key (masked)", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                  Text(maskedKey, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                }
                Icon(Icons.Outlined.Key, contentDescription = null, tint = colors.purple)
              }
            }
            Spacer(Modifier.height(10.dp))
          }

          OutlinedTextField(
            value = keyInput,
            onValueChange = {
              keyInput = it
              keySavedBanner = null
            },
            modifier = Modifier.fillMaxWidth().testTag("gemini_api_key_input"),
            label = { Text(if (maskedKey == null) "Enter Gemini API key" else "Replace Gemini API key") },
            placeholder = { Text("AIza...") },
            visualTransformation =
              if (showKeyText) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
              IconButton(onClick = { showKeyText = !showKeyText }) {
                Icon(
                  imageVector =
                    if (showKeyText) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                  contentDescription = if (showKeyText) "Hide API key" else "Show API key",
                )
              }
            },
            singleLine = true,
          )

          if (keySavedBanner != null) {
            Spacer(Modifier.height(6.dp))
            Text(keySavedBanner!!, style = MaterialTheme.typography.labelMedium, color = colors.success)
          }

          Spacer(Modifier.height(12.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            AbhiPrimaryButton(
              text = if (maskedKey == null) "Save key" else "Update key",
              onClick = {
                val trimmed = keyInput.trim()
                if (trimmed.isNotEmpty()) {
                  onSaveKey(trimmed)
                  keyInput = ""
                  keySavedBanner = "Key saved locally. Run Test connection to verify."
                }
              },
              enabled = keyInput.isNotBlank(),
              modifier = Modifier.weight(1f).testTag("gemini_save_key_button"),
            )
            AbhiSecondaryButton(
              text = "Test connection",
              onClick = { onTestConnection(keyInput.takeIf { it.isNotBlank() }) },
              enabled =
                (maskedKey != null || keyInput.isNotBlank()) &&
                  appState.providerConnectionState !is ProviderConnectionState.Testing,
              modifier = Modifier.weight(1f).testTag("gemini_test_connection_button"),
            )
          }

          if (maskedKey != null) {
            Spacer(Modifier.height(8.dp))
            TextButton(
              onClick = {
                onRemoveKey()
                keyInput = ""
                keySavedBanner = null
              },
              modifier = Modifier.testTag("gemini_remove_key_button"),
            ) {
              Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = colors.error, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Remove saved key", color = colors.error)
            }
          }
        }

        // Connection Status Panel
        AbhiCard {
          Text("Connection status", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
          Spacer(Modifier.height(8.dp))
          when (val state = appState.providerConnectionState) {
            is ProviderConnectionState.NotConfigured ->
              Text(
                text = "Not configured. Obtain a personal Gemini API key from Google AI Studio and paste it above.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
              )
            is ProviderConnectionState.KeySavedUntested ->
              Text(
                text = "Key ${state.maskedKey} is saved locally, but has not been verified yet.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.warning,
              )
            is ProviderConnectionState.Testing ->
              Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = colors.purple, strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text("Contacting Gemini API...", style = MaterialTheme.typography.bodySmall)
              }
            is ProviderConnectionState.Connected -> {
              val dateText =
                SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(state.testedAtEpochMs))
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = colors.success, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                  text = "Connected to ${state.modelId} (verified $dateText).",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.success,
                )
              }
            }
            is ProviderConnectionState.Error ->
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = colors.error, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(state.message, style = MaterialTheme.typography.bodySmall, color = colors.error)
              }
          }
        }

        // Model selection
        AbhiSectionLabel("Gemini model (verified Dec 2026)")
        AbhiCard {
          Text(
            text = "Active model: ${appState.activeModelDisplayName} (${appState.activeModelId})",
            style = MaterialTheme.typography.labelMedium,
            color = colors.purple,
          )
          Spacer(Modifier.height(8.dp))
          GeminiModelOption.entries.forEach { model ->
            val isSelected =
              appState.customGeminiModelId.isNullOrBlank() && appState.selectedGeminiModel == model
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onSelectModel(model) }
                  .padding(vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(
                selected = isSelected,
                onClick = { onSelectModel(model) },
              )
              Column(modifier = Modifier.weight(1f)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(model.displayName, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                  AbhiStatusBadge(
                    label = model.tierLabel,
                    tone = if (model.tierLabel.contains("Free")) StatusTone.SUCCESS else StatusTone.NEUTRAL,
                  )
                }
                Text(
                  text = model.modelId,
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.purple,
                )
                Text(model.summary, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
              }
            }
          }
          Spacer(Modifier.height(8.dp))
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.surfaceSubtle,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text =
                "Why 2.0/2.5 aren't listed: Google shut down gemini-2.0-flash on June 1, 2026, and deprecated gemini-2.5-flash & gemini-2.5-pro on Dec 1, 2026 (auto-routing legacy calls to gemini-3.5-flash-lite and gemini-3.8-flash).",
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary,
              modifier = Modifier.padding(10.dp),
            )
          }
        }

        // Live API Model Discovery Card
        AbhiCard {
          Text("Live models for your key", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
          Spacer(Modifier.height(4.dp))
          Text(
            text = "Query Google's GET /v1beta/models endpoint using your key to see and pick exact models enabled for your account.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
          )
          Spacer(Modifier.height(10.dp))
          AbhiSecondaryButton(
            text =
              if (liveModelsState is LiveModelsUiState.Loading) "Fetching live models..."
              else "Fetch live models from Gemini",
            onClick = { onFetchLiveModels(keyInput.takeIf { it.isNotBlank() }) },
            enabled =
              (maskedKey != null || keyInput.isNotBlank()) &&
                liveModelsState !is LiveModelsUiState.Loading,
            modifier = Modifier.fillMaxWidth().testTag("gemini_fetch_live_models_button"),
          )
          when (liveModelsState) {
            is LiveModelsUiState.Idle -> Unit
            is LiveModelsUiState.Loading -> {
              Spacer(Modifier.height(10.dp))
              Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = colors.purple, strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("Loading live generateContent models...", style = MaterialTheme.typography.bodySmall)
              }
            }
            is LiveModelsUiState.Error -> {
              Spacer(Modifier.height(8.dp))
              Text(liveModelsState.message, style = MaterialTheme.typography.bodySmall, color = colors.error)
            }
            is LiveModelsUiState.Loaded -> {
              Spacer(Modifier.height(8.dp))
              Text(
                text = "${liveModelsState.models.size} live generateContent models returned by Google:",
                style = MaterialTheme.typography.labelSmall,
                color = colors.success,
              )
              Spacer(Modifier.height(6.dp))
              liveModelsState.models.take(12).forEach { liveModel ->
                val isSelected = appState.activeModelId == liveModel.modelId
                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(10.dp))
                      .clickable { onSelectLiveModel(liveModel) }
                      .padding(vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  RadioButton(
                    selected = isSelected,
                    onClick = { onSelectLiveModel(liveModel) },
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = liveModel.displayName,
                      style = MaterialTheme.typography.labelLarge,
                      color = colors.textPrimary,
                    )
                    Text(
                      text =
                        buildString {
                          append(liveModel.modelId)
                          liveModel.inputTokenLimit?.let { append(" · ${it / 1000}k in") }
                        },
                      style = MaterialTheme.typography.labelSmall,
                      color = colors.purple,
                    )
                  }
                }
              }
            }
          }
        }

        // Security & Responsibility disclosure
        AbhiCard {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Lock, contentDescription = null, tint = colors.purple, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Key security & responsibility", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
          }
          Spacer(Modifier.height(6.dp))
          Text(
            text =
              "Your Gemini API key, billing, and usage quota are your own responsibility. Keys are encrypted locally via Android Keystore (AES-GCM), sent over TLS only when you trigger an AI action, and never logged. Note: No client-side storage can make a secret completely immune to extraction on a compromised or rooted device; a backend proxy provides stronger key isolation.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
          )
        }
      }
    }
  }
}

@Composable
fun PrivacyCentreScreen(
  appState: AppUserState,
  onUpdatePrivacy: ((PrivacySettings) -> PrivacySettings) -> Unit,
  onOpenWritingStyle: () -> Unit,
  onClearWritingProfiles: () -> Unit,
  onClearLocalAiData: () -> Unit,
  onRemoveGeminiKey: () -> Unit,
  onOpenAboutPrivacyPolicy: () -> Unit,
  onBack: () -> Unit,
) {
  val colors = AbhiTheme.colors
  val context = LocalContext.current
  val micGranted =
    ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
      PackageManager.PERMISSION_GRANTED
  var confirmAction by remember { mutableStateOf<String?>(null) }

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
        title = "Privacy Centre",
        subtitle = "You decide what the keyboard can use and what gets shared.",
        onBack = onBack,
      )

      AbhiCard(highlighted = appState.privacySettings.privacyModeEnabled) {
        AbhiSwitchRow(
          title = "Privacy Mode",
          subtitle = "Pauses all AI context processing in both the keyboard and companion app.",
          checked = appState.privacySettings.privacyModeEnabled,
          onCheckedChange = { enabled -> onUpdatePrivacy { it.copy(privacyModeEnabled = enabled) } },
          testTag = "privacy_mode_switch",
        )
        Spacer(Modifier.height(6.dp))
        AbhiSwitchRow(
          title = "Enable AI features",
          subtitle = "Turn AI tools on or off across the keyboard toolbar.",
          checked = appState.privacySettings.aiFeaturesEnabled,
          onCheckedChange = { enabled -> onUpdatePrivacy { it.copy(aiFeaturesEnabled = enabled) } },
        )
      }

      AbhiCard {
        Text("Context sharing controls", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        Spacer(Modifier.height(6.dp))
        AbhiSwitchRow(
          title = "Read active field surrounding text",
          subtitle =
            "When tapped, AI Reply can inspect text around your cursor in non-password fields. Full app chat history is never accessed.",
          checked = appState.privacySettings.allowSurroundingTextContext,
          onCheckedChange = { v -> onUpdatePrivacy { it.copy(allowSurroundingTextContext = v) } },
        )
        AbhiSwitchRow(
          title = "Preview & confirm before sending",
          subtitle =
            "Always show the exact text and provider destination before sending context to Gemini.",
          checked = appState.privacySettings.requireExplicitConsentBeforeSend,
          onCheckedChange = { v ->
            onUpdatePrivacy { it.copy(requireExplicitConsentBeforeSend = v) }
          },
        )
        Spacer(Modifier.height(6.dp))
        Text(
          text =
            "Destination provider: ${appState.selectedProvider.displayName}. Password and sensitive fields are automatically excluded.",
          style = MaterialTheme.typography.labelSmall,
          color = colors.textSecondary,
        )
      }

      AbhiCard {
        Text("Permissions", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        Spacer(Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Microphone (Voice Instructions)", style = MaterialTheme.typography.titleSmall)
            Text(
              "Only used when you explicitly tap Start recording. Never listens in the background.",
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary,
            )
          }
          Spacer(Modifier.width(8.dp))
          AbhiStatusBadge(
            label = if (micGranted) "Granted" else "Not granted",
            tone = if (micGranted) StatusTone.SUCCESS else StatusTone.NEUTRAL,
          )
        }
      }

      AbhiCard {
        Text("Your data controls", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          AbhiSecondaryButton(
            text = "Manage My Writing Style (${appState.writingProfiles.size} profiles)",
            onClick = onOpenWritingStyle,
            modifier = Modifier.fillMaxWidth(),
          )
          AbhiSecondaryButton(
            text = "Delete all writing examples & profiles",
            onClick = { confirmAction = "writing" },
            modifier = Modifier.fillMaxWidth(),
          )
          AbhiSecondaryButton(
            text = "Clear local AI metadata & error logs",
            onClick = { confirmAction = "ai_data" },
            modifier = Modifier.fillMaxWidth(),
          )
          AbhiSecondaryButton(
            text = "Remove saved Gemini API key",
            onClick = { confirmAction = "key" },
            modifier = Modifier.fillMaxWidth(),
          )
          TextButton(onClick = onOpenAboutPrivacyPolicy) {
            Text("Read Privacy Policy summary")
          }
        }
      }
    }
  }

  if (confirmAction != null) {
    AlertDialog(
      onDismissRequest = { confirmAction = null },
      title = { Text("Confirm data removal") },
      text = {
        Text(
          when (confirmAction) {
            "writing" -> "Delete all writing-style profiles and sample messages?"
            "key" -> "Remove your saved Gemini API key from this device?"
            else -> "Clear locally stored technical error logs and connection timestamps?"
          }
        )
      },
      confirmButton = {
        AbhiPrimaryButton(
          text = "Remove",
          onClick = {
            when (confirmAction) {
              "writing" -> onClearWritingProfiles()
              "key" -> onRemoveGeminiKey()
              else -> onClearLocalAiData()
            }
            confirmAction = null
          },
        )
      },
      dismissButton = { TextButton(onClick = { confirmAction = null }) { Text("Cancel") } },
    )
  }
}

@Composable
fun UsageAndAiSettingsScreen(
  appState: AppUserState,
  onUpdatePrivacy: ((PrivacySettings) -> PrivacySettings) -> Unit,
  onOpenProviderSettings: () -> Unit,
  onTestConnection: () -> Unit,
  onClearErrors: () -> Unit,
  onBack: () -> Unit,
) {
  val colors = AbhiTheme.colors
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
        title = "AI & Usage",
        subtitle = "Manage your AI provider status and troubleshoot requests.",
        onBack = onBack,
      )

      AbhiCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(appState.selectedProvider.displayName, style = MaterialTheme.typography.titleMedium)
            Text(
              "Model: ${appState.activeModelDisplayName} (${appState.activeModelId})",
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary,
            )
          }
          ProviderBadge(appState.providerConnectionState, appState.selectedProvider)
        }
        Spacer(Modifier.height(10.dp))
        AbhiSwitchRow(
          title = "AI tools enabled",
          subtitle = "Disable to use Abhi Thakur AI Keyboard purely as an offline keyboard.",
          checked = appState.privacySettings.aiFeaturesEnabled,
          onCheckedChange = { v -> onUpdatePrivacy { it.copy(aiFeaturesEnabled = v) } },
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          AbhiPrimaryButton(
            text = "Test connection",
            onClick = onTestConnection,
            modifier = Modifier.weight(1f),
          )
          AbhiSecondaryButton(
            text = "Provider settings",
            onClick = onOpenProviderSettings,
            modifier = Modifier.weight(1f),
          )
        }
      }

      AbhiCard {
        Text("Quota & usage transparency", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
        Spacer(Modifier.height(6.dp))
        Text(
          text =
            "Because you supply your own Gemini API key, Google AI Studio manages your request quota and billing directly. This app does not fabricate local request counters or prompt histories.",
          style = MaterialTheme.typography.bodySmall,
          color = colors.textSecondary,
        )
      }

      AbhiCard {
        AbhiSwitchRow(
          title = "Store recent technical errors",
          subtitle =
            "Opt-in diagnostic summary (error type and model only — prompts and typed text are never stored).",
          checked = appState.privacySettings.storeTechnicalErrorHistory,
          onCheckedChange = { v -> onUpdatePrivacy { it.copy(storeTechnicalErrorHistory = v) } },
        )
        Spacer(Modifier.height(8.dp))
        if (appState.recentErrors.isEmpty()) {
          Text(
            text = "No recent technical errors recorded.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
          )
        } else {
          appState.recentErrors.forEach { err ->
            val timeStr =
              SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(err.timestampMs))
            Surface(
              color = colors.surfaceSubtle,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
            ) {
              Column(modifier = Modifier.padding(10.dp)) {
                Text(
                  text = "${err.provider} · ${err.model} · $timeStr",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.textSecondary,
                )
                Text(err.errorSummary, style = MaterialTheme.typography.bodySmall, color = colors.error)
              }
            }
          }
          Spacer(Modifier.height(8.dp))
          TextButton(onClick = onClearErrors) { Text("Clear error history") }
        }
      }
    }
  }
}

@Composable
fun AboutAppScreen(onBack: () -> Unit) {
  val colors = AbhiTheme.colors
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
        title = "About App",
        subtitle = "Product details, privacy commitments, and open-source notices.",
        onBack = onBack,
      )

      AbhiCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
          AbhiBrandMark(size = 54.dp)
          Spacer(Modifier.width(14.dp))
          Column {
            Text("Abhi Thakur AI Keyboard", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
            Text(
              text = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary,
            )
          }
        }
        Spacer(Modifier.height(12.dp))
        Text(
          text =
            "A native Android input method with Bring-Your-Own-Key Gemini AI writing tools, English/Hindi/Hinglish support, Tone Studio, and user-controlled context sharing.",
          style = MaterialTheme.typography.bodyMedium,
          color = colors.textSecondary,
        )
      }

      AbhiCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Outlined.Info, contentDescription = null, tint = colors.purple, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text("Privacy Policy Summary", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        }
        Spacer(Modifier.height(8.dp))
        Text(
          text =
            "• Ordinary keystrokes are processed locally on-device and never sent to any server.\n" +
              "• Password and sensitive fields are automatically excluded from context inspection.\n" +
              "• Cloud AI requests occur only when you explicitly tap an AI action and confirm the context preview.\n" +
              "• Writing Style profiles use only examples you deliberately add.\n" +
              "• Voice instructions activate the microphone only after you tap Start recording.\n" +
              "• Your Gemini API key is encrypted locally with Android Keystore and never logged.",
          style = MaterialTheme.typography.bodySmall,
          color = colors.textSecondary,
        )
      }

      AbhiCard {
        Text("Open-source notices", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        Spacer(Modifier.height(6.dp))
        Text(
          text =
            "Built with Android Jetpack (Compose, Material 3, Navigation, DataStore), Kotlin Coroutines, OkHttp, and Moshi.",
          style = MaterialTheme.typography.bodySmall,
          color = colors.textSecondary,
        )
      }
    }
  }
}
