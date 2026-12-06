package com.aritxonly.myhypermodifier

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.runtime.Composable
import top.yukonga.miuix.kmp.preference.WindowDropdownPreference

@Composable
internal fun KeyShortcutSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
) = SettingsScrollPage(padding, onScroll) {
    val actions = listOf(KeyShortcutActions.STOCK, KeyShortcutActions.WALLET,
        KeyShortcutActions.MEMORY, KeyShortcutActions.SCREEN, KeyShortcutActions.NONE)
    val labels = listOf("По умолчанию", "Кошелёк (Mi Pay)", "Память XiaoAi", "Распознавание экрана XiaoAi", "Нет")
    SettingsSection {
        WindowDropdownPreference(
            title = "Громкость + и кнопка питания",
            summary = "Одновременное нажатие",
            items = labels,
            selectedIndex = actions.indexOf(KeyShortcutActions.normalize(settings.volumeUpPowerAction)),
            onSelectedIndexChange = { update(settings.copy(volumeUpPowerAction = actions[it])) },
        )
        WindowDropdownPreference(
            title = "Двойное нажатие кнопки питания",
            summary = "",
            items = labels,
            selectedIndex = actions.indexOf(KeyShortcutActions.normalize(settings.doublePowerAction)),
            onSelectedIndexChange = { update(settings.copy(doublePowerAction = actions[it])) },
        )
        Text(
            "Требуются области «Система Android» (System Framework) и Super XiaoAi в LSPosed; после первого включения перезагрузите телефон.",
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            style = MiuixTheme.textStyles.footnote1,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        )
    }
}
