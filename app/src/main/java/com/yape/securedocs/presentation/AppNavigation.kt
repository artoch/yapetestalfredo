package com.yape.securedocs.presentation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.yape.securedocs.presentation.ui.screens.DocumentDetailScreen
import com.yape.securedocs.presentation.ui.screens.DocumentListScreen

@Composable
fun SecureDocsNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "document_list") {
        composable("document_list") {
            DocumentListScreen(
                onDocumentClick = { docId ->
                    navController.navigate("document_detail/$docId")
                }
            )
        }
        composable("document_detail/{docId}") { backStackEntry ->
            val docId = backStackEntry.arguments?.getString("docId") ?: return@composable
            DocumentDetailScreen(
                documentId = docId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
