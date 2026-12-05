package com.claritas.app.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.claritas.app.ui.screens.CalendarScreen
import com.claritas.app.ui.screens.FocusScreen
import com.claritas.app.ui.screens.HomeScreen
import com.claritas.app.ui.screens.NotesScreen
import com.claritas.app.ui.screens.SettingsScreen
import com.claritas.app.ui.screens.TasksScreen
import com.claritas.app.ui.theme.Accent
import com.claritas.app.ui.theme.Background
import com.claritas.app.ui.theme.Border
import com.claritas.app.ui.theme.PrimaryText
import com.claritas.app.ui.theme.SecondaryText
import com.claritas.app.ui.theme.Surface

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Home : Screen("home", "Home", Icons.Filled.Home, Icons.Outlined.Home)
    object Focus : Screen("focus", "Focus", Icons.Filled.Timer, Icons.Outlined.Timer)
    object Tasks : Screen("tasks", "Tasks", Icons.Filled.CheckBox, Icons.Outlined.CheckBox)
    object More : Screen("more", "More", Icons.Filled.MoreHoriz, Icons.Outlined.MoreHoriz)
}

val bottomNavItems = listOf(Screen.Home, Screen.Focus, Screen.Tasks, Screen.More)

@Composable
fun ClaritasNavGraph(
    homeViewModel: com.claritas.app.ui.viewmodel.HomeViewModel,
    taskViewModel: com.claritas.app.ui.viewmodel.TaskViewModel,
    focusViewModel: com.claritas.app.ui.viewmodel.FocusViewModel,
    noteViewModel: com.claritas.app.ui.viewmodel.NoteViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = currentDestination?.route in listOf(
        Screen.Home.route, Screen.Focus.route, Screen.Tasks.route, Screen.More.route,
        "calendar", "notes", "settings"
    )

    Scaffold(
        containerColor = Background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = Surface,
                    contentColor = PrimaryText,
                    tonalElevation = 0.dp
                ) {
                    bottomNavItems.forEach { screen ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == screen.route ||
                                    (screen.route == "more" && currentDestination.route in listOf(
                                        "calendar", "notes", "settings", "more"
                                    ))
                        } == true

                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (selected) screen.selectedIcon else screen.unselectedIcon,
                                    contentDescription = screen.title
                                )
                            },
                            label = { Text(screen.title) },
                            selected = selected,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Accent,
                                selectedTextColor = Accent,
                                unselectedIconColor = SecondaryText,
                                unselectedTextColor = SecondaryText,
                                indicatorColor = Border.copy(alpha = 0.4f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = homeViewModel,
                    taskViewModel = taskViewModel,
                    onNavigateToFocus = { navController.navigate(Screen.Focus.route) },
                    onNavigateToTasks = { navController.navigate(Screen.Tasks.route) }
                )
            }
            composable(Screen.Focus.route) {
                FocusScreen(viewModel = focusViewModel)
            }
            composable(Screen.Tasks.route) {
                TasksScreen(viewModel = taskViewModel)
            }
            composable(Screen.More.route) {
                MoreHub(
                    onCalendar = { navController.navigate("calendar") },
                    onNotes = { navController.navigate("notes") },
                    onSettings = { navController.navigate("settings") }
                )
            }
            composable("calendar") {
                CalendarScreen()
            }
            composable("notes") {
                NotesScreen(viewModel = noteViewModel)
            }
            composable("settings") {
                SettingsScreen()
            }
        }
    }
}

@Composable
fun MoreHub(
    onCalendar: () -> Unit,
    onNotes: () -> Unit,
    onSettings: () -> Unit
) {
    Column(
        modifier = Modifier.padding(24.dp)
    ) {
        Text(
            text = "More",
            style = MaterialTheme.typography.headlineMedium,
            color = PrimaryText
        )
        Spacer(modifier = Modifier.height(16.dp))
        MoreItem("Calendar", onCalendar)
        MoreItem("Notes", onNotes)
        MoreItem("Settings", onSettings)
    }
}

@Composable
private fun MoreItem(title: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = Surface,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .padding(vertical = 6.dp)
            .fillMaxWidth()
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(16.dp),
            color = PrimaryText,
            style = MaterialTheme.typography.titleMedium
        )
    }
}
