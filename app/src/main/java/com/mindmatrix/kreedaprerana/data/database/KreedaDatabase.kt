package com.mindmatrix.kreedaprerana.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mindmatrix.kreedaprerana.data.dao.AthleteDao
import com.mindmatrix.kreedaprerana.data.dao.BadgeDao
import com.mindmatrix.kreedaprerana.data.dao.TrialDao
import com.mindmatrix.kreedaprerana.data.entity.Athlete
import com.mindmatrix.kreedaprerana.data.entity.Badge
import com.mindmatrix.kreedaprerana.data.entity.Trial

@Database(
    entities = [Athlete::class, Trial::class, Badge::class],
    version = 1,
    exportSchema = false
)
abstract class KreedaDatabase : RoomDatabase() {

    abstract fun athleteDao(): AthleteDao
    abstract fun trialDao(): TrialDao
    abstract fun badgeDao(): BadgeDao

    companion object {
        @Volatile
        private var INSTANCE: KreedaDatabase? = null

        fun getInstance(context: Context): KreedaDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    KreedaDatabase::class.java,
                    "kreeda_prerana.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
