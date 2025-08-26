package com.arturgub.dailyharvest

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arturgub.dailyharvest.ui.theme.DailyHarvestTheme
import com.arturgub.dailyharvest.ui.theme.SilkscreenFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(gameViewModel: GameViewModel = viewModel()) {
    val gameState by gameViewModel.gameState.collectAsState()
    val commonTextStyle = TextStyle(
        fontFamily = SilkscreenFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp
    )

    var moneyCounterPosition by remember { mutableStateOf(Offset.Zero) }
    var harvestAnimationInfo by remember { mutableStateOf<Pair<Offset, Offset>?>(null) }

    DailyHarvestTheme {
        Box(modifier = Modifier.fillMaxSize()) { // Outer Box for overlay
            Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {},
                        navigationIcon = {
                            Text(
                                text = "Day ${gameState.player.playedDays}",
                                style = commonTextStyle,
                                modifier = Modifier.padding(start = 16.dp)
                            )
                        },
                        actions = {
                            Text(
                                text = "💰 ${gameState.player.coins}",
                                style = commonTextStyle,
                                modifier = Modifier
                                    .padding(end = 16.dp)
                                    .onGloballyPositioned { coordinates ->
                                        moneyCounterPosition = coordinates.boundsInRoot().center
                                    }
                            )
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            ) { paddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Field(
                        plots = gameState.field,
                        onPlotClick = { plot, plotCenter ->
                            val isHarvestable = plot.crop != null && plot.growthStage >= plot.crop!!.growthTime
                            when {
                                plot.crop == null -> gameViewModel.plant(plot.id, Crops.Wheat)
                                !plot.isWatered && plot.crop != null && plot.growthStage < plot.crop!!.growthTime -> gameViewModel.water(plot.id)
                                isHarvestable -> {
                                    // We need to ensure moneyCounterPosition is not Zero.
                                    if (moneyCounterPosition != Offset.Zero && plotCenter != Offset.Zero) {
                                        // It's better to trigger animation *after* ViewModel confirms successful harvest.
                                        // For now, assume harvest will be successful if conditions met.
                                        gameViewModel.harvest(plot.id) // This will update gameState
                                        harvestAnimationInfo = plotCenter to moneyCounterPosition
                                    }
                                }
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Inventory(player = gameState.player)
                }
            }

            // Animation Overlay Content
            harvestAnimationInfo?.let { (start, end) ->
                HarvestCoinEmitter(
                    startOffset = start,
                    endOffset = end,
                    onAnimationFinished = { harvestAnimationInfo = null }
                )
            }
        }
    }
}

@Composable
fun Field(plots: List<CropPlot>, onPlotClick: (plot: CropPlot, plotCenter: Offset) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(plots) { plot ->
            PlotView(plot = plot, onClick = { plotCenter -> onPlotClick(plot, plotCenter) })
        }
    }
}

@Composable
fun PlotView(plot: CropPlot, onClick: (plotCenter: Offset) -> Unit) {
    val backgroundColor = if (plot.isWatered) MaterialTheme.colorScheme.tertiaryContainer
                          else MaterialTheme.colorScheme.primaryContainer
    var plotGlobalCenter by remember { mutableStateOf(Offset.Zero) }

    val actionText = when {
        plot.crop == null -> "Plant Wheat"
        !plot.isWatered  && plot.crop != null && plot.growthStage < plot.crop!!.growthTime -> "Water"
        plot.crop != null && plot.growthStage >= plot.crop!!.growthTime -> "Harvest"
        plot.crop != null && plot.isWatered && plot.growthStage < plot.crop!!.growthTime -> "Growing..."
        else -> "Empty" // Should ideally not happen if logic is correct
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
            .onGloballyPositioned { coordinates ->
                plotGlobalCenter = coordinates.boundsInRoot().center
            }
            .clickable(onClick = { 
                if (plotGlobalCenter != Offset.Zero) { // Ensure position is captured
                    onClick(plotGlobalCenter) 
                }
            })
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            if (plot.crop != null) {
                Text(
                    text = plot.crop!!.icon,
                    fontSize = when (plot.growthStage) {
                        0 -> 18.sp 
                        1 -> 28.sp 
                        else -> 30.sp 
                    }
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
            Text(
                text = actionText,
                fontSize = 10.sp,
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
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Text(
            "Inventory",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row {
            Text(
                "Wheat Seeds: ",
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                "${player.seeds["Wheat"] ?: 0}",
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        // TODO: Add other seeds if necessary
    }
}

@Composable
fun HarvestCoinEmitter(
    startOffset: Offset,
    endOffset: Offset,
    onAnimationFinished: () -> Unit
) {
    val animatableProgress = remember { Animatable(0f) } 

    LaunchedEffect(key1 = startOffset, key2 = endOffset) { 
        animatableProgress.snapTo(0f) 
        animatableProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 600, easing = LinearOutSlowInEasing) 
        )
        onAnimationFinished() 
    }

    if (animatableProgress.value > 0f && animatableProgress.value < 1f) {
        val currentX = lerp(startOffset.x, endOffset.x, animatableProgress.value)
        val currentY = lerp(startOffset.y, endOffset.y, animatableProgress.value)

        Text(
            text = "💰",
            fontSize = 24.sp, 
            modifier = Modifier.offset { IntOffset(currentX.roundToInt(), currentY.roundToInt()) }
        )
    }
}


@Preview(showBackground = true)
@Composable
fun GameScreenPreview() {
    DailyHarvestTheme {
        GameScreen()
    }
}

