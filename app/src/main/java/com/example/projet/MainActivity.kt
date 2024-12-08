package com.example.projet

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.twotone.Face
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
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
                Ecran(
                    context = LocalContext.current)
            }
        }
    }
}

//MainActivity tres TEMPORAIRE ET BASIQUE
//elle est la pour tester et debugeur les notification et les accees a la bdd
@Composable
fun MainScreen(model: AnimalViewModel = viewModel(), context : Context) {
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

@Composable
fun MainMenu(modifier: Modifier) {

}
@Composable
fun AnimalList(modifier: Modifier){

}
@Composable
fun AddActivities(modifier: Modifier){}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTopBar(title: MutableState<String>) {
    val isOnNotif = remember { mutableStateOf(false) }
    val notifOn = ImageVector.vectorResource(id = R.drawable.bell_ring)
    val notifOff = ImageVector.vectorResource(id = R.drawable.bell_off)
    val notifSett = ImageVector.vectorResource(id = R.drawable.bell_cog)
    TopAppBar(
        title = {
            Text(
                title.value,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        },
        navigationIcon = {
            IconButton(onClick = {}) {
                Icon(Icons.Default.Settings, contentDescription = "Settings")
            }
        },

        actions = {
            IconButton(onClick = {isOnNotif.value = !isOnNotif.value}) {
                Icon(
                    imageVector = if (isOnNotif.value) notifOn else notifOff,
                    contentDescription = "Notifications",
                    modifier = Modifier.size(25.dp)
                )
            }
        }
    )
}


@Composable
fun MyBottomBar(navController: NavHostController) = NavigationBar {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val paw = ImageVector.vectorResource(id = R.drawable.paw)
    NavigationBarItem(
        selected = currentRoute == "main",
        onClick = {navController.navigate("main"){
            launchSingleTop=true
            popUpTo("main")
        }},
        icon = { Icon(Icons.Default.Home,"Animal") })
    NavigationBarItem(
        selected = currentRoute == "animal",
        onClick = {navController.navigate("animal") { popUpTo("main") }},
        icon = { Icon(
            imageVector = paw,
            contentDescription = "Liste des animaux",
            modifier = Modifier.size(25.dp)
        )})
    NavigationBarItem(
        selected = currentRoute == "activity",
        onClick = {navController.navigate("activity") { popUpTo("main") }},
        icon = { Icon(Icons.Default.AddCircle,"activity") })
}

@Composable
fun Ecran(model: AnimalViewModel = viewModel(), context: Context){
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val topTitle = remember { mutableStateOf("") }
    Scaffold(
        topBar = { MyTopBar(topTitle) },
        bottomBar = { MyBottomBar(navController) }) { paddingV ->
        NavHost(navController = navController,startDestination =
        "main",modifier = Modifier.padding(paddingV)) {
            composable("main") {
                topTitle.value = "Activité à venir"
                MainMenu(modifier = Modifier) }
            composable("animal") {
                topTitle.value = "Liste des animeaux"
                AnimalList(modifier= Modifier) }
            composable("activity") {
                topTitle.value = "Ajouter des activités"
                AddActivities(modifier= Modifier) }
        }
    }
}