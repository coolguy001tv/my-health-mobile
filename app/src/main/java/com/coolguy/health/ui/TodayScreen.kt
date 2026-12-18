package com.coolguy.health.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coolguy.health.HealthViewModel
import com.coolguy.health.data.AppData
import com.coolguy.health.data.DayRecord
import com.coolguy.health.data.WaterLogic
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DATE_FMT = DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.CHINA)
private val TIME_FMT = DateTimeFormatter.ofPattern("HH:mm")
private val WEEKDAY = listOf("一", "二", "三", "四", "五", "六", "日")

@Composable
fun HealthApp(
    vm: HealthViewModel = viewModel(),
    navState: GuideNavState = GuideNavState(),
    onOpenGuide: () -> Unit = {},
    onBack: () -> Unit = {},
) {
    when (navState.screen) {
        AppScreen.Home -> HomeScreen(vm = vm, onOpenGuide = onOpenGuide)
        AppScreen.Guide -> MicroBreakGuideScreen(
            requestId = navState.guideRequestId,
            onBack = onBack,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(vm: HealthViewModel, onOpenGuide: () -> Unit) {
    val data by vm.data.collectAsState()
    val haptic = LocalHapticFeedback.current
    val snackbar = remember { SnackbarHostState() }
    var showSettings by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showBp by remember { mutableStateOf(false) }
    var ringCenter by remember { mutableStateOf<Offset?>(null) }
    val celebrate by vm.celebrate.collectAsState()

    var today by remember { mutableStateOf(LocalDate.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            today = LocalDate.now()
        }
    }

    val todayKey = WaterLogic.dateKey(today)
    val day = data.days[todayKey]
    val goalMl = day?.goalMl ?: data.settings.goalMl
    val cupMl = day?.cupMl ?: data.settings.cupMl
    val ml = day?.let(WaterLogic::totalMl) ?: 0
    val cupCount = day?.records?.size ?: 0
    LaunchedEffect(celebrate) {
        if (celebrate == 0) return@LaunchedEffect
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        snackbar.currentSnackbarData?.dismiss()
        snackbar.showSnackbar("今日已达标")
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("我的健康") },
                    actions = { TextButton(onClick = { showSettings = true }) { Text("设置") } },
                )
            },
            snackbarHost = { SnackbarHost(snackbar) },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(today.format(DATE_FMT), style = MaterialTheme.typography.titleMedium)
                MicroBreakGuideEntry(onClick = onOpenGuide)
                WaterCard(
                    ml = ml,
                    goalMl = goalMl,
                    cupMl = cupMl,
                    cupCount = cupCount,
                    lastDrinkAt = day?.records?.lastOrNull()?.atEpochMs,
                    onRingCenter = { ringCenter = it },
                    onAdd = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        vm.addCup()
                    },
                    onUndo = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        vm.removeLastCup()
                    },
                )
                BpCard(readings = data.readings, today = today, onOpen = { showBp = true })
                WeekStrip(
                    data = data,
                    today = today,
                    streak = WaterLogic.currentStreak(data.days, today),
                    onMore = { showHistory = true },
                )
            }
        }
        Confetti(trigger = celebrate, center = ringCenter, modifier = Modifier.fillMaxSize())
    }

    if (showSettings) {
        SettingsSheet(
            settings = data.settings,
            pausedToday = data.settings.pausedOn == todayKey,
            onDismiss = { showSettings = false },
            onSave = { goal, cup ->
                vm.saveSettings(goal, cup)
                showSettings = false
            },
            onToggleReminder = vm::setReminderEnabled,
            onTogglePauseToday = vm::setPausedToday,
        )
    }
    if (showHistory) {
        HistorySheet(data = data, onDismiss = { showHistory = false })
    }
    if (showBp) {
        BpSheet(
            readings = data.readings,
            today = today,
            onDismiss = { showBp = false },
            onSave = vm::saveReading,
            onDelete = vm::removeReading,
        )
    }
}

@Composable
private fun MicroBreakGuideEntry(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    "微休息动作指南",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    "收下巴、肩胛后缩的图文对照",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f),
                )
            }
            Text(
                "查看 ›",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun WaterCard(
    ml: Int,
    goalMl: Int,
    cupMl: Int,
    cupCount: Int,
    lastDrinkAt: Long?,
    onRingCenter: (Offset) -> Unit,
    onAdd: () -> Unit,
    onUndo: () -> Unit,
) {
    val fraction = if (goalMl > 0) (ml.toFloat() / goalMl).coerceIn(0f, 1f) else 0f
    val animatedFraction by animateFloatAsState(
        fraction,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "waterFraction",
    )
    val animatedMl by animateIntAsState(
        ml,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "waterMl",
    )
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.onGloballyPositioned {
                    onRingCenter(it.positionInRoot() + Offset(it.size.width / 2f, it.size.height / 2f))
                },
            ) {
                CircularProgressIndicator(
                    progress = { animatedFraction },
                    modifier = Modifier.size(200.dp),
                    strokeWidth = 10.dp,
                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                    strokeCap = StrokeCap.Round,
                    gapSize = 0.dp,
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "$animatedMl",
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 48.sp,
                    )
                    Text(
                        "/ $goalMl ml",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (ml >= goalMl) "$cupCount 杯 · 已达标" else "$cupCount 杯",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                                CircleShape,
                            )
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                    )
                }
            }
            Text(
                lastDrinkAt?.let { "上次喝水 ${formatTime(it)}" } ?: "今天还没喝",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onAdd,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            ) {
                Text("喝一杯 +1 · $cupMl ml", style = MaterialTheme.typography.titleMedium)
            }
            TextButton(onClick = onUndo, enabled = cupCount > 0) { Text("撤销上一杯") }
        }
    }
}

@Composable
private fun WeekStrip(data: AppData, today: LocalDate, streak: Int, onMore: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("最近 7 天", style = MaterialTheme.typography.titleMedium)
                Text(
                    "连续达标 $streak 天",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                TextButton(onClick = onMore) { Text("更多") }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                for (offset in 6 downTo 0) {
                    val date = today.minusDays(offset.toLong())
                    DayCell(
                        label = WEEKDAY[date.dayOfWeek.value - 1],
                        day = data.days[WaterLogic.dateKey(date)],
                    )
                }
            }
            Spacer(Modifier.height(0.dp))
        }
    }
}

@Composable
private fun DayCell(label: String, day: DayRecord?) {
    val colors = MaterialTheme.colorScheme
    val hasRecords = day != null
    val met = day != null && WaterLogic.isGoalMet(day)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (met) colors.primary else Color.Transparent)
                .border(
                    width = 1.dp,
                    color = when {
                        met -> Color.Transparent
                        hasRecords -> colors.primary
                        else -> colors.outlineVariant
                    },
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (day != null) {
                Text(
                    "${day.records.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (met) colors.onPrimary else colors.onSurface,
                )
            }
        }
    }
}

private fun formatTime(epochMs: Long): String =
    Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()).format(TIME_FMT)
