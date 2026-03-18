package com.eugene.calculatorappai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.eugene.calculatorappai.ui.calculator.CalculatorScreen
import com.eugene.calculatorappai.ui.chat.ChatScreen
import com.eugene.calculatorappai.ui.theme.CalculatorAppAITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculatorAppAITheme {  // Tu tema (Theme.kt)
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = "calculator"
                ) {
                    composable("calculator") {
                        // Tu pantalla de calculadora actual
                        CalculatorScreen(
                            onNavigateToChat = { navController.navigate("chat") }
                        )
                    }
                    composable("chat") {
                        ChatScreen(
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

