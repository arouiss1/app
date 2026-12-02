package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Recipe
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StepTimerState(
    val stepIndex: Int,
    val initialSeconds: Int,
    val totalSeconds: Int,
    val remainingSeconds: Int,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false
) {
    val progress: Float
        get() = if (totalSeconds <= 0) 0f else (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
}

data class TimerFinishedAlert(
    val stepIndex: Int,
    val stepTitle: String
)

class CookModeViewModel : ViewModel() {

    private val _recipe = MutableStateFlow<Recipe?>(null)
    val recipe: StateFlow<Recipe?> = _recipe.asStateFlow()

    private val _currentStepIndex = MutableStateFlow(0)
    val currentStepIndex: StateFlow<Int> = _currentStepIndex.asStateFlow()

    private val _isCompleted = MutableStateFlow(false)
    val isCompleted: StateFlow<Boolean> = _isCompleted.asStateFlow()

    private val _timersByStep = MutableStateFlow<Map<Int, StepTimerState>>(emptyMap())
    val timersByStep: StateFlow<Map<Int, StepTimerState>> = _timersByStep.asStateFlow()

    private val _timerFinishedEvents = MutableSharedFlow<TimerFinishedAlert>(extraBufferCapacity = 4)
    val timerFinishedEvents: SharedFlow<TimerFinishedAlert> = _timerFinishedEvents.asSharedFlow()

    private var tickerJob: Job? = null

    fun loadRecipe(target: Recipe) {
        if (_recipe.value?.id == target.id && !_isCompleted.value) {
            return
        }
        stopTicker()
        _recipe.value = target
        _currentStepIndex.value = 0
        _isCompleted.value = false
        _timersByStep.value = target.steps.mapIndexedNotNull { index, step ->
            if (step.timerSeconds > 0) {
                index to StepTimerState(
                    stepIndex = index,
                    initialSeconds = step.timerSeconds,
                    totalSeconds = step.timerSeconds,
                    remainingSeconds = step.timerSeconds
                )
            } else {
                null
            }
        }.toMap()
    }

    fun nextStep() {
        val total = _recipe.value?.steps?.size ?: return
        val next = _currentStepIndex.value + 1
        if (next < total) {
            _currentStepIndex.value = next
        } else {
            _isCompleted.value = true
            pauseAllTimers()
        }
    }

    fun previousStep() {
        if (_isCompleted.value) {
            _isCompleted.value = false
            return
        }
        val prev = _currentStepIndex.value - 1
        if (prev >= 0) {
            _currentStepIndex.value = prev
        }
    }

    fun jumpToStep(index: Int) {
        val total = _recipe.value?.steps?.size ?: return
        if (index in 0 until total) {
            _isCompleted.value = false
            _currentStepIndex.value = index
        }
    }

    fun toggleTimer(stepIndex: Int) {
        _timersByStep.update { map ->
            val current = map[stepIndex] ?: return@update map
            val updated = if (current.isRunning) {
                current.copy(isRunning = false)
            } else {
                val restartSeconds = if (current.remainingSeconds <= 0) {
                    current.initialSeconds.coerceAtLeast(60)
                } else {
                    current.remainingSeconds
                }
                val newTotal = if (current.remainingSeconds <= 0) restartSeconds else current.totalSeconds
                current.copy(
                    totalSeconds = newTotal,
                    remainingSeconds = restartSeconds,
                    isRunning = true,
                    isFinished = false
                )
            }
            map + (stepIndex to updated)
        }
        ensureTickerState()
    }

    fun resetTimer(stepIndex: Int) {
        _timersByStep.update { map ->
            val current = map[stepIndex] ?: return@update map
            map + (
                stepIndex to current.copy(
                    totalSeconds = current.initialSeconds,
                    remainingSeconds = current.initialSeconds,
                    isRunning = false,
                    isFinished = false
                )
            )
        }
        ensureTickerState()
    }

    fun addSeconds(stepIndex: Int, deltaSeconds: Int = 30) {
        _timersByStep.update { map ->
            val current = map[stepIndex] ?: return@update map
            val newRemaining = current.remainingSeconds + deltaSeconds
            val newTotal = maxOf(current.totalSeconds, newRemaining)
            map + (
                stepIndex to current.copy(
                    totalSeconds = newTotal,
                    remainingSeconds = newRemaining,
                    isFinished = false
                )
            )
        }
    }

    fun createCustomTimer(stepIndex: Int, seconds: Int = 60) {
        _timersByStep.update { map ->
            map + (
                stepIndex to StepTimerState(
                    stepIndex = stepIndex,
                    initialSeconds = seconds,
                    totalSeconds = seconds,
                    remainingSeconds = seconds,
                    isRunning = true,
                    isFinished = false
                )
            )
        }
        ensureTickerState()
    }

    fun pauseAllTimers() {
        _timersByStep.update { map ->
            map.mapValues { (_, state) -> state.copy(isRunning = false) }
        }
        stopTicker()
    }

    private fun ensureTickerState() {
        val anyRunning = _timersByStep.value.values.any { it.isRunning }
        if (anyRunning && tickerJob?.isActive != true) {
            tickerJob = viewModelScope.launch {
                while (true) {
                    delay(1_000L)
                    val finishedSteps = mutableListOf<Int>()
                    _timersByStep.update { map ->
                        map.mapValues { (idx, state) ->
                            if (!state.isRunning) {
                                state
                            } else {
                                val nextSec = (state.remainingSeconds - 1).coerceAtLeast(0)
                                if (nextSec == 0) {
                                    finishedSteps.add(idx)
                                    state.copy(
                                        remainingSeconds = 0,
                                        isRunning = false,
                                        isFinished = true
                                    )
                                } else {
                                    state.copy(remainingSeconds = nextSec)
                                }
                            }
                        }
                    }

                    val steps = _recipe.value?.steps.orEmpty()
                    finishedSteps.forEach { idx ->
                        val title = steps.getOrNull(idx)?.title ?: "Step ${idx + 1}"
                        _timerFinishedEvents.tryEmit(TimerFinishedAlert(idx, title))
                    }

                    if (_timersByStep.value.values.none { it.isRunning }) {
                        break
                    }
                }
            }
        } else if (!anyRunning) {
            stopTicker()
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    override fun onCleared() {
        stopTicker()
        super.onCleared()
    }
}
