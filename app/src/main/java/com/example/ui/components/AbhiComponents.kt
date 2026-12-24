package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.AbhiTheme
import com.example.ui.theme.GradientEnd
import com.example.ui.theme.GradientMid
import com.example.ui.theme.GradientStart
import kotlinx.coroutines.delay

@Composable
fun AbhiBrandMark(modifier: Modifier = Modifier, size: Dp = 44.dp) {
  val colors = AbhiTheme.colors
  Box(
    modifier =
      modifier
        .size(size)
        .clip(RoundedCornerShape(size * 0.28f))
        .background(Brush.linearGradient(listOf(GradientStart, GradientEnd))),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.22f)) {
      val w = this.size.width
      val h = this.size.height
      drawRoundRect(
        color = Color.White.copy(alpha = 0.28f),
        topLeft = Offset(0f, h * 0.14f),
        size = Size(w * 0.86f, h * 0.86f),
        cornerRadius = CornerRadius(w * 0.22f, w * 0.22f),
      )
      drawRoundRect(
        color = Color.White,
        topLeft = Offset(w * 0.08f, h * 0.22f),
        size = Size(w * 0.70f, h * 0.66f),
        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
      )
      val cx = w * 0.78f
      val cy = h * 0.22f
      val r = w * 0.20f
      val inner = r * 0.34f
      val sparkle =
        Path().apply {
          moveTo(cx, cy - r)
          lineTo(cx + inner, cy - inner)
          lineTo(cx + r, cy)
          lineTo(cx + inner, cy + inner)
          lineTo(cx, cy + r)
          lineTo(cx - inner, cy + inner)
          lineTo(cx - r, cy)
          lineTo(cx - inner, cy - inner)
          close()
        }
      drawPath(sparkle, color = colors.purple)
    }
  }
}

/**
 * Lush 3D-shaded pastel cloud mascot inspired by the center reference screen,
 * drawn cleanly with layered radial gradients, specular highlights, and expressive glossy eyes.
 */
