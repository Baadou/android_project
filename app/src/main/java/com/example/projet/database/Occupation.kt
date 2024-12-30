package com.example.projet.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity( indices = [Index( value = ["idOccupation"], unique = true)])
data class  Occupation(
    @PrimaryKey(autoGenerate = true)
    var idOccupation: Int = 0,
    val name : String,
    val description : String ?,
   // val photo : String?
)