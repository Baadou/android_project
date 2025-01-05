package com.example.projet

import android.app.DatePickerDialog
import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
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
import com.example.projet.ui.theme.PersonalisedText
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormOcc(
    title: String,
    labelText: String,
    descriptionText: String,
    edit: Boolean,
    modif: Boolean,
    occupation: Occupation?,
    model: AnimalViewModel = viewModel(),
    onDismissRequest: () -> Unit,
    onEditClick: () -> Unit = {},
    out: () -> Unit
) {
    var nom by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var heure by remember { mutableStateOf(0) }
    var minute by remember { mutableStateOf(0) }
    var days by remember { mutableStateOf(Days.NULL) }
    var recurrenceType by remember { mutableStateOf(RecurrenceType.UNKNOWN) }
    val isFormValid = nom.isNotBlank()
    LaunchedEffect(Unit) {
        if (modif) {
            nom = occupation?.name ?: ""
            description = occupation?.description ?: ""
            heure = occupation?.heure ?: -1
            minute = occupation?.minute ?: -1
            days = occupation?.days ?: Days.NULL
            recurrenceType = occupation?.recurrenceType ?: RecurrenceType.UNKNOWN
        }
    }

    val currentTime = Calendar.getInstance()
    val timePickerState = rememberTimePickerState(
        initialHour = currentTime.get(Calendar.HOUR_OF_DAY),
        initialMinute = currentTime.get(Calendar.MINUTE),
        is24Hour = true,
    )

    val listSpeciesOfOccupation = model.occupationsSpecies.collectAsState(initial = emptyList()).value.
    filter {
        it.idOccupation == (occupation?.idOccupation ?: -1)
    }
    val listSpecies = model.species.collectAsState(initial = emptyList()).value
    val listToAdd = remember { mutableStateListOf<Int>()}
    val listToRemove = remember { mutableStateListOf<Int>()}
    val listIdOccInBD = remember { mutableStateListOf<Int>() }
    var isRecTypeSelected by remember { mutableStateOf(false) }
    var choixType by remember { mutableStateOf(false) }
    var doModifCascadeSpecies by remember { mutableStateOf(false) }
    var doModifCascadeAnimal by remember { mutableStateOf(false) }


    listSpeciesOfOccupation.forEach{
        occ ->
        if(!listIdOccInBD.contains(occ.idSpecies)){
            listIdOccInBD.add(occ.idSpecies)
        }
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            if (edit) {
                Button(
                    enabled = (isRecTypeSelected && isFormValid) || edit,
                    onClick = {
                        val selHour = timePickerState.hour
                        val selMinute = timePickerState.minute
                        heure = selHour
                        minute = selMinute
                        if (modif) {
                            val occModif =
                                occupation!!.copy(
                                    name = nom, description = description,
                                    heure = heure, minute = minute,
                                    recurrenceType = recurrenceType, days = days)
                            model.modifOccupation(occModif, doModifCascadeSpecies, doModifCascadeAnimal)
                            listToRemove.forEach { id ->
                                model.suppSpeciesDo(
                                    id,
                                    occupation.idOccupation
                                )
                            }
                            listToAdd.forEach { id ->
                                model.addSpeciesDo(
                                    id, occupation.idOccupation,
                                    heure, minute, recurrenceType, days,
                                    doModifCascadeAnimal
                                )

                            }
                        } else {
                            model.addOccupationAndSpeciesDo(
                                nom, description, listToAdd,
                                heure, minute,
                                recurrenceType, days,
                                doModifCascadeAnimal
                            )
                        }
                        out()
                    }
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
            style = PersonalisedText.getTextStyleTitle()
        ) },
        text = {
            LazyColumn(modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
                contentPadding = PaddingValues(20.dp),
                ) {
                if(!edit){
                    item {
                        Text(
                            text = PersonalisedText.getStringFromId(24) + " : $nom",
                            style = PersonalisedText.getTextStyleTitle()
                        )
                    }
                    item {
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
                    }
                    if(modif) {
                        item {
                            Text("What species does this : ")
                            if (listSpeciesOfOccupation.isNotEmpty()) {
                                listSpeciesOfOccupation.forEach { occ ->
                                    val nomSpecies =
                                        listSpecies.find { it.idSpecies == occ.idSpecies }?.nom
                                    Text(
                                        text = nomSpecies + " " + occ.getStringToShow(),
                                        style = PersonalisedText.getTextStyleTitle()
                                    )

                                }
                            } else {
                                //TODO CAHNGE TEXT
                                Text(
                                    text = PersonalisedText.getStringFromId(41),
                                    style = PersonalisedText.getTextStyleTitle()
                                )
                            }

                        }
                    }
                    item {
                        IconButton(onClick = onEditClick) {
                            Icon(Icons.Default.Edit, contentDescription = "Modifier")
                        }
                    }
                }else {
                    item {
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
                    item{
                        var rollSpecies by remember { mutableStateOf(false) }
                        Box {
                            //TODO CHANGE TEXTE
                            Button(onClick = { rollSpecies = !rollSpecies }) {
                                Text(
                                    text = "espece (${listSpeciesOfOccupation.size} + ${listToAdd.size} + ${listIdOccInBD.size})",
                                    style = PersonalisedText.getTextStyle()
                                )
                            }
                            DropdownMenu(
                                expanded = rollSpecies,
                                onDismissRequest = { rollSpecies = false }
                            ) {
                                listSpecies.forEach { species ->
                                    val isSelected =
                                        (listIdOccInBD.contains(species.idSpecies)
                                                || listToAdd.contains(species.idSpecies))
                                                && !listToRemove.contains(species.idSpecies)
                                    DropdownMenuItem(
                                        text = {
                                            Row {
                                                Checkbox(
                                                    checked = isSelected,
                                                    onCheckedChange = null
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    species.nom,
                                                    style = PersonalisedText.getTextStyle()
                                                )
                                            }
                                        },
                                        onClick = {
                                            if (isSelected) {
                                                listToAdd.remove(species.idSpecies)
                                                if(!listToRemove.contains(species.idSpecies))
                                                    listToRemove.add(species.idSpecies)
                                            } else {
                                                listToRemove.remove(species.idSpecies)
                                                if(!listToAdd.contains(species.idSpecies))
                                                listToAdd.add(species.idSpecies)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                    item{
                        Button(onClick = { choixType = !choixType }, enabled = isFormValid) {
                            Text(
                                //TODO TEXT ICI
                                text = "HORAIRE",
                                style = PersonalisedText.getTextStyle()
                            )
                        }
                    }
                    if(modif)
                    item {
                        //TODO TEXT ICI
                        Text("DO CASCADE SPECIES")
                        Checkbox(
                            checked = doModifCascadeSpecies,
                            onCheckedChange = { isChecked ->
                                // Update the individual child state
                                doModifCascadeSpecies = isChecked
                            }
                        )
                    }
                    item {
                        //TODO TEXT ICI
                        Text("DO CASCADE AnimalDO")
                        Checkbox(
                            checked = doModifCascadeAnimal,
                            onCheckedChange = { isChecked ->
                                // Update the individual child state
                                doModifCascadeAnimal = isChecked
                            }
                        )
                    }
                    item {
                        if(choixType){
                            isRecTypeSelected = true
                            var expanded by remember { mutableStateOf(false) }
                            AlertDialog(
                                confirmButton = {
                                    Button(
                                        onClick = {
                                            choixType = false
                                        },
                                        enabled = isFormValid
                                    ) {
                                        Text(text = PersonalisedText.getStringFromId(31),
                                            style = PersonalisedText.getTextStyle())
                                    }

                                },
                                onDismissRequest =
                                { onDismissRequest()
                                    choixType = false},
                                dismissButton = {
                                    Button(onClick = { onDismissRequest()
                                        choixType = false}) {
                                        //TODO TEXT ICI
                                        Text(text = "FF",
                                            style = PersonalisedText.getTextStyle())
                                    }
                                },
                                title = { Text(text = "CHOISIRE PERIOD", //TODO TEXT ICI
                                    style = PersonalisedText.getTextStyleTitle()
                                ) },
                                text = {
                                    LazyColumn  {
                                        item{
                                            ExposedDropdownMenuBox(
                                                expanded = expanded,
                                                onExpandedChange = { expanded = !expanded }
                                            ) {
                                                TextField(
                                                    value = recurrenceType.name,
                                                    onValueChange = { },
                                                    label = {
                                                        //TODO TEXT ICI
                                                        Text(text = PersonalisedText.getStringFromId(66),
                                                            style = PersonalisedText.getTextStyle())
                                                    },
                                                    readOnly = true,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .menuAnchor(
                                                            MenuAnchorType.PrimaryEditable,
                                                            true
                                                        ),
                                                    leadingIcon = {Icon(Icons.Filled.Event,contentDescription = null)},
                                                    textStyle = PersonalisedText.getTextStyleUnderText(),
                                                    )
                                                ExposedDropdownMenu(
                                                    expanded = expanded,
                                                    onDismissRequest = { expanded = false },) {
                                                    RecurrenceType.entries.forEach { rec ->
                                                        if(rec != RecurrenceType.UNKNOWN && rec != RecurrenceType.UNIQUE) {
                                                            DropdownMenuItem(
                                                                leadingIcon = {},
                                                                text = {
                                                                    Text(
                                                                        text = rec.name,
                                                                        style = PersonalisedText.getTextStyle(),
                                                                        )
                                                                },
                                                                onClick = {
                                                                    recurrenceType = rec
                                                                    expanded = !expanded
                                                                })
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        when (recurrenceType){
                                            RecurrenceType.UNIQUE -> {}
                                            RecurrenceType.WEEKLY, RecurrenceType.DAILY -> {
                                                item {
                                                    Column {
                                                        TimeInput(
                                                            state = timePickerState,
                                                        )
                                                    }

                                                }

                                                when (recurrenceType){
                                                    RecurrenceType.UNIQUE -> {}
                                                    RecurrenceType.DAILY -> {}
                                                    RecurrenceType.WEEKLY -> {
                                                        item {
                                                            Column {
                                                                Text(PersonalisedText.getStringFromId(45))
                                                                Days.entries.filter { it != Days.NULL }.forEach { day ->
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
                                                    RecurrenceType.UNKNOWN -> {}
                                                }
                                            }
                                            RecurrenceType.UNKNOWN -> {}
                                        }
                                    }
                                }
                            )
                        }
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
    var doModifCascadeAnimal by remember { mutableStateOf(true) }
    val listToAdd = remember { mutableStateListOf<Int>()}
    val listToRemove = remember { mutableStateListOf<Int>()}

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
                            //TODO Cascade
                            val speModif = species!!.copy(nom = nom, description = description)
                            model.modifSpecies(speModif)
                            listToAdd.forEach{
                                id -> model.suppSpeciesDo(species.idSpecies, id)
                            }
                            listToAdd.forEach{
                                    id -> model.addSpeciesDo(species.idSpecies, id, doModifCascadeAnimal)
                            }
                        } else {
                            model.addSpecies(nom, description, speciesOcc, cascadeAnimals = doModifCascadeAnimal)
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
            style = PersonalisedText.getTextStyleTitle()
        ) },
        text = {
            LazyColumn {
                item {
                    if (!edit) {
                        Text(
                            text = PersonalisedText.getStringFromId(24) + " : $nom",
                            style = PersonalisedText.getTextStyleTitle()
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
                            style = PersonalisedText.getTextStyleTitle()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = PersonalisedText.getStringFromId(20) + " :",
                            style = PersonalisedText.getTextStyleTitle()
                        )
                        if (speciesOcc.isNotEmpty()){
                            speciesOcc.forEach { idOcc ->
                                val occupationName = listOccupation.find { it.idOccupation == idOcc }?.name
                                val speciesDo = listOccupationSpecies.find {it.idSpecies == species!!.idSpecies && it.idOccupation == idOcc }
                                if (speciesDo != null) {
                                    Text(
                                        text = occupationName + " " + speciesDo.getStringToShow(),
                                        style = PersonalisedText.getTextStyleTitle()
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = PersonalisedText.getStringFromId(41),
                                style = PersonalisedText.getTextStyleTitle()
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
                                    val isSelected =(
                                        speciesOcc.contains(occupation.idOccupation ) ||
                                                listToAdd.contains(occupation.idOccupation) )
                                            && !listToRemove.contains(occupation.idOccupation)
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
                                                listToAdd.remove(occupation.idOccupation)
                                                if(!listToRemove.contains(occupation.idOccupation))
                                                    listToRemove.add(occupation.idOccupation)
                                            } else {
                                                listToRemove.remove(occupation.idOccupation)
                                                if(!listToAdd.contains(occupation.idOccupation))
                                                    listToAdd.add(occupation.idOccupation)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                        Text("DO CASCADE AnimalDO")
                        Checkbox(
                            checked = doModifCascadeAnimal,
                            onCheckedChange = { isChecked ->
                                // Update the individual child state
                                doModifCascadeAnimal = isChecked
                            }
                        )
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

@OptIn(DelicateCoroutinesApi::class)
@Composable
fun FormAnimal(
    context: Context,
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
                        } else {
                            GlobalScope.launch {
                                model.addAnimal(nom, idEsp.intValue, listOcc)
                            }
                        }
                        out()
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
                            style = PersonalisedText.getTextStyleTitle()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = PersonalisedText.getStringFromId(17) + " : ${listSpecies.find { it.idSpecies == idEsp.intValue }?.nom}",
                            style = PersonalisedText.getTextStyleTitle()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = PersonalisedText.getStringFromId(20) + " :",
                            style = PersonalisedText.getTextStyleTitle()
                        )
                        if(listOcc.isNotEmpty()){
                            listOcc.forEach { idOcc ->
                                val name = listOccupation.find { it.idOccupation == idOcc }?.name
                               val occ = listOccupationAnimal.find { it.idAnimal == animal!!.idAnimal && it.idOccupation == idOcc }
                                if (occ != null) {
                                    Text(
                                        text = name +" " + occ.getStringToShow(),
                                        style = PersonalisedText.getTextStyleTitle()
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = PersonalisedText.getStringFromId(41),
                                style = PersonalisedText.getTextStyleTitle()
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
                                                GlobalScope.launch {
                                                    if (animal != null) model.addAnimalDo(
                                                        animal.idAnimal,
                                                        occupation.idOccupation,
                                                    )
                                                }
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
        ModifHoraireAnimal(
            context = context,
            id = animal!!.idAnimal,
            model = model,
            onDismissRequest = {
                formHoraire = false
                out()
                },)
    }
}

@Composable
fun ShowDialogOccupationList(
    onDismissRequest: () -> Unit,
    isAnimalDo: Boolean,
    occupationAnimal: List<AnimalDo> = emptyList(),
    occupationSpecies: List<SpeciesDo> = emptyList(),
    listAllOccupation: List<Occupation> = emptyList(),
    choixHoraire: (Boolean) -> Unit,
    setIds: (Int, Int) -> Unit
){
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {},
        dismissButton = {
            Button(onClick = onDismissRequest) {
                Text(text = PersonalisedText.getStringFromId(49),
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
                if(isAnimalDo){
                    itemsIndexed(occupationAnimal) { _, animalDo ->
                        Card(modifier = Modifier
                                .clickable {
                                    choixHoraire(true)
                                    setIds(animalDo.idAnimal, animalDo.idOccupation)
                                }
                                .height(40.dp)
                        ){
                            val nomOccupation = listAllOccupation.find { it.idOccupation == animalDo.idOccupation }?.name
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$nomOccupation " +
                                            animalDo.getStringToShow() ,
                                    style = PersonalisedText.getTextStyleUnderText()
                                )
                            }
                        }
                    }
                }else {
                    itemsIndexed(occupationSpecies) { _, speciesDo ->
                        Card(modifier = Modifier
                                .clickable {
                                    choixHoraire(true)
                                    setIds(speciesDo.idSpecies, speciesDo.idOccupation)
                                }
                                .height(40.dp)
                        ){
                            val nameOcc = listAllOccupation.find { it.idOccupation == speciesDo.idOccupation }?.name
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$nameOcc " +
                                            speciesDo.getStringToShow(),
                                    style = PersonalisedText.getTextStyleUnderText()
                                )
                            }
                        }
                    }
                }
            }

        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, DelicateCoroutinesApi::class)
@Composable
fun ShowDialogModifyOccupation(
    onDismissRequest: () -> Unit,
    context: Context = LocalContext.current,
    model: AnimalViewModel,
    id: Int = -1,
    idOccupation: Int = -1,
    isAnimalDo: Boolean,
    occupationAnimal: List<AnimalDo> = emptyList(),
    occupationSpecies: List<SpeciesDo> = emptyList(),
    ){

    var heure by remember { mutableIntStateOf(0) }
    var minute by remember { mutableIntStateOf(0) }
    var recurrenceType by remember { mutableStateOf(RecurrenceType.UNKNOWN) }
    var days by remember { mutableStateOf(Days.NULL) }
    var month by remember { mutableStateOf(-1) }
    var yearNum by remember { mutableStateOf(1998) }
    var dayNum by remember { mutableStateOf(2) }

    var expanded by remember { mutableStateOf(false) }
    var isfirstTime by remember { mutableStateOf(false) }
    var isUnique by remember { mutableStateOf(false) }
    var isDateSelected by remember { mutableStateOf(false) }

    var doModifCascadeAnimal by remember { mutableStateOf(false) }

    val animalDoPicked = occupationAnimal.find { it.idOccupation == idOccupation && it.idAnimal == id } ?:
    AnimalDo(idAnimal = id, idOccupation = idOccupation,
        heure = heure  , recurrenceType = recurrenceType,
        days = days, monthNum = month, minute = minute,
        dayNum = dayNum, yearNum = yearNum)

    val speciesDoPicked = occupationSpecies.find { it.idOccupation == idOccupation && it.idSpecies == id } ?:
    SpeciesDo(idSpecies = id, idOccupation = idOccupation,
        heure = heure  , recurrenceType = recurrenceType,
        days = days, monthNum = month, minute = minute)

    val currentTime = Calendar.getInstance()
    val timePickerState = rememberTimePickerState(
        initialHour = currentTime.get(Calendar.HOUR_OF_DAY),
        initialMinute = currentTime.get(Calendar.MINUTE),
        is24Hour = true,
    )

    if(!isfirstTime) {
        if(isAnimalDo){
            heure = animalDoPicked.heure
            minute = animalDoPicked.minute
            recurrenceType = animalDoPicked.recurrenceType
        } else {
            heure = speciesDoPicked.heure
            minute = speciesDoPicked.minute
            recurrenceType = speciesDoPicked.recurrenceType
            if (speciesDoPicked.days != Days.NULL
                && speciesDoPicked.recurrenceType == RecurrenceType.WEEKLY){
                days = speciesDoPicked.days!!
            }
        }
        when (animalDoPicked.recurrenceType) {
            RecurrenceType.UNIQUE -> {
                if (isAnimalDo) {
                    yearNum = animalDoPicked.yearNum!!
                    dayNum = animalDoPicked.dayNum!!
                    month = animalDoPicked.monthNum!!
                }
            }
            RecurrenceType.DAILY -> {}
            RecurrenceType.WEEKLY -> {
                if (animalDoPicked.days != Days.NULL){
                    days = animalDoPicked.days!!
                }
            }
            RecurrenceType.UNKNOWN -> {}
        }
        isfirstTime = true
    }

    AlertDialog(
        onDismissRequest = { onDismissRequest() },
        confirmButton = {
            Button(
                enabled = !isUnique || isDateSelected ,
                onClick = {
                    val selHour = timePickerState.hour
                    val selMinute = timePickerState.minute
                    heure = selHour
                    minute = selMinute
                onDismissRequest()
                if (isAnimalDo){
                    GlobalScope.launch {
                        model.modifAnimalDo(
                            id,
                            idOccupation,
                            heure,
                            minute,
                            recurrenceType,
                            month = month,
                            days = days,
                            yearNum = yearNum,
                            dayNum = dayNum
                        )
                    }
                } else {
                    model.modifSpeciesDo(id, idOccupation, heure, minute, recurrenceType, days = days, doModifCascadeAnimal)
                }
            }) {
                Text(PersonalisedText.getStringFromId(48))
            }
        },
        dismissButton = {
            Button(onClick = {onDismissRequest()}) {
                Text(PersonalisedText.getStringFromId(46))
            }
        },
        title = { Text(PersonalisedText.getStringFromId(47)) },
        text = {
            LazyColumn  {
                item{
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        TextField(
                            value = recurrenceType.name,
                            onValueChange = { },
                            label = {
                                Text(text = PersonalisedText.getStringFromId(66),
                                    style = PersonalisedText.getTextStyle())
                            },
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxSize()
                                .menuAnchor(MenuAnchorType.PrimaryEditable, true),
                            leadingIcon = {Icon(Icons.Filled.Event,contentDescription = null)},
                            textStyle = PersonalisedText.getTextStyleUnderText(),

                            )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },

                            ) {
                            RecurrenceType.entries.forEach { rec ->
                                if(rec != RecurrenceType.UNKNOWN){
                                    if (isAnimalDo || rec != RecurrenceType.UNIQUE) {
                                        DropdownMenuItem(
                                            leadingIcon = {},
                                            text = {
                                                Text(text = rec.name,
                                                    style = PersonalisedText.getTextStyle(),
                                                //    color = colorScheme.tertiary
                                                ) },
                                            onClick = {
                                                recurrenceType = rec
                                                expanded = !expanded

                                            })
                                    }
                                }
                            }
                        }
                    }
                }

                when (recurrenceType){
                    RecurrenceType.UNIQUE -> {
                        isUnique = true
                        item {
                            // To open the dialog
                            var showDatePicker by remember { mutableStateOf(false) }
                            var showHourPicker by remember { mutableStateOf(false) }

                            if (showDatePicker) {
                                // Show a native DatePickerDialog
                                val calendar = Calendar.getInstance()
                                DatePickerDialog(
                                    context,
                                    { _, yearSelect, monthSelect, dayOfMonthSelect ->
                                        yearNum = yearSelect
                                        month = monthSelect + 1
                                        dayNum = dayOfMonthSelect
                                        showDatePicker = false // Close the dialog after selection
                                        //isDateSelected = false
                                        showHourPicker = true

                                    },
                                    calendar.get(Calendar.YEAR),
                                    calendar.get(Calendar.MONTH),
                                    calendar.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            }
                            if (showHourPicker) {
                                val currentTime = Calendar.getInstance()
                                val timePickerState = rememberTimePickerState(
                                    initialHour = currentTime.get(Calendar.HOUR_OF_DAY),
                                    initialMinute = currentTime.get(Calendar.MINUTE),
                                    is24Hour = true,
                                )

                                AlertDialog(
                                    onDismissRequest = {
                                        showHourPicker = true
                                        showDatePicker = false
                                    },
                                    confirmButton = {
                                        Button(onClick = {
                                            val selHour = timePickerState.hour
                                            val selMinute = timePickerState.minute
                                            showHourPicker = false
                                            showDatePicker = false
                                            isDateSelected = true
                                            heure = selHour
                                            minute = selMinute
                                        }) {
                                            Text("Confirm selection")
                                        }
                                    },
                                    dismissButton = {
                                        Button(onClick = {
                                            showHourPicker = true
                                            showDatePicker = false
                                        }) {
                                            Text("Dismiss picker")
                                        }
                                    },
                                    title = { Text("Select the hour") },
                                    text = {
                                        Column {
                                            TimeInput(
                                                state = timePickerState,
                                            )
                                        }
                                    }
                                )

                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.Center
                            ) {

                                Spacer(modifier = Modifier.height(16.dp))
                                if(isDateSelected)Text( AnimalDo(idAnimal = id, idOccupation = idOccupation,
                                    heure = heure  , recurrenceType = recurrenceType,
                                    days = days, monthNum = month, minute = minute,
                                    dayNum = dayNum, yearNum = yearNum).getStringToShow())
                                Spacer(modifier = Modifier.height(16.dp))


                                Button(onClick = { showDatePicker = true }) {
                                    Text("Select Date")
                                }
                            }
                        }
                    }
                    RecurrenceType.WEEKLY, RecurrenceType.DAILY -> {
                        isUnique = false
                        item {
                            Column {
                                TimeInput(
                                    state = timePickerState,
                                )
                            }

                        }

                        when (recurrenceType){
                            RecurrenceType.UNIQUE -> {}
                            RecurrenceType.DAILY -> {}
                            RecurrenceType.WEEKLY -> {
                                item {
                                    Column {
                                        Text(PersonalisedText.getStringFromId(45))
                                        Days.entries.filter { it != Days.NULL }.forEach { day ->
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
                            RecurrenceType.UNKNOWN -> {}
                        }
                        if (!isAnimalDo)
                        item {
                            Text("DO CASCADE AnimalDO")
                            Checkbox(
                                checked = doModifCascadeAnimal,
                                onCheckedChange = { isChecked ->
                                    // Update the individual child state
                                    doModifCascadeAnimal = isChecked
                                }
                            )
                        }
                    }
                    RecurrenceType.UNKNOWN -> {}
                }
            }
        }
    )
}



@Composable
fun ModifHoraireAnimal(
    context: Context,
    id: Int,
    model: AnimalViewModel = viewModel(),
    onDismissRequest: () -> Unit,
){
    model.getAnimalDo(id)
    val occupationAnimal = model.occupationOfAnAnimal.collectAsState(initial = emptyList()).value
    val listAllOccupation = model.occupations.collectAsState(initial = emptyList()).value
    var choixHoraire by remember { mutableStateOf(false) }

    var idOccupation by remember { mutableStateOf(0) }
    var idAnimal by remember { mutableStateOf(0) }

    ShowDialogOccupationList (
        onDismissRequest = {
            onDismissRequest()
        },
        isAnimalDo = true,
        occupationAnimal =occupationAnimal,
        listAllOccupation = listAllOccupation,
        choixHoraire = { newVal -> choixHoraire = newVal},
        setIds = { an, occ ->
            idAnimal = an
            idOccupation = occ })
    if(choixHoraire){
        ShowDialogModifyOccupation(
            onDismissRequest = {
                onDismissRequest()
                choixHoraire = false
            },
            context = context,
            model = model,
            id = idAnimal ,
            idOccupation =idOccupation,
            occupationAnimal =occupationAnimal,
            isAnimalDo = true,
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

    var idSpecies by remember { mutableStateOf(1) }
    var idOccupation by remember { mutableStateOf(1) }

    ShowDialogOccupationList (
        onDismissRequest = onDismissRequest,
        isAnimalDo = false,
        occupationSpecies =occupationSpecies,
        listAllOccupation = listAllOccupation,
        choixHoraire = { newVal -> choixHoraire = newVal},
        setIds = { sp, occ ->
            idSpecies = sp
            idOccupation = occ })
    if(choixHoraire) {
        ShowDialogModifyOccupation(
            onDismissRequest = {
                onDismissRequest()
                choixHoraire = false
            },
            model = model,
            id = idSpecies,
            idOccupation = idOccupation,
            occupationSpecies =occupationSpecies,
            isAnimalDo = false,
        )
    }
}
