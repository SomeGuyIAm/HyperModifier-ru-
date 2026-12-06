package com.aritxonly.myhypermodifier

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable

@Composable
internal fun EcommerceSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
    onlyPackage: String? = null,
) = SettingsScrollPage(padding, onScroll) {
        SettingsSection(topLabel = "Покупки и сервисы") {
        if (onlyPackage == null || onlyPackage == ModuleScopePackage.PINDUODUO) SettingsSwitchItem(
            "Pinduoduo",
            "Сохранить стандартные вкладки, иконки, значки уведомлений и навигацию",
            settings.pinduoduoFloatingNavigationEnabled,
            { update(settings.copy(pinduoduoFloatingNavigationEnabled = it)) },
        )
        if (onlyPackage == null || onlyPackage == ModuleScopePackage.TAOBAO) SettingsSwitchItem(
            "Taobao",
            "Использовать официальный обработчик нажатий TBFragmentTabHost",
            settings.taobaoFloatingNavigationEnabled,
            { update(settings.copy(taobaoFloatingNavigationEnabled = it)) },
        )
        if (onlyPackage == null || onlyPackage == ModuleScopePackage.JINGDONG) SettingsSwitchItem(
            "JD.com",
            "Использовать официальный обработчик нажатий NavigationGroup",
            settings.jingdongFloatingNavigationEnabled,
            { update(settings.copy(jingdongFloatingNavigationEnabled = it)) },
        )
        if (onlyPackage == null || onlyPackage == ModuleScopePackage.XIANYU) SettingsSwitchItem(
            "Xianyu (Idle Fish)",
            "Сохранить вкладки «Главная», «Рядом», «Публикация», «Сообщения» и «Профиль»",
            settings.xianyuFloatingNavigationEnabled,
            { update(settings.copy(xianyuFloatingNavigationEnabled = it)) },
        )
        if (onlyPackage == null || onlyPackage == ModuleScopePackage.DOUYIN_MALL) SettingsSwitchItem(
            "Douyin Mall",
            "Адаптация под нижнюю панель вкладок, совместимо с навигацией магазина",
            settings.douyinMallFloatingNavigationEnabled,
            { update(settings.copy(douyinMallFloatingNavigationEnabled = it)) },
        )
        if (onlyPackage == null || onlyPackage == ModuleScopePackage.CAINIAO) SettingsSwitchItem(
            "Cainiao",
            "Использовать официальный обработчик нажатий NavigationView",
            settings.cainiaoFloatingNavigationEnabled,
            { update(settings.copy(cainiaoFloatingNavigationEnabled = it)) },
        )
    }
    SettingsSection(topLabel = "Инструкция") {
        SettingItem("Первый запуск", "Выберите нужное приложение в LSPosed, принудительно остановите его и откройте заново.")
        SettingItem("Поддерживаемые версии", "Pinduoduo 8.23.0, Taobao 10.65.10, JD.com 15.7.50, Xianyu 7.28.10, Douyin Mall 40.1.0, Cainiao 8.11.508")
        SettingItem("Изменения в обновлениях", "Если после обновления приложения нижняя панель скроется или изменится, модуль попытается найти её заново.")
    }
}
