package com.example.projet.database

import android.util.Log
import androidx.room.Entity
import androidx.room.ForeignKey
import com.example.projet.WORKER_TAG
import com.example.projet.ui.theme.PersonalisedText.getStringFromId
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

@Entity(
    primaryKeys = ["idAnimal", "idOccupation"],
    foreignKeys = [
        ForeignKey(entity = Animals::class,
            parentColumns = ["idAnimal"],
            childColumns = ["idAnimal"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE),
        ForeignKey(entity = Occupation::class,
            parentColumns = ["idOccupation"],
            childColumns = ["idOccupation"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE)])
data class  AnimalDo(
    val idAnimal: Int = 0,
    val idOccupation: Int,
    var recurrenceType: RecurrenceType,
    val days: Days? = null,
    val monthNum: Int? = null, //Int from 1 to 12 starting by January 1 -1 if not used
    val heure: Int,
    val minute: Int,
    val dayNum :Int? = null,
    val yearNum :Int? = null
) {

    //Create the tag for the notification (be unique amongst other notification but not between this
    //same AnimalDo)
    fun getTagNotification(): String {
        return "$idAnimal.$idOccupation"
    }

    //Create the unique work name (one work by notification(unique of periodic))
    fun getUniqueWorkName() : String{
        return "$idAnimal.$idOccupation"
    }

    //Return the display of the hour or periodicity of this occupation
    fun getStringToShow() :String{
        when(recurrenceType){
            RecurrenceType.UNIQUE -> {
                if(yearNum != null && monthNum != null && dayNum != null){
                    val l = LocalDate.of(yearNum, monthNum, dayNum)
                    return getStringFromId(55) + " ${l.dayOfMonth}/${l.monthValue}/${l.year} "+
                            getStringFromId(58) + " " +
                            "${heure}h${minute.toString().padStart(2, '0')}"
                }
            }
            RecurrenceType.WEEKLY -> {
                if(days != null)
                return getStringFromId(56) + " " +
                        getDaysInLang(days ) + " " +
                        getStringFromId(58) + " " +
                        "${heure}h${minute.toString().padStart(2, '0')}"
            }
            RecurrenceType.DAILY -> {
                return getStringFromId(57)+ " "+
                        getStringFromId(58) + " " +
                        "${heure}h${minute.toString().padStart(2, '0')}"
            }
            RecurrenceType.UNKNOWN -> {}
        }
        return "???"
    }

    //Used to "translate" the data enum Days to the good language for the user
    private fun getDaysInLang(days: Days): String {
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

    //Return the next time to notify the user (Caution for the Weekly notification returns the next week
    //occurrence if its the same day if you try on monday 8pm to get the next time of monday 9pm it will return
    //the monday in 7 days
    fun getNextTime(): LocalDateTime {
        val now = LocalDateTime.now()
        val targetTime = LocalTime.of(heure, minute, 0)
        var targetDate = LocalDate.now()
        val isDaily = recurrenceType == RecurrenceType.DAILY
        if (!isDaily) {
            if (days != null) {
                if (now.dayOfWeek == days.dayOfWeek && LocalTime.now().isBefore(targetTime))
                    targetDate = LocalDate.now()
                else
                    targetDate = now.with(TemporalAdjusters.next(days.dayOfWeek)).toLocalDate()

            }
        }
        val target = LocalDateTime.of(targetDate, targetTime)
        var delay = ChronoUnit.SECONDS.between(now, target)
        if (isDaily && delay < 0 ) delay += 86400
        if (!isDaily && delay < 0 ) delay += 604800
        /*Log.d(
            "AnimalDo", "Delay calculated from " +
                    "${now.dayOfMonth}/${now.monthValue}/${now.year} " +
                    "${now.hour}h${now.minute}m${now.second}s to "
                    +"${target.dayOfMonth}/${target.monthValue}/${target.year} " +
                    "${target.hour}h${target.minute}m${target.second}s we get  ${delay}s "
        )*/
        return target
    }
}