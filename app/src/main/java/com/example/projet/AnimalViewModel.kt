package com.example.projet

import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.projet.database.AnimalDo
import com.example.projet.database.Animals
import com.example.projet.database.AnimalsDB
import com.example.projet.database.Days
import com.example.projet.database.Occupation
import com.example.projet.database.RecurrenceType
import com.example.projet.database.Species
import com.example.projet.database.SpeciesDo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


const val ANIMAL_VIEW_MODEL_TAG = "ViewModel"

class AnimalViewModel(application: Application) : AndroidViewModel(application) {
    private val dao by lazy { AnimalsDB.getDataBase(application).ourDao() }
    var erreurIns= mutableIntStateOf(0)

    fun addOccupationAndSpeciesDo(
        nom: String, description: String, listToAdd: List<Int>,
        heure: Int, minute: Int,
        recurrenceType: RecurrenceType, days: Days,
        cascadeAnimals: Boolean
    ){
        val inserted = Occupation(
            name = nom, description = description,
            heure = heure, minute = minute,
            recurrenceType = recurrenceType, days = days)
        viewModelScope.launch(Dispatchers.IO) {
            val id = withContext(Dispatchers.IO) {
                dao.insertOccupation(inserted)
            }
            if (id == -1L) {
                erreurIns.intValue = 1
                Log.d(
                    ANIMAL_VIEW_MODEL_TAG,
                    "RoomDB insert failed with ${erreurIns.intValue} errors"
                )
            } else {
                erreurIns.intValue = 2
                Log.d(
                    ANIMAL_VIEW_MODEL_TAG,
                    "RoomDB insert succeeded with ID: $id"
                )
                inserted.apply { idOccupation = id.toInt() }
            }
            listToAdd.forEach { idS ->
                addSpeciesDo(
                    idS,
                    inserted.idOccupation,
                    inserted.heure,
                    inserted.minute,
                    inserted.recurrenceType,
                    inserted.days,
                    cascadeAnimals
                )
            }
        }
    }

    fun addAnimal(name: String, idSpecies: Int, idOccupation: List<Int>){
        viewModelScope.launch(Dispatchers.IO) {
                val idAni = dao.insertAnimals(Animals(idSpecies = idSpecies, nom = name))
                if (idAni == -1L) {
                    erreurIns.intValue = 1
                } else {
                    erreurIns.intValue = 2
                }
            remplirAnimalDo(idAni.toInt(), idSpecies, idOccupation)
        }
    }

    fun modifAnimal(animals: Animals){
        viewModelScope.launch(Dispatchers.IO) {
                dao.updateAnimals(animals)
                erreurIns.intValue = 3
        }
    }

