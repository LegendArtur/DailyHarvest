package com.arturgub.dailyharvest

import androidx.compose.ui.graphics.Color

// Represents the state of a single plot of land
data class CropPlot(
    val id: Int,
    var crop: Crop? = null,
    var isWatered: Boolean = false,
    var growthStage: Int = 0 // e.g., 0 for seed, 1 for sprout, 2 for mature
)

// Represents a type of crop
data class Crop(
    val name: String,
    val growthTime: Int, // in days // Renamed from growTime to growthTime in ViewModel
    val icon: String, // Could be an emoji or a resource ID
    val yield: Int // Number of coins or items player gets on harvest
)

// Represents the player's data
data class Player(
    var coins: Int = 100,
    var seeds: MutableMap<String, Int> = mutableMapOf("Wheat" to 10),
    var dailyStreak: Int = 0
)

// Represents the overall game state
data class GameState(
    val player: Player = Player(),
    val field: List<CropPlot> = List(9) { CropPlot(id = it) } // A 3x3 field
)

// Pre-defined crop types
object Crops {
    val Wheat = Crop(name = "Wheat", growthTime = 1, icon = "🌾", yield = 5)
    val Corn = Crop(name = "Corn", growthTime = 2, icon = "🌽", yield = 10)
    val Barley = Crop(name = "Barley", growthTime = 1, icon = "🌱", yield = 3)
}
