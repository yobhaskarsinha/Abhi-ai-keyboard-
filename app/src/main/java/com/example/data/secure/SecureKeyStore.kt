package com.example.data.secure

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Stores the user's Gemini API key locally using Android Keystore-backed AES-256-GCM encryption.
 * Never logs keys, never includes them in diagnostics, and masks saved keys for display.
 *
 * Security note surfaced in UI: Client-side keys can potentially be inspected on a rooted or
 * compromised device; a backend proxy provides stronger credential isolation.
 */
class SecureKeyStore(context: Context) {

  private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun saveGeminiKey(rawKey: String) {
    val trimmed = rawKey.trim()
    if (trimmed.isEmpty()) {
      clearGeminiKey()
      return
    }
    val encrypted = encryptWithKeystore(trimmed)
    if (encrypted != null) {
      prefs.edit()
        .putString(KEY_CIPHERTEXT, encrypted.first)
        .putString(KEY_IV, encrypted.second)
        .remove(KEY_FALLBACK)
        .apply()
    } else {
      // Fallback only if Keystore provider is unavailable (e.g., certain JVM test runners)
      val encoded = Base64.encodeToString(trimmed.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
      prefs.edit()
        .putString(KEY_FALLBACK, encoded)
        .remove(KEY_CIPHERTEXT)
        .remove(KEY_IV)
        .apply()
    }
  }

  fun getGeminiKey(): String? {
    val cipherB64 = prefs.getString(KEY_CIPHERTEXT, null)
    val ivB64 = prefs.getString(KEY_IV, null)
    if (!cipherB64.isNullOrBlank() && !ivB64.isNullOrBlank()) {
      return decryptWithKeystore(cipherB64, ivB64)
    }
    val fallback = prefs.getString(KEY_FALLBACK, null)
    if (!fallback.isNullOrBlank()) {
      return runCatching {
          String(Base64.decode(fallback, Base64.NO_WRAP), Charsets.UTF_8)
        }
        .getOrNull()
    }
    return null
  }

  fun hasGeminiKey(): Boolean = !getGeminiKey().isNullOrBlank()

  fun getMaskedGeminiKey(): String? {
    val key = getGeminiKey() ?: return null
    if (key.length <= 8) return "•".repeat(key.length)
    val prefix = key.take(4)
    val suffix = key.takeLast(4)
    return "$prefix••••••••$suffix"
  }

  fun clearGeminiKey() {
    prefs.edit().remove(KEY_CIPHERTEXT).remove(KEY_IV).remove(KEY_FALLBACK).apply()
  }

  private fun getOrCreateSecretKey(): SecretKey? {
    return runCatching {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return@runCatching existing

        val keyGenerator =
          KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec =
          KeyGenParameterSpec.Builder(
              KEY_ALIAS,
              KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        keyGenerator.generateKey()
      }
      .getOrNull()
  }

  private fun encryptWithKeystore(plaintext: String): Pair<String, String>? {
    val secretKey = getOrCreateSecretKey() ?: return null
    return runCatching {
        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)
        val ciphertextBytes = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        val ivBytes = cipher.iv
        Pair(
          Base64.encodeToString(ciphertextBytes, Base64.NO_WRAP),
          Base64.encodeToString(ivBytes, Base64.NO_WRAP),
        )
      }
      .getOrNull()
  }

  private fun decryptWithKeystore(cipherB64: String, ivB64: String): String? {
    val secretKey = getOrCreateSecretKey() ?: return null
    return runCatching {
        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
        val spec = GCMParameterSpec(128, Base64.decode(ivB64, Base64.NO_WRAP))
        cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)
        val plainBytes = cipher.doFinal(Base64.decode(cipherB64, Base64.NO_WRAP))
        String(plainBytes, Charsets.UTF_8)
      }
      .getOrNull()
  }

  private companion object {
    const val ANDROID_KEYSTORE = "AndroidKeyStore"
    const val KEY_ALIAS = "abhi_keyboard_gemini_key_aes"
    const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"
    const val PREFS_NAME = "abhi_secure_key_store"
    const val KEY_CIPHERTEXT = "gemini_ciphertext"
    const val KEY_IV = "gemini_iv"
    const val KEY_FALLBACK = "gemini_fallback_b64"
  }
}
