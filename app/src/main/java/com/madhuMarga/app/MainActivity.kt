package com.madhumarga.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

val honeyYellow = Color(0xFFFFD700)
val lightCream = Color(0xFFFFFBE6)
val darkBrown = Color(0xFF3E2723)
val successGreen = Color(0xFF2E7D32)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(this)
        val factory = MadhuViewModelFactory(database.hiveDao())

        setContent {
            MaterialTheme {
                val viewModel: MadhuViewModel = viewModel(factory = factory)
                MainAppScreen(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: MadhuViewModel) {
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Madhu-Marga 🐝", color = darkBrown, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = honeyYellow)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Edit, contentDescription = "Inspect") },
                    label = { Text("Inspect") },
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = honeyYellow)
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "Harvest") },
                    label = { Text("Harvest") },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = honeyYellow)
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Info, contentDescription = "Flora") },
                    label = { Text("Flora") },
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = honeyYellow)
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(lightCream)
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                0 -> InspectionTab(viewModel)
                1 -> HarvestTab(viewModel)
                2 -> FloraTab()
            }
        }
    }
}

@Composable
fun InspectionTab(viewModel: MadhuViewModel) {
    val analysisResult by viewModel.analysisResult.collectAsState()

    var hiveId by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var queenSeen by remember { mutableStateOf(true) }
    var pestsSeen by remember { mutableStateOf(false) }
    var activityLevel by remember { mutableStateOf("Normal") }
    var harvestKg by remember { mutableStateOf("") }
    var logYear by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text("Hive Register & Inspection", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = darkBrown)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = hiveId, onValueChange = { hiveId = it },
                label = { Text("Hive ID (e.g., H-01)") }, modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = location, onValueChange = { location = it },
                label = { Text("Location (e.g., North Field)") }, modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Row for Harvest and Year side-by-side
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = harvestKg, onValueChange = { harvestKg = it },
                    label = { Text("Honey (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = logYear, onValueChange = { logYear = it },
                    label = { Text("Year (e.g. 2023)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Checklist", fontWeight = FontWeight.Bold)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = queenSeen, onCheckedChange = { queenSeen = it }, colors = CheckboxDefaults.colors(checkedColor = honeyYellow))
                        Text("Is the Queen Present?")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = pestsSeen, onCheckedChange = { pestsSeen = it }, colors = CheckboxDefaults.colors(checkedColor = honeyYellow))
                        Text("Are there any pests/mites?")
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Activity Level:", fontWeight = FontWeight.SemiBold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        listOf("High", "Normal", "Low").forEach { level ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = activityLevel == level, onClick = { activityLevel = level },
                                    colors = RadioButtonDefaults.colors(selectedColor = honeyYellow)
                                )
                                Text(level)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    val kg = harvestKg.toFloatOrNull() ?: 0f
                    // Pass the logYear to the view model
                    viewModel.analyzeAndSave(hiveId, location, queenSeen, pestsSeen, activityLevel, kg, logYear)

                    // Reset fields after save
                    harvestKg = ""
                    logYear = ""
                    pestsSeen = false
                    activityLevel = "Normal"
                },
                colors = ButtonDefaults.buttonColors(containerColor = honeyYellow),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text("RUN AI ANALYSIS & SAVE LOG", color = darkBrown, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Card(colors = CardDefaults.cardColors(containerColor = lightCream)) {
                Text(
                    text = analysisResult.text,
                    color = Color(analysisResult.colorLong),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
fun HarvestTab(viewModel: MadhuViewModel) {
    val logs by viewModel.allLogs.collectAsState(initial = emptyList())
    val totalHarvest = logs.sumOf { it.harvestAmountKg.toDouble() }.toFloat()

    // Group the harvests by Year
    val yearlyHarvests = logs
        .filter { it.harvestAmountKg > 0 }
        .groupBy { it.date }
        .mapValues { entry -> entry.value.sumOf { it.harvestAmountKg.toDouble() }.toFloat() }
        .toList()
        .sortedBy { it.first }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Year-over-Year Harvest Tracker", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = darkBrown)
        Text("Total Honey Extracted: ${totalHarvest}kg", color = Color.Gray)

        Spacer(modifier = Modifier.height(30.dp))

        if (yearlyHarvests.isEmpty()) {
            Text("No logs saved yet. Go to Inspect tab and add a harvest amount!", color = darkBrown)
        } else {
            yearlyHarvests.forEach { (year, amount) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                ) {
                    Text(text = year, fontWeight = FontWeight.Bold, modifier = Modifier.width(80.dp))

                    Box(modifier = Modifier.height(24.dp).weight(1f)) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((amount / 150f).coerceAtMost(1f)) // Scaled to look good up to 150kg total per year
                                .clip(RoundedCornerShape(4.dp))
                                .background(honeyYellow)
                        )
                    }
                    Text(text = "${amount}kg", modifier = Modifier.padding(start = 8.dp), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun FloraTab() {
    val floraList = listOf(
        Flora("Mustard", "Jan - Feb", "High Nectar, Good Pollen"),
        Flora("Sunflower", "Mar - May", "High Nectar, Excellent Pollen"),
        Flora("Eucalyptus", "All Year", "High Nectar, Low Pollen"),
        Flora("Coriander", "Nov - Dec", "Medium Nectar, Distinct Flavor")
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Local Flora Calendar", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = darkBrown)
        Text("Guide bees to blooming crops.", color = Color.Gray)
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn {
            items(floraList) { flora ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(flora.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = darkBrown)
                        Text("Blooming: ${flora.season}", color = successGreen, fontWeight = FontWeight.SemiBold)
                        Text(flora.benefits, color = Color.DarkGray)
                    }
                }
            }
        }
    }
}

data class Flora(val name: String, val season: String, val benefits: String)