package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.LevelCatalog
import com.example.engine.Match3Engine
import com.example.model.BoosterType
import com.example.model.GridPos
import com.example.model.ObstacleType
import com.example.model.PlayerSaveState
import com.example.ui.components.CartoonCard
import com.example.ui.components.CircleIconButton
import com.example.ui.components.FruitMiniIcon
import com.example.ui.components.JuicyButton
import com.example.ui.components.ObstacleMiniIcon
import com.example.ui.components.StarRow
import com.example.ui.components.StatPill
import com.example.ui.components.TagBadge
import com.example.ui.components.drawTileVisual
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.BerryPrimaryDark
import com.example.ui.theme.BoardCellDark
import com.example.ui.theme.BoardCellLight
import com.example.ui.theme.BoardFrameInner
import com.example.ui.theme.BoardFrameOuter
import com.example.ui.theme.OrchardGreen
import com.example.ui.theme.OrchardGreenDark
import com.example.ui.theme.SkyAqua
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldDark
import com.example.ui.theme.WarmBrownMuted
import com.example.ui.theme.WarmBrownText
import com.example.viewmodel.GameplayStatus
import com.example.viewmodel.GameplayUiState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameplayScreen(
    state: GameplayUiState,
    saveState: PlayerSaveState,
    onCellTapped: (GridPos) -> Unit,
    onCellSwiped: (GridPos, Int, Int) -> Unit,
    onPause: (Boolean) -> Unit,
    onRestart: () -> Unit,
    onNextLevel: (Int) -> Unit,
    onQuitToMap: (Int) -> Unit,
    onUseBooster: (BoosterType) -> Unit,
    onContinueMoves: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onDismissNotice: () -> Unit
) {
    val world = remember(state.levelConfig.worldId) {
        LevelCatalog.getWorld(state.levelConfig.worldId)
    }
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.hapticsPulseKey) {
        if (state.hapticsPulseKey > 0 && saveState.hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    LaunchedEffect(state.userNotice) {
        val msg = state.userNotice
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onDismissNotice()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "boardPulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulsePhase"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("gameplay_screen")
    ) {
        Image(
            painter = painterResource(id = world.backdropRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x99121B28),
                            world.cardGradientEnd.copy(alpha = 0.48f),
                            Color(0xAA0F1622)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .widthIn(max = 540.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Top Controls Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircleIconButton(
                    onClick = { onPause(true) },
                    modifier = Modifier.testTag("pause_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pause,
                        contentDescription = "Pause Game",
                        tint = Color.White
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TagBadge(
                        text = "LEVEL ${state.levelConfig.levelNumber}",
                        backgroundColor = SunnyGold,
                        textColor = WarmBrownText
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = world.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }

                StatPill(
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = "Coins",
                            tint = SunnyGold,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    value = saveState.coins.toString()
                )
            }

            Spacer(Modifier.height(6.dp))

            // 2. Moves, Objectives & Score HUD Card
            GameplayHudCard(
                state = state,
                highContrast = saveState.highContrastEnabled
            )

            Spacer(Modifier.height(6.dp))

            // 3. Hammer instruction or Combo banner slot
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    state.hammerModeActive -> {
                        TagBadge(
                            text = stringResource(R.string.hammer_hint),
                            backgroundColor = SunnyGold,
                            textColor = WarmBrownText
                        )
                    }
                    state.shuffleBannerVisible -> {
                        TagBadge(
                            text = "Shuffling Fruits!",
                            backgroundColor = SkyAqua,
                            textColor = Color.White
                        )
                    }
                    state.comboText != null -> {
                        TagBadge(
                            text = state.comboText,
                            backgroundColor = BerryPrimary,
                            textColor = Color.White
                        )
                    }
                }
            }

            // 4. Responsive 8x8 Puzzle Board
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                val boardSide = minOf(maxWidth, maxHeight)
                Match3BoardView(
                    state = state,
                    pulse = pulse,
                    highContrast = saveState.highContrastEnabled,
                    onCellTapped = onCellTapped,
                    onCellSwiped = onCellSwiped,
                    modifier = Modifier
                        .size(boardSide)
                        .testTag("match3_board")
                )
            }

            Spacer(Modifier.height(6.dp))

            // 5. Bottom Boosters Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InGameBoosterButton(
                    type = BoosterType.HAMMER,
                    ownedCount = saveState.hammerCount,
                    isActive = state.hammerModeActive,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Construction,
                            contentDescription = "Magic Hammer",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    onClick = { onUseBooster(BoosterType.HAMMER) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("booster_hammer")
                )

                InGameBoosterButton(
                    type = BoosterType.SHUFFLE,
                    ownedCount = saveState.shuffleCount,
                    isActive = false,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Shuffle Board",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    onClick = { onUseBooster(BoosterType.SHUFFLE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("booster_shuffle")
                )

                InGameBoosterButton(
                    type = BoosterType.EXTRA_MOVES,
                    ownedCount = saveState.extraMovesCount,
                    isActive = false,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.AddCircle,
                            contentDescription = "+5 Moves",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    onClick = { onUseBooster(BoosterType.EXTRA_MOVES) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("booster_extra_moves")
                )
            }
        }

        // Pause Dialog
        if (state.isPaused && state.status is GameplayStatus.Playing) {
            PauseGameDialog(
                soundEnabled = saveState.soundEnabled,
                musicEnabled = saveState.musicEnabled,
                onToggleSound = onToggleSound,
                onToggleMusic = onToggleMusic,
                onResume = { onPause(false) },
                onRestart = onRestart,
                onQuit = { onQuitToMap(state.levelConfig.worldId) }
            )
        }

        // Win Dialog
        val won = state.status as? GameplayStatus.Won
        if (won != null) {
            LevelCompleteDialog(
                levelNumber = state.levelConfig.levelNumber,
                score = state.score,
                stars = won.starsEarned,
                coinsEarned = won.coinsEarned,
                hasNextLevel = state.levelConfig.levelNumber < 300,
                onNextLevel = { onNextLevel(state.levelConfig.levelNumber + 1) },
                onReplay = onRestart,
                onMap = { onQuitToMap(state.levelConfig.worldId) }
            )
        }

        // Lose Dialog
        if (state.status is GameplayStatus.Lost) {
            LevelFailedDialog(
                coins = saveState.coins,
                extraMovesOwned = saveState.extraMovesCount,
                onContinueMoves = onContinueMoves,
                onRetry = onRestart,
                onMap = { onQuitToMap(state.levelConfig.worldId) }
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp)
        )
    }
}

