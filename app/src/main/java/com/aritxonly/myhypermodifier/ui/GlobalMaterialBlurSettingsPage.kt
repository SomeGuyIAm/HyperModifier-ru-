package com.aritxonly.myhypermodifier

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** One settings owner for shared Glass buffers and whole-panel background effects. */
@Composable
internal fun GlobalMaterialBlurSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onOpenUnifiedGlass: () -> Unit,
    onScroll: (Float) -> Unit,
) = SettingsScrollPage(padding, onScroll) {
    SettingsSection {
        NavigationSettingItem(
            title = "Единый стеклянный материал",
            summary = when {
                settings.disableShadeGlassHooks -> "Модификация стеклянного материала отключена"
                settings.unifiedGlassEnabled -> "Включено"
                else -> ""
            },
            onClick = onOpenUnifiedGlass,
        )
    }
    SettingsSection(topLabel = "Размытие Glass") {
        SettingsSwitchItem(
            "Свой радиус размытия Glass",
            "",
            settings.globalGlassBlurEnabled,
            { update(settings.copy(globalGlassBlurEnabled = it)) },
            enabled = !settings.disableShadeGlassHooks,
        )
        if (settings.disableShadeGlassHooks) Text(
            "Модификация стеклянного материала отключена; её можно включить в разделе Уведомления / Центр управления.",
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            style = MiuixTheme.textStyles.footnote1,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        )
        SettingsSliderItemWithLabel(
            label = "Радиус размытия Glass",
            value = settings.shadeCardGlassBlurRadius,
            valueRange = 0f..ShadeCardGlassPolicy.MAX_GLASS_BLUR_RADIUS.toFloat(),
            onValueChange = { update(settings.copy(shadeCardGlassBlurRadius = it)) },
            steps = 99,
            enabled = settings.globalGlassBlurEnabled && !settings.disableShadeGlassHooks,
            valueText = { "${it.toInt()} px" },
        )
        Text(
            "Действует в пределах выбранной области применения (Scope); 0 px отключает размытие.",
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            style = MiuixTheme.textStyles.footnote1,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        )
    }
    SettingsSection(topLabel = "Материал фона") {
        SettingsSliderItemWithLabel(
            label = "Глобальное размытие фона",
            value = settings.globalBackgroundBlurPercent,
            valueRange = 0f..200f,
            onValueChange = { update(settings.copy(globalBackgroundBlurPercent = it)) },
            steps = 199,
            valueText = { "${it.toInt()}%" },
        )
        Text(
            "100% — системное значение по умолчанию; вступит в силу при повторном открытии панели.",
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            style = MiuixTheme.textStyles.footnote1,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        )
        SettingsSwitchItem(
            "Отключить масштабирование фона",
            "Центр уведомлений и Центр управления",
            settings.shadeBackgroundScaleDisabled,
            { update(settings.copy(shadeBackgroundScaleDisabled = it)) },
        )
        SettingsSwitchItem(
            "Своё затемнение фона",
            "Центр уведомлений, Центр управления и MiLink (Device Center)",
            settings.globalBackgroundDimEnabled,
            { update(settings.copy(globalBackgroundDimEnabled = it)) },
        )
        SettingsSliderItemWithLabel(
            label = "Степень затемнения фона",
            value = settings.globalBackgroundDimPercent,
            valueRange = 0f..100f,
            onValueChange = { update(settings.copy(globalBackgroundDimPercent = it)) },
            steps = 99,
            enabled = settings.globalBackgroundDimEnabled,
            valueText = { "${it.toInt()}%" },
        )
        Text(
            "0% — без затемнения, 100% — полностью чёрный фон.",
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            style = MiuixTheme.textStyles.footnote1,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        )
    }
}

@Composable
internal fun GlobalMaterialBlurEntry(settings: ModifierSettings, onOpen: () -> Unit) {
    val glass = when {
        settings.disableShadeGlassHooks -> "Glass отключён"
        settings.globalGlassBlurEnabled -> "Glass: ${settings.shadeCardGlassBlurRadius.toInt()} px"
        else -> "Glass: системный"
    }
    SettingsSection {
        NavigationSettingItem(
            title = "Глобальный стеклянный материал и размытие",
            summary = "Единые оптические параметры: ${if (settings.unifiedGlassEnabled && !settings.disableShadeGlassHooks) "вкл." else "выкл."}; $glass; размытие фона: ${settings.globalBackgroundBlurPercent.toInt()}%",
            onClick = onOpen,
        )
    }
}
