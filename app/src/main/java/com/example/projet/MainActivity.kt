package com.example.projet

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsBaseball
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.twotone.AddCircle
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
import androidx.compose.runtime.MutableState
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
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowWidthSizeClass
import com.example.projet.ui.theme.PersonalisedText
import com.example.projet.ui.theme.ProjetTheme

//PARTICULIER REFINE
//TODO [X] corriger le front partout woofwoof

//MUST BE DONE
//TODO [0] Premier DIALOG DE SPECIES OU ANIMAL METTRE LA FREQ DES ACTIVIER
//TODO [1] ajouter depuis la vue d'activiter le faire de pouvoir changer les espece par defaut //RECUP LE CODE DE LA LISTE DES ACTIVITER ET LE READATPER
//TODO [2] A LA MAJ DE SPECIES DO FAIRE LES MODIF EN CASCADE POUR ANIMAL DO
//TODO [3] dans modif / creation de occupation faire un selection dhoraire
//TODO [4] Ajouter depuis la modif d'occupation de speicies modif tout les animo(faire oucle sur tout les animal do de cette espece)
//TODO [6] BUG quand on a une activité suppr depuis les animo
//TODO [7~] Quand on voit un activité il faut aussi preciser la freq
//TODO [8] QUAND ON AJOUTE Occupatiton AU SPECIES AJOUTER DANS ANIMALDO ?
//TODO [9] Tour des autre TODO un peu partout
//TODO [10] CORRECT FRENCH ENCORE

//PLUS
//TODO [Z] si le temps affcicher par section
//TODO [Z] ajouter les photo


const val MAIN_TAG = "MainAct"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //Creation of the notification channel if needed

        //Init the preferenceLoader for the theme and differents user specific values
        PreferencesLoader.init(this)
        PersonalisedText.initArrays(resources)

        //Create channels for notification
        ourWorkerManager.init(this)
        requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),0)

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
    orientation: Int)
{
    val snackbarHostState = remember { SnackbarHostState() }
    CheckAjout(snackbarHostState = snackbarHostState)
    if (windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.COMPACT || orientation == Configuration.ORIENTATION_PORTRAIT) {
        Log.d(MAIN_TAG, "Loading in portrait mod")
        EcranPortrait(activity, LocalContext.current )
    } else {
        Log.d(MAIN_TAG, "Loading in paysage mod")
        MonEcranPaysage(activity, LocalContext.current )
    }
}


@Composable
fun EcranPortrait(activity: Activity, context: Context) {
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
                    IncomingOccupationScreen () }
                composable("animal") {
                    topBarTitle.value = PersonalisedText.getStringFromId(1)
                    AnimalScreen(context = context) }
                composable("add") {
                    topBarTitle.value = "Que souhaitez vous ajouter ?"
                    //topBarTitle.value = PersonalisedText.getStringFromId(2)
                    AddScreenPortrait (navController = navController) }
                composable("listSpecies") {
                    topBarTitle.value = "Les espèces"
                    ListSpecies()
                }
                composable("listOccupation") {
                    topBarTitle.value = "Les activités"
                    ListOccupation()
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
        onClick = { navController.navigate("occupation") {
            launchSingleTop = true
            popUpTo("occupation")
        }},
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
fun MonEcranPaysage(activity: Activity, context: Context) {
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val topBarTitle = remember { mutableStateOf(PersonalisedText.getStringFromId(13)) }
    var buttonClicked by remember { mutableStateOf(false) }
    val currentBackStackEntry = navController.currentBackStackEntryAsState()
    val isOnOccupationScreen = currentBackStackEntry.value?.destination?.route == "occupation"
    Scaffold(
        topBar = { AppTopBar(activity, topBarTitle) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "occupation",
            modifier = Modifier.padding(padding)
        ) {
            composable("occupation") {
                topBarTitle.value = PersonalisedText.getStringFromId(0)
                IncomingOccupationScreen()
            }
            composable("animal") {
                topBarTitle.value = PersonalisedText.getStringFromId(1)
                AnimalScreen(context = context)
            }
            composable("listSpecies") {
                topBarTitle.value = "Les espèces"
                ListSpecies()
            }
            composable("listOccupation") {
                topBarTitle.value = "Les activités"
                ListOccupation()
            }
        }
        if(isOnOccupationScreen){
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                if (buttonClicked) {
                    FloatingActionButton(
                        onClick = {
                            navController.navigate("animal")
                            buttonClicked = false
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-80).dp, y = (-80).dp),
                        shape = CircleShape,
                        containerColor = Color(0xff5906A5)
                    ) {
                        Icon(
                            Icons.Filled.Pets,
                            contentDescription = "Ajout d'animal",
                            tint = Color.White
                        )
                    }
                    FloatingActionButton(
                        onClick = {
                            navController.navigate("listOccupation")
                            buttonClicked = false
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (0).dp, y = (-100).dp),
                        shape = CircleShape,
                        containerColor = Color(0xffb3e5fc)
                    ) {
                        Icon(
                            Icons.Filled.SportsBasketball,
                            contentDescription = "Ajout d'activities",
                            tint = Color.White
                        )
                    }
                    FloatingActionButton(
                        onClick = {
                            navController.navigate("listSpecies")
                            buttonClicked = false
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-100).dp, y = (0).dp),
                        shape = CircleShape,
                        containerColor = Color(0xffc8e6c9)
                    ) {
                        Icon(
                            Icons.TwoTone.AddCircle,
                            contentDescription = "Ajout d'espece",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = PersonalisedText.getStringFromId(2),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                FloatingActionButton(
                    onClick = { buttonClicked = !buttonClicked },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(56.dp),
                    shape = CircleShape,
                    containerColor = Color(0xff5906A5)
                ) {
                    Icon(
                        imageVector = if (buttonClicked) Icons.Filled.Close else Icons.Filled.Add,
                        contentDescription = "Add Activity",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