@Composable
fun AbhiLuminousOrb(modifier: Modifier = Modifier, size: Dp = 128.dp) {
  val colors = AbhiTheme.colors
  val transition = rememberInfiniteTransition(label = "cloud_mascot_pulse")
  val floatOffset by
    transition.animateFloat(
      initialValue = -5f,
      targetValue = 5f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(2800, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "cloud_float",
    )
  val glowScale by
    transition.animateFloat(
      initialValue = 0.94f,
      targetValue = 1.08f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(3200, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "cloud_glow",
    )
  val blinkScaleY by
    transition.animateFloat(
      initialValue = 1f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(4200, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "cloud_blink",
    )

  Box(
    modifier = modifier.size(size * 1.55f),
    contentAlignment = Alignment.Center,
  ) {
    // Soft expansive blue -> lavender -> pink radial atmosphere
    Canvas(
      modifier =
        Modifier.fillMaxSize().graphicsLayer {
          scaleX = glowScale
          scaleY = glowScale
        }
    ) {
      val w = this.size.width
      val h = this.size.height
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                Color(0xFF91C9FF).copy(alpha = if (colors.isDark) 0.24f else 0.34f),
                Color(0xFFD5B5FF).copy(alpha = if (colors.isDark) 0.16f else 0.22f),
                Color(0xFFFFD0EC).copy(alpha = if (colors.isDark) 0.08f else 0.14f),
                Color.Transparent,
              ),
            center = Offset(w * 0.48f, h * 0.44f),
            radius = this.size.minDimension * 0.50f,
          )
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                Color(0xFFFF9AD8).copy(alpha = if (colors.isDark) 0.18f else 0.24f),
                Color.Transparent,
              ),
            center = Offset(w * 0.62f, h * 0.68f),
            radius = this.size.minDimension * 0.34f,
          )
      )
    }

    // Plush 3D cloud body with gentle floating motion
    Canvas(
      modifier =
        Modifier.size(size).graphicsLayer {
          translationY = floatOffset.dp.toPx()
        }
    ) {
      val w = this.size.width
      val h = this.size.height

      val lobes =
        listOf(
          Triple(Offset(w * 0.50f, h * 0.27f), w * 0.22f, Color(0xFF70BAFF)), // top puff
          Triple(Offset(w * 0.30f, h * 0.43f), w * 0.22f, Color(0xFF6CB5FF)), // upper-left
          Triple(Offset(w * 0.70f, h * 0.43f), w * 0.22f, Color(0xFF8AA8FF)), // upper-right
          Triple(Offset(w * 0.23f, h * 0.58f), w * 0.19f, Color(0xFF9E92FF)), // mid-left
          Triple(Offset(w * 0.77f, h * 0.59f), w * 0.19f, Color(0xFFC18EFF)), // mid-right
          Triple(Offset(w * 0.34f, h * 0.73f), w * 0.21f, Color(0xFFD98CEB)), // lower-left
          Triple(Offset(w * 0.66f, h * 0.73f), w * 0.21f, Color(0xFFFB92D2)), // lower-right
          Triple(Offset(w * 0.50f, h * 0.78f), w * 0.19f, Color(0xFFFF9BD6)), // bottom puff
          Triple(Offset(w * 0.50f, h * 0.53f), w * 0.31f, Color(0xFF8BAEFF)), // core body
        )

      // Soft ambient drop shadow beneath cloud
      drawOval(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xFFB49AF6).copy(alpha = 0.28f), Color.Transparent)
          ),
        topLeft = Offset(w * 0.16f, h * 0.86f),
        size = Size(w * 0.68f, h * 0.13f),
      )

      // Base plush gradient lobes
      lobes.forEach { (center, radius, _) ->
        drawCircle(
          brush =
            Brush.verticalGradient(
              colors =
                listOf(
                  Color(0xFF63C3FF),
                  Color(0xFF8E9EFF),
                  Color(0xFFC38CFF),
                  Color(0xFFFF91CF),
                ),
              startY = h * 0.08f,
              endY = h * 0.96f,
            ),
          radius = radius,
          center = center,
        )
      }

      // Soft inner 3D pillow shading on each upper lobe
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.55f), Color.Transparent),
            center = Offset(w * 0.45f, h * 0.18f),
            radius = w * 0.24f,
          ),
        radius = w * 0.22f,
        center = Offset(w * 0.50f, h * 0.27f),
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.40f), Color.Transparent),
            center = Offset(w * 0.26f, h * 0.36f),
            radius = w * 0.22f,
          ),
        radius = w * 0.22f,
        center = Offset(w * 0.30f, h * 0.43f),
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xFFFFD5EE).copy(alpha = 0.52f), Color.Transparent),
            center = Offset(w * 0.68f, h * 0.72f),
            radius = w * 0.22f,
          ),
        radius = w * 0.21f,
        center = Offset(w * 0.66f, h * 0.73f),
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xFFBD8BFF).copy(alpha = 0.45f), Color.Transparent),
            center = Offset(w * 0.28f, h * 0.72f),
            radius = w * 0.20f,
          ),
        radius = w * 0.21f,
        center = Offset(w * 0.34f, h * 0.73f),
      )
      // Central plush specular highlight
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
            center = Offset(w * 0.46f, h * 0.40f),
            radius = w * 0.28f,
          ),
        radius = w * 0.31f,
        center = Offset(w * 0.50f, h * 0.52f),
      )

      // Expressive glossy eyes (sclera + dark iris + specular highlight)
      val eyeW = w * 0.145f
      val eyeH = w * 0.215f * blinkScaleY
      val eyeY = h * 0.39f
      val leftEyeX = w * 0.345f
      val rightEyeX = w * 0.515f

      listOf(leftEyeX, rightEyeX).forEach { ex ->
        // Subtle eye shadow
        drawOval(
          color = Color(0xFF5A6FB8).copy(alpha = 0.22f),
          topLeft = Offset(ex - w * 0.008f, eyeY + h * 0.012f),
          size = Size(eyeW + w * 0.016f, eyeH + h * 0.012f),
        )
        // White sclera
        drawOval(
          color = Color(0xFFFDFDFF),
          topLeft = Offset(ex, eyeY),
          size = Size(eyeW, eyeH),
        )
        // Dark glossy pupil shifted slightly toward center-bottom
        val pW = eyeW * 0.56f
        val pH = eyeH * 0.62f
        val px = ex + eyeW * 0.22f
        val py = eyeY + eyeH * 0.20f
        drawOval(
          color = Color(0xFF14141A),
          topLeft = Offset(px, py),
          size = Size(pW, pH),
        )
        // Crisp tiny specular glint
        drawCircle(
          color = Color.White,
          radius = eyeW * 0.14f,
          center = Offset(px + pW * 0.66f, py + pH * 0.26f),
        )
      }
    }
  }
}

