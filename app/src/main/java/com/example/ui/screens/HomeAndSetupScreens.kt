package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardReturn
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Spellcheck
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.core.ImeSetupStatus
import com.example.core.ImeSystemUtils
import com.example.data.repository.AppUserState
import com.example.domain.model.AiToolType
import com.example.domain.model.ProviderConnectionState
import com.example.domain.model.ProviderType
import com.example.ui.components.AbhiBrandMark
import com.example.ui.components.AbhiCard
import com.example.ui.components.AbhiCenteredTopBar
import com.example.ui.components.AbhiCircleIconButton
import com.example.ui.components.AbhiLuminousOrb
import com.example.ui.components.AbhiPrimaryButton
import com.example.ui.components.AbhiScreenHeader
import com.example.ui.components.AbhiSecondaryButton
import com.example.ui.components.AbhiSectionLabel
import com.example.ui.components.AbhiStatusBadge
import com.example.ui.components.EditorialAccentHeadline
import com.example.ui.components.FloatingPromptPill
import com.example.ui.components.StaggeredReveal
import com.example.ui.components.StatusTone
import com.example.ui.components.pastelAtmosphere
import com.example.ui.theme.AbhiTheme

@Composable
fun HomeDashboardScreen(
  appState: AppUserState,
  imeStatus: ImeSetupStatus,
  onRefreshImeStatus: () -> Unit,
  onOpenSetupGuide: () -> Unit,
  onOpenKeyboardPreview: () -> Unit,
  onOpenProviderSettings: () -> Unit,
  onTestGeminiConnection: () -> Unit,
  onOpenTool: (AiToolType) -> Unit,
  onOpenVoiceInstructions: () -> Unit,
  onOpenToneStudio: () -> Unit,
  onOpenWritingStyle: () -> Unit,
  onOpenPrivacyCentre: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  val colors = AbhiTheme.colors
  val lifecycleOwner = LocalLifecycleOwner.current
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) onRefreshImeStatus()
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  BoxWithConstraints(
    modifier = Modifier.fillMaxSize().pastelAtmosphere(colors.isDark),
    contentAlignment = Alignment.TopCenter,
  ) {
    val isWide = maxWidth >= 600.dp

    Box(modifier = Modifier.widthIn(max = 860.dp).fillMaxSize()) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Exact Left Phone Header: circular avatar/brand mark left, centered title, circular white button right
        AbhiCenteredTopBar(
          title = "Abhi AI",
          leftContent = {
            Surface(
              shape = CircleShape,
              color = Color.White,
              shadowElevation = 2.dp,
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(CircleShape)
                  .clickable(onClick = onOpenSettings),
            ) {
              AbhiBrandMark(size = 40.dp, modifier = Modifier.clip(CircleShape))
            }
          },
          rightContent = {
            AbhiCircleIconButton(
              icon = Icons.Outlined.Settings,
              contentDescription = "Open Settings",
              onClick = onOpenSettings,
              modifier = Modifier.testTag("home_settings_button"),
            )
          },
        )

        // Exact Translucent Pastel Keyboard Card matching Left Reference Phone
        StaggeredReveal(delayMillis = 30) {
          Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White.copy(alpha = 0.72f),
            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.94f)),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier =
                Modifier.background(
                    Brush.linearGradient(
                      listOf(
                        Color(0xFFD5E6FF).copy(alpha = 0.65f),
                        Color(0xFFE7DAFF).copy(alpha = 0.68f),
                        Color(0xFFFAD3EE).copy(alpha = 0.66f),
                      )
                    )
                  )
                  .padding(horizontal = 9.dp, vertical = 8.dp),
              verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              // Top utility bar matching left phone (Mic + AI icon left, subtle status + Emoji right)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  IconButton(onClick = onOpenVoiceInstructions) {
                    Icon(
                      Icons.Outlined.Mic,
                      contentDescription = "Voice",
                      tint = colors.textPrimary.copy(alpha = 0.75f),
                      modifier = Modifier.size(18.dp),
                    )
                  }
                  IconButton(onClick = { onOpenTool(AiToolType.AI_REPLY) }) {
                    Icon(
                      Icons.Outlined.AutoAwesome,
                      contentDescription = "AI Tools",
                      tint = colors.textPrimary.copy(alpha = 0.75f),
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Box(
                    modifier =
                      Modifier.minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onOpenSetupGuide)
                        .testTag("home_setup_keyboard_button"),
                    contentAlignment = Alignment.Center,
                  ) {
                    when {
                      imeStatus.isReady -> AbhiStatusBadge("Ready", StatusTone.SUCCESS)
                      imeStatus.isEnabledInSystem -> AbhiStatusBadge("Select IME", StatusTone.WARNING)
                      else -> AbhiStatusBadge("Enable IME", StatusTone.NEUTRAL)
                    }
                  }
                  IconButton(
                    onClick = onOpenKeyboardPreview,
                    modifier = Modifier.testTag("home_preview_keyboard_button"),
                  ) {
                    Icon(
                      Icons.Outlined.SentimentSatisfied,
                      contentDescription = "Keyboard Preview & 3-Device Showcase",
                      tint = colors.textPrimary.copy(alpha = 0.75f),
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }

              // Row 1: q w e r t y u i o p (subtle warm peach glow behind 't' matching screenshot)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p").forEach { key ->
                  MiniKeyCap(
                    label = key,
                    warmGlow = key == "t",
                    modifier = Modifier.weight(1f),
                  )
                }
              }
              // Row 2: a s d f g h j k l
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l").forEach { key ->
                  MiniKeyCap(label = key, modifier = Modifier.weight(1f))
                }
              }
              // Row 3: ⇧ z x c v b n m ⌫ (subtle warm glow behind 'm' matching screenshot)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                MiniKeyCap(label = "⇧", modifier = Modifier.weight(1.3f), isSpecial = true)
                listOf("z", "x", "c", "v", "b", "n", "m").forEach { key ->
                  MiniKeyCap(
                    label = key,
                    warmGlow = key == "m",
                    modifier = Modifier.weight(1f),
                  )
                }
                MiniKeyCap(label = "⌫", modifier = Modifier.weight(1.3f), isSpecial = true)
              }
              // Row 4: ABC , [space with tiny sparkle] . ↵
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                MiniKeyCap(label = "ABC", modifier = Modifier.weight(1.45f), isSpecial = true)
                MiniKeyCap(label = ",", modifier = Modifier.weight(0.9f))
                Surface(
                  modifier = Modifier.weight(3.8f).height(34.dp),
                  shape = RoundedCornerShape(8.dp),
                  color = Color.White.copy(alpha = 0.88f),
                  border = BorderStroke(0.75.dp, Color.White),
                  shadowElevation = 0.5.dp,
                ) {
                  Box(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                  ) {
                    Icon(
                      Icons.Outlined.AutoAwesome,
                      contentDescription = null,
                      tint = colors.textTertiary,
                      modifier = Modifier.size(11.dp).align(Alignment.TopStart).padding(top = 2.dp),
                    )
                  }
                }
                MiniKeyCap(label = ".", modifier = Modifier.weight(0.9f))
                MiniKeyCap(label = "↵", modifier = Modifier.weight(1.4f), isSpecial = true)
              }
            }
          }
        }

        // Featured Tools List right below keyboard (exact Left Reference Phone "Humanize Text" section)
        AbhiSectionLabel("Humanize Text")
        val featuredTools =
          listOf(
            QuickToolItem(
              title = "Translate to Any Language",
              description = "Automatically detect source phrasing and translate naturally across languages.",
              icon = Icons.Outlined.Translate,
              iconBgStart = Color(0xFF43A4FF),
              iconBgEnd = Color(0xFF3E68FF),
              metaLeft = "EN · HI · Hinglish",
              metaRight = if (appState.providerConnectionState is ProviderConnectionState.Connected) "Gemini Ready" else "BYOK Gemini",
              tag = "home_tool_translate",
              onClick = { onOpenTool(AiToolType.TRANSLATE) },
            ),
            QuickToolItem(
              title = "Rewrite in Any Style",
              description = "Rewrite any text in your target style while preserving its meaning.",
              icon = Icons.Outlined.EditNote,
              iconBgStart = Color(0xFFFF86A6),
              iconBgEnd = Color(0xFF6B8AFF),
              metaLeft = "${appState.allTones.size} Tone Presets",
              metaRight = "Consent-first",
              tag = "home_tool_rewrite",
              onClick = { onOpenTool(AiToolType.REWRITE) },
            ),
            QuickToolItem(
              title = "Fix Grammar & Polish",
              description = "Improve clarity, flow, and spelling while keeping your voice natural.",
              icon = Icons.Outlined.Spellcheck,
              iconBgStart = Color(0xFF7B6CFF),
              iconBgEnd = Color(0xFF5DC4FF),
              metaLeft = "Instant Review",
              metaRight = "Copy or Insert",
              tag = "home_tool_grammar",
              onClick = { onOpenTool(AiToolType.GRAMMAR_POLISH) },
            ),
            QuickToolItem(
              title = "Humanize Text",
              description = "Make stiff writing sound warm and natural with one tap.",
              icon = Icons.Outlined.AutoFixHigh,
              iconBgStart = Color(0xFFB57CFF),
              iconBgEnd = Color(0xFFF694D4),
              metaLeft = "Style Aware",
              metaRight = "Private Drafts",
              tag = "home_tool_humanize",
              onClick = { onOpenTool(AiToolType.HUMANIZE) },
            ),
          )

        featuredTools.forEachIndexed { idx, item ->
          StaggeredReveal(delayMillis = 70 + idx * 45) {
            FeaturedToolCard(item = item)
          }
        }

        // Setup & AI Connection Cards cleanly below Humanize Text
        AbhiSectionLabel("Keyboard & AI setup")
        AbhiCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("AI connection", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            ProviderBadge(appState.providerConnectionState, appState.selectedProvider)
          }
          Spacer(Modifier.height(6.dp))
          Text(
            text =
              when (val conn = appState.providerConnectionState) {
                is ProviderConnectionState.NotConfigured ->
                  "Add your own Gemini API key to enable AI Reply, Humanize, Rewrite, and Translate."
                is ProviderConnectionState.KeySavedUntested ->
                  "Key ${conn.maskedKey} saved for ${appState.activeModelDisplayName}. Run a connection test."
                is ProviderConnectionState.Testing -> "Testing Gemini API connection..."
                is ProviderConnectionState.Connected ->
                  "Verified with ${appState.activeModelDisplayName}."
                is ProviderConnectionState.Error -> conn.message
              },
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
          )
          Spacer(Modifier.height(12.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            when (appState.providerConnectionState) {
              is ProviderConnectionState.NotConfigured -> {
                AbhiPrimaryButton(
                  text = "Add API key",
                  onClick = onOpenProviderSettings,
                  modifier = Modifier.weight(1f).testTag("home_add_api_key_button"),
                  icon = Icons.Outlined.Key,
                )
              }
              is ProviderConnectionState.KeySavedUntested,
              is ProviderConnectionState.Error -> {
                AbhiPrimaryButton(
                  text = "Test connection",
                  onClick = onTestGeminiConnection,
                  modifier = Modifier.weight(1f).testTag("home_test_connection_button"),
                )
              }
              is ProviderConnectionState.Testing,
              is ProviderConnectionState.Connected -> {
                AbhiSecondaryButton(
                  text = "AI settings",
                  onClick = onOpenProviderSettings,
                  modifier = Modifier.weight(1f),
                )
              }
            }
            AbhiSecondaryButton(
              text = if (imeStatus.isReady) "Setup guide" else "Set up keyboard",
              onClick = onOpenSetupGuide,
              modifier = Modifier.weight(1f),
            )
          }
        }

        // Quick 2-column row for AI Reply & Voice Instruction
        val secondaryTools =
          listOf(
            QuickToolItem(
              title = "AI Reply",
              description = "Draft 3–5 replies from context you choose.",
              icon = Icons.Outlined.AutoAwesome,
              tag = "home_tool_ai_reply",
              onClick = { onOpenTool(AiToolType.AI_REPLY) },
            ),
            QuickToolItem(
              title = "Voice Instruction",
              description = "Tell AI how you want the text to sound.",
              icon = Icons.Outlined.Mic,
              tag = "home_tool_voice",
              onClick = onOpenVoiceInstructions,
            ),
          )
        val cols = if (isWide) 2 else 2
        secondaryTools.chunked(cols).forEach { pair ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            pair.forEach { QuickToolCard(item = it, modifier = Modifier.weight(1f)) }
          }
        }

        // Personalisation & Privacy
        AbhiSectionLabel("Personalisation & privacy")
        AbhiCard(onClick = onOpenWritingStyle) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Icon(Icons.Outlined.PersonOutline, contentDescription = null, tint = colors.purple)
              Spacer(Modifier.width(12.dp))
              Column {
                Text("Your style", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                val activeStyle = appState.activeWritingProfile
                Text(
                  text =
                    if (activeStyle != null) {
                      "${activeStyle.name} · ${activeStyle.samples.count { it.selected }} examples active"
                    } else {
                      "No writing style yet. Add examples you choose to personalise replies."
                    },
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textSecondary,
                )
              }
            }
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = colors.textTertiary)
          }
        }

        AbhiCard(onClick = onOpenToneStudio) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Icon(Icons.Outlined.Palette, contentDescription = null, tint = colors.purple)
              Spacer(Modifier.width(12.dp))
              Column {
                Text("Current tone", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                Text(
                  text = "${appState.activeTone.name} · ${appState.activeContextCategory.label}",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textSecondary,
                )
              }
            }
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = colors.textTertiary)
          }
        }

        AbhiCard(onClick = onOpenPrivacyCentre) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Icon(Icons.Outlined.Shield, contentDescription = null, tint = colors.purple)
              Spacer(Modifier.width(12.dp))
              Column {
                Text("Privacy status", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                Text(
                  text =
                    if (appState.privacySettings.privacyModeEnabled) {
                      "Privacy Mode is ON — AI context processing is paused."
                    } else {
                      "Consent-first context sharing · Password fields always excluded."
                    },
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textSecondary,
                )
              }
            }
            AbhiStatusBadge(
              label = if (appState.privacySettings.privacyModeEnabled) "Paused" else "Protected",
              tone = if (appState.privacySettings.privacyModeEnabled) StatusTone.WARNING else StatusTone.SUCCESS,
            )
          }
        }
      }

      // Subtle frosted fade + floating bottom prompt pill ("What's on your mind?") matching left reference phone
      Box(
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .fillMaxWidth()
            .background(
              Brush.verticalGradient(
                listOf(
                  Color.Transparent,
                  Color(0xFFF6F6FA).copy(alpha = 0.88f),
                  Color(0xFFF6F6FA),
                )
              )
            )
            .padding(horizontal = 20.dp, vertical = 12.dp)
      ) {
        FloatingPromptPill(
          placeholder = "What's on your mind?",
          onClick = { onOpenTool(AiToolType.CUSTOM_INSTRUCTION) },
          onVoiceClick = onOpenVoiceInstructions,
          modifier = Modifier.testTag("home_floating_prompt_pill"),
        )
      }
    }
  }
}

