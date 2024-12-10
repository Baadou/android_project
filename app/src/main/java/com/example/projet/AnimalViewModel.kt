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
    var erreurIns= mutableStateOf(false)

    fun remplirOccupation() {
        Log.d(ANIMAL_VIEW_MODEL_TAG, "Filling occupations table")
        for (i in listOccupationDesc.indices){
            addOccupation(name = listOccupationName[i], desc = listOccupationDesc[i])
        }
        Log.d(ANIMAL_VIEW_MODEL_TAG, "filling complete")
    }

    fun addOccupation(name:String, desc:String) {
        viewModelScope.launch(Dispatchers.IO) {
            if(-1L==dao.insertOccupation(Occupation(name = name, description = desc))) {
                erreurIns.value=true
                exitProcess(1)
            }
            Log.d(ANIMAL_VIEW_MODEL_TAG, "On a lancer la bd ? et on appel insert et on a eu ${erreurIns.value}")
        }
    }

    fun remplirAnimal(){
        Log.d("RoomDB", "On lance le remplissage de Animals ")
        for (i in 0..<listAnimalsName.size){
            addAnimal(name = listAnimalsName[i])
        }
        Log.d("RoomDB", "a la fin on ")
    }

    fun addAnimal(name:String){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                dao.insertAnimals(Animals(nom = name))
            } catch (e: Exception) {
                erreurIns.value = true
                Log.d("RoomDB", "On a lancer la bd ? et on appel insert et on a eu ${erreurIns.value}")
                exitProcess(1)
            }
        }
    }

    fun remplirSpecies(){
        Log.d("RoomDB", "On lance le remplissage de Species ")
        for (i in 0..<listSpeciesName.size){
            addSpecies(name = listSpeciesName[i])
        }
        Log.d("RoomDB", "a la fin on ")
    }

    fun addSpecies(name:String){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                dao.insertSpecies(Species(nom = name))
            } catch (e: Exception) {
                erreurIns.value = true
                Log.d("RoomDB", "On a lancer la bd ? et on appel insert et on a eu ${erreurIns.value}")
                exitProcess(1)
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
