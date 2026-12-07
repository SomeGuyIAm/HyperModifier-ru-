package com.aritxonly.myhypermodifier

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.preference.WindowDropdownPreference
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.util.Locale

@Composable
internal fun PhoneImageSettingsPage(
    padding: PaddingValues,
    settings: ModifierSettings,
    update: (ModifierSettings) -> Unit,
    onScroll: (Float) -> Unit,
) {
    val context = LocalContext.current
    val coroutine = rememberCoroutineScope()
    val currentSettings by rememberUpdatedState(settings)
    val detected = remember { PhoneProductPolicy.currentAsset() }
    var presetMenuExpanded by remember { mutableStateOf(false) }
    var presetMenuItems by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    val key = PhoneImageSettings.profileKey(settings.aboutPhoneImageSource, detected)
    val transform = remember(settings.aboutPhoneImageTransforms, key) { PhoneImageSettings.transform(settings, key) }
    var x by remember(key, settings.aboutPhoneImageTransforms) { mutableFloatStateOf(transform[0]) }
    var y by remember(key, settings.aboutPhoneImageTransforms) { mutableFloatStateOf(transform[1]) }
    var scale by remember(key, settings.aboutPhoneImageTransforms) { mutableFloatStateOf(transform[2]) }
    var xText by remember(key, settings.aboutPhoneImageTransforms) { mutableStateOf(transform[0].toString()) }
    var yText by remember(key, settings.aboutPhoneImageTransforms) { mutableStateOf(transform[1].toString()) }
    var scaleText by remember(key, settings.aboutPhoneImageTransforms) { mutableStateOf(transform[2].toString()) }
    fun validNumber(text: String, range: ClosedFloatingPointRange<Float>): Boolean =
        text.toFloatOrNull()?.let { it.isFinite() && it in range } == true
    val valid = validNumber(xText, -96f..96f) && validNumber(yText, -96f..96f) && validNumber(scaleText, .1f..4f)
    var presets by remember { mutableStateOf(PhonePresetRepository.cachedCatalog(context, settings.aboutPhonePresetUrl).associate { it.id to it.name }) }
    var sourceUrl by remember(settings.aboutPhonePresetUrl) { mutableStateOf(settings.aboutPhonePresetUrl) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var refreshing by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var catalogRevision by remember { mutableStateOf(0) }
    val selectedLabel = when (settings.aboutPhoneImageSource) {
        "auto" -> "Автовыбор · ${presets[detected] ?: "Стандартный смартфон"}"
        "custom" -> "Своё изображение"
        else -> presets[settings.aboutPhoneImageSource] ?: settings.aboutPhoneImageSource
    }

    LaunchedEffect(settings.aboutPhoneImageSource, settings.aboutPhoneCustomImage, settings.aboutPhonePresetUrl, catalogRevision) {
        bitmap = null
        loading = true
        error = null
        try {
            val snapshot = currentSettings
            bitmap = withContext(Dispatchers.IO) { PhoneImageSettings.loadPreview(context, snapshot, detected) }
            presets = PhonePresetRepository.cachedCatalog(context, snapshot.aboutPhonePresetUrl).associate { it.id to it.name }
            val items = withContext(Dispatchers.IO) { PhonePresetRepository.catalog(context, snapshot.aboutPhonePresetUrl) }
            presets = items.associate { it.id to it.name }
            if (snapshot.aboutPhoneImageSource != "custom") {
                withContext(Dispatchers.IO) { PhonePresetRepository.ensureSelected(context, snapshot) }
                bitmap = withContext(Dispatchers.IO) { PhoneImageSettings.loadPreview(context, snapshot, detected) }
            }
        } catch (cancelled: CancellationException) { throw cancelled }
        catch (failure: Exception) { error = "Онлайн-пресеты временно недоступны, используется локальный кэш. ${failure.message.orEmpty()}" }
        finally { loading = false }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) coroutine.launch {
            busy = true; error = null; feedback = null
            try {
                val encoded = withContext(Dispatchers.IO) { PhoneImageSettings.importImage(context, uri) }
                val value = PhoneImageSettings.withTransform(currentSettings, "custom", 0f, 0f, 1f)
                update(value.copy(aboutPhoneImageSource = "custom", aboutPhoneCustomImage = encoded))
                feedback = "Изображение сохранено."
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (failure: Exception) { error = failure.message ?: "Не удалось импортировать изображение." }
            finally { busy = false }
        }
    }
    val packagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) coroutine.launch {
            busy = true; error = null; feedback = null
            try {
                val snapshot = currentSettings
                val items = withContext(Dispatchers.IO) {
                    PhonePresetRepository.importPackage(context, uri, snapshot.aboutPhonePresetUrl)
                }
                if (currentSettings.aboutPhonePresetUrl == snapshot.aboutPhonePresetUrl) {
                    presets = items.associate { it.id to it.name }
                    val currentKey = PhoneImageSettings.profileKey(currentSettings.aboutPhoneImageSource, detected)
                    if (items.any { it.id == currentKey }) {
                        withContext(Dispatchers.IO) { PhonePresetRepository.ensureSelected(context, currentSettings) }
                        bitmap = withContext(Dispatchers.IO) { PhoneImageSettings.loadPreview(context, currentSettings, detected) }
                    }
                }
                catalogRevision++
                feedback = "Импортировано пресетов: ${items.size} (доступны офлайн)."
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (failure: Exception) { error = failure.message ?: "Не удалось импортировать пакет пресетов." }
            finally { busy = false }
        }
    }
    fun refreshPresets() {
        if (busy || loading || presetMenuExpanded) return
        refreshing = true
        busy = true
        coroutine.launch {
            busy = true; error = null
            try {
                val snapshot = currentSettings
                val items = withContext(Dispatchers.IO) { PhonePresetRepository.catalog(context, snapshot.aboutPhonePresetUrl, true) }
                presets = items.associate { it.id to it.name }
                withContext(Dispatchers.IO) { PhonePresetRepository.ensureSelected(context, snapshot) }
                bitmap = withContext(Dispatchers.IO) { PhoneImageSettings.loadPreview(context, snapshot, detected) }
                feedback = "Пресеты обновлены, локальный кэш доступен офлайн."
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (failure: Exception) { error = failure.message ?: "Не удалось обновить онлайн-пресеты." }
            finally { busy = false; refreshing = false }
        }
    }
    RefreshableSettingsContent(padding, refreshing, ::refreshPresets) {
        SettingsScrollPage(padding, onScroll) {
            SettingsSection(topLabel = "Предпросмотр изображения (3×)") {
                Text(selectedLabel, modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
                Box(Modifier.fillMaxWidth().padding(bottom = 16.dp), contentAlignment = Alignment.Center) {
                    AndroidView(
                        factory = { PhoneImageView(it) },
                        update = { view -> view.setImage(bitmap); view.setTransform(x, y, scale) },
                        modifier = Modifier.size(192.dp),
                    )
                }
                if (loading) Text("Загрузка пресетов изображений…", modifier = Modifier.padding(20.dp))
            }
            if (settings.aboutPhoneImageSource == "custom") {
                SettingsSection(topLabel = "Настройка своего изображения") {
                    SettingsSliderItemWithLabel("Смещение по X", x, -96f..96f, { x = it; xText = it.toString() },
                        enabled = !busy, valueText = { String.format(Locale.ROOT, "%.1f dp", it) })
                    SettingsSliderItemWithLabel("Смещение по Y", y, -96f..96f, { y = it; yText = it.toString() },
                        enabled = !busy, valueText = { String.format(Locale.ROOT, "%.1f dp", it) })
                    SettingsSliderItemWithLabel("Масштаб", scale, .1f..4f, { scale = it; scaleText = it.toString() },
                        enabled = !busy, valueText = { String.format(Locale.ROOT, "%.2f ×", it) })
                    TextField(value = xText, onValueChange = {
                        xText = it
                        if (validNumber(it, -96f..96f)) x = it.toFloat()
                    }, label = "Точное значение X (dp)", singleLine = true, enabled = !busy,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp))
                    TextField(value = yText, onValueChange = {
                        yText = it
                        if (validNumber(it, -96f..96f)) y = it.toFloat()
                    }, label = "Точное значение Y (dp)", singleLine = true, enabled = !busy,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp))
                    TextField(value = scaleText, onValueChange = {
                        scaleText = it
                        if (validNumber(it, .1f..4f)) scale = it.toFloat()
                    }, label = "Точный масштаб", singleLine = true, enabled = !busy,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp))
                    if (!valid) Text("Диапазон смещения: от -96 до 96 dp, масштаб: от 0.1 до 4.",
                        color = MiuixTheme.colorScheme.error, modifier = Modifier.padding(20.dp))
                    Text("Положительный X — вправо, положительный Y — вниз. После сохранения перезапустите «Настройки».",
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
                    Button(onClick = {
                        update(PhoneImageSettings.withTransform(currentSettings, "custom", x, y, scale))
                        feedback = "Параметры сохранены."
                    }, enabled = !busy && valid,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) { Text("Сохранить параметры") }
                    SettingItem("Сбросить параметры по умолчанию", "", enabled = !busy, onClick = {
                        x = 0f; y = 0f; scale = 1f
                        xText = "0.0"; yText = "0.0"; scaleText = "1.0"
                        update(PhoneImageSettings.withTransform(currentSettings, "custom", x, y, scale))


                    })
                }
            }
            SettingsSection(topLabel = "Управление пресетами") {
                TextField(value = sourceUrl, onValueChange = { sourceUrl = it.trim() },
                    label = "URL списка GitHub raw", singleLine = true, enabled = !busy,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp))
                Button(onClick = { update(currentSettings.copy(aboutPhonePresetUrl = sourceUrl)) },
                    enabled = !busy && PhonePresetRepository.validUrl(sourceUrl) && sourceUrl != settings.aboutPhonePresetUrl,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) { Text("Сохранить источник пресетов") }
                SettingItem("Скачать все пресеты в кэш", "", enabled = !busy && !loading, onClick = {
                    coroutine.launch {
                        busy = true; error = null; feedback = "Скачивание всех пресетов…"
                        try {
                            val snapshot = currentSettings
                            val count = withContext(Dispatchers.IO) {
                                PhonePresetRepository.downloadAll(context, snapshot.aboutPhonePresetUrl)
                            }
                            feedback = "Закэшировано пресетов: $count (доступны офлайн)."
                        } catch (cancelled: CancellationException) { throw cancelled }
                        catch (failure: Exception) { error = failure.message ?: "Ошибка скачивания; уже загруженные изображения сохранены в кэше."; feedback = null }
                        finally { busy = false }
                    }
                })
                SettingItem("Импортировать пакет пресетов", "", enabled = !busy, onClick = {
                    packagePicker.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream"))
                })
            }
            SettingsSection(topLabel = "Источник изображения") {
                SettingItem("Автоподбор по модели устройства", "", enabled = !busy, onClick = {
                    update(currentSettings.copy(aboutPhoneImageSource = "auto"))
                }, trailingContent = { if (settings.aboutPhoneImageSource == "auto") Text("Выбрано") })
                SettingItem("Загрузить изображение", "", enabled = !busy, onClick = { picker.launch(arrayOf("image/*")) })
                if (settings.aboutPhoneCustomImage.isNotEmpty()) {
                    SettingItem("Использовать загруженное изображение", "", enabled = !busy, onClick = {
                        update(currentSettings.copy(aboutPhoneImageSource = "custom"))
                    }, trailingContent = { if (settings.aboutPhoneImageSource == "custom") Text("Выбрано") })
                }
            }
            SettingsSection(topLabel = "Пресеты изображений") {
                if (presets.isEmpty()) Text("После обновления онлайн-пресетов или импорта ZIP-пакета здесь появятся поддерживаемые модели.",
                    modifier = Modifier.padding(20.dp))
                // Keep IDs and order stable if the catalog finishes refreshing while open.
                val options = if (presetMenuExpanded) presetMenuItems else presets.toList()
                WindowDropdownPreference(
                    title = "Выбрать пресет изображения",
                    entry = DropdownEntry(options.map { (asset, label) ->
                        DropdownItem(
                            text = label,
                            selected = settings.aboutPhoneImageSource == asset,
                            onClick = { update(currentSettings.copy(aboutPhoneImageSource = asset)) },
                        )
                    }),
                    enabled = !busy && options.isNotEmpty(),
                    onExpandedChange = { expanded ->
                        if (expanded) presetMenuItems = presets.toList()
                        presetMenuExpanded = expanded
                    },
                )
            }
            error?.let { Text(it, color = MiuixTheme.colorScheme.error, modifier = Modifier.padding(20.dp)) }
            feedback?.let { Text(it, modifier = Modifier.padding(20.dp)) }
        }
    }
}
