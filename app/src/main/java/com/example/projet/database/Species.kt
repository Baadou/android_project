package com.example.projet.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity (indices = [Index(value = ["idSpecies"], unique = true)])
data class  Species(
    @PrimaryKey(autoGenerate = true)
    var idSpecies: Int = 0,
    val nom : String,
    val description : String ?,
   // val photo: String?
)