package com.aritxonly.myhypermodifier

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.TextButton

@Composable
internal fun ModuleSettingsSection(containerAlpha: Float, onSettingsRestored: () -> Unit, deviceModeContent: @Composable () -> Unit = {}) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    var hidden by remember { mutableStateOf(ModuleLauncher.isHidden(context)) }
    var busy by remember { mutableStateOf(false) }
    var confirmHide by remember { mutableStateOf(false) }
    var pendingRestore by remember { mutableStateOf<Map<String, Any>?>(null) }
    fun runOperation(success: String, operation: suspend () -> Unit) {
        if (busy) return
        busy = true
        scope.launch {
            try {
                withContext(Dispatchers.IO) { operation() }
                Toast.makeText(context, success, Toast.LENGTH_LONG).show()
            } catch (error: Exception) {
                if (error is kotlinx.coroutines.CancellationException) throw error
                Toast.makeText(context, error.message ?: "Ошибка операции", Toast.LENGTH_LONG).show()
            } finally { busy = false }
        }
    }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) runOperation("Настройки сохранены в резервную копию") {
            val encoded = SettingsBackupCodec.encode(ModifierSettingsStore.backupValues(appContext))
            checkNotNull(appContext.contentResolver.openOutputStream(uri, "wt")) { "Не удалось открыть файл резервной копии" }
                .bufferedWriter(Charsets.UTF_8).use { it.write(encoded) }
        }
    }
    val restore = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && !busy) {
            busy = true
            scope.launch {
                try {
                    val values = withContext(Dispatchers.IO) {
                        val bytes = checkNotNull(appContext.contentResolver.openInputStream(uri)) { "Не удалось открыть файл резервной копии" }
                            .use { it.readNBytes(SettingsBackupCodec.MAX_BYTES + 1) }
                        require(bytes.size <= SettingsBackupCodec.MAX_BYTES) { "Файл резервной копии слишком велик" }
                        SettingsBackupCodec.decode(bytes.toString(Charsets.UTF_8), ModifierSettingsStore.backupSchema())
                    }
                    pendingRestore = values
                } catch (error: Exception) {
                    if (error is kotlinx.coroutines.CancellationException) throw error
                    Toast.makeText(context, error.message ?: "Не удалось прочитать резервную копию", Toast.LENGTH_LONG).show()
                } finally { busy = false }
            }
        }
    }
    SettingsSection(topLabel = "Настройки модуля", containerAlpha = containerAlpha) {
        deviceModeContent()
        SettingsSwitchItem("Скрыть иконку с рабочего стола", "Можно открыть через LSPosed или набрав *#*#${ModuleLauncher.CODE}#*#* в звонилке", hidden, { checked ->
            if (checked) confirmHide = true else runOperation("Иконка на рабочем столе отображается") {
                ModuleLauncher.setHidden(appContext, false)
                withContext(Dispatchers.Main) { hidden = false }
            }
        }, enabled = !busy)
        SettingItem("Резервное копирование настроек", if (busy) "Обработка…" else "Включая пользовательские изображения", enabled = !busy,
            onClick = { export.launch("HyperModifier-${BuildConfig.VERSION_NAME}.json") })
        SettingItem("Восстановление настроек", "Перезаписать параметры из резервной копии", enabled = !busy,
            onClick = { restore.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) })
    }
    if (confirmHide) DeadlinerMiuixDialog(true, "Скрыть иконку с рабочего стола", "После скрытия модуль можно будет открыть через LSPosed или набрав *#*#${ModuleLauncher.CODE}#*#* в приложении «Телефон».", { confirmHide = false }) {
        Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton("Отмена", { confirmHide = false }, modifier = Modifier.weight(1f))
            TextButton("Скрыть", {
                confirmHide = false
                runOperation("Иконка скрыта с рабочего стола") {
                    ModuleLauncher.setHidden(appContext, true)
                    withContext(Dispatchers.Main) { hidden = true }
                }
            }, modifier = Modifier.weight(1f))
        }
    }
    pendingRestore?.let { values ->
        DeadlinerMiuixDialog(true, "Восстановление настроек", "Будет перезаписано параметров: ${values.size}. Для некоторых функций потребуется перезапуск соответствующих приложений.", { pendingRestore = null }) {
            Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton("Отмена", { pendingRestore = null }, modifier = Modifier.weight(1f))
                TextButton("Восстановить", {
                    pendingRestore = null
                    runOperation("Настройки восстановлены; перезапустите нужные приложения из области применения (Scope)") {
                        ModifierSettingsStore.restoreBackup(appContext, values)
                        withContext(Dispatchers.Main) { onSettingsRestored() }
                    }
                }, modifier = Modifier.weight(1f))
            }
        }
    }
}
