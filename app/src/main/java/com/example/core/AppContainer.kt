package com.example.core

import android.content.Context
import com.example.data.provider.gemini.GeminiApiClient
import com.example.data.repository.AppPreferencesRepository
import com.example.data.secure.SecureKeyStore

class AppContainer(context: Context) {
  private val appContext = context.applicationContext
  val secureKeyStore: SecureKeyStore by lazy { SecureKeyStore(appContext) }
  val preferencesRepository: AppPreferencesRepository by lazy {
    AppPreferencesRepository(appContext, secureKeyStore)
  }
  val geminiApiClient: GeminiApiClient by lazy { GeminiApiClient() }

  companion object {
    @Volatile private var instance: AppContainer? = null

    fun get(context: Context): AppContainer {
      return instance
        ?: synchronized(this) {
          instance ?: AppContainer(context.applicationContext).also { instance = it }
        }
    }
  }
}