/**
 * Editorial headline mixing clean sans-serif with a refined italic serif accent word,
 * matching the reference typography hierarchy ("What's on your mind?").
 */
@Composable
fun EditorialAccentHeadline(
  prefix: String,
  accentWord: String,
  suffix: String = "",
  fontSize: TextUnit = 28.sp,
  textAlign: TextAlign = TextAlign.Center,
  modifier: Modifier = Modifier,
) {
  val colors = AbhiTheme.colors
  val styled =
    buildAnnotatedString {
      append(prefix)
      withStyle(
        SpanStyle(
          fontFamily = FontFamily.Serif,
          fontStyle = FontStyle.Italic,
          fontWeight = FontWeight.Medium,
        )
      ) {
        append(accentWord)
      }
      append(suffix)
    }
  Text(
    text = styled,
    fontSize = fontSize,
    lineHeight = fontSize * 1.24f,
    fontWeight = FontWeight.SemiBold,
    color = colors.textPrimary,
    textAlign = textAlign,
    modifier = modifier,
  )
}

/**
 * Staggered entrance container matching the choreographed reveal timing in the reference video.
 */
@Composable
fun StaggeredReveal(
  delayMillis: Int,
  key: Any = Unit,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  var visible by remember(key) { mutableStateOf(false) }
  LaunchedEffect(key) {
    visible = false
    if (delayMillis > 0) delay(delayMillis.toLong())
    visible = true
  }
  AnimatedVisibility(
    visible = visible,
    modifier = modifier,
    enter =
      fadeIn(animationSpec = tween(durationMillis = 280)) +
        slideInVertically(
          animationSpec =
            spring(
              dampingRatio = Spring.DampingRatioLowBouncy,
              stiffness = Spring.StiffnessMediumLow,
            ),
          initialOffsetY = { it / 5 },
        ),
  ) {
    content()
  }
}

/**
 * Multi-point pastel sky-blue / lavender / blush-pink top wash fading into clean cool white,
 * matching the left and right reference phones.
 */
fun Modifier.pastelAtmosphere(isDark: Boolean): Modifier =
  if (isDark) {
    this.background(
      Brush.verticalGradient(listOf(Color(0xFF1F1B33), Color(0xFF151824), Color(0xFF111116)))
    )
  } else {
    this.background(Color(0xFFF6F6FA)).drawBehind {
      val w = size.width
      val h = size.height
      // Top-left sky-blue mist
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xFFCBE3FF).copy(alpha = 0.72f), Color.Transparent),
            center = Offset(w * 0.14f, h * 0.04f),
            radius = w * 0.78f,
          ),
        radius = w * 0.78f,
        center = Offset(w * 0.14f, h * 0.04f),
      )
      // Top-center lavender glow
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xFFE0D4FF).copy(alpha = 0.74f), Color.Transparent),
            center = Offset(w * 0.56f, h * 0.08f),
            radius = w * 0.85f,
          ),
        radius = w * 0.85f,
        center = Offset(w * 0.56f, h * 0.08f),
      )
      // Upper-right blush-pink tint
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xFFFAD3EE).copy(alpha = 0.62f), Color.Transparent),
            center = Offset(w * 0.90f, h * 0.16f),
            radius = w * 0.72f,
          ),
        radius = w * 0.72f,
        center = Offset(w * 0.90f, h * 0.16f),
      )
      // Soft mid-to-bottom fade into clean cool white
      drawRect(
        brush =
          Brush.verticalGradient(
            0.0f to Color.Transparent,
            0.40f to Color(0xFFF6F6FA).copy(alpha = 0.78f),
            0.65f to Color(0xFFF6F6FA).copy(alpha = 0.96f),
            1.0f to Color(0xFFF3F3F8),
          )
      )
    }
  }

