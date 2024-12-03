package com.example.projet.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface Dao {
    //DOA on ajoute pour chaque tables ou relation de nouvelle fonciton pour pouvoir recuperer les données voulue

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


    //Occupation
    @Insert
    suspend fun insertOccupation(occupation: Occupation) : Long

    @Update
    suspend fun updateOccupation(occupation: Occupation)

    @Delete
    suspend fun deleteOccupation(occupation: Occupation)

    @Query("SELECT * FROM Occupation")
    fun loadAllOccupation() : Flow<List<Occupation>>

    @Query("Select * from Occupation where idOccupation = :idAct")
    fun loadAnOccupation(idAct:Int):Flow<List<Occupation>>


    //SpeciesDo
    @Insert
    suspend fun insertSpeciesDo(speciesDo: SpeciesDo)

    @Update
    suspend fun updateSpeciesDo(speciesDo: SpeciesDo)

    @Delete
    suspend fun deleteSpeciesDo(speciesDo: SpeciesDo)

    @Query("Select * from SpeciesDo where idSpecies = :idSpe")
    fun loadOccupationsOfASpecies(idSpe: Int) : Flow<List<SpeciesDo>>


    @Query("Select * from SpeciesDo")
    fun loadAllOccupationsOfASpecies() : Flow<List<SpeciesDo>>

}