package com.example.climbingboardapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "boards")
data class Board(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val imageUri: String,
    val holds: String
)