package com.example.projet.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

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
    val description : String,
    val heure: Int,
    val minute: Int

)