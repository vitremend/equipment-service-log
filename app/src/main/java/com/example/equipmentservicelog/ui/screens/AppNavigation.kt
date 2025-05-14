package com.example.equipmentservicelog.ui.screens

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.equipmentservicelog.data.RequestRepository

@Composable
fun AppNavigation(repository: RequestRepository) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            RequestsListScreen(
                repository = repository,
                onOpenDetail = { id -> navController.navigate("detail/$id") },
                onCreateNew = { navController.navigate("form") }
            )
        }
        composable(
            route = "detail/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: return@composable
            RequestDetailScreen(
                requestId = id,
                repository = repository,
                onEditDraft = { editId -> navController.navigate("form?id=$editId") },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "form?id={id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = -1L })
        ) { entry ->
            val rawId = entry.arguments?.getLong("id") ?: -1L
            RequestFormScreen(
                editId = if (rawId == -1L) null else rawId,
                repository = repository,
                onSaved = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
