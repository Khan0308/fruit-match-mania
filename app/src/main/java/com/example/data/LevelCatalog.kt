package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.model.AchievementDef
import com.example.model.FruitType
import com.example.model.GridPos
import com.example.model.LevelConfig
import com.example.model.LevelGoal
import com.example.model.PlayerSaveState
import com.example.model.WorldTheme
import kotlin.math.min
import kotlin.random.Random

object LevelCatalog {

    val worlds: List<WorldTheme> = listOf(
        WorldTheme(
            id = 1,
            name = "Fruit Garden",
            subtitle = "Sunny Orchard Beginnings",
            levelStart = 1,
            levelEnd = 50,
            primaryColor = Color(0xFF28B446),
            secondaryColor = Color(0xFF81E665),
            cardGradientStart = Color(0xFF28B446),
            cardGradientEnd = Color(0xFF137A2D),
            backdropRes = R.drawable.img_world_garden,
            mechanicNote = "Classic Match-3, Rockets, Bombs & Rainbows"
        ),
        WorldTheme(
            id = 2,
            name = "Tropical Island",
            subtitle = "Juicy Lagoon Breeze",
            levelStart = 51,
            levelEnd = 100,
            primaryColor = Color(0xFF00ACC1),
            secondaryColor = Color(0xFFFFB300),
            cardGradientStart = Color(0xFF00B8D4),
            cardGradientEnd = Color(0xFF006B8F),
            backdropRes = R.drawable.img_world_garden,
            mechanicNote = "6 Fruit Varieties & High-Combo Targets"
        ),
        WorldTheme(
            id = 3,
            name = "Candy Valley",
            subtitle = "Sweet Sugar Trails",
            levelStart = 101,
            levelEnd = 150,
            primaryColor = Color(0xFFFF4081),
            secondaryColor = Color(0xFFFF80AB),
            cardGradientStart = Color(0xFFFF4D8D),
            cardGradientEnd = Color(0xFFC2185B),
            backdropRes = R.drawable.img_world_candy_ice,
            mechanicNote = "Multi-Fruit Harvest & Precision Moves"
        ),
        WorldTheme(
            id = 4,
            name = "Frozen World",
            subtitle = "Crystal Glacier Peaks",
            levelStart = 151,
            levelEnd = 200,
            primaryColor = Color(0xFF29B6F6),
            secondaryColor = Color(0xFFB3E5FC),
            cardGradientStart = Color(0xFF29B6F6),
            cardGradientEnd = Color(0xFF0277BD),
            backdropRes = R.drawable.img_world_candy_ice,
            mechanicNote = "Break 1-Layer & 2-Layer Ice Tiles!"
        ),
        WorldTheme(
            id = 5,
            name = "Magic Forest",
            subtitle = "Enchanted Berry Grove",
            levelStart = 201,
            levelEnd = 250,
            primaryColor = Color(0xFF8E24AA),
            secondaryColor = Color(0xFFCE93D8),
            cardGradientStart = Color(0xFF9C27B0),
            cardGradientEnd = Color(0xFF4A148C),
            backdropRes = R.drawable.img_world_magic_paradise,
            mechanicNote = "Smash Wooden Magic Crates!"
        ),
        WorldTheme(
            id = 6,
            name = "Fruit Paradise",
            subtitle = "Golden Sky Finale",
            levelStart = 251,
            levelEnd = 300,
            primaryColor = Color(0xFFFF8F00),
            secondaryColor = Color(0xFFFFD54F),
            cardGradientStart = Color(0xFFFF9800),
            cardGradientEnd = Color(0xFFE65100),
            backdropRes = R.drawable.img_world_magic_paradise,
            mechanicNote = "Master Ice, Crates & Mega Combos!"
        )
    )

    val achievements: List<AchievementDef> = listOf(
        AchievementDef(
            id = "first_harvest",
            title = "First Harvest",
            description = "Match 100 juicy fruits across any levels.",
            target = 100,
            rewardCoins = 40
        ),
        AchievementDef(
            id = "fruit_collector",
            title = "Orchard Legend",
            description = "Match 2,500 fruits in total.",
            target = 2500,
            rewardCoins = 120
        ),
        AchievementDef(
            id = "rocket_pilot",
            title = "Rocket Launch",
            description = "Detonate 20 Fruit Rockets.",
            target = 20,
            rewardCoins = 60
        ),
        AchievementDef(
            id = "bomb_expert",
            title = "Berry Blaster",
            description = "Detonate 20 Fruit Bombs.",
            target = 20,
            rewardCoins = 75
        ),
        AchievementDef(
            id = "rainbow_wizard",
            title = "Rainbow Wizard",
            description = "Activate 10 Rainbow Fruits.",
            target = 10,
            rewardCoins = 100
        ),
        AchievementDef(
            id = "combo_king",
            title = "Cascade Master",
            description = "Reach a 5x cascade combo in a single move.",
            target = 5,
            rewardCoins = 90
        ),
        AchievementDef(
            id = "star_hunter",
            title = "Star Collector",
            description = "Earn 30 total stars across levels.",
            target = 30,
            rewardCoins = 100
        ),
        AchievementDef(
            id = "world_1_champ",
            title = "Garden Champion",
            description = "Complete all 50 levels in Fruit Garden.",
            target = 50,
            rewardCoins = 200
        ),
        AchievementDef(
            id = "ice_breaker",
            title = "Ice Breaker",
            description = "Shatter 40 Ice tiles in Frozen World or Paradise.",
            target = 40,
            rewardCoins = 110
        ),
        AchievementDef(
            id = "crate_smasher",
            title = "Crate Smasher",
            description = "Smash 40 Magic Crates in Magic Forest or Paradise.",
            target = 40,
            rewardCoins = 120
        )
    )

