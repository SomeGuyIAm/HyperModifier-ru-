package com.aritxonly.myhypermodifier

import android.content.Context
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aritxonly.deadliner.ui.material.glass.DeadlinerGlassRecipes
import com.aritxonly.deadliner.ui.material.glass.LocalImmersiveTopBarEnabled
import com.aritxonly.deadliner.ui.material.glass.LocalTopBarButtonMaterialProgress
import com.aritxonly.deadliner.ui.material.glass.SoftGlassIconButton
import com.aritxonly.deadliner.ui.material.glass.SoftGlassSurface
import com.aritxonly.deadliner.ui.navigation.MiuixFloatingTabBar
import com.aritxonly.deadliner.ui.navigation.MiuixFloatingTabItem
import com.aritxonly.deadliner.ui.navigation.MiuixFloatingTabLayout
import com.aritxonly.deadliner.ui.navigation.floatingNavigationShadow
import com.aritxonly.deadliner.ui.theme.LocalAdvancedMaterialBackdrop
import com.aritxonly.deadliner.ui.theme.LocalAdvancedMaterialSpec
import com.kyant.shapes.Capsule
import java.util.concurrent.TimeUnit
import java.util.Locale
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.ChevronBackward
import top.yukonga.miuix.kmp.icon.extended.Contacts
import top.yukonga.miuix.kmp.icon.extended.Refresh
import top.yukonga.miuix.kmp.icon.extended.Reset
import top.yukonga.miuix.kmp.icon.extended.Settings
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.core.graphics.ColorUtils

@Composable
internal fun NotificationControlCenterSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onOpenCardGlassSettings: () -> Unit,
    onOpenGlobalMaterialBlur: () -> Unit,
    onScroll: (Float) -> Unit,
) = SettingsScrollPage(padding, onScroll) {
    SettingsSection(topLabel = "Совместимость материалов") {
        SettingsSwitchItem(
            "Отключить Hook стекла карточек",
            "Включите при конфликте с HyperLight или другими модулями материалов (требуется перезапуск SystemUI)",
            settings.disableShadeGlassHooks,
            { update(settings.copy(disableShadeGlassHooks = it)) },
        )
    }
    SettingsSection(topLabel = "Матовое стекло карточек") {
        NavigationSettingItem(
            title = "Матовое стекло карточек",
            summary = if (settings.disableShadeGlassHooks) "Hook стекла отключён" else "",
            onClick = onOpenCardGlassSettings,
        )
    }
    SettingsSection(topLabel = "Часы в Центре уведомлений") {
        SettingsSwitchItem(
            "Показывать секунды",
            "Независимо от отображения секунд в строке состояния",
            settings.notificationClockShowSeconds,
            { update(settings.copy(notificationClockShowSeconds = it)) },
        )
    }
    SettingsSection(topLabel = "Центр уведомлений") {
        NotificationWidthSettings(
            enabled = settings.notificationMaxWidthEnabled,
            mode = settings.notificationWidthMode,
            width = settings.notificationMaxWidth,
            margin = settings.notificationSideMargin,
            onEnabled = { update(settings.copy(notificationMaxWidthEnabled = it)) },
            onMode = { update(settings.copy(notificationWidthMode = it)) },
            onWidth = { update(settings.copy(notificationMaxWidth = it)) },
            onMargin = { update(settings.copy(notificationSideMargin = it)) },
        )
        SettingsSwitchItem("Скругление углов уведомлений", "", settings.notificationsEnabled, { update(settings.copy(notificationsEnabled = it)) })
        SettingsSliderItemWithLabel("Радиус скругления", settings.notificationRadius, 12f..48f, { update(settings.copy(notificationRadius = it)) }, steps = 17, enabled = settings.notificationsEnabled)
    }
    SettingsSection(topLabel = "Центр управления") {
        SettingsSwitchItem("Скругление углов Центра управления", "", settings.controlCenterEnabled, { update(settings.copy(controlCenterEnabled = it)) })
        SettingsSliderItemWithLabel("Радиус скругления", settings.controlCenterRadius, 12f..48f, { update(settings.copy(controlCenterRadius = it)) }, steps = 17, enabled = settings.controlCenterEnabled)
    }
    SettingsSection(topLabel = "Детальная настройка углов Центра управления") {
        SettingsSwitchItem(
            "Раздельное скругление",
            "",
            settings.advancedControlCenterCorners,
            { update(settings.copy(advancedControlCenterCorners = it)) },
            enabled = settings.controlCenterEnabled,
        )
        if (settings.advancedControlCenterCorners) {
            SettingsSliderItemWithLabel("Плитки быстрых настроек", settings.controlCenterTileRadius, 0f..64f, { update(settings.copy(controlCenterTileRadius = it)) }, steps = 63, enabled = settings.controlCenterEnabled)
            SettingsSliderItemWithLabel("Карточки (включая подменю)", settings.controlCenterCardRadius, 0f..64f, { update(settings.copy(controlCenterCardRadius = it)) }, steps = 63, enabled = settings.controlCenterEnabled)
            SettingsSliderItemWithLabel("Главные ползунки", settings.controlCenterSliderRadius, 0f..64f, { update(settings.copy(controlCenterSliderRadius = it)) }, steps = 63, enabled = settings.controlCenterEnabled)
            SettingsSliderItemWithLabel("Ползунки в детальном меню", settings.controlCenterDetailSliderRadius, 0f..64f, { update(settings.copy(controlCenterDetailSliderRadius = it)) }, steps = 63, enabled = settings.controlCenterEnabled)
            SettingsSliderItemWithLabel("Медиаплеер Центра управления", settings.controlCenterMediaRadius, 0f..64f, { update(settings.copy(controlCenterMediaRadius = it)) }, steps = 63, enabled = settings.controlCenterEnabled)
            SettingsSliderItemWithLabel("Внешние кнопки/входы", settings.controlCenterExternalEntryRadius, 0f..64f, { update(settings.copy(controlCenterExternalEntryRadius = it)) }, steps = 63, enabled = settings.controlCenterEnabled)
        }
    }
    SettingsSection(topLabel = "Xiaomi Interconnectivity (MiLink)") {
        SettingsSwitchItem(
            "Скругление карточек Центра устройств",
            "",
            settings.miLinkMainCardsEnabled,
            { update(settings.copy(miLinkMainCardsEnabled = it)) },
        )
        SettingsSliderItemWithLabel(
            "Радиус скругления",
            settings.miLinkMainCardRadius,
            0f..48f,
            { update(settings.copy(miLinkMainCardRadius = it)) },
            steps = 47,
            enabled = settings.miLinkMainCardsEnabled,
        )
    }
    GlobalMaterialBlurEntry(settings, onOpenGlobalMaterialBlur)
}