/**
 * Pure bright luminous white canvas with dreamy pastel blue-lavender-pink glow rising along the
 * bottom edge behind the floating prompt pill — matching the center phone of the screenshot.
 */
fun Modifier.assistantAtmosphere(): Modifier =
  this.background(Color(0xFFFFFFFF)).drawBehind {
    val w = size.width
    val h = size.height
    // Subtle top edge airy tint
    drawRect(
      brush =
        Brush.verticalGradient(
          0.0f to Color(0xFFF0F4FF).copy(alpha = 0.55f),
          0.14f to Color.Transparent,
        )
    )
    // Bottom-left blush pink glow
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(Color(0xFFF8CBEB).copy(alpha = 0.65f), Color.Transparent),
          center = Offset(w * 0.16f, h * 0.98f),
          radius = w * 0.66f,
        ),
      radius = w * 0.66f,
      center = Offset(w * 0.16f, h * 0.98f),
    )
    // Bottom-center lavender glow
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(Color(0xFFD6C9FF).copy(alpha = 0.62f), Color.Transparent),
          center = Offset(w * 0.52f, h * 0.98f),
          radius = w * 0.68f,
        ),
      radius = w * 0.68f,
      center = Offset(w * 0.52f, h * 0.98f),
    )
    // Bottom-right sky-blue glow
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(Color(0xFFC0DFFF).copy(alpha = 0.62f), Color.Transparent),
          center = Offset(w * 0.88f, h * 0.98f),
          radius = w * 0.66f,
        ),
      radius = w * 0.66f,
      center = Offset(w * 0.88f, h * 0.98f),
    )
  }

/**
 * Floating circular frosted-white icon button matching all three reference phones.
 */
@Composable
fun AbhiCircleIconButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  tint: Color? = null,
) {
  val colors = AbhiTheme.colors
  Surface(
    shape = CircleShape,
    color = colors.surface.copy(alpha = 0.94f),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.92f)),
    shadowElevation = 2.dp,
    modifier = modifier,
  ) {
    IconButton(onClick = onClick) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = tint ?: colors.textPrimary,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

/**
 * Signature centered header bar flanked by circular frosted-white buttons.
 */
@Composable
fun AbhiCenteredTopBar(
  title: String,
  modifier: Modifier = Modifier,
  onBack: (() -> Unit)? = null,
  leftIcon: ImageVector = Icons.AutoMirrored.Outlined.ArrowBack,
  leftContentDescription: String = "Back",
  leftContent: (@Composable () -> Unit)? = null,
  rightIcon: ImageVector? = null,
  rightContentDescription: String = "",
  onRightClick: (() -> Unit)? = null,
  rightContent: (@Composable () -> Unit)? = null,
) {
  val colors = AbhiTheme.colors
  Row(
    modifier = modifier.fillMaxWidth().padding(bottom = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.CenterStart) {
      when {
        leftContent != null -> leftContent()
        onBack != null ->
          AbhiCircleIconButton(
            icon = leftIcon,
            contentDescription = leftContentDescription,
            onClick = onBack,
            modifier = Modifier.testTag("header_back_button"),
          )
      }
    }
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.SemiBold,
      color = colors.textPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
      modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
    )
    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.CenterEnd) {
      when {
        rightContent != null -> rightContent()
        rightIcon != null && onRightClick != null ->
          AbhiCircleIconButton(
            icon = rightIcon,
            contentDescription = rightContentDescription,
            onClick = onRightClick,
          )
      }
    }
  }
}

/**
 * Circular arrow-up send button wrapped in the signature sky-blue -> lavender -> blush-pink ring.
 */
