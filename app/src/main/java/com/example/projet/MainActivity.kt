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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsBaseball
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextField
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
import com.example.projet.database.Occupation
import com.example.projet.database.Species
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
    checkAjout(snackbarHostState = snackbarHostState)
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
                    topBarTitle.value = "Que souhaitez vous ajouter ?"
                    //topBarTitle.value = PersonalisedText.getStringFromId(2)
                    AddScreenPortrait (navController = navController) }
                composable("listSpecies") {
                    topBarTitle.value = "Les espèces"
                    listSpecies()
                }
                composable("listOccupation") {
                    topBarTitle.value = "Les activités"
                    listOccupation()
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
                .clickable { navController.navigate("listOccupation") { popUpTo("add") }},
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
                .clickable { navController.navigate("listSpecies") { popUpTo("add") } },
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
fun listOccupation(model: AnimalViewModel = viewModel()) {
    val occ by model.occupations.collectAsState(initial = emptyList())
    var showForm by remember { mutableStateOf(false) }
    var editForm by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    var pickOccupation by remember { mutableStateOf<Occupation?>(null) }
    var titre by remember { mutableStateOf("Détails de l'activité") }
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn {
            itemsIndexed(occ) { index, occs ->
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xfffaf0e6)),
                    modifier = Modifier
                        .clickable {
                            pickOccupation = occs
                            showForm = true
                            editForm = false
                        }
                ) {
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
        FloatingActionButton(
            onClick = { showForm = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            shape = CircleShape,
            containerColor = Color(0xfff1b0a1)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add Activity", tint = Color.White)
        }
        if (showForm && pickOccupation == null) {
            formOccSpe(
                nonOccSpe = "",
                descriptionOccSpe = "",
                title = "Ajouter une activité",
                labelText = "Nom de l'activité",
                descriptionText = "Description de l'activité",
                modif = true,
                onDismissRequest = { showForm = false },
                addOcc = { name, description ->
                    model.addOccupation(name, description)
                    showForm = false
                }
            )
        } else if(showForm){
            formOccSpe(
                title = titre,
                labelText = "Nom de l'activité",
                descriptionText = "Description de l'activité",
                nonOccSpe = pickOccupation?.name ?: "",
                descriptionOccSpe = pickOccupation?.description ?: "",
                modif = editForm,
                onDismissRequest = { showForm = false },
                onEditClick = {
                    editForm = true
                    titre = "Modifier une activité"},
                addOcc = { name, description ->
                    model.modifOccupation(pickOccupation!!.idOccupation, name, description)
                    showForm = false
                }
            )
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
        checkAjout(snackbarHostState = snackbarHostState)
    }
}

@Composable
fun checkAjout(model: AnimalViewModel = viewModel(), snackbarHostState: SnackbarHostState){
    var err by model.erreurIns
    LaunchedEffect(err) {
        when (err) {
            1 -> snackbarHostState.showSnackbar("erreur d'insertion")
            2 -> snackbarHostState.showSnackbar("insertion ok")
            3 -> snackbarHostState.showSnackbar("existe déjà")
            4 -> snackbarHostState.showSnackbar("modification ok")
        }
        err = 0
    }
}

@Composable
fun formOccSpe(
    title: String,
    labelText : String,
    descriptionText: String,
    nonOccSpe: String,
    descriptionOccSpe: String,
    modif : Boolean,
    model: AnimalViewModel = viewModel(),
    onDismissRequest: () -> Unit,
    addOcc: (String, String) -> Unit,
    onEditClick: () -> Unit = {}
) {
    var nom by remember { mutableStateOf(nonOccSpe) }
    var description by remember { mutableStateOf(descriptionOccSpe) }
    val isFormValid = nom.isNotBlank()
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            if (modif) {
            Button(
                onClick = {
                    addOcc(nom, description)
                },
                enabled = isFormValid
            ) {
                Text(text = "Valider")
            }}
        },
        dismissButton = {
            if (modif) {
            Button(onClick = onDismissRequest) {
                Text(text = "Annuler")
            }}
        },
        title = { Text(text = title) },
        text = {
            Column {
                if (!modif) {
                    Text(text = "Nom : $nom", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Description : ${if (description.isBlank()) "Pas de description" else description}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Modifier")
                    }
                } else {
                    TextField(
                        value = nom,
                        onValueChange = { nom = it },
                        label = { Text(labelText) },
                        isError = model.erreurIns.value == 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (model.erreurIns.value == 3) {
                        Text(
                            text = "Ce nom existe déjà",
                            color = Color.Red,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(descriptionText) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
    )
}

//@Composable
//



@Composable
fun listSpecies(model: AnimalViewModel = viewModel()) {
    val species by model.species.collectAsState(initial = emptyList())
    var showForm by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    var editForm by remember { mutableStateOf(false) }
    var titre by remember { mutableStateOf("Détails de l'espèce") }
    var pickSpecies by remember { mutableStateOf<Species?>(null) }
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn {
            itemsIndexed(species) { index, spe ->
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xfffaf0e6)),
                    modifier = Modifier
                        .clickable {
                            pickSpecies = spe
                            showForm = true
                        }
                    ) {
                    Row {
                        Text(
                            text = spe.nom,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.displaySmall
                        )
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { showForm = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            shape = CircleShape,
            containerColor = Color(0xfff1b0a1)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add Species", tint = Color.White)
        }
        if (showForm && pickSpecies == null) {
            formOccSpe(
                nonOccSpe = "",
                descriptionOccSpe = "",
                title = "Ajouter une espèce",
                labelText = "Nom de l'espèce",
                descriptionText = "Description de l'espèce",
                modif = false,
                onDismissRequest = { showForm = false },
                addOcc = { name, description ->
                    model.addSpecies(name, description)
                    showForm = false
                }
            )
        } else if(showForm){
            formOccSpe(
                title = "Modifier une espèce",
                labelText = "Nom de l'espèce",
                descriptionText = "Description de l'espèce",
                nonOccSpe = pickSpecies?.nom ?: "",
                descriptionOccSpe = pickSpecies?.description ?: "",
                onDismissRequest = { showForm = false },
                modif = editForm,
                onEditClick = {
                    editForm = true
                    titre = "Modifier une espèce"
                },
                addOcc = { name, description ->
                    model.modifSpecies(pickSpecies!!.idSpecies, name, description)
                    showForm = false
                }
            )
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
        checkAjout(snackbarHostState = snackbarHostState)
    }
}

@Composable
fun AnimalScreen(model: AnimalViewModel = viewModel()) {
    var showForm by remember { mutableStateOf(false) }
    Log.d(MAIN_TAG, "Showings animals")
    val ani by model.animals.collectAsState(initial = emptyList())
    Box (modifier = Modifier.fillMaxSize()) {
        LazyColumn {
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
        FloatingActionButton(
            onClick = { showForm = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            shape = CircleShape,
            containerColor = Color(0xfff1b0a1)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add Species", tint = Color.White)
        }
    }
}

@Composable
fun OccupationScreen(model: AnimalViewModel = viewModel()) {
//    val occ by model.occupations.collectAsState(initial = emptyList())
//    val ani by model.animals.collectAsState(initial = emptyList())
//    val spe by model.species.collectAsState(initial = emptyList())
//    Log.d("combien occupation :","${occ.size}")
//    Log.d(MAIN_TAG, "Showing future activities with animals")
//    LazyColumn() {
//        itemsIndexed(occ) { index, occs ->
//            Card(colors = CardDefaults.cardColors(containerColor = Color(0xfffaf0e6))) {
//                Row {
//                    Text(
//                        text = occs.name,
//                        modifier = Modifier.weight(1f),
//                        style = MaterialTheme.typography.displaySmall
//                    )
//                }
//            }
//        }
//    }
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            FloatingActionButton(
                onClick = {
                    navController.navigate("activity")
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(56.dp),
                shape = CircleShape,
                containerColor = Color(0xfffaf0e6)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Activity", tint = Color.White)
            }
        }
    }
}