@Composable
internal fun HeadsUpNotificationsSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onOpenHeadsUpGlassSettings: () -> Unit,
    onOpenGlobalMaterialBlur: () -> Unit,
    onScroll: (Float) -> Unit,
) = SettingsScrollPage(padding, onScroll) {
    SettingsSection(topLabel = "Всплывающие уведомления (мини-окно)") {
        SettingsSwitchItem(
            "Скрыть нижнюю полосу-подсказку",
            "",
            settings.hideHeadsUpMiniBar,
            { update(settings.copy(hideHeadsUpMiniBar = it)) },
        )
        SettingsSwitchItem(
            "Свой нижний отступ мини-окна",
            "",
            settings.headsUpBottomMarginEnabled,
            { update(settings.copy(headsUpBottomMarginEnabled = it)) },
        )
        SettingsSliderItemWithLabel(
            label = "Нижний отступ содержимого уведомления",
            value = settings.headsUpBottomMarginDp,
            valueRange = 0f..32f,
            onValueChange = { update(settings.copy(headsUpBottomMarginDp = it)) },
            steps = 31,
            enabled = settings.headsUpBottomMarginEnabled,
            valueText = { "${it.toInt()} dp" },
        )
    }
    GlobalMaterialBlurEntry(settings, onOpenGlobalMaterialBlur)
    SettingsSection(topLabel = "Матовое стекло всплывающих уведомлений") {
        NavigationSettingItem(
            title = "Матовое стекло всплывающих уведомлений",
            summary = "",
            onClick = onOpenHeadsUpGlassSettings,
        )
    }
}

internal data class HeadsUpGlassParameterTarget(val dark: Boolean, val index: Int)
internal enum class HeadsUpGlassPresetDialogMode { Import, Export }

