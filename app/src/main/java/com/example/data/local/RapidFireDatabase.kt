package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SessionEntity::class,
        AnswerEntity::class,
        FavouriteQuestionEntity::class,
        CustomCategoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RapidFireDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao
    abstract fun favouriteQuestionDao(): FavouriteQuestionDao
    abstract fun customCategoryDao(): CustomCategoryDao

    companion object {
        @Volatile
        private var INSTANCE: RapidFireDatabase? = null

        fun getInstance(context: Context): RapidFireDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RapidFireDatabase::class.java,
                    "rapidfire_studio.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
