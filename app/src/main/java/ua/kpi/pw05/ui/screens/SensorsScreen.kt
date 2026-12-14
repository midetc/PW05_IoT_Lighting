package ua.kpi.pw05.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ua.kpi.pw05.sensors.SensorKind
import ua.kpi.pw05.sensors.SensorThresholds
import ua.kpi.pw05.sensors.SortMode
import ua.kpi.pw05.ui.SensorsViewModel
import ua.kpi.pw05.ui.components.LightLevelBar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SensorsScreen(
    viewModel: SensorsViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val readings = viewModel.visibleReadings()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sensor panel") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Hardware: light=${state.hasHardwareLight}, accel=${state.hasHardwareAccel}",
                    color = MaterialTheme.colorScheme.onBackground.copy(0.6f)
                )
                Spacer(Modifier.height(8.dp))
                LightLevelBar(lux = state.snapshot.lightLux)
            }
            item {
                Text("Visible sensors", fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    SensorKind.entries.forEach { kind ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = kind in state.enabledSensors,
                                onCheckedChange = { viewModel.toggleSensor(kind) }
                            )
                            Text(kind.title)
                        }
                    }
                }
            }
            item {
                Text("Sort", fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SortMode.entries.forEach { mode ->
                        FilterChip(
                            selected = state.sortMode == mode,
                            onClick = { viewModel.setSortMode(mode) },
                            label = { Text(mode.name.lowercase().replace('_', ' ')) }
                        )
                    }
                }
            }
            item {
                Text(
                    "Value filter: ${"%.0f".format(state.minFilter)} … ${"%.0f".format(state.maxFilter)}",
                    fontWeight = FontWeight.SemiBold
                )
                Text("Min")
                Slider(
                    value = state.minFilter,
                    onValueChange = { viewModel.setFilterRange(it, state.maxFilter) },
                    valueRange = 0f..500f
                )
                Text("Max")
                Slider(
                    value = state.maxFilter,
                    onValueChange = { viewModel.setFilterRange(state.minFilter, it) },
                    valueRange = 1f..1000f
                )
            }
            item {
                Text("Alert thresholds", fontWeight = FontWeight.SemiBold)
                ThresholdSliders(state.thresholds, viewModel::setThresholds)
            }
            item {
                Text("Live table", fontWeight = FontWeight.SemiBold)
            }
            items(readings, key = { it.kind }) { reading ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(reading.kind.title, fontWeight = FontWeight.Medium)
                            Text(reading.kind.unit, color = MaterialTheme.colorScheme.onSurface.copy(0.55f))
                        }
                        Text("%.2f".format(reading.value), fontWeight = FontWeight.Bold)
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun ThresholdSliders(
    thresholds: SensorThresholds,
    onChange: (SensorThresholds) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Light max: ${"%.0f".format(thresholds.lightMax)} lx")
        Slider(
            value = thresholds.lightMax,
            onValueChange = { onChange(thresholds.copy(lightMax = it)) },
            valueRange = 100f..2000f
        )
        Text("Accel max: ${"%.1f".format(thresholds.accelMax)} m/s²")
        Slider(
            value = thresholds.accelMax,
            onValueChange = { onChange(thresholds.copy(accelMax = it)) },
            valueRange = 8f..25f
        )
        Text("Temp max: ${"%.0f".format(thresholds.tempMax)} °C")
        Slider(
            value = thresholds.tempMax,
            onValueChange = { onChange(thresholds.copy(tempMax = it)) },
            valueRange = 25f..70f
        )
        Text("Current max: ${"%.1f".format(thresholds.currentMax)} A")
        Slider(
            value = thresholds.currentMax,
            onValueChange = { onChange(thresholds.copy(currentMax = it)) },
            valueRange = 1f..8f
        )
        Text("Voltage max: ${"%.0f".format(thresholds.voltageMax)} V")
        Slider(
            value = thresholds.voltageMax,
            onValueChange = { onChange(thresholds.copy(voltageMax = it)) },
            valueRange = 220f..260f
        )
    }
}
