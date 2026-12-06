package com.aritxonly.myhypermodifier

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun CompatibilitySettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
) = SettingsScrollPage(padding, onScroll) {
    val context = LocalContext.current
    val diagnostics = rememberHookDiagnostics()
    var autoClean by remember(context) { mutableStateOf(HookDiagnosticStore.autoClean(context)) }
    val features = remember(diagnostics) { HookDiagnosticPolicy.latestFeatures(diagnostics) }
    val (failures, recoveredFailures) = remember(diagnostics) { HookDiagnosticPolicy.errorGroups(diagnostics) }
    fun copyError(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Лог ошибок Hook", text))
        android.widget.Toast.makeText(context, "Лог ошибок скопирован", android.widget.Toast.LENGTH_SHORT).show()
    }
    HookErrorLogSection("Лог ошибок Hook", failures, ::copyError)
    SettingsSection(topLabel = "Восстановление модуля") {
        SettingsSwitchItem(
            "Включить Hook модуля", "Вступит в силу после перезагрузки устройства, настройки сохранятся",
            settings.moduleHooksEnabled,
            { update(settings.copy(moduleHooksEnabled = it)) },
        )
        SettingsSwitchItem(
            "Режим совместимости SystemUI", "Пропускать Hook системного интерфейса, перезапустите SystemUI для применения",
            settings.systemUiCompatibilityMode,
            { update(settings.copy(systemUiCompatibilityMode = it)) },
            enabled = settings.moduleHooksEnabled,
        )
    }
    SettingsSection(topLabel = "Автовосстановление") {
        Text(
            "Если SystemUI перезапустится 3 раза подряд в течение 20 секунд, модуль автоматически перейдёт в режим совместимости (ручные перезапуски тоже учитываются). Защита активна до ручного сброса.",
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            style = MiuixTheme.textStyles.footnote1,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        )
        NavigationSettingItem(
            "Повторить попытку Hook SystemUI", "Отключить режим совместимости и перезапустить проверку после перезагрузки SystemUI",
            enabled = settings.moduleHooksEnabled,
            onClick = {
                update(settings.copy(
                    systemUiCompatibilityMode = false,
                    systemUiRetryGeneration = settings.systemUiRetryGeneration + 1,
                ))
            },
        )
    }
    HookErrorLogSection("Восстановленный лог ошибок Hook", recoveredFailures, ::copyError)
    SettingsSection(topLabel = "Доступность функций") {
        if (features.isEmpty()) {
            SettingItem("Ещё не проверено", "Перезапустите целевые приложения для проверки статуса установки функций")
        } else {
            Text(
                "Показывает последний результат установки каждой функции. «Установлено» означает, что точка входа Hook доступна, но фактический эффект нужно проверить в интерфейсе.",
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                style = MiuixTheme.textStyles.footnote1,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
            )
            features.forEach { item ->
                SettingItem(
                    "${item.feature} · ${if (item.warning) "Недоступно" else "Установлено"}",
                    "${formatDiagnosticTime(item.time)} · ${item.packageName}" +
                        if (item.warning) "\n${item.detail}" else "",
                )
            }
        }
    }
    SettingsSection(topLabel = "Лог инжекта") {
        SettingsSwitchItem(
            "Автоочистка логов", "Хранить за последние 7 дней, не более 120 записей",
            autoClean, {
                autoClean = it
                HookDiagnosticStore.setAutoClean(context, it)
            },
        )
        if (diagnostics.isEmpty()) {
            SettingItem("Логов пока нет", "")
        } else {
            NavigationSettingItem("Копировать лог", "", onClick = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Лог Hook MyHyperModifier",
                    diagnostics.joinToString("\n") { item ->
                        "${formatDiagnosticTime(item.time)} ${if (item.warning) "WARN" else "INFO"} " +
                            "${item.packageName} ${item.feature}: ${item.detail}"
                    }))
            })
            NavigationSettingItem("Очистить лог", "", onClick = { HookDiagnosticStore.clear(context) })
            diagnostics.forEach { item ->
                SettingItem(
                    "${if (item.warning) "Ошибка установки" else if (item.feature == "模块注入" || item.feature == "Инжект модуля") "Внедрено в процесс" else "Установлено"} · ${item.feature}",
                    "${formatDiagnosticTime(item.time)} · ${item.packageName}\n${item.detail}",
                )
            }
        }
    }
}

@Composable
private fun HookErrorLogSection(title: String, failures: List<HookDiagnostic>, copyError: (String) -> Unit) {
    if (failures.isNotEmpty()) SettingsSection(topLabel = title) {
        NavigationSettingItem("Копировать все ошибки", "${failures.size} шт.", onClick = {
            copyError(failures.joinToString("\n") { "${formatDiagnosticTime(it.time)} ${it.packageName} ${it.feature}: ${it.detail}" })
        })
        failures.forEach { item ->
            val log = "${formatDiagnosticTime(item.time)} · ${item.packageName}\n${item.detail}"
            androidx.compose.foundation.text.selection.SelectionContainer {
                SettingItem(item.feature, log, onClick = { copyError("${item.feature}\n$log") })
            }
        }
    }
}

@Composable
internal fun rememberHookDiagnostics(): List<HookDiagnostic> {
    val context = LocalContext.current
    var diagnostics by remember(context) { mutableStateOf(HookDiagnosticStore.events(context)) }
    DisposableEffect(context) {
        val prefs = context.getSharedPreferences(HookDiagnosticStore.PREFS, Context.MODE_PRIVATE)
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == null || key == "events" || key == "auto_clean") {
                diagnostics = HookDiagnosticStore.events(context)
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return diagnostics
}

private fun formatDiagnosticTime(time: Long): String =
    SimpleDateFormat("MM-dd HH:mm:ss", Locale.getDefault()).format(Date(time))
