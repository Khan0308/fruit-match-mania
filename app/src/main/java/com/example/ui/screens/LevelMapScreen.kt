package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.LevelCatalog
import com.example.model.BoosterType
import com.example.model.LevelConfig
import com.example.model.ObstacleType
import com.example.model.PlayerSaveState
import com.example.ui.components.CartoonCard
import com.example.ui.components.CircleIconButton
import com.example.ui.components.CoinStarBar
import com.example.ui.components.FruitMiniIcon
import com.example.ui.components.JuicyButton
import com.example.ui.components.ObstacleMiniIcon
import com.example.ui.components.StarRow
import com.example.ui.components.TagBadge
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.BerryPrimaryDark
import com.example.ui.theme.OrchardGreen
import com.example.ui.theme.OrchardGreenDark
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.WarmBrownMuted
import com.example.ui.theme.WarmBrownText

@Composable
fun LevelMapScreen(
    worldId: Int,
    saveState: PlayerSaveState,
    onBack: () -> Unit,
    onStartLevel: (levelNumber: Int, useStartRocket: Boolean, useStartBomb: Boolean) -> Unit,
    onBuyBooster: (BoosterType) -> Unit
) {
    val world = remember(worldId) { LevelCatalog.getWorld(worldId) }
    val levelNumbers = remember(worldId) { (world.levelStart..world.levelEnd).toList() }
    var selectedLevel by remember { mutableStateOf<LevelConfig?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("level_map_screen")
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
                            world.cardGradientEnd.copy(alpha = 0.55f),
                            Color(0xAA101720)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    CircleIconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("level_map_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = world.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Levels ${world.levelStart} - ${world.levelEnd}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
                CoinStarBar(coins = saveState.coins, stars = saveState.totalStars)
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 72.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(levelNumbers, key = { it }) { lvl ->
                    val unlocked = lvl <= saveState.unlockedLevel
                    val stars = saveState.levelStars[lvl] ?: 0
                    val isCurrent = lvl == saveState.unlockedLevel
                    LevelNodeTile(
                        levelNumber = lvl,
                        unlocked = unlocked,
                        isCurrent = isCurrent,
                        stars = stars,
                        accentColor = world.primaryColor,
                        onClick = {
                            if (unlocked) {
                                selectedLevel = LevelCatalog.getLevel(lvl)
                            }
                        }
                    )
                }
            }
        }

        val levelToStart = selectedLevel
        if (levelToStart != null) {
            PreLevelBoosterDialog(
                levelConfig = levelToStart,
                saveState = saveState,
                onDismiss = { selectedLevel = null },
                onBuyBooster = onBuyBooster,
                onStart = { useRocket, useBomb ->
                    selectedLevel = null
                    onStartLevel(levelToStart.levelNumber, useRocket, useBomb)
                }
            )
        }
    }
}

@Composable
private fun LevelNodeTile(
    levelNumber: Int,
    unlocked: Boolean,
    isCurrent: Boolean,
    stars: Int,
    accentColor: Color,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val bgBrush = when {
        isCurrent -> Brush.verticalGradient(listOf(SunnyGold, Color(0xFFE09100)))
        unlocked && stars > 0 -> Brush.verticalGradient(listOf(accentColor, accentColor.copy(alpha = 0.75f)))
        unlocked -> Brush.verticalGradient(listOf(Color(0xFF4B6CB7), Color(0xFF2C3E73)))
        else -> Brush.verticalGradient(listOf(Color(0x99383E4A), Color(0x99232730)))
    }
    val borderColor = when {
        isCurrent -> Color.White
        unlocked -> Color.White.copy(alpha = 0.6f)
        else -> Color.White.copy(alpha = 0.2f)
    }

    Box(
        modifier = Modifier
            .aspectRatio(0.95f)
            .shadow(if (unlocked) 6.dp else 1.dp, shape)
            .clip(shape)
            .background(bgBrush)
            .border(if (isCurrent) 2.5.dp else 1.5.dp, borderColor, shape)
            .clickable(enabled = unlocked, onClick = onClick)
            .padding(6.dp)
            .testTag("level_node_$levelNumber"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (unlocked) {
                Text(
                    text = levelNumber.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isCurrent) WarmBrownText else Color.White
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (i in 1..3) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (i <= stars) {
                                if (isCurrent) WarmBrownText else SunnyGold
                            } else {
                                Color.Black.copy(alpha = 0.25f)
                            },
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            } else {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Level $levelNumber Locked",
                    tint = Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = levelNumber.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.55f)
                )
            }
        }
    }
}

