package com.example.projet

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.projet.database.Activity
import com.example.projet.database.AnimalsDB
import com.example.projet.database.Species
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AnimalViewModel(application: Application) : AndroidViewModel(application) {
    private val dao by lazy { AnimalsDB.getDataBase(application).ourDao() }
    private val list = application.resources.getStringArray(R.array.activity)

    var erreurIns= mutableStateOf(false)

    fun remplirActivity() {
        for (i in list.indices)
            addActivity(name = list[i], desc = i.toString())
    }

    fun addSpecies(name:String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertSpecies(Species(nom = name))
        }
    }

    fun addActivity(name:String, desc:String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertActivity(Activity(nom = name, description = desc))
        }
    }


    val idActivity = mutableStateOf(0)
    val activity = dao.loadAnActivity(idAct = idActivity.value)

}
