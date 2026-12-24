package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.ImeSystemUtils
import com.example.ui.components.AbhiBrandMark
import com.example.ui.components.AbhiCard
import com.example.ui.components.AbhiDarkPillButton
import com.example.ui.components.AbhiLuminousOrb
import com.example.ui.components.AbhiPrimaryButton
import com.example.ui.components.AbhiSecondaryButton
import com.example.ui.components.EditorialAccentHeadline
import com.example.ui.components.StaggeredReveal
import com.example.ui.components.pastelAtmosphere
import com.example.ui.theme.AbhiTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
  onboardingCompleted: Boolean,
  onNavigateToOnboarding: () -> Unit,
  onNavigateToHome: () -> Unit,
) {
  val colors = AbhiTheme.colors
  LaunchedEffect(onboardingCompleted) {
    delay(450)
    if (onboardingCompleted) onNavigateToHome() else onNavigateToOnboarding()
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .pastelAtmosphere(colors.isDark)
        .safeDrawingPadding()
        .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      StaggeredReveal(delayMillis = 0) { AbhiLuminousOrb(size = 82.dp) }
      Spacer(Modifier.height(16.dp))
      StaggeredReveal(delayMillis = 90) {
        Text(
          text = "Abhi Thakur AI Keyboard",
          style = MaterialTheme.typography.headlineMedium,
          color = colors.textPrimary,
          textAlign = TextAlign.Center,
        )
      }
      Spacer(Modifier.height(6.dp))
      StaggeredReveal(delayMillis = 160) {
        Text(
          text = "Your system keyboard with private, user-controlled AI",
          style = MaterialTheme.typography.bodyMedium,
          color = colors.textSecondary,
          textAlign = TextAlign.Center,
        )
      }
      Spacer(Modifier.height(24.dp))
      CircularProgressIndicator(
        modifier = Modifier.size(22.dp),
        strokeWidth = 2.5.dp,
        color = colors.purple,
      )
    }
  }
}

