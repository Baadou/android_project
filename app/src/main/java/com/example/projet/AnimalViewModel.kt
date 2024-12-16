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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.system.exitProcess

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
            val exists = dao.occupationExists(name)
            if (exists == 0) {
                if (-1L == dao.insertOccupation(Occupation(name = name, description = desc)))
                    erreurIns.value = 1
                else
                    erreurIns.value = 2
                Log.d(
                    ANIMAL_VIEW_MODEL_TAG,
                    "On a lancer la bd ? et on appel insert et on a eu ${erreurIns.value}"
                )
            } else{
                erreurIns.value = 3
            }
        }
    }

//    fun remplirAnimal(){
//        Log.d("RoomDB", "On lance le remplissage de Animals ")
//        for (i in 0..<listAnimalsName.size){
//            addAnimal(idSpecies = i+1,name = listAnimalsName[i], )
//        }
//        Log.d("RoomDB", "a la fin on ")
//    }

    fun addAnimal(name:String, idSpecies: Int, idOccupation: List<Int>){
        viewModelScope.launch(Dispatchers.IO) {
            val exists = dao.animalExists(name)
            if (exists == 0) {
                val idAni = dao.insertAnimals(Animals(idSpecies = idSpecies, nom = name))
                if (idAni == -1L) {
                    erreurIns.value = 1
                } else {
                    erreurIns.value = 2
                }
                remplirAnimalDo(idAni.toInt(), idOccupation)
            } else {
                erreurIns.value = 3
            }
        }
    }

    fun modifAnimal(id: Int, name:String, idSpecies: Int, idOccupation: List<Int>){
        viewModelScope.launch(Dispatchers.IO) {
            val ani = dao.loadAnAnimal(id)
            val exists = dao.animalExists(name)
            if (exists == 0 || name == ani.nom) {
                dao.updateAnimals(Animals(idSpecies = idSpecies, nom = name).apply {
                    idAnimal = id
                })
                newAnimalDoList(id, idOccupation)
                erreurIns.value = 4
            } else {
                erreurIns.value = 3
            }
        }
    }

    fun newAnimalDoList(id: Int, idOccupation: List<Int>){
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteAnimalDoAllOfAnAnimal(id)
            remplirAnimalDo(id, idOccupation)
        }
    }

    fun modifAnimalDo(id: Int, idOccupation: List<Int>, periodicity: List<String> , description: List<String>){
        viewModelScope.launch(Dispatchers.IO) {
            for (i in idOccupation.indices){
                dao.updateAnimalDo(AnimalDo(idAnimal = dao.loadAnAnimal(id).idAnimal, idOccupation = idOccupation[i], periodicity = 0 , description = ""))
            }
        }
    }

    fun remplirAnimalDo(id: Int, idOccupation: List<Int>){
        for (i in idOccupation.indices){
            addAnimalDo(idAnimal = dao.loadAnAnimal(id).idAnimal, idOccupation = idOccupation[i], periodicity = 0)
        }
    }

    fun addAnimalDo(idAnimal:Int, idOccupation:Int, periodicity:Int){
        viewModelScope.launch(Dispatchers.IO) {
            if (-1L == dao.insertAnimalDo(AnimalDo(idAnimal = idAnimal, idOccupation = idOccupation, periodicity = periodicity, description = "test ${idAnimal}")))
                erreurIns.value = 1
            else
                erreurIns.value = 2
            Log.d(
                ANIMAL_VIEW_MODEL_TAG,
                "On a lancer la bd ? et on appel insert et on a eu ${erreurIns.value}"
            )
        }
    }

    fun remplirSpecies(){
        Log.d("RoomDB", "On lance le remplissage de Species ")
        for (i in listSpeciesName.indices){
            addSpecies(name = listSpeciesName[i], desc = listDescription[i])
        }
        Log.d("RoomDB", "a la fin on ")
    }

    fun addSpecies(name:String, desc: String){
        viewModelScope.launch(Dispatchers.IO) {
            val exists = dao.speciesExists(name)
            if (exists == 0) {
                if (-1L == dao.insertSpecies(Species(nom = name, description = desc)))
                    erreurIns.value = 1
                else
                    erreurIns.value = 2
                Log.d(
                    ANIMAL_VIEW_MODEL_TAG,
                    "On a lancer la bd ? et on appel insert et on a eu ${erreurIns.value}"
                )
            } else{
                erreurIns.value = 3
            }
        }
    }

    fun modifSpecies(id: Int, name:String, desc: String){
        viewModelScope.launch(Dispatchers.IO) {
            val spe = dao.loadASpecies(id)
            val exists = dao.speciesExists(name)
            if (exists == 0 || name == spe.nom){
                dao.updateSpecies(Species(nom = name, description = desc).apply { idSpecies = id })
                erreurIns.value = 4
                Log.d(
                    ANIMAL_VIEW_MODEL_TAG,
                    "modif de la bd et on a eu ${erreurIns.value}"
                )
            } else {
                erreurIns.value = 3
            }
        }
    }

    fun modifOccupation(id: Int, name:String, desc: String){
        viewModelScope.launch(Dispatchers.IO) {
            val occ = dao.loadAnOccupation(id)
            val exists = dao.occupationExists(name)
            if(exists == 0 || name == occ.nom){
                dao.updateOccupation(Occupation(name = name, description = desc).apply { idOccupation = id })
                erreurIns.value = 4
                Log.d(
                    ANIMAL_VIEW_MODEL_TAG,
                    "modif de la bd et on a eu ${erreurIns.value}"
                )
            } else {
                erreurIns.value = 3
            }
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

    fun addSpeciesDo(idSpecies:Int, idOccupation:Int, periodicity:String){

    }

    val occupations = dao.loadAllOccupation()
    val occupationsSpecies = dao.loadAllOccupationsOfASpecies()
    val occupationAnimals = dao.loadAllOccupationsOfAnAnimal()
    val species = dao.loadAllSpecies()
    val animals = dao.loadAllAnimals()
}
