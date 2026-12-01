package com.example.viewmodel

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GameAudioManager
import com.example.data.GameSaveRepository
import com.example.data.LevelCatalog
import com.example.engine.Match3Engine
import com.example.model.AppScreen
import com.example.model.BoosterType
import com.example.model.Cell
import com.example.model.FruitType
import com.example.model.GridPos
import com.example.model.LevelConfig
import com.example.model.PlayerSaveState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface GameplayStatus {
    data object Playing : GameplayStatus
    data class Won(val starsEarned: Int, val coinsEarned: Int) : GameplayStatus
    data object Lost : GameplayStatus
}

data class BurstParticle(
    val id: Long,
    val pos: GridPos,
    val color: Color
)

data class GameplayUiState(
    val levelConfig: LevelConfig,
    val grid: List<List<Cell>>,
    val movesLeft: Int,
    val score: Int = 0,
    val collectedFruits: Map<FruitType, Int> = emptyMap(),
    val iceCleared: Int = 0,
    val cratesCleared: Int = 0,
    val selectedPos: GridPos? = null,
    val hintPair: Pair<GridPos, GridPos>? = null,
    val hammerModeActive: Boolean = false,
    val isBusy: Boolean = false,
    val isPaused: Boolean = false,
    val status: GameplayStatus = GameplayStatus.Playing,
    val comboText: String? = null,
    val shuffleBannerVisible: Boolean = false,
    val swappingPair: Pair<GridPos, GridPos>? = null,
    val clearingPositions: Set<GridPos> = emptySet(),
    val particleBursts: List<BurstParticle> = emptyList(),
    val hapticsPulseKey: Int = 0,
    val userNotice: String? = null
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val saveRepo = GameSaveRepository(application.applicationContext)
    val audioManager = GameAudioManager()

    val saveState: StateFlow<PlayerSaveState> = saveRepo.saveStateFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PlayerSaveState()
        )

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.Splash)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _gameplayState = MutableStateFlow<GameplayUiState?>(null)
    val gameplayState: StateFlow<GameplayUiState?> = _gameplayState.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var boardGrid: Array<Array<Cell>>? = null
    private var hintJob: Job? = null
    private var burstCounter = 1L

    init {
        viewModelScope.launch {
            saveState.collect { save ->
                audioManager.updateSettings(save.soundEnabled, save.musicEnabled)
            }
        }
    }

    fun onForegroundChanged(isForeground: Boolean) {
        audioManager.setForeground(isForeground)
    }

    fun finishSplash() {
        if (_screen.value is AppScreen.Splash) {
            _screen.value = AppScreen.MainMenu
        }
    }

    fun navigateTo(target: AppScreen) {
        audioManager.playButtonClick()
        hintJob?.cancel()
        if (target !is AppScreen.Gameplay) {
            _gameplayState.value = null
            boardGrid = null
        }
        _screen.value = target
    }

    fun startLevel(
        levelNumber: Int,
        useStartRocket: Boolean = false,
        useStartBomb: Boolean = false
    ) {
        viewModelScope.launch {
            val save = saveState.value
            val rocketApplied = useStartRocket && saveRepo.consumeBooster(BoosterType.START_ROCKET)
            val bombApplied = useStartBomb && saveRepo.consumeBooster(BoosterType.START_BOMB)
            if (useStartRocket || useStartBomb) {
                audioManager.playRainbow()
            } else {
                audioManager.playButtonClick()
            }
            val config = LevelCatalog.getLevel(levelNumber)
            val initialGrid = Match3Engine.createBoard(
                config = config,
                placeStartRocket = rocketApplied,
                placeStartBomb = bombApplied
            )
            boardGrid = initialGrid
            _gameplayState.value = GameplayUiState(
                levelConfig = config,
                grid = initialGrid.toImmutableList(),
                movesLeft = config.moves
            )
            _screen.value = AppScreen.Gameplay(levelNumber, rocketApplied, bombApplied)
            scheduleHintTimer()
        }
    }

    fun restartCurrentLevel() {
        val current = _gameplayState.value ?: return
        startLevel(current.levelConfig.levelNumber)
    }

    fun togglePause(paused: Boolean) {
        audioManager.playButtonClick()
        _gameplayState.update { it?.copy(isPaused = paused) }
    }

    fun onCellTapped(pos: GridPos) {
        val state = _gameplayState.value ?: return
        if (state.isBusy || state.isPaused || state.status !is GameplayStatus.Playing) return
        val grid = boardGrid ?: return

        if (state.hammerModeActive) {
            executeHammer(pos)
            return
        }

        if (!grid[pos.row][pos.col].isSwappable) return

        val prev = state.selectedPos
        if (prev == null) {
            audioManager.playSelect()
            _gameplayState.update { it?.copy(selectedPos = pos, hintPair = null) }
            return
        }
        if (prev == pos) {
            _gameplayState.update { it?.copy(selectedPos = null) }
            return
        }
        if (prev.isAdjacentTo(pos)) {
            attemptSwap(prev, pos)
        } else {
            audioManager.playSelect()
            _gameplayState.update { it?.copy(selectedPos = pos, hintPair = null) }
        }
    }

    fun onCellSwiped(from: GridPos, deltaRow: Int, deltaCol: Int) {
        val state = _gameplayState.value ?: return
        if (state.isBusy || state.isPaused || state.status !is GameplayStatus.Playing) return
        if (state.hammerModeActive) return
        val to = GridPos(from.row + deltaRow, from.col + deltaCol)
        if (to.row !in 0 until Match3Engine.BOARD_SIZE || to.col !in 0 until Match3Engine.BOARD_SIZE) return
        attemptSwap(from, to)
    }

    private fun attemptSwap(a: GridPos, b: GridPos) {
        val grid = boardGrid ?: return
        val currentState = _gameplayState.value ?: return
        if (!Match3Engine.canSwap(grid, a, b)) {
            audioManager.playInvalidSwap()
            _gameplayState.update { it?.copy(selectedPos = null) }
            return
        }

        hintJob?.cancel()
        viewModelScope.launch {
            _gameplayState.update {
                it?.copy(
                    isBusy = true,
                    selectedPos = null,
                    hintPair = null,
                    swappingPair = a to b,
                    comboText = null
                )
            }
            audioManager.playSwap()
            delay(150L)

            val swappedGrid = Match3Engine.copyGrid(grid)
            val tileA = swappedGrid[a.row][a.col].tile
            val tileB = swappedGrid[b.row][b.col].tile
            swappedGrid[a.row][a.col] = swappedGrid[a.row][a.col].copy(tile = tileB)
            swappedGrid[b.row][b.col] = swappedGrid[b.row][b.col].copy(tile = tileA)

            val firstStep = Match3Engine.resolveSwapClearStep(
                gridAfterSwap = swappedGrid,
                swappedA = a,
                swappedB = b,
                comboDepth = 1
            )

            if (firstStep == null) {
                // Invalid move: animate snap-back cleanly without consuming a move
                audioManager.playInvalidSwap()
                delay(140L)
                _gameplayState.update {
                    it?.copy(
                        isBusy = false,
                        swappingPair = null,
                        hapticsPulseKey = it.hapticsPulseKey + 1
                    )
                }
                scheduleHintTimer()
                return@launch
            }

            // Valid swap: consume 1 move and run cascade loop
            boardGrid = swappedGrid
            _gameplayState.update {
                it?.copy(
                    grid = swappedGrid.toImmutableList(),
                    movesLeft = (it.movesLeft - 1).coerceAtLeast(0),
                    swappingPair = null
                )
            }
            runCascadeResolution(firstStep, initialCombo = 1)
        }
    }

    private fun executeHammer(pos: GridPos) {
        val grid = boardGrid ?: return
        val cell = grid[pos.row][pos.col]
        if (cell.tile == null && cell.obstacle == com.example.model.ObstacleType.NONE) return

        hintJob?.cancel()
        viewModelScope.launch {
            val consumed = saveRepo.consumeBooster(BoosterType.HAMMER)
            if (!consumed) {
                _gameplayState.update { it?.copy(hammerModeActive = false, userNotice = "No Magic Hammers left!") }
                return@launch
            }
            audioManager.playHammer()
            _gameplayState.update {
                it?.copy(isBusy = true, hammerModeActive = false, selectedPos = null, hintPair = null)
            }
            val result = Match3Engine.resolveHammerAt(grid, pos)
            runCascadeResolution(result, initialCombo = 1)
        }
    }

    private suspend fun runCascadeResolution(
        initialStep: com.example.engine.MatchStepResult,
        initialCombo: Int
    ) {
        var currentStep: com.example.engine.MatchStepResult? = initialStep
        var combo = initialCombo
        var totalSessionMatches = 0
        var totalRockets = 0
        var totalBombs = 0
        var totalRainbows = 0
        var totalIce = 0
        var totalCrates = 0
        var peakCombo = initialCombo

        while (currentStep != null) {
            val step = currentStep
            val gridBeforeClear = boardGrid!!
            val bursts = step.clearedPositions.take(18).mapNotNull { pos ->
                val color = gridBeforeClear[pos.row][pos.col].tile?.fruit?.primaryColor
                    ?: Color(0xFFFFD54F)
                BurstParticle(burstCounter++, pos, color)
            }

            // Play appropriate sound effect
            when {
                step.rainbowsTriggered > 0 -> audioManager.playRainbow()
                step.bombsTriggered > 0 -> audioManager.playBomb()
                step.rocketsTriggered > 0 -> audioManager.playRocket()
                else -> audioManager.playMatch(combo)
            }

            val comboLabel = when {
                combo >= 5 -> "UNSTOPPABLE x$combo!"
                combo == 4 -> "AMAZING x4!"
                combo == 3 -> "SUPER x3!"
                combo == 2 -> "SWEET x2!"
                else -> null
            }

            _gameplayState.update {
                it?.copy(
                    clearingPositions = step.clearedPositions,
                    particleBursts = bursts,
                    comboText = comboLabel,
                    hapticsPulseKey = it.hapticsPulseKey + 1
                )
            }
            delay(210L)

            // Apply cleared grid
            boardGrid = step.nextGrid
            val stateSnap = _gameplayState.value ?: break
            val cfg = stateSnap.levelConfig
            val updatedFruits = stateSnap.collectedFruits.toMutableMap()
            step.clearedFruits.forEach { (fruit, count) ->
                updatedFruits[fruit] = (updatedFruits[fruit] ?: 0) + count
                totalSessionMatches += count
            }
            totalRockets += step.rocketsTriggered
            totalBombs += step.bombsTriggered
            totalRainbows += step.rainbowsTriggered
            totalIce += step.iceBrokenCount
            totalCrates += step.cratesBrokenCount
            if (combo > peakCombo) peakCombo = combo

            val initialIceCount = cfg.initialIce.size + cfg.initialIce2.size
            val remainingIce = Match3Engine.countRemainingIce(step.nextGrid)
            val iceClearedNow = (initialIceCount - remainingIce).coerceAtLeast(0)

            val initialCrateCount = cfg.initialCrates.size
            val remainingCrates = Match3Engine.countRemainingCrates(step.nextGrid)
            val cratesClearedNow = (initialCrateCount - remainingCrates).coerceAtLeast(0)

            _gameplayState.update {
                it?.copy(
                    grid = step.nextGrid.toImmutableList(),
                    score = it.score + step.scoreGained,
                    collectedFruits = updatedFruits,
                    iceCleared = iceClearedNow,
                    cratesCleared = cratesClearedNow,
                    clearingPositions = emptySet()
                )
            }
            delay(90L)

            // Apply gravity & refill
            val refilled = Match3Engine.applyGravityAndRefill(
                grid = step.nextGrid,
                varietyCount = cfg.fruitVarietyCount
            )
            boardGrid = refilled
            _gameplayState.update {
                it?.copy(
                    grid = refilled.toImmutableList(),
                    particleBursts = emptyList()
                )
            }
            delay(180L)

            // Check next cascade
            combo++
            currentStep = Match3Engine.resolveCascadeMatches(refilled, comboDepth = combo)
        }

        // Persist gameplay stats for achievements
        if (totalSessionMatches > 0 || totalRockets > 0 || totalBombs > 0 ||
            totalRainbows > 0 || totalIce > 0 || totalCrates > 0
        ) {
            saveRepo.recordGameplayStats(
                matchesAdded = totalSessionMatches,
                rocketsUsed = totalRockets,
                bombsUsed = totalBombs,
                rainbowsUsed = totalRainbows,
                iceCleared = totalIce,
                cratesCleared = totalCrates,
                peakCombo = peakCombo
            )
        }

        // Check win / lose / deadlock shuffle
        val finalState = _gameplayState.value ?: return
        if (isGoalAchieved(finalState)) {
            val bonusScore = finalState.movesLeft * 150
            val finalScore = finalState.score + bonusScore
            val stars = calculateStars(finalState.levelConfig, finalScore)
            val coinsReward = 20 + stars * 12 + (finalState.levelConfig.worldId * 3)
            audioManager.playWin()
            saveRepo.recordLevelComplete(
                levelNumber = finalState.levelConfig.levelNumber,
                score = finalScore,
                stars = stars,
                coinsReward = coinsReward
            )
            _gameplayState.update {
                it?.copy(
                    score = finalScore,
                    isBusy = false,
                    comboText = null,
                    status = GameplayStatus.Won(stars, coinsReward)
                )
            }
            return
        }

        if (finalState.movesLeft <= 0) {
            audioManager.playLose()
            _gameplayState.update {
                it?.copy(
                    isBusy = false,
                    comboText = null,
                    status = GameplayStatus.Lost
                )
            }
            return
        }

        // Deadlock check: ensure valid moves exist
        val gridNow = boardGrid!!
        if (Match3Engine.findValidMove(gridNow) == null) {
            _gameplayState.update { it?.copy(shuffleBannerVisible = true) }
            delay(500L)
            val reshuffled = Match3Engine.shufflePlayable(gridNow, finalState.levelConfig.fruitVarietyCount)
            boardGrid = reshuffled
            _gameplayState.update {
                it?.copy(
                    grid = reshuffled.toImmutableList(),
                    shuffleBannerVisible = false,
                    isBusy = false,
                    comboText = null
                )
            }
        } else {
            _gameplayState.update { it?.copy(isBusy = false, comboText = null) }
        }
        scheduleHintTimer()
    }

    fun activateInGameBooster(type: BoosterType) {
        val state = _gameplayState.value ?: return
        if (state.isBusy || state.status !is GameplayStatus.Playing) return
        val save = saveState.value

        when (type) {
            BoosterType.HAMMER -> {
                if (state.hammerModeActive) {
                    _gameplayState.update { it?.copy(hammerModeActive = false) }
                    return
                }
                if (save.hammerCount > 0) {
                    audioManager.playSelect()
                    _gameplayState.update { it?.copy(hammerModeActive = true, selectedPos = null) }
                } else {
                    tryBuyAndUseBooster(BoosterType.HAMMER)
                }
            }
            BoosterType.SHUFFLE -> {
                viewModelScope.launch {
                    val ok = if (save.shuffleCount > 0) {
                        saveRepo.consumeBooster(BoosterType.SHUFFLE)
                    } else {
                        saveRepo.spendCoins(BoosterType.SHUFFLE.coinCost)
                    }
                    if (!ok) {
                        _gameplayState.update { it?.copy(userNotice = "Need ${BoosterType.SHUFFLE.coinCost} coins for Shuffle!") }
                        return@launch
                    }
                    audioManager.playSwap()
                    _gameplayState.update { it?.copy(isBusy = true, shuffleBannerVisible = true, selectedPos = null) }
                    delay(350L)
                    val grid = boardGrid ?: return@launch
                    val shuffled = Match3Engine.shufflePlayable(grid, state.levelConfig.fruitVarietyCount)
                    boardGrid = shuffled
                    _gameplayState.update {
                        it?.copy(
                            grid = shuffled.toImmutableList(),
                            isBusy = false,
                            shuffleBannerVisible = false
                        )
                    }
                    scheduleHintTimer()
                }
            }
            BoosterType.EXTRA_MOVES -> {
                viewModelScope.launch {
                    val ok = if (save.extraMovesCount > 0) {
                        saveRepo.consumeBooster(BoosterType.EXTRA_MOVES)
                    } else {
                        saveRepo.spendCoins(BoosterType.EXTRA_MOVES.coinCost)
                    }
                    if (!ok) {
                        _gameplayState.update { it?.copy(userNotice = "Need ${BoosterType.EXTRA_MOVES.coinCost} coins for +5 Moves!") }
                        return@launch
                    }
                    audioManager.playRainbow()
                    _gameplayState.update { it?.copy(movesLeft = it.movesLeft + 5, userNotice = "+5 Moves Added!") }
                }
            }
            else -> Unit
        }
    }

    private fun tryBuyAndUseBooster(type: BoosterType) {
        viewModelScope.launch {
            val bought = saveRepo.buyBoosterWithCoins(type)
            if (bought) {
                audioManager.playSelect()
                if (type == BoosterType.HAMMER) {
                    _gameplayState.update { it?.copy(hammerModeActive = true, selectedPos = null) }
                }
            } else {
                _gameplayState.update { it?.copy(userNotice = "Not enough coins (${type.coinCost} needed)") }
            }
        }
    }

    fun continueWithExtraMoves() {
        val state = _gameplayState.value ?: return
        if (state.status !is GameplayStatus.Lost) return
        viewModelScope.launch {
            val save = saveState.value
            val paid = if (save.extraMovesCount > 0) {
                saveRepo.consumeBooster(BoosterType.EXTRA_MOVES)
            } else {
                saveRepo.spendCoins(80)
            }
            if (paid) {
                audioManager.playRainbow()
                _gameplayState.update {
                    it?.copy(
                        movesLeft = 5,
                        status = GameplayStatus.Playing,
                        isBusy = false
                    )
                }
                scheduleHintTimer()
            } else {
                _gameplayState.update { it?.copy(userNotice = "Need 80 coins to continue!") }
            }
        }
    }

    fun dismissNotice() {
        _gameplayState.update { it?.copy(userNotice = null) }
        _statusMessage.value = null
    }

    fun buyBoosterInShop(type: BoosterType) {
        viewModelScope.launch {
            val ok = saveRepo.buyBoosterWithCoins(type)
            if (ok) {
                audioManager.playButtonClick()
                _statusMessage.value = "Bought 1x ${type.title}!"
            } else {
                audioManager.playInvalidSwap()
                _statusMessage.value = "Need ${type.coinCost} coins!"
            }
        }
    }

    fun claimDailyGift() {
        viewModelScope.launch {
            val ok = saveRepo.claimDailyGift(System.currentTimeMillis())
            if (ok) {
                audioManager.playWin()
                _statusMessage.value = "Daily Gift Claimed: +50 Coins & +1 Magic Hammer!"
            } else {
                _statusMessage.value = "Daily Gift already claimed today!"
            }
        }
    }

    fun claimAchievement(id: String, coins: Int) {
        viewModelScope.launch {
            if (saveRepo.claimAchievementReward(id, coins)) {
                audioManager.playWin()
                _statusMessage.value = "Achievement Claimed: +$coins Coins!"
            }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            saveRepo.setSoundEnabled(enabled)
            if (enabled) audioManager.playButtonClick()
        }
    }

    fun setMusicEnabled(enabled: Boolean) {
        viewModelScope.launch { saveRepo.setMusicEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { saveRepo.setHapticsEnabled(enabled) }
    }

    fun setHighContrastEnabled(enabled: Boolean) {
        viewModelScope.launch { saveRepo.setHighContrastEnabled(enabled) }
    }

    fun resetProgress() {
        viewModelScope.launch {
            saveRepo.resetAllProgress()
            _statusMessage.value = "All progress has been reset."
        }
    }

    private fun scheduleHintTimer() {
        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            delay(4500L)
            val state = _gameplayState.value ?: return@launch
            val grid = boardGrid ?: return@launch
            if (!state.isBusy && !state.isPaused && state.status is GameplayStatus.Playing) {
                val hint = Match3Engine.findValidMove(grid)
                _gameplayState.update { it?.copy(hintPair = hint) }
            }
        }
    }

    private fun isGoalAchieved(state: GameplayUiState): Boolean {
        val goal = state.levelConfig.goal
        if (state.score < goal.targetScore) return false
        for ((fruit, target) in goal.fruitTargets) {
            if ((state.collectedFruits[fruit] ?: 0) < target) return false
        }
        if (state.iceCleared < goal.iceTarget) return false
        if (state.cratesCleared < goal.crateTarget) return false
        return true
    }

    private fun calculateStars(config: LevelConfig, score: Int): Int {
        return when {
            score >= config.starThresholds.third -> 3
            score >= config.starThresholds.second -> 2
            else -> 1
        }
    }

    private fun Array<Array<Cell>>.toImmutableList(): List<List<Cell>> {
        return map { row -> row.toList() }
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.release()
    }
}