    fun achievementProgress(def: AchievementDef, save: PlayerSaveState): Int = when (def.id) {
        "first_harvest", "fruit_collector" -> save.totalMatches
        "rocket_pilot" -> save.totalRocketsUsed
        "bomb_expert" -> save.totalBombsUsed
        "rainbow_wizard" -> save.totalRainbowsUsed
        "combo_king" -> save.maxCombo
        "star_hunter" -> save.totalStars
        "world_1_champ" -> (1..50).count { save.levelStars.containsKey(it) }
        "ice_breaker" -> save.totalIceCleared
        "crate_smasher" -> save.totalCratesCleared
        else -> 0
    }

    fun getWorld(worldId: Int): WorldTheme =
        worlds.firstOrNull { it.id == worldId } ?: worlds.first()

    fun worldForLevel(levelNumber: Int): WorldTheme {
        val worldIndex = ((levelNumber - 1) / 50).coerceIn(0, worlds.lastIndex)
        return worlds[worldIndex]
    }

    fun isWorldUnlocked(world: WorldTheme, save: PlayerSaveState): Boolean {
        return save.unlockedLevel >= world.levelStart
    }

    fun starsEarnedInWorld(world: WorldTheme, save: PlayerSaveState): Int {
        var sum = 0
        for (lvl in world.levelStart..world.levelEnd) {
            sum += save.levelStars[lvl] ?: 0
        }
        return sum
    }

    fun completedInWorld(world: WorldTheme, save: PlayerSaveState): Int {
        var count = 0
        for (lvl in world.levelStart..world.levelEnd) {
            if (save.levelStars.containsKey(lvl)) count++
        }
        return count
    }

    private val levelCache: List<LevelConfig> by lazy {
        (1..300).map { buildLevel(it) }
    }

    fun getLevel(levelNumber: Int): LevelConfig {
        val clamped = levelNumber.coerceIn(1, 300)
        return levelCache[clamped - 1]
    }

    private fun buildLevel(level: Int): LevelConfig {
        val world = worldForLevel(level)
        val localIndex = ((level - 1) % 50) + 1 // 1..50 inside world

        // Curated early showcase levels 1..15 for smooth onboarding
        if (level <= 15) {
            return buildCuratedIntroLevel(level)
        }

        val rng = Random(level * 7919L + 1337L)
        val variety = when {
            level <= 20 -> 5
            else -> 6
        }

        val availableFruits = FruitType.entries.take(variety)
        val baseScore = 900 + level * 48 + localIndex * 16
        val moves = when (world.id) {
            1 -> (24 - (localIndex / 12)).coerceIn(16, 24)
            2 -> (23 - (localIndex / 14)).coerceIn(15, 23)
            3 -> (22 - (localIndex / 14)).coerceIn(15, 22)
            4 -> (25 - (localIndex / 14)).coerceIn(17, 25)
            5 -> (25 - (localIndex / 14)).coerceIn(17, 25)
            else -> (26 - (localIndex / 15)).coerceIn(18, 26)
        }

        // Fruit collection targets
        val fruitTargets = mutableMapOf<FruitType, Int>()
        val targetCountTypes = when {
            world.id == 1 && localIndex % 3 == 0 -> 1
            world.id == 1 -> 2
            world.id in 2..3 -> if (localIndex % 4 == 0) 3 else 2
            else -> 2
        }
        val pickedFruits = availableFruits.shuffled(rng).take(targetCountTypes)
        pickedFruits.forEachIndexed { idx, fruit ->
            val qty = (10 + (localIndex / 4) + world.id * 2 + idx * 2).coerceAtMost(32)
            fruitTargets[fruit] = qty
        }

        // Obstacles for Worlds 4, 5, 6
        val ice1 = mutableListOf<GridPos>()
        val ice2 = mutableListOf<GridPos>()
        val crates = mutableListOf<GridPos>()

        if (world.id == 4 || world.id == 6) {
            val iceTotal = if (world.id == 4) {
                (6 + localIndex / 4).coerceAtMost(18)
            } else {
                (5 + localIndex / 6).coerceAtMost(14)
            }
            val positions = allBoardPositions().shuffled(rng).take(iceTotal)
            positions.forEachIndexed { idx, pos ->
                if ((world.id == 6 || localIndex > 20) && idx % 3 == 0) {
                    ice2.add(pos)
                } else {
                    ice1.add(pos)
                }
            }
        }

        if (world.id == 5 || world.id == 6) {
            val crateTotal = if (world.id == 5) {
                (5 + localIndex / 5).coerceAtMost(14)
            } else {
                (4 + localIndex / 8).coerceAtMost(10)
            }
            val occupied = (ice1 + ice2).toSet()
            val candidateCrates = allBoardPositions()
                .filter { it !in occupied && it.row in 1..6 && it.col in 1..6 }
                .shuffled(rng)
                .take(crateTotal)
            crates.addAll(candidateCrates)
        }

        val star1 = baseScore
        val star2 = (baseScore * 1.45f).toInt()
        val star3 = (baseScore * 1.95f).toInt()

        val title = when {
            level <= 30 -> "Garden Challenge #$level"
            else -> "${world.name} #$localIndex"
        }

        return LevelConfig(
            levelNumber = level,
            worldId = world.id,
            title = title,
            moves = moves,
            fruitVarietyCount = variety,
            goal = LevelGoal(
                targetScore = star1,
                fruitTargets = fruitTargets,
                iceTarget = ice1.size + ice2.size,
                crateTarget = crates.size
            ),
            initialIce = ice1,
            initialIce2 = ice2,
            initialCrates = crates,
            starThresholds = Triple(star1, star2, star3),
            isCurated = level <= 30
        )
    }

