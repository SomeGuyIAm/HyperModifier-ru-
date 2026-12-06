package com.aritxonly.myhypermodifier

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun HyperMusicCoverFontHeightSetting(
    value: Float,
    onValueChange: (Float) -> Unit,
    enabled: Boolean,
    label: String = "Высота шрифта",
    defaultValue: Float = 28f,
    summary: String = "Нажмите для ввода значения (поддерживаются отрицательные и дробные числа); по умолчанию 28",
    inputSummary: String = "Введите исходное значение высоты шрифта (поддерживаются отрицательные и дробные числа). Фактическое начертание зависит от системного шрифта.",
    positiveOnly: Boolean = false,
) {
    var editing by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    NavigationSettingItem(
        title = "$label：$value",
        summary = summary,
        enabled = enabled,
        onClick = { draft = value.toString(); editing = true },
    )
    if (editing && enabled) {
        val parsed = draft.trim().toFloatOrNull()?.takeIf { it.isFinite() && (!positiveOnly || it > 0f) }
        DeadlinerMiuixDialog(
            show = true,
            title = label,
            summary = inputSummary,
            onDismissRequest = { editing = false },
        ) {
            Column(Modifier.fillMaxWidth()) {
                TextField(value = draft, onValueChange = { draft = it },
                    modifier = Modifier.fillMaxWidth(), label = label, singleLine = true)
                if (parsed == null) Text(if (positiveOnly) "Введите корректное число больше 0." else "Введите корректное конечное число.",
                    color = MiuixTheme.colorScheme.error,
                    style = MiuixTheme.textStyles.footnote1,
                    modifier = Modifier.padding(top = 8.dp))
                Row(Modifier.fillMaxWidth().padding(top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton("Сбросить ($defaultValue)", { draft = defaultValue.toString() }, modifier = Modifier.weight(1f))
                    Button(onClick = { parsed?.let(onValueChange); editing = false },
                        enabled = parsed != null, modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColorsPrimary()) { Text("Сохранить") }
                }
            }
        }
    }
}