@Composable
internal fun HeadsUpGlassSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onOpenAdvanced: () -> Unit,
    onOpenGlobalMaterialBlur: () -> Unit,
    onOpenPresetDialog: (HeadsUpGlassPresetDialogMode) -> Unit,
    scope: GlassParameterScope = GlassParameterScope.HeadsUp,
    onScroll: (Float) -> Unit,
) = SettingsScrollPage(padding, onScroll) {
    SettingsSection(topLabel = "Режим работы") {
        SettingsSwitchItem(
            label = "Включить пользовательские параметры",
            supportingText = "",
            checked = scope.enabled(settings),
            onCheckedChange = { update(scope.setEnabled(settings, it)) },
            enabled = scope != GlassParameterScope.ShadeCards || !settings.disableShadeGlassHooks,
        )
    }
    SettingsSection(topLabel = "Пресеты") {
        val usingModulePreset = scope.enabled(settings) &&
            scope.serialized(settings, false) == HeadsUpGlassParameters.serialize(scope.defaults(false)) &&
            scope.serialized(settings, true) == HeadsUpGlassParameters.serialize(scope.defaults(true))
        val usingSystemPreset = !scope.enabled(settings)
        Text(
            when {
                usingModulePreset -> if (scope == GlassParameterScope.ShadeCards) "Текущий: базовый системный профиль, смещения параметров ещё не добавлены." else "Текущие параметры: по умолчанию от модуля. Применяются раздельно для светлой и тёмной тем."
                usingSystemPreset -> if (scope == GlassParameterScope.ShadeCards && settings.disableShadeGlassHooks) "Текущий: режим совместимости, Hook стеклянных материалов отключён. Действия с пресетами только сохраняют параметры и не включают Hook заново." else "Текущий: системный по умолчанию. Пользовательские параметры сохранены и могут быть включены в любой момент."
                else -> if (scope == GlassParameterScope.ShadeCards) "Текущий: пользовательский. Общие параметры для светлой и тёмной тем; сброс на базовый профиль обнулит смещения, не затрагивая глобальное размытие." else "Текущий: пользовательский. Применение настроек модуля сбросит параметры для светлой и тёмной тем."
            },
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            style = MiuixTheme.textStyles.footnote1,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = { update(scope.moduleDefault(settings)) },
                modifier = Modifier.weight(1f),
            ) { Text(if (scope == GlassParameterScope.ShadeCards) "Системный профиль" else "По умолчанию (модуль)") }
            Button(
                onClick = { update(scope.systemDefault(settings)) },
                modifier = Modifier.weight(1f),
            ) { Text("Системные по умолчанию") }
        }
    }
    GlobalMaterialBlurEntry(settings, onOpenGlobalMaterialBlur)
    SettingsSection(topLabel = "Расширенные настройки") {
        NavigationSettingItem(
            title = "Расширенная настройка параметров",
            summary = "",
            enabled = scope.enabled(settings),
            onClick = onOpenAdvanced,
        )
    }
    SettingsSection(topLabel = "Импорт и экспорт") {
        SettingItem(
            headlineText = "Импорт пресета",
            supportingText = "Импорт перезапишет текущие настройки и включит пользовательский эффект",
            onClick = { onOpenPresetDialog(HeadsUpGlassPresetDialogMode.Import) },
        )
        SettingItem(
            headlineText = if (scope == GlassParameterScope.ShadeCards) "Экспорт общих параметров материала" else "Экспорт сохранённых параметров светлой/тёмной тем",
            supportingText = "Позволяет сохранить резервную копию ваших параметров, даже если сейчас выбран системный профиль",
            onClick = { onOpenPresetDialog(HeadsUpGlassPresetDialogMode.Export) },
        )
    }
}

