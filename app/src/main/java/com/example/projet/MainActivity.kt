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
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.mutableStateListOf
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
import com.example.projet.database.Animals
import com.example.projet.database.Occupation
import com.example.projet.database.Species
import com.example.projet.ui.theme.PersonalisedText
import com.example.projet.database.Animals
import com.example.projet.database.Occupation
import com.example.projet.database.Species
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
                        IconButton(
                            onClick = {
                                model.suppOccupation(occs)
                            }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Supprimer l'activité",
                                tint = Color.Black
                            )
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = {
                showForm = true
                pickOccupation = null },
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
                nomOccSpe = "",
                descriptionOccSpe = "",
                title = "Ajouter une activité",
                labelText = "Nom de l'activité",
                descriptionText = "Description de l'activité",
                modif = true,
                onDismissRequest = { showForm = false },
                addOccSpe = { name, description ->
                    model.addOccupation(name, description)
                    showForm = false
                }
            )
        } else if(showForm){
            formOccSpe(
                title = titre,
                labelText = "Nom de l'activité",
                descriptionText = "Description de l'activité",
                nomOccSpe = pickOccupation?.name ?: "",
                descriptionOccSpe = pickOccupation?.description ?: "",
                modif = editForm,
                onDismissRequest = { showForm = false },
                onEditClick = {
                    editForm = true
                    titre = "Modifier une activité"},
                addOccSpe = { name, description ->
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
    nomOccSpe: String,
    descriptionOccSpe: String,
    modif : Boolean,
    model: AnimalViewModel = viewModel(),
    onDismissRequest: () -> Unit,
    addOccSpe: (String, String) -> Unit,
    onEditClick: () -> Unit = {}
) {
    var nom by remember { mutableStateOf(nomOccSpe) }
    var description by remember { mutableStateOf(descriptionOccSpe) }
    val isFormValid = nom.isNotBlank()
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            if (modif) {
            Button(
                onClick = {
                    addOccSpe(nom, description)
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
        }
    )
}

@Composable
fun formAnimal(
    title: String,
    labelText : String,
    nomAnimal: String,
    modif : Boolean,
    esp : Int,
    idAnimal: Int,
    occ : List<Int>,
    model: AnimalViewModel = viewModel(),
    onDismissRequest: () -> Unit,
    addAni: (String, Int, List<Int>) -> Unit,
    onEditClick: () -> Unit = {},
){
    var nom by remember { mutableStateOf(nomAnimal) }
    var idEsp = remember { mutableStateOf(esp) }
    val listOcc = remember { mutableStateListOf<Int>().apply { addAll(occ) } }
    val listSpecies = model.species.collectAsState(initial = emptyList()).value
    val listOccupation = model.occupations.collectAsState(initial = emptyList()).value
    val listOccupationAnimal = model.occupationAnimals.collectAsState(initial = emptyList()).value
    val isFormValid = nom.isNotBlank() && idEsp.value != 0
    var formOcc by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            if (modif) {
                Button(
                    onClick = {
                        addAni(nom, idEsp.value, listOcc.toList())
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
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Espece : ${listSpecies.find { it.idSpecies == idEsp.value }?.nom}", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Activités :", style = MaterialTheme.typography.bodyLarge)
                    listOcc.forEach { idOcc ->
                        val periodicity =
                            listOccupationAnimal.find { it.idAnimal == idAnimal && idOcc == it.idOccupation }?.periodicity
                        if (periodicity != null) {
                            Text(
                                text = "${listOccupation.find { it.idOccupation == idOcc }?.name} à ${periodicity / 60}h${periodicity % 60}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Modifier")
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable { formOcc = true }
                            .padding(4.dp)
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Modifier Activités")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Modifier les activités",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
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
                    Text(text = "Espèce", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    var rollSpe by remember { mutableStateOf(false) }
                    Box {
                        Button(onClick = { rollSpe = !rollSpe }) {
                            Text(
                                text = listSpecies.find { it.idSpecies == idEsp.value }?.nom
                                    ?: "Choisir une espèce"
                            )
                        }
                        DropdownMenu(
                            expanded = rollSpe,
                            onDismissRequest = { rollSpe = false }
                        ) {
                            listSpecies.forEach { species ->
                                DropdownMenuItem(
                                    text = { Text(species.nom) },
                                    onClick = {
                                        idEsp.value = species.idSpecies
                                        rollSpe = false
                                    }
                                )
                            }
                        }
                    }
                    Text(text = "Activités", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    var rollOcc by remember { mutableStateOf(false) }
                    Box {
                        Button(onClick = { rollOcc = !rollOcc }) {
                            Text(text = "Ajouter des activités (${listOcc.size})")
                        }
                        DropdownMenu(
                            expanded = rollOcc,
                            onDismissRequest = { rollOcc = false }
                        ) {
                            listOccupation.forEach { occupation ->
                                val isSelected =
                                    occupation.idOccupation in listOcc
                                DropdownMenuItem(
                                    text = {
                                        Row {
                                            Checkbox(
                                                checked = isSelected,
                                                onCheckedChange = null
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(occupation.name)
                                        }
                                    },
                                    onClick = {
                                        if (isSelected) {
                                            listOcc.remove(occupation.idOccupation)
                                        } else {
                                            listOcc.add(occupation.idOccupation)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    )
    if(formOcc){
        modifOccAnimal(id = idAnimal,
            model = model,
            onDismissRequest = { formOcc = false },
            onSave = { updatedActivities ->
                listOcc.clear()
                listOcc.addAll(updatedActivities)
                formOcc = false
            })
    }
}

@Composable
fun modifOccAnimal(
    id: Int,
    model: AnimalViewModel = viewModel(),
    onDismissRequest: () -> Unit,
    onSave: (List<Int>) -> Unit
){
    Log.d("test, test", "test $id")
    val listAllOccupationAnimals = model.occupationAnimals.collectAsState(initial = emptyList()).value
    val listOccupationAnimal = listAllOccupationAnimals.filter { it.idAnimal == id }.map { it.idOccupation }
    val listOccupation = model.occupations.collectAsState(initial = emptyList()).value
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            Button(onClick = { onSave(listOccupationAnimal) }) {
                Text("Sauvegarder")
            }
        },
        dismissButton = {
            Button(onClick = onDismissRequest) {
                Text("Annuler")
            }
        },
        title = { Text("Modifier les Activités") },
        text = {
            LazyColumn(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(listOccupationAnimal.size) { occId ->
                    Log.d("test", "$occId")
                    val occupation = listOccupation.find { it.idOccupation == occId }
                    val occupationDetails = listAllOccupationAnimals.find {
                        it.idAnimal == id && it.idOccupation == occId
                    }
                    Column {
                        Text(
                            text = occupation?.name ?: "Activité inconnue",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = occupation?.description ?: "Pas de description",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val periodicity = occupationDetails?.periodicity
                        if (periodicity != null) {
                            Text(
                                text = "Rappel : ${periodicity / 60}h${periodicity % 60}m",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    )
}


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
                            editForm = false
                        }
                    ) {
                    Row {
                        Text(
                            text = spe.nom,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.displaySmall
                        )
                        IconButton(
                            onClick = {
                                model.suppSpecies(spe)
                            }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Supprimer l'espèce",
                                tint = Color.Black
                            )
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { showForm = true
                pickSpecies = null },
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
                nomOccSpe = "",
                descriptionOccSpe = "",
                title = "Ajouter une espèce",
                labelText = "Nom de l'espèce",
                descriptionText = "Description de l'espèce",
                modif = true,
                onDismissRequest = { showForm = false },
                addOccSpe = { name, description ->
                    model.addSpecies(name, description)
                    showForm = false
                }
            )
        } else if(showForm){
            formOccSpe(
                title = "Modifier une espèce",
                labelText = "Nom de l'espèce",
                descriptionText = "Description de l'espèce",
                nomOccSpe = pickSpecies?.nom ?: "",
                descriptionOccSpe = pickSpecies?.description ?: "",
                onDismissRequest = { showForm = false },
                modif = editForm,
                onEditClick = {
                    editForm = true
                    titre = "Modifier une espèce"
                },
                addOccSpe = { name, description ->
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
    var editForm by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    var pickAnimal by remember { mutableStateOf<Animals?>(null) }
    val listOccPick = remember { mutableStateListOf<Int>() }
    var titre by remember { mutableStateOf("Détails de l'animal") }
    val ani by model.animals.collectAsState(initial = emptyList())
    val occupationAnimalsList = model.occupationAnimals.collectAsState(initial = emptyList()).value
    Box (modifier = Modifier.fillMaxSize()) {
        LazyColumn {
            itemsIndexed(ani) { index, anis ->
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xfffaf0e6)),
                    modifier = Modifier
                        .clickable {
                            pickAnimal = anis
                            showForm = true
                            editForm = false
                            listOccPick.clear()
                            listOccPick.addAll(occupationAnimalsList.filter { it.idAnimal == anis.idAnimal }.map { it.idOccupation })
                        }) {
                    Row {
                        Text(
                            text = anis.nom,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.displaySmall
                        )
                        IconButton(
                            onClick = {
                                model.suppAnimal(anis)
                            }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Supprimer l'animal",
                                tint = Color.Black
                            )
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = {
                pickAnimal = null
                showForm = true
                listOccPick.clear()},
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            shape = CircleShape,
            containerColor = Color(0xfff1b0a1)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add Species", tint = Color.White)
        }
        if(showForm && pickAnimal == null){
            formAnimal(
                title = "Ajouter un animal",
                labelText = "Nom de l'animal",
                nomAnimal = "",
                modif = true,
                idAnimal = 0,
                onDismissRequest = { showForm = false },
                esp = 0,
                occ = listOccPick,
                addAni = { name, idSpecies, idOccupation  ->
                    model.addAnimal(name, idSpecies, idOccupation)
                    showForm = false
                }
            )
        } else if(showForm){
            formAnimal(
                title = titre,
                labelText = "Nom de l'animal",
                nomAnimal = pickAnimal?.nom ?: "",
                idAnimal = pickAnimal?.idAnimal ?: 0,
                modif = editForm,
                onDismissRequest = { showForm = false },
                onEditClick = {
                    editForm = true
                    titre = "Modifier un animal"
                },
                esp = pickAnimal?.idSpecies ?: 0,
                occ = listOccPick,
                addAni = { name, idSpecies, idOccupation  ->
                    model.modifAnimal(pickAnimal!!.idAnimal, name, idSpecies, idOccupation)
                    showForm = false
                },
            )
        }
    }
}



@Composable
fun OccupationScreen(model: AnimalViewModel = viewModel()) {
//    val occ by model.occupationAnimals.collectAsState(initial = emptyList())
//    LazyColumn() {
//        itemsIndexed(occ) { index, occs ->
//            Card(colors = CardDefaults.cardColors(containerColor = Color(0xfffaf0e6))) {
//                Row {
//                    Text(
//                        text = occs.description,
//                        modifier = Modifier.weight(1f),
//                        style = MaterialTheme.typography.displaySmall
//                    )
//                }
//            }
//        }
//    }
}

@Composable
fun formAnimal(
    title: String,
    labelText : String,
    nomAnimal: String,
    modif : Boolean,
    esp : Int,
    idAnimal: Int,
    occ : List<Int>,
    model: AnimalViewModel = viewModel(),
    onDismissRequest: () -> Unit,
    addAni: (String, Int, List<Int>) -> Unit,
    onEditClick: () -> Unit = {},
){
    var nom by remember { mutableStateOf(nomAnimal) }
    var idEsp = remember { mutableStateOf(esp) }
    val listOcc = remember { mutableStateListOf<Int>().apply { addAll(occ) } }
    val listSpecies = model.species.collectAsState(initial = emptyList()).value
    val listOccupation = model.occupations.collectAsState(initial = emptyList()).value
    val listOccupationAnimal = model.occupationAnimals.collectAsState(initial = emptyList()).value
    val isFormValid = nom.isNotBlank() && idEsp.value != 0
    var formOcc by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            if (modif) {
                Button(
                    onClick = {
                        addAni(nom, idEsp.value, listOcc.toList())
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
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Espece : ${listSpecies.find { it.idSpecies == idEsp.value }?.nom}", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Activités :", style = MaterialTheme.typography.bodyLarge)
                    listOcc.forEach { idOcc ->
                        val periodicity =
                            listOccupationAnimal.find { it.idAnimal == idAnimal && idOcc == it.idOccupation }?.periodicity
                        if (periodicity != null) {
                            Text(
                                text = "${listOccupation.find { it.idOccupation == idOcc }?.name} à ${periodicity / 60}h${periodicity % 60}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Modifier")
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable { formOcc = true }
                            .padding(4.dp)
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Modifier Activités")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Modifier les activités",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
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
                    Text(text = "Espèce", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    var rollSpe by remember { mutableStateOf(false) }
                    Box {
                        Button(onClick = { rollSpe = !rollSpe }) {
                            Text(
                                text = listSpecies.find { it.idSpecies == idEsp.value }?.nom
                                    ?: "Choisir une espèce"
                            )
                        }
                        DropdownMenu(
                            expanded = rollSpe,
                            onDismissRequest = { rollSpe = false }
                        ) {
                            listSpecies.forEach { species ->
                                DropdownMenuItem(
                                    text = { Text(species.nom) },
                                    onClick = {
                                        idEsp.value = species.idSpecies
                                        rollSpe = false
                                    }
                                )
                            }
                        }
                    }
                    Text(text = "Activités", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    var rollOcc by remember { mutableStateOf(false) }
                    Box {
                        Button(onClick = { rollOcc = !rollOcc }) {
                            Text(text = "Ajouter des activités (${listOcc.size})")
                        }
                        DropdownMenu(
                            expanded = rollOcc,
                            onDismissRequest = { rollOcc = false }
                        ) {
                            listOccupation.forEach { occupation ->
                                val isSelected =
                                    occupation.idOccupation in listOcc
                                DropdownMenuItem(
                                    text = {
                                        Row {
                                            Checkbox(
                                                checked = isSelected,
                                                onCheckedChange = null
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(occupation.name)
                                        }
                                    },
                                    onClick = {
                                        if (isSelected) {
                                            listOcc.remove(occupation.idOccupation)
                                        } else {
                                            listOcc.add(occupation.idOccupation)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    )
    if(formOcc){
        modifOccAnimal(id = idAnimal,
            model = model,
            onDismissRequest = { formOcc = false },
            onSave = { updatedActivities ->
                listOcc.clear()
                listOcc.addAll(updatedActivities)
                formOcc = false
            })
    }
}

@Composable
fun modifOccAnimal(
    id: Int,
    model: AnimalViewModel = viewModel(),
    onDismissRequest: () -> Unit,
    onSave: (List<Int>) -> Unit
){
    Log.d("test, test", "test $id")
    val listAllOccupationAnimals = model.occupationAnimals.collectAsState(initial = emptyList()).value
    val listOccupationAnimal = listAllOccupationAnimals.filter { it.idAnimal == id }.map { it.idOccupation }
    val listOccupation = model.occupations.collectAsState(initial = emptyList()).value
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            Button(onClick = { onSave(listOccupationAnimal) }) {
                Text("Sauvegarder")
            }
        },
        dismissButton = {
            Button(onClick = onDismissRequest) {
                Text("Annuler")
            }
        },
        title = { Text("Modifier les Activités") },
        text = {
            LazyColumn(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(listOccupationAnimal.size) { occId ->
                    Log.d("test", "$occId")
                    val occupation = listOccupation.find { it.idOccupation == occId }
                    val occupationDetails = listAllOccupationAnimals.find {
                        it.idAnimal == id && it.idOccupation == occId
                    }
                    Column {
                        Text(
                            text = occupation?.name ?: "Activité inconnue",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = occupation?.description ?: "Pas de description",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val periodicity = occupationDetails?.periodicity
                        if (periodicity != null) {
                            Text(
                                text = "Rappel : ${periodicity / 60}h${periodicity % 60}m",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    )
}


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
                            editForm = false
                        }
                    ) {
                    Row {
                        Text(
                            text = spe.nom,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.displaySmall
                        )
                        IconButton(
                            onClick = {
                                model.suppSpecies(spe)
                            }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Supprimer l'espèce",
                                tint = Color.Black
                            )
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { showForm = true
                pickSpecies = null },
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
                nomOccSpe = "",
                descriptionOccSpe = "",
                title = "Ajouter une espèce",
                labelText = "Nom de l'espèce",
                descriptionText = "Description de l'espèce",
                modif = true,
                onDismissRequest = { showForm = false },
                addOccSpe = { name, description ->
                    model.addSpecies(name, description)
                    showForm = false
                }
            )
        } else if(showForm){
            formOccSpe(
                title = "Modifier une espèce",
                labelText = "Nom de l'espèce",
                descriptionText = "Description de l'espèce",
                nomOccSpe = pickSpecies?.nom ?: "",
                descriptionOccSpe = pickSpecies?.description ?: "",
                onDismissRequest = { showForm = false },
                modif = editForm,
                onEditClick = {
                    editForm = true
                    titre = "Modifier une espèce"
                },
                addOccSpe = { name, description ->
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
    var editForm by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    var pickAnimal by remember { mutableStateOf<Animals?>(null) }
    val listOccPick = remember { mutableStateListOf<Int>() }
    var titre by remember { mutableStateOf("Détails de l'animal") }
    val ani by model.animals.collectAsState(initial = emptyList())
    val occupationAnimalsList = model.occupationAnimals.collectAsState(initial = emptyList()).value
    Box (modifier = Modifier.fillMaxSize()) {
        LazyColumn {
            itemsIndexed(ani) { index, anis ->
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xfffaf0e6)),
                    modifier = Modifier
                        .clickable {
                            pickAnimal = anis
                            showForm = true
                            editForm = false
                            listOccPick.clear()
                            listOccPick.addAll(occupationAnimalsList.filter { it.idAnimal == anis.idAnimal }.map { it.idOccupation })
                        }) {
                    Row {
                        Text(
                            text = anis.nom,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.displaySmall
                        )
                        IconButton(
                            onClick = {
                                model.suppAnimal(anis)
                            }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Supprimer l'animal",
                                tint = Color.Black
                            )
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = {
                pickAnimal = null
                showForm = true
                listOccPick.clear()},
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            shape = CircleShape,
            containerColor = Color(0xfff1b0a1)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add Species", tint = Color.White)
        }
        if(showForm && pickAnimal == null){
            formAnimal(
                title = "Ajouter un animal",
                labelText = "Nom de l'animal",
                nomAnimal = "",
                modif = true,
                idAnimal = 0,
                onDismissRequest = { showForm = false },
                esp = 0,
                occ = listOccPick,
                addAni = { name, idSpecies, idOccupation  ->
                    model.addAnimal(name, idSpecies, idOccupation)
                    showForm = false
                }
            )
        } else if(showForm){
            formAnimal(
                title = titre,
                labelText = "Nom de l'animal",
                nomAnimal = pickAnimal?.nom ?: "",
                idAnimal = pickAnimal?.idAnimal ?: 0,
                modif = editForm,
                onDismissRequest = { showForm = false },
                onEditClick = {
                    editForm = true
                    titre = "Modifier un animal"
                },
                esp = pickAnimal?.idSpecies ?: 0,
                occ = listOccPick,
                addAni = { name, idSpecies, idOccupation  ->
                    model.modifAnimal(pickAnimal!!.idAnimal, name, idSpecies, idOccupation)
                    showForm = false
                },
            )
        }
    }
}



@Composable
fun OccupationScreen(model: AnimalViewModel = viewModel()) {
//    val occ by model.occupationAnimals.collectAsState(initial = emptyList())
//    LazyColumn() {
//        itemsIndexed(occ) { index, occs ->
//            Card(colors = CardDefaults.cardColors(containerColor = Color(0xfffaf0e6))) {
//                Row {
//                    Text(
//                        text = occs.description,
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