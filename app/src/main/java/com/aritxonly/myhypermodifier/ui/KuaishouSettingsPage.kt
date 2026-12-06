package com.aritxonly.myhypermodifier

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable

@Composable
internal fun KuaishouSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
    lite: Boolean = false,
) = SettingsScrollPage(padding, onScroll) {
        if (!lite) SettingsSection(topLabel = "Kuaishou") {
        SettingsSwitchItem(
            "Плавающая панель с матовым стеклом",
            "Сохранить стандартный порядок вкладок, навигацию и индикацию выбора",
            settings.kuaishouFloatingNavigationEnabled,
            { update(settings.copy(kuaishouFloatingNavigationEnabled = it)) },
        )
    }
    if (lite) SettingsSection(topLabel = "Kuaishou Lite") {
        SettingsSwitchItem(
            "Плавающая панель с матовым стеклом",
            "Сохранить стандартный порядок вкладок, навигацию и индикацию выбора",
            settings.kuaishouLiteFloatingNavigationEnabled,
            { update(settings.copy(kuaishouLiteFloatingNavigationEnabled = it)) },
        )
    }
    SettingsSection(topLabel = "Совместимость") {
        if (!lite) SettingItem("Поддерживаемая версия Kuaishou", "14.8.10.50114")
        if (lite) SettingItem("Поддерживаемая версия Kuaishou Lite", "14.9.10.11957")
        SettingItem("Первый запуск", "Выберите нужное приложение в LSPosed, принудительно остановите его и откройте заново.")
    }
}
