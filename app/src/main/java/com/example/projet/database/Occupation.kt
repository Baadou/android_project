package com.example.projet.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity( indices = [Index( value = ["idOccupation"], unique = true)])
data class  Occupation(
    @PrimaryKey(autoGenerate = true)
    var idOccupation: Int = 0,
    val name : String,
    var recurrenceType: RecurrenceType = RecurrenceType.DAILY,
    val description : String ?,
    val days: Days? = null,
    val monthNum: Int? = null, //Int from 1 to 12 starting by January 1 -1 if not used
    val heure: Int = 12,
    val minute: Int = 12
   // val photo : String?
)