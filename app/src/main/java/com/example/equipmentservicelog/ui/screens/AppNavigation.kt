package com.example.equipmentservicelog.ui.screens

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.equipmentservicelog.ui.viewmodel.RequestsViewModel

@Composable
fun AppNavigation(viewModel: RequestsViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            RequestsListScreen(
                viewModel = viewModel,
                onOpenDetail = { id -> navController.navigate("detail/$id") { launchSingleTop = true } },
                onCreateNew = { navController.navigate("form") { launchSingleTop = true } }
            )
        }
        composable(
            route = "detail/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: return@composable
            RequestDetailScreen(
                requestId = id,
                viewModel = viewModel,
                onEditDraft = { editId -> navController.navigate("form?id=$editId") { launchSingleTop = true } },
                onBack = { if (navController.currentBackStackEntry == entry) navController.popBackStack() }
            )
        }
        composable(
            route = "form?id={id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = -1L })
        ) { entry ->
            val rawId = entry.arguments?.getLong("id") ?: -1L
            RequestFormScreen(
                editId = if (rawId == -1L) null else rawId,
                viewModel = viewModel,
                onSaved = { if (navController.currentBackStackEntry == entry) navController.popBackStack() },
                onBack = { if (navController.currentBackStackEntry == entry) navController.popBackStack() }
            )
        }
    }
}
