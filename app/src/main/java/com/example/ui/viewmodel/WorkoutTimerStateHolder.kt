package com.example.ui.viewmodel

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.catalog.ExerciseInfo
import com.example.data.model.ExerciseSetEntry
import com.example.data.model.WorkoutExerciseEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActiveWorkoutState(
    val active: Boolean = false,
    val paused: Boolean = false,
    val title: String = "Custom Workout",
    val exercises: List<WorkoutExerciseEntry> = emptyList(),
    val elapsedSeconds: Long = 0L,
    val restTotalSeconds: Int = 90,
    val restRemainingSeconds: Int = 0,
    val restRunning: Boolean = false,
    val notes: String = ""
)

enum class ToolMode { REST_TIMER, STOPWATCH, COUNTDOWN, HIIT }

data class WorkoutToolsState(
    val mode: ToolMode = ToolMode.REST_TIMER,
    val running: Boolean = false,
    val restPresetSec: Int = 90,
    val restRemainingSec: Int = 90,
    val stopwatchSec: Long = 0L,
    val countdownPresetSec: Int = 600,
    val countdownRemainingSec: Int = 600,
    val hiitWorkSec: Int = 30,
    val hiitRestSec: Int = 15,
    val hiitRounds: Int = 8,
    val hiitCurrentRound: Int = 1,
    val hiitInWorkPhase: Boolean = true,
    val hiitPhaseRemainingSec: Int = 30
)

