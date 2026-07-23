package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.FitnessViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DietScreen
import com.example.ui.screens.TrainingScreen
import com.example.ui.theme.MyApplicationTheme

import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.res.stringResource
import androidx.compose.material.icons.filled.Person
import com.example.ui.screens.ProfileScreen

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                FitnessApp()
            }
        }
    }
}

sealed class Screen(val route: String, val labelRes: Int, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Training : Screen("training", R.string.tab_training, Icons.Filled.FitnessCenter)
    object Diet : Screen("diet", R.string.tab_diet, Icons.Filled.Restaurant)
    object Dashboard : Screen("dashboard", R.string.tab_dashboard, Icons.Filled.BarChart)
    object Profile : Screen("profile", R.string.tab_profile, Icons.Filled.Person)
}

val items = listOf(
    Screen.Training,
    Screen.Diet,
    Screen.Dashboard,
    Screen.Profile
)

@Composable
fun FitnessApp(viewModel: FitnessViewModel = viewModel()) {
    val navController = rememberNavController()
    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = stringResource(screen.labelRes)) },
                        label = { Text(stringResource(screen.labelRes)) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(navController, startDestination = Screen.Training.route, Modifier.padding(innerPadding)) {
            composable(Screen.Training.route) { TrainingScreen(viewModel) }
            composable(Screen.Diet.route) { DietScreen(viewModel) }
            composable(Screen.Dashboard.route) { DashboardScreen(viewModel) }
            composable(Screen.Profile.route) { ProfileScreen() }
        }
    }
}
