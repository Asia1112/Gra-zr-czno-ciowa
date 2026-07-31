package com.example.spostrzegawczo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import kotlin.math.sqrt
import kotlin.random.Random
import androidx.compose.ui.unit.IntOffset

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            IconGameWithDifficulty()
        }
    }
}

@Composable
fun IconGameWithDifficulty() {
    var selectedCount by remember { mutableStateOf<Int?>(null) }

    if (selectedCount == null) {
        DifficultySelector(onSelect = { selectedCount = it })
    } else {
        MovingIconsGame(iconCount = selectedCount!!) {
            selectedCount = null
        }
    }
}

@Composable
fun DifficultySelector(onSelect: (Int) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAF3E0))
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Wybierz poziom trudności:", fontSize = 24.sp)
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = { onSelect(3) }, modifier = Modifier.fillMaxWidth()) {
            Text("Łatwy (3 ikony)")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = { onSelect(6) }, modifier = Modifier.fillMaxWidth()) {
            Text("Średni (6 ikon)")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = { onSelect(9) }, modifier = Modifier.fillMaxWidth()) {
            Text("Trudny (9 ikon)")
        }
    }
}

@Composable
fun MovingIconsGame(iconCount: Int, onRestartToMenu: () -> Unit) {
    val allIcons = listOf("🍎", "🍌", "🍇", "🍉", "🍍", "🥝", "🍒", "🍑", "🍓")
    val iconSizeDp = 80.dp
    val safeZoneDp = 150.dp

    var icons by remember { mutableStateOf(allIcons.shuffled().take(iconCount)) }
    var target by remember { mutableStateOf(icons.random()) }
    var positions by remember { mutableStateOf(List(iconCount) { Offset.Zero }) }
    var score by remember { mutableStateOf(0) }
    var lives by remember { mutableStateOf(3) }
    var gameOver by remember { mutableStateOf(false) }
    var movementEnabled by remember { mutableStateOf(false) }
    var movementDelayMs by remember { mutableStateOf(1500L) }

    // Start ruchu po 10s
    LaunchedEffect(Unit) {
        delay(10_000)
        movementEnabled = true
    }

    // Przyspieszanie co 10s
    LaunchedEffect(movementEnabled) {
        while (movementEnabled && !gameOver) {
            delay(10_000)
            movementDelayMs = (movementDelayMs * 0.75).toLong().coerceAtLeast(300L)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAF3E0))
    ) {
        val maxWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
        val maxHeightPx = with(LocalDensity.current) { maxHeight.toPx() }
        val iconSizePx = with(LocalDensity.current) { iconSizeDp.toPx() }
        val safeZonePx = with(LocalDensity.current) { safeZoneDp.toPx() }

        LaunchedEffect(Unit) {
            positions = generateNonOverlappingPositions(
                iconCount, maxWidthPx, maxHeightPx, iconSizePx, safeZonePx
            )
        }

        LaunchedEffect(movementEnabled) {
            while (movementEnabled && !gameOver) {
                delay(movementDelayMs)
                positions = generateNonOverlappingPositions(
                    iconCount, maxWidthPx, maxHeightPx, iconSizePx, safeZonePx
                )
            }
        }

        // Pasek celu
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(safeZoneDp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Kliknij obrazek:", fontSize = 22.sp)
            Text(text = target, fontSize = 56.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Punkty: $score    Życia: $lives", fontSize = 18.sp)
        }

        // Ikony
        icons.forEachIndexed { index, icon ->
            val offset = positions.getOrElse(index) { Offset.Zero }

            Box(
                modifier = Modifier
                    .offset { IntOffset(offset.x.toInt(), offset.y.toInt()) }
                    .size(iconSizeDp)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        if (icon == target) {
                            score++
                        } else {
                            lives--
                            if (lives <= 0) gameOver = true
                        }
                        target = icons.random()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 40.sp)
            }
        }

        // Przycisk „Wróć do menu” widoczny zawsze
        if (!gameOver) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(onClick = onRestartToMenu) {
                    Text("Wróć do menu")
                }
            }
        }

        // Ekran końcowy
        if (gameOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎮 KONIEC GRY", color = Color.White, fontSize = 28.sp)
                    Text("Wynik: $score", color = Color.White, fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = {
                        icons = allIcons.shuffled().take(iconCount)
                        target = icons.random()
                        score = 0
                        lives = 3
                        gameOver = false
                        movementEnabled = false
                        movementDelayMs = 1500L
                        positions = generateNonOverlappingPositions(
                            iconCount, maxWidthPx, maxHeightPx, iconSizePx, safeZonePx
                        )
                    }) {
                        Text("Zagraj ponownie")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = onRestartToMenu) {
                        Text("Wróć do menu")
                    }
                }
            }
        }
    }
}

// Funkcje pomocnicze
fun generateRandomOffsetPx(
    maxWidthPx: Float,
    maxHeightPx: Float,
    iconSizePx: Float,
    safeZonePx: Float
): Offset {
    val x = Random.nextFloat() * (maxWidthPx - iconSizePx)
    val y = Random.nextFloat() * (maxHeightPx - iconSizePx - safeZonePx) + safeZonePx
    return Offset(x, y)
}

fun generateNonOverlappingPositions(
    count: Int,
    maxWidth: Float,
    maxHeight: Float,
    iconSize: Float,
    safeZone: Float,
    minDistance: Float = 100f
): List<Offset> {
    val positions = mutableListOf<Offset>()
    val maxAttempts = 1000

    repeat(count) {
        var position: Offset
        var attempts = 0
        do {
            position = generateRandomOffsetPx(maxWidth, maxHeight, iconSize, safeZone)
            attempts++
        } while (
            positions.any { existing ->
                val dx = existing.x - position.x
                val dy = existing.y - position.y
                val distance = sqrt(dx * dx + dy * dy)
                distance < minDistance
            } && attempts < maxAttempts
        )
        positions.add(position)
    }
    return positions
}
