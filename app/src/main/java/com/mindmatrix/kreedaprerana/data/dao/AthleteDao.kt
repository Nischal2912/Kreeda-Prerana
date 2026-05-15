package com.mindmatrix.kreedaprerana.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mindmatrix.kreedaprerana.data.entity.Athlete
import kotlinx.coroutines.flow.Flow

@Dao
interface AthleteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(athlete: Athlete): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(athletes: List<Athlete>)

    @Update
    suspend fun update(athlete: Athlete)

    @Delete
    suspend fun delete(athlete: Athlete)

    @Query("SELECT * FROM athlete ORDER BY name ASC")
    fun getAllAthletes(): Flow<List<Athlete>>

    @Query("SELECT * FROM athlete WHERE id = :id")
    suspend fun getAthleteById(id: Int): Athlete?

    @Query("SELECT COUNT(*) FROM athlete")
    fun getTotalAthletes(): Flow<Int>
}
