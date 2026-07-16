package com.tutedude.ecommerce.ui.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tutedude.ecommerce.ui.auth.AuthViewModel
import com.tutedude.ecommerce.ui.auth.LoginScreen
import com.tutedude.ecommerce.ui.auth.RegisterScreen
import com.tutedude.ecommerce.ui.favorites.FavoritesScreen
import com.tutedude.ecommerce.ui.home.HomeScreen
import com.tutedude.ecommerce.ui.product.ProductDetailsScreen
import com.tutedude.ecommerce.ui.upload.UploadProductScreen

@Composable
fun EcommerceNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String
) {
    NavHost(navController = navController, startDestination = startDestination) {

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable(Screen.Home.route) {
            val authViewModel: AuthViewModel = hiltViewModel()
            HomeScreen(
                onProductClick = { productId, isRemote ->
                    navController.navigate(Screen.ProductDetails.createRoute(productId, isRemote))
                },
                onUploadClick = { navController.navigate(Screen.Upload.route) },
                onFavoritesClick = { navController.navigate(Screen.Favorites.route) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Upload.route) {
            UploadProductScreen(
                onUploadSuccess = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Favorites.route) {
            FavoritesScreen(
                onProductClick = { productId ->
                    navController.navigate(Screen.ProductDetails.createRoute(productId, false))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ProductDetails.route,
            arguments = listOf(
                navArgument("productId") { type = NavType.StringType },
                navArgument("isRemote") { type = NavType.StringType; defaultValue = "false" }
            )
        ) {
            ProductDetailsScreen(onBack = { navController.popBackStack() })
        }
    }
}
