package com.arturgub.dailyharvest

// Represents a type of crop
data class Crop(
    val name: String,
    val growthTime: Int, // in days
    val icon: String, // Could be an emoji or a resource ID
    val yield: Int // Number of coins or items player gets on harvest
)

// Represents a single plot of land in the field
data class CropPlot(
    val id: Int,
    var crop: Crop? = null,
    var growthStage: Int = 0,
    var isWatered: Boolean = false
)

// Represents the player's status and inventory
data class Player(
    val coins: Int = 100,
    val seeds: Map<String, Int> = mapOf("Wheat" to 10, "Corn" to 0, "Barley" to 0),
    val playedDays: Int = 1 // Changed from dailyStreak, initialized to 1 for the first day
)

// Represents the overall state of the game
data class GameState(
    val field: List<CropPlot> = List(9) { index -> CropPlot(id = index) },
    val player: Player = Player()
    // val lastPlayedDate: String? = null // Consider using this for daily reward logic
)


// Pre-defined crop types
object Crops {
    val Wheat = Crop(name = "Wheat", growthTime = 1, icon = "🌾", yield = 5)
//    val Corn = Crop(name = "Corn", growthTime = 2, icon = "🌽", yield = 10)
//    val Barley = Crop(name = "Barley", growthTime = 1, icon = "🌱", yield = 3)
}
