package com.gravity.docs

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gravity.docs.ui.editor.EditorScreen
import com.gravity.docs.ui.editor.EditorViewModel
import com.gravity.docs.ui.home.HomeScreen
import com.gravity.docs.ui.home.HomeViewModel
import com.gravity.docs.ui.settings.AppLockScreen
import com.gravity.docs.ui.settings.SettingsScreen
import com.gravity.docs.ui.theme.AppThemeMode
import com.gravity.docs.ui.theme.GravityTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as GravityApp

        setContent {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.Factory(app.repository, app.settingsDataStore)
            )
            val loadedSettings by homeViewModel.settingsOrNull.collectAsState()
            var isUnlocked by rememberSaveable { mutableStateOf(false) }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner, loadedSettings?.appLockEnabled) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_STOP && loadedSettings?.appLockEnabled == true) {
                        isUnlocked = false
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            GravityTheme(
                themeMode = loadedSettings?.themeMode ?: AppThemeMode.SYSTEM,
                useDynamicColor = loadedSettings?.useDynamicColor ?: false
            ) {
                val settings = loadedSettings
                if (settings == null) {
                    // Wait for DataStore initial emission so HomeScreen never flashes for 1 frame
                    Surface(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.fillMaxSize())
                    }
                } else if (settings.appLockEnabled && !isUnlocked) {
                    AppLockScreen(
                        expectedPin = settings.appLockPin,
                        onUnlocked = { isUnlocked = true },
                        onLegacyPinMigrate = { plainPin ->
                            homeViewModel.setAppLock(true, plainPin)
                        }
                    )
                } else {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        enterTransition = {
                            fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                                scaleIn(initialScale = 0.96f, animationSpec = tween(260, easing = FastOutSlowInEasing))
                        },
                        exitTransition = { fadeOut(tween(180)) },
                        popEnterTransition = {
                            fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                                scaleIn(initialScale = 0.98f, animationSpec = tween(220, easing = FastOutSlowInEasing))
                        },
                        popExitTransition = {
                            fadeOut(tween(200)) +
                                scaleOut(targetScale = 0.96f, animationSpec = tween(200, easing = FastOutSlowInEasing))
                        }
                    ) {
                        composable("home") {
                            HomeScreen(
                                viewModel = homeViewModel,
                                onOpenDocument = { docId -> navController.navigate("editor/$docId") },
                                onOpenSettings = { navController.navigate("settings") }
                            )
                        }
                        composable("settings") {
                            SettingsScreen(
                                viewModel = homeViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            route = "editor/{docId}",
                            arguments = listOf(navArgument("docId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val docId = backStackEntry.arguments?.getString("docId") ?: return@composable
                            val editorViewModel: EditorViewModel = viewModel(
                                key = "editor_$docId",
                                factory = EditorViewModel.Factory(docId, app.repository)
                            )
                            EditorScreen(
                                viewModel = editorViewModel,
                                autoSnapshotOnExit = settings.autoSnapshotOnExit,
                                onOpenDocument = { targetId -> navController.navigate("editor/$targetId") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
