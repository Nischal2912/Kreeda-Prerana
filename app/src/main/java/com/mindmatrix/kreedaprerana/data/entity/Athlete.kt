package com.mindmatrix.kreedaprerana.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "athlete")
data class Athlete(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val age: Int,
    val primarySport: String
)
