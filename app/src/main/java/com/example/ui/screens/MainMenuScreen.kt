package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LevelCatalog
import com.example.model.FruitType
import com.example.model.PlayerSaveState
import com.example.ui.components.CoinStarBar
import com.example.ui.components.FruitMiniIcon
import com.example.ui.components.JuicyButton
import com.example.ui.components.TagBadge
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.BerryPrimaryDark
import com.example.ui.theme.OrchardGreen
import com.example.ui.theme.OrchardGreenDark
import com.example.ui.theme.SkyAqua
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldDark
import com.example.ui.theme.WarmBrownText

@Composable
fun MainMenuScreen(
    saveState: PlayerSaveState,
    statusMessage: String?,
    onClearStatusMessage: () -> Unit,
    onPlayCurrentLevel: () -> Unit,
    onOpenWorldMap: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenSettings: () -> Unit,
    onClaimDailyGift: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            snackbarHostState.showSnackbar(statusMessage)
            onClearStatusMessage()
        }
    }

    val currentWorld = remember(saveState.unlockedLevel) {
        LevelCatalog.worldForLevel(saveState.unlockedLevel)
    }
    val giftReady = remember(saveState.lastDailyGiftMs) {
        val cooldown = 20L * 60L * 60L * 1000L
        System.currentTimeMillis() - saveState.lastDailyGiftMs >= cooldown
    }

    val infiniteTransition = rememberInfiniteTransition(label = "menuFloat")
    val floatY by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_menu_screen")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_splash_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x66102916),
                            Color(0x22000000),
                            Color(0x99122414)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .widthIn(max = 540.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top HUD bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CoinStarBar(coins = saveState.coins, stars = saveState.totalStars)
                TagBadge(
                    text = "Free • Offline",
                    backgroundColor = Color(0xCC24140B),
                    textColor = Color.White
                )
            }

            Spacer(Modifier.height(10.dp))

            // Game Logo Crest
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { translationY = floatY }
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FruitMiniIcon(fruit = FruitType.STRAWBERRY, size = 42.dp)
                    FruitMiniIcon(fruit = FruitType.LEMON, size = 46.dp)
                    FruitMiniIcon(fruit = FruitType.GREEN_APPLE, size = 50.dp)
                    FruitMiniIcon(fruit = FruitType.BLUEBERRY, size = 46.dp)
                    FruitMiniIcon(fruit = FruitType.WATERMELON, size = 42.dp)
                }

                Spacer(Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .shadow(14.dp, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFFFFDF5), Color(0xFFFFE8AD))
                            )
                        )
                        .border(3.dp, SunnyGold, RoundedCornerShape(28.dp))
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "FRUIT MATCH",
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 30.sp),
                            color = BerryPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "MANIA",
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 34.sp),
                            color = OrchardGreen,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${currentWorld.name} • 300 Levels",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = WarmBrownText
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Action Buttons Column
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                JuicyButton(
                    onClick = onPlayCurrentLevel,
                    topColor = OrchardGreen,
                    bottomColor = OrchardGreenDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .testTag("play_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.play_now, saveState.unlockedLevel),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                }

                JuicyButton(
                    onClick = onOpenWorldMap,
                    topColor = BerryPrimary,
                    bottomColor = BerryPrimaryDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("world_map_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Map,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.world_map),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    JuicyButton(
                        onClick = onOpenAchievements,
                        topColor = Color(0xFF9C4DFF),
                        bottomColor = Color(0xFF5E1CC2),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("achievements_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = SunnyGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.achievements),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = Color.White,
                            maxLines = 1
                        )
                    }

                    JuicyButton(
                        onClick = onOpenSettings,
                        topColor = SkyAqua,
                        bottomColor = Color(0xFF00838F),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.settings),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }

                JuicyButton(
                    onClick = onClaimDailyGift,
                    topColor = if (giftReady) SunnyGold else Color(0xFF8C7A65),
                    bottomColor = if (giftReady) SunnyGoldDark else Color(0xFF5C4E3E),
                    enabled = giftReady,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("daily_gift_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = null,
                        tint = if (giftReady) WarmBrownText else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (giftReady) {
                            stringResource(R.string.daily_gift_ready)
                        } else {
                            stringResource(R.string.daily_gift_claimed)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (giftReady) WarmBrownText else Color.White
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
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
