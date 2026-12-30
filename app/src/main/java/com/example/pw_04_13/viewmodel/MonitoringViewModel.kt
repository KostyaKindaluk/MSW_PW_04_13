package com.example.pw_04_13.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pw_04_13.data.BiogasSensors
import com.example.pw_04_13.data.MonitoringData
import com.example.pw_04_13.repository.MonitoringRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

const val HISTORY_SIZE = 10

class MonitoringViewModel : ViewModel() {
    private val repository = MonitoringRepository(BiogasSensors(), viewModelScope)
    private var monitoringJob: Job? = null

    val gasReadingNumber: StateFlow<Int> = repository.gasFlow
        .map { it.number }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _currentData = MutableStateFlow<MonitoringData?>(null)
    val currentData: StateFlow<MonitoringData?> = _currentData.asStateFlow()

    private val _history = MutableStateFlow<List<MonitoringData>>(emptyList())
    val history: StateFlow<List<MonitoringData>> = _history.asStateFlow()

    private val _reconnectCount = MutableStateFlow(0)
    val reconnectCount: StateFlow<Int> = _reconnectCount.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun startMonitoring() {
        if (_isRunning.value) return
        _isRunning.value = true
        _message.value = null
        monitoringJob = viewModelScope.launch {
            repository.getMonitoringFlow { error -> onSensorError(error) }
                .catch { error ->
                    _message.value = "Моніторинг зупинено: ${error.message}"
                    _isRunning.value = false
                }
                .collect { data ->
                    _message.value = null
                    _currentData.value = data
                    _history.value = (listOf(data) + _history.value).take(HISTORY_SIZE)
                }
        }
    }

    fun stopMonitoring() {
        monitoringJob?.cancel()
        _isRunning.value = false
        _message.value = null
    }

    private fun onSensorError(error: String) {
        _reconnectCount.value += 1
        _message.value = "$error. Повторне підключення..."
    }
}