@Composable
private fun MiniKeyCap(
  label: String,
  modifier: Modifier = Modifier,
  isSpecial: Boolean = false,
  warmGlow: Boolean = false,
) {
  val colors = AbhiTheme.colors
  val bgColor =
    when {
      warmGlow -> Color(0xFFFFEDE6).copy(alpha = 0.94f)
      isSpecial -> Color(0xFFECEBF8).copy(alpha = 0.84f)
      else -> Color.White.copy(alpha = 0.90f)
    }
  Surface(
    modifier = modifier.height(34.dp),
    shape = RoundedCornerShape(8.dp),
    color = bgColor,
    border =
      BorderStroke(
        0.75.dp,
        if (warmGlow) Color(0xFFF8CFC2) else Color.White.copy(alpha = 0.88f),
      ),
    shadowElevation = if (warmGlow) 1.5.dp else 0.5.dp,
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(label, fontSize = 12.sp, color = colors.textPrimary, fontWeight = FontWeight.Medium)
    }
  }
}

@Composable
private fun FeaturedToolCard(item: QuickToolItem) {
  val colors = AbhiTheme.colors
  AbhiCard(modifier = Modifier.testTag(item.tag), onClick = item.onClick) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(44.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(
                listOf(item.iconBgStart ?: colors.purple, item.iconBgEnd ?: colors.blue)
              )
            ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = item.icon,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(22.dp),
        )
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = item.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = colors.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = item.description,
          style = MaterialTheme.typography.bodySmall,
          color = colors.textSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(Modifier.width(10.dp))
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
      ) {
        Text(
          text = "Open",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
          color = colors.textPrimary,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
        )
      }
    }
    if (item.metaLeft != null && item.metaRight != null) {
      Spacer(Modifier.height(12.dp))
      HorizontalDivider(color = colors.border.copy(alpha = 0.7f))
      Spacer(Modifier.height(9.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.AutoAwesome,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(14.dp),
          )
          Spacer(Modifier.width(5.dp))
          Text(
            text = item.metaLeft,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.Lock,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(14.dp),
          )
          Spacer(Modifier.width(5.dp))
          Text(
            text = item.metaRight,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
          )
        }
      }
    }
  }
}

