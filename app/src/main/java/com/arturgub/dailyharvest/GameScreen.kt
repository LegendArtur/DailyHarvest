package com.arturgub.dailyharvest

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arturgub.dailyharvest.ui.theme.DailyHarvestTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(gameViewModel: GameViewModel = viewModel()) {
    val gameState by gameViewModel.gameState.collectAsState()

    DailyHarvestTheme { // Theme is applied here, it will use the new Typography and Colors
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            "Daily Harvest",
                            fontWeight = FontWeight.Bold, // Consider if Silkscreen has a bold, or use Normal
                            // style = MaterialTheme.typography.titleLarge // Apply a specific style if needed
                        )
                    },
                    navigationIcon = {
                        Text(
                            "Streak: 🔥 ${gameState.player.dailyStreak}",
                            fontSize = 14.sp, // Adjust size as needed for pixel font
                            // color = MaterialTheme.colorScheme.onPrimaryContainer, // Or another appropriate color
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    },
                    actions = {
                        Text(
                            "💰 ${gameState.player.coins}",
                            fontWeight = FontWeight.SemiBold, // Adjust for Silkscreen
                            // color = MaterialTheme.colorScheme.onPrimaryContainer, // Or another appropriate color
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary // Using primary for a more prominent bar
                        // titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        // navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                        // actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background) // Apply background color from theme
                    .padding(paddingValues) // Apply padding from Scaffold
                    .padding(horizontal = 16.dp), // Add original horizontal padding
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                Field(
                    plots = gameState.field,
                    onPlotClick = { plot ->
                        // This logic determines what action to take when a plot is clicked
                        // It matches the states used for the button text in PlotView
                        when {
                            plot.crop == null -> gameViewModel.plant(plot.id, Crops.Wheat) // Assumes Wheat
                            !plot.isWatered && plot.crop != null && plot.growthStage < plot.crop!!.growthTime -> gameViewModel.water(plot.id)
                            plot.crop != null && plot.growthStage >= plot.crop!!.growthTime -> gameViewModel.harvest(plot.id)
                            // No action if it's planted, watered, and still growing, or if trying to water a harvested/empty plot
                        }
                    }
                )
                Spacer(modifier = Modifier.height(24.dp))
                Inventory(player = gameState.player)
            }
        }
    }
}


@Composable
fun Field(plots: List<CropPlot>, onPlotClick: (CropPlot) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f) // Make it a square
            // Using a surface color from theme or a specific brown for soil
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(plots) { plot ->
            PlotView(plot = plot, onClick = { onPlotClick(plot) })
        }
    }
}

@Composable
fun PlotView(plot: CropPlot, onClick: () -> Unit) {
    val backgroundColor = if (plot.isWatered) MaterialTheme.colorScheme.tertiaryContainer
                          else MaterialTheme.colorScheme.primaryContainer

    val actionText = when {
        plot.crop == null -> "Plant Wheat" // Assuming Wheat is default
        !plot.isWatered  && plot.crop != null && plot.growthStage < plot.crop!!.growthTime -> "Water"
        plot.crop != null && plot.growthStage >= plot.crop!!.growthTime -> "Harvest"
        plot.crop != null && plot.isWatered && plot.growthStage < plot.crop!!.growthTime -> "Growing..."
        else -> "Empty" // Fallback for any other state (e.g. watered but no crop)
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(4.dp), // Add some padding for the content
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize() // Ensure column takes up full space for centering
        ) {
            if (plot.crop != null) {
                Text(
                    text = plot.crop!!.icon,
                    fontSize = when (plot.growthStage) {
                        0 -> 18.sp // Seed
                        1 -> 28.sp // Sprout
                        else -> 30.sp // Mature (adjusted to fit text better)
                    }
                    // Consider setting color = MaterialTheme.colorScheme.onPrimaryContainer or onTertiaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp)) // Space between icon and text
            }
            Text(
                text = actionText,
                fontSize = 10.sp, // Smaller font for action text
                // color = MaterialTheme.colorScheme.onPrimaryContainer // Or onTertiaryContainer
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun Inventory(player: Player) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            // Using a surface color from theme for inventory background
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Text(
            "Inventory",
            style = MaterialTheme.typography.titleMedium,
            // fontWeight = FontWeight.Bold, // Already in titleMedium for Silkscreen
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row {
            Text(
                "Wheat Seeds: ",
                // fontWeight = FontWeight.SemiBold, // Adjust for Silkscreen
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                "${player.seeds["Wheat"] ?: 0}",
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        // Add more inventory items here as needed
    }
}

@Preview(showBackground = true)
@Composable
fun GameScreenPreview() {
    DailyHarvestTheme {
        GameScreen()
    }
}
