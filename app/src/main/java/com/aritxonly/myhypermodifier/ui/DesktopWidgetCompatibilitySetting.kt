package com.aritxonly.myhypermodifier

import android.app.BroadcastOptions
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.ResultReceiver
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private const val SCHEMA_EXTRACTION = "adb exec-out su -c 'cat /system_ext/lib64/libhyper_os_schema_public.so' > libhyper_os_schema_public.so"

@Composable
internal fun DesktopWidgetCompatibilitySetting(enabled: Boolean) {
    if (android.os.Build.VERSION.SDK_INT < 36) return
    val context = LocalContext.current
    var generation by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<DesktopWidgetCompatibilityStatus?>(null) }
    var message by remember { mutableStateOf("Нажмите, чтобы проверить фактический статус работы Hook рабочего стола") }
    var showGuide by remember { mutableStateOf(false) }
    var warnedReason by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(generation, enabled) {
        if (!enabled && generation == 0) return@LaunchedEffect
        busy = true
        try {
            val current = requestDesktopWidgetCompatibility(context)
            status = current
            message = current.summary()
            if (current.needsSchemaLibrary() && warnedReason != current.reason) {
                warnedReason = current.reason
                showGuide = true
            }
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            if (cancelled is kotlinx.coroutines.TimeoutCancellationException) {
                status = null
                message = "SystemUI не отвечает. Проверьте область применения (Scope) в LSPosed и перезапустите SystemUI. Статус совместимости рабочего стола не подтверждён."
            } else throw cancelled
        } catch (error: Exception) {
            status = null
            message = error.message ?: "Не удалось получить статус совместимости рабочего стола"
        } finally {
            busy = false
        }
    }
    NavigationSettingItem(
        title = "Статус совместимости Hook рабочего стола",
        summary = if (busy) "Проверка…" else "$message\nНажмите для обновления" + if (status?.needsSchemaLibrary() == true) " или просмотра инструкции по извлечению" else "",
        onClick = {
            if (!busy) {
                if (status?.needsSchemaLibrary() == true) showGuide = true
                generation++
            }
        },
    )
    if (showGuide) DeadlinerMiuixDialog(
        true, "Интерфейс виджетов текущей системы пока не поддерживается",
        "Мост стекирования виджетов и эффекта стекла не активирован. Извлеките файл .so из текущей системы для разработчика, чтобы добавить поддержку.",
        { showGuide = false },
    ) {
        val guide = """
            1. Подключите смартфон к ПК, включите отладку по USB и убедитесь, что adb видит устройство.
            2. Выполните команду ниже в терминале ПК и разрешите root-доступ для shell на смартфоне.
            3. Отправьте разработчику полученный файл libhyper_os_schema_public.so, версии системы, рабочего стола и модуля, а также лог загрузки.

            $SCHEMA_EXTRACTION

            Если команда выдаёт ошибку прав доступа, скопируйте файл вручную через файловый менеджер с root-правами:
            /system_ext/lib64/libhyper_os_schema_public.so

            Не заменяйте и не удаляйте системную библиотеку, очищать данные рабочего стола также не требуется.
            Диагностика: ${status?.reason ?: "unknown"}
        """.trimIndent()
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SelectionContainer {
                Text(guide, modifier = Modifier.heightIn(max = 340.dp).verticalScroll(rememberScrollState()))
            }
            TextButton("Скопировать команду и диагностику", onClick = {
                val launcher = runCatching { context.packageManager.getPackageInfo("com.miui.home", 0).versionName }.getOrNull()
                val report = "$guide\n\nСистема: ${android.os.Build.FINGERPRINT}\nРабочий стол: $launcher\nМодуль: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})\n$message"
                (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager)
                    .setPrimaryClip(ClipData.newPlainText("Диагностика совместимости виджетов", report))
            }, modifier = Modifier.fillMaxWidth())
            TextButton("Закрыть", onClick = { showGuide = false }, modifier = Modifier.fillMaxWidth())
Используйте код с осторожностью.
        }
    }
}

internal suspend fun requestDesktopWidgetCompatibility(context: Context): DesktopWidgetCompatibilityStatus = withTimeout(5000) {
    suspendCancellableCoroutine { continuation ->
        val reply = object : ResultReceiver(Handler(Looper.getMainLooper())) {
            override fun onReceiveResult(code: Int, data: Bundle?) {
                if (!continuation.isActive) return
                if (code != 0) {
                    continuation.resumeWithException(IllegalStateException(data?.getString("error") ?: "Ошибка чтения статуса рабочего стола"))
                    return
                }
                try { continuation.resume(DesktopWidgetCompatibilityStatus.parse(data?.getString("compatibility"))) }
                catch (error: Exception) { continuation.resumeWithException(error) }
            }
        }
        context.sendBroadcast(Intent(DesktopWidgetInventory.ACTION).setPackage("com.android.systemui")
            .putExtra("compatibility", true).putExtra("reply", reply), null,
            BroadcastOptions.makeBasic().setShareIdentityEnabled(true).toBundle())
    }
}
