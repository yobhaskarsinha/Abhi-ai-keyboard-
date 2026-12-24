package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.domain.model.AiToolType
import com.example.ui.screens.AboutAppScreen
import com.example.ui.screens.AiToolWorkbenchScreen
import com.example.ui.screens.AiToolsHubScreen
import com.example.ui.screens.CustomToneEditorScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.KeyboardPreviewScreen
import com.example.ui.screens.KeyboardSetupGuideScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PrivacyCentreScreen
import com.example.ui.screens.ProviderSettingsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.ToneStudioScreen
import com.example.ui.screens.UsageAndAiSettingsScreen
import com.example.ui.screens.VoiceInstructionsScreen
import com.example.ui.screens.WritingStyleScreen
import com.example.ui.theme.AbhiTheme

object AppRoutes {
  const val SPLASH = "splash"
  const val ONBOARDING = "onboarding"
  const val HOME = "home"
  const val AI_TOOLS = "ai_tools"
  const val AI_WORKBENCH = "ai_workbench/{toolType}"
  const val TONE_STUDIO = "tone_studio"
  const val TONE_EDITOR = "tone_editor?toneId={toneId}"
  const val WRITING_STYLE = "writing_style"
  const val SETTINGS = "settings"
  const val KEYBOARD_SETUP = "keyboard_setup"
  const val KEYBOARD_PREVIEW = "keyboard_preview"
  const val PROVIDER_SETTINGS = "provider_settings"
  const val VOICE_INSTRUCTIONS = "voice_instructions"
  const val PRIVACY_CENTRE = "privacy_centre"
  const val USAGE_AI = "usage_ai"
  const val ABOUT = "about"

  fun workbench(toolType: AiToolType) = "ai_workbench/${toolType.name}"

  fun toneEditor(toneId: String? = null) =
    if (toneId != null) "tone_editor?toneId=$toneId" else "tone_editor"
}