@Composable
internal fun HeadsUpGlassAdvancedSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    selectedTab: Int,
    scrollState: ScrollState,
    onEditParameter: (dark: Boolean, index: Int) -> Unit,
    scope: GlassParameterScope = GlassParameterScope.HeadsUp,
) = SettingsScrollPage(padding, {}, scrollState) {
    Text(
        if (scope == GlassParameterScope.ShadeCards) {
            "Центр уведомлений, Центр управления, а также светлая и тёмная темы используют общие настройки. Отображаемые значения задают смещение относительно системного профиля (например, изменение яркости смешивания с -0.02 на 0.18 добавит +0.20 ко всем карточкам), сохраняя их исходные различия."
        } else "Перетаскивайте ползунки для тонкой настройки или нажмите на название для точного ввода числа. Зарезервированные параметры рекомендуется оставлять равными 0, а фиксированные — 1.",
        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        style = MiuixTheme.textStyles.footnote1,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
    )
    if (selectedTab == 0) {
        HeadsUpGlassSliderList(
            values = scope.values(settings, false),
            enabled = scope.enabled(settings),
            onValueChange = { index, value ->
                val values = scope.values(settings, false)
                values[index] = value
                update(scope.setParameters(settings, false, values))
            },
            onEdit = { onEditParameter(false, it) },
            scope = scope,
        )
    } else {
        HeadsUpGlassSliderList(
            values = scope.values(settings, true),
            enabled = scope.enabled(settings),
            onValueChange = { index, value ->
                val values = scope.values(settings, true)
                values[index] = value
                update(scope.setParameters(settings, true, values))
            },
            onEdit = { onEditParameter(true, it) },
            scope = scope,
        )
    }
}

@Composable
private fun HeadsUpGlassSliderList(
    values: FloatArray,
    enabled: Boolean,
    onValueChange: (Int, Float) -> Unit,
    onEdit: (Int) -> Unit,
    scope: GlassParameterScope,
) {
    HeadsUpGlassParameters.groups.forEach { group ->
        SettingsSection(topLabel = group.title) {
            group.indices.forEach { index ->
                HeadsUpGlassSliderItem(
                    index = index,
                    value = values[index],
                    enabled = enabled,
                    onValueChange = { onValueChange(index, it) },
                    onEdit = { onEdit(index) },
                    scope = scope,
                )
            }
        }
    }
}

@Composable
internal fun HeadsUpGlassSliderItem(
    index: Int,
    value: Float,
    enabled: Boolean,
    onValueChange: (Float) -> Unit,
    onEdit: () -> Unit,
    scope: GlassParameterScope,
) {
    val parameter = HeadsUpGlassParameters.definitions[index]
    val draft = rememberSettingsSliderDraft(value, onValueChange)
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onEdit),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text("${index.toString().padStart(2, '0')} · ${parameter.label}", style = MiuixTheme.textStyles.body1)
                Text(parameter.summary, color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    style = MiuixTheme.textStyles.footnote1)
                if (scope == GlassParameterScope.ShadeCards) {
                    Text("Смещение от системного: ${formatGlassParameter(draft.value - ShadeCardGlassPolicy.defaults()[index])}",
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary, style = MiuixTheme.textStyles.footnote1)
                }
            }
            Text(
                formatGlassParameter(draft.value),
                color = MiuixTheme.colorScheme.primary,
                style = MiuixTheme.textStyles.body1,
            )
        }
        DeadlinerSlider(
            value = draft.value,
            onValueChange = draft::update,
            onValueChangeFinished = { draft.commit(onValueChange) },
            valueRange = parameter.valueRange,
            steps = 0,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
    }
}

