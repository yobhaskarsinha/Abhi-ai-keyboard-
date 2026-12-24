package com.example.privacy

import android.text.InputType
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import com.example.domain.model.ContextInspection
import com.example.domain.model.ContextSource

object SensitiveFieldDetector {
  fun isProtectedEditor(editorInfo: EditorInfo?): Boolean {
    if (editorInfo == null) return false
    val inputType = editorInfo.inputType
    val klass = inputType and InputType.TYPE_MASK_CLASS
    val variation = inputType and InputType.TYPE_MASK_VARIATION

    if (klass == InputType.TYPE_CLASS_TEXT) {
      if (
        variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
          variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
          variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
      ) {
        return true
      }
    }
    if (klass == InputType.TYPE_CLASS_NUMBER && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD) {
      return true
    }
    val opts = editorInfo.imeOptions
    if ((opts and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0 &&
        (variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
          variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)
    ) {
      return true
    }
    return false
  }
}

object ContextPolicyInspector {
  fun inspectCurrentField(
    inputConnection: InputConnection?,
    editorInfo: EditorInfo?,
    allowSurroundingText: Boolean,
  ): ContextInspection {
    if (SensitiveFieldDetector.isProtectedEditor(editorInfo)) {
      return ContextInspection(
        source = ContextSource.PROTECTED_FIELD,
        rawText = "",
        isProtectedField = true,
        reasonIfUnavailable =
          "This field is marked as a password or sensitive input. Context capture is disabled.",
      )
    }
    if (!allowSurroundingText) {
      return ContextInspection(
        source = ContextSource.UNAVAILABLE,
        rawText = "",
        isProtectedField = false,
        reasonIfUnavailable =
          "Surrounding text reading is turned off in Privacy Centre. Paste or enter context manually.",
      )
    }
    if (inputConnection == null) {
      return ContextInspection(
        source = ContextSource.UNAVAILABLE,
        rawText = "",
        isProtectedField = false,
        reasonIfUnavailable =
          "No active text field is connected. Tap a text field or enter context manually.",
      )
    }

    val before = runCatching { inputConnection.getTextBeforeCursor(600, 0)?.toString().orEmpty() }.getOrDefault("")
    val after = runCatching { inputConnection.getTextAfterCursor(200, 0)?.toString().orEmpty() }.getOrDefault("")
    val combined = (before + after).trim()

    return if (combined.isNotEmpty()) {
      ContextInspection(
        source = ContextSource.SURROUNDING_CURSOR,
        rawText = combined,
        isProtectedField = false,
      )
    } else {
      ContextInspection(
        source = ContextSource.UNAVAILABLE,
        rawText = "",
        isProtectedField = false,
        reasonIfUnavailable =
          "There's no conversation context available in the current text field. Add the message you want to reply to, or use a writing instruction instead.",
      )
    }
  }
}
