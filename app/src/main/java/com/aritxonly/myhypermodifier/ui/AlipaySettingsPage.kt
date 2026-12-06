package com.aritxonly.myhypermodifier

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable

@Composable
internal fun AlipaySettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
) = SettingsScrollPage(padding, onScroll) {
    SettingsSection(topLabel = "Alipay · Классический режим") {
        SettingsSwitchItem(
            "Плавающая панель с эффектом матового стекла", "Сохранить оригинальные иконки и цвета",
            settings.alipayFloatingNavigationEnabled,
            { update(settings.copy(alipayFloatingNavigationEnabled = it)) },
        )
    }
    SettingsSection(topLabel = "Совместимость") {
        SettingItem("Поддерживаемая версия", "12.12.36.8000 (классический режим, требует проверки на устройстве)")
        SettingItem("Первый запуск", "Выберите Alipay в области применения LSPosed и перезапустите приложение")
    }
}
