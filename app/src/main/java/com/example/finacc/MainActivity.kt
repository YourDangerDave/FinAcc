package com.example.finacc

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.finacc.presentation.navigation.NavGraph
import com.example.finacc.presentation.theme.FinAccTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as FinAccApplication
        val container = app.container

        // Читаем настройку тёмной темы из SharedPreferences
        val prefs = getSharedPreferences("finacc_settings", Context.MODE_PRIVATE)
        val isDarkTheme = prefs.getBoolean("dark_theme", false)

        setContent {
            // Создаём состояние, которое можно менять
            var darkTheme by remember { mutableStateOf(isDarkTheme) }

            // Слушаем изменения темы (через SharedPreferences)
            LaunchedEffect(Unit) {
                // Каждые 500мс проверяем настройки (простой способ для студентки)
                // В идеале использовать Flow, но для простоты так
                while (true) {
                    val newValue = prefs.getBoolean("dark_theme", false)
                    if (newValue != darkTheme) {
                        darkTheme = newValue
                    }
                    kotlinx.coroutines.delay(500)
                }
            }

            FinAccTheme(darkTheme = darkTheme) {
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