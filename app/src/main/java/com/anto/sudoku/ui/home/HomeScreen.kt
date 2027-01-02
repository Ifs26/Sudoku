package com.anto.sudoku.ui.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import com.Anto.sudoku.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

private val BackgroundColor = Color(0xFFD6C6EA)
private val PrimaryColor = Color(0xFF6450A1)
private val MenuButtonHorizontalPadding = 14.dp
private const val EdgeMarginMillimeters = 50f
private const val MillimetersPerInch = 25.4f

private data class MenuOption(
    val title: String,
    val subtitle: String,
    val route: String
)

@Composable
private fun MenuButton(
    option: MenuOption,
    titleStyle: TextStyle,
    subtitleStyle: TextStyle,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PrimaryColor,
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(horizontal = MenuButtonHorizontalPadding)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = option.title,
                style = titleStyle
            )

            Text(
                text = option.subtitle,
                style = subtitleStyle
            )
        }
    }
}

@Composable
private fun Modifier.slideMenu(
    visible: Boolean,
    distance: Dp,
    enterDelay: Int = 0
): Modifier {
    val offset by animateDpAsState(
        targetValue = if (visible) 0.dp else distance,
        animationSpec = tween(
            durationMillis = 400,
            delayMillis = if (visible) enterDelay else 0,
            easing = FastOutSlowInEasing
        ),
        label = "MenuSlide"
    )

    return graphicsLayer {
        translationX = offset.toPx()
    }
}

private fun Modifier.fadeEdges(
    state: LazyListState,
    fadeHeight: Dp
): Modifier {
    return this
        .graphicsLayer {
            compositingStrategy = CompositingStrategy.Offscreen
        }
        .drawWithContent {
            drawContent()

            val fade = (fadeHeight.toPx() / size.height)
                .coerceIn(0f, 0.5f)

            drawRect(
                brush = Brush.verticalGradient(
                    0f to if (state.canScrollBackward)
                        Color.Transparent else Color.Black,

                    fade to Color.Black,

                    (1f - fade) to Color.Black,

                    1f to if (state.canScrollForward)
                        Color.Transparent else Color.Black
                ),
                blendMode = BlendMode.DstIn
            )
        }
}

@Composable
fun HomeScreen(
    name: String = "Antonella",
    onNavigate: (String) -> Unit
) {
    val options = listOf(
        MenuOption("Continuar", "Retoma tu partida", "continue"),
        MenuOption("Partida rápida", "Elegiré por vos", "quick"),
        MenuOption("Nueva partida", "Elige tranquilamente", "game"),
        MenuOption("Estadísticas", "Consulta tu progreso", "statistics"),
        MenuOption("Configuración", "Personaliza tu experiencia", "settings")
    )

    val labelStyle = MaterialTheme.typography.labelLarge
    val titleStyle = labelStyle.copy(fontSize = 21.sp, fontWeight = FontWeight.Normal)
    val subtitleStyle = labelStyle.copy(fontSize = 12.sp)
    val textMeasurer = rememberTextMeasurer(cacheSize = options.size * 2 + 4)
    val widestLabelPx = options.maxOf { option ->
        val titleWidth = textMeasurer.measure(
            text = AnnotatedString(option.title),
            style = titleStyle,
            softWrap = false
        ).size.width
        val subtitleWidth = textMeasurer.measure(
            text = AnnotatedString(option.subtitle),
            style = subtitleStyle,
            softWrap = false
        ).size.width
        maxOf(titleWidth, subtitleWidth)
    }
    val buttonWidth = with(LocalDensity.current) {
        (widestLabelPx + 2 * MenuButtonHorizontalPadding.roundToPx()).toDp()
            .coerceAtLeast(ButtonDefaults.MinWidth)
    }

    val isPreview = LocalInspectionMode.current
    var visible by remember { mutableStateOf(isPreview) }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val hour by produceState(
        initialValue = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    ) {
        while (true) {
            delay(60_000L - System.currentTimeMillis() % 60_000L)
            value = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        }
    }
    val greeting = when (hour) {
        in 6 until 12 -> R.string.home_greeting_morning
        in 12 until 20 -> R.string.home_greeting_afternoon
        else -> R.string.home_greeting_night
    }

    val greetingText = stringResource(greeting, name)
    val greetingStyle = LocalTextStyle.current.copy(
        fontSize = 42.sp,
        lineHeight = 55.sp,
        fontWeight = FontWeight.ExtraBold
    )
    val widestGreetingWordPx = greetingText.split(' ', '\n', '\t').maxOf { word ->
        textMeasurer.measure(
            text = AnnotatedString(word),
            style = greetingStyle,
            softWrap = false
        ).size.width
    }
    val horizontalDpi = LocalResources.current.displayMetrics.xdpi
    val density = LocalDensity.current
    val requestedMargin = with(density) {
        (EdgeMarginMillimeters * horizontalDpi / MillimetersPerInch).toDp()
    }
    val minimumContentWidth = maxOf(buttonWidth, with(density) { widestGreetingWordPx.toDp() })

    LaunchedEffect(Unit) {
        visible = true
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .clipToBounds()
    ) {
        val screenWidth = maxWidth
        val edgeMargin = requestedMargin.coerceAtMost(
            (screenWidth / 2 - minimumContentWidth).coerceAtLeast(0.dp)
        )
        val buttonHeight = (maxHeight * 0.10f).coerceIn(54.dp, 76.dp)
        val spacing = 20.dp

        val menuHeight = buttonHeight * 3 + spacing * 4

        // Saludo
        Text(
            text = greetingText,
            color = PrimaryColor,
            style = greetingStyle,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(
                    start = edgeMargin,
                    top = maxHeight * 0.14f
                )
                .slideMenu(visible, -screenWidth)
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .fillMaxWidth()
                .padding(
                    end = edgeMargin,
                    bottom = maxHeight * 0.10f
                )
                .height(menuHeight)
                .fadeEdges(listState, 40.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            itemsIndexed(options) { index, option ->

                MenuButton(
                    option = option,
                    titleStyle = titleStyle,
                    subtitleStyle = subtitleStyle,
                    modifier = Modifier
                        .width(buttonWidth)
                        .height(buttonHeight)
                        .slideMenu(
                            visible = visible,
                            distance = screenWidth,
                            enterDelay = index * 100
                        ),
                    onClick = {
                        if (visible) {
                            visible = false

                            scope.launch {
                                delay(450)
                                onNavigate(option.route)
                            }
                        }
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen(name = "Antonella") {}
}