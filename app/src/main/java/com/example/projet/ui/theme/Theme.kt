package com.example.projet.ui.theme

import android.util.Log
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.projet.PreferencesLoader
import kotlin.system.exitProcess

//TODO REFIARE TOUR DU CPDE CLEAN TRUC INUTULE + LOGER CE QUE J4AI DJA




private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

val THEME_KEY = "Theme"

@Composable
fun ProjetTheme(
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {

    val userValue = PreferencesLoader.getActualTheme() ?: "NONE"
    val darkTheme = userValue == "DARK" || (userValue == "NONE" && isSystemInDarkTheme())

    val colorScheme = when {
        dynamicColor -> {
            Log.d(THEME_KEY, "We loaded this theme: $userValue -> wile load " + (if (darkTheme) " DARK " else " LIGHT ") + " theme ")
            val context2 = LocalContext.current
            if (darkTheme) {
                if (userValue == "NONE") {
                    PreferencesLoader.modificationTheme("DARK")
                }
                dynamicDarkColorScheme(context2)
            }else {
                if (userValue == "NONE") {
                    PreferencesLoader.modificationTheme("LIGHT")
                }
                dynamicLightColorScheme(context2)
            }

        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}