@Composable
internal fun HeadsUpGlassParameterDialog(
    target: HeadsUpGlassParameterTarget?,
    settings: ModifierSettings,
    onDismissRequest: () -> Unit,
    onSave: (ModifierSettings) -> Unit,
    scope: GlassParameterScope = GlassParameterScope.HeadsUp,
) {
    val currentTarget = target ?: return
    val definition = HeadsUpGlassParameters.definitions[currentTarget.index]
    val source = scope.values(settings, currentTarget.dark)
    var draft by remember(currentTarget, scope, scope.serialized(settings, currentTarget.dark)) {
        mutableStateOf(source[currentTarget.index].toString())
    }
    val parsedValue = draft.trim().toFloatOrNull()?.takeIf {
        it.isFinite() && (scope != GlassParameterScope.Unified || it in definition.valueRange)
    }

    DeadlinerMiuixDialog(
        show = true,
        title = "${currentTarget.index.toString().padStart(2, '0')} · ${definition.label}",
        summary = when (currentTarget.index) {
            18 -> "Фиксированный параметр, рекомендуется оставить 1."
            in 36..39 -> "Зарезервированный параметр, рекомендуется оставить 0."
            else -> definition.summary +
                if (scope == GlassParameterScope.ShadeCards) " Системный профиль: ${scope.defaults(currentTarget.dark)[currentTarget.index]}; смещение прибавляется к исходным параметрам каждой карточки." else ""
        },
        onDismissRequest = onDismissRequest,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            MiuixTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.fillMaxWidth(),
                label = "Значение",
                singleLine = true,
            )
            if (parsedValue == null) {
                Text(
                    text = if (scope == GlassParameterScope.Unified) "Введите число от ${definition.valueRange.start} до ${definition.valueRange.endInclusive}." else "Введите корректное конечное число.",
                    color = MiuixTheme.colorScheme.error,
                    style = MiuixTheme.textStyles.footnote1,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextButton("Отмена", onDismissRequest, modifier = Modifier.weight(1f))
                Button(
                    onClick = {
                        source[currentTarget.index] = requireNotNull(parsedValue)
                        onSave(scope.setParameters(settings, currentTarget.dark, source))
                    },
                    modifier = Modifier.weight(1f),
                    enabled = parsedValue != null,
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) { Text("Сохранить") }
            }
        }
    }
}

@Composable
internal fun HeadsUpGlassPresetDialog(
    mode: HeadsUpGlassPresetDialogMode?,
    settings: ModifierSettings,
    onDismissRequest: () -> Unit,
    onImport: (ModifierSettings) -> Unit,
    scope: GlassParameterScope = GlassParameterScope.HeadsUp,
) {
    val currentMode = mode ?: return
    val context = LocalContext.current
    var json by remember(currentMode, scope, scope.serialized(settings, false), scope.serialized(settings, true)) {
        mutableStateOf(
            if (currentMode == HeadsUpGlassPresetDialogMode.Export) {
                HeadsUpGlassPresetJson.export(settings, scope)
            } else {
                ""
            },
        )
    }
    val imported = if (currentMode == HeadsUpGlassPresetDialogMode.Import && json.isNotBlank()) {
        HeadsUpGlassPresetJson.import(json, scope)
    } else {
        null
    }
    val isImport = currentMode == HeadsUpGlassPresetDialogMode.Import

    DeadlinerMiuixDialog(
        show = true,
        title = if (isImport) "Импорт пресета JSON" else "Экспорт пресета JSON",
        summary = if (isImport) {
            if (scope == GlassParameterScope.ShadeCards) "Импортировать общие параметры материала и включить пользовательский эффект; глобальное размытие не изменяется. Для старых пресетов со светлой/тёмной темой используются светлые параметры." else "Импорт перезапишет настройки для светлой и тёмной тем и включит пользовательский эффект."
        } else {
            if (scope == GlassParameterScope.ShadeCards) "Скопировать общие параметры материала (единые для светлой и тёмной тем); глобальное размытие настраивается отдельно." else "Скопировать сохранённые параметры для светлой и тёмной тем для резервного копирования или переноса на другое устройство."
        },
        onDismissRequest = onDismissRequest,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            MiuixTextField(
                value = json,
                onValueChange = { if (isImport) json = it },
                modifier = Modifier.fillMaxWidth().height(260.dp),
                label = "JSON",
                readOnly = !isImport,
                singleLine = false,
                maxLines = Int.MAX_VALUE,
            )
            if (isImport && json.isNotBlank() && imported == null) {
                Text(
                    if (scope == GlassParameterScope.ShadeCards) "Неверный формат JSON или количество параметров / настройки размытия выходят за пределы." else "Неверный формат JSON или параметры светлой / тёмной темы не содержат 42 конечных числа.",
                    color = MaterialTheme.colorScheme.error,
                    style = MiuixTheme.textStyles.footnote1,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextButton("Отмена", onDismissRequest, modifier = Modifier.weight(1f))
                if (isImport) {
                    Button(
                        onClick = {
                            val preset = requireNotNull(imported)
                            onImport(scope.importPreset(settings, preset))
                        },
                        modifier = Modifier.weight(1f),
                        enabled = imported != null,
                        colors = ButtonDefaults.buttonColorsPrimary(),
                    ) { Text("Импортировать и включить") }
                } else {
                    Button(
                        onClick = {
                            val clipboard = context.getSystemService(ClipboardManager::class.java)
                            clipboard.setPrimaryClip(ClipData.newPlainText(scope.presetFormat, json))
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColorsPrimary(),
                    ) { Text("Копировать JSON") }
                }
            }
        }
    }
}

@Composable
internal fun XiaomiHealthSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
) = SettingsScrollPage(padding, onScroll) {
    SettingsSection(topLabel = "Mi Fitness (Xiaomi Health)") {
        SettingsSwitchItem(
            "Плавающая панель с матовым стеклом",
            "",
            settings.xiaomiHealthFloatingNavigationEnabled,
            { update(settings.copy(xiaomiHealthFloatingNavigationEnabled = it)) },
        )
        SettingsSwitchItem(
            "Иконки в системном стиле",
            "",
            settings.xiaomiHealthMiuixIconsEnabled,
            { update(settings.copy(xiaomiHealthMiuixIconsEnabled = it)) },
            enabled = settings.xiaomiHealthFloatingNavigationEnabled,
        )
        SettingsSwitchItem(
            "Монохромные иконки",
            "",
            settings.xiaomiHealthMonochromeIconsEnabled,
            { update(settings.copy(xiaomiHealthMonochromeIconsEnabled = it)) },
            enabled = settings.xiaomiHealthFloatingNavigationEnabled &&
                !settings.xiaomiHealthMiuixIconsEnabled,
        )
    }
    SettingsSection(topLabel = "Совместимость") {
        SettingItem(
            "Поддерживаемая версия",
            "3.59.1",
        )
    }
}

