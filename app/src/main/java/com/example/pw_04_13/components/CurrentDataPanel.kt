package com.example.pw_04_13.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pw_04_13.data.MonitoringData

@Composable
fun CurrentDataPanel(data: MonitoringData?) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Поточні показники", fontWeight = FontWeight.Bold)
            if (data == null) {
                Text("Очікування даних...")
            } else {
                InfoRow("Температура:", "${data.temperature} °C")
                InfoRow("Вихід газу (датчик):", "${data.gasFlow} м³/год")
                InfoRow("Вихід газу (прогноз):", "${data.forecast} м³/год")
                InfoRow("Відхилення від прогнозу:", String.format("%.1f %%", data.difference))
                InfoRow("Стан процесу:", data.status)
            }
        }
    }
}
