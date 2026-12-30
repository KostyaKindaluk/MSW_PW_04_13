package com.example.pw_04_13.data

import java.io.IOException
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.shareIn

data class GasReading(
    val number: Int,
    val value: Double
)

class BiogasSensors {
    fun getTemperatureFlow(): Flow<Double> = flow {
        while (true) {
            if (Random.nextInt(12) == 0) {
                throw IOException("Датчик температури не відповідає")
            }
            if (Random.nextInt(8) == 0) {
                emit(-999.0)
            } else {
                emit(Random.nextDouble(34.0, 41.0))
            }
            delay(1000)
        }
    }

    fun getForecastFlow(): Flow<Double> = flow {
        while (true) {
            emit(Random.nextDouble(95.0, 105.0))
            delay(5000)
        }
    }

    fun getGasFlow(scope: CoroutineScope): SharedFlow<GasReading> = flow {
        var number = 0
        while (true) {
            number++
            emit(GasReading(number, Random.nextDouble(80.0, 120.0)))
            delay(1000)
        }
    }.shareIn(scope, SharingStarted.Eagerly, replay = 1)
}
