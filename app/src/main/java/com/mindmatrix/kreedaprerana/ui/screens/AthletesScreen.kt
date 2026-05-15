package com.mindmatrix.kreedaprerana.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.mindmatrix.kreedaprerana.data.entity.Athlete
import com.mindmatrix.kreedaprerana.ui.Screen
import com.mindmatrix.kreedaprerana.viewmodel.AthleteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AthletesScreen(nav: NavController) {
    val vm: AthleteViewModel = viewModel()
    val athletes by vm.athletes.collectAsState()
    var deleteTarget by remember { mutableStateOf<Athlete?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Athletes") },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { nav.navigate(Screen.AddAthlete.route) }) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Add")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        if (athletes.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.SportsScore, null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
                    Spacer(Modifier.height(16.dp))
                    Text("No athletes yet.", style = MaterialTheme.typography.bodyLarge)
                    Text("Tap + to add one.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(padding)
            ) {
                items(athletes, key = { it.id }) { athlete ->
                    AthleteCard(
                        athlete = athlete,
                        onTrial = { nav.navigate(Screen.TrialLogger.go(athlete.id)) },
                        onCurve = { nav.navigate(Screen.TalentCurve.go(athlete.id)) },
                        onDelete = { deleteTarget = athlete }
                    )
                }
            }
        }
    }

    deleteTarget?.let { athlete ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete ${athlete.name}?") },
            text  = { Text("All trials and badges for this athlete will be deleted.") },
            confirmButton = {
                TextButton(onClick = { vm.deleteAthlete(athlete); deleteTarget = null }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AthleteCard(
    athlete: Athlete,
    onTrial: () -> Unit,
    onCurve: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(athlete.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text("Age ${athlete.age} · ${athlete.primarySport}", style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = onTrial, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Timer, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Log Trial")
                }
                OutlinedButton(onClick = onCurve, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.ShowChart, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Talent Curve")
                }
            }
        }
    }
}
