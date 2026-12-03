package com.gravity.docs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.gravity.docs.ui.settings.SettingsScreen
import com.gravity.docs.ui.theme.GravityTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as GravityApp

        setContent {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.Factory(app.repository, app.settingsDataStore)
            )
            val settings by homeViewModel.settings.collectAsState()

            GravityTheme(themeMode = settings.themeMode) {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "home") {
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
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
