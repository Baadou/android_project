package com.example.projet

import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.projet.database.Occupation
import com.example.projet.database.AnimalsDB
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
    var erreurIns= mutableStateOf(false)

    fun remplirOccupation() {
        Log.d(ANIMAL_VIEW_MODEL_TAG, "On lance le remplissage de Occupation ")
        for (i in 0..<listOccupationDesc.size){
            addOccupation(name = listOccupationName[i], desc = listOccupationDesc[i])
        }
        for (i in listOccupationName.indices){

        }
        Log.d(ANIMAL_VIEW_MODEL_TAG, "a la fin on ")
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

    val occupations = dao.loadAllOccupation()

}
