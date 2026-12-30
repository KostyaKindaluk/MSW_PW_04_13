package com.example.pw_04_13.data

data class MonitoringData(
    val temperature: Double,
    val gasFlow: Double,
    val forecast: Double,
    val difference: Double,
    val status: String,
    val time: Long
)

fun isValidTemperature(value: Double): Boolean {
    return value in 0.0..80.0
}

fun roundValue(value: Double): Double {
    return Math.round(value * 10) / 10.0
}

fun getProcessStatus(temperature: Double): String {
    return if (temperature in 35.0..40.0) "Норма" else "Відхилення"
}

fun createMonitoringData(temperature: Double, gasFlow: Double, forecast: Double): MonitoringData {
    return MonitoringData(
        temperature = temperature,
        gasFlow = gasFlow,
        forecast = forecast,
        difference = (gasFlow - forecast) / forecast * 100,
        status = getProcessStatus(temperature),
        time = System.currentTimeMillis()
    )
}
