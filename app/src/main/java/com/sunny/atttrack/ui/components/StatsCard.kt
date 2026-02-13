package com.sunny.Attrack.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sunny.Attrack.data.GlobalStats

@Composable
fun StatsCard(stats: GlobalStats?) {
    val percentage = if (stats != null && stats.totalLectures > 0) {
        (stats.totalAttended * 100) / stats.totalLectures
    } else 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Overall Attendance", style = MaterialTheme.typography.titleMedium)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text(
                    text = "$percentage%",
                    style = MaterialTheme.typography.headlineLarge,
                    color = if (percentage < 75) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Total: ${stats?.totalLectures ?: 0}", style = MaterialTheme.typography.bodySmall)
                    Text(text = "Attended: ${stats?.totalAttended ?: 0}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}