package com.example.projet.database

import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    primaryKeys = ["idAnimal", "idOccupation"],
    foreignKeys = [
        ForeignKey(entity = Animals::class,
            parentColumns = ["idAnimal"],
            childColumns = ["idAnimal"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE),
        ForeignKey(entity = Occupation::class,
            parentColumns = ["idOccupation"],
            childColumns = ["idOccupation"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE)])
data class  AnimalDo(
    val idAnimal: Int = 0,
    val idOccupation: Int,
    val recurrenceType: RecurrenceType,
    val days: Days,
    val monthNum: Int, //Int from 0 to 11 starting by January 0
    val heure: Int,
    val minute: Int

)