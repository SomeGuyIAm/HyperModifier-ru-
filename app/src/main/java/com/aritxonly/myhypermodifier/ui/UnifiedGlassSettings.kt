package com.aritxonly.myhypermodifier

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun UnifiedGlassSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
) = SettingsScrollPage(padding, onScroll) {
    UnifiedGlassSettings(settings, update)
}

/** Shares the existing material slider and exact-value dialog, without exposing color slots. */
@Composable
private fun UnifiedGlassSettings(settings: ModifierSettings, update: (ModifierSettings) -> Unit) {
    var selectingBase by remember { mutableStateOf(false) }
    var target by remember { mutableStateOf<HeadsUpGlassParameterTarget?>(null) }
    val scope = GlassParameterScope.Unified
    val indices = remember { UnifiedGlassPolicy.indices() }
    SettingsSection(topLabel = "Единый стеклянный материал") {
        SettingsSwitchItem(
            "Единые оптические параметры",
            "Общие настройки краёв, отражения и преломления",
            settings.unifiedGlassEnabled,
            { update(settings.copy(unifiedGlassEnabled = it)) },
            enabled = !settings.disableShadeGlassHooks,
        )
        NavigationSettingItem(
            title = "Загрузить основу из существующего материала",
            summary = "Загружает только параметры без автоматического включения",
            enabled = !settings.disableShadeGlassHooks,
            onClick = { selectingBase = true },
        )
        Text(
            "Поддерживается только нативный Glass. Имеет приоритет над отдельными настройками, сохраняя цвета и прозрачность; при отключении возвращаются исходные параметры.",
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            style = MiuixTheme.textStyles.footnote1,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        )
    }
    val values = scope.values(settings, false)
    SettingsSection(topLabel = "Оптические параметры") {
        indices.forEach { index ->
            HeadsUpGlassSliderItem(
                index = index,
                value = values[index],
                enabled = scope.enabled(settings),
                onValueChange = { value ->
                    val next = scope.values(settings, false)
                    next[index] = value
                    update(scope.setParameters(settings, false, next))
                },
                onEdit = { target = HeadsUpGlassParameterTarget(false, index) },
                scope = scope,
            )
        }
    }
    if (selectingBase) {
        DeadlinerMiuixDialog(
            show = true,
            title = "Выбор базового материала",
            summary = "Заменяет текущие оптические параметры; источник не обязательно должен быть активен",
            onDismissRequest = { selectingBase = false },
        ) {
            fun load(values: FloatArray) {
                update(scope.setParameters(settings, false, values))
                selectingBase = false
            }
            NavigationSettingItem("Системный профиль карточек уведомлений", "", onClick = { load(ShadeCardGlassPolicy.defaults()) })
            NavigationSettingItem("Центр уведомлений / управления · Сохранённый", "", onClick = { load(GlassParameterScope.ShadeCards.values(settings, false)) })
            NavigationSettingItem("Всплывающие уведомления · Сохранённый (светлый)", "", onClick = { load(GlassParameterScope.HeadsUp.values(settings, false)) })
            NavigationSettingItem("Всплывающие уведомления · Сохранённый (тёмный)", "", onClick = { load(GlassParameterScope.HeadsUp.values(settings, true)) })
        }
    }
    HeadsUpGlassParameterDialog(
        target = target,
        settings = settings,
        onDismissRequest = { target = null },
        onSave = { update(it); target = null },
        scope = scope,
    )
}
