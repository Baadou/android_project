package com.example.projet

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projet.ui.theme.ProjetTheme

//TODO REFIARE TOUR DU CPDE CLEAN TRUC INUTULE + LOGER CE QUE J4AI DJA
//TODO AJOUTER OPTION THEME DA?S UN GROS TRUC CLIQABLE AVEC LOGO JOUR NUIT
//TODO AJOTUER LISTE DE COULEIR ?
//TODO ajouter laction du btn retour
//TODO taille de police a mettre dans les pref
//TODO select de theme colors


class OptionsActivity : ComponentActivity() {
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //On creeait les channels de notifs en appelant avec les val contenue dans la class Worker
        createChannel(this, CHANNEL_NOTIF_A, NAME_CHANNEL_A)
        setContent {
            ProjetTheme(content =
            {
                Scaffold(modifier = Modifier.statusBarsPadding()) {
                    SettingsActivity(
                        context = LocalContext.current,
                        activity = this
                    )
                }
            })
        }
    }
}


//MainActivity tres TEMPORAIRE ET BASIQUE
//elle est la pour tester et debugeur les notification et les accees a la bdd
@Composable
fun SettingsActivity(model: AnimalViewModel = viewModel(), context : Context, activity: Activity) {
    //Pour recupere les occupations de la bdd
    val occupations by model.occupations.collectAsState(initial = emptyList())

    //Pour demander si on a l'acce au notif
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { Log.d("permissions", if(it)"granted" else "denied")}


    MediumTopAppBarExample(activity)

}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediumTopAppBarExample(activity: Activity) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MediumTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = {
                    Text(
                        "Parameters",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { /* do something */ }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Localized description"
                        )
                    }
                },
                actions = {},
                scrollBehavior = scrollBehavior
            )
        },
    ) { innerPadding ->
        LazyColumn (modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize())
        {
            items(1, key = {it} , itemContent = {
                AddOptions(it, activity)
            })
        }
    }
}

@Composable
fun AddOptions(i: Int, activity: Activity){
    if (i == 0) {
        AddOptionTheme(activity)
    }
}

@Composable
fun AddOptionTheme(activity: Activity) {
    Button(onClick = {
        val userPref = PreferencesLoader.getActualTheme()
        PreferencesLoader.modificationTheme(if(userPref == "DARK") "LIGHT" else "DARK")
        PreferencesLoader.applyModification()
        activity.recreate()
    }) { Text("Switch theme") }
}