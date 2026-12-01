package com.coolguy.health.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coolguy.health.data.BpLogic
import com.coolguy.health.data.BpReading
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val BP_TIME_FMT = DateTimeFormatter.ofPattern("HH:mm")
private val BP_DATE_FMT = DateTimeFormatter.ofPattern("M月d日 HH:mm")

@Composable
fun BpCard(readings: List<BpReading>, today: LocalDate, onOpen: () -> Unit) {
    val latest = BpLogic.latest(readings)
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("血压", style = MaterialTheme.typography.titleMedium)
                if (latest == null) {
                    Text(
                        "尚无记录",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(
                        "${latest.systolic}/${latest.diastolic}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        readingTimeLabel(latest.atEpochMs, today) +
                            (latest.heartRate?.let { " · 心率 $it" } ?: ""),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Button(onClick = onOpen) { Text("记录") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BpSheet(
    readings: List<BpReading>,
    today: LocalDate,
    onDismiss: () -> Unit,
    onSave: (Int, Int, Int?) -> Unit,
    onDelete: (Long) -> Unit,
) {
    var systolicText by remember { mutableStateOf("") }
    var diastolicText by remember { mutableStateOf("") }
    var heartRateText by remember { mutableStateOf("") }
    val systolic = systolicText.toIntOrNull()
    val diastolic = diastolicText.toIntOrNull()
    val heartRate = heartRateText.toIntOrNull()
    val heartRateInvalid = heartRateText.isNotBlank() && heartRate == null
    val error = BpLogic.readingError(systolic, diastolic, heartRate)
    val anyFilled = systolicText.isNotBlank() || diastolicText.isNotBlank() || heartRateText.isNotBlank()

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("血压记录", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = systolicText,
                    onValueChange = { systolicText = it },
                    label = { Text("收缩压") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = systolicText.isNotBlank() && systolic == null,
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = diastolicText,
                    onValueChange = { diastolicText = it },
                    label = { Text("舒张压") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = diastolicText.isNotBlank() && diastolic == null,
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }
            OutlinedTextField(
                value = heartRateText,
                onValueChange = { heartRateText = it },
                label = { Text("心率（选填）") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = heartRateInvalid,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                (if (anyFilled) error else null) ?: "收缩压 / 舒张压必填，自动记录当前时间",
                style = MaterialTheme.typography.bodySmall,
                color = if (anyFilled && (error != null || heartRateInvalid)) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            Button(
                onClick = {
                    onSave(systolic!!, diastolic!!, heartRate)
                    systolicText = ""
                    diastolicText = ""
                    heartRateText = ""
                },
                enabled = error == null && !heartRateInvalid,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("保存")
            }
            if (readings.isNotEmpty()) {
                HorizontalDivider()
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(readings.sortedByDescending { it.atEpochMs }, key = { it.atEpochMs }) { reading ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${reading.systolic}/${reading.diastolic}",
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                Text(
                                    readingTimeLabel(reading.atEpochMs, today) +
                                        (reading.heartRate?.let { " · 心率 $it" } ?: ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TextButton(onClick = { onDelete(reading.atEpochMs) }) { Text("删除") }
                        }
                        HorizontalDivider()
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

private fun readingTimeLabel(epochMs: Long, today: LocalDate): String {
    val dateTime = Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault())
    return when (dateTime.toLocalDate()) {
        today -> "今天 ${dateTime.format(BP_TIME_FMT)}"
        today.minusDays(1) -> "昨天 ${dateTime.format(BP_TIME_FMT)}"
        else -> dateTime.format(BP_DATE_FMT)
    }
}
