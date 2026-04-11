package com.arkhomes.core.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Auth : Screen("auth")
    data object Setup : Screen("setup")
    data object Home : Screen("home")
    data object Map  : Screen("map")
    data object PropertyDetail : Screen("property/{propertyId}") {
        fun createRoute(propertyId: String) = "property/$propertyId"
    }
    data object Search : Screen("search")
    data object Favorites : Screen("favorites")
    data object Profile : Screen("profile")
    data object Messages : Screen("messages")
    data object Notifications : Screen("notifications")
}