class WorkoutTimerStateHolder(
    private val scope: CoroutineScope
) {
    private val _activeWorkout = MutableStateFlow(ActiveWorkoutState())
    val activeWorkout: StateFlow<ActiveWorkoutState> = _activeWorkout.asStateFlow()

    private val _tools = MutableStateFlow(WorkoutToolsState())
    val tools: StateFlow<WorkoutToolsState> = _tools.asStateFlow()

    var soundEnabled: Boolean = true
    var vibrationEnabled: Boolean = true
    var defaultRestSeconds: Int = 90

    private var workoutTickerJob: Job? = null
    private var toolsTickerJob: Job? = null

    fun startNewWorkout(
        title: String,
        exercises: List<WorkoutExerciseEntry> = emptyList()
    ) {
        _activeWorkout.value = ActiveWorkoutState(
            active = true,
            paused = false,
            title = title.ifBlank { "Custom Workout" },
            exercises = exercises,
            elapsedSeconds = 0L,
            restTotalSeconds = defaultRestSeconds,
            restRemainingSeconds = 0,
            restRunning = false
        )
        ensureWorkoutTickerRunning()
    }

    fun togglePauseWorkout() {
        _activeWorkout.update { it.copy(paused = !it.paused) }
    }

    fun updateWorkoutTitle(title: String) {
        _activeWorkout.update { it.copy(title = title) }
    }

    fun updateWorkoutNotes(notes: String) {
        _activeWorkout.update { it.copy(notes = notes) }
    }

    fun addExerciseToWorkout(info: ExerciseInfo) {
        val reps = info.recommendedReps.substringBefore("-").filter { it.isDigit() }.toLongOrNull() ?: 10L
        val defaultWeight = if (info.equipment.contains("Bodyweight", ignoreCase = true)) 0.0 else 20.0
        val newEntry = WorkoutExerciseEntry(
            exerciseId = info.id,
            exerciseName = info.name,
            muscleGroup = info.targetMuscle,
            restSeconds = info.defaultRestSeconds.toLong(),
            sets = (1..info.recommendedSets).map { idx ->
                ExerciseSetEntry(setNumber = idx.toLong(), reps = reps, weightKg = defaultWeight, completed = false)
            }
        )
        _activeWorkout.update { state ->
            if (!state.active) {
                ActiveWorkoutState(
                    active = true,
                    paused = false,
                    title = "${info.targetMuscle} Session",
                    exercises = listOf(newEntry),
                    restTotalSeconds = defaultRestSeconds
                ).also { ensureWorkoutTickerRunning() }
            } else {
                state.copy(exercises = state.exercises + newEntry)
            }
        }
    }

    fun removeExerciseAt(index: Int) {
        _activeWorkout.update { state ->
            val updated = state.exercises.toMutableList()
            if (index in updated.indices) updated.removeAt(index)
            state.copy(exercises = updated)
        }
    }

    fun addSet(exerciseIndex: Int) {
        _activeWorkout.update { state ->
            val updated = state.exercises.mapIndexed { idx, ex ->
                if (idx != exerciseIndex) ex
                else {
                    val last = ex.sets.lastOrNull()
                    val nextNum = (ex.sets.size + 1).toLong()
                    ex.copy(
                        sets = ex.sets + ExerciseSetEntry(
                            setNumber = nextNum,
                            reps = last?.reps ?: 10L,
                            weightKg = last?.weightKg ?: 20.0,
                            completed = false
                        )
                    )
                }
            }
            state.copy(exercises = updated)
        }
    }

    fun removeSet(exerciseIndex: Int, setIndex: Int) {
        _activeWorkout.update { state ->
            val updated = state.exercises.mapIndexed { idx, ex ->
                if (idx != exerciseIndex) ex
                else {
                    val mutable = ex.sets.toMutableList()
                    if (setIndex in mutable.indices) mutable.removeAt(setIndex)
                    val renumbered = mutable.mapIndexed { sIdx, s -> s.copy(setNumber = (sIdx + 1).toLong()) }
                    ex.copy(sets = renumbered)
                }
            }
            state.copy(exercises = updated)
        }
    }

    fun updateSet(exerciseIndex: Int, setIndex: Int, weightKg: Double, reps: Long) {
        _activeWorkout.update { state ->
            val updated = state.exercises.mapIndexed { idx, ex ->
                if (idx != exerciseIndex) ex
                else ex.copy(
                    sets = ex.sets.mapIndexed { sIdx, s ->
                        if (sIdx == setIndex) s.copy(weightKg = weightKg.coerceAtLeast(0.0), reps = reps.coerceAtLeast(0L))
                        else s
                    }
                )
            }
            state.copy(exercises = updated)
        }
    }

    fun toggleSetCompleted(exerciseIndex: Int, setIndex: Int, context: Context) {
        var startedRest = false
        var restSec = defaultRestSeconds
        _activeWorkout.update { state ->
            val updated = state.exercises.mapIndexed { idx, ex ->
                if (idx != exerciseIndex) ex
                else {
                    restSec = ex.restSeconds.toInt().coerceIn(15, 600)
                    ex.copy(
                        sets = ex.sets.mapIndexed { sIdx, s ->
                            if (sIdx == setIndex) {
                                val nextDone = !s.completed
                                if (nextDone) startedRest = true
                                s.copy(completed = nextDone)
                            } else s
                        }
                    )
                }
            }
            if (startedRest) {
                state.copy(
                    exercises = updated,
                    restTotalSeconds = restSec,
                    restRemainingSeconds = restSec,
                    restRunning = true
                )
            } else {
                state.copy(exercises = updated)
            }
        }
        if (startedRest) {
            ensureWorkoutTickerRunning(context)
        }
    }

    fun startRestCountdown(seconds: Int, context: Context? = null) {
        val sec = seconds.coerceIn(10, 600)
        _activeWorkout.update {
            it.copy(restTotalSeconds = sec, restRemainingSeconds = sec, restRunning = true)
        }
        ensureWorkoutTickerRunning(context)
    }

    fun stopRestCountdown() {
        _activeWorkout.update { it.copy(restRunning = false, restRemainingSeconds = 0) }
    }

    fun clearActiveWorkout() {
        workoutTickerJob?.cancel()
        workoutTickerJob = null
        _activeWorkout.value = ActiveWorkoutState(restTotalSeconds = defaultRestSeconds)
    }

    private fun ensureWorkoutTickerRunning(context: Context? = null) {
        if (workoutTickerJob?.isActive == true) return
        workoutTickerJob = scope.launch {
            while (true) {
                delay(1000L)
                val current = _activeWorkout.value
                if (!current.active && !current.restRunning) break
                val nextElapsed = if (current.active && !current.paused) current.elapsedSeconds + 1L else current.elapsedSeconds
                var nextRest = current.restRemainingSeconds
                var nextRestRunning = current.restRunning
                var finishedRestNow = false
                if (current.restRunning) {
                    if (current.restRemainingSeconds > 1) {
                        nextRest = current.restRemainingSeconds - 1
                    } else {
                        nextRest = 0
                        nextRestRunning = false
                        finishedRestNow = true
                    }
                }
                _activeWorkout.value = current.copy(
                    elapsedSeconds = nextElapsed,
                    restRemainingSeconds = nextRest,
                    restRunning = nextRestRunning
                )
                if (finishedRestNow && context != null) {
                    triggerAlert(context)
                }
            }
        }
    }

    // Standalone Workout Tools (Rest / Stopwatch / Countdown / HIIT)
    fun selectToolMode(mode: ToolMode) {
        toolsTickerJob?.cancel()
        _tools.update { it.copy(mode = mode, running = false) }
    }

    fun configureRestTool(seconds: Int) {
        toolsTickerJob?.cancel()
        val s = seconds.coerceIn(10, 600)
        _tools.update { it.copy(restPresetSec = s, restRemainingSec = s, running = false) }
    }

    fun configureCountdownTool(seconds: Int) {
        toolsTickerJob?.cancel()
        val s = seconds.coerceIn(10, 7200)
        _tools.update { it.copy(countdownPresetSec = s, countdownRemainingSec = s, running = false) }
    }

    fun configureHiitTool(workSec: Int, restSec: Int, rounds: Int) {
        toolsTickerJob?.cancel()
        val w = workSec.coerceIn(5, 300)
        val r = restSec.coerceIn(5, 300)
        val rnd = rounds.coerceIn(1, 30)
        _tools.update {
            it.copy(
                hiitWorkSec = w,
                hiitRestSec = r,
                hiitRounds = rnd,
                hiitCurrentRound = 1,
                hiitInWorkPhase = true,
                hiitPhaseRemainingSec = w,
                running = false
            )
        }
    }

    fun toggleToolRunning(context: Context) {
        val currentlyRunning = _tools.value.running
        if (currentlyRunning) {
            toolsTickerJob?.cancel()
            _tools.update { it.copy(running = false) }
        } else {
            _tools.update { it.copy(running = true) }
            startToolsTicker(context)
        }
    }

    fun resetActiveTool() {
        toolsTickerJob?.cancel()
        _tools.update { t ->
            when (t.mode) {
                ToolMode.REST_TIMER -> t.copy(running = false, restRemainingSec = t.restPresetSec)
                ToolMode.STOPWATCH -> t.copy(running = false, stopwatchSec = 0L)
                ToolMode.COUNTDOWN -> t.copy(running = false, countdownRemainingSec = t.countdownPresetSec)
                ToolMode.HIIT -> t.copy(
                    running = false,
                    hiitCurrentRound = 1,
                    hiitInWorkPhase = true,
                    hiitPhaseRemainingSec = t.hiitWorkSec
                )
            }
        }
    }

    private fun startToolsTicker(context: Context) {
        toolsTickerJob?.cancel()
        toolsTickerJob = scope.launch {
            while (_tools.value.running) {
                delay(1000L)
                val t = _tools.value
                if (!t.running) break
                when (t.mode) {
                    ToolMode.REST_TIMER -> {
                        if (t.restRemainingSec > 1) {
                            _tools.value = t.copy(restRemainingSec = t.restRemainingSec - 1)
                        } else {
                            _tools.value = t.copy(restRemainingSec = 0, running = false)
                            triggerAlert(context)
                        }
                    }
                    ToolMode.STOPWATCH -> {
                        _tools.value = t.copy(stopwatchSec = t.stopwatchSec + 1L)
                    }
                    ToolMode.COUNTDOWN -> {
                        if (t.countdownRemainingSec > 1) {
                            _tools.value = t.copy(countdownRemainingSec = t.countdownRemainingSec - 1)
                        } else {
                            _tools.value = t.copy(countdownRemainingSec = 0, running = false)
                            triggerAlert(context)
                        }
                    }
                    ToolMode.HIIT -> {
                        if (t.hiitPhaseRemainingSec > 1) {
                            _tools.value = t.copy(hiitPhaseRemainingSec = t.hiitPhaseRemainingSec - 1)
                        } else if (t.hiitInWorkPhase) {
                            triggerAlert(context)
                            _tools.value = t.copy(
                                hiitInWorkPhase = false,
                                hiitPhaseRemainingSec = t.hiitRestSec
                            )
                        } else if (t.hiitCurrentRound < t.hiitRounds) {
                            triggerAlert(context)
                            _tools.value = t.copy(
                                hiitCurrentRound = t.hiitCurrentRound + 1,
                                hiitInWorkPhase = true,
                                hiitPhaseRemainingSec = t.hiitWorkSec
                            )
                        } else {
                            triggerAlert(context)
                            _tools.value = t.copy(hiitPhaseRemainingSec = 0, running = false)
                        }
                    }
                }
            }
        }
    }

    fun triggerAlert(context: Context) {
        if (soundEnabled) {
            try {
                val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
                tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 350)
            } catch (_: Exception) {
                // Ignore audio hardware restrictions in headless/emulated environments
            }
        }
        if (vibrationEnabled) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                    vm?.defaultVibrator?.vibrate(
                        VibrationEffect.createOneShot(250, VibrationEffect.DEFAULT_AMPLITUDE)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator?.vibrate(VibrationEffect.createOneShot(250, VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator?.vibrate(250)
                    }
                }
            } catch (_: Exception) {
                // Ignore if device lacks vibrator
            }
        }
    }
}
