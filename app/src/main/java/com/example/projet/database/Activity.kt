package com.example.projet.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class  Activity(
    val nom : String,
    val description : String ?
){
    @PrimaryKey(autoGenerate = true)
    val idActivity: Int = 0
}