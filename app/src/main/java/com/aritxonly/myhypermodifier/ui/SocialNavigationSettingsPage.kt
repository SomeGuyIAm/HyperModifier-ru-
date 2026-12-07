package com.aritxonly.myhypermodifier

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable

@Composable
internal fun SocialNavigationSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
    onlyPackage: String? = null,
) = SettingsScrollPage(padding, onScroll) {
    if (onlyPackage == null || onlyPackage == ModuleScopePackage.WECHAT) SettingsSection(topLabel = "微信") {
        SettingsSwitchItem(
            if (onlyPackage == null || onlyPackage == ModuleScopePackage.WECHAT) SettingsSection(topLabel = "WeChat") {
        SettingsSwitchItem(
            "Плавающая панель с матовым стеклом",
            "Сохранить стандартные названия вкладок WeChat, навигацию и счётчики непрочитанного",
            settings.wechatFloatingNavigationEnabled,
            { update(settings.copy(wechatFloatingNavigationEnabled = it)) },
        )
        SettingsSwitchItem(
            "Показывать значки уведомлений на нижней панели",
            "",
            settings.wechatNavigationBadgesEnabled,
            { update(settings.copy(wechatNavigationBadgesEnabled = it)) },
            enabled = settings.wechatFloatingNavigationEnabled,
        )
    }
    if (onlyPackage == null || onlyPackage == ModuleScopePackage.QQ) SettingsSection(topLabel = "QQ") {
        SettingsSwitchItem(
            "Разделение экрана 4:6 на внутреннем дисплее складных устройств",
            "Меняет только стандартное разделение внутреннего экрана QQ на 40% слева и 60% справа, сохраняя системное определение сгиба; адаптировано для QQ 9.3.75",
            settings.qqFoldSplitRatioEnabled,
            { update(settings.copy(qqFoldSplitRatioEnabled = it)) },
        )
        SettingsSwitchItem(
            "Полноэкранная нижняя безопасная зона на складных устройствах",
            "Использует стандартный нижний отступ и растягивание фона QQ, сохраняя подъём вкладок и поля ввода; при переключении перезагружает главный экран QQ, адаптировано для 9.3.75",
            settings.qqFoldNavigationImmersionEnabled,
            { update(settings.copy(qqFoldNavigationImmersionEnabled = it)) },
        )
        SettingsSwitchItem(
            "Плавающая панель с матовым стеклом",
            "Заменяет только QQTabWidget, сохраняя содержимое страниц и стандартную индикацию выбора",
            settings.qqFloatingNavigationEnabled,
            { update(settings.copy(qqFloatingNavigationEnabled = it)) },
        )
        SettingsSwitchItem(
            "Показывать значки уведомлений на нижней панели",
            "",
            settings.qqNavigationBadgesEnabled,
            { update(settings.copy(qqNavigationBadgesEnabled = it)) },
            enabled = settings.qqFloatingNavigationEnabled,
        )
    }
    SettingsSection(topLabel = "Анимация переключения") {
        SettingItem(
            "Прерываемое быстрое переключение",
            "Все плавающие панели с матовым стеклом принимают следующее нажатие ещё до завершения анимации индикатора, сохраняя текущую инерцию",
        )
    }
    SettingsSection(topLabel = "Совместимость") {
        SettingItem("Поддерживаемая версия WeChat", "8.0.78")
        SettingItem("Поддерживаемая версия QQ (плавающая панель)", "9.1.25")
        SettingItem("Поддерживаемая версия QQ (разделение экрана)", "9.3.75 (16580)")
    }
}
