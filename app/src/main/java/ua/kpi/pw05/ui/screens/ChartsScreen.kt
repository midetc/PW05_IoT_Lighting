package ua.kpi.pw05.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import ua.kpi.pw05.sensors.SensorKind
import ua.kpi.pw05.ui.SensorsViewModel
import ua.kpi.pw05.ui.components.BarChart
import ua.kpi.pw05.ui.components.LineChart

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChartsScreen(
    viewModel: SensorsViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val power = state.snapshot.voltageV * state.snapshot.currentA / 1000f

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Charts") },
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "Energy and illuminance trends for the IoT lighting circuit",
                color = MaterialTheme.colorScheme.onBackground.copy(0.7f)
            )
            Text("Instant power: ${"%.3f".format(power)} kW", fontWeight = FontWeight.SemiBold)
            Text("Power history (kW)", fontWeight = FontWeight.Medium)
            LineChart(
                values = state.powerHistoryKw.ifEmpty { listOf(0.1f, 0.12f, 0.15f) },
                lineColor = Color(0xFF1B3A4B),
                fillColor = Color(0xFF4ECDC4).copy(alpha = 0.3f)
            )
            Spacer(Modifier.height(8.dp))
            Text("Illuminance history (lx)", fontWeight = FontWeight.Medium)
            BarChart(
                values = state.luxHistory.ifEmpty { listOf(120f, 180f, 220f, 160f) },
                barColor = Color(0xFFF5A623)
            )
            Spacer(Modifier.height(8.dp))
            Text("Mapped current samples (A)", fontWeight = FontWeight.Medium)
            LineChart(
                values = state.history
                    .filter { it.kind == SensorKind.CURRENT }
                    .map { it.value }
                    .ifEmpty { listOf(0.5f, 0.7f, 0.9f) },
                lineColor = Color(0xFFE67E22)
            )
        }
    }
}
