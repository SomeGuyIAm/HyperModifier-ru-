package com.aritxonly.myhypermodifier

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton

@Composable
internal fun PowerAnalysisSection(containerAlpha: Float) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    var visible by remember { mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    var state by remember { mutableStateOf(PowerAnalysisStore.state(context)) }
    var root by remember { mutableStateOf(PowerAnalysisStore.requestsRoot(context)) }
    var minutes by remember { mutableStateOf(15) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var report by remember { mutableStateOf<String?>(null) }
    var exportStart by rememberSaveable { mutableStateOf(0L) }
    var exportEnd by rememberSaveable { mutableStateOf(0L) }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        val selected = PowerAnalysisStore.state(context).copy(start = exportStart, end = exportEnd)
        exportStart = 0L
        if (uri != null && selected.start > 0) scope.launch {
            busy = true
            message = withContext(Dispatchers.IO) {
                runCatching {
                    checkNotNull(context.contentResolver.openOutputStream(uri)).use {
                        PowerAnalysisReport.export(context, selected, it)
                    }
                    "Отчёт экспортирован"
                }.getOrElse { "Ошибка экспорта: ${it.message}" }
            }
            busy = false
        }
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            visible = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(context, visible) {
        if (!visible) return@LaunchedEffect
        while (true) {
            now = System.currentTimeMillis()
            state = PowerAnalysisStore.state(context)
            if (state.due && !busy) {
                busy = true
                try {
                    message = withContext(Dispatchers.IO) {
                        runCatching { PowerAnalysisCollector.finish(context, state.start); null }
                            .getOrElse { "Ошибка завершения сбора данных: ${it.message}" }
                    }
                    state = PowerAnalysisStore.state(context)
                } finally {
                    busy = false
                }
            }
            delay(5_000)
        }
    }
    SettingsSection(topLabel = "Анализ производительности и энергопотребления", containerAlpha = containerAlpha) {
        SettingItem("Тест расхода заряда в режиме ожидания", when {
            state.due -> "Сбор итоговых данных…"
            state.active -> "Осталось около ${((state.end - now + 59_999) / 60_000).coerceAtLeast(0)} мин · замеров: ${state.count}\n${state.status}"
            state.start > 0 -> "Завершено · замеров: ${state.count}\n${state.status}"
            else -> "Анализ расхода заряда батареи и процессов-хостов, включая диагностику других модулей LSPosed."
        })
        if (!state.active) {
            NavigationSettingItem("Длительность замера", "$minutes мин · нажмите для переключения 15 / 30 мин",
                enabled = !busy, onClick = { minutes = if (minutes == 15) 30 else 15 })
            SettingsSwitchItem("Системная статистика (Root)", "Запросить Root после старта для чтения статистики CPU, пробуждений и батареи; при отказе собираются только базовые данные.",
                root, { root = it }, enabled = !busy)
        }
        NavigationSettingItem(if (state.active) "Завершить досрочно" else "Начать замер", "После подготовки выключите экран — замеры делаются в начале и в конце; завершение может быть отложено глубоким сном и выполнится при открытии этой страницы.",
            enabled = !busy && exportStart == 0L, onClick = {
                busy = true
                scope.launch {
                    message = withContext(Dispatchers.IO) {
                        runCatching {
                            if (state.active) PowerAnalysisCollector.finish(context, state.start, manual = true)
                            else PowerAnalysisStore.start(context, root, minutes)
                            null
                        }.getOrElse { "Ошибка операции: ${it.message}" }
                    }
                    state = PowerAnalysisStore.state(context)
                    busy = false
                }
            })
        if (state.start > 0) {
            NavigationSettingItem("Просмотреть отчёт", "Показывает начальный и конечный расход, долю глубокого сна и время работы экрана.", enabled = !busy, onClick = {
                busy = true
                scope.launch {
                    val result = withContext(Dispatchers.IO) { runCatching { PowerAnalysisReport.text(context, state) } }
                    report = result.getOrNull()
                    message = result.exceptionOrNull()?.let { "Ошибка чтения: ${it.message}" }
                    busy = false
                }
            })
            NavigationSettingItem("Экспорт отчёта и исходных данных", "Сохранить ZIP-архив в выбранную папку (включает данные об устройстве, список приложений и статистику батареи).", enabled = !busy && exportStart == 0L,
                onClick = { exportStart = state.start; exportEnd = state.end; exporter.launch("HyperModifier-power-${state.start}.zip") })
        }
        SettingItem("Область анализа", "Энергопотребление модулей обычно учитывается в процессах целевых приложений или SystemUI; для разделения влияния нескольких модулей в одном процессе отключайте их по очереди. Данные хранятся только локально (последние 3 замера).")
        message?.let { SettingItem("Результат операции", it) }
    }
    report?.let { text ->
        DeadlinerMiuixDialog(true, "Отчёт об энергопотреблении", null, { report = null }) {
            Text(text, modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()).padding(vertical = 12.dp))
            TextButton("Закрыть", { report = null })
        }
    }
}
