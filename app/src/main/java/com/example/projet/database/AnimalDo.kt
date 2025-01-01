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
    var recurrenceType: RecurrenceType,
    val days: Days? = null,
    val monthNum: Int? = null, //Int from 1 to 12 starting by January 1 -1 if not used
    val heure: Int,
    val minute: Int,
    val dayNum :Int? = null,
    val yearNum :Int? = null
)