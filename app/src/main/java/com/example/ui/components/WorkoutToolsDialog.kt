package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.domain.FitnessCalculations
import com.example.ui.theme.BrightGold
import com.example.ui.theme.EliteGold
import com.example.ui.theme.EliteWhite
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyCardElevated
import com.example.ui.theme.NavySurfaceStroke
import com.example.ui.theme.SlateWhite
import com.example.ui.viewmodel.ToolMode
import com.example.ui.viewmodel.WorkoutTimerStateHolder

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutToolsDialog(
    timerHolder: WorkoutTimerStateHolder,
    onDismiss: () -> Unit
) {
    val state by timerHolder.tools.collectAsState()
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = NavyCard,
            border = BorderStroke(1.dp, EliteGold.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Workout Tools",
                        style = MaterialTheme.typography.headlineMedium,
                        color = EliteWhite
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close tools", tint = SlateWhite)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val modes = listOf(
                        ToolMode.REST_TIMER to "Rest",
                        ToolMode.STOPWATCH to "Stopwatch",
                        ToolMode.COUNTDOWN to "Countdown",
                        ToolMode.HIIT to "HIIT"
                    )
                    modes.forEach { (mode, label) ->
                        FilterChip(
                            selected = state.mode == mode,
                            onClick = { timerHolder.selectToolMode(mode) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EliteGold,
                                selectedLabelColor = NavyAbyss,
                                containerColor = NavyCardElevated,
                                labelColor = EliteWhite
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                val (ringProgress, clockText, subtitleText) = when (state.mode) {
                    ToolMode.REST_TIMER -> Triple(
                        state.restRemainingSec.toFloat() / state.restPresetSec.coerceAtLeast(1),
                        FitnessCalculations.formatDurationClock(state.restRemainingSec.toLong()),
                        "Rest Interval"
                    )
                    ToolMode.STOPWATCH -> Triple(
                        ((state.stopwatchSec % 60L) / 60f),
                        FitnessCalculations.formatDurationClock(state.stopwatchSec),
                        "Elapsed Stopwatch"
                    )
                    ToolMode.COUNTDOWN -> Triple(
                        state.countdownRemainingSec.toFloat() / state.countdownPresetSec.coerceAtLeast(1),
                        FitnessCalculations.formatDurationClock(state.countdownRemainingSec.toLong()),
                        "Workout Countdown"
                    )
                    ToolMode.HIIT -> {
                        val maxPhase = if (state.hiitInWorkPhase) state.hiitWorkSec else state.hiitRestSec
                        Triple(
                            state.hiitPhaseRemainingSec.toFloat() / maxPhase.coerceAtLeast(1),
                            FitnessCalculations.formatDurationClock(state.hiitPhaseRemainingSec.toLong()),
                            "${if (state.hiitInWorkPhase) "WORK" else "REST"} • Round ${state.hiitCurrentRound}/${state.hiitRounds}"
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GoldProgressRing(
                        progress = ringProgress,
                        centerText = clockText,
                        centerLabel = subtitleText,
                        size = 160.dp,
                        strokeWidth = 12.dp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (state.mode) {
                    ToolMode.REST_TIMER -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(45, 60, 90, 120).forEach { sec ->
                                OutlinedButton(
                                    onClick = { timerHolder.configureRestTool(sec) },
                                    modifier = Modifier.weight(1f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (state.restPresetSec == sec) EliteGold else NavySurfaceStroke
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (state.restPresetSec == sec) GoldContainer else NavyCardElevated,
                                        contentColor = if (state.restPresetSec == sec) BrightGold else EliteWhite
                                    )
                                ) {
                                    Text("${sec}s", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                    ToolMode.COUNTDOWN -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(300 to "5m", 600 to "10m", 1200 to "20m", 1800 to "30m").forEach { (sec, label) ->
                                OutlinedButton(
                                    onClick = { timerHolder.configureCountdownTool(sec) },
                                    modifier = Modifier.weight(1f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (state.countdownPresetSec == sec) EliteGold else NavySurfaceStroke
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (state.countdownPresetSec == sec) GoldContainer else NavyCardElevated,
                                        contentColor = if (state.countdownPresetSec == sec) BrightGold else EliteWhite
                                    )
                                ) {
                                    Text(label, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                    ToolMode.HIIT -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple(20, 10, 8) to "Tabata",
                                Triple(30, 15, 8) to "30/15",
                                Triple(45, 15, 10) to "45/15"
                            ).forEach { (cfg, label) ->
                                val selected = state.hiitWorkSec == cfg.first && state.hiitRestSec == cfg.second
                                OutlinedButton(
                                    onClick = { timerHolder.configureHiitTool(cfg.first, cfg.second, cfg.third) },
                                    modifier = Modifier.weight(1f),
                                    border = BorderStroke(1.dp, if (selected) EliteGold else NavySurfaceStroke),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (selected) GoldContainer else NavyCardElevated,
                                        contentColor = if (selected) BrightGold else EliteWhite
                                    )
                                ) {
                                    Text(label, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                    ToolMode.STOPWATCH -> Unit
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { timerHolder.resetActiveTool() },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, NavySurfaceStroke),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EliteWhite)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Reset")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset")
                    }
                    Button(
                        onClick = { timerHolder.toggleToolRunning(context) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_start_pause_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EliteGold,
                            contentColor = NavyAbyss
                        )
                    ) {
                        Icon(
                            imageVector = if (state.running) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (state.running) "Pause" else "Start"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (state.running) "Pause" else "Start")
                    }
                }
            }
        }
    }
}
