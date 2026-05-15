package com.mindmatrix.kreedaprerana.viewmodel

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.kreedaprerana.data.Benchmarks
import com.mindmatrix.kreedaprerana.data.database.KreedaDatabase
import com.mindmatrix.kreedaprerana.data.entity.Trial
import com.mindmatrix.kreedaprerana.data.repository.BadgeRepository
import com.mindmatrix.kreedaprerana.data.repository.TrialRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class StopwatchState { IDLE, RUNNING, STOPPED }

class TrialViewModel(application: Application) : AndroidViewModel(application) {

    private val db = KreedaDatabase.getInstance(application)
    private val trialRepo = TrialRepository(db.trialDao())
    private val badgeRepo  = BadgeRepository(db.badgeDao())

    // ── Stopwatch ────────────────────────────────────────────────────────────

    private val _elapsedMs   = MutableStateFlow(0L)
    val elapsedMs: StateFlow<Long> = _elapsedMs.asStateFlow()

    private val _swState     = MutableStateFlow(StopwatchState.IDLE)
    val swState: StateFlow<StopwatchState> = _swState.asStateFlow()

    private var startTime    = 0L
    private var timerJob: Job? = null

    fun startTimer() {
        if (_swState.value == StopwatchState.RUNNING) return
        startTime = SystemClock.elapsedRealtime() - _elapsedMs.value
        _swState.value = StopwatchState.RUNNING
        timerJob = viewModelScope.launch {
            while (true) {
                _elapsedMs.value = SystemClock.elapsedRealtime() - startTime
                delay(10L)
            }
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        _swState.value = StopwatchState.STOPPED
    }

    fun resetTimer() {
        timerJob?.cancel()
        _elapsedMs.value = 0L
        _swState.value = StopwatchState.IDLE
    }

    /** Returns elapsed time in seconds, rounded to 2 d.p. */
    fun elapsedSeconds(): Double = (_elapsedMs.value / 10L) / 100.0

    // ── Trial persistence ────────────────────────────────────────────────────

    private val _saveResult = MutableSharedFlow<String>()
    val saveResult: SharedFlow<String> = _saveResult.asSharedFlow()

    /** Save a timed trial (score = seconds). Returns false if score == 0.00. */
    suspend fun saveTimedTrial(athleteId: Int, testType: String): Boolean {
        val score = elapsedSeconds()
        if (score == 0.0) {
            _saveResult.emit("Time must be greater than zero.")
            return false
        }
        persistTrial(athleteId, testType, score)
        return true
    }

    /** Save a manual distance/time trial directly. */
    suspend fun saveManualTrial(athleteId: Int, testType: String, score: Double): Boolean {
        if (score <= 0.0) {
            _saveResult.emit("Score must be greater than zero.")
            return false
        }
        persistTrial(athleteId, testType, score)
        return true
    }

    private suspend fun persistTrial(athleteId: Int, testType: String, score: Double) {
        trialRepo.insert(Trial(athleteId = athleteId, testType = testType, score = score))
        if (Benchmarks.qualifies(testType, score)) {
            badgeRepo.awardIfNew(athleteId, Benchmarks.DISTRICT_BADGE)
            _saveResult.emit("🏅 Trial saved! District Level Ready badge earned!")
        } else {
            _saveResult.emit("Trial saved.")
        }
    }

    // ── Queries ──────────────────────────────────────────────────────────────

    fun getTrialsForAthleteByType(athleteId: Int, testType: String) =
        trialRepo.getTrialsForAthleteByType(athleteId, testType)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getTrialsForAthlete(athleteId: Int) =
        trialRepo.getTrialsForAthlete(athleteId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getLeaderboard(testType: String) =
        trialRepo.getLeaderboard(testType)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val distinctTestTypes: StateFlow<List<String>> = trialRepo.getDistinctTestTypes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
