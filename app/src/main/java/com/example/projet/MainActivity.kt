package com.example.projet

import android.app.Activity
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsBaseball
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowWidthSizeClass
import com.example.projet.ui.theme.PersonalisedText
import com.example.projet.ui.theme.ProjetTheme


const val MAIN_TAG = "MainAct"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //Creation of the notification channel if needed
        //createChannel(this, CHANNEL_NOTIF_A, NAME_CHANNEL_A)

        //Init the preferenceLoader for the theme and differents user specific values
        PreferencesLoader.init(this)
        PersonalisedText.initArrays(resources)
        setContent {
            ProjetTheme(
                dynamicColor = false,
                content =
                {
                    AppScreen(activity = this, orientation = resources.configuration.orientation)
                })
        }
    }
}

@Composable
fun AppScreen(
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfo().windowSizeClass,
    activity: Activity,
    orientation: Int,
    model: AnimalViewModel = viewModel())
{
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        model.remplirOccupation()
        model.remplirSpecies()
    }

    var err by model.erreurIns
    LaunchedEffect(err) {
        when (err) {
            1 -> snackbarHostState.showSnackbar("erreur d'insertion")
            2 -> snackbarHostState.showSnackbar("insertion ok")
        }
        err = 0
    }
    if (windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.COMPACT || orientation == Configuration.ORIENTATION_PORTRAIT) {
        Log.d(MAIN_TAG, "Loading in portrait mod")
        EcranPortrait(activity)
    } else {
        Log.d(MAIN_TAG, "Loading in paysage mod")
        MonEcranPaysage(activity)
    }
}


@Composable
fun EcranPortrait(activity: Activity) {
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val topBarTitle = remember { mutableStateOf("") }

    Scaffold (
        modifier = Modifier.fillMaxSize(),
        topBar = {AppTopBar(activity, topBarTitle)},
        bottomBar= {AppBottomBar(navController)},
        snackbarHost = {SnackbarHost(snackbarHostState)} ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "occupation",
                modifier = Modifier.padding(innerPadding)
            ){
                composable("occupation") {
                    topBarTitle.value = PersonalisedText.getStringFromId(0)
                    OccupationScreen () }
                composable("animal") {
                    topBarTitle.value = PersonalisedText.getStringFromId(1)
                    AnimalScreen() }
                composable("add") {
                    topBarTitle.value = PersonalisedText.getStringFromId(2)
                    AddScreenPortrait (navController = navController) }
                composable("addAnimal") {
                    addAnimal()
                }
                composable("addSpecie") {
                    addSpecie()
                }
                composable("addOccupation") {
                    addOccupation()
                }
            }
        }
}

@Composable
fun AddScreenPortrait(model: AnimalViewModel = viewModel(), navController: NavHostController) {
    Column(
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(2.dp,Color(0xfffaf0e6))
                .clickable { navController.navigate("addAnimal") },
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F7FA))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center, //
                modifier = Modifier.fillMaxSize().padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Pets,
                    contentDescription = "Icone animal",
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Ajouter un animal",
                )
            }
        }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(2.dp,Color(0xfffaf0e6))
                .clickable { navController.navigate("addSpecie") },
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F7FA))
        ) {
            Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center, //
            modifier = Modifier.fillMaxSize().padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.SportsBasketball,
                contentDescription = "Icone activite",
                modifier = Modifier.size(48.dp) //
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Ajouter une Activité",
            )}
        }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(2.dp,Color(0xfffaf0e6))
                .clickable { navController.navigate("addOccupation") },
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F7FA))
        ) {
            Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center, //
            modifier = Modifier.fillMaxSize().padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.AddCircle,
                contentDescription = "Icône espece",
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Ajouter une espece",
            ) }
        }
    }
}

@Composable
fun listOccupation(model: AnimalViewModel = viewModel(), navController: NavHostController) {

}

@Composable
fun listSpecies(model: AnimalViewModel = viewModel(), navController: NavHostController) {

}

@Composable
fun addAnimal(model: AnimalViewModel = viewModel()) {}

