package com.example.climbingboardapp

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Board::class, Climb::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    abstract fun boardDao(): BoardDao
    abstract fun climbDao(): ClimbDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "climbing_board_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}