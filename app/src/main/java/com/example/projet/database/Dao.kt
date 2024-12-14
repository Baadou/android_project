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
    suspend fun insertSpecies(species: Species) : Long

    @Update
    suspend fun updateSpecies(species: Species)

    @Delete
    suspend fun deleteSpecies(species: Species)

    @Query("Select * from Species")
    fun loadAllSpecies() : Flow<List<Species>>

    @Query("Select * from Species where idSpecies = :idSpe")
    fun loadASpecies(idSpe: Int) : Flow<List<Species>>

    @Query("SELECT COUNT(*) FROM Species WHERE nom = :name")
    suspend fun speciesExists(name: String): Int

    //Animals
    @Insert
    suspend fun insertAnimals(animals: Animals) : Long

    @Update
    suspend fun updateAnimals(animals: Animals)

    @Delete
    suspend fun deleteAnimals(animals: Animals)

    @Query("Select * from Animals")
    fun loadAllAnimals() : Flow<List<Animals>>

    @Query("Select * from Animals where idAnimal = :idAni")
    fun loadAnAnimal(idAni: Int) : Flow<List<Animals>>

    @Query("SELECT COUNT(*) FROM Animals WHERE nom = :name")
    suspend fun animalExists(name: String): Int

    //AnimalsDo
    @Insert
    suspend fun insertAnimalDo(animalDo: AnimalDo)

    @Update
    suspend fun updateAnimalDo(animalDo: AnimalDo)

    @Delete
    suspend fun deleteAnimalDo(animalDo: AnimalDo)

    @Query("Select * from AnimalDo where idAnimal = :idAni")
    fun loadOccupationsOfAnAnimal(idAni: Int) : Flow<List<AnimalDo>>


    @Query("Select * from AnimalDo")
    fun loadAllOccupationsOfAnAnimal() : Flow<List<AnimalDo>>

    @Query("SELECT COUNT(*) FROM Occupation WHERE name = :name")
    suspend fun occupationExists(name: String): Int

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