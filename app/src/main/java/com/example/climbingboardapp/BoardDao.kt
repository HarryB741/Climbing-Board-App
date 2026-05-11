package com.example.climbingboardapp

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface BoardDao {

    @Insert
    suspend fun insertBoard(board: Board): Long

    @Query("SELECT * FROM boards")
    suspend fun getAllBoards(): List<Board>

    @Query("SELECT * FROM boards WHERE id = :boardId")
    suspend fun getBoardById(boardId: Int): Board?

    @Delete
    suspend fun deleteBoard(board: Board)
}