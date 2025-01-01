package com.example.projet.database

import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

enum class Days (val value: String, val number: Int){
    MONDAY("MONDAY", 0),
    TUESDAY("TUESDAY", 1),
    WEDNESDAY("WEDNESDAY", 2),
    THURSDAY("THURSDAY", 3),
    FRIDAY("FRIDAY", 4),
    SATURDAY("SATURDAY", 5),
    SUNDAY("SUNDAY", 6),
    NULL("NULL", 7);

    companion object {
        // Méthode pour obtenir un objet Days à partir d'un string (en majuscules)
        fun fromString(day: String): Days {
            return entries.find { it.value == day } ?: NULL
        }
    }
}

fun getCurrentDay(): Days {
    val now = LocalDate.now()
    return Days.fromString(now.dayOfWeek.name)

}

fun getCurrentMonth(): Int {
    val now = LocalDate.now()
    return now.monthValue

}