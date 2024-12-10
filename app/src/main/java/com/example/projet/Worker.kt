package com.example.projet

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Context.NOTIFICATION_SERVICE
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

//TOUTE CETTE CLASSE EST RECUPERER DU TP10 DONC ELLE SERA A ADAPTER ET A MODIFIER SELON LES BESOIN PRECIS DE NOTRE APP
//Mais avec cela on a une fondation pour faciliter la suite du travaille


//Valeur static pour les différents canaux de norification
val CHANNEL_NOTIF_A = "monCanal"
val NAME_CHANNEL_A = "mon Canal"

const val WORKER_TAG = "Worker"


class Worker(
    val context: Context,
    params: WorkerParameters
): Worker(context, params) {

    override fun doWork(): Result {
        Log.d(WORKER_TAG, "do work launched")
        val phrase = inputData.getString("PHRASE")
        val i = inputData.getInt(
            "INDEX",
            defaultValue = -1
        )
        Log.d(WORKER_TAG, "we have the $phrase and we have $i")
        if (phrase != null && i != -1){
            createNotif(phrase, context, i , "mon_canal")
            Log.d(WORKER_TAG, "Work success")
            return Result.success()
        } else {
            Log.d(WORKER_TAG, "Failed to do work")
            return Result.failure()
        }
    }
}


//Fonction pour creer une notification avec
fun createNotif (phrase : String, context: Context, id: Int, channelId: String): Boolean {
    Log.d(WORKER_TAG, "")
    val notificationManager = context.getSystemService(NOTIFICATION_SERVICE) as NotificationManager
    //Which activity do we launch ?
    val intent1= Intent(context, MainActivity::class.java)
    //With data ?
    intent1.putExtra("phrase", phrase)

    val pendingIntent = PendingIntent.getActivity(context, id, intent1, PendingIntent.FLAG_IMMUTABLE)

    //Action of the notif
    val intentGoogle = Intent(Intent.ACTION_VIEW)
    intentGoogle.data = Uri.parse("http:///google.fr/search?q=$phrase")
    val pGoogle = PendingIntent.getActivity(context, id, intentGoogle, PendingIntent.FLAG_IMMUTABLE)

    //Build th notification
    val notification = NotificationCompat.Builder(context, channelId)
        .setContentTitle( phrase )
        .setContentText( phrase )
        .setContentIntent(pendingIntent) //action quand on touche
        .setAutoCancel(true)
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .addAction(R.drawable.ic_launcher_foreground ,"En savoir plus", pGoogle)
        .build()

    Log.d(WORKER_TAG, "Notification built")
    notificationManager.cancelAll()
    Log.d(WORKER_TAG, "notify")
    notificationManager.notify(id, notification)
    return true;
}

//Fonction a appler a chaque changement de context ou on aurait besoin de lancer une sous routine pour une notification
fun createChannel(c: Context, notif_chanel: String, channel_name: String) {
    Log.d(WORKER_TAG, "Channel creation : notif_channel = $notif_chanel, channel_name: $channel_name")
    val channel = NotificationChannel(notif_chanel, channel_name, NotificationManager.IMPORTANCE_DEFAULT)
    channel.description = "Mon canal de notifications"
    val notificationManager = c.getSystemService(NOTIFICATION_SERVICE) as NotificationManager
    notificationManager.createNotificationChannel(channel)
}

//Fonction pour empiler dans la pile des notifications du worker
fun scheduleWork(phrase:String,i:Int) : OneTimeWorkRequest {
    Log.d(WORKER_TAG, "Scheduling the worker")
    val data = Data.Builder()
    data.putString("PHRASE",phrase)
    data.putInt("INDEX",i)
    return OneTimeWorkRequestBuilder<Worker>()
        .setInitialDelay(10L, TimeUnit.SECONDS)
        .setInputData(data.build()).build()
}