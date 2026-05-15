package com.mindmatrix.kreedaprerana.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.mindmatrix.kreedaprerana.data.Benchmarks
import com.mindmatrix.kreedaprerana.viewmodel.TrialViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TalentCurveScreen(nav: NavController, athleteId: Int) {
    val vm: TrialViewModel = viewModel()
    val trials by vm.getTrialsForAthlete(athleteId).collectAsState()
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy - HH:mm", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Talent Curve") },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (trials.isEmpty()) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No trials logged yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp)
            ) {
                item {
                    Text("Performance Timeline", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                }

                itemsIndexed(trials) { index, trial ->
                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                        // Timeline line and dot
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(30.dp)) {
                            Box(
                                modifier = Modifier.size(12.dp).background(MaterialTheme.colorScheme.primary, CircleShape)
                            )
                            if (index != trials.lastIndex) {
                                Canvas(modifier = Modifier.fillMaxHeight().width(2.dp)) {
                                    drawLine(
                                        color = Color.LightGray,
                                        start = Offset(size.width / 2, 0f),
                                        end = Offset(size.width / 2, size.height),
                                        strokeWidth = 2.dp.toPx()
                                    )
                                }
                            }
                        }

                        // Trial Data
                        Column(modifier = Modifier.padding(bottom = 24.dp, start = 8.dp)) {
                            Text(trial.testType, fontWeight = FontWeight.Bold)
                            Text(dateFormat.format(Date(trial.date)), style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                            val isSprint = Benchmarks.isSprint(trial.testType)
                            val unit = if (isSprint) "s" else "m"
                            val isQualified = Benchmarks.qualifies(trial.testType, trial.score)

                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                Text(
                                    text = "${trial.score} $unit",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Black
                                )
                                if (isQualified) {
                                    Spacer(Modifier.width(8.dp))
                                    Badge(containerColor = MaterialTheme.colorScheme.tertiary) {
                                        Text("District Ready", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
