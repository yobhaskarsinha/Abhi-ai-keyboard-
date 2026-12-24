package com.example

import com.example.core.ImeSetupStatus
import com.example.domain.model.BuiltInTones
import com.example.domain.model.GeminiModelOption
import com.example.domain.model.LanguageOption
import com.example.ime.HindiTransliterator
import com.example.ui.AppRoutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardUnitTest {

  @Test
  fun `hindi transliterator outputs real devanagari`() {
    assertEquals("नमस्ते", HindiTransliterator.transliterateWord("namaste"))
    assertEquals("कैसे", HindiTransliterator.transliterateWord("kaise"))
    assertEquals("ठीक", HindiTransliterator.transliterateWord("theek"))
    assertTrue(HindiTransliterator.transliterateWord("kam").contains("क"))
  }

  @Test
  fun `hindi candidates include primary transliteration and fallbacks`() {
    val candidates = HindiTransliterator.candidatesFor("shukriya")
    assertTrue(candidates.contains("शुक्रिया"))
    assertTrue(candidates.size <= 4)
  }

  @Test
  fun `built in tones contain all twelve required profiles`() {
    val names = BuiltInTones.defaults.map { it.name }
    assertEquals(12, names.size)
    assertTrue(names.contains("Friendly"))
    assertTrue(names.contains("Funny"))
    assertTrue(names.contains("Teasing"))
    assertTrue(names.contains("Playfully Flirty"))
    assertTrue(names.contains("Sarcastic-lite"))
    assertTrue(names.contains("Short & Direct"))
  }

  @Test
  fun `ime setup status readiness requires both enabled and selected`() {
    assertFalse(ImeSetupStatus(isEnabledInSystem = false, isSelectedAsDefault = false).isReady)
    assertFalse(ImeSetupStatus(isEnabledInSystem = true, isSelectedAsDefault = false).isReady)
    assertTrue(ImeSetupStatus(isEnabledInSystem = true, isSelectedAsDefault = true).isReady)
  }

  @Test
  fun `gemini models and language options are properly defined`() {
    assertTrue(GeminiModelOption.entries.any { it.modelId == "gemini-3.5-flash-lite" })
    assertTrue(GeminiModelOption.entries.any { it.modelId == "gemini-3.8-flash" })
    assertTrue(GeminiModelOption.entries.any { it.modelId == "gemini-4-hydrogen" })
    assertFalse(GeminiModelOption.entries.any { it.modelId == "gemini-2.0-flash" })
    assertFalse(GeminiModelOption.entries.any { it.modelId == "gemini-2.5-flash" })
    assertFalse(GeminiModelOption.entries.any { it.modelId == "gemini-2.5-pro" })
    assertEquals(
      GeminiModelOption.GEMINI_3_5_FLASH_LITE,
      GeminiModelOption.fromIdOrLegacy("gemini-2.0-flash"),
    )
    assertEquals(
      GeminiModelOption.GEMINI_3_5_FLASH_LITE,
      GeminiModelOption.fromIdOrLegacy("gemini-2.5-flash"),
    )
    assertEquals(
      GeminiModelOption.GEMINI_3_8_FLASH,
      GeminiModelOption.fromIdOrLegacy("gemini-2.5-pro"),
    )
    assertTrue(GeminiModelOption.isLegacyDeprecatedId("gemini-2.0-flash"))
    assertTrue(GeminiModelOption.isLegacyDeprecatedId("gemini-2.5-pro"))
    assertFalse(GeminiModelOption.isLegacyDeprecatedId("gemini-3.5-flash-lite"))
    assertTrue(LanguageOption.entries.any { it == LanguageOption.HINGLISH })
    assertEquals("tone_editor", AppRoutes.toneEditor())
    assertEquals("tone_editor?toneId=abc", AppRoutes.toneEditor("abc"))
  }
}
