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
    suspend fun insertSpecies(species: Species): Long

    @Update
    suspend fun updateSpecies(species: Species)

    @Delete
    suspend fun deleteSpecies(species: Species)

    @Query("Select * from Species")
    fun loadAllSpecies(): Flow<List<Species>>

    @Query("Select * from Species where idSpecies = :idSpe")
    fun loadASpecies(idSpe: Int): Flow<List<Species>>

    //Animals
    @Insert
    suspend fun insertAnimals(animals: Animals): Long

    @Update
    suspend fun updateAnimals(animals: Animals)

    @Delete
    suspend fun deleteAnimals(animals: Animals)

    @Query("Select * from Animals")
    fun loadAllAnimals(): Flow<List<Animals>>

    @Query("Select * from Animals where idAnimal = :idAni")
    fun loadAnAnimal(idAni: Int): Flow<List<Animals>>

    //AnimalsDo
    @Insert
    suspend fun insertAnimalDo(animalDo: AnimalDo): Long

    @Update
    suspend fun updateAnimalDo(animalDo: AnimalDo)

    @Delete
    suspend fun deleteAnimalDo(animalDo: AnimalDo)

    @Query("delete from AnimalDo where idAnimal = :idAnimal and idOccupation = :idOccupation")
    suspend fun deleteAnimalDoById(idAnimal: Int, idOccupation: Int)

    @Query("Select * from AnimalDo where idAnimal = :idAni")
    fun loadOccupationsOfAnAnimal(idAni: Int) : Flow<List<AnimalDo>>

    @Query("Select * from AnimalDo")
    fun loadAllOccupationsOfAllAnimal() : Flow<List<AnimalDo>>

    @Query("Select * from AnimalDo " +
            "where recurrenceType = \"DAILY\" " +
            "or (recurrenceType = \"WEEKLY\" and days = :toDay) "+
            "or (recurrenceType = \"UNIQUE\" and days = :toDay and monthNum = :month)")
    fun loadAnimalDoForToday(toDay: String, month: Int ): Flow<List<AnimalDo>>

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
    suspend fun insertSpeciesDo(speciesDo: SpeciesDo) : Long

    @Update
    suspend fun updateSpeciesDo(speciesDo: SpeciesDo)

    @Delete
    suspend fun deleteSpeciesDo(speciesDo: SpeciesDo)

    @Query("Select * from SpeciesDo where idSpecies = :idSpe")
    fun loadOccupationsOfASpecies(idSpe: Int) : Flow<List<SpeciesDo>>

    @Query("Select * from SpeciesDo")
    fun loadAllOccupationsOfAllSpecies() : Flow<List<SpeciesDo>>

    @Query("delete from SpeciesDo where idSpecies = :idSpecies and idOccupation = :idOccupation")
    suspend fun deleteSpeciesDoById(idSpecies: Int, idOccupation: Int)

}