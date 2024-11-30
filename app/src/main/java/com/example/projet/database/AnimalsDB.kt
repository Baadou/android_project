package com.example.projet.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database (entities = [Activity::class,
    Species::class, Animals::class,
    SpeciesDo::class, AnimalDo::class], version = 1)
abstract class AnimalsDB : RoomDatabase() {
    abstract fun ourDao(): Dao

    companion object {
        @Volatile
        private var instance: AnimalsDB? = null

        fun getDataBase(c: Context): AnimalsDB{
            if (instance != null) return instance!!
            val db = Room.databaseBuilder(c.applicationContext, AnimalsDB::class.java, "animal")
                .fallbackToDestructiveMigration().build()
            instance = db
            return instance!!
        }
    }
}