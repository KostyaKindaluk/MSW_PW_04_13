package com.example.pw_04_13.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pw_04_13.data.MonitoringData
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryItem(data: MonitoringData) {
    val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Row(modifier = Modifier.padding(8.dp)) {
            Text(timeFormat.format(Date(data.time)), fontSize = 12.sp, modifier = Modifier.weight(1f))
            Text("${data.temperature} °C", fontSize = 12.sp, modifier = Modifier.weight(1f))
            Text("${data.gasFlow} м³/год", fontSize = 12.sp, modifier = Modifier.weight(1.3f))
            Text(data.status, fontSize = 12.sp, modifier = Modifier.weight(1f))
        }
    }
}
