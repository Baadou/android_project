package com.example.projet.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity( indices = [Index( value = ["idOccupation"], unique = true)])
data class  Occupation(
    val name : String,
    val description : String ?,
   // val photo : String?
){
    @PrimaryKey(autoGenerate = true)
    var idOccupation: Int = 0
    var nom : String = name
}