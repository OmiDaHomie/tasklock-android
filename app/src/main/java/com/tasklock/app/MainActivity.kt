package com.tasklock.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tasklock.app.ui.main.MainScreen
import com.tasklock.app.ui.selector.AppSelectorScreen
import com.tasklock.app.ui.theme.TaskLockTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            TaskLockTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_MAIN
                ) {
                    composable(ROUTE_MAIN) {
                        MainScreen(
                            onNavigateToAppSelector = {
                                navController.navigate(ROUTE_APP_SELECTOR)
                            }
                        )
                    }
                    composable(ROUTE_APP_SELECTOR) {
                        AppSelectorScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }

    companion object {
        private const val ROUTE_MAIN = "main"
        private const val ROUTE_APP_SELECTOR = "app_selector"
    }
}
