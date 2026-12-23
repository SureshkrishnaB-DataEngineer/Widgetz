package com.widgetz.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.widgetz.core.designsystem.components.FloatingGlassTabBar
import com.widgetz.core.designsystem.components.FloatingTabItem
import com.widgetz.core.designsystem.components.WidgetzBackdrop
import com.widgetz.core.designsystem.theme.WidgetzTheme
import com.widgetz.core.model.ThemePreset
import com.widgetz.core.model.UserPreferences
import com.widgetz.feature.home.HomeDiscoverScreen
import com.widgetz.feature.icons.IconStudioScreen
import com.widgetz.feature.onboarding.OnboardingScreen
import com.widgetz.feature.studio.StudioSettingsScreen
import com.widgetz.feature.wallpapers.ThemeApplyChecklistDialog
import com.widgetz.feature.wallpapers.WallpapersScreen
import com.widgetz.feature.widgets.WidgetStudioScreen
import kotlinx.coroutines.launch

private object Routes {
    const val HOME = "home"
    const val WIDGETS = "widgets"
    const val ICONS = "icons"
    const val WALLS = "walls"
    const val STUDIO = "studio"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as WidgetzApp).container

        setContent {
            val prefs by container.preferencesStore.preferencesFlow.collectAsStateWithLifecycle(initialValue = null)
            val currentPrefs = prefs ?: UserPreferences()

            WidgetzTheme(
                themeMode = currentPrefs.themeMode,
                useMaterialYou = currentPrefs.useMaterialYou,
                reduceTransparency = currentPrefs.reduceTransparency,
            ) {
                if (prefs == null) {
                    WidgetzBackdrop { }
                } else if (!currentPrefs.onboardingCompleted) {
                    val scope = rememberCoroutineScope()
                    OnboardingScreen(
                        onFinish = { style ->
                            scope.launch {
                                container.preferencesStore.setOnboardingCompleted(true, style)
                            }
                        },
                        onSkip = {
                            scope.launch {
                                container.preferencesStore.setOnboardingCompleted(true)
                            }
                        },
                    )
                } else {
                    WidgetzMainShell(container)
                }
            }
        }
    }
}

@Composable
private fun WidgetzMainShell(container: com.widgetz.core.data.AppContainer) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.HOME
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val wallpapers by container.repository.observeWallpapers().collectAsStateWithLifecycle(initialValue = emptyList())
    val prefs by container.preferencesStore.preferencesFlow.collectAsStateWithLifecycle(initialValue = UserPreferences())
    var pendingThemeApply by remember { mutableStateOf<ThemePreset?>(null) }

    val activeWallpaper = remember(wallpapers, prefs.activeWallpaperId) {
        wallpapers.firstOrNull { it.id == prefs.activeWallpaperId }
    }

    val tabs = remember {
        listOf(
            FloatingTabItem(Routes.HOME, "Home", Icons.Rounded.Home),
            FloatingTabItem(Routes.WIDGETS, "Widgets", Icons.Rounded.Widgets),
            FloatingTabItem(Routes.ICONS, "Icons", Icons.Rounded.Apps),
            FloatingTabItem(Routes.WALLS, "Walls", Icons.Rounded.Wallpaper),
            FloatingTabItem(Routes.STUDIO, "Studio", Icons.Rounded.Tune),
        )
    }

    fun showMessage(msg: String) {
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(Unit) {
        container.ensureSeeded()
    }

    WidgetzBackdrop(
        gradientOverride = if (prefs.themeMode == com.widgetz.core.model.ThemeMode.AMOLED) {
            listOf(0xFF000000, 0xFF000000, 0xFF07131A)
        } else if (prefs.themeMode == com.widgetz.core.model.ThemeMode.LIGHT) {
            null
        } else {
            activeWallpaper?.gradientColors
        },
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                modifier = Modifier.fillMaxSize(),
            ) {
                composable(Routes.HOME) {
                    HomeDiscoverScreen(
                        repository = container.repository,
                        onApplyTheme = { pendingThemeApply = it },
                        onOpenSettings = { navigateTab(Routes.STUDIO) },
                        onSearchHintWidgets = { navigateTab(Routes.WIDGETS) },
                    )
                }
                composable(Routes.WIDGETS) {
                    WidgetStudioScreen(
                        repository = container.repository,
                        preferencesStore = container.preferencesStore,
                        onShowMessage = ::showMessage,
                    )
                }
                composable(Routes.ICONS) {
                    IconStudioScreen(
                        repository = container.repository,
                        onShowMessage = ::showMessage,
                    )
                }
                composable(Routes.WALLS) {
                    WallpapersScreen(
                        repository = container.repository,
                        preferencesStore = container.preferencesStore,
                        phase2Store = container.phase2PreferencesStore,
                        restoreManager = container.restoreManager,
                        onShowMessage = ::showMessage,
                    )
                }
                composable(Routes.STUDIO) {
                    StudioSettingsScreen(
                        preferencesStore = container.preferencesStore,
                        phase2Store = container.phase2PreferencesStore,
                        phase3Store = container.phase3PreferencesStore,
                        database = container.database,
                        restoreManager = container.restoreManager,
                        onShowMessage = ::showMessage,
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 96.dp, start = 16.dp, end = 16.dp),
            )

            FloatingGlassTabBar(
                items = tabs,
                selectedRoute = currentRoute,
                onSelect = { navigateTab(it.route) },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }

    pendingThemeApply?.let { theme ->
        ThemeApplyChecklistDialog(
            theme = theme,
            wallpapers = wallpapers,
            preferencesStore = container.preferencesStore,
            restoreManager = container.restoreManager,
            onDismiss = { pendingThemeApply = null },
            onGoToWidgets = { navigateTab(Routes.WIDGETS) },
            onGoToIcons = { navigateTab(Routes.ICONS) },
            onShowMessage = ::showMessage,
        )
    }
}