@Composable
internal fun MarketSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
) = SettingsScrollPage(padding, onScroll) {
    SettingsSection(topLabel = "GetApps · Есть официальная нижняя панель") {
        SettingsSwitchItem(
            "Плавающая панель с матовым стеклом",
            "Отключено по умолчанию; после первого включения перезапустите GetApps",
            settings.marketFloatingNavigationEnabled,
            { update(settings.copy(marketFloatingNavigationEnabled = it)) },
        )
        SettingsSwitchItem(
            "Иконки в системном стиле",
            "",
            settings.marketMiuixIconsEnabled,
            { update(settings.copy(marketMiuixIconsEnabled = it)) },
            enabled = settings.marketFloatingNavigationEnabled,
        )
        SettingsSwitchItem(
            "Монохромные иконки",
            "",
            settings.marketMonochromeIconsEnabled,
            { update(settings.copy(marketMonochromeIconsEnabled = it)) },
            enabled = settings.marketFloatingNavigationEnabled &&
                !settings.marketMiuixIconsEnabled,
        )
        SettingsSwitchItem(
            "Скрыть вкладку «Игры»",
            "",
            settings.marketHideGamesTab,
            { update(settings.copy(marketHideGamesTab = it)) },
            enabled = settings.marketFloatingNavigationEnabled,
        )
        SettingsSwitchItem(
            "Скрыть вкладку «Топы»",
            "",
            settings.marketHideRankingsTab,
            { update(settings.copy(marketHideRankingsTab = it)) },
            enabled = settings.marketFloatingNavigationEnabled,
        )
        SettingsSwitchItem(
            "Скрыть вкладку «Профиль»",
            "",
            settings.marketHideProfileTab,
            { update(settings.copy(marketHideProfileTab = it)) },
            enabled = settings.marketFloatingNavigationEnabled,
        )
    }
    SettingsSection(topLabel = "Совместимость") {
        SettingItem(
            "Поддерживаемая версия",
            "4.125.11",
        )
    }
}

@Composable
internal fun MiHomeSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
) = SettingsScrollPage(padding, onScroll) {
    SettingsSection(topLabel = "Mi Home") {
        SettingsSwitchItem(
            "Плавающая панель с матовым стеклом",
            "",
            settings.miHomeFloatingNavigationEnabled,
            { update(settings.copy(miHomeFloatingNavigationEnabled = it)) },
        )
        SettingsSwitchItem(
            "Иконки в системном стиле",
            "",
            settings.miHomeMiuixIconsEnabled,
            { update(settings.copy(miHomeMiuixIconsEnabled = it)) },
            enabled = settings.miHomeFloatingNavigationEnabled,
        )
        SettingsSwitchItem(
            "Показывать значки уведомлений на нижней панели",
            "",
            settings.miHomeNavigationBadgesEnabled,
            { update(settings.copy(miHomeNavigationBadgesEnabled = it)) },
            enabled = settings.miHomeFloatingNavigationEnabled,
        )
    }
    SettingsSection(topLabel = "Совместимость") {
        SettingItem(
            "Поддерживаемая версия",
            "11.8.605",
        )
    }
}

