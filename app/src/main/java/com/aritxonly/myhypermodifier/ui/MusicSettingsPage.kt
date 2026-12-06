package com.aritxonly.myhypermodifier

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable

@Composable
internal fun MusicSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
) = SettingsScrollPage(padding, onScroll) {
    SettingsSection(topLabel = "Mi Music") {
        SettingsSwitchItem(
            label = "Плавающая панель с матовым стеклом",
            supportingText = "Адаптировано только для телефонной версии с 5 вкладками; нажатия и переключение страниц работают штатно",
            checked = settings.miMusicFloatingNavigationEnabled,
            onCheckedChange = {
                update(settings.copy(miMusicFloatingNavigationEnabled = it))
            },
        )
    }
    SettingsSection(topLabel = "Информация об адаптации") {
        SettingItem("Протестированная версия", "4.48.0.1")
        SettingItem("Вкладки", "Обзор · Аудиокниги · Бесплатно · Бонусы · Профиль")
        SettingItem(
            "Ограничения макета",
            "Активируется только при наличии 5-вкладочной нижней панели на смартфоне; 3-вкладочный макет для планшетов не затрагивается",
        )
        SettingItem(
            "Источник иконок",
            "Считывает стандартные иконки Mi Music с сохранением состояний выбора, цвета и значков уведомлений",
        )
    }
}