    suspend fun modifAnimalDo(
        id: Int,
        idOccupation: Int,
        heure: Int,
        minute: Int,
        recurrenceType: RecurrenceType = RecurrenceType.DAILY,
        days: Days = Days.NULL,
        month: Int = 12,
        dayNum: Int = 24,
        yearNum: Int = 1998
    ){
        val animalDo = AnimalDo(idAnimal = id, idOccupation = idOccupation,
            heure = heure  , recurrenceType = recurrenceType,
            days = days, monthNum = month, minute = minute,
            dayNum = dayNum, yearNum = yearNum)
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateAnimalDo(animalDo)
        }
        val data = ourWorkerManager.buildDataFrom(
            getAnimalNameFromId(id),
            getOccupationNameFromId(idOccupation),
            recurrenceType.getChannelId(),
            "$idOccupation+$id+${recurrenceType.numberInt}".hashCode()
        )
        ourWorkerManager.scheduleNotification(animalDo , data)
    }

    fun modifSpeciesDo(
        id: Int,
        idOccupation: Int,
        heure: Int,
        minute: Int,
        recTypeValue: RecurrenceType,
        days: Days,
        cascadeAnimals: Boolean
    ){
        viewModelScope.launch(Dispatchers.IO) {
            val toUpdate = SpeciesDo(idSpecies = id, idOccupation = idOccupation, heure = heure  , minute = minute, recurrenceType = recTypeValue, days = days)
            dao.updateSpeciesDo(toUpdate)
            if (cascadeAnimals)
                modifAnimalDoS(toUpdate)
        }
    }

    private fun remplirAnimalDo(id: Int, idSpecies: Int, idOccupation: List<Int>) {
        viewModelScope.launch(Dispatchers.IO) {
            val occSpecies = dao.loadOccupationsOfASpecies(idSpecies).first()
            for (i in idOccupation.indices) {
                val occupation = occSpecies.find { it.idSpecies == idSpecies && it.idOccupation == idOccupation[i] }
                if (occupation != null) {
                    addAnimalDo(
                        idAnimal = id,
                        idOccupation = idOccupation[i],
                        heure = occupation.heure,
                        minute = occupation.minute,
                        days = occupation.days ?: Days.NULL,
                    )
                } else {
                    addAnimalDo(
                        idAnimal = id, idOccupation = idOccupation[i], heure = 12, minute = 12
                    )
                }
            }
        }
    }

    private fun remplirAnimalDo(id: Int, idSpecies: Int, idOccupation: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val occSpecies = dao.loadOccupationsOfASpecies(idSpecies).first()
            val occupation = occSpecies.find { it.idSpecies == idSpecies && it.idOccupation == idOccupation }
            if (occupation != null) {
                if(occupationOfAllAnimals.first().find
                    { it.idAnimal == id && it.idOccupation == idOccupation } == null){
                    addAnimalDo(
                        idAnimal = id,
                        idOccupation = idOccupation,
                        recurrenceType = occupation.recurrenceType,
                        heure = occupation.heure,
                        minute = occupation.minute,
                        days = occupation.days ?: Days.NULL,
                    )
                } else {
                    modifAnimalDo(
                        id,
                        idOccupation = idOccupation,
                        recurrenceType = occupation.recurrenceType,
                        heure = occupation.heure,
                        minute = occupation.minute,
                        days = occupation.days ?: Days.NULL,
                    )
                }
            } else {
                addAnimalDo(
                    idAnimal = id, idOccupation = idOccupation, heure = 12, minute = 12
                )
            }

        }
    }


    suspend fun addAnimalDo(
        idAnimal: Int,
        idOccupation: Int,
        heure: Int = 0,
        minute: Int = 0,
        recurrenceType: RecurrenceType = RecurrenceType.DAILY,
        mounth: Int = 0,
        days: Days = Days.NULL,
        yearNum : Int =  0,
        dayNum : Int = 0
    ){
        val animalDo = AnimalDo(
            idAnimal = idAnimal, idOccupation = idOccupation,
            recurrenceType = recurrenceType, monthNum = mounth,
            days = days, heure = heure,
            minute = minute, yearNum = yearNum,
            dayNum = dayNum)
        viewModelScope.launch(Dispatchers.IO) {
            if (-1L == dao.insertAnimalDo(animalDo))
                erreurIns.intValue = 1
            else
                erreurIns.intValue = 2
            Log.d(
                ANIMAL_VIEW_MODEL_TAG,
                "On a lancer la bd ? et on appel insert et on a eu ${erreurIns.intValue}"
            )
        }
        ourWorkerManager.scheduleNotification(animalDo ,
            ourWorkerManager.buildDataFrom(
                getAnimalNameFromId(idAnimal),
                getOccupationNameFromId(idOccupation),
                recurrenceType.getChannelId(),
                "$idOccupation+$idAnimal+${recurrenceType.numberInt}".hashCode()
            ))
    }


    fun suppAnimalDo(idAnimal: Int,idOccupation: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            ourWorkerManager.suppressNotification(
                dao.loadOccupationsOfAnAnimal(idAnimal, idOccupation).firstOrNull())
            dao.deleteAnimalDoById(idAnimal = idAnimal, idOccupation = idOccupation)
            erreurIns.intValue = 4
        }
    }

    fun suppSpeciesDo(idSpecies: Int, idOccupation: Int, doModifCascadeAnimal: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteSpeciesDoById(idSpecies = idSpecies, idOccupation = idOccupation)
            erreurIns.intValue = 4
            if(doModifCascadeAnimal){
                occupationOfAllAnimals.first().forEach{
                        occA ->
                    val ani = animals.first().find { it.idSpecies == idSpecies }
                    if (occA.idOccupation == idOccupation &&
                        occA.idAnimal ==ani?.idAnimal ){
                        suppAnimalDo(occA.idAnimal, idOccupation)
                    }
                }
            }
        }
    }

    fun addSpeciesDo(
        idSpecies: Int,
        idOccupation: Int,
        heure: Int = 0,
        minute: Int = 0,
        recurrenceType: RecurrenceType = RecurrenceType.UNKNOWN,
        days: Days?,
        addToAnimalDo: Boolean
    ){
        viewModelScope.launch(Dispatchers.IO) {
            if (-1L == dao.insertSpeciesDo(
                    SpeciesDo(
                        idSpecies = idSpecies,
                        idOccupation = idOccupation,
                        heure = heure,
                        minute = minute,
                        days = days ?: Days.NULL,
                        recurrenceType = recurrenceType
                    )
                )
            )
                erreurIns.intValue = 1
            else
                erreurIns.intValue = 2
            if (addToAnimalDo){
                animals.first().forEach{ animal ->
                    if(idSpecies == animal.idSpecies)
                    remplirAnimalDo(animal.idAnimal, idSpecies, idOccupation)
                }
            }
        }
    }

    fun getAnimalDo(idAnimal: Int){
        viewModelScope.launch(Dispatchers.IO) {
            occupationOfAnAnimal = dao.loadOccupationsOfAnAnimal(idAnimal)
        }
    }

    fun getSpeciesDo(idSpecies: Int){
        viewModelScope.launch(Dispatchers.IO) {
            occupationOfASpecies = dao.loadOccupationsOfASpecies(idSpecies)
        }
    }

    private fun remplirSpeciesDo(id: Int, occ: List<Int>,
                                 cascadeAnimals: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            for (i in occ.indices) {
                val occupation = getOccupationFromId(occ[i]).first()
                addSpeciesDo(idSpecies = id, idOccupation = occ[i],
                    recurrenceType = occupation.recurrenceType,
                    days = occupation.days,
                    heure = occupation.heure,
                    minute = occupation.minute,
                    addToAnimalDo = cascadeAnimals)

            }
        }
    }

    fun getOccupationFromId(i: Int): Flow<Occupation> {
        return dao.loadAnOccupation(i)
    }


    fun modifSpecies(species: Species){
        viewModelScope.launch(Dispatchers.IO) {
                dao.updateSpecies(species)
                erreurIns.intValue = 3
                Log.d(
                    ANIMAL_VIEW_MODEL_TAG,
                    "modif de la bd et on a eu ${erreurIns.intValue}"
                )
        }
    }

    private fun modifSpeciesDoS(occupation: Occupation) {
        viewModelScope.launch(Dispatchers.IO) {
            occupationsSpecies.first().forEach{
                occS ->
                if (occS.idOccupation == occupation.idOccupation){
                    modifSpeciesDo(
                        occS.idSpecies,
                        occupation.idOccupation,
                        occupation.heure,
                        occupation.minute,
                        occupation.recurrenceType,
                        occupation.days ?: Days.NULL,
                        false
                    )
                }
            }
        }
    }

    private fun modifAnimalDoS(occupation: Occupation) {
        viewModelScope.launch(Dispatchers.IO) {
            occupationOfAllAnimals.first().forEach{
                    occA ->
                if (occA.idOccupation == occupation.idOccupation){
                    modifAnimalDo(
                        occA.idAnimal,
                        occupation.idOccupation,
                        occupation.heure,
                        occupation.minute,
                        occupation.recurrenceType,
                        occupation.days ?: Days.NULL
                    )
                }
            }
        }
    }

    private fun modifAnimalDoS(occupation: SpeciesDo) {
        viewModelScope.launch(Dispatchers.IO) {
            occupationOfAllAnimals.first().forEach{
                    occA ->
                if (occA.idOccupation == occupation.idOccupation){
                    modifAnimalDo(
                        occA.idAnimal,
                        occupation.idOccupation,
                        occupation.heure,
                        occupation.minute,
                        occupation.recurrenceType,
                        occupation.days ?: Days.NULL
                    )
                }
            }
        }
    }

    fun modifOccupation(occupation: Occupation,
                        cascadeSpecies: Boolean,
                        cascadeAnimals: Boolean){
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateOccupation(occupation)
            erreurIns.intValue = 3
            Log.d(
                ANIMAL_VIEW_MODEL_TAG,
                "modif de la bd et on a eu ${erreurIns.intValue}"
            )
            if (cascadeSpecies)
                modifSpeciesDoS(occupation)
            if (cascadeAnimals)
                modifAnimalDoS(occupation)
        }
    }

    fun suppAnimal(animals: Animals) {
        viewModelScope.launch(Dispatchers.IO) {
            ourWorkerManager.suppressNotification(
                dao.loadOccupationsOfAnAnimal(idAni = animals.idAnimal).firstOrNull())
            dao.deleteAnimals(animals)
            erreurIns.intValue = 4
        }
    }

    fun suppSpecies(species: Species) {
        viewModelScope.launch(Dispatchers.IO) {
            ourWorkerManager.suppressNotification(
                dao.loadAnimalDoFromASpecies(idSpecies = species.idSpecies).firstOrNull())
            dao.deleteSpecies(species)
            erreurIns.intValue = 4
        }
    }

    fun suppOccupation(occupation: Occupation) {
        viewModelScope.launch(Dispatchers.IO) {
            ourWorkerManager.suppressNotification(
                dao.loadAnimalDoOfOneOccupation(idOccupation = occupation.idOccupation).firstOrNull())
            dao.deleteOccupation(occupation)
            erreurIns.intValue = 4
        }
    }

    fun occupationOfTodayAndTomorrow (
        days: Days, month: Int,
        tomorrow: Days , year: Int,
        dayNum : Int) : Flow<List<AnimalDo>> {
        return dao.loadAnimalDoForTodayAndTomorrow(
            days.name, tomorrow = tomorrow.name,
            month = month, year = year, dayNum = dayNum)
    }

    suspend fun getAnimalNameFromId(idAnimal: Int): String {
        val animal = dao.loadAnAnimal(idAnimal).firstOrNull()
            ?: Animals(idAnimal = 0, idSpecies = 0, nom = "UNKNOWN")
        return animal.nom
    }

    suspend fun getOccupationNameFromId(idOccupation: Int): String {
        val occupation = dao.loadAnOccupation(idOccupation).firstOrNull()
            ?: Occupation(idOccupation = 0, name = "UNKNOWN", recurrenceType = RecurrenceType.UNIQUE, description = "UNKNOWN")
        return occupation.name
    }

    fun addSpeciesDo(idSpecies: Int, idOccupation: Int, addToAnimalDo: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val occupation = occupations.first().find { it.idOccupation == idOccupation }
            if (occupation != null) {
                if (-1L == dao.insertSpeciesDo(
                        SpeciesDo(
                            idSpecies = idSpecies,
                            idOccupation = idOccupation,
                            heure = occupation.heure,
                            minute = occupation.minute,
                            days = occupation.days,
                            recurrenceType = occupation.recurrenceType
                        )
                    )
                )
                    erreurIns.intValue = 1
                else
                    erreurIns.intValue = 2
            }
            if (addToAnimalDo){
                animals.first().forEach{ animal ->
                    if(idSpecies == animal.idSpecies)
                        remplirAnimalDo(animal.idAnimal, idSpecies, idOccupation)
                }
            }
        }
    }


    fun addSpeciesAndSpeciesDo(
        nom: String,
        description: String,
        listToAdd: SnapshotStateList<Int>
    ) {
        val inserted = Species(
            nom = nom, description = description)
        viewModelScope.launch(Dispatchers.IO) {
            val id = withContext(Dispatchers.IO) {
                dao.insertSpecies(inserted)
            }
            if (id == -1L) {
                erreurIns.intValue = 1
                Log.d(
                    ANIMAL_VIEW_MODEL_TAG,
                    "RoomDB insert failed with ${erreurIns.intValue} errors"
                )
            } else {
                erreurIns.intValue = 2
                Log.d(
                    ANIMAL_VIEW_MODEL_TAG,
                    "RoomDB insert succeeded with ID: $id"
                )
                inserted.apply { idSpecies = id.toInt() }
            }
            listToAdd.forEach { idOcc ->
                val occ =occupations.first().find { it.idOccupation == idOcc }
                if (occ != null)
                addSpeciesDo(
                    inserted.idSpecies,
                    idOcc,
                    occ.heure,
                    occ.minute,
                    occ.recurrenceType,
                    occ.days,
                    false
                )
            }
        }
    }

    var occupationOfAnAnimal: Flow<List<AnimalDo>> = emptyFlow()
    var occupationOfASpecies: Flow<List<SpeciesDo>> = emptyFlow()
    val occupations = dao.loadAllOccupation()
    val occupationsSpecies = dao.loadAllOccupationsOfAllSpecies()
    val occupationOfAllAnimals = dao.loadAllOccupationsOfAllAnimal()
    val species = dao.loadAllSpecies()
    val animals = dao.loadAllAnimals()
}
