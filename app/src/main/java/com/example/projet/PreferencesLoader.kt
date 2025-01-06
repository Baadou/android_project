package com.example.projet

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.compose.ui.text.font.FontFamily
import com.example.projet.ui.theme.PersonalisedText
import java.util.Locale

val PREF_TAG = "PreferenceLoader"

private val THEME_KEY = "THEME"
private val LANG_KEY = "LANG"
private val POLICE_SIZE_KEY = "P_SIZE"
private val FONT_KEY = "FONT"

private val PREF_NAME = "userPreferences"

object PreferencesLoader {

    private var sharedPreferences: SharedPreferences? = null
    private var edit : SharedPreferences.Editor? = null

    fun init(context: Context) {
        if (sharedPreferences == null) {
            Log.d(PREF_TAG, "Initializing SharedPreferences")
            sharedPreferences = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            edit = this.sharedPreferences?.edit()
            getActualTheme()
            getActualPoliceSize()
            getActualLang()

        }
    }

    //---------------------------------------------------------------------------------------------//
    //-----------------------------------------theme-----------------------------------------------//
    private var themeChange = "NONE"

    fun getActualTheme(): String {
        themeChange = loadDataFromPrefString(THEME_KEY)
        return themeChange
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
    //---------------------------------------------------------------------------------------------//

    //--------------------------------Taille de la police------------------------------------------//
    private var policeSize = 15

    fun getActualPoliceSize() : Int{
        if (sharedPreferences == null) {
            throw IllegalStateException("PreferencesLoader not initialized. Call init(context) first.")
        }
        policeSize = loadDataFromPrefInt(POLICE_SIZE_KEY)
        if(policeSize == -42){
            modifPoliceSize(15)
            applyModification()
        }
        return policeSize
    }

    fun modifPoliceSize(size : Int){
        if (sharedPreferences == null) {
            throw IllegalStateException("PreferencesLoader not initialized. Call init(context) first.")
        }
        Log.d(PREF_TAG, "changing size of th police from ${policeSize} to $size")
        edit = edit?.putInt(POLICE_SIZE_KEY, size)
        policeSize = size
    }

    //---------------------------------------------------------------------------------------------//


    //------------------------------------------Langue---------------------------------------------//


    private var lang = Lang.ANG

    private fun getActualLang() : Lang{
        var l = loadDataFromPrefString(LANG_KEY)
        if(l == "NONE") {
            l = Locale.getDefault().language
            //Log.d(PREF_TAG, "Lang fetched from device $l")
            if(l == "fr"){
                lang = Lang.FR
            }
            applyModification()
        } else {
            lang = Lang.fromString(l)
        }
        return lang
    }

    private fun changeLang(){
        val newLang = if(lang == Lang.FR) Lang.ANG else Lang.FR
        Log.d(PREF_TAG, "changing the lang from ${lang.string} to ${newLang.string}")
        lang = newLang
        edit = edit?.putString(LANG_KEY, lang.string)
    }

    private fun changeLang(newLang: Lang) {
        Log.d(PREF_TAG, "changing the lang from ${lang.string} to ${newLang.string} (by hand)")
        lang = newLang
        edit = edit?.putString(LANG_KEY, lang.string)
    }

    fun isFrenchLang(): Boolean {
        return lang == Lang.FR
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


    enum class Lang (val string: String) {
        FR("FR"),
        ANG("ANG");

        companion object {
            fun fromString(l: String): Lang {
                when (l) {
                    "FR" ->return  FR
                    "ANG" ->return  ANG
                }
                return ANG
            }
        }
    }
    //---------------------------------------------------------------------------------------------//

    //---------------------------------------Police------------------------------------------------//


    private var actualFont : FONT = FONT.DEFAULT

    enum class FONT(val font :FontFamily){
        DEFAULT(FontFamily.Default),
        SANS_SERIF(FontFamily.SansSerif),
        SERIF(FontFamily.Serif),
        MONOSPACE(FontFamily.Monospace),
        CURSIVE(FontFamily.Cursive);

        companion object {
            fun strToFont(f: String): FONT {
                if(f == DEFAULT.name){
                    return DEFAULT
                }
                if(f == SANS_SERIF.name){
                    return SANS_SERIF
                }
                if(f == SERIF.name){
                    return SERIF
                }
                if(f == MONOSPACE.name){
                    return MONOSPACE
                }
                if(f == CURSIVE.name){
                    return CURSIVE
                }
                return DEFAULT
            }
        }
    }

    fun getActualFont(): FontFamily {
        val f = loadDataFromPrefString(FONT_KEY)
        if (f == "NONE"){
            return actualFont.font
        } else {
            actualFont = FONT.strToFont(f)
            return actualFont.font
        }
    }

    fun changeFont(newFont : FONT) : Boolean{
        if(actualFont != newFont){
            Log.d(PREF_TAG, "changing the font from ${actualFont.name} to ${newFont.name}")
            actualFont = newFont
            edit = edit?.putString(FONT_KEY, actualFont.name)
            return true
        } else {
            return false
        }
    }

    //---------------------------------------------------------------------------------------------//

    //--------------------------------------General------------------------------------------------//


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

    fun loadDataFromPrefString(key:String) : String{
        if (sharedPreferences == null) {
            throw IllegalStateException("PreferencesLoader not initialized. Call init(context) first.")
        }
        val res = sharedPreferences!!.getString(key, "NONE")
        //Log.d(PREF_TAG, "data fetched from preferences for $key (if NONE -> this pref does not exist) : $res")
        return res!!
    }

    fun loadDataFromPrefInt(key:String) : Int{
        if (sharedPreferences == null) {
            throw IllegalStateException("PreferencesLoader not initialized. Call init(context) first.")
        }
        val res = sharedPreferences!!.getInt(key, -42)
        //Log.d(PREF_TAG, "data fetched from preferences for $key (if -42 -> this pref does not exist) $res")
        return res
    }

    fun resetPrefToDefault(){
        //set to defaults different

        //font
        changeFont(FONT.DEFAULT)

        //Lang
        val l = Locale.getDefault().language
        //Log.d(PREF_TAG, "Lang fetched from device $l")
        if(l == "fr"){
            lang = Lang.FR
        } else {
            lang = Lang.ANG
        }
        changeLang(Lang.fromString(l))

        //Font size
        modifPoliceSize(15)

        //Theme
        modificationTheme(newTheme = "NONE")

        applyModification()
    }

    fun getBoolean(s: String, b: Boolean): Boolean {
        return sharedPreferences!!.getBoolean(s, b)
    }

    fun putBoolean(s: String, b: Boolean) {
        edit?.putBoolean(s, b)
        edit?.commit()
    }

    fun getAllActivities(): Boolean {
        return getBoolean("SHOWALL", false)
    }

    fun changeAllActivities(b: Boolean){
        putBoolean("SHOWALL", b)
    }


}