@Composable
internal fun AmapSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
) = SettingsScrollPage(padding, onScroll) {
    SettingsSection(topLabel = "Amap (Карты Gaode)") {
        SettingsSwitchItem(
            "Плавающая панель с матовым стеклом",
            "",
            settings.amapFloatingNavigationEnabled,
            { update(settings.copy(amapFloatingNavigationEnabled = it)) },
        )
        SettingsSwitchItem(
            "Иконки в системном стиле",
            "",
            settings.amapMiuixIconsEnabled,
            { update(settings.copy(amapMiuixIconsEnabled = it)) },
            enabled = settings.amapFloatingNavigationEnabled,
        )
        SettingsSwitchItem(
            "Монохромные иконки",
            "",
            settings.amapMonochromeIconsEnabled,
            { update(settings.copy(amapMonochromeIconsEnabled = it)) },
            enabled = settings.amapFloatingNavigationEnabled && !settings.amapMiuixIconsEnabled,
        )
        SettingsSwitchItem(
            "Скрыть кнопку «Удерживайте для речи»",
            "Вкладка «Сообщения» остаётся без изменений",
            settings.amapHideLongPressVoiceTabEnabled,
            { update(settings.copy(amapHideLongPressVoiceTabEnabled = it)) },
            enabled = settings.amapFloatingNavigationEnabled,
        )
    }
    SettingsSection(topLabel = "Совместимость") {
        SettingItem(
            "Текущая экспериментальная версия",
            "17.00.0.2005",
        )
    }
}

@Composable
internal fun XiaomiCommunitySettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
) = SettingsScrollPage(padding, onScroll) {
    SettingsSection(topLabel = "Xiaomi Community") {
        SettingsSwitchItem(
            "Плавающая панель с матовым стеклом",
            "",
            settings.xiaomiCommunityFloatingNavigationEnabled,
            { update(settings.copy(xiaomiCommunityFloatingNavigationEnabled = it)) },
        )
        SettingsSwitchItem(
            "Иконки в системном стиле",
            "",
            settings.xiaomiCommunityMiuixIconsEnabled,
            { update(settings.copy(xiaomiCommunityMiuixIconsEnabled = it)) },
            enabled = settings.xiaomiCommunityFloatingNavigationEnabled,
        )
        SettingsSwitchItem(
            "Монохромные иконки",
            "",
            settings.xiaomiCommunityMonochromeIconsEnabled,
            { update(settings.copy(xiaomiCommunityMonochromeIconsEnabled = it)) },
            enabled = settings.xiaomiCommunityFloatingNavigationEnabled &&
                !settings.xiaomiCommunityMiuixIconsEnabled,
        )
        SettingsSwitchItem(
            "Показывать значки уведомлений на нижней панели",
            "",
            settings.xiaomiCommunityNavigationBadgesEnabled,
            { update(settings.copy(xiaomiCommunityNavigationBadgesEnabled = it)) },
            enabled = settings.xiaomiCommunityFloatingNavigationEnabled,
        )
    }
    SettingsSection(topLabel = "Совместимость") {
        SettingItem("Поддерживаемая версия", "6.6.9")
    }
}