@Composable
fun ProviderBadge(state: ProviderConnectionState, provider: ProviderType) {
  if (provider == ProviderType.OPENAI) {
    AbhiStatusBadge("Backend required", StatusTone.NEUTRAL)
    return
  }
  when (state) {
    is ProviderConnectionState.NotConfigured -> AbhiStatusBadge("Not configured", StatusTone.NEUTRAL)
    is ProviderConnectionState.KeySavedUntested -> AbhiStatusBadge("Untested", StatusTone.WARNING)
    is ProviderConnectionState.Testing -> AbhiStatusBadge("Testing", StatusTone.ACCENT)
    is ProviderConnectionState.Connected -> AbhiStatusBadge("Connected", StatusTone.SUCCESS)
    is ProviderConnectionState.Error -> AbhiStatusBadge("Attention", StatusTone.ERROR)
  }
}

private data class QuickToolItem(
  val title: String,
  val description: String,
  val icon: ImageVector,
  val tag: String,
  val onClick: () -> Unit,
  val iconBgStart: Color? = null,
  val iconBgEnd: Color? = null,
  val metaLeft: String? = null,
  val metaRight: String? = null,
)

@Composable
private fun QuickToolCard(item: QuickToolItem, modifier: Modifier = Modifier) {
  val colors = AbhiTheme.colors
  AbhiCard(modifier = modifier.testTag(item.tag), onClick = item.onClick) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(colors.purpleSoft),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = item.icon,
          contentDescription = null,
          tint = colors.purple,
          modifier = Modifier.size(20.dp),
        )
      }
      Icon(
        imageVector = Icons.Outlined.ChevronRight,
        contentDescription = null,
        tint = colors.textTertiary,
        modifier = Modifier.size(18.dp),
      )
    }
    Spacer(Modifier.height(10.dp))
    Text(
      text = item.title,
      style = MaterialTheme.typography.titleSmall,
      color = colors.textPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Spacer(Modifier.height(4.dp))
    Text(
      text = item.description,
      style = MaterialTheme.typography.bodySmall,
      color = colors.textSecondary,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun KeyboardSetupGuideScreen(
  imeStatus: ImeSetupStatus,
  onRefreshStatus: () -> Unit,
  onOpenPreview: () -> Unit,
  onBack: () -> Unit,
) {
  val colors = AbhiTheme.colors
  val context = LocalContext.current
  var settingsError by remember { mutableStateOf<String?>(null) }
  var testInput by remember { mutableStateOf("") }

  val lifecycleOwner = LocalLifecycleOwner.current
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) onRefreshStatus()
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .pastelAtmosphere(colors.isDark)
        .verticalScroll(rememberScrollState())
        .statusBarsPadding()
        .padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    AbhiScreenHeader(
      title = "Set up your keyboard",
      subtitle = "Follow these two system steps to type with Abhi Thakur AI Keyboard.",
      onBack = onBack,
    )

    AbhiCard(highlighted = imeStatus.isReady) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Current system status", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
        when {
          imeStatus.isReady -> AbhiStatusBadge("Keyboard ready", StatusTone.SUCCESS)
          imeStatus.isEnabledInSystem -> AbhiStatusBadge("Step 2 of 2", StatusTone.WARNING)
          else -> AbhiStatusBadge("Step 1 of 2", StatusTone.NEUTRAL)
        }
      }
      Spacer(Modifier.height(6.dp))
      Text(
        text =
          when {
            imeStatus.isReady -> "Enabled and selected as your active Android keyboard."
            imeStatus.isEnabledInSystem ->
              "Enabled in system settings. Now select it as your active keyboard."
            else -> "Not enabled yet in Android Language & Input settings."
          },
        style = MaterialTheme.typography.bodySmall,
        color = colors.textSecondary,
      )
    }

    AbhiCard {
      Row(verticalAlignment = Alignment.CenterVertically) {
        StepNumberBadge("1", done = imeStatus.isEnabledInSystem)
        Spacer(Modifier.width(12.dp))
        Text(
          text = "Enable Abhi Thakur AI Keyboard",
          style = MaterialTheme.typography.titleMedium,
          color = colors.textPrimary,
        )
      }
      Spacer(Modifier.height(8.dp))
      Text(
        text =
          "Android opens your system On-screen Keyboard settings. Toggle on Abhi Thakur AI Keyboard and return here.",
        style = MaterialTheme.typography.bodySmall,
        color = colors.textSecondary,
      )
      Spacer(Modifier.height(12.dp))
      AbhiPrimaryButton(
        text = "Open input-method settings",
        onClick = {
          val ok = ImeSystemUtils.openInputMethodSettings(context)
          settingsError =
            if (!ok) {
              "Could not open settings automatically. Go to Android Settings -> System -> Keyboard -> On-screen keyboard."
            } else null
        },
        modifier = Modifier.fillMaxWidth().testTag("setup_open_ime_settings"),
      )
    }

    AbhiCard {
      Row(verticalAlignment = Alignment.CenterVertically) {
        StepNumberBadge("2", done = imeStatus.isSelectedAsDefault)
        Spacer(Modifier.width(12.dp))
        Text(
          text = "Select it as your active keyboard",
          style = MaterialTheme.typography.titleMedium,
          color = colors.textPrimary,
        )
      }
      Spacer(Modifier.height(8.dp))
      Text(
        text = "Open the Android keyboard switcher and choose Abhi Thakur AI Keyboard.",
        style = MaterialTheme.typography.bodySmall,
        color = colors.textSecondary,
      )
      Spacer(Modifier.height(12.dp))
      AbhiSecondaryButton(
        text = "Select active keyboard",
        onClick = {
          val ok = ImeSystemUtils.showInputMethodPicker(context)
          if (!ok) {
            settingsError =
              "Open any text field and tap the keyboard icon in the bottom corner to switch keyboards."
          }
          onRefreshStatus()
        },
        modifier = Modifier.fillMaxWidth().testTag("setup_select_keyboard"),
      )
    }

    if (settingsError != null) {
      AbhiCard {
        Text("Troubleshooting", style = MaterialTheme.typography.titleSmall, color = colors.error)
        Spacer(Modifier.height(4.dp))
        Text(settingsError!!, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
      }
    }

    AbhiCard {
      Text("Test your keyboard", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
      Spacer(Modifier.height(6.dp))
      Text(
        text = "Tap the field below to bring up your active system keyboard and test typing or AI Reply.",
        style = MaterialTheme.typography.bodySmall,
        color = colors.textSecondary,
      )
      Spacer(Modifier.height(10.dp))
      OutlinedTextField(
        value = testInput,
        onValueChange = { testInput = it },
        modifier = Modifier.fillMaxWidth().testTag("setup_test_text_field"),
        label = { Text("Try typing here") },
        placeholder = { Text("Tap to open system keyboard...") },
      )
      Spacer(Modifier.height(10.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        AbhiSecondaryButton(
          text = "Refresh status",
          onClick = onRefreshStatus,
          modifier = Modifier.weight(1f),
        )
        AbhiSecondaryButton(
          text = "Showcase & Preview",
          onClick = onOpenPreview,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun StepNumberBadge(number: String, done: Boolean) {
  val colors = AbhiTheme.colors
  Box(
    modifier =
      Modifier.size(28.dp)
        .clip(RoundedCornerShape(999.dp))
        .background(if (done) colors.successSoft else colors.purpleSoft),
    contentAlignment = Alignment.Center,
  ) {
    if (done) {
      Icon(
        imageVector = Icons.Outlined.CheckCircle,
        contentDescription = "Completed",
        tint = colors.success,
        modifier = Modifier.size(18.dp),
      )
    } else {
      Text(
        text = number,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = colors.purple,
      )
    }
  }
}

@Composable
fun KeyboardPreviewScreen(
  appState: AppUserState,
  onOpenSetupGuide: () -> Unit,
  onBack: () -> Unit,
) {
  val colors = AbhiTheme.colors
  var selectedTab by remember { mutableIntStateOf(0) }
  var demoText by remember { mutableStateOf("Hey! Are we still meeting at 6?") }
  var selectedDemoChip by remember { mutableStateOf("AI Reply") }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .pastelAtmosphere(colors.isDark)
        .verticalScroll(rememberScrollState())
        .statusBarsPadding()
        .padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    AbhiScreenHeader(
      title = "Keyboard Preview",
      subtitle = "Explore the interactive keyboard layout and 3-device product showcase.",
      onBack = onBack,
      trailingContent = { AbhiStatusBadge("Preview", StatusTone.ACCENT) },
    )

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilterChip(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        label = { Text("Interactive Keyboard") },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = colors.purpleSoft,
            selectedLabelColor = colors.purple,
          ),
      )
      FilterChip(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        label = { Text("3-Device Showcase") },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = colors.purpleSoft,
            selectedLabelColor = colors.purple,
          ),
      )
    }

    if (selectedTab == 0) {
      AbhiCard {
        Text("Sample message field", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
        Spacer(Modifier.height(6.dp))
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          color = colors.surfaceSubtle,
          border = BorderStroke(1.dp, colors.border),
        ) {
          Text(
            text = demoText.ifBlank { "Tap preview keys below..." },
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textPrimary,
            modifier = Modifier.padding(14.dp),
          )
        }
        Spacer(Modifier.height(8.dp))
        Text(
          text =
            when (selectedDemoChip) {
              "AI Reply" -> "Opens context preview & consent before generating 3–5 reply suggestions."
              "Funny" -> "Applies your Funny tone preset to rewrite or reply."
              "Translate" -> "Translates naturally across English, Hindi, and Hinglish."
              "Voice" -> "Lets you speak an editing instruction when you tap Start Mic."
              else -> "Applies '$selectedDemoChip' on your selected context."
            },
          style = MaterialTheme.typography.bodySmall,
          color = colors.textSecondary,
        )
      }

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = if (colors.isDark) 0.14f else 0.75f)),
      ) {
        Column(
          modifier =
            Modifier.background(
                Brush.linearGradient(
                  listOf(
                    colors.purpleSoft.copy(alpha = 0.65f),
                    colors.blueSoft.copy(alpha = 0.65f),
                  )
                )
              )
              .padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            listOf("AI Reply", "Funny", "Teasing", "Friendly", "Rewrite", "Translate", "Shorten", "Voice")
              .forEach { chip ->
                val active = selectedDemoChip == chip
                Surface(
                  modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable { selectedDemoChip = chip },
                  shape = RoundedCornerShape(999.dp),
                  color = if (active) colors.purple else colors.surface,
                  border = if (active) null else BorderStroke(1.dp, colors.border),
                ) {
                  Text(
                    text = chip,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active) Color.White else colors.textPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                  )
                }
              }
          }

          val rows =
            listOf(
              listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
              listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
              listOf("z", "x", "c", "v", "b", "n", "m"),
            )
          rows.forEachIndexed { rowIdx, keys ->
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .padding(horizontal = if (rowIdx == 1) 12.dp else if (rowIdx == 2) 26.dp else 0.dp),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              keys.forEach { ch ->
                Surface(
                  modifier =
                    Modifier.weight(1f)
                      .height(40.dp)
                      .clip(RoundedCornerShape(8.dp))
                      .clickable { demoText += ch },
                  shape = RoundedCornerShape(8.dp),
                  color = colors.surface.copy(alpha = 0.94f),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(ch, style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
                  }
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Surface(
              modifier =
                Modifier.weight(1.2f)
                  .height(40.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { demoText = "" },
              color = colors.surfaceSubtle,
              shape = RoundedCornerShape(8.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text("Clear", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
              }
            }
            Surface(
              modifier =
                Modifier.weight(3f)
                  .height(40.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { demoText += " " },
              color = colors.surface.copy(alpha = 0.94f),
              shape = RoundedCornerShape(8.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  "${appState.keyboardPreferences.activeInputMode.shortTag} · Preview Space",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.textSecondary,
                )
              }
            }
            Surface(
              modifier =
                Modifier.weight(1.2f)
                  .height(40.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { if (demoText.isNotEmpty()) demoText = demoText.dropLast(1) },
              color = colors.surfaceSubtle,
              shape = RoundedCornerShape(8.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text("⌫", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
              }
            }
          }
        }
      }
    } else {
      ThreeDevicePresentationShowcase(appState = appState)
    }

    AbhiPrimaryButton(
      text = "Go to Keyboard Setup Guide",
      onClick = onOpenSetupGuide,
      modifier = Modifier.fillMaxWidth(),
      icon = Icons.Outlined.Language,
    )
  }
}

/**
 * Three-phone animated presentation composition inspired by the reference image & video final frame,
 * using 100% original Abhi Thakur AI Keyboard content (no Keunix branding or fake metrics).
 */
@Composable
private fun ThreeDevicePresentationShowcase(appState: AppUserState) {
  val colors = AbhiTheme.colors
  var replayKey by remember { mutableIntStateOf(0) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Abhi Thakur AI Keyboard · 3-Surface Architecture",
        style = MaterialTheme.typography.labelMedium,
        color = colors.textSecondary,
      )
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = colors.purpleSoft,
        modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable { replayKey++ },
      ) {
        Text(
          text = "Replay animation",
          style = MaterialTheme.typography.labelSmall,
          color = colors.purple,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
      }
    }

    Row(
      modifier =
        Modifier.fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Device 1: Left — Keyboard + Humanize Tools
      StaggeredReveal(delayMillis = 40, key = replayKey) {
        MockPhoneFrame(title = "Abhi AI", scaleElevated = false) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.purpleSoft.copy(alpha = 0.7f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(8.dp),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Icon(Icons.Outlined.Mic, contentDescription = null, modifier = Modifier.size(11.dp))
                Icon(
                  Icons.Outlined.SentimentSatisfied,
                  contentDescription = null,
                  modifier = Modifier.size(11.dp),
                )
              }
              listOf(
                  listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
                  listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
                )
                .forEach { r ->
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                  ) {
                    r.forEach { k ->
                      Surface(
                        modifier = Modifier.weight(1f).height(16.dp),
                        shape = RoundedCornerShape(4.dp),
                        color = colors.surface,
                      ) {
                        Box(contentAlignment = Alignment.Center) {
                          Text(k, fontSize = 8.sp, color = colors.textPrimary)
                        }
                      }
                    }
                  }
                }
            }
          }
          Spacer(Modifier.height(8.dp))
          Text("Humanize Text", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
          Spacer(Modifier.height(4.dp))
          ShowcaseMiniRow("Translate to Any Language", "English, Hindi & Hinglish")
          Spacer(Modifier.height(4.dp))
          ShowcaseMiniRow("Rewrite in Any Style", "Tone Studio & Style")
          Spacer(Modifier.weight(1f))
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.border),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              "What's on your mind?",
              fontSize = 9.sp,
              color = colors.textTertiary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
          }
        }
      }

      // Device 2: Center — AI Writing Assistant ("What's on your mind?")
      StaggeredReveal(delayMillis = 150, key = replayKey) {
        MockPhoneFrame(title = "AI Assistant", scaleElevated = true) {
          Spacer(Modifier.height(14.dp))
          AbhiLuminousOrb(size = 54.dp, modifier = Modifier.align(Alignment.CenterHorizontally))
          Spacer(Modifier.height(8.dp))
          EditorialAccentHeadline(
            prefix = "What's on ",
            accentWord = "your",
            suffix = " mind?",
            fontSize = 14.sp,
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(Modifier.height(4.dp))
          Text(
            text = "Share an instruction and let Gemini help you write.",
            fontSize = 9.sp,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(Modifier.weight(1f))
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("Reply in Hinglish", "Make shorter").forEach { c ->
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = colors.surfaceSubtle,
              ) {
                Text(c, fontSize = 8.sp, color = colors.textPrimary, modifier = Modifier.padding(6.dp))
              }
            }
          }
          Spacer(Modifier.height(6.dp))
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.border),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text("Ask Abhi AI...", fontSize = 9.sp, color = colors.textTertiary)
              Icon(
                Icons.AutoMirrored.Outlined.KeyboardReturn,
                contentDescription = null,
                modifier = Modifier.size(11.dp),
                tint = colors.purple,
              )
            }
          }
        }
      }

      // Device 3: Right — Settings & BYOK Gemini
      StaggeredReveal(delayMillis = 260, key = replayKey) {
        MockPhoneFrame(title = "Settings", scaleElevated = false) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF17171C),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Text(
                text = appState.localDisplayName.ifBlank { "Abhi Thakur AI" },
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
              )
              Text(
                text = "Gemini BYOK · Privacy First",
                fontSize = 8.sp,
                color = Color(0xFFA4A4B0),
              )
            }
          }
          Spacer(Modifier.height(8.dp))
          Text("AI Provider", fontSize = 9.sp, color = colors.textSecondary)
          Spacer(Modifier.height(4.dp))
          ShowcaseMiniRow("Gemini API Key", appState.activeModelDisplayName)
          Spacer(Modifier.height(6.dp))
          Text("Personalisation", fontSize = 9.sp, color = colors.textSecondary)
          Spacer(Modifier.height(4.dp))
          ShowcaseMiniRow("Tone Studio", appState.activeTone.name)
          Spacer(Modifier.height(4.dp))
          ShowcaseMiniRow("Privacy Centre", "Consent-first")
        }
      }
    }
  }
}

@Composable
private fun MockPhoneFrame(
  title: String,
  scaleElevated: Boolean,
  content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
  val colors = AbhiTheme.colors
  val w = if (scaleElevated) 204.dp else 188.dp
  val h = if (scaleElevated) 372.dp else 348.dp
  Surface(
    modifier = Modifier.width(w).height(h),
    shape = RoundedCornerShape(28.dp),
    color = colors.background,
    border = BorderStroke(3.dp, colors.surface),
    shadowElevation = if (scaleElevated) 10.dp else 5.dp,
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .pastelAtmosphere(colors.isDark)
          .padding(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
      ) {
        Text(title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
      }
      Spacer(Modifier.height(8.dp))
      content()
    }
  }
}

@Composable
private fun ShowcaseMiniRow(title: String, subtitle: String) {
  val colors = AbhiTheme.colors
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = colors.surface,
    border = BorderStroke(1.dp, colors.border),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
      Text(title, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary, maxLines = 1)
      Text(subtitle, fontSize = 8.sp, color = colors.textSecondary, maxLines = 1)
    }
  }
}
