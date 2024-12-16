package com.example.projet

import android.app.Activity
import android.app.Activity.RESULT_OK
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.Brightness2
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.EmojiFoodBeverage
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.sharp.Language
import androidx.compose.material.icons.twotone.Language
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projet.ui.theme.PersonalisedText
import com.example.projet.ui.theme.ProjetTheme

//TODO taille de police a mettre dans les pref

//TODO select de theme colors

var OPTION_ACT_TAG = "OptionAct"

class OptionsActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProjetTheme(dynamicColor = false, content =
            {
                val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
                val activity: Activity = this
                val context = LocalContext.current
                Scaffold(
                    modifier = Modifier.statusBarsPadding().fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
                    topBar = { MediumTopAppBarExample(this, intent = intent, scrollBehavior) },
                ) { innerPadding ->
                    LazyColumn (modifier = Modifier
                        .padding(innerPadding).padding(start = 5.dp, bottom = 15.dp,top = 15.dp, end = 5.dp)
                        .fillMaxSize(),
                        )
                    {
                        items(42, key = {it} ,  itemContent = {
                            AddOptions(
                                it, changesRecreationTemp  = {
                                    activity.recreate()
                                    activity.setResult(RESULT_OK, intent)
                                },
                                context = context)
                            })
                        }
                }
            }
            )
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                setResult(RESULT_OK, intent)
                finish()
            }
        })
    }

    override fun onPause() {
        super.onPause()
        this.setResult(RESULT_OK, intent)
    }
}

@Composable
fun AddOptionTheme(changesRecreationTemp: () -> Unit) {
    val userPref = PreferencesLoader.getActualTheme()
    ExtendedFloatingActionButton(
        onClick = {
            val newTheme = if(userPref == "DARK") "LIGHT" else "DARK"
            Log.d(OPTION_ACT_TAG, "Changing current theme for this app to $newTheme with actual theme $userPref")
            PreferencesLoader.modificationTheme(newTheme)
            PreferencesLoader.applyModification()
            Log.d(OPTION_ACT_TAG, "Theme next must be $newTheme")
            changesRecreationTemp() //Activity.recreate
        },
        icon = { Icon( if (userPref == "DARK") Icons.Filled.Brightness2 else Icons.Filled.Brightness6, "Theme Switcher") },
        text = { Text(text = PersonalisedText.getStringFromId(4),
            style = PersonalisedText.getTextStyle()) },
        modifier = Modifier.fillMaxSize().height(60.dp).padding(5.dp),
        containerColor = colorScheme.tertiary,
        contentColor = colorScheme.secondary 
    )
}

@Composable
fun AddOptionSizePolice(changesRecreationTemp: () -> Unit, context: Context) {
    HorizontalDivider(modifier =  Modifier.padding(5.dp))
    var sliderPosition by remember { mutableFloatStateOf(PreferencesLoader.getActualPoliceSize().toFloat()) }
    Slider(
        value = sliderPosition,
        onValueChange = {
            sliderPosition = it
                        },
        valueRange = 11f .. 21f,
        steps = 10,
        onValueChangeFinished = {
            PreferencesLoader.modifPoliceSize(sliderPosition.toInt())
            changesRecreationTemp()
            PreferencesLoader.applyModification()
        }

    )
    LazyRow (modifier = Modifier.padding(5.dp)
        .fillMaxSize(), horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically) {
        item {
            Text(text = PersonalisedText.getStringFromId(3),
                modifier = Modifier.fillMaxSize(),
                textAlign = TextAlign.Center,
                style = PersonalisedText.getTextStyle()) }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOptionLang(changesRecreationTemp: () -> Unit) {
    HorizontalDivider(modifier =  Modifier.padding(5.dp))
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(16.dp)) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            TextField(
                value = PreferencesLoader.getActualLangString(),
                onValueChange = { },
                label = {
                    Text(text = PersonalisedText.getStringFromId(6),
                    style = PersonalisedText.getTextStyle()) },
                readOnly = true,
                modifier = Modifier.fillMaxSize().menuAnchor(),
                leadingIcon = {Icon(Icons.Filled.Language,contentDescription = null)}

            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },

            ) {
                DropdownMenuItem(
                    leadingIcon = {Icon(Icons.Filled.BakeryDining, contentDescription = null)},
                    text = {
                        Text(text = PersonalisedText.getStringFromId(7),
                            style = PersonalisedText.getTextStyle()) },
                    onClick = {
                        PreferencesLoader.changeLangToFrancais()
                        changesRecreationTemp()
                        PreferencesLoader.applyModification()
                    })
                DropdownMenuItem(
                    leadingIcon = {Icon(Icons.Filled.EmojiFoodBeverage, contentDescription = null)},
                    text = {
                        Text(text = PersonalisedText.getStringFromId(8),
                        style = PersonalisedText.getTextStyle())},
                    onClick = {
                        PreferencesLoader.changeLangToEnglish()
                        changesRecreationTemp()
                        PreferencesLoader.applyModification()
                    })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediumTopAppBarExample(
    activity: Activity,
    intent: Intent,
    scrollBehavior: TopAppBarScrollBehavior
) {
    MediumTopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colorScheme.background,
            titleContentColor = colorScheme.primary,
            actionIconContentColor = colorScheme.tertiary,
            scrolledContainerColor = colorScheme.secondary,
            navigationIconContentColor = colorScheme.secondary
        ),
        title = {
            Text(
                text = PersonalisedText.getStringFromId(5),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = PersonalisedText.getTextStyle()
            )
        },
        navigationIcon = {
            IconButton(onClick = {
                activity.setResult(RESULT_OK, intent)
                activity.finish()
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to home page"
                )
            }
        },
        actions = {},
        scrollBehavior = scrollBehavior
    )
}

@Composable
fun AddOptions(
    i: Int,
    changesRecreationTemp: () -> Unit,
    context: Context
){
    if (i == 0) {
        AddOptionTheme(changesRecreationTemp)
    }
    if(i == 1){
        AddOptionSizePolice(changesRecreationTemp, context)
    }
    if(i == 2){
        AddOptionLang (changesRecreationTemp)
    }
}
