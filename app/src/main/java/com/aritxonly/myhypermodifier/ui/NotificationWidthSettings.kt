package com.aritxonly.myhypermodifier

import androidx.compose.runtime.Composable
import top.yukonga.miuix.kmp.preference.WindowDropdownPreference

/** Shared controls; callers own the independent notification-center and lockscreen values. */
@Composable
internal fun NotificationWidthSettings(
    enabled: Boolean,
    mode: Int,
    width: Float,
    margin: Float,
    onEnabled: (Boolean) -> Unit,
    onMode: (Int) -> Unit,
    onWidth: (Float) -> Unit,
    onMargin: (Float) -> Unit,
) {
    val selected = NotificationWidthPolicy.mode(mode)
    SettingsSwitchItem("Своя ширина карточек уведомлений", "", enabled, onEnabled)
    WindowDropdownPreference(
        title = "Способ настройки",
        summary = if (selected == NotificationWidthPolicy.FIXED) "По центру, не превышает доступную ширину системы"
            else "Настройка отступов слева и справа в области уведомлений; при слишком больших отступах сохраняется минимальная ширина контента",
        items = listOf("Фиксированная ширина", "Настройка отступов"),
        selectedIndex = selected,
        onSelectedIndexChange = onMode,
        enabled = enabled,
    )
    if (selected == NotificationWidthPolicy.FIXED) {
        SettingsSliderItemWithLabel("Ширина карточки", width, NotificationWidthPolicy.MIN_DP..NotificationWidthPolicy.MAX_DP,
            onWidth, steps = 59, enabled = enabled)
    } else {
        SettingsSliderItemWithLabel("Боковые отступы (с каждой стороны)", margin, 0f..NotificationWidthPolicy.MAX_MARGIN_DP,
            onMargin, steps = 159, enabled = enabled)
    }
}
