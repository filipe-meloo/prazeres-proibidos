package com.example.cmu_tp_8210187.ui

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.os.LocaleListCompat
import androidx.navigation.NavController
import com.example.cmu_tp_8210187.Language
import com.example.cmu_tp_8210187.R
import kotlinx.coroutines.launch
import java.util.Locale

@Preview(showBackground = true)
@Composable
fun AppScaffoldPreview() {
    AppScaffold(
        navController = NavController(LocalContext.current),
        title = "App Title"
    ) {
        // Conteúdo da tela
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    navController: NavController,
    title: String,
    drawerGesturesEnabled: Boolean ?= true,
    content: @Composable (PaddingValues) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var selectedLanguage by remember { mutableStateOf(Locale.getDefault()) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    // Gerenciamento do diálogo de idiomas
    if (showLanguageDialog) {
        LanguageDialog(context, onCancel = { showLanguageDialog = false })
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column {
                    Text(
                        text = "Menu",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    NavigationDrawerItem(
                        label = { Text(text = "Home", fontSize = 16.sp) },
                        selected = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        onClick = { navController.navigate("home") }
                    )

                    NavigationDrawerItem(
                        label = { Text(text = "Map", fontSize = 16.sp) },
                        selected = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        onClick = { navController.navigate("maps") }
                    )

                    NavigationDrawerItem(
                        label = { Text(text = "Language: ${selectedLanguage.displayLanguage}") },
                        selected = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        onClick = {
                            showLanguageDialog = true
                        }
                    )
                }
            }
        },
        gesturesEnabled = drawerGesturesEnabled == true
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(title) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    actions = {
                        IconButton(onClick = { navController.navigate("profile") }) {
                            Icon(Icons.Default.AccountCircle, contentDescription = "Profile", modifier = Modifier.size(30.dp))
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { navController.navigate("review") },
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(Icons.Filled.Star, contentDescription = "Rating")
                }
            },
            content = content
        )
    }
}

@Composable
private fun LanguageDialog(
    context: Context,
    onCancel: () -> Unit
) {
    val availableLanguages = listOf(
        Locale("en", "US"),
        Locale("pt", "PT")
    )

    Dialog(
        onDismissRequest = onCancel,
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = "Select Language",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            availableLanguages.forEach { language ->
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        Language.setLocale(context, language.language)
                    }
                ) {
                    Text(
                        text = language.displayLanguage,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}