@Composable
fun OnboardingScreen(
  onFinishOnboarding: () -> Unit,
  onOpenGeminiKeySetup: () -> Unit,
) {
  val colors = AbhiTheme.colors
  val context = LocalContext.current
  var page by remember { mutableIntStateOf(0) }
  val totalPages = 5

  Box(
    modifier =
      Modifier.fillMaxSize()
        .pastelAtmosphere(colors.isDark)
        .safeDrawingPadding()
        .padding(horizontal = 24.dp, vertical = 20.dp),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 560.dp).fillMaxSize(),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top progress dots & skip
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          repeat(totalPages) { idx ->
            Box(
              modifier =
                Modifier.height(6.dp)
                  .width(if (idx == page) 22.dp else 8.dp)
                  .clip(CircleShape)
                  .background(if (idx == page) colors.purple else colors.border)
            )
          }
        }
        TextButton(
          onClick = onFinishOnboarding,
          modifier = Modifier.testTag("onboarding_skip_button"),
        ) {
          Text("Skip", color = colors.textSecondary)
        }
      }

      // Animated page content matching video choreography
      AnimatedContent(
        targetState = page,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        transitionSpec = {
          (fadeIn(tween(260)) + slideInHorizontally(tween(280)) { it / 6 })
            .togetherWith(fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { -it / 6 })
        },
        label = "onboarding_page_transition",
      ) { activePage ->
        Column(
          modifier =
            Modifier.fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(vertical = 16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          when (activePage) {
            0 -> {
              StaggeredReveal(delayMillis = 40, key = activePage) {
                AnimatedTiltedKeyboardHero()
              }
              Spacer(Modifier.height(26.dp))
              StaggeredReveal(delayMillis = 160, key = activePage) {
                EditorialAccentHeadline(
                  prefix = "Your AI Keyboard\nfor ",
                  accentWord = "Everything",
                  fontSize = 30.sp,
                )
              }
              Spacer(Modifier.height(10.dp))
              StaggeredReveal(delayMillis = 240, key = activePage) {
                Text(
                  text =
                    "Write naturally, translate across Hindi, Hinglish, and English, and reply faster across compatible apps.",
                  style = MaterialTheme.typography.bodyLarge,
                  color = colors.textSecondary,
                  textAlign = TextAlign.Center,
                )
              }
            }
            1 -> {
              StaggeredReveal(delayMillis = 40, key = activePage) {
                FloatingEcosystemGrid()
              }
              Spacer(Modifier.height(26.dp))
              StaggeredReveal(delayMillis = 160, key = activePage) {
                EditorialAccentHeadline(
                  prefix = "AI Tools Everyday\n",
                  accentWord = "Productivity",
                  fontSize = 30.sp,
                )
              }
              Spacer(Modifier.height(10.dp))
              StaggeredReveal(delayMillis = 240, key = activePage) {
                Text(
                  text =
                    "Use AI writing tools right above your keys in messaging, email, and notes—without switching to a separate chatbot.",
                  style = MaterialTheme.typography.bodyLarge,
                  color = colors.textSecondary,
                  textAlign = TextAlign.Center,
                )
              }
            }
            2 -> {
              StaggeredReveal(delayMillis = 40, key = activePage) {
                StackedActionCardsHero()
              }
              Spacer(Modifier.height(24.dp))
              StaggeredReveal(delayMillis = 220, key = activePage) {
                EditorialAccentHeadline(
                  prefix = "Create More with\n",
                  accentWord = "Smart AI Actions",
                  fontSize = 28.sp,
                )
              }
              Spacer(Modifier.height(10.dp))
              StaggeredReveal(delayMillis = 300, key = activePage) {
                Text(
                  text =
                    "Review context before cloud processing and choose every suggestion yourself. Messages are never sent automatically.",
                  style = MaterialTheme.typography.bodyLarge,
                  color = colors.textSecondary,
                  textAlign = TextAlign.Center,
                )
              }
            }
            3 -> {
              StaggeredReveal(delayMillis = 40, key = activePage) {
                OnboardingStepBanner(
                  icon = Icons.Outlined.Keyboard,
                  badge = "2-Step Android Setup",
                  chips = listOf("1. Enable IME", "2. Select Keyboard"),
                  detail =
                    "Android requires enabling third-party keyboards in system settings before selecting them.",
                )
              }
              Spacer(Modifier.height(26.dp))
              StaggeredReveal(delayMillis = 160, key = activePage) {
                EditorialAccentHeadline(
                  prefix = "Turn on your\n",
                  accentWord = "Keyboard",
                  fontSize = 28.sp,
                )
              }
              Spacer(Modifier.height(10.dp))
              StaggeredReveal(delayMillis = 220, key = activePage) {
                Text(
                  text =
                    "Enable Abhi Thakur AI Keyboard in Android settings, then select it as your active keyboard.",
                  style = MaterialTheme.typography.bodyLarge,
                  color = colors.textSecondary,
                  textAlign = TextAlign.Center,
                )
              }
            }
            else -> {
              StaggeredReveal(delayMillis = 40, key = activePage) {
                OnboardingStepBanner(
                  icon = Icons.Outlined.Key,
                  badge = "Bring Your Own Key",
                  chips = listOf("Gemini 2.5 Flash", "Keystore Encrypted", "Your Quota"),
                  detail =
                    "Connect your personal Google Gemini API key. Keys stay encrypted locally on your device.",
                )
              }
              Spacer(Modifier.height(26.dp))
              StaggeredReveal(delayMillis = 160, key = activePage) {
                EditorialAccentHeadline(
                  prefix = "Connect your\n",
                  accentWord = "Gemini Key",
                  fontSize = 28.sp,
                )
              }
              Spacer(Modifier.height(10.dp))
              StaggeredReveal(delayMillis = 220, key = activePage) {
                Text(
                  text =
                    "Use your own Gemini API key to enable AI features. You can add it now or later in Settings.",
                  style = MaterialTheme.typography.bodyLarge,
                  color = colors.textSecondary,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        }
      }

      // Bottom action controls matching video dark pill CTA + Skip for Now
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        when (page) {
          0 -> {
            AbhiDarkPillButton(
              text = "Continue",
              onClick = { page = 1 },
              modifier = Modifier.fillMaxWidth().testTag("onboarding_get_started"),
            )
            TextButton(onClick = onFinishOnboarding) {
              Text("Skip for Now", color = colors.textSecondary)
            }
          }
          1,
          2 -> {
            AbhiDarkPillButton(
              text = "Continue",
              onClick = { page++ },
              modifier = Modifier.fillMaxWidth().testTag("onboarding_continue"),
            )
            TextButton(onClick = onFinishOnboarding) {
              Text("Skip for Now", color = colors.textSecondary)
            }
          }
          3 -> {
            AbhiDarkPillButton(
              text = "Open keyboard settings",
              onClick = { ImeSystemUtils.openInputMethodSettings(context) },
              modifier = Modifier.fillMaxWidth().testTag("onboarding_open_ime_settings"),
            )
            AbhiSecondaryButton(
              text = "I'll do this later",
              onClick = { page = 4 },
              modifier = Modifier.fillMaxWidth(),
            )
          }
          else -> {
            AbhiDarkPillButton(
              text = "Add API key",
              onClick = {
                onFinishOnboarding()
                onOpenGeminiKeySetup()
              },
              modifier = Modifier.fillMaxWidth().testTag("onboarding_add_api_key"),
            )
            TextButton(
              onClick = onFinishOnboarding,
              modifier = Modifier.testTag("onboarding_skip_for_now"),
            ) {
              Text("Skip for Now", color = colors.textSecondary)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AnimatedTiltedKeyboardHero() {
  val colors = AbhiTheme.colors
  val transition = rememberInfiniteTransition(label = "kb_hero")
  val tiltFloat by
    transition.animateFloat(
      initialValue = -3f,
      targetValue = 3f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(2800, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "kb_tilt",
    )

  Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
    Column(
      modifier =
        Modifier.widthIn(max = 320.dp)
          .graphicsLayer {
            rotationZ = -4f + tiltFloat * 0.35f
            translationY = tiltFloat.dp.toPx()
          },
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Prompt pill above keyboard (matching video 00:03)
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = colors.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, colors.border),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(0.9f),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            Icons.Outlined.AutoAwesome,
            contentDescription = null,
            tint = colors.purple,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            "What's on your mind?",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
          )
        }
      }

      Spacer(Modifier.height(10.dp))

      // Translucent pastel keyboard surface
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = colors.surface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = if (colors.isDark) 0.12f else 0.7f)),
        shadowElevation = 8.dp,
      ) {
        Column(
          modifier =
            Modifier.background(
                Brush.linearGradient(
                  listOf(
                    Color(0xFFDCE8FF).copy(alpha = 0.86f),
                    Color(0xFFE9DDFC).copy(alpha = 0.86f),
                    Color(0xFFF6DDF2).copy(alpha = 0.86f),
                  )
                )
              )
              .padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          val rows =
            listOf(
              listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
              listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
              listOf("⇧", "z", "x", "c", "v", "b", "n", "m", "⌫"),
            )
          rows.forEachIndexed { idx, keys ->
            Row(
              modifier =
                Modifier.fillMaxWidth().padding(horizontal = if (idx == 1) 8.dp else 0.dp),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              keys.forEach { key ->
                Surface(
                  modifier = Modifier.weight(1f).height(26.dp),
                  shape = RoundedCornerShape(6.dp),
                  color = colors.surface.copy(alpha = 0.92f),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      key,
                      fontSize = 11.sp,
                      color = colors.textPrimary,
                      fontWeight = FontWeight.Medium,
                    )
                  }
                }
              }
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Surface(
              modifier = Modifier.weight(1.2f).height(24.dp),
              shape = RoundedCornerShape(6.dp),
              color = colors.surface.copy(alpha = 0.85f),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text("ABC", fontSize = 9.sp, color = colors.textSecondary)
              }
            }
            Surface(
              modifier = Modifier.weight(3f).height(24.dp),
              shape = RoundedCornerShape(6.dp),
              color = colors.surface.copy(alpha = 0.95f),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text("Abhi AI", fontSize = 9.sp, color = colors.textTertiary)
              }
            }
            Surface(
              modifier = Modifier.weight(1.2f).height(24.dp),
              shape = RoundedCornerShape(6.dp),
              color = colors.purple,
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text("↵", fontSize = 10.sp, color = Color.White)
              }
            }
          }
        }
      }
    }

    // Floating luminous AI orb overlapping keyboard bottom edge (matching video 00:05)
    Box(modifier = Modifier.align(Alignment.BottomCenter).padding(top = 152.dp)) {
      AbhiLuminousOrb(size = 46.dp)
    }
  }
}

