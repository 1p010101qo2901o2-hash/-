package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class GameRepository(private val dao: GameDao) {

    val allProgress: Flow<List<LevelProgress>> = dao.getAllProgress()
    val settings: Flow<GameSettings?> = dao.getSettings()

    suspend fun initDefaultDataIfNeeded() {
        val currentSettings = settings.firstOrNull()
        if (currentSettings == null) {
            dao.insertOrUpdateSettings(GameSettings(coins = 0))
            dao.insertOrUpdateLevel(LevelProgress(levelId = 1, isUnlocked = true, isCompleted = false))
        }
    }

    suspend fun saveCurrentLevel(levelId: Int) {
        val currentSettings = settings.firstOrNull() ?: GameSettings(coins = 0)
        dao.insertOrUpdateSettings(
            currentSettings.copy(
                currentLevel = levelId,
                highestLevelUnlocked = maxOf(currentSettings.highestLevelUnlocked, levelId)
            )
        )
    }

    suspend fun completeLevel(levelId: Int, stars: Int = 3) {
        val current = dao.getLevelProgress(levelId).firstOrNull()
        val attempts = (current?.attempts ?: 0) + 1
        dao.insertOrUpdateLevel(
            LevelProgress(
                levelId = levelId,
                isUnlocked = true,
                isCompleted = true,
                stars = maxOf(current?.stars ?: 0, stars),
                attempts = attempts
            )
        )

        val nextLevelId = minOf(levelId + 1, 333)
        if (levelId < 333) {
            val next = dao.getLevelProgress(nextLevelId).firstOrNull()
            dao.insertOrUpdateLevel(
                LevelProgress(
                    levelId = nextLevelId,
                    isUnlocked = true,
                    isCompleted = next?.isCompleted ?: false,
                    stars = next?.stars ?: 0,
                    attempts = next?.attempts ?: 0
                )
            )
        }

        // Reward: +10 coins per cleared level
        val currentSettings = settings.firstOrNull() ?: GameSettings(coins = 0)
        dao.insertOrUpdateSettings(
            currentSettings.copy(
                coins = currentSettings.coins + 10,
                currentLevel = nextLevelId,
                highestLevelUnlocked = maxOf(currentSettings.highestLevelUnlocked, nextLevelId)
            )
        )
    }

    suspend fun recordTrollFail(levelId: Int) {
        val current = dao.getLevelProgress(levelId).firstOrNull()
        if (current != null) {
            dao.insertOrUpdateLevel(current.copy(attempts = current.attempts + 1))
        }
        val currentSettings = settings.firstOrNull() ?: GameSettings(coins = 0)
        dao.insertOrUpdateSettings(
            currentSettings.copy(
                totalTrollsEncountered = currentSettings.totalTrollsEncountered + 1
            )
        )
    }

    // Hint costs 100 coins (10 cleared levels)
    suspend fun spendCoinsForHint(cost: Int = 100): Boolean {
        val currentSettings = settings.firstOrNull() ?: GameSettings(coins = 0)
        if (currentSettings.coins >= cost) {
            dao.insertOrUpdateSettings(currentSettings.copy(coins = currentSettings.coins - cost))
            return true
        }
        return false
    }

    suspend fun updateSoundAndVibe(sound: Boolean, vibration: Boolean) {
        val currentSettings = settings.firstOrNull() ?: GameSettings(coins = 0)
        dao.insertOrUpdateSettings(
            currentSettings.copy(
                soundEnabled = sound,
                vibrationEnabled = vibration
            )
        )
    }

    suspend fun addCoins(amount: Int) {
        val currentSettings = settings.firstOrNull() ?: GameSettings(coins = 0)
        dao.insertOrUpdateSettings(currentSettings.copy(coins = currentSettings.coins + amount))
    }
}