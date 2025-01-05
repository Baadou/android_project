package com.example.projet

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Context.NOTIFICATION_SERVICE
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.projet.database.AnimalDo
import com.example.projet.database.RecurrenceType
import com.example.projet.ui.theme.PersonalisedText
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit

//TOUTE CETTE CLASSE EST RECUPERER DU TP10 DONC ELLE SERA A ADAPTER ET A MODIFIER SELON LES BESOIN PRECIS DE NOTRE APP
//Mais avec cela on a une fondation pour faciliter la suite du travaille


//Valeur static pour les différents canaux de norification
const val UN_ID = "unique_occupation"
const val DA_ID = "daily_occupation"
const val WE_ID = "weekly_occupation"
val UN_NAME = PersonalisedText.getStringFromId(50)
val DA_NAME = PersonalisedText.getStringFromId(51)
val WE_NAME = PersonalisedText.getStringFromId(52)

const val WORKER_TAG = "Worker"

@SuppressLint("StaticFieldLeak")
object ourWorkerManager{
    private lateinit var context: Context

    fun init(context: Context){
        this.context = context.applicationContext
        createChannels()
    }

    //Fonction pour creer une notification avec
    fun createNotif (title : String, text : String, context: Context, id: Int,
                     channelId: String): Boolean {
        Log.d(WORKER_TAG, "creating notification")
        val notificationManager = context.getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        //Which activity do we launch ?
        val intent1= Intent(context, MainActivity::class.java)

        val pendingIntent = PendingIntent.getActivity(context, id, intent1, PendingIntent.FLAG_IMMUTABLE)

        //Build th notification
        val notification = NotificationCompat.Builder(context, channelId)
            .setContentTitle( title )
            .setContentText( text )
            .setContentIntent(pendingIntent) //action quand on touche
            .setAutoCancel(true)
            .setSmallIcon(R.drawable.outline_sound_detection_dog_barking_24)
            .build()

        Log.d(WORKER_TAG, "Notification built")
        Log.d(WORKER_TAG, "notify")
        notificationManager.notify(id, notification)
        return true
    }

    //Fonction a appler a chaque changement de context ou on aurait besoin de lancer une sous routine pour une notification
    fun createChannel(c: Context, notif_chanel: String, channel_name: String) {
        Log.d(WORKER_TAG, "Channel creation : notif_channel = $notif_chanel, channel_name: $channel_name")
        val channel = NotificationChannel(notif_chanel, channel_name, NotificationManager.IMPORTANCE_DEFAULT)
        channel.description = "Mon canal de notifications"
        val notificationManager = c.getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    private fun createChannels() {
        createChannel(context, UN_ID , UN_NAME)
        createChannel(context, DA_ID , DA_NAME)
        createChannel(context, WE_ID , WE_NAME)
    }

    fun scheduleNotification(animalDo: AnimalDo, data: Data){
        Log.d("BAHAHAHA", "schedule notif {${data.getString("TITLE")}}")
        val notifTag = animalDo.getTagNotification()
        WorkManager.getInstance(context).cancelAllWorkByTag(notifTag)


        when (animalDo.recurrenceType) {
            RecurrenceType.UNIQUE -> {
                    scheduleOneShot(notifTag, data, getDelay(animalDo))
            }
            RecurrenceType.WEEKLY -> {
                scheduleWeekly(notifTag, animalDo.getUniqueWorkName(), data, getDelay(animalDo))
            }RecurrenceType.DAILY -> {
                scheduleDaily(notifTag, animalDo.getUniqueWorkName(), data, getDelay(animalDo))
            }
            RecurrenceType.UNKNOWN -> {}
        }
    }

    fun getDelay(animalDo: AnimalDo): Long {
        val now = LocalDateTime.now()
        when (animalDo.recurrenceType){
            RecurrenceType.DAILY, RecurrenceType.WEEKLY -> {
                val isDaily = animalDo.recurrenceType == RecurrenceType.DAILY
                val target = animalDo.getNextTime()
                var delay = ChronoUnit.SECONDS.between(now, target)
                if (isDaily && delay < 0 ) delay += 86400
                if (!isDaily && delay < 0 ) delay += 604800
                /*Log.d(
                    WORKER_TAG, "Delay calculated from " +
                            "${now.dayOfMonth}/${now.monthValue}/${now.year} " +
                            "${now.hour}h${now.minute}m${now.second}s to " +
                            "${target.dayOfMonth}/${target.monthValue}/${target.year} " +
                            "${target.hour}h${target.minute}m${target.second}s we get  ${delay}s "
                )*/
                return delay
            }
            RecurrenceType.UNIQUE -> {
                if (animalDo.yearNum != null && animalDo.monthNum != null && animalDo.dayNum != null) {
                    val target = LocalDateTime.of(
                        LocalDate.of(animalDo.yearNum, animalDo.monthNum, animalDo.dayNum),
                        LocalTime.of(animalDo.heure, animalDo.minute)
                    )
                    val delay = ChronoUnit.SECONDS.between(now, target)
                    /*Log.d(
                        WORKER_TAG, "Delay calculated from " +
                                "${now.dayOfMonth}/${now.monthValue}/${now.year} " +
                                "${now.hour}h${now.minute}m${now.second}s to " +
                                "${target.dayOfMonth}/${target.monthValue}/${target.year} " +
                                "${target.hour}h${target.minute}m${target.second}s we get  ${delay}s "
                    )*/
                    return delay
                }
            }
            RecurrenceType.UNKNOWN ->{}
        }
            Log.d("ERROR $WORKER_TAG", "Invalid input for notification unique")
            return -1L
    }

    private fun scheduleOneShot(notifTag: String, data: Data, delay: Long) {
        val req = OneTimeWorkRequestBuilder<WorkerAnimalDo>().
        setInitialDelay(delay, TimeUnit.SECONDS).
        addTag(notifTag)
            .setInputData(data)
            .build()
        WorkManager.getInstance(context).enqueue(req)
    }

    private fun scheduleWeekly(notifTag: String, uniqueWorkName: String, data: Data, delay: Long) {
        val req = PeriodicWorkRequestBuilder<WorkerAnimalDo>(7, TimeUnit.DAYS)
            .setInitialDelay(delay, TimeUnit.SECONDS)
            .addTag(notifTag)
            .setInputData(data)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            uniqueWorkName,
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE, req)
    }

