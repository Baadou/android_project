package com.example.projet.database

import androidx.room.Entity
import androidx.room.ForeignKey
import com.example.projet.ui.theme.PersonalisedText.getStringFromId
import java.time.LocalDate

@Entity(
    primaryKeys = ["idSpecies", "idOccupation"],
    foreignKeys = [
        ForeignKey(entity = Species::class,
            parentColumns = ["idSpecies"],
            childColumns = ["idSpecies"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE),
        ForeignKey(entity = Occupation::class,
            parentColumns = ["idOccupation"],
            childColumns = ["idOccupation"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE)])
data class  SpeciesDo(
    val idSpecies: Int = 0,
    val idOccupation: Int,
    var recurrenceType: RecurrenceType = RecurrenceType.DAILY,
    val days: Days? = null,
    val monthNum: Int? = null, //Int from 1 to 12 starting by January 1 -1 if not used
    val heure: Int = 12,
    val minute: Int = 12
) {
    fun getStringToShow(): String {
        when(recurrenceType){
            RecurrenceType.WEEKLY -> {
                if(days != null)
                    return getStringFromId(56) + " " +
                            getDaysInLang(days ) + " " +
                            getStringFromId(58) + " " +
                            "${heure}h${minute.toString().padStart(2, '0')}"
            }
            RecurrenceType.DAILY -> {
                return getStringFromId(57)+ " " +
                        getStringFromId(58) + " " +
                        "${heure}h${minute.toString().padStart(2, '0')}"
            }
            RecurrenceType.UNIQUE, RecurrenceType.UNKNOWN -> return "???"
        }
        return "???"
    }

    fun getDaysInLang(days: Days): String {
        when(days){
            Days.MONDAY ->
                return getStringFromId(59)
            Days.TUESDAY ->
                return getStringFromId(60)
            Days.WEDNESDAY ->
                return getStringFromId(61)
            Days.THURSDAY ->
                return getStringFromId(62)
            Days.FRIDAY ->
                return getStringFromId(63)
            Days.SATURDAY ->
                return getStringFromId(64)
            Days.SUNDAY ->
                return getStringFromId(65)
            Days.NULL ->
                return days.name
        }
    }
}