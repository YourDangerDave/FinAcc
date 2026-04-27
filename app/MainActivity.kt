package com.example.finacc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.finacc.presentation.navigation.NavGraph
import com.example.finacc.presentation.theme.FinAccTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Получаем контейнер из Application
        val app = application as FinAccApplication
        val container = app.container

        setContent {
            FinAccTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    val navController = rememberNavController()
                    NavGraph(
                        navController = navController,
                        container = container
                    )
                }
            }
        }
    }
}
