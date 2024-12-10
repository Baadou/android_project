package com.example.projet

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Activity.RESULT_OK
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Brightness2
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.projet.ui.theme.ProjetTheme

//TODO taille de police a mettre dans les pref

//TODO select de theme colors

//TODO see dynamic color related probleme on first ue ever no theme fetched and has to change twice to work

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
                Scaffold(
                    modifier = Modifier.statusBarsPadding().fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
                    topBar = { MediumTopAppBarExample(this, intent = intent, scrollBehavior) },
                ) { innerPadding ->
                    LazyColumn (modifier = Modifier
                        .padding(innerPadding).padding(start = 5.dp, bottom = 15.dp,top = 5.dp, end = 5.dp)
                        .fillMaxSize(),
                        )
                    {
                        items(2, key = {it} , itemContent = {
                            AddOptions(
                                it, changesRecreationTemp  = {
                                    activity.recreate()
                                    activity.setResult(RESULT_OK, intent)
                                })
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
        text = { Text(text = "Theme") },
        modifier = Modifier.fillMaxSize().height(60.dp),
        containerColor = colorScheme.tertiary,
        contentColor = colorScheme.secondary 
    )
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
                "Parameters",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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
    changesRecreationTemp: () -> Unit
){
    if (i == 0) {
        AddOptionTheme(changesRecreationTemp)
    }
}
