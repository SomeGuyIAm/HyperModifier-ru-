package com.aritxonly.myhypermodifier

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable

@Composable
internal fun BilibiliSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
) = SettingsScrollPage(padding, onScroll) {
    val enabled = settings.bilibiliFloatingNavigationEnabled
    val visibleCount = listOf(
        settings.bilibiliHomeTabVisible, settings.bilibiliDynamicTabVisible,
        settings.bilibiliMallTabVisible, settings.bilibiliMineTabVisible, settings.bilibiliFollowTabVisible,
    ).count { it }
    SettingsSection(topLabel = "Bilibili") {
        SettingsSwitchItem(
            "Плавающая панель с матовым стеклом", "Иконки в системном стиле и отдельная кнопка публикации",
            enabled, { update(settings.copy(bilibiliFloatingNavigationEnabled = it)) },
        )
        SettingsSwitchItem(
            "Показывать значки уведомлений на нижней панели", "",
            settings.bilibiliNavigationBadgesEnabled,
            { update(settings.copy(bilibiliNavigationBadgesEnabled = it)) },
            enabled = enabled,
        )
    }
    SettingsSection(topLabel = "Разделы нижней панели") {
        SettingItem("Отображение вкладок", "Оставьте хотя бы одну вкладку; перезапустите Bilibili после изменения.")
        SettingsSwitchItem(
            "Главная", "", settings.bilibiliHomeTabVisible,
            { update(settings.copy(bilibiliHomeTabVisible = it)) },
            enabled = enabled && (!settings.bilibiliHomeTabVisible || visibleCount > 1),
        )
        SettingsSwitchItem(
            "Лента", "", settings.bilibiliDynamicTabVisible,
            { update(settings.copy(bilibiliDynamicTabVisible = it)) },
            enabled = enabled && (!settings.bilibiliDynamicTabVisible || visibleCount > 1),
        )
        SettingsSwitchItem(
            "Подписки", "Отображается как «Лента» на нижней панели", settings.bilibiliFollowTabVisible,
            { update(settings.copy(bilibiliFollowTabVisible = it)) },
            enabled = enabled && (!settings.bilibiliFollowTabVisible || visibleCount > 1),
        )
        SettingsSwitchItem(
            "Магазин", "", settings.bilibiliMallTabVisible,
            { update(settings.copy(bilibiliMallTabVisible = it)) },
            enabled = enabled && (!settings.bilibiliMallTabVisible || visibleCount > 1),
        )
        SettingsSwitchItem(
            "Профиль", "", settings.bilibiliMineTabVisible,
            { update(settings.copy(bilibiliMineTabVisible = it)) },
            enabled = enabled && (!settings.bilibiliMineTabVisible || visibleCount > 1),
        )
        SettingsSwitchItem(
            "Кнопка публикации", "Отдельная кнопка «+», открывающая стандартное меню публикации",
            settings.bilibiliPublishButtonVisible,
            { update(settings.copy(bilibiliPublishButtonVisible = it)) },
            enabled = enabled,
        )
    }
    SettingsSection(topLabel = "Совместимость") {
        SettingItem("Поддерживаемая версия", "9.13.0 · Официальная версия")
    }
}
