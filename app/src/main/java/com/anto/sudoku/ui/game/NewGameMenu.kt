package com.anto.sudoku.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anto.sudoku.ui.components.AnimatedMenuItem
import com.anto.sudoku.ui.components.SlideDirection
import com.anto.sudoku.ui.home.HomeScreen
import kotlinx.coroutines.delay

@Composable
fun NewGameMenu(
playerName: String = "Nombre",
onNavigate: (String) -> Unit
) {
    val backgroundColor = Color(0xFF604C9B)
    val textColor = Color(0xFFE8AC89)

    val animationDuration = 450
    val itemDelay = 120

    var visible by remember { mutableStateOf(false) }
    var selectedRoute by remember { mutableStateOf<String?>(null) }

    val options = listOf(
        "Desafío diario" to "settings",
        "Clásico" to "classic",
        "Evento" to "achievements",
        "Variantes" to "sum",
    )

    // Animación de entrada.
    LaunchedEffect(Unit) {
        visible = true
    }

    // Animación de salida y navegación.
    LaunchedEffect(selectedRoute) {
        selectedRoute?.let { route ->
            visible = false

            delay(animationDuration.toLong())

            onNavigate(route)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .clipToBounds()
    ) {
        val screenHeight = maxHeight
        val horizontalMargin = maxWidth * 0.13f

        // Saludo.
        AnimatedMenuItem(
            visible = visible,
            direction = SlideDirection.LEFT,
            durationMillis = animationDuration,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(
                    start = horizontalMargin,
                    top = screenHeight * 0.09f
                )
        ) {
            Text(
                text = "Modo de juego",
                color = textColor,
                fontSize = 40.sp,
                fontWeight = FontWeight.Light,
                lineHeight = 58.sp,
                textAlign = TextAlign.Start
            )
        }

        // Menú principal.
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(
                    top = screenHeight * 0.33f,
                    end = horizontalMargin
                ),
            horizontalAlignment = Alignment.End
        ) {
            options.forEachIndexed { index, (label, route) ->

                Box(
                    modifier = Modifier
                        .height(screenHeight * 0.10f),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    AnimatedMenuItem(
                        visible = visible,
                        direction = SlideDirection.RIGHT,
                        delayMillis = (index + 1) * itemDelay,
                        durationMillis = animationDuration
                    ) {
                        TextButton(
                            onClick = {
                                if (selectedRoute == null) {
                                    selectedRoute = route
                                }
                            },
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = textColor
                            )
                        ) {
                            Text(
                                text = label,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Light,
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    widthDp = 360,
    heightDp = 780
)
@Composable
fun HomeScreenPreview() {
    NewGameMenu(
        playerName = "Antonella",
        onNavigate = {}
    )
}