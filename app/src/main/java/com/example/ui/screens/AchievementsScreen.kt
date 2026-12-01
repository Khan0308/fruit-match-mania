package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LevelCatalog
import com.example.model.AchievementDef
import com.example.model.PlayerSaveState
import com.example.ui.components.CartoonCard
import com.example.ui.components.CircleIconButton
import com.example.ui.components.CoinStarBar
import com.example.ui.components.JuicyButton
import com.example.ui.components.TagBadge
import com.example.ui.theme.OrchardGreen
import com.example.ui.theme.OrchardGreenDark
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldDark
import com.example.ui.theme.WarmBrownMuted
import com.example.ui.theme.WarmBrownText

@Composable
fun AchievementsScreen(
    saveState: PlayerSaveState,
    statusMessage: String?,
    onClearStatusMessage: () -> Unit,
    onBack: () -> Unit,
    onClaimAchievement: (id: String, rewardCoins: Int) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            snackbarHostState.showSnackbar(statusMessage)
            onClearStatusMessage()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("achievements_screen")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_world_magic_paradise),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x991A102E))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircleIconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("achievements_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.achievements),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                }
                CoinStarBar(coins = saveState.coins, stars = saveState.totalStars)
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(LevelCatalog.achievements, key = { it.id }) { def ->
                    val current = LevelCatalog.achievementProgress(def, saveState)
                    val claimed = def.id in saveState.claimedAchievements
                    val readyToClaim = current >= def.target && !claimed
                    AchievementCard(
                        def = def,
                        current = current,
                        claimed = claimed,
                        readyToClaim = readyToClaim,
                        onClaim = { onClaimAchievement(def.id, def.rewardCoins) }
                    )
                }
            }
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
private fun AchievementCard(
    def: AchievementDef,
    current: Int,
    claimed: Boolean,
    readyToClaim: Boolean,
    onClaim: () -> Unit
) {
    val progress = (current.toFloat() / def.target.coerceAtLeast(1)).coerceIn(0f, 1f)
    CartoonCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (claimed || readyToClaim) SunnyGold else Color(0xFFEADBC0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (claimed) Icons.Rounded.CheckCircle else Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = if (claimed) OrchardGreenDark else WarmBrownText,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = def.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmBrownText
                        )
                        Text(
                            text = def.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmBrownMuted
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                when {
                    claimed -> {
                        TagBadge(
                            text = "Claimed",
                            backgroundColor = Color(0xFFD0F5D6),
                            textColor = OrchardGreenDark
                        )
                    }
                    readyToClaim -> {
                        JuicyButton(
                            onClick = onClaim,
                            topColor = OrchardGreen,
                            bottomColor = OrchardGreenDark,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("claim_${def.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = null,
                                tint = SunnyGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "+${def.rewardCoins}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                    else -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = null,
                                tint = SunnyGoldDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(
                                text = "${def.rewardCoins}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = WarmBrownText
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .weight(1f)
                        .height(9.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (claimed || readyToClaim) OrchardGreen else SunnyGoldDark,
                    trackColor = Color(0xFFE7D6B8)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "${current.coerceAtMost(def.target)} / ${def.target}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = WarmBrownText
                )
            }
        }
    }
}
