package com.example.projet

import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.projet.database.AnimalDo
import com.example.projet.database.Animals
import com.example.projet.database.Occupation
import com.example.projet.database.AnimalsDB
import com.example.projet.database.Species
import com.example.projet.database.SpeciesDo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch

//CLASS PAR LA QUELLE ON FAIT LES APPEL A LA BDD IL FAUT PASSER PAR ICI
//Des quil y a besoin d'une nouvelle requete on passe parici une nouvelle fun ou var combiner a une fonction du DOA + de la table en question

const val ANIMAL_VIEW_MODEL_TAG = "ViewModel"

class AnimalViewModel(application: Application) : AndroidViewModel(application) {
    private val dao by lazy { AnimalsDB.getDataBase(application).ourDao() }
    private val listOccupationName = application.resources.getStringArray(R.array.occupationsName)
    private val listOccupationDesc = application.resources.getStringArray(R.array.occupationsDesc)
    private val listAnimalsName = application.resources.getStringArray(R.array.animalsName)
    private val listSpeciesName = application.resources.getStringArray(R.array.speciesName)
    private val listDescription = application.resources.getStringArray(R.array.speciesName)
    var erreurIns= mutableStateOf(0)

    fun remplirOccupation() {
        Log.d(ANIMAL_VIEW_MODEL_TAG, "Filling occupations table")
        for (i in listOccupationDesc.indices){
            addOccupation(name = listOccupationName[i], desc = listOccupationDesc[i])
        }
        Log.d(ANIMAL_VIEW_MODEL_TAG, "filling complete")
    }

    fun addOccupation(name:String, desc:String) {
        viewModelScope.launch(Dispatchers.IO) {
                if (-1L == dao.insertOccupation(Occupation(name = name, description = desc)))
                    erreurIns.value = 1
                else
                    erreurIns.value = 2
                Log.d(
                    ANIMAL_VIEW_MODEL_TAG,
                    "On a lancer la bd ? et on appel insert et on a eu ${erreurIns.value}"
                )
        }
    }

    fun addAnimal(name:String, idSpecies: Int, idOccupation: List<Int>){
        viewModelScope.launch(Dispatchers.IO) {
                val idAni = dao.insertAnimals(Animals(idSpecies = idSpecies, nom = name))
                if (idAni == -1L) {
                    erreurIns.value = 1
                } else {
                    erreurIns.value = 2
                }
            remplirAnimalDo(idAni.toInt(), idOccupation)
        }
    }

    fun modifAnimal(animals: Animals){
        viewModelScope.launch(Dispatchers.IO) {
                dao.updateAnimals(animals)
                erreurIns.value = 4
        }
    }

    fun modifAnimalDo(id: Int, idOccupation: List<Int>, periodicity: List<String> , description: List<String>){
        viewModelScope.launch(Dispatchers.IO) {
            for (i in idOccupation.indices){
                dao.updateAnimalDo(AnimalDo(idAnimal = 1, idOccupation = idOccupation[i], heure = 1 , minute = 1, description = ""))
            }
        }
    }

    fun remplirAnimalDo(id: Int, idOccupation: List<Int>){
        for (i in idOccupation.indices){
            addAnimalDo(idAnimal = id, idOccupation = idOccupation[i])
        }
    }

    fun addAnimalDo(idAnimal:Int, idOccupation:Int){
        viewModelScope.launch(Dispatchers.IO) {
            if (-1L == dao.insertAnimalDo(AnimalDo(idAnimal = idAnimal, idOccupation = idOccupation,heure = 1, minute = 1, description = "test ${idAnimal}")))
                erreurIns.value = 1
            else
                erreurIns.value = 2
            Log.d(
                ANIMAL_VIEW_MODEL_TAG,
                "On a lancer la bd ? et on appel insert et on a eu ${erreurIns.value}"
            )
        }
    }

    fun suppAnimalDo(idAnimal: Int,idOccupation: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteAnimalDoById(idAnimal = idAnimal, idOccupation = idOccupation)
            erreurIns.value = 5
        }
    }

    fun getAnimalDo(idAnimal: Int){
        viewModelScope.launch(Dispatchers.IO) {
           occupationOfAnAnimal = dao.loadOccupationsOfAnAnimal(idAnimal)
        }
    }

    fun addSpecies(name:String, desc: String){
        viewModelScope.launch(Dispatchers.IO) {
                if (-1L == dao.insertSpecies(Species(nom = name, description = desc)))
                    erreurIns.value = 1
                else
                    erreurIns.value = 2
                Log.d(
                    ANIMAL_VIEW_MODEL_TAG,
                    "On a lancer la bd ? et on appel insert et on a eu ${erreurIns.value}"
                )
        }
    }


    fun modifSpecies(species: Species){
        viewModelScope.launch(Dispatchers.IO) {
                dao.updateSpecies(species)
                erreurIns.value = 4
                Log.d(
                    ANIMAL_VIEW_MODEL_TAG,
                    "modif de la bd et on a eu ${erreurIns.value}"
                )
        }
    }

    fun modifOccupation(occupation: Occupation){
        viewModelScope.launch(Dispatchers.IO) {
                dao.updateOccupation(occupation)
                erreurIns.value = 4
                Log.d(
                    ANIMAL_VIEW_MODEL_TAG,
                    "modif de la bd et on a eu ${erreurIns.value}"
                )
        }
    }

    fun suppAnimal(animals: Animals) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteAnimals(animals)
            erreurIns.value = 5
        }
    }

    fun suppSpecies(species: Species) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteSpecies(species)
            erreurIns.value = 5
        }
    }

    fun suppOccupation(occupation: Occupation) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteOccupation(occupation)
            erreurIns.value = 5
        }
    }


    fun addSpeciesDo(speciesDo: SpeciesDo){
        viewModelScope.launch(Dispatchers.IO) {
            if (-1L == dao.insertSpeciesDo(speciesDo))
                erreurIns.value = 1
            else
                erreurIns.value = 2

        }
    }

    fun deleteSpeciesDo(speciesDo: SpeciesDo) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteSpeciesDo(speciesDo)
            erreurIns.value = 5
        }
    }

    fun modifSpeciesDo(speciesDo: SpeciesDo){
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateSpeciesDo(speciesDo)
            erreurIns.value = 4
        }
    }

    var occupationOfAnAnimal: Flow<List<AnimalDo>> = emptyFlow()
    val occupations = dao.loadAllOccupation()
    val occupationsSpecies = dao.loadAllOccupationsOfAllSpecies()
    val occupationOfAllAnimals = dao.loadAllOccupationsOfAllAnimal()
    val species = dao.loadAllSpecies()
    val animals = dao.loadAllAnimals()
}
