package com.aritxonly.myhypermodifier

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalConfiguration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

@Composable
internal fun FoldSettingsPage(
    padding: PaddingValues, settings: ModifierSettings, update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
) = SettingsScrollPage(padding, onScroll) {
    var dpi by rememberSaveable { mutableIntStateOf(420) }
    // -1 = no request, 0 = clear override. Survives the configuration change caused by wm itself.
    var pending by rememberSaveable { mutableIntStateOf(-1) }
    var retry by rememberSaveable { mutableIntStateOf(0) }
    var message by rememberSaveable { mutableStateOf("Требуется Root. Если внешний экран недоступен для записи, оставьте эту страницу открытой и переключитесь между экранами.") }
    val config = LocalConfiguration.current
    LaunchedEffect(pending, retry, config.screenWidthDp, config.screenHeightDp) {
        if (pending < 0) return@LaunchedEffect
        message = "Проверка внутреннего и внешнего экранов…"
        val result = withContext(Dispatchers.IO) { FoldDensity.apply(pending) }
        message = result.first
        if (!result.second) pending = -1
    }
    if (android.os.Build.DEVICE == "lhasa") {
        SettingsSection(topLabel = "Полноэкранные жесты") {
            SettingsSwitchItem(
                "Скрывать полосу жестов и отступ снизу на внутреннем экране",
                "В разложенном состоянии скрывает индикатор жестов средствами системы, а при складывании возвращает системные настройки. При первом включении перезапустите SystemUI.",
                settings.foldInnerHideGestureBar,
                { update(settings.copy(foldInnerHideGestureBar = it)) },
                enabled = settings.moduleHooksEnabled && !settings.systemUiCompatibilityMode,
            )
        }
    }
    SettingsSection(topLabel = "Адаптация приложений для внешнего экрана · Экспериментально") {
        SettingsSwitchItem(
            "Включить адаптацию внешнего экрана",
            "На внешнем экране приложения открываются в области 9:16, а на боковой панели отображаются время, заряд, сеть и недавние приложения. После первого включения или перезапуска пропущенных Hook требуется перезагрузка телефона.",
            settings.coverAdaptationEnabled,
            { update(settings.copy(coverAdaptationEnabled = it)) },
            enabled = settings.moduleHooksEnabled && !settings.systemUiCompatibilityMode,
        )
        SettingItem(
            "Как использовать",
            "Включите в LSPosed области «Система Android» и «Системный интерфейс» и перезагрузите устройство. Затем в обычном приложении нажмите плитку «Адаптация внешнего экрана» в шторке или привяжите ярлык рабочего стола к жесту. Внизу боковой панели можно сменить сторону или выйти. При раскрытии внутреннего экрана интерфейс восстановится. Некоторые старые приложения пока не поддерживаются.",
        )
    }
    SettingsSection(topLabel = "Google Authenticator") {
        SettingsSwitchItem(
            "Многоколоночная сетка кодов",
            "Адаптировано для версии 7.2 (7002015). В широком окне автоматически включаются 2 или 3 колонки, в узком — 1 колонка. Выберите Google Authenticator в LSPosed и перезапустите приложение; далее переключатель работает мгновенно.",
            settings.authenticatorGridEnabled,
            { update(settings.copy(authenticatorGridEnabled = it)) },
            enabled = settings.moduleHooksEnabled,
        )
    }
    SettingsSection(topLabel = "Изменение wm density") {
        SettingsSliderItemWithLabel("Целевая плотность", dpi.toFloat(), 320f..520f,
            { dpi = it.roundToInt() }, steps = 39, valueText = { "${it.roundToInt()} dpi" })
        SettingItem("Синхронизировать оба экрана", message, onClick = { pending = dpi; retry++ })
        SettingItem("Сбросить плотность обоих экранов", "Удалить пользовательские значения плотности для двух встроенных экранов", onClick = { pending = 0; retry++ })
    }

}

internal object FoldDensity {
    // Keep root work serialized across activity recreation and rapid requests.
    @Synchronized fun apply(dpi: Int): Pair<String, Boolean> {
        require(dpi == 0 || dpi in 320..520)
        val value = if (dpi == 0) "reset" else dpi.toString()
        // IDs come only from INTERNAL DisplayDeviceInfo records. Logical display 0 changes panels.
        val script = """
            ids=${'$'}(dumpsys display | sed -n '/DisplayDeviceInfo{.*type INTERNAL/s/.*uniqueId="\(local:[0-9][0-9]*\)".*/\1/p' | sort -u)
            set -- ${'$'}ids
            [ "${'$'}#" = 2 ] || { echo unsupported; exit 0; }
            for id in "${'$'}@"; do
              before=${'$'}(wm density -u "${'$'}id" 2>/dev/null) || { echo pending; continue; }
              printf '%s\n' "${'$'}before" | grep -Eq '^Physical density: [1-9][0-9]*${'$'}' || { echo pending; continue; }
              actual=${'$'}(printf '%s\n' "${'$'}before" | sed -n 's/^Override density: //p')
              if [ "${'$'}actual" = "$value" ]; then echo ok; continue; fi
              wm density $value -u "${'$'}id" >/dev/null 2>&1 || { echo pending; continue; }
              after=${'$'}(wm density -u "${'$'}id" 2>/dev/null) || { echo pending; continue; }
              printf '%s\n' "${'$'}after" | grep -Eq '^Physical density: [1-9][0-9]*${'$'}' || { echo pending; continue; }
              actual=${'$'}(printf '%s\n' "${'$'}after" | sed -n 's/^Override density: //p')
              if [ "$value" = reset ] && [ -z "${'$'}actual" ]; then echo ok
              elif [ "${'$'}actual" = "$value" ] || { [ -z "${'$'}actual" ] && printf '%s\n' "${'$'}after" | grep -Fxq "Physical density: $value"; }; then echo ok
              else echo pending; fi
            done
        """.trimIndent()
        return try {
            val process = ProcessBuilder("su", "-c", script).redirectErrorStream(true).start()
            try {
                if (!process.waitFor(25, TimeUnit.SECONDS)) return "Превышено время ожидания Root-операции, повторите попытку." to false
                val lines = process.inputStream.bufferedReader().use { it.readLines() }
                when {
                    process.exitValue() != 0 -> "Не получен Root-доступ или ошибка выполнения команды." to false
                    "unsupported" in lines -> "Не удалось определить два встроенных экрана." to false
                    lines.count { it == "ok" } == 2 ->
                        (if (dpi == 0) "Подтверждён сброс обоих экранов по умолчанию." else "Подтверждено: для обоих экранов установлено $dpi dpi.") to false
                    "pending" in lines -> "Подтверждено ${lines.count { it == "ok" }}/2 экранов. Проверка продолжится после переключения экрана, либо нажмите здесь для повтора." to true
                    else -> "Не удалось проверить конфигурацию дисплеев, повторите попытку." to false
                }
            } finally { process.destroy() }
        } catch (_: Exception) { "Не удалось выполнить Root-команду, проверьте права доступа." to false }
    }
}
