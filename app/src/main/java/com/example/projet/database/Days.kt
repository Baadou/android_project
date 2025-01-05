package com.example.projet.database

import java.time.DayOfWeek
import java.time.LocalDate

enum class Days (val value: String, val number: Int, val dayOfWeek: DayOfWeek){
    MONDAY("MONDAY", 0, DayOfWeek.MONDAY),
    TUESDAY("TUESDAY", 1, DayOfWeek.TUESDAY),
    WEDNESDAY("WEDNESDAY", 2, DayOfWeek.WEDNESDAY),
    THURSDAY("THURSDAY", 3, DayOfWeek.THURSDAY),
    FRIDAY("FRIDAY", 4, DayOfWeek.FRIDAY),
    SATURDAY("SATURDAY", 5, DayOfWeek.SATURDAY),
    SUNDAY("SUNDAY", 6, DayOfWeek.SUNDAY),
    NULL("NULL", 7, DayOfWeek.WEDNESDAY);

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

fun getCurrentYear(): Int{
    return LocalDate.now().year
}

fun getTomorrow(): Days{
    val localDate = LocalDate.now().plusDays(1)
    return Days.fromString(localDate.dayOfWeek.name)
}

fun getDayNum(): Int{
    return LocalDate.now().dayOfMonth
}