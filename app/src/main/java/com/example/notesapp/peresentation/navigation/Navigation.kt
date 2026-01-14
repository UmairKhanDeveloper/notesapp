package com.example.notesapp.peresentation.navigation

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.notesapp.peresentation.ui.screen.notesdetail.NotesDetailScreen
import com.example.notesapp.presentation.ui.detail.AddNotesScreen
import com.example.notesapp.presentation.ui.detail.TodoDetail
import com.example.notesapp.presentation.ui.home.HomeScreen
import com.example.notesapp.presentation.ui.todo.TodoScreen
import com.example.splashscreen.SplashScreen

@Composable
fun Navigation(navController: NavHostController) {
    NavHost(navController, startDestination = Screens.SplashScreen.route) {
        composable(Screens.SplashScreen.route) {
            SplashScreen(navController)
        }
        composable(Screens.HomeScreen.route) {
            HomeScreen(navController)
        }
        composable(Screens.AddNotesScreen.route) {
            AddNotesScreen(navController)
        }

        composable(
            Screens.NotesDetailScreen.route + "/{noteTitle}/{noteContent}", arguments = listOf(
                navArgument("noteTitle") {
                    type = NavType.StringType
                }, navArgument("noteContent") {
                    type = NavType.StringType
                }

            )) {
            val noteTitle = it.arguments?.getString("noteTitle") ?: ""
            val noteContent = it.arguments?.getString("noteContent") ?: ""
            NotesDetailScreen(navController, noteTitle, noteContent)
        }
        composable(Screens.TodoScreen.route) {
            TodoScreen(navController)
        }
        composable(Screens.TodoDetail.route) {
            TodoDetail(navController)
        }
    }
}

sealed class Screens(val route: String, val tile: String, val icon: ImageVector) {
    object SplashScreen : Screens("SplashScreen", "SplashScreen", icon = Icons.Default.Home)
    object HomeScreen : Screens("HomeScreen", "Home", icon = Icons.Default.Home)
    object NotesDetailScreen :
        Screens("NotesDetailScreen", "NotesDetailScreen", icon = Icons.Default.Home)

    object AddNotesScreen :
        Screens("AddNotesScreen", "AddNotesScreen", icon = Icons.Default.Home)

    object TodoScreen : Screens("TodoScreen", "Todo", icon = Icons.Default.Check)
    object TodoDetail : Screens("TodoDetail", "TodoDetail", icon = Icons.Default.Check)
}


@Composable
fun BottomNavigation(navController: NavController) {

    val items = listOf(
        Screens.HomeScreen,
        Screens.TodoScreen
    )

    val navStack by navController.currentBackStackEntryAsState()
    val currentRoute = navStack?.destination?.route

    NavigationBar(containerColor = Color(0xFF252525)) {

        items.forEach { screen ->

            NavigationBarItem(
                selected = currentRoute == screen.route,

                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                        restoreState = true
                    }
                },

                icon = {
                    Image(
                        imageVector = screen.icon,
                        contentDescription = screen.tile,
                        colorFilter = ColorFilter.tint(
                            if (currentRoute == screen.route) Color.White else Color.Gray
                        )
                    )
                },

                label = {
                    Text(
                        text = screen.tile,
                        color = if (currentRoute == screen.route)
                            Color.White
                        else
                            Color.Gray,
                        fontSize = 12.sp
                    )
                },

                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    unselectedIconColor = Color.Gray,
                    indicatorColor = Color(0xFF3B3B3B)
                )
            )
        }
    }
}


@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun NavEntry() {
    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomNav = when (currentRoute) {
        Screens.SplashScreen.route -> false
        Screens.AddNotesScreen.route -> false
        Screens.TodoDetail.route -> false
        Screens.NotesDetailScreen.route -> false
        else -> true
    }

    Scaffold(
        bottomBar = {
            if (showBottomNav) {
                BottomNavigation(navController)
            }
        }
    ) {
        Navigation(navController)
    }
}
