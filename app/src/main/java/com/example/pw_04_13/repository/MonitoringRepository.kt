package com.example.pw_04_13.repository

import com.example.pw_04_13.data.BiogasSensors
import com.example.pw_04_13.data.GasReading
import com.example.pw_04_13.data.MonitoringData
import com.example.pw_04_13.data.createMonitoringData
import com.example.pw_04_13.data.isValidTemperature
import com.example.pw_04_13.data.roundValue
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen

const val RECONNECT_DELAY = 2000L

class MonitoringRepository(private val sensors: BiogasSensors, scope: CoroutineScope) {
    val gasFlow: SharedFlow<GasReading> = sensors.getGasFlow(scope)

    @OptIn(FlowPreview::class)
    fun getMonitoringFlow(onError: (String) -> Unit): Flow<MonitoringData> {
        val temperature = sensors.getTemperatureFlow()
            .filter { isValidTemperature(it) }
            .map { roundValue(it) }
        val gas = gasFlow.map { roundValue(it.value) }
        val forecast = sensors.getForecastFlow().map { roundValue(it) }

        return combine(temperature, gas, forecast) { temperatureValue, gasValue, forecastValue ->
            createMonitoringData(temperatureValue, gasValue, forecastValue)
        }
            .debounce(100)
            .retryWhen { cause, _ ->
                if (cause is IOException) {
                    onError(cause.message ?: "Помилка датчика")
                    delay(RECONNECT_DELAY)
                    true
                } else {
                    false
                }
            }
    }
}
