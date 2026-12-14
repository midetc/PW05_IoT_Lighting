package ua.kpi.pw05.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ua.kpi.pw05.ui.SensorsViewModel
import ua.kpi.pw05.ui.components.LightLevelBar
import ua.kpi.pw05.ui.components.SensorChip
import ua.kpi.pw05.ui.components.SensorGauge

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ComponentsScreen(
    viewModel: SensorsViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snap = state.snapshot

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Custom widgets") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                "Reusable Compose components for lighting sensors",
                color = MaterialTheme.colorScheme.onBackground.copy(0.7f)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SensorGauge(
                    label = "Light",
                    value = snap.lightLux,
                    maxValue = 1000f,
                    unit = "lx",
                    accent = Color(0xFFF5A623)
                )
                SensorGauge(
                    label = "Current",
                    value = snap.currentA,
                    maxValue = 6f,
                    unit = "A",
                    accent = Color(0xFF4ECDC4)
                )
                SensorGauge(
                    label = "Voltage",
                    value = snap.voltageV,
                    maxValue = 250f,
                    unit = "V",
                    accent = Color(0xFF1B3A4B)
                )
                SensorGauge(
                    label = "Temp",
                    value = snap.temperatureC,
                    maxValue = 60f,
                    unit = "°C",
                    accent = Color(0xFFE74C3C)
                )
            }
            Spacer(Modifier.height(4.dp))
            LightLevelBar(lux = snap.lightLux)
            Text("Status chips", fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SensorChip("Accel", "%.2f".format(snap.accelMagnitude), true)
                SensorChip("Power", "%.2f kW".format(snap.voltageV * snap.currentA / 1000f), true)
                SensorChip(
                    "Alert",
                    if (state.lastAlert != null) "armed" else "idle",
                    state.notificationsEnabled
                )
            }
        }
    }
}