@Composable
fun AbhiGlowSendButton(
  onClick: () -> Unit,
  enabled: Boolean = true,
  contentDescription: String = "Open AI Assistant",
  modifier: Modifier = Modifier,
) {
  val colors = AbhiTheme.colors
  val ringBrush =
    if (enabled) {
      Brush.sweepGradient(listOf(GradientStart, GradientMid, GradientEnd, GradientStart))
    } else {
      Brush.linearGradient(listOf(colors.border, colors.border))
    }
  Box(
    modifier =
      modifier
        .size(48.dp)
        .clip(CircleShape)
        .clickable(enabled = enabled, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.size(38.dp)
          .shadow(if (enabled) 2.dp else 0.dp, CircleShape, clip = false)
          .clip(CircleShape)
          .background(colors.surface)
          .drawBehind {
            drawCircle(
              brush = ringBrush,
              radius = size.minDimension / 2f - 1.dp.toPx(),
              style = Stroke(width = 1.8.dp.toPx()),
            )
          },
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Outlined.ArrowUpward,
        contentDescription = contentDescription,
        tint = if (enabled) colors.textPrimary else colors.textTertiary,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

/**
 * Floating bottom prompt composer pill ("What's on your mind?") matching both the left and center
 * reference phones with the signature gradient-ring arrow-up circle.
 */
@Composable
fun FloatingPromptPill(
  placeholder: String,
  onClick: () -> Unit,
  onVoiceClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val colors = AbhiTheme.colors
  Surface(
    modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp)).clickable(onClick = onClick),
    shape = RoundedCornerShape(999.dp),
    color = colors.surface.copy(alpha = 0.96f),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.95f)),
    shadowElevation = 8.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 3.dp, bottom = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Outlined.AutoAwesome,
        contentDescription = null,
        tint = colors.textTertiary,
        modifier = Modifier.size(18.dp),
      )
      Spacer(Modifier.width(10.dp))
      Text(
        text = placeholder,
        style = MaterialTheme.typography.bodyMedium,
        color = colors.textTertiary,
        modifier = Modifier.weight(1f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (onVoiceClick != null) {
        IconButton(onClick = onVoiceClick) {
          Icon(
            imageVector = Icons.Outlined.Mic,
            contentDescription = "Voice instruction",
            tint = colors.textSecondary,
            modifier = Modifier.size(19.dp),
          )
        }
      }
      AbhiGlowSendButton(
        onClick = onClick,
        contentDescription = "Open AI Assistant",
      )
    }
  }
}

@Composable
fun AbhiScreenHeader(
  title: String,
  subtitle: String? = null,
  onBack: (() -> Unit)? = null,
  trailingContent: (@Composable () -> Unit)? = null,
) {
  val colors = AbhiTheme.colors
  Column(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
    AbhiCenteredTopBar(
      title = title,
      onBack = onBack,
      rightContent = trailingContent,
    )
    if (!subtitle.isNullOrBlank()) {
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = colors.textSecondary,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
      )
    }
  }
}

@Composable
fun AbhiCard(
  modifier: Modifier = Modifier,
  highlighted: Boolean = false,
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val colors = AbhiTheme.colors
  val baseModifier =
    if (onClick != null) {
      modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick)
    } else {
      modifier.fillMaxWidth()
    }
  Surface(
    modifier = baseModifier,
    shape = RoundedCornerShape(20.dp),
    color = if (highlighted) colors.purpleSoft.copy(alpha = 0.72f) else colors.surface.copy(alpha = 0.96f),
    border =
      BorderStroke(
        1.dp,
        if (highlighted) colors.purple.copy(alpha = 0.30f) else colors.border.copy(alpha = 0.85f),
      ),
    shadowElevation = 1.dp,
  ) {
    Column(modifier = Modifier.padding(16.dp), content = content)
  }
}

@Composable
fun AbhiSectionLabel(text: String, modifier: Modifier = Modifier) {
  val colors = AbhiTheme.colors
  Text(
    text = text,
    style = MaterialTheme.typography.titleMedium,
    color = colors.textPrimary,
    modifier = modifier.padding(top = 8.dp, bottom = 10.dp),
  )
}

enum class StatusTone {
  SUCCESS,
  WARNING,
  ERROR,
  NEUTRAL,
  ACCENT,
}

