package com.mindmatrix.kreedaprerana.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.mindmatrix.kreedaprerana.data.Benchmarks
import com.mindmatrix.kreedaprerana.viewmodel.LeaderboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(nav: NavController) {
    val vm: LeaderboardViewModel = viewModel()
    val testTypes by vm.testTypes.collectAsState()
    val selectedType by vm.selectedType.collectAsState()
    val leaderboard by vm.leaderboard.collectAsState()

    var expanded by remember { mutableStateOf(false) }

    // Auto-select first available test type if none selected
    LaunchedEffect(testTypes) {
        if (selectedType.isBlank() && testTypes.isNotEmpty()) {
            vm.selectType(testTypes.first())
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Leaderboard") },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            // Dropdown Filter
            Box(Modifier.padding(16.dp).fillMaxWidth()) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedType.ifBlank { "No trials logged yet" },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Event") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        testTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type) },
                                onClick = { vm.selectType(type); expanded = false }
                            )
                        }
                    }
                }
            }

            if (leaderboard.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No data for this event yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(leaderboard) { entry ->
                        val isSprint = Benchmarks.isSprint(entry.testType)
                        val unit = if (isSprint) "s" else "m"

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (entry.rank == 1) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = when (entry.rank) {
                                        1 -> "🥇"
                                        2 -> "🥈"
                                        3 -> "🥉"
                                        else -> "#${entry.rank}"
                                    },
                                    fontSize = 24.sp,
                                    modifier = Modifier.width(40.dp)
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(entry.athlete.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                    Text("Age ${entry.athlete.age}", style = MaterialTheme.typography.bodySmall)
                                }
                                Text(
                                    text = String.format("%.2f %s", entry.bestScore, unit),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 20.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
