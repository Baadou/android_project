package com.example.projet

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projet.ui.theme.ProjetTheme
import com.example.tp10.CHANNEL_NOTIF_A
import com.example.tp10.NAME_CHANNEL_A
import com.example.tp10.createChannel
import com.example.tp10.createNotif

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //On creeait les channels de notifs en appelant avec les val contenue dans la class Worker
        createChannel(this, CHANNEL_NOTIF_A, NAME_CHANNEL_A)
        setContent {
            ProjetTheme {
                Greeting(
                    context = LocalContext.current)
            }
        }
    }
}

//MainActivity tres TEMPORAIRE ET BASIQUE
//elle est la pour tester et debugeur les notification et les accees a la bdd
@Composable
fun Greeting(model: AnimalViewModel = viewModel(), context : Context) {
    //Pour recupere les occupations de la bdd
    val occupations by model.occupations.collectAsState(initial = emptyList())

    //Pour demander si on a l'acce au notif
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { Log.d("permissions", if(it)"granted" else "denied")}


    LazyColumn {
        item {
            Text("\n\n\n")
        }
        item {
            //Appel de la fonc pour remplir la bdd si elle ne l'est pas deja
            Button(onClick = { model.remplirOccupation() }) { Text("aa") }
        }
        item {
            //Lance une notifs
            Button(onClick = {
                permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                Log.d("NotificationRelated", "ENVOYER ?")
                createNotif("AAAAH", context, 0 , CHANNEL_NOTIF_A)
            }) { Text("Notif?") }
        }

        //Affichage des occupation
        if(occupations.isNotEmpty()){
            items(5, key = { it }, itemContent = {
                Row {
                    Text(
                        occupations[it].nom + "  " + occupations[it].description
                    )
                }
            })
        }
    }
}
