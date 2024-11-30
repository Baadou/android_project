package com.example.projet.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(primaryKeys = ["idAnimal"],
    foreignKeys = [
        ForeignKey(entity = Species::class,
            parentColumns = ["idSpecies"],
            childColumns = ["idSpecies"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE)])
data class  Animals(
    @PrimaryKey(autoGenerate = true)
    val idAnimal : Int = 0,
    val idSpecies: Int = 0,
    val nom : String
)