@Composable
fun addSpecie(model: AnimalViewModel = viewModel()) {}

@Composable
fun addOccupation(model: AnimalViewModel = viewModel()) {}

@Composable
fun formulaire(model: AnimalViewModel = viewModel(), int: Int){

}

@Composable
fun AnimalScreen(model: AnimalViewModel = viewModel()) {
    Log.d(MAIN_TAG, "Showings animals")
    val ani by model.animals.collectAsState(initial = emptyList())
    LazyColumn() {
        itemsIndexed(ani) { index, anis ->
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xfffaf0e6))) {
                Row {
                    Text(
                        text = anis.nom,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.displaySmall
                    )
                }
            }
        }
    }
}

@Composable
fun OccupationScreen(model: AnimalViewModel = viewModel()) {
    val occ by model.occupations.collectAsState(initial = emptyList())
    val ani by model.animals.collectAsState(initial = emptyList())
    val spe by model.species.collectAsState(initial = emptyList())
    Log.d("combien occupation :","${occ.size}")
    Log.d(MAIN_TAG, "Showing future activities with animals")
    LazyColumn() {
        itemsIndexed(occ) { index, occs ->
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xfffaf0e6))) {
                Row {
                    Text(
                        text = occs.name,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.displaySmall
                    )
                }
            }
        }
    }
}

@Composable
fun AppBottomBar(navController: NavHostController) =  NavigationBar (
    containerColor = MaterialTheme.colorScheme.surface) {

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBarItem(selected = currentRoute == "animal",
        onClick = { navController.navigate("animal") { popUpTo("occupation") } },
        icon = { Icon(Icons.Filled.Pets, "animals") },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.onSurface
        ))
    NavigationBarItem(selected = currentRoute == "occupation",
        onClick = { navController.navigate("occupation") { launchSingleTop = true } },
        icon = { Icon(Icons.Filled.SportsBaseball, "occupation") },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.onSurface
        ))
    NavigationBarItem(selected = currentRoute == "add",
        onClick = { navController.navigate("add") { popUpTo("occupation") } },
        icon = { Icon(Icons.Filled.AddCircle, "add") },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.onSurface
        ))
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun AppTopBar(activity: Activity, topBarTitle: MutableState<String>) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult())
    {
        Log.d(MAIN_TAG, "We got return from option : ${it.resultCode}")
        if(it.resultCode == Activity.RESULT_OK ){
            activity.recreate()
        }
    }
    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.primary,
        ),
        title = {
            Text(
                topBarTitle.value,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = PersonalisedText.getTextStyle()
            )
        },
        navigationIcon = {
            IconButton(onClick = {
                val intent = Intent(context, OptionsActivity::class.java)
                launcher.launch(intent)
            }) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = "Localized description",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    )
}


@Composable
fun MonEcranPaysage(activity: Activity) {
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val topBarTitle = remember { mutableStateOf("Accueil") }
    Scaffold(
        topBar = { AppTopBar(activity,topBarTitle) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Row(modifier = Modifier // Ajouter un padding en haut pour pousser les éléments sous la TopAppBar
            .padding(padding)) {
            Box(modifier = Modifier
                .weight(1f)
                .background(Color(0xfff8dccd))
                .fillMaxHeight().fillMaxHeight()
            ) {
                AnimalScreen (  )
            }
            Box(modifier = Modifier
                .weight(1f)
                .background(Color(0xfffaf0e6))
                .fillMaxHeight()
            ) {
                OccupationScreen ( )
            }
        }

        // Floating Action Button (FAB) pour accéder à AddActivity
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp) // Ajouter un padding autour du FAB
        ) {
            FloatingActionButton(
                onClick = {
                    navController.navigate("activity") // Naviguer vers l'onglet AddActivities
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd) // Placer le FAB en bas à droite
                    .size(56.dp), // Taille du bouton
                containerColor = Color(0xfffaf0e6) // Couleur du fond du bouton
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Activity", tint = Color.White)
            }
        }
    }
}