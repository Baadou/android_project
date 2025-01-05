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

    @Query("SELECT * FROM Species")
    fun loadAllSpecies(): Flow<List<Species>>

    @Query("SELECT * FROM Species WHERE idSpecies = :idSpe")
    fun loadASpecies(idSpe: Int): Flow<List<Species>>

    //Animals
    @Insert
    suspend fun insertAnimals(animals: Animals): Long

    @Update
    suspend fun updateAnimals(animals: Animals)

    @Delete
    suspend fun deleteAnimals(animals: Animals)

    @Query("SELECT * FROM Animals")
    fun loadAllAnimals(): Flow<List<Animals>>

    @Query("SELECT * FROM Animals WHERE idAnimal = :idAni")
    fun loadAnAnimal(idAni: Int): Flow<Animals>

    //AnimalsDo
    @Insert
    suspend fun insertAnimalDo(animalDo: AnimalDo): Long

    @Update
    suspend fun updateAnimalDo(animalDo: AnimalDo)

    @Delete
    suspend fun deleteAnimalDo(animalDo: AnimalDo)

    @Query("DELETE FROM AnimalDo WHERE idAnimal = :idAnimal AND idOccupation = :idOccupation")
    suspend fun deleteAnimalDoById(idAnimal: Int, idOccupation: Int)

    @Query("SELECT * FROM AnimalDo WHERE idAnimal = :idAni")
    fun loadOccupationsOfAnAnimal(idAni: Int) : Flow<List<AnimalDo>>

    @Query("SELECT * FROM AnimalDo WHERE idAnimal IN (SELECT idAnimal FROM Animals WHERE idSpecies = :idSpecies)")
    fun loadAnimalDoFromASpecies(idSpecies: Int) : Flow<List<AnimalDo>>

    @Query("SELECT * FROM AnimalDo WHERE idAnimal = :idAni AND idOccupation =:idOccupation")
    fun loadOccupationsOfAnAnimal(idAni: Int, idOccupation: Int) : Flow<AnimalDo>

    @Query("SELECT * FROM AnimalDo WHERE idOccupation = :idOccupation")
    fun loadAnimalDoOfOneOccupation (idOccupation: Int) : Flow<List<AnimalDo>>

    @Query("SELECT * FROM AnimalDo")
    fun loadAllOccupationsOfAllAnimal() : Flow<List<AnimalDo>>

    @Query("SELECT * FROM AnimalDo " +
            //celle des jour (trier plus tard)
            "WHERE recurrenceType = 'DAILY'" +
            //Celle semaine aujourdhui (filtrer par lheure apres)
            "OR (recurrenceType = 'WEEKLY' AND days = :toDay) "+
            //Celle semaine demain(filtrer par lheure apres)
            "OR (recurrenceType = 'WEEKLY' AND days = :tomorrow) "+
            //unique a aujourdhui
            "OR (recurrenceType = 'UNIQUE' AND (dayNum = :dayNum OR dayNum = :dayNum+1) AND monthNum = :month AND yearNum = :year)")
    fun loadAnimalDoForTodayAndTomorrow(toDay: String,tomorrow: String, month: Int , year: Int, dayNum : Int ): Flow<List<AnimalDo>>

    //Occupation
    @Insert
    suspend fun insertOccupation(occupation: Occupation) : Long

    @Update
    suspend fun updateOccupation(occupation: Occupation)

    @Delete
    suspend fun deleteOccupation(occupation: Occupation)

    @Query("SELECT * FROM Occupation")
    fun loadAllOccupation() : Flow<List<Occupation>>

    @Query("SELECT * FROM Occupation WHERE idOccupation = :idAct")
    fun loadAnOccupation(idAct:Int):Flow<Occupation>


    //SpeciesDo
    @Insert
    suspend fun insertSpeciesDo(speciesDo: SpeciesDo) : Long

    @Update
    suspend fun updateSpeciesDo(speciesDo: SpeciesDo)

    @Delete
    suspend fun deleteSpeciesDo(speciesDo: SpeciesDo)

    @Query("SELECT * FROM SpeciesDo WHERE idSpecies = :idSpe")
    fun loadOccupationsOfASpecies(idSpe: Int) : Flow<List<SpeciesDo>>

    @Query("SELECT * FROM SpeciesDo")
    fun loadAllOccupationsOfAllSpecies() : Flow<List<SpeciesDo>>

    @Query("DELETE FROM SpeciesDo WHERE idSpecies = :idSpecies AND idOccupation = :idOccupation")
    suspend fun deleteSpeciesDoById(idSpecies: Int, idOccupation: Int)

}