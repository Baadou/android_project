package com.example.projet.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface Dao {
    //Species
    @Insert
    suspend fun insertSpecies(species: Species)

    @Update
    suspend fun updateSpecies(species: Species)

    @Delete
    suspend fun deleteSpecies(species: Species)


    //Animals
    @Insert
    suspend fun insertAnimals(animals: Animals)

    @Update
    suspend fun updateAnimals(animals: Animals)

    @Delete
    suspend fun deleteAnimals(animals: Animals)


    //AnimalsDo
    @Insert
    suspend fun insertAnimalDo(animalDo: AnimalDo)

    @Update
    suspend fun updateAnimalDo(animalDo: AnimalDo)

    @Delete
    suspend fun deleteAnimalDo(animalDo: AnimalDo)


    //Activity
    @Insert
    suspend fun insertActivity(activity: Activity)

    @Update
    suspend fun updateActivity(activity: Activity)

    @Delete
    suspend fun deleteActivity(activity: Activity)

    @Query("Select * from Activity")
    fun loadAllActivity() : Flow<List<Activity>>

    @Query("Select * from Activity where idActivity = :idAct")
    fun loadAnActivity(idAct:Int):Flow<List<Activity>>


    //SpeciesDo
    @Insert
    suspend fun insertSpeciesDo(speciesDo: SpeciesDo)

    @Update
    suspend fun updateSpeciesDo(speciesDo: SpeciesDo)

    @Delete
    suspend fun deleteSpeciesDo(speciesDo: SpeciesDo)

    @Query("Select * from SpeciesDo where idSpecies = :idSpe")
    fun loadActivitiesOfASpecies(idSpe: Int) : Int //TODO

}