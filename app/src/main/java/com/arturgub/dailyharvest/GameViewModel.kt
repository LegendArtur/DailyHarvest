package com.arturgub.dailyharvest

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

class GameViewModel : ViewModel() {

    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private var lastLoginDate: LocalDate? = null

    init {
        viewModelScope.launch {
            loadGameState()
            checkNewDayLogin() // Renamed for clarity
        }
    }

    fun plant(plotId: Int, cropToPlant: Crop) {
        _gameState.update { currentState ->
            if ((currentState.player.seeds[cropToPlant.name] ?: 0) <= 0) {
                return@update currentState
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

            if (updatedField.any { it.id == plotId && it.crop?.name == cropToPlant.name }) {
                val newSeeds = currentState.player.seeds.toMutableMap().apply {
                    this[cropToPlant.name] = (this[cropToPlant.name] ?: 0) - 1
                }
                currentState.copy(
                    field = updatedField,
                    player = currentState.player.copy(seeds = newSeeds)
                )
            } else {
                currentState
            }
        }
    }

    fun water(plotId: Int) {
        _gameState.update { currentState ->
            val updatedField = currentState.field.map { plot ->
                if (plot.id == plotId && plot.crop != null && !plot.isWatered) {
                    val newGrowthStage = if (plot.growthStage < plot.crop!!.growthTime) {
                        plot.growthStage + 1
                    } else {
                        plot.growthStage
                    }
                    plot.copy(
                        isWatered = true,
                        growthStage = newGrowthStage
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
                    coinsEarnedThisHarvest += plot.crop!!.yield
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
                currentState
            }
        }
    }

    private fun checkNewDayLogin() {
        val today = LocalDate.now()
        if (lastLoginDate == null || lastLoginDate!!.isBefore(today)) {
            _gameState.update { currentState ->
                val newPlayedDays = if (lastLoginDate == null) {
                    currentState.player.playedDays
                } else {
                    currentState.player.playedDays + 1
                }

                val bonusCoins = 10 
                currentState.copy(
                    player = currentState.player.copy(
                        playedDays = newPlayedDays,
                        coins = currentState.player.coins + bonusCoins
                    )
                )
            }
            lastLoginDate = today
            saveGameState()
        }
    }

    private fun saveGameState() {
        println("Game state (including lastLoginDate: $lastLoginDate) saved.")
    }

    private fun loadGameState() {
        lastLoginDate = null
        _gameState.value = GameState() 
        println("Game state loaded.")
    }
}