@Composable
fun AbhiStatusBadge(label: String, tone: StatusTone, modifier: Modifier = Modifier) {
  val colors = AbhiTheme.colors
  val (bg, fg) =
    when (tone) {
      StatusTone.SUCCESS -> colors.successSoft to colors.success
      StatusTone.WARNING -> colors.warningSoft to colors.warning
      StatusTone.ERROR -> colors.errorSoft to colors.error
      StatusTone.ACCENT -> colors.purpleSoft to colors.purple
      StatusTone.NEUTRAL -> colors.surfaceSubtle to colors.textSecondary
    }
  Surface(modifier = modifier, shape = RoundedCornerShape(999.dp), color = bg) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(fg))
      Spacer(Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = fg,
        fontWeight = FontWeight.Medium,
      )
    }
  }
}

@Composable
fun AbhiPrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  icon: ImageVector? = null,
) {
  val colors = AbhiTheme.colors
  Button(
    onClick = onClick,
    enabled = enabled,
    modifier = modifier.height(50.dp),
    shape = RoundedCornerShape(999.dp),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = colors.purple,
        contentColor = Color.White,
        disabledContainerColor = colors.border,
        disabledContentColor = colors.textTertiary,
      ),
  ) {
    if (icon != null) {
      Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(8.dp))
    }
    Text(text = text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
  }
}

@Composable
fun AbhiDarkPillButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = AbhiTheme.colors
  Button(
    onClick = onClick,
    modifier = modifier.height(52.dp),
    shape = RoundedCornerShape(999.dp),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = if (colors.isDark) colors.purple else Color(0xFF14141A),
        contentColor = Color.White,
      ),
  ) {
    Text(text = text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
  }
}

@Composable
fun AbhiSecondaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  icon: ImageVector? = null,
) {
  val colors = AbhiTheme.colors
  OutlinedButton(
    onClick = onClick,
    enabled = enabled,
    modifier = modifier.height(48.dp),
    shape = RoundedCornerShape(999.dp),
    border = BorderStroke(1.dp, colors.border),
    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textPrimary),
  ) {
    if (icon != null) {
      Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(8.dp))
    }
    Text(text = text, style = MaterialTheme.typography.labelLarge)
  }
}

@Composable
fun AbhiSettingsRow(
  title: String,
  subtitle: String? = null,
  statusText: String? = null,
  icon: ImageVector,
  testTag: String? = null,
  onClick: () -> Unit,
) {
  val colors = AbhiTheme.colors
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 15.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = colors.textPrimary,
      modifier = Modifier.size(20.dp),
    )
    Spacer(Modifier.width(14.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Medium,
        color = colors.textPrimary,
      )
      if (!subtitle.isNullOrBlank()) {
        Spacer(Modifier.height(2.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = colors.textSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    if (!statusText.isNullOrBlank()) {
      Spacer(Modifier.width(8.dp))
      Text(
        text = statusText,
        style = MaterialTheme.typography.labelMedium,
        color = colors.textSecondary,
      )
    }
    Spacer(Modifier.width(6.dp))
    Icon(
      imageVector = Icons.Outlined.ChevronRight,
      contentDescription = null,
      tint = colors.textTertiary,
      modifier = Modifier.size(18.dp),
    )
  }
}

@Composable
fun AbhiSwitchRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String? = null,
) {
  val colors = AbhiTheme.colors
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable { onCheckedChange(!checked) }
        .padding(vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(text = title, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
      Spacer(Modifier.height(2.dp))
      Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier,
    )
  }
}

@Composable
fun AbhiEmptyState(
  icon: ImageVector,
  title: String,
  description: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
) {
  val colors = AbhiTheme.colors
  AbhiCard {
    Column(
      modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier = Modifier.size(52.dp).clip(CircleShape).background(colors.purpleSoft),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = colors.purple,
          modifier = Modifier.size(24.dp),
        )
      }
      Spacer(Modifier.height(12.dp))
      Text(text = title, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
      Spacer(Modifier.height(6.dp))
      Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = colors.textSecondary,
      )
      if (actionLabel != null && onAction != null) {
        Spacer(Modifier.height(14.dp))
        AbhiPrimaryButton(text = actionLabel, onClick = onAction)
      }
    }
  }
}
