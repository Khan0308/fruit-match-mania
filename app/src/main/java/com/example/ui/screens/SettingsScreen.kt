package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PlayerSaveState
import com.example.ui.components.CartoonCard
import com.example.ui.components.CircleIconButton
import com.example.ui.components.JuicyButton
import com.example.ui.components.TagBadge
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.BerryPrimaryDark
import com.example.ui.theme.OrchardGreen
import com.example.ui.theme.SkyAqua
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.WarmBrownMuted
import com.example.ui.theme.WarmBrownText

@Composable
fun SettingsScreen(
    saveState: PlayerSaveState,
    statusMessage: String?,
    onClearStatusMessage: () -> Unit,
    onBack: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleHighContrast: (Boolean) -> Unit,
    onResetProgress: () -> Unit
) {
    var showResetConfirm by remember { mutableStateOf(false) }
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
            .testTag("settings_screen")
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
                .background(Color(0x99122417))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleIconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.settings),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
            }

            CartoonCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Audio & Controls",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmBrownText
                    )

                    SettingToggleRow(
                        icon = { Icon(Icons.Rounded.VolumeUp, null, tint = BerryPrimary) },
                        title = stringResource(R.string.sound_effects),
                        subtitle = "Match pops, cascades, and special effects",
                        checked = saveState.soundEnabled,
                        onCheckedChange = onToggleSound,
                        testTag = "toggle_sound"
                    )

                    SettingToggleRow(
                        icon = { Icon(Icons.Rounded.MusicNote, null, tint = OrchardGreen) },
                        title = stringResource(R.string.background_music),
                        subtitle = "Gentle marimba melody while playing",
                        checked = saveState.musicEnabled,
                        onCheckedChange = onToggleMusic,
                        testTag = "toggle_music"
                    )

                    SettingToggleRow(
                        icon = { Icon(Icons.Rounded.Vibration, null, tint = SkyAqua) },
                        title = stringResource(R.string.haptic_feedback),
                        subtitle = "Tactile vibration on matches and swaps",
                        checked = saveState.hapticsEnabled,
                        onCheckedChange = onToggleHaptics,
                        testTag = "toggle_haptics"
                    )

                    SettingToggleRow(
                        icon = { Icon(Icons.Rounded.Contrast, null, tint = Color(0xFF7C4DFF)) },
                        title = stringResource(R.string.colorblind_symbols),
                        subtitle = "Adds distinct geometric shapes on each fruit",
                        checked = saveState.highContrastEnabled,
                        onCheckedChange = onToggleHighContrast,
                        testTag = "toggle_high_contrast"
                    )
                }
            }

            CartoonCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Player Summary",
                            style = MaterialTheme.typography.titleLarge,
                            color = WarmBrownText
                        )
                        TagBadge(text = "Offline Save", backgroundColor = SunnyGold)
                    }
                    Text(
                        text = "Unlocked Level: ${saveState.unlockedLevel} / 300\n" +
                            "Levels Completed: ${saveState.completedLevelsCount} • Stars: ${saveState.totalStars} / 900\n" +
                            "100% Free • No Ads • No In-App Purchases",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmBrownMuted
                    )

                    Spacer(Modifier.height(4.dp))
                    JuicyButton(
                        onClick = { showResetConfirm = true },
                        topColor = BerryPrimary,
                        bottomColor = BerryPrimaryDark,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_progress_button")
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.reset_progress),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }
        }

        if (showResetConfirm) {
            AlertDialog(
                onDismissRequest = { showResetConfirm = false },
                title = { Text(stringResource(R.string.reset_confirm_title)) },
                text = { Text(stringResource(R.string.reset_confirm_body)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showResetConfirm = false
                            onResetProgress()
                        }
                    ) {
                        Text(stringResource(R.string.confirm_reset), color = BerryPrimary, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetConfirm = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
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
private fun SettingToggleRow(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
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
            icon()
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmBrownText
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmBrownMuted
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
