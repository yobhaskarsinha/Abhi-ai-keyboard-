package com.example.core

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import com.example.ime.AbhiAiKeyboardService

data class ImeSetupStatus(
  val isEnabledInSystem: Boolean,
  val isSelectedAsDefault: Boolean,
) {
  val isReady: Boolean
    get() = isEnabledInSystem && isSelectedAsDefault
}

object ImeSystemUtils {
  fun checkSetupStatus(context: Context): ImeSetupStatus {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
    val expectedComponent = ComponentName(context, AbhiAiKeyboardService::class.java)
    val expectedFlat = expectedComponent.flattenToShortString()
    val expectedFull = expectedComponent.flattenToString()

    val enabledList = runCatching { imm?.enabledInputMethodList.orEmpty() }.getOrDefault(emptyList())
    val isEnabled =
      enabledList.any { info ->
        info.packageName == context.packageName ||
          info.id == expectedFlat ||
          info.id == expectedFull
      }

    val defaultIme =
      runCatching {
          Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        }
        .getOrNull()
        .orEmpty()

    val isSelected =
      defaultIme == expectedFlat ||
        defaultIme == expectedFull ||
        defaultIme.startsWith("${context.packageName}/")

    return ImeSetupStatus(isEnabledInSystem = isEnabled, isSelectedAsDefault = isSelected)
  }

  fun openInputMethodSettings(context: Context): Boolean {
    return runCatching {
        val intent =
          Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }
        context.startActivity(intent)
        true
      }
      .getOrDefault(false)
  }

  fun showInputMethodPicker(context: Context): Boolean {
    return runCatching {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        if (imm != null) {
          imm.showInputMethodPicker()
          true
        } else {
          false
        }
      }
      .getOrDefault(false)
  }
}