@Composable
private fun PreLevelBoosterDialog(
    levelConfig: LevelConfig,
    saveState: PlayerSaveState,
    onDismiss: () -> Unit,
    onBuyBooster: (BoosterType) -> Unit,
    onStart: (useRocket: Boolean, useBomb: Boolean) -> Unit
) {
    var useRocket by remember { mutableStateOf(false) }
    var useBomb by remember { mutableStateOf(false) }
    val bestScore = saveState.levelBestScores[levelConfig.levelNumber] ?: 0
    val bestStars = saveState.levelStars[levelConfig.levelNumber] ?: 0

    Dialog(onDismissRequest = onDismiss) {
        CartoonCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pre_level_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TagBadge(
                        text = "LEVEL ${levelConfig.levelNumber}",
                        backgroundColor = BerryPrimary,
                        textColor = Color.White
                    )
                    CircleIconButton(
                        onClick = onDismiss,
                        containerColor = Color(0xFFEBD9BC),
                        borderColor = WarmBrownMuted
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = WarmBrownText
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = levelConfig.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmBrownText,
                    textAlign = TextAlign.Center
                )
                if (bestStars > 0) {
                    Spacer(Modifier.height(6.dp))
                    StarRow(earnedStars = bestStars, starSize = 24)
                    Text(
                        text = "Best Score: $bestScore",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmBrownMuted
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Level Goals Preview
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFFFEFC8),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Goals (${levelConfig.moves} Moves)",
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmBrownText
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            levelConfig.goal.fruitTargets.forEach { (fruit, qty) ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    FruitMiniIcon(
                                        fruit = fruit,
                                        size = 30.dp,
                                        highContrast = saveState.highContrastEnabled
                                    )
                                    Text(
                                        text = "x$qty",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = WarmBrownText
                                    )
                                }
                            }
                            if (levelConfig.goal.iceTarget > 0) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    ObstacleMiniIcon(obstacle = ObstacleType.ICE_2, size = 30.dp)
                                    Text(
                                        text = "x${levelConfig.goal.iceTarget}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = WarmBrownText
                                    )
                                }
                            }
                            if (levelConfig.goal.crateTarget > 0) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    ObstacleMiniIcon(obstacle = ObstacleType.CRATE, size = 30.dp)
                                    Text(
                                        text = "x${levelConfig.goal.crateTarget}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = WarmBrownText
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Target Score: ${levelConfig.goal.targetScore}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = BerryPrimaryDark
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.select_boosters),
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmBrownText
                )
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BoosterPreSelectCard(
                        type = BoosterType.START_ROCKET,
                        count = saveState.startRocketCount,
                        selected = useRocket,
                        coins = saveState.coins,
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.RocketLaunch,
                                contentDescription = null,
                                tint = BerryPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        },
                        onToggle = {
                            if (saveState.startRocketCount > 0) {
                                useRocket = !useRocket
                            } else {
                                onBuyBooster(BoosterType.START_ROCKET)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )

                    BoosterPreSelectCard(
                        type = BoosterType.START_BOMB,
                        count = saveState.startBombCount,
                        selected = useBomb,
                        coins = saveState.coins,
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Whatshot,
                                contentDescription = null,
                                tint = Color(0xFFFF6D00),
                                modifier = Modifier.size(26.dp)
                            )
                        },
                        onToggle = {
                            if (saveState.startBombCount > 0) {
                                useBomb = !useBomb
                            } else {
                                onBuyBooster(BoosterType.START_BOMB)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(16.dp))

                JuicyButton(
                    onClick = { onStart(useRocket, useBomb) },
                    topColor = OrchardGreen,
                    bottomColor = OrchardGreenDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("start_level_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.start_level),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun BoosterPreSelectCard(
    type: BoosterType,
    count: Int,
    selected: Boolean,
    coins: Int,
    icon: @Composable () -> Unit,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (selected) Color(0xFFD5F7DB) else Color(0xFFFFF6DE))
            .border(
                width = if (selected) 2.5.dp else 1.5.dp,
                color = if (selected) OrchardGreen else Color(0xFFD7BC94),
                shape = shape
            )
            .clickable(onClick = onToggle)
            .padding(10.dp)
            .testTag("pre_booster_${type.name}")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                icon()
                if (selected) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Selected",
                        tint = OrchardGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = type.title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = WarmBrownText,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(2.dp))
            if (count > 0) {
                Text(
                    text = "Owned: $count",
                    style = MaterialTheme.typography.labelSmall,
                    color = OrchardGreenDark
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.MonetizationOn,
                        contentDescription = null,
                        tint = SunnyGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = "${type.coinCost}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (coins >= type.coinCost) WarmBrownText else BerryPrimary
                    )
                }
            }
        }
    }
}
