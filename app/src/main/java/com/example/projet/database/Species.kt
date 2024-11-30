package com.example.projet.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class  Species(
    val nom : String
) {
    @PrimaryKey(autoGenerate = true)
    val idSpecies: Int = 0
}