package com.mindmatrix.kreedaprerana.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mindmatrix.kreedaprerana.data.entity.Trial
import kotlinx.coroutines.flow.Flow

@Dao
interface TrialDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(trial: Trial): Long

    @Query("SELECT * FROM trial WHERE athleteId = :athleteId ORDER BY date ASC")
    fun getTrialsForAthlete(athleteId: Int): Flow<List<Trial>>

    @Query("SELECT * FROM trial WHERE athleteId = :athleteId AND testType = :testType ORDER BY date ASC")
    fun getTrialsForAthleteByType(athleteId: Int, testType: String): Flow<List<Trial>>

    @Query("""
        SELECT t.* FROM trial t
        INNER JOIN (
            SELECT athleteId,
                   CASE WHEN testType IN ('100m Sprint','200m Sprint','400m Sprint') 
                        THEN MIN(score) ELSE MAX(score) END AS bestScore,
                   testType
            FROM trial
            WHERE testType = :testType
            GROUP BY athleteId
        ) best ON t.athleteId = best.athleteId AND t.score = best.bestScore AND t.testType = best.testType
        ORDER BY best.bestScore ASC
        LIMIT 200
    """)
    fun getLeaderboard(testType: String): Flow<List<Trial>>

    @Query("SELECT DISTINCT testType FROM trial ORDER BY testType ASC")
    fun getDistinctTestTypes(): Flow<List<String>>
}
