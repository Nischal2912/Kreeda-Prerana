package com.mindmatrix.kreedaprerana.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mindmatrix.kreedaprerana.data.entity.Badge
import kotlinx.coroutines.flow.Flow

@Dao
interface BadgeDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(badge: Badge): Long

    @Query("SELECT * FROM badge WHERE athleteId = :athleteId")
    fun getBadgesForAthlete(athleteId: Int): Flow<List<Badge>>

    @Query("SELECT COUNT(*) FROM badge WHERE athleteId = :athleteId AND badgeTitle = :title")
    suspend fun badgeExists(athleteId: Int, title: String): Int
}
