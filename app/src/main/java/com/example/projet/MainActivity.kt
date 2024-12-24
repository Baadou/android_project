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
import com.example.projet.database.AnimalDo
import com.example.projet.database.Animals
import com.example.projet.database.Occupation
import com.example.projet.database.Species
import com.example.projet.ui.theme.PersonalisedText
import com.example.projet.ui.theme.ProjetTheme
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList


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
    CheckAjout(snackbarHostState = snackbarHostState)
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
                text = PersonalisedText.getStringFromId(11),
                style = PersonalisedText.getTextStyle()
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
                text = PersonalisedText.getStringFromId(12),
                style = PersonalisedText.getTextStyle()
            ) }
        }
    }
}

@Composable
fun ListOccupation(model: AnimalViewModel = viewModel()) {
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
                            style = PersonalisedText.getTextStyleUnderText(MaterialTheme.colorScheme)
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
            FormOcc(
                title = PersonalisedText.getStringFromId(11),
                labelText = PersonalisedText.getStringFromId(25),
                descriptionText = PersonalisedText.getStringFromId(36),
                occupation = null,
                edit = true,
                modif = false,
                onDismissRequest = { showForm = false },
                out = { showForm = false }
            )
        } else if(showForm){
            FormOcc(
                title = titre,
                labelText = PersonalisedText.getStringFromId(25),
                descriptionText = PersonalisedText.getStringFromId(36),
                edit = editForm,
                modif = true,
                occupation = pickOccupation,
                onDismissRequest = { showForm = false },
                onEditClick = {
                    editForm = true
                    titre = "Modifier une activité"},
                out = { showForm = false }
            )
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
        CheckAjout(snackbarHostState = snackbarHostState)
    }
}

