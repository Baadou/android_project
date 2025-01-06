package com.example.projet

import android.app.DatePickerDialog
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import coil.util.CoilUtils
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
import java.io.File
import java.time.LocalTime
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
    var heure by remember { mutableStateOf(LocalTime.now().hour) }
    var minute by remember { mutableStateOf(LocalTime.now().minute) }
    var days by remember { mutableStateOf(Days.NULL) }
    var recurrenceType by remember { mutableStateOf(RecurrenceType.DAILY) }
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

    val timePickerState = rememberTimePickerState(
        initialHour = heure,
        initialMinute = minute,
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
    var doModifCascadeSpecies by remember { mutableStateOf(true) }
    var doModifCascadeAnimal by remember { mutableStateOf(true) }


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
                    enabled = isRecTypeSelected && isFormValid,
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
                                    occupation.idOccupation,
                                    doModifCascadeAnimal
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
            Box(  modifier = Modifier
                .padding(10.dp).fillMaxWidth(),
                contentAlignment = Alignment.Center) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp)
                ) {
                    if (!edit) {
                        item {
                            Text(
                                text = PersonalisedText.getStringFromId(24) + " : $nom",
                                style = PersonalisedText.getTextStyleTitle(),
                                modifier = Modifier.padding(5.dp)
                            )
                            HorizontalDivider(
                                modifier = Modifier.fillMaxWidth().padding(15.dp, 5.dp, 15.dp, 5.dp)
                            )
                        }
                        item {
                            Text(
                                text = PersonalisedText.getStringFromId(29) + " : ",
                                style = PersonalisedText.getTextStyleTitle(),
                                modifier = Modifier.padding(5.dp)
                            )
                        }
                        item {
                            Text(
                                text = description.ifBlank { PersonalisedText.getStringFromId(30) },
                                style = PersonalisedText.getTextStyle(),
                                modifier = Modifier.padding(5.dp)
                            )
                            HorizontalDivider(
                                modifier = Modifier.fillMaxWidth().padding(15.dp, 5.dp, 15.dp, 5.dp)
                            )
                        }
                        if (modif) {
                            item {
                                Text(
                                    PersonalisedText.getStringFromId(74),
                                    style = PersonalisedText.getTextStyleTitle()
                                )
                                HorizontalDivider(
                                    modifier = Modifier.fillMaxWidth()
                                        .padding(35.dp,5.dp,35.dp,5.dp)
                                )
                                if (listSpeciesOfOccupation.isNotEmpty()) {
                                    listSpeciesOfOccupation.forEach { occ ->
                                        val nomSpecies =
                                            listSpecies.find { it.idSpecies == occ.idSpecies }?.nom
                                        Text(
                                            text = nomSpecies + " " + occ.getStringToShow(),
                                            style = PersonalisedText.getTextStyle(),
                                            modifier = Modifier.fillMaxWidth()
                                                .padding(17.dp,5.dp,17.dp,5.dp)
                                        )
                                        HorizontalDivider(
                                            modifier = Modifier.fillMaxWidth()
                                                .padding(35.dp,5.dp,35.dp,5.dp)
                                        )
                                    }
                                } else {
                                    Text(
                                        text = PersonalisedText.getStringFromId(73),
                                        style = PersonalisedText.getTextStyle(),
                                        modifier = Modifier.padding(5.dp)
                                    )
                                }
                            }
                        }
                        item {
                            IconButton(
                                onClick = onEditClick,
                                modifier = Modifier.padding(5.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Modifier")
                            }
                        }
                    } else {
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
                        item {
                            var rollSpecies by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val nb =
                                    if (listToAdd.size == 0)
                                        listIdOccInBD.size - listToRemove.size
                                    else
                                        listToAdd.size + listIdOccInBD.size - listToRemove.size
                                Button(onClick = { rollSpecies = !rollSpecies }) {
                                    Text(
                                        text = PersonalisedText.getStringFromId(72) + " ($nb)",
                                        style = PersonalisedText.getTextStyle()
                                    )
                                }
                                DropdownMenu(
                                    expanded = rollSpecies,
                                    onDismissRequest = { rollSpecies = false },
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
                                                    if (!listToRemove.contains(species.idSpecies) && listIdOccInBD.contains(
                                                            species.idSpecies
                                                        )
                                                    )
                                                        listToRemove.add(species.idSpecies)
                                                } else {
                                                    listToRemove.remove(species.idSpecies)
                                                    if (!listToAdd.contains(species.idSpecies) && !listIdOccInBD.contains(
                                                            species.idSpecies
                                                        )
                                                    )
                                                        listToAdd.add(species.idSpecies)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Button(
                                    onClick = { choixType = !choixType },
                                    enabled = isFormValid
                                ) {
                                    Text(
                                        text = PersonalisedText.getStringFromId(68),
                                        style = PersonalisedText.getTextStyle()
                                    )
                                }
                            }
                        }
                        if (modif) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(modifier = Modifier.clickable {
                                        doModifCascadeSpecies = !doModifCascadeSpecies
                                    }, verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            PersonalisedText.getStringFromId(70),
                                            style = PersonalisedText.getTextStyle(),
                                            modifier = Modifier.clickable {
                                                doModifCascadeSpecies = !doModifCascadeSpecies
                                            }.padding(15.dp)
                                        )
                                        Checkbox(
                                            checked = doModifCascadeSpecies,
                                            onCheckedChange = { isChecked ->
                                                doModifCascadeSpecies = isChecked
                                            },
                                            modifier = Modifier.padding(5.dp)
                                        )
                                    }
                                }

                            }
                        }
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(modifier = Modifier.clickable {
                                    doModifCascadeAnimal = !doModifCascadeAnimal
                                }, verticalAlignment = Alignment.CenterVertically) {
                                    Text(PersonalisedText.getStringFromId(69),
                                        style = PersonalisedText.getTextStyle(),
                                        modifier = Modifier.clickable {
                                            doModifCascadeAnimal = !doModifCascadeAnimal
                                        }.padding(15.dp)
                                    )
                                    Checkbox(
                                        checked = doModifCascadeAnimal,
                                        onCheckedChange = { isChecked ->
                                            // Update the individual child state
                                            doModifCascadeAnimal = isChecked
                                        },
                                        modifier = Modifier.padding(5.dp)
                                    )
                                }
                            }
                        }
                        item {
                            if (choixType) {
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
                                            Text(
                                                text = PersonalisedText.getStringFromId(31),
                                                style = PersonalisedText.getTextStyle()
                                            )
                                        }

                                    },
                                    onDismissRequest =
                                    {
                                        onDismissRequest()
                                        choixType = false
                                    },
                                    dismissButton = {
                                        Button(onClick = {
                                            onDismissRequest()
                                            choixType = false
                                        }) {
                                            Text(
                                                text = PersonalisedText.getStringFromId(46),
                                                style = PersonalisedText.getTextStyle()
                                            )
                                        }
                                    },
                                    title = {
                                        Text(
                                            text = PersonalisedText.getStringFromId(71),
                                            style = PersonalisedText.getTextStyleTitle()
                                        )
                                    },
                                    text = {
                                        LazyColumn {
                                            item {
                                                ExposedDropdownMenuBox(
                                                    expanded = expanded,
                                                    onExpandedChange = { expanded = !expanded }
                                                ) {
                                                    TextField(
                                                        value = recurrenceType.name,
                                                        onValueChange = { },
                                                        label = {
                                                            Text(
                                                                text = PersonalisedText.getStringFromId(
                                                                    66
                                                                ),
                                                                style = PersonalisedText.getTextStyle()
                                                            )
                                                        },
                                                        readOnly = true,
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .menuAnchor(
                                                                MenuAnchorType.PrimaryEditable,
                                                                true
                                                            ),
                                                        leadingIcon = {
                                                            Icon(
                                                                Icons.Filled.Event,
                                                                contentDescription = null
                                                            )
                                                        },
                                                        textStyle = PersonalisedText.getTextStyleUnderText(),
                                                    )
                                                    ExposedDropdownMenu(
                                                        expanded = expanded,
                                                        onDismissRequest = { expanded = false },
                                                    ) {
                                                        RecurrenceType.entries.forEach { rec ->
                                                            if (rec != RecurrenceType.UNKNOWN && rec != RecurrenceType.UNIQUE) {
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
                                            when (recurrenceType) {
                                                RecurrenceType.UNIQUE -> {}
                                                RecurrenceType.WEEKLY, RecurrenceType.DAILY -> {
                                                    item {
                                                        Column {
                                                            TimeInput(
                                                                state = timePickerState,
                                                            )
                                                        }

                                                    }

                                                    when (recurrenceType) {
                                                        RecurrenceType.UNIQUE -> {}
                                                        RecurrenceType.DAILY -> {}
                                                        RecurrenceType.WEEKLY -> {
                                                            item {
                                                                Column {
                                                                    Text(
                                                                        PersonalisedText.getStringFromId(
                                                                            45
                                                                        )
                                                                    )
                                                                    Days.entries.filter { it != Days.NULL }
                                                                        .forEach { day ->
                                                                            Row(
                                                                                verticalAlignment = Alignment.CenterVertically,
                                                                                modifier = Modifier.padding(
                                                                                    8.dp
                                                                                )
                                                                            ) {
                                                                                RadioButton(
                                                                                    selected = (days == day),
                                                                                    onClick = {
                                                                                        days = day
                                                                                    }
                                                                                )
                                                                                Text(
                                                                                    text = day.value,
                                                                                    modifier = Modifier.padding(
                                                                                        start = 8.dp
                                                                                    ),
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
                            val speModif = species!!.copy(nom = nom, description = description)
                            model.modifSpecies(speModif)
                            listToRemove.forEach{
                                id -> model.suppSpeciesDo(species.idSpecies, id, doModifCascadeAnimal)
                            }
                            listToAdd.forEach{
                                id -> model.addSpeciesDo(species.idSpecies, id, doModifCascadeAnimal)
                            }
                        } else {
                            model.addSpeciesAndSpeciesDo(
                                nom, description, listToAdd
                            )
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
            Box(  modifier = Modifier
                .padding(10.dp).fillMaxWidth(),
                contentAlignment = Alignment.Center) {
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    if (!edit) {
                        item {
                            Text(
                                text = PersonalisedText.getStringFromId(24) + " : $nom",
                                style = PersonalisedText.getTextStyleTitle()
                                        ,modifier = Modifier.padding(5.dp)
                            )
                            HorizontalDivider(
                                modifier = Modifier.fillMaxWidth().padding(15.dp, 5.dp, 15.dp, 5.dp)
                            )
                        }
                        item {
                            Text(
                                text = PersonalisedText.getStringFromId(29) + " :",
                                style = PersonalisedText.getTextStyleTitle()
                                ,modifier = Modifier.padding(5.dp)
                            )
                        }
                        item {
                            Text(
                                text = description.ifBlank {
                                    PersonalisedText.getStringFromId(
                                        30)
                                },
                                style = PersonalisedText.getTextStyle(),
                                modifier = Modifier.padding(5.dp)
                            )
                            HorizontalDivider(
                                modifier = Modifier.fillMaxWidth().padding(15.dp, 5.dp, 15.dp, 5.dp)
                            )
                        }
                        item {
                            Text(
                                text = PersonalisedText.getStringFromId(20) + " :",
                                style = PersonalisedText.getTextStyleTitle()
                                ,modifier = Modifier.padding(5.dp)
                            )
                            HorizontalDivider(
                                modifier = Modifier.fillMaxWidth()
                                    .padding(35.dp,5.dp,35.dp,5.dp)
                            )
                        }
                        if (speciesOcc.isNotEmpty()) {
                            item {
                                speciesOcc.forEach { idOcc ->
                                    val occupationName =
                                        listOccupation.find { it.idOccupation == idOcc }?.name
                                    val speciesDo =
                                        listOccupationSpecies.find { it.idSpecies == species!!.idSpecies && it.idOccupation == idOcc }
                                    if (speciesDo != null) {
                                        Text(
                                            text = occupationName + " " + speciesDo.getStringToShow(),
                                            style = PersonalisedText.getTextStyle(),
                                            modifier = Modifier.fillMaxWidth()
                                                .padding(17.dp,5.dp,17.dp,5.dp)
                                        )
                                        HorizontalDivider(
                                            modifier = Modifier.fillMaxWidth().padding(35.dp,5.dp,35.dp,5.dp)
                                        )
                                    }
                                }
                            }
                        } else {
                            item {
                                Text(
                                    text = PersonalisedText.getStringFromId(41),
                                    style = PersonalisedText.getTextStyle(),
                                    modifier = Modifier.padding(5.dp)
                                )
                            }
                        }
                        item {
                            IconButton(
                                modifier = Modifier.padding(5.dp) ,
                                onClick = onEditClick) {
                                Icon(Icons.Default.Edit, contentDescription = "Modifier")
                            }
                        }
                        item {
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
                        }
                    } else {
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
                        }
                        item {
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
                        }
                        item {
                            var rollOcc by remember { mutableStateOf(false) }
                            Box (modifier = Modifier.padding(10.dp)){
                                val nb =
                                    if (listToAdd.size == 0)
                                        speciesOcc.size - listToRemove.size
                                    else
                                        listToAdd.size + speciesOcc.size - listToRemove.size
                                Button(onClick = { rollOcc = !rollOcc }) {
                                    Text(
                                        text = PersonalisedText.getStringFromId(21) + "(${nb})",
                                        style = PersonalisedText.getTextStyle()
                                    )
                                }
                                DropdownMenu(
                                    expanded = rollOcc,
                                    onDismissRequest = { rollOcc = false }
                                ) {
                                    listOccupation.forEach { occupation ->
                                        val isSelected = (
                                                speciesOcc.contains(occupation.idOccupation) ||
                                                        listToAdd.contains(occupation.idOccupation))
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
                                                    if (!listToRemove.contains(occupation.idOccupation) && speciesOcc.contains(
                                                            occupation.idOccupation
                                                        )
                                                    )
                                                        listToRemove.add(occupation.idOccupation)
                                                } else {
                                                    listToRemove.remove(occupation.idOccupation)
                                                    if (!listToAdd.contains(occupation.idOccupation) && !speciesOcc.contains(
                                                            occupation.idOccupation
                                                        )
                                                    )
                                                        listToAdd.add(occupation.idOccupation)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        if (modif) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(modifier = Modifier.clickable {
                                        doModifCascadeAnimal = !doModifCascadeAnimal
                                    }, verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            PersonalisedText.getStringFromId(69),
                                            style = PersonalisedText.getTextStyle(),
                                            modifier = Modifier.clickable {
                                                doModifCascadeAnimal = !doModifCascadeAnimal
                                            }.padding(15.dp)
                                        )
                                        Checkbox(
                                            checked = doModifCascadeAnimal,
                                            onCheckedChange = { isChecked ->
                                                // Update the individual child state
                                                doModifCascadeAnimal = isChecked
                                            },
                                            modifier = Modifier.padding(5.dp)
                                        )
                                    }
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
    var lienImage by remember { mutableStateOf<Uri?>(null) }
    val listOcc = remember { mutableStateListOf<Int>().apply { addAll(occ) } }
    LaunchedEffect(Unit) {
        if (modif) {
            nom = animal!!.nom
            idEsp.intValue = animal.idSpecies
            lienImage = Uri.parse(animal.image)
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
    val choixImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { lien: Uri? ->
        if (lien != null) {
            val path = copyImageInterne(context, lien)
            lienImage = Uri.fromFile(File(path))
        }
    }
    var isSupprImage by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            if (edit) {
                Button(
                    onClick = {
                        if(modif){
                            if(isSupprImage){
                                lienImage = null
                            }
                            val aniModif = animal!!.copy(nom = nom, idSpecies = idEsp.intValue, image = lienImage.toString())
                            model.modifAnimal(aniModif)
                        } else {
                            GlobalScope.launch {
                                model.addAnimal(nom, idEsp.intValue, listOcc, lienImage.toString())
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
                if (!edit) {
                    item {
                        Text(
                            text = PersonalisedText.getStringFromId(24) + " : $nom",
                            style = PersonalisedText.getTextStyleTitle()
                        )
                        HorizontalDivider(
                            modifier = Modifier.fillMaxWidth().padding(15.dp, 5.dp, 15.dp, 5.dp)
                        )
                    }
                    item {
                        Text(
                            text = PersonalisedText.getStringFromId(17) + " : ${listSpecies.find { it.idSpecies == idEsp.intValue }?.nom}",
                            style = PersonalisedText.getTextStyleTitle()
                        )
                        HorizontalDivider(
                            modifier = Modifier.fillMaxWidth().padding(15.dp, 5.dp, 15.dp, 5.dp)
                        )
                    }
                    item {
                        Text(
                            text = PersonalisedText.getStringFromId(20) + " :",
                            style = PersonalisedText.getTextStyleTitle()
                        )
                        HorizontalDivider(
                            modifier = Modifier.fillMaxWidth()
                                .padding(35.dp, 5.dp, 35.dp, 5.dp)
                        )
                    }
                    if (listOcc.isNotEmpty()) {
                        listOcc.forEach { idOcc ->
                            val name = listOccupation.find { it.idOccupation == idOcc }?.name
                            val occA =
                                listOccupationAnimal.find { it.idAnimal == animal!!.idAnimal && it.idOccupation == idOcc }
                            if (occA != null) {
                                item {
                                    Text(
                                        text = name + " " + occA.getStringToShow(),
                                        style = PersonalisedText.getTextStyle(),
                                        modifier = Modifier.fillMaxWidth()
                                            .padding(17.dp, 5.dp, 17.dp, 5.dp)
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.fillMaxWidth()
                                            .padding(35.dp, 5.dp, 35.dp, 5.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            Text(
                                text = PersonalisedText.getStringFromId(41),
                                style = PersonalisedText.getTextStyleTitle()
                            )
                            HorizontalDivider(
                                modifier = Modifier.fillMaxWidth().padding(15.dp, 5.dp, 15.dp, 5.dp)
                            )
                        }
                    }
                    if (lienImage.toString() != "null") {
                        item {
                            Text(
                                text = "Image",
                                style = PersonalisedText.getTextStyleTitle(),
                            )
                        }
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = rememberAsyncImagePainter(lienImage),
                                    contentDescription = "Image de l'animal",
                                    modifier =
                                    Modifier
                                        .size(180.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.Gray.copy(alpha = 0.1f)),
                                    contentScale = ContentScale.Crop
                                )
                            }

                        }
                    }
                    item {
                        IconButton(onClick = onEditClick) {
                            Icon(Icons.Default.Edit, contentDescription = "Modifier")
                        }
                    }
                    item {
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
                    }
                } else {
                    item {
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
                                                    if (animal != null)
                                                        model.addAnimalDo(
                                                            animal.idAnimal,
                                                            occupation.idOccupation,
                                                            recurrenceType = occupation.recurrenceType,
                                                            heure = occupation.heure,
                                                            minute = occupation.minute,
                                                            days = occupation.days ?: Days.NULL
                                                        )
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Image",
                            style = PersonalisedText.getTextStyle()
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .padding(8.dp)
                                .fillMaxWidth() // Prendre toute la largeur disponible
                        ) {
                            Button(onClick = { choixImage.launch("image/*") }) {
                                Text(text = PersonalisedText.getStringFromId(86), style = PersonalisedText.getTextStyle())
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            if (lienImage.toString() != "null" && !isSupprImage) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Image disponible",
                                )
                                Spacer(modifier = Modifier.weight(1f)) // Pousse la poubelle à l'extrême droite
                                IconButton(
                                    onClick = {
                                        isSupprImage = true
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Supprimer l'image",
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

fun copyImageInterne(context: Context, uri: Uri): String {
    val file = File(context.filesDir, "image_${System.currentTimeMillis()}.jpg")
    context.contentResolver.openInputStream(uri)?.use { input ->
        file.outputStream().use { input.copyTo(it) }
    }
    return file.absolutePath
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
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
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

    var heure by remember { mutableIntStateOf(LocalTime.now().hour) }
    var minute by remember { mutableIntStateOf(LocalTime.now().minute) }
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

    val timePickerState = rememberTimePickerState(
        initialHour = heure,
        initialMinute = minute,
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
            Box(modifier = Modifier
                .padding(10.dp).fillMaxWidth(),
                contentAlignment = Alignment.Center){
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
                                    val calendar = Calendar.getInstance()
                                    DatePickerDialog(
                                        context,
                                        { _, yearSelect, monthSelect, dayOfMonthSelect ->
                                            yearNum = yearSelect
                                            month = monthSelect + 1
                                            dayNum = dayOfMonthSelect
                                            showDatePicker = false
                                            showHourPicker = true

                                        },
                                        calendar.get(Calendar.YEAR),
                                        calendar.get(Calendar.MONTH),
                                        calendar.get(Calendar.DAY_OF_MONTH),
                                    ).apply { setOnDismissListener { showDatePicker = false } }.show()
                                }
                                if (showHourPicker) {
                                    AlertDialog(
                                        onDismissRequest = {
                                            showHourPicker = false
                                            showDatePicker = true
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
                                                Text(text = PersonalisedText.getStringFromId(48),
                                                    style = PersonalisedText.getTextStyle())
                                            }
                                        },
                                        dismissButton = {
                                            Button(onClick = {
                                                showHourPicker = true
                                                showDatePicker = false
                                            }) {
                                                Text(text = PersonalisedText.getStringFromId(49),
                                                    style = PersonalisedText.getTextStyle())
                                            }
                                        },
                                        title = { Text(text = PersonalisedText.getStringFromId(47),
                                            style = PersonalisedText.getTextStyle()) },
                                        text = {
                                            Box(modifier = Modifier
                                                .padding(10.dp),
                                                contentAlignment = Alignment.Center){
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
                                        Text(text = PersonalisedText.getStringFromId(75),
                                            style = PersonalisedText.getTextStyleTitle())
                                    }
                                }
                            }
                        }
                        RecurrenceType.WEEKLY, RecurrenceType.DAILY -> {
                            isUnique = false
                            item {
                                Box(modifier = Modifier
                                    .padding(10.dp),
                                    contentAlignment = Alignment.CenterStart) {
                                    TimeInput(state = timePickerState,)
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
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(modifier = Modifier.clickable {
                                            doModifCascadeAnimal = !doModifCascadeAnimal
                                        }, verticalAlignment = Alignment.CenterVertically) {
                                            Text(PersonalisedText.getStringFromId(69),
                                                style = PersonalisedText.getTextStyle(),
                                                modifier = Modifier.clickable {
                                                    doModifCascadeAnimal = !doModifCascadeAnimal
                                                }.padding(15.dp)
                                            )
                                            Checkbox(
                                                checked = doModifCascadeAnimal,
                                                onCheckedChange = { isChecked ->
                                                    // Update the individual child state
                                                    doModifCascadeAnimal = isChecked
                                                },
                                                modifier = Modifier.padding(5.dp)
                                            )
                                        }
                                    }
                                }
                        }
                        RecurrenceType.UNKNOWN -> {}
                    }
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
