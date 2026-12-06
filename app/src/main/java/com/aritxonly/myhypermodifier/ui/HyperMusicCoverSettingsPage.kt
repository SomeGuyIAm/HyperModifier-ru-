package com.aritxonly.myhypermodifier

import android.content.Context
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun HyperMusicCoverSettingsPage(padding: PaddingValues, settings: ModifierSettings,
    update: (ModifierSettings) -> Unit, onScroll: (Float) -> Unit) {
    val context = LocalContext.current.applicationContext
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var refresh by remember { mutableIntStateOf(0) }
    var state by remember { mutableStateOf(HmcAvailabilityState.Checking) }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) { state = HmcAvailabilityState.Checking; refresh++ }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(refresh) { state = loadHmcAvailability(context) }
    val available = android.os.Build.VERSION.SDK_INT >= 34 &&
        (state == HmcAvailabilityState.Ready || settings.hmcForceEnable)
    SettingsScrollPage(padding, onScroll) {
        SettingsSection {
            SettingItem("Статус", state.summary)
            SettingsSwitchItem(
                "Принудительное включение",
                "Игнорировать проверку имени пакета и разблокировать расширенные настройки",
                settings.hmcForceEnable,
                { update(settings.copy(hmcForceEnable = it)) },
                enabled = android.os.Build.VERSION.SDK_INT >= 34,
            )
        }
        SettingsSection {
            SettingsSwitchItem(
                "Обходить сдвиг часов HyperMusicCover",
                "Вернуть стандартный отступ уведомлений, сохранив режим музыкальной обложки",
                settings.bypassHyperMusicCoverClockAdjustment,
                { update(settings.copy(bypassHyperMusicCoverClockAdjustment = it)) },
                enabled = available,
            )

            SettingsSwitchItem(
                "Опускать уведомления и скрывать сканер отпечатка при раскрытии Острова",
                "Возвращать отступ при полном раскрытии карточек; при первом включении перезапустите SystemUI",
                settings.hmcExpandedFingerprint,
                { update(settings.copy(hmcExpandedFingerprint = it)) },
                enabled = available,
            )
            SettingsSwitchItem(
                "Своя высота шрифта часов на обложке",
                "Требуется шрифт AllInOne; при первом включении перезапустите SystemUI",
                settings.hmcClockFontHeightEnabled,
                { update(settings.copy(hmcClockFontHeightEnabled = it)) },
                enabled = available,
            )
            HyperMusicCoverFontHeightSetting(
                value = settings.hmcClockFontHeight,
                onValueChange = { update(settings.copy(hmcClockFontHeight = it)) },
                enabled = settings.hmcClockFontHeightEnabled && !settings.hmcClockFontRatioEnabled && available,
            )
            SettingsSwitchItem(
                "Настройка шрифта по соотношению сторон",
                "Связать ширину, высоту и размер исходного шрифта; при отключении вернётся настройка высоты выше",
                settings.hmcClockFontRatioEnabled,
                { update(settings.copy(hmcClockFontRatioEnabled = it)) },
                enabled = settings.hmcClockFontHeightEnabled && available,
            )
            HyperMusicCoverFontHeightSetting(
                value = settings.hmcClockFontRatio,
                onValueChange = { update(settings.copy(hmcClockFontRatio = it)) },
                enabled = settings.hmcClockFontHeightEnabled && settings.hmcClockFontRatioEnabled && available,
                label = "Соотношение сторон глифов",
                defaultValue = 2.4f,
                summary = "Отношение ширины к высоте пары цифр (чем больше, тем шире и ниже); по умолчанию 2.4",
                inputSummary = "За основу берётся контур двух цифр «00»: ширина сохраняется, а высота изменяется. Введите число больше 0; при выходе за пределы применяется ближайшее доступное значение шрифта.",
                positiveOnly = true,
            )
        }
    }
}

internal enum class HmcAvailabilityState(val summary: String) {
    Checking("Проверка наличия HyperMusicCover"),
    Unsupported("Требуется Android 14 или новее"),
    Missing("Модуль HyperMusicCover не установлен"),
    Ready("Модуль HyperMusicCover установлен"),
}

private suspend fun loadHmcAvailability(context: Context): HmcAvailabilityState {
    if (android.os.Build.VERSION.SDK_INT < 34) return HmcAvailabilityState.Unsupported
    val installed = withContext(Dispatchers.IO) {
        // Official releases use a GitHub application ID; older builds used the Java namespace.
        listOf("com.github.zyl6932.HyperMusicCover", "com.os4.musiccover").any { packageName ->
            try { context.packageManager.getApplicationInfo(packageName, 0); true }
            catch (_: android.content.pm.PackageManager.NameNotFoundException) { false }
        }
    }
    return if (installed) HmcAvailabilityState.Ready else HmcAvailabilityState.Missing
}