@Composable
private fun FloatingEcosystemGrid() {
  val colors = AbhiTheme.colors
  val tiles =
    listOf(
      Triple(Icons.Outlined.MailOutline, "Email", Color(0xFFEA4335)),
      Triple(Icons.Outlined.Description, "Notes", colors.textPrimary),
      Triple(Icons.Outlined.ChatBubbleOutline, "Chats", colors.purple),
      Triple(Icons.Outlined.Keyboard, "Keyboard", Color(0xFF2B6EF2)),
      Triple(Icons.Outlined.Translate, "Translate", Color(0xFF27865B)),
    )

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
      tiles.take(3).forEachIndexed { idx, (icon, label, tint) ->
        StaggeredReveal(delayMillis = idx * 80, key = label) {
          EcosystemIconTile(icon = icon, label = label, tint = tint)
        }
      }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
      tiles.drop(3).forEachIndexed { idx, (icon, label, tint) ->
        StaggeredReveal(delayMillis = 240 + idx * 80, key = label) {
          EcosystemIconTile(icon = icon, label = label, tint = tint)
        }
      }
    }
  }
}

@Composable
private fun EcosystemIconTile(icon: ImageVector, label: String, tint: Color) {
  val colors = AbhiTheme.colors
  Surface(
    modifier = Modifier.size(78.dp),
    shape = RoundedCornerShape(22.dp),
    color = colors.surface,
    border = BorderStroke(1.dp, colors.border),
    shadowElevation = 4.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(28.dp))
      Spacer(Modifier.height(4.dp))
      Text(label, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
    }
  }
}

