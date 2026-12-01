package com.coolguy.health.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.coolguy.health.data.Settings
import com.coolguy.health.data.WaterLogic
import com.coolguy.health.reminder.exactAlarmsAllowed
import com.coolguy.health.reminder.notificationsAllowed
import com.coolguy.health.reminder.openExactAlarmSettings
import com.coolguy.health.reminder.openNotificationSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: Settings,
    pausedToday: Boolean,
    onDismiss: () -> Unit,
    onSave: (Int, Int) -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onTogglePauseToday: (Boolean) -> Unit,
) {
    var goalText by remember { mutableStateOf(settings.goalMl.toString()) }
    var cupText by remember { mutableStateOf(settings.cupMl.toString()) }
    val goal = goalText.toIntOrNull()
    val cup = cupText.toIntOrNull()
    val error = WaterLogic.settingsError(goal, cup)
    val goalValid = goal != null && goal in WaterLogic.MIN_GOAL_ML..WaterLogic.MAX_GOAL_ML
    val cupValid = cup != null && cup in WaterLogic.MIN_CUP_ML..WaterLogic.MAX_CUP_ML

    val context = LocalContext.current
    // Permission state can change in system settings; refresh when coming back.
    var notificationsOk by remember { mutableStateOf(notificationsAllowed(context)) }
    var exactOk by remember { mutableStateOf(exactAlarmsAllowed(context)) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsOk = notificationsAllowed(context)
                exactOk = exactAlarmsAllowed(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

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
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text("提醒", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("微休息提醒", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "工作日 9:45–17:15，共 7 次",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = settings.reminderEnabled, onCheckedChange = onToggleReminder)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("今天暂停", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "次日自动恢复",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = pausedToday,
                    onCheckedChange = onTogglePauseToday,
                    enabled = settings.reminderEnabled,
                )
            }
            PermissionRow(
                label = "通知权限",
                ok = notificationsOk,
                okText = "已开启",
                badText = "未开启",
                onOpen = { openNotificationSettings(context) },
            )
            PermissionRow(
                label = "精确闹钟",
                ok = exactOk,
                okText = "已授权",
                badText = "未授权（可能延迟十几分钟）",
                onOpen = { openExactAlarmSettings(context) },
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PermissionRow(
    label: String,
    ok: Boolean,
    okText: String,
    badText: String,
    onOpen: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        if (ok) {
            Text(
                okText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    badText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
                TextButton(onClick = onOpen) { Text("去开启") }
            }
        }
    }
}
