package com.mindmatrix.kreedaprerana.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "badge",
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
data class Badge(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val athleteId: Int,
    val badgeTitle: String,
    val awardedAt: Long = System.currentTimeMillis()
)