@Composable
private fun StackedActionCardsHero() {
  val colors = AbhiTheme.colors
  val cards =
    listOf(
      Triple("Humanize Text", "Natural wording while keeping your meaning", Icons.Outlined.AutoFixHigh),
      Triple("Rewrite in Any Style", "Switch between Funny, Teasing, Formal & custom", Icons.Outlined.EditNote),
      Triple("Translate Naturally", "English, Hindi, and Hinglish replies", Icons.Outlined.Translate),
    )

  Column(
    modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    cards.forEachIndexed { idx, (title, subtitle, icon) ->
      StaggeredReveal(delayMillis = idx * 90, key = title) {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = colors.surface,
          border = BorderStroke(1.dp, colors.border),
          shadowElevation = 2.dp,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier.size(38.dp).clip(CircleShape).background(colors.purpleSoft),
              contentAlignment = Alignment.Center,
            ) {
              Icon(icon, contentDescription = null, tint = colors.purple, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(title, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
              Text(subtitle, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
            }
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = colors.surfaceSubtle,
            ) {
              Text(
                "Ready",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textPrimary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun OnboardingStepBanner(
  icon: ImageVector,
  badge: String,
  chips: List<String>,
  detail: String,
) {
  val colors = AbhiTheme.colors
  AbhiCard {
    Row(verticalAlignment = Alignment.CenterVertically) {
      AbhiBrandMark(size = 38.dp)
      Spacer(Modifier.width(12.dp))
      Column {
        Text(badge, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
        Text("Abhi Thakur AI Keyboard", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
      }
    }
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      chips.forEach { pill ->
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = colors.purpleSoft,
        ) {
          Text(
            text = pill,
            style = MaterialTheme.typography.labelSmall,
            color = colors.purple,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
      }
    }
    Spacer(Modifier.height(10.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(icon, contentDescription = null, tint = colors.purple, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(8.dp))
      Text(detail, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
    }
  }
}
