package com.example.projet.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.example.projet.PreferencesLoader

val PERSO_TEXT_TAG = "PersonalisedText"

object PersonalisedText {
//TODO use text(style = )

    fun getTextStyle(): TextStyle {
        return TextStyle(
            fontSize = PreferencesLoader.getActualPoliceSize().sp,
            fontStyle = PreferencesLoader.getActualFont()
            )
    }

    fun textFromId(test: Any?, lang: Any?) {

    }

    //

    fun getStringFromId() : String{
        return ""
    }

}