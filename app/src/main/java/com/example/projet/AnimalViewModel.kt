package com.example.projet

import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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

    fun remplirAnimal(){
        Log.d("RoomDB", "On lance le remplissage de Animals ")
        for (i in 0..<listAnimalsName.size){
            addAnimal(idSpecies = i+1,name = listAnimalsName[i])
        }
        Log.d("RoomDB", "a la fin on ")
    }

    fun addAnimal(name:String, idSpecies: Int){
        viewModelScope.launch(Dispatchers.IO) {
            val exists = dao.animalExists(name)
            if (exists == 0) {
                if (-1L == dao.insertAnimals(Animals(idSpecies = idSpecies, nom = name)))
                    erreurIns.value = 1
                else
                    erreurIns.value = 2
                Log.d(
                    ANIMAL_VIEW_MODEL_TAG,
                    "On a lancer la bd ? et on appel insert et on a eu ${erreurIns.value}"
                )
            } else {
                erreurIns.value = 3
            }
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

    fun addSpeciesDo(idSpecies:Int, idOccupation:Int, periodicity:String){

    }

    val occupations = dao.loadAllOccupation()
    val occupationsSpecies = dao.loadAllOccupationsOfASpecies()
    val occupationAnimals = dao.loadAllOccupationsOfAnAnimal()
    val species = dao.loadAllSpecies()
    val animals = dao.loadAllAnimals()
}
