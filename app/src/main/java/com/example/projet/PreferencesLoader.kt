package com.example.projet

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.projet.ui.theme.PersonalisedText

val PREF_TAG = "PreferenceLoader"
private val THEME_KEY = "THEME"
private val LANG_KEY = "LANG"
private val POLICE_SIZE_KEY = "P_SIZE"
private val PREF_NAME = "userPreferences"


//TODO geré la langue en recup local

@SuppressLint("StaticFieldLeak")
object PreferencesLoader {

    private lateinit var context: Context
    private var sharedPreferences: SharedPreferences? = null
    private var edit : SharedPreferences.Editor? = null

    fun init(context: Context) {
        if (sharedPreferences == null) {
            Log.d(PREF_TAG, "Initializing SharedPreferences")
            this.context = context
            sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            edit = this.sharedPreferences?.edit()
        }
    }

    private var themeChange = "NONE"

    fun getActualTheme(): String {
        if (sharedPreferences == null) {
            throw IllegalStateException("PreferencesLoader not initialized. Call init(context) first.")
        }
        val res = sharedPreferences!!.getString(THEME_KEY, "NONE")
        Log.d(PREF_TAG, "Theme fetched from preferences (if NONE -> this pref does not exist) : $res")
        return res!!
    }

    fun modificationTheme(newTheme: String) {
        if (sharedPreferences == null) {
            throw IllegalStateException("PreferencesLoader not initialized. Call init(context) first.")
        }
        Log.d(PREF_TAG, "Changing theme from $themeChange to $newTheme")
        themeChange = newTheme
        Log.d(PREF_TAG, "$newTheme added to the edit")
        edit=edit?.putString(THEME_KEY, newTheme)
    }

    private var policeSize = 15

    fun getActualPoliceSize() : Int{
        if (sharedPreferences == null) {
            throw IllegalStateException("PreferencesLoader not initialized. Call init(context) first.")
        }
        policeSize = sharedPreferences!!.getInt(POLICE_SIZE_KEY, 15)
        Log.d(PREF_TAG, "PoliceSize fetched from preferences $policeSize")
        return policeSize
    }

    fun isAtMaxSize(): Boolean {
        if (policeSize == 21){
            return true
        }
        return false
    }

    fun isAtMinSize(): Boolean {
        if (policeSize == 11){
            return true
        }
        return false
    }

    fun modifPoliceSize(size : Int){
        if (sharedPreferences == null) {
            throw IllegalStateException("PreferencesLoader not initialized. Call init(context) first.")
        }
        Log.d(PREF_TAG, "changing size of th police from ${policeSize} to $size")
        edit = edit?.putInt(POLICE_SIZE_KEY, size)
        policeSize = size
    }

    private var lang = Lang.ANG
    private fun changeLang(){
        val newLang = if(lang == Lang.FR) Lang.ANG else Lang.FR
        Log.d(PREF_TAG, "changing size of th police from ${if (lang == Lang.FR) "FR" else "ANG"} to ${if (newLang == Lang.FR) "FR" else "ANG"}")
        lang = newLang
        edit = edit?.putString(LANG_KEY, if (lang == Lang.FR) "FR" else "ANG")
    }

    fun isFrenchLang(): Boolean {
        return lang == Lang.FR;
    }

    fun getActualLangString(): String {
        if(lang == Lang.FR)
            return PersonalisedText.getStringFromId(7)
        else return PersonalisedText.getStringFromId(8)
    }

    fun changeLangToEnglish() {
        if(isFrenchLang()){
            changeLang()
        }
    }
    fun changeLangToFrancais() {
        if(!isFrenchLang()){
            changeLang()
        }
    }

    fun applyModification() {
        if (sharedPreferences == null) {
            throw IllegalStateException("PreferencesLoader not initialized. Call init(context) first.")
        }
        Log.d(PREF_TAG, "Trying to edit preferences")
        if (edit != null){
            Log.d(PREF_TAG, "Modification applied to the preferences")
            val res = edit!!.commit()
            Log.d(PREF_TAG, "commit returned $res")
        } else {
            Log.d(PREF_TAG, "Modification not applied to the preferences edit null")
        }
        //themeChange="CHANGED"
    }




    fun getActualFont(): FontStyle {
        return FontStyle.Normal
    }

}

enum class Lang {
    FR, ANG;
}
