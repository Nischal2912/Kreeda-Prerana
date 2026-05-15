package com.mindmatrix.kreedaprerana.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.kreedaprerana.data.database.KreedaDatabase
import com.mindmatrix.kreedaprerana.data.entity.Athlete
import com.mindmatrix.kreedaprerana.data.repository.AthleteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AthleteViewModel(application: Application) : AndroidViewModel(application) {

    private val repo =
        AthleteRepository(KreedaDatabase.getInstance(application).athleteDao())

    val athletes: StateFlow<List<Athlete>> = repo.allAthletes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalAthletes: StateFlow<Int> = repo.totalAthletes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun addAthlete(name: String, age: Int, sport: String) = viewModelScope.launch {
        repo.insert(Athlete(name = name.trim(), age = age, primarySport = sport))
    }

    /** Batch-create athletes from a list of (name, age, sport) triples. */
    fun batchAdd(entries: List<Triple<String, Int, String>>) = viewModelScope.launch {
        val athletes = entries.map { (n, a, s) ->
            Athlete(
                name = n.trim(),
                age = a,
                primarySport = s
            )
        }
        repo.insertAll(athletes)
    }

    fun deleteAthlete(athlete: Athlete) = viewModelScope.launch {
        repo.delete(athlete)
    }

    fun updateAthlete(athlete: Athlete) = viewModelScope.launch {
        repo.update(athlete)
    }
}