    private fun buildCuratedIntroLevel(level: Int): LevelConfig {
        return when (level) {
            1 -> LevelConfig(
                levelNumber = 1,
                worldId = 1,
                title = "Sweet Beginnings",
                moves = 16,
                fruitVarietyCount = 4,
                goal = LevelGoal(
                    targetScore = 500,
                    fruitTargets = mapOf(FruitType.STRAWBERRY to 9)
                ),
                starThresholds = Triple(500, 900, 1400),
                isCurated = true
            )
            2 -> LevelConfig(
                levelNumber = 2,
                worldId = 1,
                title = "Citrus Splash",
                moves = 18,
                fruitVarietyCount = 5,
                goal = LevelGoal(
                    targetScore = 800,
                    fruitTargets = mapOf(FruitType.ORANGE to 12, FruitType.LEMON to 12)
                ),
                starThresholds = Triple(800, 1300, 1900),
                isCurated = true
            )
            3 -> LevelConfig(
                levelNumber = 3,
                worldId = 1,
                title = "Rocket Orchard",
                moves = 20,
                fruitVarietyCount = 5,
                goal = LevelGoal(
                    targetScore = 1050,
                    fruitTargets = mapOf(FruitType.GREEN_APPLE to 14, FruitType.STRAWBERRY to 12)
                ),
                starThresholds = Triple(1050, 1650, 2300),
                isCurated = true
            )
            4 -> LevelConfig(
                levelNumber = 4,
                worldId = 1,
                title = "Berry Bomb Bash",
                moves = 20,
                fruitVarietyCount = 5,
                goal = LevelGoal(
                    targetScore = 1200,
                    fruitTargets = mapOf(FruitType.BLUEBERRY to 15, FruitType.WATERMELON to 12)
                ),
                starThresholds = Triple(1200, 1850, 2500),
                isCurated = true
            )
            5 -> LevelConfig(
                levelNumber = 5,
                worldId = 1,
                title = "Rainbow Harvest",
                moves = 22,
                fruitVarietyCount = 6,
                goal = LevelGoal(
                    targetScore = 1400,
                    fruitTargets = mapOf(FruitType.STRAWBERRY to 16, FruitType.LEMON to 16)
                ),
                starThresholds = Triple(1400, 2100, 2900),
                isCurated = true
            )
            6 -> LevelConfig(
                levelNumber = 6,
                worldId = 1,
                title = "Frosty Preview",
                moves = 22,
                fruitVarietyCount = 5,
                goal = LevelGoal(
                    targetScore = 1350,
                    fruitTargets = mapOf(FruitType.ORANGE to 14),
                    iceTarget = 4
                ),
                initialIce = listOf(GridPos(3, 3), GridPos(3, 4), GridPos(4, 3), GridPos(4, 4)),
                starThresholds = Triple(1350, 2000, 2750),
                isCurated = true
            )
            else -> {
                val rng = Random(level * 4999L)
                val fruits = FruitType.entries.take(min(6, 4 + level / 5))
                val picked = fruits.shuffled(rng).take(2)
                val qty = 12 + level
                val s1 = 1100 + level * 95
                LevelConfig(
                    levelNumber = level,
                    worldId = 1,
                    title = "Orchard Stage #$level",
                    moves = 22,
                    fruitVarietyCount = fruits.size,
                    goal = LevelGoal(
                        targetScore = s1,
                        fruitTargets = mapOf(picked[0] to qty, picked[1] to qty - 2)
                    ),
                    starThresholds = Triple(s1, (s1 * 1.45f).toInt(), (s1 * 1.95f).toInt()),
                    isCurated = true
                )
            }
        }
    }

    private fun allBoardPositions(): List<GridPos> = buildList {
        for (r in 0 until 8) {
            for (c in 0 until 8) {
                add(GridPos(r, c))
            }
        }
    }
}
