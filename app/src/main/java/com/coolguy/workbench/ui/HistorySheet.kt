package com.coolguy.workbench.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.coolguy.workbench.data.AppData
import com.coolguy.workbench.data.WaterLogic

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorySheet(data: AppData, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Text("全部记录", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            val entries = data.days.entries.sortedByDescending { it.key }
            if (entries.isEmpty()) {
                Text("还没有记录", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(24.dp))
            } else {
                Text(
                    "最长连续 ${WaterLogic.bestStreak(data.days)} 天",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 480.dp)) {
                    items(entries) { entry ->
                        val day = entry.value
                        val met = WaterLogic.isGoalMet(day)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(entry.key)
                            Text(
                                "${if (met) "✓" else "✗"} ${day.records.size} 杯 · " +
                                    "${WaterLogic.totalMl(day)} / ${day.goalMl} ml",
                            )
                        }
                        HorizontalDivider()
                    }
                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }
}