@Composable
internal fun SpotifySettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
) = SettingsScrollPage(padding, onScroll) {
    SettingsSection(topLabel = "Spotify") {
        SettingsSwitchItem(
            "Плавающая панель с матовым стеклом",
            "Отображает мини-плеер в виде капсулы над плавающей панелью; после изменения принудительно остановите и перезапустите Spotify",
            settings.spotifyFloatingNavigationEnabled,
            { update(settings.copy(spotifyFloatingNavigationEnabled = it)) },
        )
        SettingsSwitchItem(
            "Кнопка «Нравится» в системном медиаплеере",
            "Отображается только для поддерживаемого контента; после изменения перезапустите Spotify и SystemUI",
            settings.spotifyFavoriteButtonEnabled,
            { update(settings.copy(spotifyFavoriteButtonEnabled = it)) },
        )
        SettingsSwitchItem(
            "Кнопка перемешивания в системном медиаплеере",
            "Использует стандартные иконки статуса Spotify; после изменения перезапустите Spotify и SystemUI",
            settings.spotifyShuffleButtonEnabled,
            { update(settings.copy(spotifyShuffleButtonEnabled = it)) },
        )
    }
    SettingsSection(topLabel = "Совместимость") {
        SettingItem(
            "Поддерживаемая версия",
            "9.1.84.2231 (адаптация макета требует проверки на устройстве)",
        )
    }
}

@Composable
internal fun DouyinSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
    lite: Boolean = false,
) = SettingsScrollPage(padding, onScroll) {
    SettingsSection(topLabel = if (lite) "Douyin Lite" else "Douyin") {
        if (!lite) SettingsSwitchItem(
            "Плавающая панель с матовым стеклом", "Иконки в системном стиле и отдельная кнопка публикации",
            settings.douyinFloatingNavigationEnabled,
            { update(settings.copy(douyinFloatingNavigationEnabled = it)) },
        )
        if (lite) SettingsSwitchItem(
            "Плавающая панель с матовым стеклом для Douyin Lite",
            "Использует отрисовку и анимации переключения из обычного Douyin",
            settings.douyinLiteFloatingNavigationEnabled,
            { update(settings.copy(douyinLiteFloatingNavigationEnabled = it)) },
        )
    }
    SettingsSection(topLabel = "Совместимость") {
        SettingItem("Поддерживаемая версия", "Douyin 40.7.0 / Lite 40.4.0")
    }
}

@Composable
internal fun NioSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
) = SettingsScrollPage(padding, onScroll) {
    val enabled = settings.nioFloatingNavigationEnabled
    val visibleCount = listOf(
        settings.nioDiscoverTabVisible, settings.nioFriendsTabVisible, settings.nioCarTabVisible,
        settings.nioMallTabVisible, settings.nioMineTabVisible,
    ).count { it }
    SettingsSection(topLabel = "NIO") {
        SettingsSwitchItem(
            "Плавающая панель с матовым стеклом", "Использовать встроенные в приложение иконки активных и неактивных вкладок",
            settings.nioFloatingNavigationEnabled,
            { update(settings.copy(nioFloatingNavigationEnabled = it)) },
        )
    }
    SettingsSection(topLabel = "Страницы нижней панели") {
        SettingItem("Отображение вкладок", "Применяется мгновенно; оставьте хотя бы одну вкладку.")
        SettingsSwitchItem(
            "Обзор", "", settings.nioDiscoverTabVisible,
            { update(settings.copy(nioDiscoverTabVisible = it)) },
            enabled = enabled && (!settings.nioDiscoverTabVisible || visibleCount > 1),
        )
        SettingsSwitchItem(
            "Друзья", "", settings.nioFriendsTabVisible,
            { update(settings.copy(nioFriendsTabVisible = it)) },
            enabled = enabled && (!settings.nioFriendsTabVisible || visibleCount > 1),
        )
        SettingsSwitchItem(
            "Автомобиль", "", settings.nioCarTabVisible,
            { update(settings.copy(nioCarTabVisible = it)) },
            enabled = enabled && (!settings.nioCarTabVisible || visibleCount > 1),
        )
        SettingsSwitchItem(
            "Магазин", "", settings.nioMallTabVisible,
            { update(settings.copy(nioMallTabVisible = it)) },
            enabled = enabled && (!settings.nioMallTabVisible || visibleCount > 1),
        )
        SettingsSwitchItem(
            "Профиль", "", settings.nioMineTabVisible,
            { update(settings.copy(nioMineTabVisible = it)) },
            enabled = enabled && (!settings.nioMineTabVisible || visibleCount > 1),
        )
    }
    SettingsSection(topLabel = "Совместимость") {
        SettingItem("Поддерживаемая версия", "6.9.6 (требует проверки на устройстве)")
    }
}
