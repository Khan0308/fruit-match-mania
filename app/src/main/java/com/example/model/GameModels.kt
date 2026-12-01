package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

enum class FruitType(
    val displayName: String,
    val primaryColor: Color,
    val accentColor: Color
) {
    STRAWBERRY("Strawberry", Color(0xFFFF3355), Color(0xFFFF9BB0)),
    ORANGE("Orange", Color(0xFFFF8A14), Color(0xFFFFD085)),
    LEMON("Lemon", Color(0xFFFFD629), Color(0xFFFFF6A8)),
    GREEN_APPLE("Apple", Color(0xFF4CD944), Color(0xFFB5FFAA)),
    BLUEBERRY("Berry", Color(0xFF6B4EFF), Color(0xFFB9ACFF)),
    WATERMELON("Melon", Color(0xFFFF4DA6), Color(0xFFFFB2D9))
}

enum class SpecialType {
    NONE,
    ROCKET_H,
    ROCKET_V,
    BOMB,
    RAINBOW
}

enum class ObstacleType {
    NONE,
    ICE_1,
    ICE_2,
    CRATE
}

data class Tile(
    val id: Long,
    val fruit: FruitType,
    val special: SpecialType = SpecialType.NONE
)

data class Cell(
    val row: Int,
    val col: Int,
    val tile: Tile? = null,
    val obstacle: ObstacleType = ObstacleType.NONE
) {
    val isSwappable: Boolean
        get() = tile != null && obstacle != ObstacleType.CRATE

    val canReceiveGravity: Boolean
        get() = obstacle != ObstacleType.CRATE
}

data class GridPos(val row: Int, val col: Int) {
    fun isAdjacentTo(other: GridPos): Boolean {
        val dr = kotlin.math.abs(row - other.row)
        val dc = kotlin.math.abs(col - other.col)
        return (dr == 1 && dc == 0) || (dr == 0 && dc == 1)
    }
}

enum class BoosterType(
    val title: String,
    val description: String,
    val coinCost: Int
) {
    HAMMER("Magic Hammer", "Smash any single fruit or obstacle without using a move.", 60),
    SHUFFLE("Fruit Shuffle", "Mixes all fruits on the board for fresh match combos.", 40),
    EXTRA_MOVES("+5 Moves", "Adds 5 extra moves to finish the level.", 80),
    START_ROCKET("Start Rocket", "Begin the level with a Fruit Rocket already on the board.", 50),
    START_BOMB("Start Bomb", "Begin the level with a Fruit Bomb already on the board.", 65)
}

data class WorldTheme(
    val id: Int,
    val name: String,
    val subtitle: String,
    val levelStart: Int,
    val levelEnd: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val cardGradientStart: Color,
    val cardGradientEnd: Color,
    @DrawableRes val backdropRes: Int,
    val mechanicNote: String
)

data class LevelGoal(
    val targetScore: Int,
    val fruitTargets: Map<FruitType, Int> = emptyMap(),
    val iceTarget: Int = 0,
    val crateTarget: Int = 0
)

data class LevelConfig(
    val levelNumber: Int,
    val worldId: Int,
    val title: String,
    val moves: Int,
    val fruitVarietyCount: Int,
    val goal: LevelGoal,
    val initialIce: List<GridPos> = emptyList(),
    val initialIce2: List<GridPos> = emptyList(),
    val initialCrates: List<GridPos> = emptyList(),
    val starThresholds: Triple<Int, Int, Int>,
    val isCurated: Boolean = false
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val rewardCoins: Int
)

data class PlayerSaveState(
    val unlockedLevel: Int = 1,
    val levelStars: Map<Int, Int> = emptyMap(),
    val levelBestScores: Map<Int, Int> = emptyMap(),
    val coins: Int = 150,
    val hammerCount: Int = 3,
    val shuffleCount: Int = 3,
    val extraMovesCount: Int = 2,
    val startRocketCount: Int = 2,
    val startBombCount: Int = 2,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val highContrastEnabled: Boolean = false,
    val claimedAchievements: Set<String> = emptySet(),
    val totalMatches: Int = 0,
    val totalRocketsUsed: Int = 0,
    val totalBombsUsed: Int = 0,
    val totalRainbowsUsed: Int = 0,
    val totalIceCleared: Int = 0,
    val totalCratesCleared: Int = 0,
    val maxCombo: Int = 0,
    val lastDailyGiftMs: Long = 0L
) {
    val totalStars: Int
        get() = levelStars.values.sum()

    val completedLevelsCount: Int
        get() = levelStars.size

    fun boosterCount(type: BoosterType): Int = when (type) {
        BoosterType.HAMMER -> hammerCount
        BoosterType.SHUFFLE -> shuffleCount
        BoosterType.EXTRA_MOVES -> extraMovesCount
        BoosterType.START_ROCKET -> startRocketCount
        BoosterType.START_BOMB -> startBombCount
    }
}

sealed interface AppScreen {
    data object Splash : AppScreen
    data object MainMenu : AppScreen
    data object WorldSelect : AppScreen
    data class LevelMap(val worldId: Int) : AppScreen
    data class Gameplay(
        val levelNumber: Int,
        val useStartRocket: Boolean = false,
        val useStartBomb: Boolean = false
    ) : AppScreen
    data object Settings : AppScreen
    data object Achievements : AppScreen
}
