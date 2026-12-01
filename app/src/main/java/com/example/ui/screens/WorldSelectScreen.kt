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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LevelCatalog
import com.example.model.PlayerSaveState
import com.example.model.WorldTheme
import com.example.ui.components.CircleIconButton
import com.example.ui.components.CoinStarBar
import com.example.ui.components.TagBadge
import com.example.ui.theme.SunnyGold

@Composable
fun WorldSelectScreen(
    saveState: PlayerSaveState,
    onBack: () -> Unit,
    onSelectWorld: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("world_select_screen")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_world_garden),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x99132619))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
        ) {
            // Header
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
                        modifier = Modifier.testTag("world_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Select World",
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
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(LevelCatalog.worlds, key = { it.id }) { world ->
                    val unlocked = LevelCatalog.isWorldUnlocked(world, saveState)
                    val completed = LevelCatalog.completedInWorld(world, saveState)
                    val stars = LevelCatalog.starsEarnedInWorld(world, saveState)
                    WorldCard(
                        world = world,
                        unlocked = unlocked,
                        completedLevels = completed,
                        starsEarned = stars,
                        onClick = { if (unlocked) onSelectWorld(world.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WorldCard(
    world: WorldTheme,
    unlocked: Boolean,
    completedLevels: Int,
    starsEarned: Int,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, shape)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = if (unlocked) {
                        listOf(world.cardGradientStart, world.cardGradientEnd)
                    } else {
                        listOf(Color(0xFF4B4E57), Color(0xFF2C2F36))
                    }
                )
            )
            .border(
                width = 2.dp,
                color = if (unlocked) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.25f),
                shape = shape
            )
            .clickable(enabled = unlocked, onClick = onClick)
            .padding(18.dp)
            .testTag("world_card_${world.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    TagBadge(
                        text = "WORLD ${world.id} • LEVELS ${world.levelStart}-${world.levelEnd}",
                        backgroundColor = Color.Black.copy(alpha = 0.28f),
                        textColor = Color.White
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = world.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = world.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = if (unlocked) 0.22f else 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (unlocked) Icons.Rounded.PlayArrow else Icons.Rounded.Lock,
                        contentDescription = if (unlocked) "Open ${world.name}" else "Locked",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = world.mechanicNote,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = SunnyGold
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LinearProgressIndicator(
                    progress = { completedLevels / 50f },
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = SunnyGold,
                    trackColor = Color.Black.copy(alpha = 0.28f)
                )
                Spacer(Modifier.width(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$completedLevels/50",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                    Spacer(Modifier.width(10.dp))
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = SunnyGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "$starsEarned/150",
                        style = MaterialTheme.typography.labelLarge,
                        color = SunnyGold
                    )
                }
            }
        }
    }
}
