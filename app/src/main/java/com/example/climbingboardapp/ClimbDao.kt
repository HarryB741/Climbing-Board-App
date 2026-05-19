package com.example.climbingboardapp

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface ClimbDao {

    @Insert
    suspend fun insertClimb(climb: Climb): Long

    @Query("SELECT * FROM climbs WHERE boardId = :boardId")
    suspend fun getClimbsForBoard(boardId: Int): List<Climb>

    @Query("SELECT * FROM climbs WHERE id = :climbId")
    suspend fun getClimbById(climbId: Int): Climb?

    @Update
    suspend fun updateClimb(climb: Climb)

    @Delete
    suspend fun deleteClimb(climb: Climb)
}