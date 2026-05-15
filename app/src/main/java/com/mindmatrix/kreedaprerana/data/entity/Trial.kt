package com.mindmatrix.kreedaprerana.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "trial",
    foreignKeys = [
        ForeignKey(
            entity = Athlete::class,
            parentColumns = ["id"],
            childColumns = ["athleteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("athleteId")]
)
data class Trial(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val athleteId: Int,
    val testType: String,
    val score: Double,               // time in seconds OR distance in metres
    val date: Long = System.currentTimeMillis()
)
