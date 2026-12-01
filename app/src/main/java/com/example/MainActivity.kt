package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LevelCatalog
import com.example.model.AppScreen
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.LevelMapScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WorldSelectScreen
import com.example.ui.theme.FruitMatchManiaTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        setContent {
            FruitMatchManiaTheme {
                FruitMatchManiaApp(viewModel = gameViewModel)
            }
        }
    }
}

@Composable
fun FruitMatchManiaApp(viewModel: GameViewModel) {
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val saveState by viewModel.saveState.collectAsStateWithLifecycle()
    val gameplayState by viewModel.gameplayState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.onForegroundChanged(true)
                Lifecycle.Event.ON_PAUSE -> viewModel.onForegroundChanged(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Native Android Back-button handling across all secondary screens
    when (val current = screen) {
        is AppScreen.WorldSelect -> {
            BackHandler { viewModel.navigateTo(AppScreen.MainMenu) }
        }
        is AppScreen.LevelMap -> {
            BackHandler { viewModel.navigateTo(AppScreen.WorldSelect) }
        }
        is AppScreen.Settings -> {
            BackHandler { viewModel.navigateTo(AppScreen.MainMenu) }
        }
        is AppScreen.Achievements -> {
            BackHandler { viewModel.navigateTo(AppScreen.MainMenu) }
        }
        is AppScreen.Gameplay -> {
            BackHandler {
                val active = gameplayState
                if (active != null && !active.isPaused) {
                    viewModel.togglePause(true)
                } else {
                    viewModel.navigateTo(AppScreen.LevelMap(LevelCatalog.worldForLevel(current.levelNumber).id))
                }
            }
        }
        else -> Unit
    }

    Crossfade(
        targetState = screen,
        animationSpec = tween(durationMillis = 240),
        modifier = Modifier.fillMaxSize(),
        label = "screenCrossfade"
    ) { currentScreen ->
        when (currentScreen) {
            is AppScreen.Splash -> {
                SplashScreen(onFinished = { viewModel.finishSplash() })
            }
            is AppScreen.MainMenu -> {
                MainMenuScreen(
                    saveState = saveState,
                    statusMessage = statusMessage,
                    onClearStatusMessage = { viewModel.dismissNotice() },
                    onPlayCurrentLevel = { viewModel.startLevel(saveState.unlockedLevel) },
                    onOpenWorldMap = { viewModel.navigateTo(AppScreen.WorldSelect) },
                    onOpenAchievements = { viewModel.navigateTo(AppScreen.Achievements) },
                    onOpenSettings = { viewModel.navigateTo(AppScreen.Settings) },
                    onClaimDailyGift = { viewModel.claimDailyGift() }
                )
            }
            is AppScreen.WorldSelect -> {
                WorldSelectScreen(
                    saveState = saveState,
                    onBack = { viewModel.navigateTo(AppScreen.MainMenu) },
                    onSelectWorld = { worldId -> viewModel.navigateTo(AppScreen.LevelMap(worldId)) }
                )
            }
            is AppScreen.LevelMap -> {
                LevelMapScreen(
                    worldId = currentScreen.worldId,
                    saveState = saveState,
                    onBack = { viewModel.navigateTo(AppScreen.WorldSelect) },
                    onStartLevel = { lvl, rocket, bomb ->
                        viewModel.startLevel(lvl, useStartRocket = rocket, useStartBomb = bomb)
                    },
                    onBuyBooster = { booster -> viewModel.buyBoosterInShop(booster) }
                )
            }
            is AppScreen.Gameplay -> {
                val active = gameplayState
                if (active != null) {
                    GameplayScreen(
                        state = active,
                        saveState = saveState,
                        onCellTapped = { viewModel.onCellTapped(it) },
                        onCellSwiped = { pos, dr, dc -> viewModel.onCellSwiped(pos, dr, dc) },
                        onPause = { viewModel.togglePause(it) },
                        onRestart = { viewModel.restartCurrentLevel() },
                        onNextLevel = { next -> viewModel.startLevel(next) },
                        onQuitToMap = { worldId -> viewModel.navigateTo(AppScreen.LevelMap(worldId)) },
                        onUseBooster = { booster -> viewModel.activateInGameBooster(booster) },
                        onContinueMoves = { viewModel.continueWithExtraMoves() },
                        onToggleSound = { viewModel.setSoundEnabled(it) },
                        onToggleMusic = { viewModel.setMusicEnabled(it) },
                        onDismissNotice = { viewModel.dismissNotice() }
                    )
                }
            }
            is AppScreen.Settings -> {
                SettingsScreen(
                    saveState = saveState,
                    statusMessage = statusMessage,
                    onClearStatusMessage = { viewModel.dismissNotice() },
                    onBack = { viewModel.navigateTo(AppScreen.MainMenu) },
                    onToggleSound = { viewModel.setSoundEnabled(it) },
                    onToggleMusic = { viewModel.setMusicEnabled(it) },
                    onToggleHaptics = { viewModel.setHapticsEnabled(it) },
                    onToggleHighContrast = { viewModel.setHighContrastEnabled(it) },
                    onResetProgress = { viewModel.resetProgress() }
                )
            }
            is AppScreen.Achievements -> {
                AchievementsScreen(
                    saveState = saveState,
                    statusMessage = statusMessage,
                    onClearStatusMessage = { viewModel.dismissNotice() },
                    onBack = { viewModel.navigateTo(AppScreen.MainMenu) },
                    onClaimAchievement = { id, coins -> viewModel.claimAchievement(id, coins) }
                )
            }
        }
    }
}
