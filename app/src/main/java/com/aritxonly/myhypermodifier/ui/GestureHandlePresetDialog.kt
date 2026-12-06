package com.aritxonly.myhypermodifier

import android.content.ClipData
import android.content.ClipboardManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme

internal enum class GestureHandlePresetDialogMode { Import, Export }

@Composable
internal fun GestureHandlePresetDialog(
    settings: ModifierSettings,
    mode: GestureHandlePresetDialogMode,
    onDismiss: () -> Unit,
    onImport: (ModifierSettings) -> Unit,
) {
    val context = LocalContext.current
    val coroutine = rememberCoroutineScope()
    val isImport = mode == GestureHandlePresetDialogMode.Import
    var json by rememberSaveable(mode) {
        mutableStateOf(if (isImport) "" else GestureHandlePresetJson.export(settings))
    }
    var reading by remember { mutableStateOf(false) }
    var fileError by remember { mutableStateOf<String?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }
    val imported = remember(json, isImport) { if (isImport) GestureHandlePresetJson.parse(json) else null }
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) coroutine.launch {
            reading = true
            fileError = null
            try {
                val text = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { reader ->
                        val buffer = CharArray(GestureHandlePresetJson.MAX_LENGTH + 1)
                        var count = 0
                        while (count < buffer.size) {
                            val read = reader.read(buffer, count, buffer.size - count)
                            if (read < 0) break
                            count += read
                        }
                        require(count <= GestureHandlePresetJson.MAX_LENGTH)
                        String(buffer, 0, count)
                    } ?: error("Cannot open file")
                }
                json = text
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                fileError = "Не удалось прочитать файл или его содержимое слишком велико."
            } finally {
                reading = false
            }
        }
    }
    val fileSaver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) coroutine.launch {
            reading = true
            fileError = null
            feedback = null
            try {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri, "wt")?.bufferedWriter(Charsets.UTF_8)?.use {
                        it.write(json)
                    } ?: error("Cannot save file")
                }
                feedback = "Файл JSON сохранён."
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                fileError = "Не удалось сохранить файл JSON."
            } finally {
                reading = false
            }
        }
    }
    DeadlinerMiuixDialog(
        true,
        if (isImport) "Импорт пресета JSON" else "Экспорт пресета JSON",
        if (isImport) "Заменить пресет индикатора жестов и настройки приложений." else null,
        onDismiss,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TextField(
                value = json,
                onValueChange = { json = it; fileError = null },
                modifier = Modifier.fillMaxWidth().height(220.dp),
                label = if (isImport) "Вставьте JSON" else "JSON",
                singleLine = false,
                maxLines = Int.MAX_VALUE,
                readOnly = reading || !isImport,
            )
            val message = when {
                reading -> if (isImport) "Чтение…" else "Сохранение…"
                fileError != null -> fileError
                feedback != null -> feedback
                isImport && json.isNotBlank() && imported == null -> "Неверный формат JSON, тип пресета или режим приложения."
                imported != null -> "${gestureHandlePresetLabel(imported.preset)} · ${imported.apps.size} настроек приложений"
                else -> null
            }
            message?.let {
                Text(
                    it,
                    style = MiuixTheme.textStyles.footnote1,
                    color = if (fileError != null || (isImport && json.isNotBlank() && imported == null))
                        MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
            TextButton(
                if (isImport) "Выбрать файл JSON" else "Сохранить файл JSON",
                {
                    if (isImport) filePicker.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
                    else fileSaver.launch("gesture-handle-preset.json")
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !reading,
            )
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton("Отмена", onDismiss, Modifier.weight(1f))
                Button(
                    onClick = {
                        if (isImport) imported?.let { onImport(it.applyTo(settings)) }
                        else {
                            context.getSystemService(ClipboardManager::class.java)
                                .setPrimaryClip(ClipData.newPlainText("Gesture handle preset", json))
                            feedback = "JSON скопирован."
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = !reading && (!isImport || (imported != null && fileError == null)),
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) { Text(if (isImport) "Импорт" else "Копировать JSON") }
            }
        }
    }
}
