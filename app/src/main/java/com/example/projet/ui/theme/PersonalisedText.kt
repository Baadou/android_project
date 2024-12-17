package com.example.projet.ui.theme

import android.annotation.SuppressLint
import android.content.res.Resources
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.example.projet.PreferencesLoader
import com.example.projet.R

val PERSO_TEXT_TAG = "PersonalisedText"

object PersonalisedText {

    lateinit var fr_array: Array<String>
    lateinit var eng_array: Array<String>
    var is_arrays_loaded = false

    fun initArrays(resources : Resources){
        if(!is_arrays_loaded) {
            fr_array = resources.getStringArray(R.array.fr)
            eng_array = resources.getStringArray(R.array.eng)
            is_arrays_loaded = true
        }
    }

    fun getTextStyle(): TextStyle {
        return TextStyle(
            fontSize = PreferencesLoader.getActualPoliceSize().sp,
            fontFamily = PreferencesLoader.getActualFont()
            )
    }

    @SuppressLint("ResourceType")
    fun getStringFromId(index: Int) : String{
        if(is_arrays_loaded && index < fr_array.size && index < eng_array.size) {
            if(PreferencesLoader.isFrenchLang()){
                return fr_array[index]
            } else {
                return eng_array[index]
            }
        }
        return "ERROR"
    }

    fun getTextStyleUnderText(colorScheme : ColorScheme): TextStyle {
        return TextStyle(
            fontSize = (PreferencesLoader.getActualPoliceSize()-5).sp,
            fontFamily = PreferencesLoader.getActualFont(),
            color = colorScheme.tertiary
        )

    }

}