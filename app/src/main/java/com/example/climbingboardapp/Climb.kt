package com.example.climbingboardapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "climbs")
data class Climb(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val boardId: Int,
    val name: String,
    val grade: String,
    val selectedHolds: String,
    val isCompleted: Boolean = false
)