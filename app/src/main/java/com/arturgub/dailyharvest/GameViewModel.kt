package com.arturgub.dailyharvest

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
// Potentially remove java.util.Date if not used elsewhere after LocalDate adoption

class GameViewModel : ViewModel() {

    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    // Use LocalDate for modern date handling
    private var lastLoginDate: LocalDate? = null

    init {
        viewModelScope.launch {
            loadGameState() // Load lastLoginDate and other relevant states
            checkDailyLogin()
        }
    }

    // --- Public Actions ---

    fun plant(plotId: Int, cropToPlant: Crop) { // Renamed 'crop' to 'cropToPlant' for clarity
        _gameState.update { currentState ->
            if ((currentState.player.seeds[cropToPlant.name] ?: 0) <= 0) {
                return@update currentState // Not enough seeds
            }

            val updatedField = currentState.field.map { plot ->
                if (plot.id == plotId && plot.crop == null) {
                    plot.copy(
                        crop = cropToPlant,
                        growthStage = 0,
                        isWatered = false
                    )
                } else {
                    plot
                }
            }

            // Check if a plot was actually updated to avoid unnecessary player state changes
            if (updatedField.any { it.id == plotId && it.crop?.name == cropToPlant.name }) {
                val newSeeds = currentState.player.seeds.toMutableMap().apply {
                    this[cropToPlant.name] = (this[cropToPlant.name] ?: 0) - 1
                }
                currentState.copy(
                    field = updatedField,
                    player = currentState.player.copy(seeds = newSeeds)
                )
            } else {
                currentState // No plot was plantable or found
            }
        }
    }

    fun water(plotId: Int) {
        _gameState.update { currentState ->
            val updatedField = currentState.field.map { plot ->
                if (plot.id == plotId && plot.crop != null && !plot.isWatered) {
                    // Advance growth stage slightly upon watering for demonstration
                    val newGrowthStage = if (plot.growthStage < plot.crop!!.growthTime) {
                        plot.growthStage + 1
                    } else {
                        plot.growthStage
                    }
                    plot.copy(
                        isWatered = true,
                        growthStage = newGrowthStage // Or keep growth logic separate
                    )
                } else {
                    plot
                }
            }
            currentState.copy(field = updatedField)
        }
    }

    fun harvest(plotId: Int) {
        _gameState.update { currentState ->
            var coinsEarnedThisHarvest = 0
            val updatedField = currentState.field.map { plot ->
                if (plot.id == plotId && plot.crop != null && plot.growthStage >= plot.crop!!.growthTime) {
                    coinsEarnedThisHarvest += plot.crop!!.yield // Ensure Crop has a 'yield' property
                    // Reset the plot
                    plot.copy(
                        crop = null,
                        growthStage = 0,
                        isWatered = false
                    )
                } else {
                    plot
                }
            }

            if (coinsEarnedThisHarvest > 0) {
                val newPlayer = currentState.player.copy(
                    coins = currentState.player.coins + coinsEarnedThisHarvest
                )
                currentState.copy(field = updatedField, player = newPlayer)
            } else {
                currentState // No plot was ready for harvest or found
            }
        }
    }

    // --- Private Logic ---

    private fun checkDailyLogin() {
        val today = LocalDate.now()
        if (lastLoginDate == null || lastLoginDate!!.isBefore(today)) {
            _gameState.update { currentState ->
                val newStreak = if (lastLoginDate != null && lastLoginDate!!.plusDays(1) == today) {
                    currentState.player.dailyStreak + 1
                } else {
                    1 // Reset streak
                }
                val bonusCoins = newStreak * 5 // Example bonus
                currentState.copy(
                    player = currentState.player.copy(
                        dailyStreak = newStreak,
                        coins = currentState.player.coins + bonusCoins
                    )
                )
            }
            lastLoginDate = today
            saveGameState() // Save after updating streak and lastLoginDate
        }
    }

    private fun saveGameState() {
        // Placeholder: Save 'lastLoginDate' and potentially the whole 'gameState'
        // to SharedPreferences or a database.
        // For 'lastLoginDate', you might store it as a String: lastLoginDate?.toString()
        println("Game state (including lastLoginDate: $lastLoginDate) saved.")
    }

    private fun loadGameState() {
        // Placeholder: Load 'lastLoginDate' and 'gameState'
        // If loading 'lastLoginDate' as String: lastLoginDate = LocalDate.parse(savedDateString)
        // For now, initializing with a default or empty state
        lastLoginDate = null // Or load from persistence
        _gameState.value = GameState() // Or load from persistence
        println("Game state loaded.")
    }
}
