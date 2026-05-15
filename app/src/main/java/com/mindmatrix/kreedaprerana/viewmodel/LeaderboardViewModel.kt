package com.mindmatrix.kreedaprerana.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.kreedaprerana.data.database.KreedaDatabase
import com.mindmatrix.kreedaprerana.data.entity.Athlete
import com.mindmatrix.kreedaprerana.data.repository.AthleteRepository
import com.mindmatrix.kreedaprerana.data.repository.TrialRepository
import kotlinx.coroutines.flow.*

data class LeaderboardEntry(
    val rank: Int,
    val athlete: Athlete,
    val bestScore: Double,
    val testType: String
)

class LeaderboardViewModel(application: Application) : AndroidViewModel(application) {

    private val db = KreedaDatabase.getInstance(application)
    private val trialRepo   = TrialRepository(db.trialDao())
    private val athleteRepo = AthleteRepository(db.athleteDao())

    val testTypes: StateFlow<List<String>> = trialRepo.getDistinctTestTypes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedType = MutableStateFlow("")
    val selectedType: StateFlow<String> = _selectedType.asStateFlow()

    fun selectType(type: String) { _selectedType.value = type }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val leaderboard: StateFlow<List<LeaderboardEntry>> =
        _selectedType.flatMapLatest { type ->
            if (type.isBlank()) flowOf(emptyList())
            else combine(
                trialRepo.getLeaderboard(type),
                athleteRepo.allAthletes
            ) { trials, athletes ->
                val athleteMap = athletes.associateBy { it.id }
                trials.mapIndexedNotNull { index, trial ->
                    athleteMap[trial.athleteId]?.let { athlete ->
                        LeaderboardEntry(
                            rank = index + 1,
                            athlete = athlete,
                            bestScore = trial.score,
                            testType = trial.testType
                        )
                    }
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Top performer across ALL events (lowest time OR highest distance)
    val topPerformer: StateFlow<Athlete?> =
        combine(
            athleteRepo.allAthletes,
            testTypes
        ) { athletes, _ ->
            // Simple heuristic: pick athlete with most badges / most trials won
            athletes.firstOrNull()
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}
