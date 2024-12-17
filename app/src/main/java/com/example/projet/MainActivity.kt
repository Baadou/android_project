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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsBaseball
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    orientation: Int
){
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
                composable("occupation") { OccupationScreen { topBarTitle.value = PersonalisedText.getStringFromId(0) } }
                composable("animal") { AnimalScreen{ topBarTitle.value = PersonalisedText.getStringFromId(1) }  }
                composable("add") { AddScreen{ topBarTitle.value = PersonalisedText.getStringFromId(2) }  }
            }
        }
}

@Composable
fun AddScreen(function: () -> Unit) {
    Log.d(MAIN_TAG, "Showing Add menu")
    function()
    //TODO add parameters for addings things
}

@Composable
fun AnimalScreen(function: () -> Unit) {
    Log.d(MAIN_TAG, "Showings animals")
    function()
    //TODO display the animals

}

@Composable
fun OccupationScreen(function: () -> Unit) {
    Log.d(MAIN_TAG, "Showing future activities with animals")
    function()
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
                .background(Color.Blue)
                .fillMaxHeight().fillMaxHeight()
            ) {
                AnimalScreen {  }
            }
            Box(modifier = Modifier
                .weight(1f)
                .background(Color.Red)
                .fillMaxHeight()
            ) {
                OccupationScreen {  }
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
                containerColor = Color.Blue // Couleur du fond du bouton
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Activity", tint = Color.White)
            }
        }
    }
}