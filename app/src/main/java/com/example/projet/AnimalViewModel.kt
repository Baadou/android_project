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
import kotlinx.coroutines.launch

//CLASS PAR LA QUELLE ON FAIT LES APPEL A LA BDD IL FAUT PASSER PAR ICI
//Des quil y a besoin d'une nouvelle requete on passe parici une nouvelle fun ou var combiner a une fonction du DOA + de la table en question

const val ANIMAL_VIEW_MODEL_TAG = "ViewModel"

class AnimalViewModel(application: Application) : AndroidViewModel(application) {
    private val dao by lazy { AnimalsDB.getDataBase(application).ourDao() }
//    private val listOccupationName = application.resources.getStringArray(R.array.occupationsName)
//    private val listOccupationDesc = application.resources.getStringArray(R.array.occupationsDesc)
//    private val listAnimalsName = application.resources.getStringArray(R.array.animalsName)
//    private val listSpeciesName = application.resources.getStringArray(R.array.speciesName)
//    private val listDescription = application.resources.getStringArray(R.array.speciesName)
    var erreurIns= mutableIntStateOf(0)

//    fun remplirOccupation() {
//        Log.d(ANIMAL_VIEW_MODEL_TAG, "Filling occupations table")
//        for (i in listOccupationDesc.indices){
//            addOccupation(name = listOccupationName[i], desc = listOccupationDesc[i])
//        }
//        Log.d(ANIMAL_VIEW_MODEL_TAG, "filling complete")
//    }

    fun addOccupation(name:String, desc:String) {
        viewModelScope.launch(Dispatchers.IO) {
                if (-1L == dao.insertOccupation(Occupation(name = name, description = desc)))
                    erreurIns.intValue = 1
                else
                    erreurIns.intValue = 2
                Log.d(
                    ANIMAL_VIEW_MODEL_TAG,
                    "On a lancer la bd ? et on appel insert et on a eu ${erreurIns.intValue}"
                )
        }
    }

    fun addAnimal(name:String, idSpecies: Int, idOccupation: List<Int>){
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

    fun modifAnimalDo(id: Int, idOccupation: Int, heure: Int, minute: Int){
        viewModelScope.launch(Dispatchers.IO) {
                dao.updateAnimalDo(AnimalDo(idAnimal = id, idOccupation = idOccupation,
                    heure = heure  , recurrenceType = RecurrenceType.DAILY,
                    days = Days.NULL, monthNum = -1, minute = minute))
        }
    }

    fun modifSpeciesDo(id: Int, idOccupation: Int, heure: Int, minute: Int){
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateSpeciesDo(SpeciesDo(idSpecies = id, idOccupation = idOccupation, heure = heure  , minute = minute))
        }
    }

    private fun remplirAnimalDo(id: Int, idSpecies: Int, idOccupation: List<Int>) {
        viewModelScope.launch(Dispatchers.IO) {
            val occSpecies = dao.loadOccupationsOfASpecies(idSpecies).first()
            for (i in idOccupation.indices) {
                val occupation = occSpecies.find { it.idSpecies == idSpecies && it.idOccupation == idOccupation[i] }
                if (occupation != null) {
                    addAnimalDo(idAnimal = id, idOccupation = idOccupation[i], heure = occupation.heure, minute = occupation.minute)
                } else {
                    addAnimalDo(idAnimal = id, idOccupation = idOccupation[i])
                }
            }
        }
    }


    fun addAnimalDo(idAnimal:Int, idOccupation:Int, heure: Int = 0, minute: Int = 0,
                    recurrenceType: RecurrenceType = RecurrenceType.DAILY,
                    mounth : Int = 0, days: Days = Days.NULL){
        viewModelScope.launch(Dispatchers.IO) {
            if (-1L == dao.insertAnimalDo(AnimalDo(idAnimal = idAnimal, idOccupation = idOccupation,
                    recurrenceType = RecurrenceType.DAILY, monthNum = -1, days = Days.NULL, heure = heure, minute = minute)))
                erreurIns.intValue = 1
            else
                erreurIns.intValue = 2
            Log.d(
                ANIMAL_VIEW_MODEL_TAG,
                "On a lancer la bd ? et on appel insert et on a eu ${erreurIns.intValue}"
            )
        }
    }

    fun suppAnimalDo(idAnimal: Int,idOccupation: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteAnimalDoById(idAnimal = idAnimal, idOccupation = idOccupation)
            erreurIns.intValue = 4
        }
    }

    fun suppSpeciesDo(idSpecies: Int, idOccupation: Int) {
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
            dao.deleteAnimals(animals)
            erreurIns.intValue = 4
        }
    }

    fun suppSpecies(species: Species) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteSpecies(species)
            erreurIns.intValue = 4
        }
    }

    fun suppOccupation(occupation: Occupation) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteOccupation(occupation)
            erreurIns.intValue = 4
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
