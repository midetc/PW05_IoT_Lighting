package ua.kpi.pw05.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.kpi.pw05.notify.LightingNotifier
import ua.kpi.pw05.sensors.PhoneSensorRepository
import ua.kpi.pw05.sensors.SensorKind
import ua.kpi.pw05.sensors.SensorReading
import ua.kpi.pw05.sensors.SensorSnapshot
import ua.kpi.pw05.sensors.SensorThresholds
import ua.kpi.pw05.sensors.SortMode

data class SensorsUiState(
    val snapshot: SensorSnapshot = SensorSnapshot(),
    val enabledSensors: Set<SensorKind> = SensorKind.entries.toSet(),
    val thresholds: SensorThresholds = SensorThresholds(),
    val sortMode: SortMode = SortMode.BY_NAME,
    val minFilter: Float = 0f,
    val maxFilter: Float = 1000f,
    val history: List<SensorReading> = emptyList(),
    val powerHistoryKw: List<Float> = emptyList(),
    val luxHistory: List<Float> = emptyList(),
    val lastAlert: String? = null,
    val notificationsEnabled: Boolean = true,
    val hasHardwareLight: Boolean = false,
    val hasHardwareAccel: Boolean = false
)

class SensorsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PhoneSensorRepository(application)
    private val notifier = LightingNotifier(application)

    private val _state = MutableStateFlow(
        SensorsUiState(
            hasHardwareLight = repository.hasLight,
            hasHardwareAccel = repository.hasAccel
        )
    )
    val state: StateFlow<SensorsUiState> = _state.asStateFlow()

    private val lastAlertAt = mutableMapOf<SensorKind, Long>()
    private var pushJob: Job? = null

    init {
        viewModelScope.launch {
            repository.snapshotFlow().collect { snap ->
                val stamped = snap.copy(
                    history = (_state.value.history + snap.readings()).takeLast(120)
                )
                val luxHist = (_state.value.luxHistory + snap.lightLux).takeLast(40)
                val power = (snap.voltageV * snap.currentA / 1000f)
                val powerHist = (_state.value.powerHistoryKw + power).takeLast(40)
                _state.update {
                    it.copy(
                        snapshot = stamped,
                        history = stamped.history,
                        luxHistory = luxHist,
                        powerHistoryKw = powerHist
                    )
                }
                checkThresholds(stamped)
            }
        }
    }

    fun toggleSensor(kind: SensorKind) {
        _state.update { current ->
            val next = current.enabledSensors.toMutableSet()
            if (!next.add(kind)) next.remove(kind)
            current.copy(enabledSensors = next)
        }
    }

    fun setThresholds(thresholds: SensorThresholds) {
        _state.update { it.copy(thresholds = thresholds) }
    }

    fun setSortMode(mode: SortMode) {
        _state.update { it.copy(sortMode = mode) }
    }

    fun setFilterRange(min: Float, max: Float) {
        _state.update { it.copy(minFilter = min, maxFilter = max.coerceAtLeast(min)) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        _state.update { it.copy(notificationsEnabled = enabled) }
    }

    fun sendDemoLocalAlert() {
        notifier.showLocalAlert(
            "IoT Lighting local alert",
            "Manual test: lamp circuit check for hallway zone."
        )
        _state.update { it.copy(lastAlert = "Local notification sent") }
    }

    fun sendDemoPush() {
        notifier.showPushStyle(
            "Push: lighting schedule",
            "Night mode starts in 10 minutes. Brightness will drop to 35%."
        )
        _state.update { it.copy(lastAlert = "Simulated push delivered") }
    }

    fun startScheduledPushDemo() {
        pushJob?.cancel()
        pushJob = viewModelScope.launch {
            delay(4000)
            notifier.showPushStyle(
                "Push: energy peak",
                "Lighting load is rising. Consider dimming lobby fixtures."
            )
            _state.update { it.copy(lastAlert = "Delayed push delivered") }
        }
    }

    fun visibleReadings(): List<SensorReading> {
        val s = _state.value
        return s.snapshot.readings()
            .filter { it.kind in s.enabledSensors }
            .filter { it.value in s.minFilter..s.maxFilter }
            .let { list ->
                when (s.sortMode) {
                    SortMode.BY_NAME -> list.sortedBy { it.kind.title }
                    SortMode.BY_VALUE_ASC -> list.sortedBy { it.value }
                    SortMode.BY_VALUE_DESC -> list.sortedByDescending { it.value }
                }
            }
    }

    private fun checkThresholds(snap: SensorSnapshot) {
        if (!_state.value.notificationsEnabled) return
        val t = _state.value.thresholds
        val now = System.currentTimeMillis()
        fun maybeAlert(kind: SensorKind, value: Float, limit: Float, label: String) {
            if (value <= limit) return
            val prev = lastAlertAt[kind] ?: 0L
            if (now - prev < 12_000) return
            lastAlertAt[kind] = now
            val msg = "$label = ${"%.1f".format(value)} (limit ${"%.1f".format(limit)})"
            notifier.showLocalAlert("Threshold exceeded", msg)
            _state.update { it.copy(lastAlert = msg) }
        }
        maybeAlert(SensorKind.LIGHT, snap.lightLux, t.lightMax, "Light")
        maybeAlert(SensorKind.ACCEL, snap.accelMagnitude, t.accelMax, "Accelerometer")
        maybeAlert(SensorKind.TEMP, snap.temperatureC, t.tempMax, "Temperature")
        maybeAlert(SensorKind.CURRENT, snap.currentA, t.currentMax, "Current")
        maybeAlert(SensorKind.VOLTAGE, snap.voltageV, t.voltageMax, "Voltage")
    }
}
