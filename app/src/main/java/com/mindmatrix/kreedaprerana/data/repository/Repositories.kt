package com.mindmatrix.kreedaprerana.data.repository

import com.mindmatrix.kreedaprerana.data.dao.AthleteDao
import com.mindmatrix.kreedaprerana.data.dao.BadgeDao
import com.mindmatrix.kreedaprerana.data.dao.TrialDao
import com.mindmatrix.kreedaprerana.data.entity.Athlete
import com.mindmatrix.kreedaprerana.data.entity.Badge
import com.mindmatrix.kreedaprerana.data.entity.Trial
import kotlinx.coroutines.flow.Flow

// ── Athlete ──────────────────────────────────────────────────────────────────

class AthleteRepository(private val dao: AthleteDao) {
    val allAthletes: Flow<List<Athlete>> = dao.getAllAthletes()
    val totalAthletes: Flow<Int> = dao.getTotalAthletes()

    suspend fun insert(athlete: Athlete): Long = dao.insert(athlete)
    suspend fun insertAll(athletes: List<Athlete>) = dao.insertAll(athletes)
    suspend fun update(athlete: Athlete) = dao.update(athlete)
    suspend fun delete(athlete: Athlete) = dao.delete(athlete)
    suspend fun getById(id: Int): Athlete? = dao.getAthleteById(id)
}

// ── Trial ─────────────────────────────────────────────────────────────────────

class TrialRepository(private val dao: TrialDao) {
    suspend fun insert(trial: Trial): Long = dao.insert(trial)
    fun getTrialsForAthlete(athleteId: Int): Flow<List<Trial>> = dao.getTrialsForAthlete(athleteId)
    fun getTrialsForAthleteByType(athleteId: Int, testType: String): Flow<List<Trial>> =
        dao.getTrialsForAthleteByType(athleteId, testType)
    fun getLeaderboard(testType: String): Flow<List<Trial>> = dao.getLeaderboard(testType)
    fun getDistinctTestTypes(): Flow<List<String>> = dao.getDistinctTestTypes()
}

// ── Badge ─────────────────────────────────────────────────────────────────────

class BadgeRepository(private val dao: BadgeDao) {
    fun getBadgesForAthlete(athleteId: Int): Flow<List<Badge>> = dao.getBadgesForAthlete(athleteId)
    suspend fun awardIfNew(athleteId: Int, title: String) {
        if (dao.badgeExists(athleteId, title) == 0) {
            dao.insert(Badge(athleteId = athleteId, badgeTitle = title))
        }
    }
}
