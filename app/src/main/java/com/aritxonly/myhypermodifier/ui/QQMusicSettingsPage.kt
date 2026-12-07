package com.aritxonly.myhypermodifier

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable

@Composable
internal fun QQMusicSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
) = SettingsScrollPage(padding, onScroll) {
        SettingsSection(topLabel = "QQ Music") {
        SettingsSwitchItem(
            "Плавающая панель с матовым стеклом",
            "Сохранить стандартный порядок вкладок, навигацию и индикацию выбора",
            settings.qqMusicFloatingNavigationEnabled,
            { update(settings.copy(qqMusicFloatingNavigationEnabled = it)) },
        )
        SettingItem("Поддерживаемая версия", "20.9.5.8")
        SettingItem("Область применения (Scope)", "Выберите QQ Music в LSPosed, принудительно остановите приложение и откройте заново.")
        }
}
