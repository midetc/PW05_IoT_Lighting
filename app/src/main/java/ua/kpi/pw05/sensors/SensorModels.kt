package ua.kpi.pw05.sensors

enum class SensorKind(val title: String, val unit: String) {
    LIGHT("Ambient light", "lx"),
    ACCEL("Accelerometer", "m/s²"),
    TEMP("Mapped temperature", "°C"),
    CURRENT("Mapped current", "A"),
    VOLTAGE("Mapped voltage", "V")
}

data class SensorReading(
    val kind: SensorKind,
    val value: Float,
    val timestamp: Long = System.currentTimeMillis()
)

data class SensorThresholds(
    val lightMax: Float = 800f,
    val accelMax: Float = 12f,
    val tempMax: Float = 45f,
    val currentMax: Float = 4.5f,
    val voltageMax: Float = 240f
)

enum class SortMode {
    BY_NAME,
    BY_VALUE_ASC,
    BY_VALUE_DESC
}

data class SensorSnapshot(
    val lightLux: Float = 0f,
    val accelMagnitude: Float = 0f,
    val temperatureC: Float = 22f,
    val currentA: Float = 0.8f,
    val voltageV: Float = 220f,
    val history: List<SensorReading> = emptyList()
) {
    fun readings(): List<SensorReading> {
        val now = System.currentTimeMillis()
        return listOf(
            SensorReading(SensorKind.LIGHT, lightLux, now),
            SensorReading(SensorKind.ACCEL, accelMagnitude, now),
            SensorReading(SensorKind.TEMP, temperatureC, now),
            SensorReading(SensorKind.CURRENT, currentA, now),
            SensorReading(SensorKind.VOLTAGE, voltageV, now)
        )
    }
}
