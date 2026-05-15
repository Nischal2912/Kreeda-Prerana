package com.mindmatrix.kreedaprerana.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.mindmatrix.kreedaprerana.data.Benchmarks
import com.mindmatrix.kreedaprerana.viewmodel.StopwatchState
import com.mindmatrix.kreedaprerana.viewmodel.TrialViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrialLoggerScreen(nav: NavController, athleteId: Int) {
    val vm: TrialViewModel = viewModel()
    val swState by vm.swState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedType by remember { mutableStateOf(Benchmarks.allSports.first()) }
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.saveResult.collectLatest { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            if (msg.contains("saved")) {
                vm.resetTimer()
                nav.popBackStack()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Log Trial") },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it }
            ) {
                OutlinedTextField(
                    value = selectedType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Test Event") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    Benchmarks.allSports.forEach { sport ->
                        DropdownMenuItem(
                            text = { Text(sport) },
                            onClick = { selectedType = sport; expanded = false }
                        )
                    }
                }
            }

            Spacer(Modifier.height(48.dp))

            Text(
                text = String.format("%.2f s", vm.elapsedSeconds()),
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
            )

            Spacer(Modifier.height(48.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                if (swState == StopwatchState.RUNNING) {
                    Button(onClick = { vm.stopTimer() }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                        Text("Stop")
                    }
                } else {
                    Button(onClick = { vm.startTimer() }) {
                        Text(if (swState == StopwatchState.IDLE) "Start" else "Resume")
                    }
                }

                OutlinedButton(onClick = { vm.resetTimer() }) {
                    Text("Reset")
                }
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = { scope.launch { vm.saveTimedTrial(athleteId, selectedType) } },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = swState == StopwatchState.STOPPED && vm.elapsedSeconds() > 0
            ) {
                Text("Save Result")
            }
        }
    }
}
