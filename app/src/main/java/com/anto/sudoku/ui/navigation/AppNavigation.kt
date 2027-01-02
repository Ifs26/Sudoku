package com.anto.sudoku.ui.navigation

import androidx.compose.runtime.*
import androidx.compose.material3.Text
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.anto.sudoku.ui.home.HomeScreen

@Composable
fun AppNavigation() {
    val backStack = remember { mutableStateListOf("home") }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { route ->
            NavEntry(route) {
                when (route) {
                    // faltan elementos
                    "home" -> HomeScreen { backStack.add(it) }
                    "game" -> Text("Nueva partida")
                    "statistics" -> Text("Estadísticas")
                    "settings" -> Text("Configuración")
                }
            }
        }
    )
}

/*@Preview(showBackground = true)
@Composable
fun AppNavigationPreview() {
    AppNavigation()
}*/