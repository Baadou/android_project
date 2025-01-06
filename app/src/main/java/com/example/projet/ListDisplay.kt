package com.example.projet

import android.content.Context
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.projet.database.AnimalDo
import com.example.projet.database.Animals
import com.example.projet.database.Occupation
import com.example.projet.database.RecurrenceType
import com.example.projet.database.Species
import com.example.projet.database.getCurrentDay
import com.example.projet.database.getCurrentMonth
import com.example.projet.database.getCurrentYear
import com.example.projet.database.getDayNum
import com.example.projet.database.getTomorrow
import com.example.projet.ourWorkerManager.getDelay
import com.example.projet.ui.theme.PersonalisedText
import java.time.LocalTime
import coil.compose.rememberImagePainter


@Composable
fun AddScreenPortrait(navController: NavHostController) {
    Box(modifier = Modifier
        .padding(10.dp)
        .fillMaxWidth(),
        contentAlignment = Alignment.Center,
        ){
        Column {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(0.dp, 5.dp, 0.dp, 5.dp)
                    .clickable { navController.navigate("listOccupation") { popUpTo("add") } },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center, //
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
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
                    .padding(0.dp, 5.dp, 0.dp, 5.dp)
                    .clickable { navController.navigate("listSpecies") { popUpTo("add") } },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center, //
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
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
}

@Composable
fun ListSpecies(model: AnimalViewModel = viewModel()) {
    val species by model.species.collectAsState(initial = emptyList())
    var showForm by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    var editForm by remember { mutableStateOf(false) }
    var titre by remember { mutableStateOf("Détails de l'espèce") }
    var pickSpecies by remember { mutableStateOf<Species?>(null) }
    val listOccPickSpecies = remember { mutableStateListOf<Int>() }
    val listOccupationSpecies = model.occupationsSpecies.collectAsState(initial = emptyList()).value
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn {
            itemsIndexed(species) { _, spe ->
                Card(modifier = Modifier
                    .clickable {
                        pickSpecies = spe
                        showForm = true
                        editForm = false
                        listOccPickSpecies.clear()
                        listOccPickSpecies.addAll(
                            listOccupationSpecies
                                .filter { it.idSpecies == spe.idSpecies }
                                .map { it.idOccupation })
                    }
                    .padding(5.dp, 3.dp, 5.dp, 0.dp)
                ) {
                    Row (verticalAlignment = Alignment.CenterVertically){
                        Text(
                            text = spe.nom,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 10.dp),
                            style = PersonalisedText.getTextStyleTitle(),
                        )
                        IconButton(
                            onClick = {
                                model.suppSpecies(spe)
                            }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Supprimer l'activité",
                                tint = Color.Black
                            )
                        }
                    }
                    Row {
                        Text(
                            text =
                            (if (spe.description != "") {
                                spe.description
                            } else {
                                "(${PersonalisedText.getStringFromId(76)})"
                            }).toString(),
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 33.dp, bottom = 16.dp),
                            style = PersonalisedText.getTextStyle(),
                        )
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = {
                showForm = true
                pickSpecies = null
                listOccPickSpecies.clear()
                      },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            shape = CircleShape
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
                occ = listOccPickSpecies,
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
                occ = listOccPickSpecies,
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
fun IncomingOccupationScreen(model: AnimalViewModel = viewModel(), isAllActivity : Boolean  = PreferencesLoader.getAllActivities()) {
    val occupationForTodayAndTomorow = model.occupationOfTodayAndTomorrow(
        days = getCurrentDay(), month = getCurrentMonth(),
        tomorrow = getTomorrow(), year = getCurrentYear(),
        dayNum = getDayNum()
    ).collectAsState(initial = emptyList()).value
    val occupationAll = model.occupationOfAllAnimals.collectAsState(initial = emptyList()).value
    val allAnimals = model.animals.collectAsState(initial = emptyList()).value
    val allOccupation = model.occupations.collectAsState(initial = emptyList()).value
    val currentTime = LocalTime.now()
    val sortedAllOccupationAnimals =
        occupationForTodayAndTomorow.filter {
            getDelay(it) in 0..86400
        }.sortedWith(compareBy<AnimalDo> { occs ->
            val trieFuturPassee = LocalTime.of(occs.heure, occs.minute)
            if (trieFuturPassee.isBefore(currentTime)) 1 else 0
        }.thenBy { occs ->
            val trieOrdre = LocalTime.of(occs.heure, occs.minute)
            trieOrdre
        })

    val sortedAllAnimalDo =
        occupationAll.sortedWith(compareBy<AnimalDo> { occs ->
        val trieFuturPassee = LocalTime.of(occs.heure, occs.minute)
        if (trieFuturPassee.isBefore(currentTime)) 1 else 0
    }.thenBy { occs ->
        val trieOrdre = LocalTime.of(occs.heure, occs.minute)
        trieOrdre
    })

    val sortedAndMergedOccupationAnimals = mutableListOf<Pair<List<String>, AnimalDo>>()

    var currentGroup = mutableListOf<String>() // Liste temporaire pour les noms
    var currentRepresentative: AnimalDo? = null // Représentant actuel

    for (animalDo in sortedAllOccupationAnimals) {
        val animal = allAnimals.find { it.idAnimal == animalDo.idAnimal }
        if (currentRepresentative == null ||
            isSameGroup(currentRepresentative, animalDo)) {
            currentGroup.add(animal?.nom ?: "")
            if (currentRepresentative == null) currentRepresentative = animalDo
        } else {
            sortedAndMergedOccupationAnimals.add(Pair(currentGroup, currentRepresentative))
            currentGroup = mutableListOf(animal?.nom ?: "")
            currentRepresentative = animalDo
        }
    }

    // Ajouter le dernier groupe restant
    if (currentRepresentative != null) {
        sortedAndMergedOccupationAnimals.add(Pair(currentGroup, currentRepresentative))
    }
    LazyColumn{
        if(!isAllActivity){
            itemsIndexed(sortedAndMergedOccupationAnimals) { index, pair ->
                val listNom = pair.first
                val animalDo = pair.second
                val delay = getDelay(animalDo)
                Column {
                    val occupation = allOccupation.find { it.idOccupation == animalDo.idOccupation }
                    Card(
                        onClick = {},
                        modifier = Modifier.padding(top = 5.dp, bottom =  5.dp, start = 15.dp, end = 15.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (listNom.size == 1){
                                    Text(
                                        text = (occupation?.name?: "") + " " +
                                                PersonalisedText.getStringFromId(77) + " " +
                                                (listNom[0]),
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.padding(bottom = 10.dp, top = 5.dp),
                                    )
                                } else {
                                    Text(
                                        text = (occupation?.name?: "") + " " +
                                                PersonalisedText.getStringFromId(77) + " : " ,
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.padding(bottom = 10.dp, top = 5.dp),
                                    )
                                    listNom.forEach{
                                            nom ->
                                        Text(
                                            text = nom,
                                            style = MaterialTheme.typography.titleSmall,
                                            modifier = Modifier.padding(bottom = 4.dp, top = 2.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = animalDo.getStringToShow()+ " " +
                                            PersonalisedText.getStringFromId(78)+ " ${delay}s",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(bottom = 5.dp)
                                )
                            }
                        }
                    }
                    if (index < sortedAndMergedOccupationAnimals.size - 1) {
                        HorizontalDivider(
                            thickness = 1.dp,
                            modifier = Modifier.padding(40.dp, 0.dp, 40.dp, 0.dp,)
                        )
                    }
                }
            }
        } else {
            itemsIndexed(sortedAllAnimalDo) { index, animalDo ->
                val delay = getDelay(animalDo)
                Column {
                    val occupation = allOccupation.find { it.idOccupation == animalDo.idOccupation }
                    Card(
                        onClick = {},
                        modifier = Modifier.padding(top = 5.dp, bottom =  5.dp, start = 15.dp, end = 15.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val animal = allAnimals.find { it.idAnimal == animalDo.idAnimal }
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                        text = (occupation?.name?: "") + " " +
                                                PersonalisedText.getStringFromId(77) + " " +
                                                (animal?.nom ?: ""),
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.padding(bottom = 10.dp, top = 5.dp),)
                                Text(
                                    text = animalDo.getStringToShow()+ " " +
                                            PersonalisedText.getStringFromId(78)+ " ${delay}s",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(bottom = 5.dp)
                                )
                            }
                        }
                    }
                    if (index < sortedAllAnimalDo.size - 1) {
                        HorizontalDivider(
                            thickness = 1.dp,
                            modifier = Modifier.padding(40.dp, 0.dp, 40.dp, 0.dp,)
                        )
                    }
                }
            }
        }
    }
}

fun isSameGroup(animal1: AnimalDo, animal2: AnimalDo): Boolean {
    return animal1.idOccupation == animal2.idOccupation &&
    animal1.recurrenceType == animal2.recurrenceType &&
            animal1.heure == animal2.heure &&
            animal1.minute == animal2.minute &&
            (animal1.recurrenceType != RecurrenceType.WEEKLY || animal1.days == animal2.days)
}


@Composable
fun AnimalScreen(model: AnimalViewModel = viewModel(), context: Context) {
    var showForm by remember { mutableStateOf(false) }
    var editForm by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    var pickAnimal by remember { mutableStateOf<Animals?>(null) }
    val listOccPick = remember { mutableStateListOf<Int>() }
    var titre by remember { mutableStateOf(PersonalisedText.getStringFromId(27)) }
    val ani by model.animals.collectAsState(initial = emptyList())
    val occupationAnimalsList = model.occupationOfAllAnimals.collectAsState(initial = emptyList()).value
    val listSpecies = model.species.collectAsState(initial = emptyList()).value
    Box (modifier = Modifier.fillMaxSize()) {
        LazyColumn {
            itemsIndexed(ani) { _, anis ->
                Card(
                    modifier = Modifier
                        .clickable {
                            pickAnimal = anis
                            showForm = true
                            editForm = false
                            listOccPick.clear()
                            listOccPick.addAll(
                                occupationAnimalsList
                                    .filter { it.idAnimal == anis.idAnimal }
                                    .map { it.idOccupation })
                        }
                        .padding(5.dp, 3.dp, 5.dp, 0.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp), // Bords arrondis pour la carte
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically, // Centrer verticalement l'image et le texte
                        modifier = Modifier.padding(8.dp) // Ajout d'un padding global
                    ) {
                        val lienImage = anis.image
                        val imageModifier = Modifier
                            .size(80.dp) // Taille fixe de l'image
                            .clip(RoundedCornerShape(12.dp)) // Arrondir les bords de l'image
                            .background(Color.Gray.copy(alpha = 0.1f)) // Fond pour placeholder (optionnel)
                        if (lienImage != "null") {
                            Image(
                                painter = rememberAsyncImagePainter(lienImage),
                                contentDescription = "Image de l'animal",
                                modifier = imageModifier,
                                contentScale = ContentScale.Crop // Adapte l'image pour remplir son conteneur
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.outline_sound_detection_dog_barking_24),
                                contentDescription = "Image par défaut",
                                modifier = imageModifier,
                                contentScale = ContentScale.Crop
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp)) // Espace entre l'image et le texte

                        Column(
                            modifier = Modifier.weight(1f) // Laisse le texte occuper l'espace restant
                        ) {
                            Text(
                                text = anis.nom,
                                style = PersonalisedText.getTextStyleTitle()
                            )
                            Text(
                                text = listSpecies.find { it.idSpecies == anis.idSpecies }?.nom ?: "",
                                style = PersonalisedText.getTextStyleUnderText(),
                                color = Color.Gray
                            )
                        }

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
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add Species", tint = Color.White)
        }
        if(showForm && pickAnimal == null){
            FormAnimal(
                context = context,
                title = PersonalisedText.getStringFromId(22),
                labelText = PersonalisedText.getStringFromId(23),
                edit = true,
                modif = false,
                animal = pickAnimal,
                onDismissRequest = { showForm = false },
                occ = listOccPick,
                out = { showForm = false }
            )
        } else if(showForm){
            FormAnimal(
                context = context,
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
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
       CheckAjout(snackbarHostState = snackbarHostState)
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
            itemsIndexed(occ) { _, occs ->
                Card(
                    modifier = Modifier
                        .clickable {
                            pickOccupation = occs
                            showForm = true
                            editForm = false
                        }
                        .padding(5.dp, 3.dp, 5.dp, 0.dp)
                ) {
                    Row (verticalAlignment = Alignment.CenterVertically){
                        Text(
                            text = occs.name,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 10.dp),
                            style = PersonalisedText.getTextStyleTitle(),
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
                    Row {
                        Text(text =
                        (if (occs.description != "") {
                            occs.description
                        } else {
                            "(${PersonalisedText.getStringFromId(76)})"
                        }).toString(),
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 33.dp, bottom = 16.dp),
                        style = PersonalisedText.getTextStyle(),
                    ) }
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
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add Activity",
            )
        }
        if (showForm && pickOccupation == null) {
            FormOcc(
                title = PersonalisedText.getStringFromId(11),
                labelText = PersonalisedText.getStringFromId(25),
                descriptionText = PersonalisedText.getStringFromId(36),
                edit = true,
                modif = false,
                occupation = null,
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
                    titre = PersonalisedText.getStringFromId(67)},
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
            1 -> snackbarHostState.showSnackbar(PersonalisedText.getStringFromId(79))
            2 -> snackbarHostState.showSnackbar(PersonalisedText.getStringFromId(80))
            3 -> snackbarHostState.showSnackbar(PersonalisedText.getStringFromId(81))
            4 -> snackbarHostState.showSnackbar(PersonalisedText.getStringFromId(82))
        }
        err = 0
    }
}