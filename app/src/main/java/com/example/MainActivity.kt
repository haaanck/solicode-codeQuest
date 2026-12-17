package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.LayoutDirection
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
import com.example.data.curriculum.AppStrings
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.appCopy
import com.example.data.local.AppLanguage
import com.example.data.local.CodeQuestDatabase
import com.example.data.local.ComfortPreferences
import com.example.data.local.ThemeMode
import com.example.data.repository.LearningRepository
import com.example.ui.screens.ComfortSettingsScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.ResourceHubScreen
import com.example.ui.screens.RoadmapScreen
import com.example.ui.screens.StageWorkspaceScreen
import com.example.ui.screens.TerminalSandboxScreen
import com.example.ui.theme.CodeQuestTheme
import com.example.ui.viewmodel.AppUiState
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.MainViewModelFactory
import com.example.util.NetworkStatusObserver

const val ROUTE_ROADMAP = "roadmap"
const val ROUTE_RESOURCES = "resources"
const val ROUTE_TERMINAL = "terminal"
const val ROUTE_PROGRESS = "progress"
const val ROUTE_COMFORT = "comfort"
const val ROUTE_STAGE_DETAIL = "stage/{stageId}"

private data class TopNavItem(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val TOP_NAV_ITEMS = listOf(
    TopNavItem(ROUTE_ROADMAP, Icons.Rounded.Map, Icons.Outlined.Map),
    TopNavItem(ROUTE_RESOURCES, Icons.Rounded.Language, Icons.Outlined.Language),
    TopNavItem(ROUTE_TERMINAL, Icons.Rounded.Terminal, Icons.Outlined.Terminal),
    TopNavItem(ROUTE_PROGRESS, Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents),
    TopNavItem(ROUTE_COMFORT, Icons.Rounded.Tune, Icons.Outlined.Tune),
)

private fun navLabel(route: String, strings: AppStrings): String = when (route) {
    ROUTE_ROADMAP -> strings.navRoadmap
    ROUTE_RESOURCES -> strings.navLessons
    ROUTE_TERMINAL -> strings.navVsCode
    ROUTE_PROGRESS -> strings.navProgress
    ROUTE_COMFORT -> strings.navComfort
    else -> strings.navRoadmap
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = CodeQuestDatabase.getInstance(applicationContext)
        val prefs = ComfortPreferences(applicationContext)
        val repository = LearningRepository(db.progressDao(), prefs)
        val networkObserver = NetworkStatusObserver(applicationContext)
        val factory = MainViewModelFactory(repository, networkObserver)

        setContent {
            val viewModel: MainViewModel = viewModel(factory = factory)
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val darkTheme = when (uiState.comfortSettings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            CodeQuestTheme(
                darkTheme = darkTheme,
                dynamicColor = uiState.comfortSettings.dynamicColor,
            ) {
                val layoutDir = if (uiState.isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
                CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                    CodeQuestAppShell(
                        uiState = uiState,
                        isDarkTheme = darkTheme,
                        viewModel = viewModel,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CodeQuestAppShell(
    uiState: AppUiState,
    isDarkTheme: Boolean,
    viewModel: MainViewModel,
) {
    val strings = appCopy(uiState.isArabic)
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isTopLevelRoute = TOP_NAV_ITEMS.any { item ->
        currentDestination?.hierarchy?.any { it.route == item.route } == true
    }

    val navigateToTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openStage: (Int) -> Unit = { stageId ->
        viewModel.setActiveStage(stageId)
        navController.navigate("stage/$stageId")
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (isTopLevelRoute) {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = strings.appName,
                                style = MaterialTheme.typography.titleLarge,
                            )
                        },
                        actions = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(end = 10.dp),
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(MaterialTheme.shapes.small)
                                        .clickable {
                                            val nextLang = if (uiState.isArabic) {
                                                AppLanguage.ENGLISH
                                            } else {
                                                AppLanguage.ARABIC
                                            }
                                            viewModel.setAppLanguage(nextLang)
                                        }
                                        .testTag("topbar_lang_toggle"),
                                ) {
                                    Text(
                                        text = if (uiState.isArabic) "EN" else "عربي",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }

                                Surface(
                                    color = if (uiState.isOnline) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    },
                                    shape = MaterialTheme.shapes.small,
                                ) {
                                    Text(
                                        text = if (uiState.isOnline) {
                                            strings.onlineSyncBadge
                                        } else {
                                            strings.offlineModeBadge
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (uiState.isOnline) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        },
                    )
                }
            },
            bottomBar = {
                if (isTopLevelRoute && !useNavRail) {
                    NavigationBar {
                        TOP_NAV_ITEMS.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            val label = navLabel(item.route, strings)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_${item.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_bg_tech_pattern_1797429302305),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = if (isDarkTheme) 0.045f else 0.085f,
                    modifier = Modifier.fillMaxSize(),
                )

                Row(modifier = Modifier.fillMaxSize()) {
                    if (isTopLevelRoute && useNavRail) {
                        NavigationRail {
                            TOP_NAV_ITEMS.forEach { item ->
                                val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                                val label = navLabel(item.route, strings)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTopLevel(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label,
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("rail_${item.route}"),
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_ROADMAP,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        composable(ROUTE_ROADMAP) {
                            RoadmapScreen(
                                uiState = uiState,
                                onStageClick = openStage,
                                onSelectCategory = viewModel::selectCategory,
                                onSearchChange = viewModel::updateSearchQuery,
                            )
                        }

                        composable(ROUTE_RESOURCES) {
                            ResourceHubScreen(
                                uiState = uiState,
                                onSelectStage = viewModel::setActiveStage,
                                onSyncStageFromSite = viewModel::syncStageFromSite,
                                onMarkLessonRead = viewModel::markLessonRead,
                                onTryInTerminal = { stageId, cmd ->
                                    viewModel.runCommandInStageTerminal(stageId, cmd)
                                    navigateToTopLevel(ROUTE_TERMINAL)
                                },
                            )
                        }

                        composable(ROUTE_TERMINAL) {
                            TerminalSandboxScreen(
                                uiState = uiState,
                                onSelectStage = viewModel::switchTerminalStage,
                                onSelectTab = viewModel::selectTerminalTab,
                                onCloseTab = viewModel::closeTerminalTab,
                                onUpdateFileContent = viewModel::updateTerminalFileContent,
                                onCreateFile = { name -> viewModel.createTerminalFile(name) },
                                onRunActiveFile = viewModel::runActiveTerminalFile,
                                onResetActiveFile = viewModel::resetActiveTerminalFile,
                                onRunCommand = viewModel::runTerminalCommand,
                                onResetTerminal = viewModel::resetTerminal,
                            )
                        }

                        composable(ROUTE_PROGRESS) {
                            ProgressScreen(
                                uiState = uiState,
                                onOpenStage = openStage,
                            )
                        }

                        composable(ROUTE_COMFORT) {
                            ComfortSettingsScreen(
                                uiState = uiState,
                                onLanguageChange = viewModel::setAppLanguage,
                                onThemeModeChange = viewModel::setThemeMode,
                                onDynamicColorChange = viewModel::setDynamicColor,
                                onWebThemeStyleChange = viewModel::setWebThemeStyle,
                                onWebTextScaleChange = viewModel::setWebTextScale,
                                onWebLineHeightChange = viewModel::setWebLineHeight,
                                onWebPaddingChange = viewModel::setWebHorizontalPadding,
                                onShowCodeExamplesChange = viewModel::setShowCodeExamples,
                                onWarmEyeCareChange = viewModel::setWarmEyeCareOverlay,
                                onShowBeginnerTipsChange = viewModel::setShowBeginnerTips,
                                onAutoCacheChange = viewModel::setAutoCacheOffline,
                                onSyncAllOffline = viewModel::syncAllSessionsFromSite,
                                onClearSyncedSessions = viewModel::clearSyncedSessions,
                                onResetProgress = viewModel::resetAllProgress,
                            )
                        }

                        composable(
                            route = ROUTE_STAGE_DETAIL,
                            arguments = listOf(
                                navArgument("stageId") { type = NavType.IntType },
                            ),
                        ) { backStackEntry ->
                            val stageId = backStackEntry.arguments?.getInt("stageId") ?: 1
                            val stage = CurriculumCatalog.getStage(
                                stageId = stageId,
                                language = uiState.comfortSettings.language,
                            )
                            StageWorkspaceScreen(
                                stage = stage,
                                progress = uiState.progressMap[stage.id],
                                syncedSession = uiState.syncedSessionsMap[stage.id],
                                isOnline = uiState.isOnline,
                                isSyncingThisStage = uiState.syncingStageId == stage.id,
                                comfortSettings = uiState.comfortSettings,
                                hasNextStage = stage.id < 12,
                                terminalState = uiState.terminalState,
                                onSelectTab = viewModel::selectTerminalTab,
                                onCloseTab = viewModel::closeTerminalTab,
                                onUpdateFileContent = viewModel::updateTerminalFileContent,
                                onCreateFile = { name -> viewModel.createTerminalFile(name) },
                                onRunActiveFile = viewModel::runActiveTerminalFile,
                                onResetActiveFile = viewModel::resetActiveTerminalFile,
                                onLoadChallengeInEditor = viewModel::loadCodeIntoEditor,
                                onRunTerminalCommand = viewModel::runTerminalCommand,
                                onResetTerminal = viewModel::resetTerminal,
                                onSyncStageFromSite = viewModel::syncStageFromSite,
                                onMarkLessonRead = viewModel::markLessonRead,
                                onMarkFlashcardsDone = viewModel::markFlashcardsDone,
                                onMarkChallengeSolved = viewModel::markChallengeSolved,
                                onRecordQuizResult = viewModel::recordQuizResult,
                                onNavigateBack = { navController.popBackStack() },
                                onGoToNextStage = { nextId ->
                                    viewModel.setActiveStage(nextId)
                                    navController.navigate("stage/$nextId") {
                                        popUpTo("stage/$stageId") { inclusive = true }
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