@Composable
private fun GameplayHudCard(
    state: GameplayUiState,
    highContrast: Boolean
) {
    val cfg = state.levelConfig
    val lowMoves = state.movesLeft <= 5
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, shape)
            .clip(shape)
            .background(Color(0xEEFFF7E2))
            .border(2.dp, SunnyGoldDark.copy(alpha = 0.7f), shape)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Moves Counter Box
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (lowMoves) BerryPrimary else OrchardGreen)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("moves_counter"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.moves_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Text(
                    text = state.movesLeft.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
            }

            // Objectives & Score Bar
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    cfg.goal.fruitTargets.forEach { (fruit, target) ->
                        val have = state.collectedFruits[fruit] ?: 0
                        val done = have >= target
                        GoalChip(
                            icon = {
                                FruitMiniIcon(
                                    fruit = fruit,
                                    size = 20.dp,
                                    highContrast = highContrast
                                )
                            },
                            progressText = "${have.coerceAtMost(target)}/$target",
                            done = done
                        )
                    }
                    if (cfg.goal.iceTarget > 0) {
                        val done = state.iceCleared >= cfg.goal.iceTarget
                        GoalChip(
                            icon = { ObstacleMiniIcon(obstacle = ObstacleType.ICE_2, size = 20.dp) },
                            progressText = "${state.iceCleared.coerceAtMost(cfg.goal.iceTarget)}/${cfg.goal.iceTarget}",
                            done = done
                        )
                    }
                    if (cfg.goal.crateTarget > 0) {
                        val done = state.cratesCleared >= cfg.goal.crateTarget
                        GoalChip(
                            icon = { ObstacleMiniIcon(obstacle = ObstacleType.CRATE, size = 20.dp) },
                            progressText = "${state.cratesCleared.coerceAtMost(cfg.goal.crateTarget)}/${cfg.goal.crateTarget}",
                            done = done
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val maxStarScore = cfg.starThresholds.third.coerceAtLeast(1)
                    val scoreProgress = (state.score.toFloat() / maxStarScore).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { scoreProgress },
                        modifier = Modifier
                            .weight(1f)
                            .height(9.dp)
                            .clip(RoundedCornerShape(50)),
                        color = BerryPrimary,
                        trackColor = Color(0xFFE6D4B3)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${state.score} / ${cfg.goal.targetScore}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = WarmBrownText,
                        modifier = Modifier.testTag("score_display")
                    )
                }
            }
        }
    }
}

