package com.aritxonly.myhypermodifier

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable

@Composable
internal fun AboutPhoneSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onOpenPhoneImage: () -> Unit,
    onScroll: (Float) -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    SettingsScrollPage(padding, onScroll) {
    SettingsSection {
        NavigationSettingItem("Пункты главного меню настроек", "", onClick = { context.openDetailSettings(SettingsDestination.HomeEntries) })
    }
    SettingsSection(topLabel = "Макет «О телефоне»") {
        SettingsSwitchItem(
            "Двойная карточка названия и памяти",
            "",
            settings.aboutPhoneCardsEnabled,
            { update(settings.copy(aboutPhoneCardsEnabled = it)) },
        )
    }
    SettingsSection {
        NavigationSettingItem("Изображение модели смартфона", "", onClick = onOpenPhoneImage)
    }
    SettingsSection {
        SettingItem("Сбросить по умолчанию", "", onClick = {
            update(settings.copy(aboutPhoneCardsEnabled = false,
                aboutPhoneImageSource = "auto", aboutPhoneCustomImage = "", aboutPhoneImageTransforms = "{}"))
        })
    }
}

}
