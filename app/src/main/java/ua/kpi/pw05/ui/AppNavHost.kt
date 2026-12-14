package ua.kpi.pw05.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ua.kpi.pw05.ui.screens.ChartsScreen
import ua.kpi.pw05.ui.screens.ComponentsScreen
import ua.kpi.pw05.ui.screens.HomeScreen
import ua.kpi.pw05.ui.screens.NotificationsScreen
import ua.kpi.pw05.ui.screens.SensorsScreen

object Routes {
    const val HOME = "home"
    const val SENSORS = "sensors"
    const val NOTIFICATIONS = "notifications"
    const val CHARTS = "charts"
    const val COMPONENTS = "components"
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val viewModel: SensorsViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onSensors = { navController.navigate(Routes.SENSORS) },
                onNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                onCharts = { navController.navigate(Routes.CHARTS) },
                onComponents = { navController.navigate(Routes.COMPONENTS) }
            )
        }
        composable(Routes.SENSORS) {
            SensorsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
        composable(Routes.NOTIFICATIONS) {
            NotificationsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
        composable(Routes.CHARTS) {
            ChartsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
        composable(Routes.COMPONENTS) {
            ComponentsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
    }
}
