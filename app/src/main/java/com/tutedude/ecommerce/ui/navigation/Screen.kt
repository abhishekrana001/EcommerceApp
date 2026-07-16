package com.tutedude.ecommerce.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Favorites : Screen("favorites")
    object Upload : Screen("upload")
    object ProductDetails : Screen("product_details/{productId}?isRemote={isRemote}") {
        fun createRoute(productId: String, isRemote: Boolean = false) =
            "product_details/$productId?isRemote=$isRemote"
    }
}
