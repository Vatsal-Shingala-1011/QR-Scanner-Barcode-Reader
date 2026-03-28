package com.qrscanner.app.ui.navigation

import android.util.Base64
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.qrscanner.app.ui.screens.HistoryScreen
import com.qrscanner.app.ui.screens.ResultScreen
import com.qrscanner.app.ui.screens.ScannerScreen

sealed class Screen(val route: String) {
    data object Scanner : Screen("scanner")
    data object History : Screen("history")
    data object Result : Screen("result?content={content}&type={type}&barcodeType={barcodeType}") {
        fun createRoute(content: String, type: String, barcodeType: Int): String {
            val encodedContent = Base64.encodeToString(
                content.toByteArray(Charsets.UTF_8),
                Base64.URL_SAFE or Base64.NO_WRAP
            )
            val encodedType = Base64.encodeToString(
                type.toByteArray(Charsets.UTF_8),
                Base64.URL_SAFE or Base64.NO_WRAP
            )
            return "result?content=$encodedContent&type=$encodedType&barcodeType=$barcodeType"
        }
    }
}

@Composable
fun QRScannerNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Scanner.route
    ) {
        composable(Screen.Scanner.route) {
            ScannerScreen(
                onNavigateToHistory = {
                    navController.navigate(Screen.History.route)
                },
                onNavigateToResult = { content, type, barcodeType ->
                    navController.navigate(
                        Screen.Result.createRoute(content, type, barcodeType)
                    )
                }
            )
        }

        composable(Screen.History.route) {
            HistoryScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToResult = { content, type, barcodeType ->
                    navController.navigate(
                        Screen.Result.createRoute(content, type, barcodeType)
                    )
                }
            )
        }

        composable(
            route = Screen.Result.route,
            arguments = listOf(
                navArgument("content") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument("type") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument("barcodeType") {
                    type = NavType.IntType
                    defaultValue = 0
                }
            )
        ) { backStackEntry ->
            val rawContent = backStackEntry.arguments?.getString("content") ?: ""
            val rawType = backStackEntry.arguments?.getString("type") ?: ""

            val content = try {
                String(
                    Base64.decode(rawContent, Base64.URL_SAFE or Base64.NO_WRAP),
                    Charsets.UTF_8
                )
            } catch (_: Exception) { rawContent }

            val type = try {
                String(
                    Base64.decode(rawType, Base64.URL_SAFE or Base64.NO_WRAP),
                    Charsets.UTF_8
                )
            } catch (_: Exception) { rawType }

            val barcodeType = backStackEntry.arguments?.getInt("barcodeType") ?: 0

            ResultScreen(
                scannedContent = content,
                scannedType = type,
                barcodeType = barcodeType,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onScanAgain = {
                    navController.popBackStack(Screen.Scanner.route, false)
                }
            )
        }
    }
}