@Composable
fun CheckAjout(model: AnimalViewModel = viewModel(), snackbarHostState: SnackbarHostState){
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
fun FormOcc( title: String,
             labelText : String,
             descriptionText: String,
             edit : Boolean,
             modif: Boolean,
             occupation: Occupation?,
             model: AnimalViewModel = viewModel(),
             onDismissRequest: () -> Unit,
             onEditClick: () -> Unit = {},
             out: () -> Unit
) {
    var nom by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val isFormValid = nom.isNotBlank()
    LaunchedEffect(Unit) {
        if (modif) {
            nom = occupation?.name ?: ""
            description = occupation?.description ?: ""
        }
    }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            if (edit) {
                Button(
                    onClick = {
                        if (modif) {
                            val occModif = occupation!!.copy(name = nom, description = description)
                            model.modifOccupation(occModif)
                        } else {
                            model.addOccupation(nom, description)
                        }
                        out()
                    },
                    enabled = isFormValid
                ) {
                    Text(text = PersonalisedText.getStringFromId(31),
                        style = PersonalisedText.getTextStyle())
                }}
        },
        dismissButton = {
            if (edit) {
                Button(onClick = onDismissRequest) {
                    Text(text = PersonalisedText.getStringFromId(14),
                        style = PersonalisedText.getTextStyle())
                }}
        },
        title = { Text(text = title,
            style = PersonalisedText.getTextStyleTitle(MaterialTheme.colorScheme)) },
        text = {
            Column {
                if (!edit) {
                    Text(text = PersonalisedText.getStringFromId(24)+" : $nom",
                        style = PersonalisedText.getTextStyleTitle(MaterialTheme.colorScheme))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = PersonalisedText.getStringFromId(29) + " : ${if (description.isBlank()) PersonalisedText.getStringFromId(30) else description}",
                        style = PersonalisedText.getTextStyle()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Modifier")
                    }
                } else {
                    TextField(
                        value = nom,
                        onValueChange = { nom = it },
                        label = { Text(text = labelText, style = PersonalisedText.getTextStyle()) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(text = descriptionText, style = PersonalisedText.getTextStyle()) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    )
}
@Composable
fun FormSpe(
    title: String,
    labelText : String,
    descriptionText: String,
    edit : Boolean,
    modif: Boolean,
    species: Species?,
    model: AnimalViewModel = viewModel(),
    onDismissRequest: () -> Unit,
    onEditClick: () -> Unit = {},
    out: () -> Unit
) {
    var nom by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val isFormValid = nom.isNotBlank()
    LaunchedEffect(Unit) {
        if (modif) {
            nom = species?.nom ?: ""
            description = species?.description ?: ""
        }
    }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            if (edit) {
                Button(
                    onClick = {
                        if (modif) {
                            val speModif = species!!.copy(nom = nom, description = description)
                            model.modifSpecies(speModif)
                        } else {
                            model.addSpecies(nom, description)
                        }
                        out()
                    },
                    enabled = isFormValid
                ) {
                    Text(text = PersonalisedText.getStringFromId(31),
                        style = PersonalisedText.getTextStyle())
                }}
        },
        dismissButton = {
            if (edit) {
                Button(onClick = onDismissRequest) {
                    Text(text = PersonalisedText.getStringFromId(14),
                        style = PersonalisedText.getTextStyle())
                }}
        },
        title = { Text(text = title,
            style = PersonalisedText.getTextStyleTitle(MaterialTheme.colorScheme)) },
        text = {
            Column {
                if (!edit) {
                    Text(text = PersonalisedText.getStringFromId(24)+" : $nom",
                        style = PersonalisedText.getTextStyleTitle(MaterialTheme.colorScheme))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = PersonalisedText.getStringFromId(29) + " : ${if (description.isBlank()) PersonalisedText.getStringFromId(30) else description}",
                        style = PersonalisedText.getTextStyle()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Modifier")
                    }
                } else {
                    TextField(
                        value = nom,
                        onValueChange = { nom = it },
                        label = { Text(text = labelText, style = PersonalisedText.getTextStyle()) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(text = descriptionText, style = PersonalisedText.getTextStyle()) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
//                    var speDefaultOcc by remember { mutableStateOf(false) }
//                    val speciesDo = model.test( species!!.idSpecies)
//                    val listOccupation = model.occupations.collectAsState(initial = emptyList()).value
//                    Box {
//                        Button(onClick = { speDefaultOcc = !speDefaultOcc }) {
//                            Text(text = PersonalisedText.getStringFromId(21) + "(${speciesDo.size})",
//                                style = PersonalisedText.getTextStyle())
//                        }
//                        DropdownMenu(
//                            expanded = speDefaultOcc,
//                            onDismissRequest = { speDefaultOcc = false }
//                        ) {
//                            listOccupation.forEach { occupation ->
//                                val isSelected =
//                                    occupation.idOccupation in speciesDo
//                                DropdownMenuItem(
//                                    text = {
//                                        Row {
//                                            Checkbox(
//                                                checked = isSelected,
//                                                onCheckedChange = null
//                                            )
//                                            Spacer(modifier = Modifier.width(8.dp))
//                                            Text(occupation.name,
//                                                style = PersonalisedText.getTextStyle())
//                                        }
//                                    },
//                                    onClick = {
//                                        if (isSelected) {
//                                            speciesDo.remove(occupation.idOccupation)
//                                        } else {
//                                            speciesDo.add(occupation.idOccupation)
//                                        }
//                                    }
//                                )
//                            }
//                        }
//                    }
                }
            }
        }
    )
}

@Composable
fun FormAnimal(
    title: String,
    labelText : String,
    edit: Boolean,
    modif : Boolean,
    animal: Animals?,
    occ : List<Int>,
    model: AnimalViewModel = viewModel(),
    onDismissRequest: () -> Unit,
    onEditClick: () -> Unit = {},
    out: () -> Unit
){
    var nom by remember { mutableStateOf("") }
    val idEsp = remember { mutableStateOf(0) }
    val listOcc = remember { mutableStateListOf<Int>().apply { addAll(occ) } }
    if(modif){
        nom = animal!!.nom
        idEsp.value = animal.idSpecies
    }
    val listSpecies = model.species.collectAsState(initial = emptyList()).value
    val listOccupation = model.occupations.collectAsState(initial = emptyList()).value
    val listOccupationAnimal = model.occupationOfAllAnimals.collectAsState(initial = emptyList()).value
    val isFormValid = nom.isNotBlank() && idEsp.value != 0
    var formHoraire by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            if (edit) {
                Button(
                    onClick = {
                        if(modif){
                            val aniModif = animal!!.copy(nom = nom, idSpecies = idEsp.value)
                            model.modifAnimal(aniModif)
                            out()
                        } else {
                            model.addAnimal(nom, idEsp.value, listOcc)
                            out()
                        }
                    },
                    enabled = isFormValid
                ) {
                    Text(text = PersonalisedText.getStringFromId(15),
                        style = PersonalisedText.getTextStyle())
                }}
        },
        dismissButton = {
            if (edit) {
                Button(onClick = onDismissRequest) {
                    Text(text = PersonalisedText.getStringFromId(14),
                        style = PersonalisedText.getTextStyle())
                }}
        },
        title = { Text(text = title, style = PersonalisedText.getTextStyle()) },
        text = {
            Column {
                if (!edit) {
                    Text(text = PersonalisedText.getStringFromId(24) + " : $nom",
                        style = PersonalisedText.getTextStyleTitle(MaterialTheme.colorScheme))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = PersonalisedText.getStringFromId(17)+ " : ${listSpecies.find { it.idSpecies == idEsp.value }?.nom}",
                        style = PersonalisedText.getTextStyleTitle(MaterialTheme.colorScheme))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = PersonalisedText.getStringFromId(20) + " :",
                        style = PersonalisedText.getTextStyleTitle(MaterialTheme.colorScheme))
                    listOcc.forEach { idOcc ->
                        Text(text = "${listOccupation.find { it.idOccupation == idOcc }?.name} à ${listOccupationAnimal.find { it.idOccupation == idOcc }?.heure}h${listOccupationAnimal.find { it.idOccupation == idOcc }?.minute}",
                            style = PersonalisedText.getTextStyleTitle(MaterialTheme.colorScheme))

                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Modifier")
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(4.dp)
                    ) {
                        Button(onClick = {formHoraire=true}) {
                            Text(text = "Modifier horaire d'activité",
                                style = PersonalisedText.getTextStyle())
                        }
                    }
                } else {
                    TextField(
                        value = nom,
                        onValueChange = { nom = it },
                        label = { Text(labelText) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = PersonalisedText.getStringFromId(19),
                        style = PersonalisedText.getTextStyle())
                    Spacer(modifier = Modifier.height(16.dp))
                    var rollSpe by remember { mutableStateOf(false) }
                    Box {
                        Button(onClick = { rollSpe = !rollSpe }) {
                            Text(
                                text = listSpecies.find { it.idSpecies == idEsp.value }?.nom
                                    ?: PersonalisedText.getStringFromId(16),
                                style = PersonalisedText.getTextStyle()
                            )
                        }
                        DropdownMenu(
                            expanded = rollSpe,
                            onDismissRequest = { rollSpe = false }
                        ) {
                            listSpecies.forEach { species ->
                                DropdownMenuItem(
                                    text = { Text(text = species.nom,
                                        style = PersonalisedText.getTextStyle()) },
                                    onClick = {
                                        idEsp.value = species.idSpecies
                                        rollSpe = false
                                    }
                                )
                            }
                        }
                    }
                    Text(text = PersonalisedText.getStringFromId(20),
                        style = PersonalisedText.getTextStyle())
                    Spacer(modifier = Modifier.height(16.dp))
                    var rollOcc by remember { mutableStateOf(false) }
                    Box {
                        Button(onClick = { rollOcc = !rollOcc }) {
                            Text(text = PersonalisedText.getStringFromId(21) + "(${listOcc.size})",
                                style = PersonalisedText.getTextStyle())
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
                                            Text(occupation.name,
                                                style = PersonalisedText.getTextStyle())
                                        }
                                    },
                                    onClick = {
                                        if (isSelected) {
                                            listOcc.remove(occupation.idOccupation)
                                            if(animal != null)model.suppAnimalDo(animal.idAnimal, occupation.idOccupation)
                                        } else {
                                            listOcc.add(occupation.idOccupation)
                                            if(animal != null) model.addAnimalDo(animal.idAnimal, occupation.idOccupation)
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
    if(formHoraire){
        ModifHoraireAnimal(id = animal!!.idAnimal,
            model = model,
            onDismissRequest = { formHoraire = false },
            out = { formHoraire = false })
    }
}

@Composable
fun ModifHoraireAnimal(
    id: Int,
    model: AnimalViewModel = viewModel(),
    onDismissRequest: () -> Unit,
    out: () -> Unit,
){
    model.getAnimalDo(id)
    val occupationAnimal = model.occupationOfAnAnimal.collectAsState(initial = emptyList()).value
    val listAllOccupation = model.occupations.collectAsState(initial = emptyList()).value
    var choixHoraire by remember { mutableStateOf(false) }
    var pickAnimalDo by remember { mutableStateOf<AnimalDo?>(null) }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {},
        dismissButton = {
            Button(onClick = onDismissRequest) {
                Text(text = "Retour",
                    style = PersonalisedText.getTextStyle())
            }
        },
        title = { Text(text = PersonalisedText.getStringFromId(33),
            style = PersonalisedText.getTextStyle()) },
        text = {
            LazyColumn(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(occupationAnimal) { index, animalDo ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xfffaf0e6)),
                        modifier = Modifier.clickable {
                            choixHoraire = true
                            pickAnimalDo = animalDo
                        }.height(40.dp)
                    ){
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = listAllOccupation.find { it.idOccupation == animalDo.idOccupation }?.name
                                    ?: "",
                                style = PersonalisedText.getTextStyleUnderText(MaterialTheme.colorScheme)
                            )
                        }
                    }
                }
            }

        }
    )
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
fun ListSpecies(model: AnimalViewModel = viewModel()) {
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
                    Row (verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = spe.nom,
                            modifier = Modifier.weight(1f)
                            .padding(start = 16.dp),
                            style = PersonalisedText.getTextStyleUnderText(MaterialTheme.colorScheme)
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
            FormSpe(
                title = PersonalisedText.getStringFromId(12),
                labelText = PersonalisedText.getStringFromId(37),
                descriptionText = PersonalisedText.getStringFromId(38),
                modif = false,
                edit = true,
                species = pickSpecies,
                onDismissRequest = { showForm = false },
                out = { showForm = false }
            )
        } else if(showForm){
            FormSpe (
                title = PersonalisedText.getStringFromId(39),
                labelText = PersonalisedText.getStringFromId(37),
                descriptionText = PersonalisedText.getStringFromId(38),
                onDismissRequest = { showForm = false },
                modif = true,
                edit = editForm,
                species = pickSpecies,
                onEditClick = {
                    editForm = true
                    titre = "Modifier une espèce"
                },
                out = {showForm = false}
            )
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
        CheckAjout(snackbarHostState = snackbarHostState)
    }
}


