package com.coolguy.workbench.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.coolguy.workbench.data.Settings
import com.coolguy.workbench.data.WaterLogic

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: Settings,
    onDismiss: () -> Unit,
    onSave: (Int, Int) -> Unit,
) {
    var goalText by remember { mutableStateOf(settings.goalMl.toString()) }
    var cupText by remember { mutableStateOf(settings.cupMl.toString()) }
    val goal = goalText.toIntOrNull()
    val cup = cupText.toIntOrNull()
    val error = WaterLogic.settingsError(goal, cup)
    val goalValid = goal != null && goal in WaterLogic.MIN_GOAL_ML..WaterLogic.MAX_GOAL_ML
    val cupValid = cup != null && cup in WaterLogic.MIN_CUP_ML..WaterLogic.MAX_CUP_ML

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("设置", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = goalText,
                onValueChange = { goalText = it },
                label = { Text("每日目标（ml）") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = goalText.isNotEmpty() && !goalValid,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = cupText,
                onValueChange = { cupText = it },
                label = { Text("每杯（ml）") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = cupText.isNotEmpty() && !cupValid,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                error ?: "修改当天生效，历史日期保留原设置",
                style = MaterialTheme.typography.bodySmall,
                color = if (error != null) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            Button(
                onClick = { onSave(goal!!, cup!!) },
                enabled = error == null,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("保存")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
