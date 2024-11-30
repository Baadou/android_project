package com.example.projet.database

import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    primaryKeys = ["idSpecies", "idActivity"],
    foreignKeys = [
        ForeignKey(entity = Species::class,
            parentColumns = ["idSpecies"],
            childColumns = ["idSpecies"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE),
        ForeignKey(entity = Activity::class,
            parentColumns = ["idActivity"],
            childColumns = ["idActivity"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE)])
data class  SpeciesDo(
    val idSpecies: Int = 0,
    val idActivity: Int,
    val periodicity : String
)