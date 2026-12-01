package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BoosterType
import com.example.model.PlayerSaveState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.max

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(name = "fruit_match_mania_save")

class GameSaveRepository(private val context: Context) {

    private object Keys {
        val UNLOCKED_LEVEL = intPreferencesKey("unlocked_level")
        val LEVEL_STARS = stringPreferencesKey("level_stars")
        val LEVEL_BEST_SCORES = stringPreferencesKey("level_best_scores")
        val COINS = intPreferencesKey("coins")
        val HAMMERS = intPreferencesKey("boost_hammer")
        val SHUFFLES = intPreferencesKey("boost_shuffle")
        val EXTRA_MOVES = intPreferencesKey("boost_extra_moves")
        val START_ROCKETS = intPreferencesKey("boost_start_rocket")
        val START_BOMBS = intPreferencesKey("boost_start_bomb")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val CLAIMED_ACHIEVEMENTS = stringSetPreferencesKey("claimed_achievements")
        val TOTAL_MATCHES = intPreferencesKey("stat_matches")
        val TOTAL_ROCKETS = intPreferencesKey("stat_rockets")
        val TOTAL_BOMBS = intPreferencesKey("stat_bombs")
        val TOTAL_RAINBOWS = intPreferencesKey("stat_rainbows")
        val TOTAL_ICE = intPreferencesKey("stat_ice")
        val TOTAL_CRATES = intPreferencesKey("stat_crates")
        val MAX_COMBO = intPreferencesKey("stat_max_combo")
        val LAST_DAILY_GIFT_MS = longPreferencesKey("last_daily_gift_ms")
    }

    val saveStateFlow: Flow<PlayerSaveState> = context.gameDataStore.data.map { prefs ->
        PlayerSaveState(
            unlockedLevel = (prefs[Keys.UNLOCKED_LEVEL] ?: 1).coerceIn(1, 300),
            levelStars = decodeIntMap(prefs[Keys.LEVEL_STARS]),
            levelBestScores = decodeIntMap(prefs[Keys.LEVEL_BEST_SCORES]),
            coins = prefs[Keys.COINS] ?: 150,
            hammerCount = prefs[Keys.HAMMERS] ?: 3,
            shuffleCount = prefs[Keys.SHUFFLES] ?: 3,
            extraMovesCount = prefs[Keys.EXTRA_MOVES] ?: 2,
            startRocketCount = prefs[Keys.START_ROCKETS] ?: 2,
            startBombCount = prefs[Keys.START_BOMBS] ?: 2,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            highContrastEnabled = prefs[Keys.HIGH_CONTRAST] ?: false,
            claimedAchievements = prefs[Keys.CLAIMED_ACHIEVEMENTS] ?: emptySet(),
            totalMatches = prefs[Keys.TOTAL_MATCHES] ?: 0,
            totalRocketsUsed = prefs[Keys.TOTAL_ROCKETS] ?: 0,
            totalBombsUsed = prefs[Keys.TOTAL_BOMBS] ?: 0,
            totalRainbowsUsed = prefs[Keys.TOTAL_RAINBOWS] ?: 0,
            totalIceCleared = prefs[Keys.TOTAL_ICE] ?: 0,
            totalCratesCleared = prefs[Keys.TOTAL_CRATES] ?: 0,
            maxCombo = prefs[Keys.MAX_COMBO] ?: 0,
            lastDailyGiftMs = prefs[Keys.LAST_DAILY_GIFT_MS] ?: 0L
        )
    }

    suspend fun recordLevelComplete(
        levelNumber: Int,
        score: Int,
        stars: Int,
        coinsReward: Int
    ) {
        context.gameDataStore.edit { prefs ->
            val currentUnlocked = prefs[Keys.UNLOCKED_LEVEL] ?: 1
            if (levelNumber >= currentUnlocked && levelNumber < 300) {
                prefs[Keys.UNLOCKED_LEVEL] = levelNumber + 1
            }
            val starsMap = decodeIntMap(prefs[Keys.LEVEL_STARS]).toMutableMap()
            starsMap[levelNumber] = max(starsMap[levelNumber] ?: 0, stars.coerceIn(1, 3))
            prefs[Keys.LEVEL_STARS] = encodeIntMap(starsMap)

            val scoresMap = decodeIntMap(prefs[Keys.LEVEL_BEST_SCORES]).toMutableMap()
            scoresMap[levelNumber] = max(scoresMap[levelNumber] ?: 0, score)
            prefs[Keys.LEVEL_BEST_SCORES] = encodeIntMap(scoresMap)

            val coins = prefs[Keys.COINS] ?: 150
            prefs[Keys.COINS] = coins + coinsReward
        }
    }

