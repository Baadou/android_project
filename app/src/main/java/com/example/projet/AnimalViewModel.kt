package com.example.projet

import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableIntStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.projet.database.AnimalDo
import com.example.projet.database.Animals
import com.example.projet.database.Occupation
import com.example.projet.database.AnimalsDB
import com.example.projet.database.Days
import com.example.projet.database.RecurrenceType
import com.example.projet.database.Species
import com.example.projet.database.SpeciesDo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.time.LocalTime


const val ANIMAL_VIEW_MODEL_TAG = "ViewModel"

class AnimalViewModel(application: Application) : AndroidViewModel(application) {
    private val dao by lazy { AnimalsDB.getDataBase(application).ourDao() }
    var erreurIns= mutableIntStateOf(0)


    fun addOccupation(name:String, desc:String) {
        viewModelScope.launch(Dispatchers.IO) {
            if (-1L == dao.insertOccupation(Occupation(name = name, description = desc)))
                erreurIns.intValue = 1
            else
                erreurIns.intValue = 2
            Log.d(
                ANIMAL_VIEW_MODEL_TAG,
                "RoomDB launched we call insert we have ${erreurIns.intValue} errors"
                )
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
        month: Int = 12,
        days: Days = Days.NULL,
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
        val data = ourWorkerManager.buildDataFrom(getAnimalNameFromId(id),
            getOccupationNameFromId(idOccupation),
            recurrenceType.getChannelId(),
            LocalTime.now().nano*recurrenceType.numberInt)
        ourWorkerManager.scheduleNotification(animalDo , data)
    }

    fun modifSpeciesDo(
        id: Int,
        idOccupation: Int,
        heure: Int,
        minute: Int,
        recTypeValue: RecurrenceType,
        days: Days,
        month: Int
    ){
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateSpeciesDo(SpeciesDo(idSpecies = id, idOccupation = idOccupation, heure = heure  , minute = minute, recurrenceType = recTypeValue, days = days, monthNum = month))
        }
        //TODO ajouter au autre animalDo ? appeler remplireanimal do qui doi etre modif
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
                    //TODO QUELLE GENRE DE CAS DEVRAIS ETRE ERR ?
                    addAnimalDo(
                        idAnimal = id, idOccupation = idOccupation[i], heure = 12, minute = 12
                    )
                }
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
            ourWorkerManager.buildDataFrom(getAnimalNameFromId(idAnimal),
                getOccupationNameFromId(idOccupation),
                recurrenceType.getChannelId(),
                LocalTime.now().nano*recurrenceType.numberInt))
    }

    suspend fun addAnimalDo(
        idAnimal: Int,
        idOccupation: Int){
        val hour = 0
        val minute = 0
        val recurrenceType: RecurrenceType = RecurrenceType.DAILY
        val month = 0
        val days: Days = Days.NULL
        val yearNum =  0
        val dayNum = 0
        val animalDo =
            AnimalDo(
                idAnimal = idAnimal, idOccupation = idOccupation,
                recurrenceType = recurrenceType, monthNum = month,
                days = days, heure = hour,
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
            ourWorkerManager.buildDataFrom(getAnimalNameFromId(idAnimal),
                getOccupationNameFromId(idOccupation),
                recurrenceType.getChannelId(),
                LocalTime.now().nano*recurrenceType.numberInt))
    }


    fun suppAnimalDo(idAnimal: Int,idOccupation: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            ourWorkerManager.suppressNotification(
                dao.loadOccupationsOfAnAnimal(idAnimal, idOccupation).firstOrNull())
            dao.deleteAnimalDoById(idAnimal = idAnimal, idOccupation = idOccupation)
            erreurIns.intValue = 4
        }
    }

    fun suppSpeciesDo(idSpecies: Int, idOccupation: Int) {
        //TODO SI WITH OPTION
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteSpeciesDoById(idSpecies = idSpecies, idOccupation = idOccupation)
            erreurIns.intValue = 4
        }
    }

    fun addSpeciesDo(idSpecies:Int, idOccupation:Int, heure: Int = 0, minute: Int = 0){
        viewModelScope.launch(Dispatchers.IO) {
            if (-1L == dao.insertSpeciesDo(
                    SpeciesDo(
                        idSpecies = idSpecies,
                        idOccupation = idOccupation,
                        heure = heure,
                        minute = minute
                    )
                )
            )
                erreurIns.intValue = 1
            else
                erreurIns.intValue = 2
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

    fun addSpecies(name:String, desc: String, occ: List<Int>){
        viewModelScope.launch(Dispatchers.IO) {
            val idSpecies = dao.insertSpecies(Species(nom = name, description = desc))
            if (idSpecies == -1L)
                erreurIns.intValue = 1
            else
                erreurIns.intValue = 2
            Log.d(
                ANIMAL_VIEW_MODEL_TAG,
                "On a lancer la bd ? et on appel insert et on a eu ${erreurIns.intValue}"
            )
            remplirSpeciesDo(idSpecies.toInt(), occ)
        }
    }

    private fun remplirSpeciesDo(id: Int, occ: List<Int>) {
        viewModelScope.launch(Dispatchers.IO) {
            for (i in occ.indices) {
                addSpeciesDo(idSpecies = id, idOccupation = occ[i])
            }
        }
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

    fun modifOccupation(occupation: Occupation){
        viewModelScope.launch(Dispatchers.IO) {
                dao.updateOccupation(occupation)
                erreurIns.intValue = 3
                Log.d(
                    ANIMAL_VIEW_MODEL_TAG,
                    "modif de la bd et on a eu ${erreurIns.intValue}"
                )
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

    private suspend fun getAnimalNameFromId(idAnimal: Int): String {
        val animal = dao.loadAnAnimal(idAnimal).firstOrNull()
            ?: Animals(idAnimal = 0, idSpecies = 0, nom = "UNKNOWN")
        return animal.nom
    }

    private suspend fun getOccupationNameFromId(idOccupation: Int): String {
        val occupation = dao.loadAnOccupation(idOccupation).firstOrNull()
            ?: Occupation(idOccupation = 0, name = "UNKNOWN", recurrenceType = RecurrenceType.UNIQUE, description = "UNKNOWN")
        return occupation.name
    }

    var occupationOfAnAnimal: Flow<List<AnimalDo>> = emptyFlow()
    var occupationOfASpecies: Flow<List<SpeciesDo>> = emptyFlow()
    val occupations = dao.loadAllOccupation()
    val occupationsSpecies = dao.loadAllOccupationsOfAllSpecies()
    val occupationOfAllAnimals = dao.loadAllOccupationsOfAllAnimal()
    val species = dao.loadAllSpecies()
    val animals = dao.loadAllAnimals()
}
