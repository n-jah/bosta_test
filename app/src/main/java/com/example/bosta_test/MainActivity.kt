package com.example.bosta_test

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.bosta_test.ui.theme.Bosta_testTheme
import com.example.bosta_test.ui.screen.GamesListScreen
import com.example.bosta_test.ui.screen.GameDetailsScreen
import com.example.bosta_test.navigation.Screen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Bosta_testTheme {
                val navController = rememberNavController()
                
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.GamesList.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.GamesList.route) {
                            GamesListScreen(
                                onGameClick = { gameId ->
                                    navController.navigate(Screen.GameDetails.createRoute(gameId))
                                }
                            )
                        }
                        
                        composable(Screen.GameDetails.route) {
                            GameDetailsScreen(
                                onBackClick = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}