@Composable
fun AnimalScreen(model: AnimalViewModel = viewModel()) {
    var showForm by remember { mutableStateOf(false) }
    var editForm by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    var pickAnimal by remember { mutableStateOf<Animals?>(null) }
    val listOccPick = remember { mutableStateListOf<Int>() }
    var titre by remember { mutableStateOf(PersonalisedText.getStringFromId(27)) }
    val ani by model.animals.collectAsState(initial = emptyList())
    val occupationAnimalsList = model.occupationOfAllAnimals.collectAsState(initial = emptyList()).value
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
                            style = PersonalisedText.getTextStyleUnderText(MaterialTheme.colorScheme)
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
            FormAnimal(
                title = PersonalisedText.getStringFromId(22),
                labelText = PersonalisedText.getStringFromId(20),
                edit = true,
                modif = false,
                animal = pickAnimal,
                onDismissRequest = { showForm = false },
                occ = listOccPick,
                out = { showForm = false }
            )
        } else if(showForm){
            FormAnimal(
                title = titre,
                labelText = PersonalisedText.getStringFromId(23),
                edit = editForm,
                modif = true,
                animal = pickAnimal,
                onDismissRequest = { showForm = false },
                onEditClick = {
                    editForm = true
                    titre = PersonalisedText.getStringFromId(26)
                },
                occ = listOccPick,
                out = { showForm = false }
            )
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
fun MonEcranPaysage(activity: Activity) {
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val topBarTitle = remember { mutableStateOf(PersonalisedText.getStringFromId(13)) }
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