    private fun scheduleDaily(notifTag: String, uniqueWorkName: String, data: Data, delay: Long) {
        val req = PeriodicWorkRequestBuilder<WorkerAnimalDo>(24, TimeUnit.HOURS)
            .setInitialDelay(delay, TimeUnit.SECONDS)
            .addTag(notifTag)
            .setInputData(data)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            uniqueWorkName,
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE, req)
    }

    fun buildDataFrom(
        nomAnimal: String, nomOcc: String, channelId: String,
        notifId: Int
    ) : Data {
        return Data.Builder()
            .putString("TITLE", nomAnimal + " " + PersonalisedText.getStringFromId(53))
            .putString("TEXT", PersonalisedText.getStringFromId(54) + " " + nomOcc)
            .putString("CHANNEL_ID", channelId)
            .putInt("INDEX", notifId)
            .build()
    }

    fun suppressNotification(animalDo: AnimalDo?) {
        if(animalDo != null)
            WorkManager.getInstance(context).cancelAllWorkByTag(animalDo.getTagNotification())
    }

    fun suppressNotification(animalDoList: List<AnimalDo?>?) {
        animalDoList?.forEach { animalDo ->
            suppressNotification(animalDo)
        }
    }

    suspend fun onFirstLaunch(model: AnimalViewModel) {
        model.occupationOfAllAnimals.first().forEach {
            animalDo ->
            scheduleNotification(animalDo, buildDataFrom(
                model.getAnimalNameFromId(animalDo.idAnimal),
                model.getOccupationNameFromId(animalDo.idOccupation),
                animalDo.recurrenceType.getChannelId(),
                ("${animalDo.idOccupation}+${animalDo.idAnimal}+" +
                        "${animalDo.recurrenceType.numberInt}").hashCode()))
        }

    }
}

class WorkerAnimalDo(
    val context: Context,
    params: WorkerParameters
): Worker(context, params) {

    override fun doWork(): Result {
        Log.d(WORKER_TAG, "do work launched")
        val title = inputData.getString("TITLE")
        val texte = inputData.getString("TEXT")
        val channelId = inputData.getString("CHANNEL_ID")
        val i = inputData.getInt(
            "INDEX",
            defaultValue = -1
        )
        Log.d(WORKER_TAG, "title : $title, text:  $texte, ind: $i")
        if (texte != null && i != -1 && title!= null && channelId != null){
            ourWorkerManager.createNotif(title, texte, context, i , channelId)
            Log.d(WORKER_TAG, "Work success")
            return Result.success()
        } else {
            Log.d(WORKER_TAG, "Failed to do work")
            return Result.failure()
        }
    }
}


