package com.arkhomes.core.navigation

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.arkhomes.features.auth.AuthScreen
import com.arkhomes.features.home.HomeShell
import com.arkhomes.features.map.MapScreen
import com.arkhomes.features.onboarding.OnboardingScreen
import com.arkhomes.features.setup.SetupFlowScreen
import com.arkhomes.features.splash.SplashScreen

@Composable
fun ArkHomesNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) {
            SplashScreen(
                    onSplashComplete = { isOnboardingDone ->
                        val destination =
                                if (isOnboardingDone) Screen.Auth.route else Screen.Onboarding.route
                        navController.navigate(destination) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
            )
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                    onOnboardingComplete = {
                        navController.navigate(Screen.Auth.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    },
                    onLoginClick = {
                        navController.navigate(Screen.Auth.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
            )
        }

        composable(Screen.Auth.route) {
            AuthScreen(
                    onAuthSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    },
                    onSocialLogin = {
                        navController.navigate(Screen.Setup.route) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    }
            )
        }

        composable(Screen.Setup.route) {
            SetupFlowScreen(
                    onSetupComplete = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Setup.route) { inclusive = true }
                        }
                    }
            )
        }

        // Home and deeper routes will be added as features are built
        composable(Screen.Home.route) {
            HomeShell()
        }

        composable(
            route            = Screen.Map.route,
            enterTransition  = {
                slideInVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness    = Spring.StiffnessMediumLow
                    )
                ) { it } + fadeIn(tween(380))
            },
            exitTransition   = {
                slideOutVertically(tween(300)) { it } + fadeOut(tween(240))
            },
            popExitTransition = {
                slideOutVertically(tween(320)) { it } + fadeOut(tween(260))
            }
        ) {
            MapScreen(onBack = { navController.popBackStack() })
        }
    }
}
