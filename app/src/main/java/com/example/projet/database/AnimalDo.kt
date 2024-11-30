package com.example.projet.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    primaryKeys = ["idAnimal", "idActivity"],
    foreignKeys = [
        ForeignKey(entity = Animals::class,
            parentColumns = ["idAnimal"],
            childColumns = ["idAnimal"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE),
        ForeignKey(entity = Activity::class,
            parentColumns = ["idActivity"],
            childColumns = ["idActivity"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE)])
data class  AnimalDo(
    val idAnimal: Int = 0,
    val idActivity: Int,
    val periodicity : String
)