    suspend fun recordGameplayStats(
        matchesAdded: Int,
        rocketsUsed: Int,
        bombsUsed: Int,
        rainbowsUsed: Int,
        iceCleared: Int,
        cratesCleared: Int,
        peakCombo: Int
    ) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.TOTAL_MATCHES] = (prefs[Keys.TOTAL_MATCHES] ?: 0) + matchesAdded
            prefs[Keys.TOTAL_ROCKETS] = (prefs[Keys.TOTAL_ROCKETS] ?: 0) + rocketsUsed
            prefs[Keys.TOTAL_BOMBS] = (prefs[Keys.TOTAL_BOMBS] ?: 0) + bombsUsed
            prefs[Keys.TOTAL_RAINBOWS] = (prefs[Keys.TOTAL_RAINBOWS] ?: 0) + rainbowsUsed
            prefs[Keys.TOTAL_ICE] = (prefs[Keys.TOTAL_ICE] ?: 0) + iceCleared
            prefs[Keys.TOTAL_CRATES] = (prefs[Keys.TOTAL_CRATES] ?: 0) + cratesCleared
            prefs[Keys.MAX_COMBO] = max(prefs[Keys.MAX_COMBO] ?: 0, peakCombo)
        }
    }

    suspend fun consumeBooster(type: BoosterType): Boolean {
        var success = false
        context.gameDataStore.edit { prefs ->
            val key = boosterKey(type)
            val current = prefs[key] ?: defaultBoosterCount(type)
            if (current > 0) {
                prefs[key] = current - 1
                success = true
            }
        }
        return success
    }

    suspend fun buyBoosterWithCoins(type: BoosterType): Boolean {
        var success = false
        context.gameDataStore.edit { prefs ->
            val coins = prefs[Keys.COINS] ?: 150
            if (coins >= type.coinCost) {
                prefs[Keys.COINS] = coins - type.coinCost
                val key = boosterKey(type)
                val current = prefs[key] ?: defaultBoosterCount(type)
                prefs[key] = current + 1
                success = true
            }
        }
        return success
    }

    suspend fun spendCoins(amount: Int): Boolean {
        var success = false
        context.gameDataStore.edit { prefs ->
            val coins = prefs[Keys.COINS] ?: 150
            if (coins >= amount) {
                prefs[Keys.COINS] = coins - amount
                success = true
            }
        }
        return success
    }

    suspend fun claimDailyGift(nowMs: Long): Boolean {
        var claimed = false
        context.gameDataStore.edit { prefs ->
            val last = prefs[Keys.LAST_DAILY_GIFT_MS] ?: 0L
            val cooldownMs = 20L * 60L * 60L * 1000L
            if (nowMs - last >= cooldownMs) {
                prefs[Keys.LAST_DAILY_GIFT_MS] = nowMs
                prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 150) + 50
                prefs[Keys.HAMMERS] = (prefs[Keys.HAMMERS] ?: 3) + 1
                claimed = true
            }
        }
        return claimed
    }

    suspend fun claimAchievementReward(achievementId: String, coinsReward: Int): Boolean {
        var claimed = false
        context.gameDataStore.edit { prefs ->
            val currentSet = prefs[Keys.CLAIMED_ACHIEVEMENTS] ?: emptySet()
            if (achievementId !in currentSet) {
                prefs[Keys.CLAIMED_ACHIEVEMENTS] = currentSet + achievementId
                prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 150) + coinsReward
                claimed = true
            }
        }
        return claimed
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.gameDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.gameDataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.gameDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setHighContrastEnabled(enabled: Boolean) {
        context.gameDataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    }

    suspend fun resetAllProgress() {
        context.gameDataStore.edit { it.clear() }
    }

    private fun boosterKey(type: BoosterType) = when (type) {
        BoosterType.HAMMER -> Keys.HAMMERS
        BoosterType.SHUFFLE -> Keys.SHUFFLES
        BoosterType.EXTRA_MOVES -> Keys.EXTRA_MOVES
        BoosterType.START_ROCKET -> Keys.START_ROCKETS
        BoosterType.START_BOMB -> Keys.START_BOMBS
    }

    private fun defaultBoosterCount(type: BoosterType) = when (type) {
        BoosterType.HAMMER -> 3
        BoosterType.SHUFFLE -> 3
        BoosterType.EXTRA_MOVES -> 2
        BoosterType.START_ROCKET -> 2
        BoosterType.START_BOMB -> 2
    }

    private fun decodeIntMap(raw: String?): Map<Int, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        val result = mutableMapOf<Int, Int>()
        raw.split(',').forEach { entry ->
            val parts = entry.split(':')
            if (parts.size == 2) {
                val k = parts[0].toIntOrNull()
                val v = parts[1].toIntOrNull()
                if (k != null && v != null) result[k] = v
            }
        }
        return result
    }

    private fun encodeIntMap(map: Map<Int, Int>): String {
        return map.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value}" }
    }
}