private data class TopNavItem(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val topNavItems =
  listOf(
    TopNavItem(AppRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    TopNavItem(
      AppRoutes.AI_TOOLS,
      "AI Tools",
      Icons.Filled.AutoAwesome,
      Icons.Outlined.AutoAwesome,
      "nav_ai_tools",
    ),
    TopNavItem(
      AppRoutes.TONE_STUDIO,
      "Tones",
      Icons.Filled.Palette,
      Icons.Outlined.Palette,
      "nav_tone_studio",
    ),
    TopNavItem(
      AppRoutes.WRITING_STYLE,
      "My Style",
      Icons.Filled.Person,
      Icons.Outlined.PersonOutline,
      "nav_my_style",
    ),
    TopNavItem(
      AppRoutes.SETTINGS,
      "Settings",
      Icons.Filled.Settings,
      Icons.Outlined.Settings,
      "nav_settings",
    ),
  )

@Composable
fun AbhiAppRoot(viewModel: AppViewModel = viewModel()) {
  val navController = rememberNavController()
  val appState by viewModel.appState.collectAsStateWithLifecycle()
  val imeStatus by viewModel.imeSetupStatus.collectAsStateWithLifecycle()
  val toolState by viewModel.toolState.collectAsStateWithLifecycle()
  val voiceState by viewModel.voiceUiState.collectAsStateWithLifecycle()
  val pendingInstruction by viewModel.pendingAssistantInstruction.collectAsStateWithLifecycle()
  val liveModelsState by viewModel.liveModelsState.collectAsStateWithLifecycle()

  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination
  val showPrimaryNav =
    currentDestination?.route in topNavItems.map { it.route }

  fun navigateTopLevel(route: String) {
    navController.navigate(route) {
      popUpTo(AppRoutes.HOME) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp
    val colors = AbhiTheme.colors

    Scaffold(
      containerColor = colors.background,
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      bottomBar = {
        if (showPrimaryNav && !useNavRail) {
          Column {
            HorizontalDivider(color = colors.border.copy(alpha = 0.7f))
            NavigationBar(containerColor = colors.surface.copy(alpha = 0.96f), tonalElevation = 0.dp) {
              val navColors =
                NavigationBarItemDefaults.colors(
                  selectedIconColor = colors.textPrimary,
                  selectedTextColor = colors.textPrimary,
                  indicatorColor = colors.purpleSoft,
                  unselectedIconColor = colors.textTertiary,
                  unselectedTextColor = colors.textTertiary,
                )
              topNavItems.forEach { item ->
                val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateTopLevel(item.route) },
                  modifier = Modifier.testTag(item.testTag),
                  colors = navColors,
                  icon = {
                    Icon(
                      imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                      contentDescription = item.label,
                    )
                  },
                  label = {
                    Text(
                      text = item.label,
                      style = MaterialTheme.typography.labelSmall,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  },
                )
              }
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (showPrimaryNav && useNavRail) {
          NavigationRail(containerColor = colors.surface) {
            val railColors =
              NavigationRailItemDefaults.colors(
                selectedIconColor = colors.purple,
                selectedTextColor = colors.purple,
                indicatorColor = colors.purpleSoft,
                unselectedIconColor = colors.textSecondary,
                unselectedTextColor = colors.textSecondary,
              )
            topNavItems.forEach { item ->
              val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
              NavigationRailItem(
                selected = selected,
                onClick = { navigateTopLevel(item.route) },
                modifier = Modifier.testTag(item.testTag),
                colors = railColors,
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
              )
            }
          }
        }

        NavHost(
          navController = navController,
          startDestination = AppRoutes.SPLASH,
          modifier = Modifier.fillMaxSize(),
        ) {
          composable(AppRoutes.SPLASH) {
            SplashScreen(
              onboardingCompleted = appState.onboardingCompleted,
              onNavigateToOnboarding = {
                navController.navigate(AppRoutes.ONBOARDING) {
                  popUpTo(AppRoutes.SPLASH) { inclusive = true }
                }
              },
              onNavigateToHome = {
                navController.navigate(AppRoutes.HOME) {
                  popUpTo(AppRoutes.SPLASH) { inclusive = true }
                }
              },
            )
          }

          composable(AppRoutes.ONBOARDING) {
            OnboardingScreen(
              onFinishOnboarding = {
                viewModel.completeOnboarding()
                navController.navigate(AppRoutes.HOME) {
                  popUpTo(AppRoutes.ONBOARDING) { inclusive = true }
                }
              },
              onOpenGeminiKeySetup = {
                viewModel.completeOnboarding()
                navController.navigate(AppRoutes.HOME) {
                  popUpTo(AppRoutes.ONBOARDING) { inclusive = true }
                }
                navController.navigate(AppRoutes.PROVIDER_SETTINGS)
              },
            )
          }

          composable(AppRoutes.HOME) {
            HomeDashboardScreen(
              appState = appState,
              imeStatus = imeStatus,
              onRefreshImeStatus = viewModel::refreshImeStatus,
              onOpenSetupGuide = { navController.navigate(AppRoutes.KEYBOARD_SETUP) },
              onOpenKeyboardPreview = { navController.navigate(AppRoutes.KEYBOARD_PREVIEW) },
              onOpenProviderSettings = { navController.navigate(AppRoutes.PROVIDER_SETTINGS) },
              onTestGeminiConnection = { viewModel.testGeminiConnection() },
              onOpenTool = { tool -> navController.navigate(AppRoutes.workbench(tool)) },
              onOpenVoiceInstructions = { navController.navigate(AppRoutes.VOICE_INSTRUCTIONS) },
              onOpenToneStudio = { navigateTopLevel(AppRoutes.TONE_STUDIO) },
              onOpenWritingStyle = { navigateTopLevel(AppRoutes.WRITING_STYLE) },
              onOpenPrivacyCentre = { navController.navigate(AppRoutes.PRIVACY_CENTRE) },
              onOpenSettings = { navigateTopLevel(AppRoutes.SETTINGS) },
            )
          }

          composable(AppRoutes.AI_TOOLS) {
            AiToolsHubScreen(
              appState = appState,
              onOpenTool = { tool -> navController.navigate(AppRoutes.workbench(tool)) },
              onOpenVoice = { navController.navigate(AppRoutes.VOICE_INSTRUCTIONS) },
            )
          }

          composable(
            route = AppRoutes.AI_WORKBENCH,
            arguments = listOf(navArgument("toolType") { type = NavType.StringType }),
          ) { entry ->
            val toolName = entry.arguments?.getString("toolType")
            val toolType =
              AiToolType.entries.firstOrNull { it.name == toolName } ?: AiToolType.CUSTOM_INSTRUCTION
            AiToolWorkbenchScreen(
              toolType = toolType,
              appState = appState,
              toolState = toolState,
              prefilledInstruction = pendingInstruction,
              onConsumePrefilledInstruction = { viewModel.setPendingAssistantInstruction("") },
              onRunTool = viewModel::runAiTool,
              onResetResult = viewModel::resetToolResult,
              onOpenVoice = { navController.navigate(AppRoutes.VOICE_INSTRUCTIONS) },
              onOpenProviderSettings = { navController.navigate(AppRoutes.PROVIDER_SETTINGS) },
              onBack = { navController.popBackStack() },
            )
          }

          composable(AppRoutes.TONE_STUDIO) {
            ToneStudioScreen(
              appState = appState,
              onSelectTone = viewModel::setActiveTone,
              onSelectContextCategory = viewModel::setActiveContextCategory,
              onAssignToneToContext = viewModel::assignToneToContext,
              onCreateCustomTone = { navController.navigate(AppRoutes.toneEditor()) },
              onEditCustomTone = { toneId -> navController.navigate(AppRoutes.toneEditor(toneId)) },
              onDeleteCustomTone = viewModel::deleteCustomTone,
            )
          }

          composable(
            route = AppRoutes.TONE_EDITOR,
            arguments =
              listOf(
                navArgument("toneId") {
                  type = NavType.StringType
                  nullable = true
                  defaultValue = null
                }
              ),
          ) { entry ->
            val toneId = entry.arguments?.getString("toneId")
            val existing = appState.customTones.firstOrNull { it.id == toneId }
            CustomToneEditorScreen(
              existingTone = existing,
              onSaveTone = viewModel::saveCustomTone,
              onBack = { navController.popBackStack() },
            )
          }

          composable(AppRoutes.WRITING_STYLE) {
            WritingStyleScreen(
              appState = appState,
              onToggleGlobalEnabled = viewModel::setWritingStyleGlobalEnabled,
              onSelectActiveProfile = viewModel::setActiveWritingProfile,
              onSaveProfile = viewModel::saveWritingProfile,
              onDeleteProfile = viewModel::deleteWritingProfile,
            )
          }

          composable(AppRoutes.SETTINGS) {
            SettingsScreen(
              appState = appState,
              imeStatus = imeStatus,
              onOpenProviderSettings = { navController.navigate(AppRoutes.PROVIDER_SETTINGS) },
              onOpenKeyboardSetup = { navController.navigate(AppRoutes.KEYBOARD_SETUP) },
              onOpenKeyboardPreview = { navController.navigate(AppRoutes.KEYBOARD_PREVIEW) },
              onOpenToneStudio = { navigateTopLevel(AppRoutes.TONE_STUDIO) },
              onOpenWritingStyle = { navigateTopLevel(AppRoutes.WRITING_STYLE) },
              onOpenVoiceInstructions = { navController.navigate(AppRoutes.VOICE_INSTRUCTIONS) },
              onOpenPrivacyCentre = { navController.navigate(AppRoutes.PRIVACY_CENTRE) },
              onOpenUsageAi = { navController.navigate(AppRoutes.USAGE_AI) },
              onOpenAbout = { navController.navigate(AppRoutes.ABOUT) },
              onUpdateKeyboardPrefs = viewModel::updateKeyboardPreferences,
              onUpdateOutputLanguage = viewModel::setPreferredOutputLanguage,
              onUpdateDisplayName = viewModel::setLocalDisplayName,
              onClearWritingExamples = viewModel::clearAllWritingProfiles,
              onClearLocalAiData = viewModel::clearLocalAiData,
            )
          }

          composable(AppRoutes.KEYBOARD_SETUP) {
            KeyboardSetupGuideScreen(
              imeStatus = imeStatus,
              onRefreshStatus = viewModel::refreshImeStatus,
              onOpenPreview = { navController.navigate(AppRoutes.KEYBOARD_PREVIEW) },
              onBack = { navController.popBackStack() },
            )
          }

          composable(AppRoutes.KEYBOARD_PREVIEW) {
            KeyboardPreviewScreen(
              appState = appState,
              onOpenSetupGuide = { navController.navigate(AppRoutes.KEYBOARD_SETUP) },
              onBack = { navController.popBackStack() },
            )
          }

          composable(AppRoutes.PROVIDER_SETTINGS) {
            ProviderSettingsScreen(
              appState = appState,
              maskedKey = viewModel.getMaskedGeminiKey(),
              liveModelsState = liveModelsState,
              onSelectProvider = viewModel::setSelectedProvider,
              onSelectModel = viewModel::setSelectedModel,
              onSelectLiveModel = viewModel::setCustomGeminiModel,
              onFetchLiveModels = viewModel::fetchLiveGeminiModels,
              onSaveKey = viewModel::saveGeminiKey,
              onTestConnection = viewModel::testGeminiConnection,
              onRemoveKey = viewModel::removeGeminiKey,
              onBack = { navController.popBackStack() },
            )
          }

          composable(AppRoutes.VOICE_INSTRUCTIONS) {
            VoiceInstructionsScreen(
              voiceState = voiceState,
              onStartVoice = viewModel::startVoiceRecognition,
              onStopVoice = viewModel::stopVoiceRecognition,
              onTranscriptChange = viewModel::updateVoiceTranscript,
              onApplyInstruction = { instr ->
                viewModel.setPendingAssistantInstruction(instr)
                navController.navigate(AppRoutes.workbench(AiToolType.CUSTOM_INSTRUCTION))
              },
              onBack = { navController.popBackStack() },
            )
          }

          composable(AppRoutes.PRIVACY_CENTRE) {
            PrivacyCentreScreen(
              appState = appState,
              onUpdatePrivacy = viewModel::updatePrivacySettings,
              onOpenWritingStyle = { navigateTopLevel(AppRoutes.WRITING_STYLE) },
              onClearWritingProfiles = viewModel::clearAllWritingProfiles,
              onClearLocalAiData = viewModel::clearLocalAiData,
              onRemoveGeminiKey = viewModel::removeGeminiKey,
              onOpenAboutPrivacyPolicy = { navController.navigate(AppRoutes.ABOUT) },
              onBack = { navController.popBackStack() },
            )
          }

          composable(AppRoutes.USAGE_AI) {
            UsageAndAiSettingsScreen(
              appState = appState,
              onUpdatePrivacy = viewModel::updatePrivacySettings,
              onOpenProviderSettings = { navController.navigate(AppRoutes.PROVIDER_SETTINGS) },
              onTestConnection = { viewModel.testGeminiConnection() },
              onClearErrors = viewModel::clearLocalAiData,
              onBack = { navController.popBackStack() },
            )
          }

          composable(AppRoutes.ABOUT) {
            AboutAppScreen(onBack = { navController.popBackStack() })
          }
        }
      }
    }
  }
}