@Composable
private fun GoalChip(
    icon: @Composable () -> Unit,
    progressText: String,
    done: Boolean
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (done) Color(0xFFD0F5D6) else Color(0xFFF3E2C1))
            .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(Modifier.width(4.dp))
        if (done) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Goal complete",
                tint = OrchardGreenDark,
                modifier = Modifier.size(16.dp)
            )
        } else {
            Text(
                text = progressText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = WarmBrownText
            )
        }
    }
}

@Composable
private fun Match3BoardView(
    state: GameplayUiState,
    pulse: Float,
    highContrast: Boolean,
    onCellTapped: (GridPos) -> Unit,
    onCellSwiped: (GridPos, Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val swapAnim by animateFloatAsState(
        targetValue = if (state.swappingPair != null) 1f else 0f,
        animationSpec = spring(),
        label = "swapProgress"
    )
    val clearAnim by animateFloatAsState(
        targetValue = if (state.clearingPositions.isNotEmpty()) 1f else 0f,
        animationSpec = tween(durationMillis = 190),
        label = "clearProgress"
    )

    var burstAnimTarget by remember { mutableFloatStateOf(0f) }
    val burstProgress by animateFloatAsState(
        targetValue = burstAnimTarget,
        animationSpec = tween(durationMillis = 220),
        label = "burstAnim"
    )
    LaunchedEffect(state.particleBursts) {
        burstAnimTarget = if (state.particleBursts.isNotEmpty()) 1f else 0f
    }

    val frameShape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .shadow(12.dp, frameShape)
            .clip(frameShape)
            .background(BoardFrameOuter)
            .border(4.dp, BoardFrameInner, frameShape)
            .padding(6.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .pointerInput(state.isBusy, state.isPaused, state.hammerModeActive, state.status) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val cellW = size.width / Match3Engine.BOARD_SIZE.toFloat()
                        val cellH = size.height / Match3Engine.BOARD_SIZE.toFloat()
                        val startCol = (down.position.x / cellW).toInt().coerceIn(0, 7)
                        val startRow = (down.position.y / cellH).toInt().coerceIn(0, 7)
                        val startPos = GridPos(startRow, startCol)
                        val threshold = minOf(cellW, cellH) * 0.28f
                        var swiped = false

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                if (!swiped) {
                                    onCellTapped(startPos)
                                }
                                break
                            }
                            if (!swiped) {
                                val dx = change.position.x - down.position.x
                                val dy = change.position.y - down.position.y
                                if (abs(dx) > threshold || abs(dy) > threshold) {
                                    swiped = true
                                    change.consume()
                                    if (abs(dx) >= abs(dy)) {
                                        onCellSwiped(startPos, 0, if (dx > 0) 1 else -1)
                                    } else {
                                        onCellSwiped(startPos, if (dy > 0) 1 else -1, 0)
                                    }
                                }
                            }
                        }
                    }
                }
        ) {
            val n = Match3Engine.BOARD_SIZE
            val cellSize = size.width / n
            val grid = state.grid

            // Draw checkerboard cells
            for (r in 0 until n) {
                for (c in 0 until n) {
                    val isEven = (r + c) % 2 == 0
                    val pos = GridPos(r, c)
                    val topLeft = Offset(c * cellSize, r * cellSize)
                    drawRoundRect(
                        color = if (isEven) BoardCellLight else BoardCellDark,
                        topLeft = Offset(topLeft.x + 1.5f, topLeft.y + 1.5f),
                        size = Size(cellSize - 3f, cellSize - 3f),
                        cornerRadius = CornerRadius(cellSize * 0.16f, cellSize * 0.16f)
                    )

                    // Highlight selected or hint cell
                    val isSelected = state.selectedPos == pos
                    val isHint = state.hintPair?.let { it.first == pos || it.second == pos } == true
                    if (isSelected || isHint) {
                        val ringColor = if (isSelected) SunnyGold else Color(0xFF80FFEA)
                        val alpha = if (isSelected) 0.95f else (0.4f + 0.55f * sin(pulse * 2f * PI).toFloat())
                        drawRoundRect(
                            color = ringColor.copy(alpha = alpha),
                            topLeft = Offset(topLeft.x + 3f, topLeft.y + 3f),
                            size = Size(cellSize - 6f, cellSize - 6f),
                            cornerRadius = CornerRadius(cellSize * 0.18f, cellSize * 0.18f),
                            style = Stroke(width = cellSize * 0.08f)
                        )
                    }
                }
            }

            // Draw fruits & obstacles
            for (r in 0 until n) {
                for (c in 0 until n) {
                    val cell = grid.getOrNull(r)?.getOrNull(c) ?: continue
                    val pos = GridPos(r, c)

                    var dx = 0f
                    var dy = 0f
                    val swapping = state.swappingPair
                    if (swapping != null) {
                        if (swapping.first == pos) {
                            dx = (swapping.second.col - swapping.first.col) * cellSize * swapAnim
                            dy = (swapping.second.row - swapping.first.row) * cellSize * swapAnim
                        } else if (swapping.second == pos) {
                            dx = (swapping.first.col - swapping.second.col) * cellSize * swapAnim
                            dy = (swapping.first.row - swapping.second.row) * cellSize * swapAnim
                        }
                    }

                    val isClearing = pos in state.clearingPositions
                    val tileScale = when {
                        isClearing -> (1f - clearAnim * 0.85f).coerceAtLeast(0.05f)
                        state.selectedPos == pos -> 1.1f
                        else -> 1f
                    }

                    val cellCenter = Offset(c * cellSize + cellSize / 2f + dx, r * cellSize + cellSize / 2f + dy)
                    withTransform({
                        translate(left = c * cellSize + dx, top = r * cellSize + dy)
                        scale(scaleX = tileScale, scaleY = tileScale, pivot = Offset(cellSize / 2f, cellSize / 2f))
                    }) {
                        // Draw inside cellSize x cellSize local bounds via drawTileVisual
                        drawTileInBounds(
                            cellSize = cellSize,
                            fruit = cell.tile?.fruit,
                            special = cell.tile?.special ?: com.example.model.SpecialType.NONE,
                            obstacle = cell.obstacle,
                            pulse = pulse,
                            highContrast = highContrast
                        )
                    }

                    // Keep unused val reference clean
                    @Suppress("UNUSED_EXPRESSION")
                    cellCenter
                }
            }

            // Draw Particle Bursts on Cleared Tiles
            if (state.particleBursts.isNotEmpty()) {
                val p = burstProgress.coerceIn(0f, 1f)
                val alpha = (1f - p).coerceIn(0f, 1f)
                state.particleBursts.forEach { burst ->
                    val cx = burst.pos.col * cellSize + cellSize / 2f
                    val cy = burst.pos.row * cellSize + cellSize / 2f
                    for (k in 0 until 6) {
                        val angle = (k * 60.0 + burst.id * 19.0) * PI / 180.0
                        val dist = cellSize * (0.18f + 0.55f * p)
                        val px = cx + (cos(angle) * dist).toFloat()
                        val py = cy + (sin(angle) * dist).toFloat()
                        drawCircle(
                            color = burst.color.copy(alpha = alpha),
                            radius = cellSize * 0.10f * (1f - p * 0.5f),
                            center = Offset(px, py)
                        )
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawTileInBounds(
    cellSize: Float,
    fruit: com.example.model.FruitType?,
    special: com.example.model.SpecialType,
    obstacle: ObstacleType,
    pulse: Float,
    highContrast: Boolean
) {
    // DrawScope.size is the canvas size; scale drawing helper to fit cellSize cleanly
    val scaleFactor = cellSize / size.width
    withTransform({
        scale(scaleX = scaleFactor, scaleY = scaleFactor, pivot = Offset.Zero)
    }) {
        drawTileVisual(
            fruit = fruit,
            special = special,
            obstacle = obstacle,
            pulse = pulse,
            highContrast = highContrast
        )
    }
}

@Composable
private fun InGameBoosterButton(
    type: BoosterType,
    ownedCount: Int,
    isActive: Boolean,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    val bgBrush = if (isActive) {
        Brush.verticalGradient(listOf(SunnyGold, SunnyGoldDark))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF49306B), Color(0xFF2B1B42)))
    }
    Box(
        modifier = modifier
            .height(54.dp)
            .shadow(6.dp, shape)
            .clip(shape)
            .background(bgBrush)
            .border(
                width = if (isActive) 2.5.dp else 1.5.dp,
                color = if (isActive) Color.White else SunnyGold.copy(alpha = 0.6f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            icon()
            Spacer(Modifier.width(6.dp))
            Column {
                Text(
                    text = when (type) {
                        BoosterType.HAMMER -> "Hammer"
                        BoosterType.SHUFFLE -> "Shuffle"
                        BoosterType.EXTRA_MOVES -> "+5 Moves"
                        else -> type.title
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isActive) WarmBrownText else Color.White,
                    maxLines = 1
                )
                Text(
                    text = if (ownedCount > 0) "x$ownedCount" else "${type.coinCost}c",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isActive) WarmBrownText else SunnyGold
                )
            }
        }
    }
}

@Composable
private fun PauseGameDialog(
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onQuit: () -> Unit
) {
    Dialog(onDismissRequest = onResume) {
        CartoonCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pause_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.paused_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmBrownText
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = BerryPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.sound_effects), color = WarmBrownText)
                    }
                    Switch(checked = soundEnabled, onCheckedChange = onToggleSound)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = OrchardGreen)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.background_music), color = WarmBrownText)
                    }
                    Switch(checked = musicEnabled, onCheckedChange = onToggleMusic)
                }

                JuicyButton(
                    onClick = onResume,
                    topColor = OrchardGreen,
                    bottomColor = OrchardGreenDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("resume_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.resume), style = MaterialTheme.typography.titleLarge, color = Color.White)
                }

                JuicyButton(
                    onClick = onRestart,
                    topColor = SunnyGold,
                    bottomColor = SunnyGoldDark,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = WarmBrownText)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.restart), style = MaterialTheme.typography.titleMedium, color = WarmBrownText)
                }

                JuicyButton(
                    onClick = onQuit,
                    topColor = BerryPrimary,
                    bottomColor = BerryPrimaryDark,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Map, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.quit_to_map), style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun LevelCompleteDialog(
    levelNumber: Int,
    score: Int,
    stars: Int,
    coinsEarned: Int,
    hasNextLevel: Boolean,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onMap: () -> Unit
) {
    Dialog(onDismissRequest = {}) {
        CartoonCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("level_complete_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TagBadge(
                    text = "LEVEL $levelNumber CLEARED!",
                    backgroundColor = OrchardGreen,
                    textColor = Color.White
                )
                Text(
                    text = stringResource(R.string.level_complete),
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmBrownText,
                    textAlign = TextAlign.Center
                )
                StarRow(earnedStars = stars, starSize = 42)
                Text(
                    text = "Final Score: $score",
                    style = MaterialTheme.typography.titleLarge,
                    color = BerryPrimaryDark
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFFFEDC2))
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = SunnyGoldDark)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "+$coinsEarned Coins Earned!",
                        style = MaterialTheme.typography.titleMedium,
                        color = WarmBrownText
                    )
                }

                if (hasNextLevel) {
                    JuicyButton(
                        onClick = onNextLevel,
                        topColor = OrchardGreen,
                        bottomColor = OrchardGreenDark,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("next_level_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.next_level), style = MaterialTheme.typography.titleLarge, color = Color.White)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    JuicyButton(
                        onClick = onReplay,
                        topColor = SunnyGold,
                        bottomColor = SunnyGoldDark,
                        contentPadding = PaddingValues(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Replay", style = MaterialTheme.typography.labelLarge, color = WarmBrownText)
                    }
                    JuicyButton(
                        onClick = onMap,
                        topColor = BerryPrimary,
                        bottomColor = BerryPrimaryDark,
                        contentPadding = PaddingValues(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Map", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelFailedDialog(
    coins: Int,
    extraMovesOwned: Int,
    onContinueMoves: () -> Unit,
    onRetry: () -> Unit,
    onMap: () -> Unit
) {
    val canContinue = extraMovesOwned > 0 || coins >= 80
    Dialog(onDismissRequest = {}) {
        CartoonCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("level_failed_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.level_failed),
                    style = MaterialTheme.typography.headlineMedium,
                    color = BerryPrimaryDark
                )
                Text(
                    text = "Almost there! Add +5 moves or give it another try.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmBrownMuted,
                    textAlign = TextAlign.Center
                )

                JuicyButton(
                    onClick = onContinueMoves,
                    topColor = OrchardGreen,
                    bottomColor = OrchardGreenDark,
                    enabled = canContinue,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (extraMovesOwned > 0) "Continue (+5 Moves • Owned)" else "Continue (+5 Moves • 80 Coins)",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }

                JuicyButton(
                    onClick = onRetry,
                    topColor = SunnyGold,
                    bottomColor = SunnyGoldDark,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = WarmBrownText)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.try_again), style = MaterialTheme.typography.titleLarge, color = WarmBrownText)
                }

                JuicyButton(
                    onClick = onMap,
                    topColor = BerryPrimary,
                    bottomColor = BerryPrimaryDark,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.quit_to_map), style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
            }
        }
    }
}
