package com.example.projet

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.projet.ui.theme.ProjetTheme



//TODO LOGER +
//TODO PARTIR DE L'APP dU cour 8 pour la structure de changement d'affichage

class MainActivity : ComponentActivity() {

    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //On creeait les channels de notifs en appelant avec les val contenue dans la class Worker
        createChannel(this, CHANNEL_NOTIF_A, NAME_CHANNEL_A)
        PreferencesLoader.init(this)
        setContent {
            ProjetTheme(
                content =
                {
                    Scaffold(modifier = Modifier.statusBarsPadding(), topBar = { CenterAlignedTopAppBarExample() }) { padding ->
                        MainScreen(innerPadding = padding)
                    }

                })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CenterAlignedTopAppBarExample() {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    val context = LocalContext.current
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = {
                    Text(
                        "Activitées à venir",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        val intent = Intent(context, OptionsActivity::class.java)
                        context.startActivity(intent)
                    }) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Localized description",
                            tint = Color.Red
                        )
                    }
                },
                actions = {},
                scrollBehavior = scrollBehavior,
            )
        },
    ) {}
}

//MainActivity tres TEMPORAIRE ET BASIQUE
//elle est la pour tester et debugeur les notification et les accees a la bdd
@Composable
fun MainScreen(model: AnimalViewModel = viewModel(), innerPadding: PaddingValues) {
    val context = LocalContext.current
    val occupations by model.occupations.collectAsState(initial = emptyList())

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { Log.d("permissions", if(it)"granted" else "denied")}


    LazyColumn (modifier = Modifier.padding(innerPadding)){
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
