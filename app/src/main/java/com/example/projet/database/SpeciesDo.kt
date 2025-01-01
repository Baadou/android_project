package com.example.projet.database

import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    primaryKeys = ["idSpecies", "idOccupation"],
    foreignKeys = [
        ForeignKey(entity = Species::class,
            parentColumns = ["idSpecies"],
            childColumns = ["idSpecies"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE),
        ForeignKey(entity = Occupation::class,
            parentColumns = ["idOccupation"],
            childColumns = ["idOccupation"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE)])
data class  SpeciesDo(
    val idSpecies: Int = 0,
    val idOccupation: Int,
    var recurrenceType: RecurrenceType = RecurrenceType.DAILY,
    val days: Days? = null,
    val monthNum: Int? = null, //Int from 1 to 12 starting by January 1 -1 if not used
    val heure: Int = 12,
    val minute: Int = 12
)