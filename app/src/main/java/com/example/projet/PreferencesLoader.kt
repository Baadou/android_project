package com.example.projet

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.util.Log
import androidx.compose.ui.platform.LocalContext

val PREF_TAG = "PreferenceLoader"
private val THEME_KEY = "THEME"
private val PREF_NAME = "userPreferences"


@SuppressLint("StaticFieldLeak")
object PreferencesLoader {

    private var activitySet :Set<String> = emptySet()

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


    //TODO A REVOIR APRES MISE COMME PROF
    fun addActivity(activityName: String){
        Log.d(PREF_TAG, "$activityName added to the activity set")
        activitySet = activitySet.plus(activityName)
    }

    fun removeActivity(activityName: String){
        Log.d(PREF_TAG, "$activityName removed to the activity set")
        activitySet = activitySet.minus(activityName)
    }

    fun reloadActivities(){
        Log.d(PREF_TAG, "reloading the activities")
        for (act in activitySet){
            try {
                val clazz = Class.forName("com.example.projet.$act")
                val intent = Intent(context, clazz)
                context.startActivity(intent)
            } catch (e: ClassNotFoundException) {
                Log.e("ActivityReload", "Activity class not found: $act", e)
            }
        }
    }
}
