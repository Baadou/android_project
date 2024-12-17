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

private val DarkColorScheme = darkColorScheme(
    primary = darkPrimary,
    secondary = darkSecondary,
    tertiary = darkThird,
    surface = darkSurface,
    background = darkBackground,
    onSurface = darkOnSurface
)

private val LightColorScheme = lightColorScheme(
    primary = lightPrimary,
    secondary = lightSecondary,
    tertiary = lightTertiary,
    surface = lightSurface,
    background = lightBackground,
    onSurface = lightOnSurface
)

const val THEME_TAG = "Theme"

@Composable
fun ProjetTheme(
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {

    val userValue = PreferencesLoader.getActualTheme()
    val darkTheme = userValue == "DARK" || (userValue == "NONE" && isSystemInDarkTheme())

    val colorScheme = when {
        dynamicColor -> {
            Log.d(THEME_TAG, "We loaded this theme: $userValue -> wile load " + (if (darkTheme) " DARK " else " LIGHT ") + " theme ")
            val context = LocalContext.current
            if (darkTheme) {
                if (userValue == "NONE") {
                    PreferencesLoader.modificationTheme("DARK")
                }
                dynamicDarkColorScheme(context)
            }else {
                if (userValue == "NONE") {
                    PreferencesLoader.modificationTheme("LIGHT")
                }
                dynamicLightColorScheme(context)
            }

        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    if(userValue == "NONE") {
        Log.d(THEME_TAG, "We had NONE -> modification of the theme ")
        PreferencesLoader.modificationTheme(if(darkTheme) "DARK" else "LIGHT")
        PreferencesLoader.applyModification()
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}