package com.example.pw_04_13.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw_04_13.components.CurrentDataPanel
import com.example.pw_04_13.components.ErrorMessage
import com.example.pw_04_13.components.HistoryItem
import com.example.pw_04_13.components.InfoRow
import com.example.pw_04_13.components.ScreenTitle
import com.example.pw_04_13.components.SectionTitle
import com.example.pw_04_13.viewmodel.MonitoringViewModel

@Composable
fun MonitoringScreen(modifier: Modifier = Modifier, viewModel: MonitoringViewModel = viewModel()) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isLargeScreen = maxWidth > 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            ScreenTitle("Моніторинг у реальному часі")

            if (isLargeScreen) {
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        CurrentPanel(viewModel)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        HistoryPanel(viewModel)
                    }
                }
            } else {
                CurrentPanel(viewModel)
                HistoryPanel(viewModel)
            }
        }
    }
}

@Composable
private fun CurrentPanel(viewModel: MonitoringViewModel) {
    val isRunning by viewModel.isRunning.collectAsState()
    val currentData by viewModel.currentData.collectAsState()
    val gasReadingNumber by viewModel.gasReadingNumber.collectAsState()
    val reconnectCount by viewModel.reconnectCount.collectAsState()
    val message by viewModel.message.collectAsState()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = { viewModel.startMonitoring() },
            enabled = !isRunning,
            modifier = Modifier.weight(1f)
        ) {
            Text("Запустити")
        }
        OutlinedButton(
            onClick = { viewModel.stopMonitoring() },
            enabled = isRunning,
            modifier = Modifier.weight(1f)
        ) {
            Text("Зупинити")
        }
    }

    message?.let { ErrorMessage(it) }
    CurrentDataPanel(currentData)
    InfoRow("Значень датчика газу:", "$gasReadingNumber")
    InfoRow("Повторних підключень:", "$reconnectCount")
}

@Composable
private fun HistoryPanel(viewModel: MonitoringViewModel) {
    val history by viewModel.history.collectAsState()

    SectionTitle("Останні значення")
    if (history.isEmpty()) {
        Text("Даних немає")
    }
    for (data in history) {
        HistoryItem(data)
    }
}
