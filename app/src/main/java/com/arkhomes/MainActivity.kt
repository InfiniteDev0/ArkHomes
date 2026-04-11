package com.arkhomes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.arkhomes.core.navigation.ArkHomesNavGraph
import com.arkhomes.ui.theme.ArkHomesTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ArkHomesTheme {
                val navController = rememberNavController()
                ArkHomesNavGraph(navController = navController)
            }
        }
    }
}
