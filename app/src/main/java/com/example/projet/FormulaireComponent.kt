package com.example.projet

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projet.database.AnimalDo
import com.example.projet.database.Animals
import com.example.projet.database.Days
import com.example.projet.database.Occupation
import com.example.projet.database.RecurrenceType
import com.example.projet.database.Species
import com.example.projet.database.SpeciesDo
import com.example.projet.database.getCurrentDay
import com.example.projet.database.getCurrentMonth
import com.example.projet.ui.theme.PersonalisedText
import java.time.LocalTime
import java.util.Calendar

@Composable
fun FormOcc(title: String,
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
                }
            }
        },
        dismissButton = {
            if (edit) {
                Button(onClick = onDismissRequest) {
                    Text(text = PersonalisedText.getStringFromId(14),
                        style = PersonalisedText.getTextStyle())
                }
            }
        },
        title = { Text(text = title,
            style = PersonalisedText.getTextStyleTitle(colorScheme)) },
        text = {
            LazyColumn {
                item {
                    if (!edit) {
                        Text(
                            text = PersonalisedText.getStringFromId(24) + " : $nom",
                            style = PersonalisedText.getTextStyleTitle(colorScheme)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = PersonalisedText.getStringFromId(29) + " : ${
                                description.ifBlank {
                                    PersonalisedText.getStringFromId(
                                        30
                                    )
                                }
                            }",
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
                            label = {
                                Text(
                                    text = labelText,
                                    style = PersonalisedText.getTextStyle()
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextField(
                            value = description,
                            onValueChange = { description = it },
                            label = {
                                Text(
                                    text = descriptionText,
                                    style = PersonalisedText.getTextStyle()
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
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
    occ : List<Int>,
    species: Species?,
    model: AnimalViewModel = viewModel(),
    onDismissRequest: () -> Unit,
    onEditClick: () -> Unit = {},
    out: () -> Unit
) {
    var nom by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val speciesOcc = remember { mutableStateListOf<Int>().apply { addAll(occ) } }
    val listOccupation = model.occupations.collectAsState(initial = emptyList()).value
    val listOccupationSpecies = model.occupationsSpecies.collectAsState(initial = emptyList()).value
    var formHoraire by remember { mutableStateOf(false) }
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
                            model.addSpecies(nom, description, speciesOcc)
                        }
                        out()
                    },
                    enabled = isFormValid
                ) {
                    Text(text = PersonalisedText.getStringFromId(31),
                        style = PersonalisedText.getTextStyle())
                }
            }
        },
        dismissButton = {
            if (edit) {
                Button(onClick = onDismissRequest) {
                    Text(text = PersonalisedText.getStringFromId(14),
                        style = PersonalisedText.getTextStyle())
                }
            }
        },
        title = { Text(text = title,
            style = PersonalisedText.getTextStyleTitle(colorScheme)) },
        text = {
            LazyColumn {
                item {
                    if (!edit) {
                        Text(
                            text = PersonalisedText.getStringFromId(24) + " : $nom",
                            style = PersonalisedText.getTextStyleTitle(colorScheme)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = PersonalisedText.getStringFromId(29) + " : ${
                                description.ifBlank {
                                    PersonalisedText.getStringFromId(
                                        30
                                    )
                                }
                            }",
                            style = PersonalisedText.getTextStyleTitle(colorScheme)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = PersonalisedText.getStringFromId(20) + " :",
                            style = PersonalisedText.getTextStyleTitle(colorScheme)
                        )
                        if (speciesOcc.isNotEmpty()){
                            speciesOcc.forEach { idOcc ->
                                Text(
                                    text = "${listOccupation.find { it.idOccupation == idOcc }?.name} à " +
                                            "${listOccupationSpecies.find {it.idSpecies == species!!.idSpecies && it.idOccupation == idOcc }?.heure}h" +
                                            "${
                                                listOccupationSpecies.find {it.idSpecies == species!!.idSpecies && it.idOccupation == idOcc }?.minute?.toString()
                                                    ?.padStart(2, '0')
                                            }",
                                    style = PersonalisedText.getTextStyleTitle(colorScheme)
                                )
                            }
                        } else {
                            Text(
                                text = PersonalisedText.getStringFromId(41),
                                style = PersonalisedText.getTextStyleTitle(colorScheme)
                            )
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
                            if (!speciesOcc.isEmpty()) {
                                Button(onClick = { formHoraire = true }) {
                                    Text(
                                        text = PersonalisedText.getStringFromId(42),
                                        style = PersonalisedText.getTextStyle()
                                    )
                                }
                            }
                        }
                    } else {
                        TextField(
                            value = nom,
                            onValueChange = { nom = it },
                            label = {
                                Text(
                                    text = labelText,
                                    style = PersonalisedText.getTextStyle()
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextField(
                            value = description,
                            onValueChange = { description = it },
                            label = {
                                Text(
                                    text = descriptionText,
                                    style = PersonalisedText.getTextStyle()
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        var rollOcc by remember { mutableStateOf(false) }
                        Box {
                            Button(onClick = { rollOcc = !rollOcc }) {
                                Text(
                                    text = PersonalisedText.getStringFromId(21) + "(${speciesOcc.size})",
                                    style = PersonalisedText.getTextStyle()
                                )
                            }
                            DropdownMenu(
                                expanded = rollOcc,
                                onDismissRequest = { rollOcc = false }
                            ) {
                                listOccupation.forEach { occupation ->
                                    val isSelected =
                                        occupation.idOccupation in speciesOcc
                                    DropdownMenuItem(
                                        text = {
                                            Row {
                                                Checkbox(
                                                    checked = isSelected,
                                                    onCheckedChange = null
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    occupation.name,
                                                    style = PersonalisedText.getTextStyle()
                                                )
                                            }
                                        },
                                        onClick = {
                                            if (isSelected) {
                                                speciesOcc.remove(occupation.idOccupation)
                                                if (species != null) model.suppSpeciesDo(
                                                    species.idSpecies,
                                                    occupation.idOccupation
                                                )
                                            } else {
                                                speciesOcc.add(occupation.idOccupation)
                                                if (species != null) model.addSpeciesDo(
                                                    species.idSpecies,
                                                    occupation.idOccupation
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    )
    if(formHoraire){
        ModifHoraireSpecies(id = species!!.idSpecies,
            model = model,
            onDismissRequest = { formHoraire = false })
    }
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
    val idEsp = remember { mutableIntStateOf(0) }
    var valDefault by remember { mutableStateOf(false) }
    val listOcc = remember { mutableStateListOf<Int>().apply { addAll(occ) } }
    LaunchedEffect(Unit) {
        if (modif) {
            nom = animal!!.nom
            idEsp.intValue = animal.idSpecies
        }
    }
    val listSpeciesDo = model.occupationsSpecies.collectAsState(initial = emptyList()).value
    if(listOcc.isEmpty() && !valDefault){
        listOcc.addAll(listSpeciesDo.filter { it.idSpecies == idEsp.intValue }.map { it.idOccupation })
        valDefault = true}
    val listSpecies = model.species.collectAsState(initial = emptyList()).value
    val listOccupation = model.occupations.collectAsState(initial = emptyList()).value
    val listOccupationAnimal = model.occupationOfAllAnimals.collectAsState(initial = emptyList()).value
    val isFormValid = nom.isNotBlank() && idEsp.intValue != 0
    var formHoraire by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            if (edit) {
                Button(
                    onClick = {
                        if(modif){
                            val aniModif = animal!!.copy(nom = nom, idSpecies = idEsp.intValue)
                            model.modifAnimal(aniModif)
                            out()
                        } else {
                            model.addAnimal(nom, idEsp.intValue, listOcc)
                            out()
                        }
                    },
                    enabled = isFormValid
                ) {
                    Text(text = PersonalisedText.getStringFromId(15),
                        style = PersonalisedText.getTextStyle())
                }
            }
        },
        dismissButton = {
            if (edit) {
                Button(onClick = onDismissRequest) {
                    Text(text = PersonalisedText.getStringFromId(14),
                        style = PersonalisedText.getTextStyle())
                }
            }
        },
        title = { Text(text = title, style = PersonalisedText.getTextStyle()) },
        text = {
            LazyColumn {
                item {
                    if (!edit) {
                        Text(
                            text = PersonalisedText.getStringFromId(24) + " : $nom",
                            style = PersonalisedText.getTextStyleTitle(colorScheme)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = PersonalisedText.getStringFromId(17) + " : ${listSpecies.find { it.idSpecies == idEsp.intValue }?.nom}",
                            style = PersonalisedText.getTextStyleTitle(colorScheme)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = PersonalisedText.getStringFromId(20) + " :",
                            style = PersonalisedText.getTextStyleTitle(colorScheme)
                        )
                        if(listOcc.isNotEmpty()){
                            listOcc.forEach { idOcc ->
                                Text(
                                    text = "${listOccupation.find { it.idOccupation == idOcc }?.name} à " +
                                            "${listOccupationAnimal.find { it.idAnimal == animal!!.idAnimal && it.idOccupation == idOcc }?.heure}h" +
                                            listOccupationAnimal.find { it.idAnimal == animal!!.idAnimal && it.idOccupation == idOcc }?.minute.toString()
                                                .padStart(2, '0'),
                                    style = PersonalisedText.getTextStyleTitle(colorScheme)
                                )
                            }
                        } else {
                            Text(
                                text = PersonalisedText.getStringFromId(41),
                                style = PersonalisedText.getTextStyleTitle(colorScheme)
                            )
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
                            if (!listOcc.isEmpty()) {
                                Button(onClick = { formHoraire = true }) {
                                    Text(
                                        text = "Modifier horaire d'activité",
                                        style = PersonalisedText.getTextStyle()
                                    )
                                }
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
                        Text(
                            text = PersonalisedText.getStringFromId(19),
                            style = PersonalisedText.getTextStyle()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        var rollSpe by remember { mutableStateOf(false) }
                        Box {
                            Button(onClick = { rollSpe = !rollSpe }) {
                                Text(
                                    text = listSpecies.find { it.idSpecies == idEsp.intValue }?.nom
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
                                        text = {
                                            Text(
                                                text = species.nom,
                                                style = PersonalisedText.getTextStyle()
                                            )
                                        },
                                        onClick = {
                                            idEsp.intValue = species.idSpecies
                                            rollSpe = false
                                            if (!modif) {
                                                listOcc.clear()
                                                valDefault = false
                                            }
                                        }
                                    )
                                }
                            }
                        }
                        Text(
                            text = PersonalisedText.getStringFromId(20),
                            style = PersonalisedText.getTextStyle()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        var rollOcc by remember { mutableStateOf(false) }
                        Box {
                            Button(onClick = { rollOcc = !rollOcc }) {
                                Text(
                                    text = PersonalisedText.getStringFromId(21) + "(${listOcc.size})",
                                    style = PersonalisedText.getTextStyle()
                                )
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
                                                Text(
                                                    occupation.name,
                                                    style = PersonalisedText.getTextStyle()
                                                )
                                            }
                                        },
                                        onClick = {
                                            if (isSelected) {
                                                listOcc.remove(occupation.idOccupation)
                                                if (animal != null) model.suppAnimalDo(
                                                    animal.idAnimal,
                                                    occupation.idOccupation
                                                )
                                            } else {
                                                listOcc.add(occupation.idOccupation)
                                                if (animal != null) model.addAnimalDo(
                                                    animal.idAnimal,
                                                    occupation.idOccupation
                                                )
                                            }
                                        }
                                    )
                                }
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
            onDismissRequest = { formHoraire = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModifHoraireAnimal(
    id: Int,
    model: AnimalViewModel = viewModel(),
    onDismissRequest: () -> Unit,
){
    model.getAnimalDo(id)
    val occupationAnimal = model.occupationOfAnAnimal.collectAsState(initial = emptyList()).value
    val listAllOccupation = model.occupations.collectAsState(initial = emptyList()).value
    var choixHoraire by remember { mutableStateOf(false) }
    var heure by remember { mutableIntStateOf(0) }
    var minute by remember { mutableIntStateOf(0) }
    var recType by remember { mutableStateOf(RecurrenceType.DAILY) }
    var days by remember { mutableStateOf(Days.NULL) }
    var month by remember { mutableStateOf(-1) }
    val now = LocalTime.now()
    val hNow = now.hour
    val mNow = now.minute

    var pickAnimalDo by remember { mutableStateOf<AnimalDo?>(null) }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {},
        dismissButton = {
            Button(onClick = onDismissRequest) {
                Text(text = PersonalisedText.getStringFromId(49),
                    style = PersonalisedText.getTextStyle())
            }
        },
        title = { Text(text = PersonalisedText.getStringFromId(33) /*TODO ajouter le nom de l'animal en plus*/,
            style = PersonalisedText.getTextStyle()) },
        text = {
            LazyColumn(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(occupationAnimal) { _, animalDo ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xfffaf0e6)),
                        modifier = Modifier.clickable {
                            choixHoraire = true
                            pickAnimalDo = animalDo
                            recType =  pickAnimalDo!!.recurrenceType
                            heure = pickAnimalDo!!.heure
                            minute = pickAnimalDo!!.minute
                            days =  if(recType == RecurrenceType.UNIQUE ) getCurrentDay() else pickAnimalDo!!.days
                            month =  if(recType == RecurrenceType.UNIQUE ) getCurrentMonth() else pickAnimalDo!!.monthNum
                        }.height(40.dp)
                    ){
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${listAllOccupation.find { it.idOccupation == animalDo.idOccupation }?.name} à " +
                                        "${animalDo.heure}h" +
                                        animalDo.minute.toString().padStart(2, '0'),
                                style = PersonalisedText.getTextStyleUnderText(colorScheme)
                            )
                        }
                    }
                }
            }

        }
    )
    if(choixHoraire){
        AlertDialog(
            onDismissRequest = { choixHoraire = false },
            confirmButton = {
                Button(onClick = {
                    choixHoraire = false
                    model.modifAnimalDo(pickAnimalDo!!.idAnimal, pickAnimalDo!!.idOccupation, heure, minute, recType, days = days, month = month)
                }) {
                    Text(PersonalisedText.getStringFromId(48))
                }
            },
            dismissButton = {
                Button(onClick = { choixHoraire = false }) {
                    Text(PersonalisedText.getStringFromId(46))
                }
            },
            title = { Text(PersonalisedText.getStringFromId(47)) },
            text = {
                var hStart = 0
                var mStart = 0
                if(recType == RecurrenceType.UNIQUE){
                    hStart = hNow
                    mStart = mNow
                    heure = hNow
                    minute = mNow
                }
                LazyColumn  {
                    item {
                        Text(PersonalisedText.getStringFromId(43)+" :")
                        Spacer(modifier = Modifier.width(8.dp))
                        NumberPicker(
                            value = heure,
                            onValueChange = { heure = it },
                            range = hStart..23
                        )
                    }
                    item {
                        Text(PersonalisedText.getStringFromId(44)+ " :")
                        Spacer(modifier = Modifier.width(8.dp))
                        NumberPicker(
                            value = minute,
                            onValueChange = { minute = it },
                            range = mStart..59
                        )
                    }
                    item{
                        HorizontalDivider(modifier =  Modifier.padding(5.dp))
                        var expanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            TextField(
                                value = PreferencesLoader.getActualLangString(),
                                onValueChange = { },
                                label = {
                                    Text(text = recType.name,
                                        style = PersonalisedText.getTextStyle())
                                    pickAnimalDo?.recurrenceType?.let {

                                    }
                                },
                                readOnly = true,
                                modifier = Modifier.fillMaxSize().menuAnchor(MenuAnchorType.PrimaryEditable, true),
                                leadingIcon = {Icon(Icons.Filled.Event,contentDescription = null)},
                                textStyle = PersonalisedText.getTextStyleUnderText(colorScheme),

                                )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },

                                ) {
                                RecurrenceType.entries.forEach { rec ->
                                    DropdownMenuItem(
                                        leadingIcon = {Icon(Icons.Filled.BakeryDining, contentDescription = null)},
                                        text = {
                                            Text(text = rec.name,
                                                style = PersonalisedText.getTextStyle(),
                                                color = colorScheme.tertiary) },
                                        onClick = {
                                            recType = rec
                                            expanded = !expanded

                                        })
                                }
                            }
                        }
                    }
                    item{
                        if(recType == RecurrenceType.UNIQUE){
                            //TODO CLEAN HERE
                            var selectedDate by remember { mutableStateOf("") }
                            val context = LocalContext.current

                            // To open the dialog
                            var showDialog by remember { mutableStateOf(false) }

                            if (showDialog) {
                                // Show a native DatePickerDialog
                                val calendar = Calendar.getInstance()
                                DatePickerDialog(
                                    context,
                                    { _, year, month, dayOfMonth ->
                                        selectedDate = "$dayOfMonth/${month + 1}/$year"
                                        showDialog = false // Close the dialog after selection
                                    },
                                    calendar.get(Calendar.YEAR),
                                    calendar.get(Calendar.MONTH),
                                    calendar.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(text = "Selected Date: $selectedDate", style = MaterialTheme.typography.bodyLarge)

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(onClick = { showDialog = true }) {
                                    Text("Select Date")
                                }
                            }
                        } else if(recType == RecurrenceType.WEEKLY) {
                            Column {
                                Text(PersonalisedText.getStringFromId(45))
                                Days.values().filter { it != Days.NULL }.forEach { day ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(8.dp)
                                    ) {
                                        RadioButton(
                                            selected = (days == day),
                                            onClick = { days = day }
                                        )
                                        Text(
                                            text = day.value,
                                            modifier = Modifier.padding(start = 8.dp),
                                            style = PersonalisedText.getTextStyle()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun ModifHoraireSpecies(
    id: Int,
    model: AnimalViewModel = viewModel(),
    onDismissRequest: () -> Unit
){
    model.getSpeciesDo(id)
    val occupationSpecies = model.occupationOfASpecies.collectAsState(initial = emptyList()).value
    val listAllOccupation = model.occupations.collectAsState(initial = emptyList()).value
    var choixHoraire by remember { mutableStateOf(false) }
    var heure by remember { mutableIntStateOf(0) }
    var minute by remember { mutableIntStateOf(0) }
    var pickSpeciesDo by remember { mutableStateOf<SpeciesDo?>(null) }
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
                itemsIndexed(occupationSpecies) { _, speciesDo ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xfffaf0e6)),
                        modifier = Modifier.clickable {
                            choixHoraire = true
                            pickSpeciesDo = speciesDo
                            heure = pickSpeciesDo!!.heure
                            minute = pickSpeciesDo!!.minute
                        }.height(40.dp)
                    ){
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${listAllOccupation.find { it.idOccupation == speciesDo.idOccupation }?.name} à " +
                                        "${speciesDo.heure}h" +
                                        speciesDo.minute.toString().padStart(2, '0'),
                                style = PersonalisedText.getTextStyleUnderText(colorScheme)
                            )
                        }
                    }
                }
            }

        }
    )
    if(choixHoraire){
        AlertDialog(
            onDismissRequest = { choixHoraire = false },
            confirmButton = {
                Button(onClick = {
                    choixHoraire = false
                    model.modifSpeciesDo(pickSpeciesDo!!.idSpecies, pickSpeciesDo!!.idOccupation, heure, minute)
                }) {
                    Text(PersonalisedText.getStringFromId(48))
                }
            },
            dismissButton = {
                Button(onClick = { choixHoraire = false }) {
                    Text(PersonalisedText.getStringFromId(46))
                }
            },
            title = { Text(PersonalisedText.getStringFromId(47)) },
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(PersonalisedText.getStringFromId(43) + " :")
                        Spacer(modifier = Modifier.width(8.dp))
                        NumberPicker(
                            value = heure,
                            onValueChange = { heure = it },
                            range = 0..23
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(PersonalisedText.getStringFromId(44) + " : ")
                        Spacer(modifier = Modifier.width(8.dp))
                        NumberPicker(
                            value = minute,
                            onValueChange = { minute = it },
                            range = 0..55,
                            step = 5
                        )
                    }
                }
            }
        )
    }
}

@Composable
fun NumberPicker(value: Int, onValueChange: (Int) -> Unit, range: IntRange, step: Int = 1) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = {
            val newVal = if (value - step < range.first) range.last else value - step
            onValueChange(newVal)
        }) {
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "plus")
        }
        Text(
            text = value.toString(),
            modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.bodyLarge
        )
        IconButton(onClick = {
            val newVal = if (value + step > range.last) range.first else value + step
            onValueChange(newVal) }) {
            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "moins")
        }
    }
}