package com.example.projet.database

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

const val DB_TAG = "ROOM_DB"

@Database (entities = [Occupation::class,
    Species::class, Animals::class,
    SpeciesDo::class, AnimalDo::class], version = 13)
abstract class AnimalsDB : RoomDatabase() {
    abstract fun ourDao(): Dao

    companion object {
        @Volatile
        private var instance: AnimalsDB? = null

        fun getDataBase(c: Context): AnimalsDB{if (instance != null) {
            Log.d(DB_TAG, "Database already exists, returning the existing instance.")
            return instance!!
        }

            synchronized(this) {
                Log.d(DB_TAG, "Database does not exist, creating from asset.")
                instance = Room.databaseBuilder(
                    c.applicationContext,
                    AnimalsDB::class.java,
                    "animal"
                )
                    .createFromAsset("database/myapp.db")
                    .fallbackToDestructiveMigration()
                    .build()
            }
            return instance!!
        }
    }
}