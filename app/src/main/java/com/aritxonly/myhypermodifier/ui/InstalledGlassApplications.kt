package com.aritxonly.myhypermodifier

import android.content.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import kotlinx.coroutines.*

private data class GlassApplication(val category: String, val name: String, val packageName: String, val destination: SettingsDestination)
private val glassApplications = listOf(
    GlassApplication("Здоровье и образ жизни", "Mi Fitness (Xiaomi Health)", ModuleScopePackage.XIAOMI_HEALTH, SettingsDestination.XiaomiHealth),
    GlassApplication("Здоровье и образ жизни", "Mi Home", ModuleScopePackage.MI_HOME, SettingsDestination.MiHome),
    GlassApplication("Здоровье и образ жизни", "Amap (Карты Gaode)", ModuleScopePackage.AMAP, SettingsDestination.Amap),
    GlassApplication("Здоровье и образ жизни", "NIO", ModuleScopePackage.NIO, SettingsDestination.Nio),
    GlassApplication("Здоровье и образ жизни", "Alipay", ModuleScopePackage.ALIPAY, SettingsDestination.Alipay),
    GlassApplication("Музыка и видео", "Mi Music", ModuleScopePackage.MI_MUSIC, SettingsDestination.Music),
    GlassApplication("Музыка и видео", "Spotify", ModuleScopePackage.SPOTIFY, SettingsDestination.Spotify),
    GlassApplication("Музыка и видео", "Bilibili", ModuleScopePackage.BILIBILI, SettingsDestination.Bilibili),
    GlassApplication("Музыка и видео", "QQ Music", ModuleScopePackage.QQ_MUSIC, SettingsDestination.QQMusic),
    GlassApplication("Музыка и видео", "Douyin", ModuleScopePackage.DOUYIN, SettingsDestination.Douyin),
    GlassApplication("Музыка и видео", "Douyin Lite", ModuleScopePackage.DOUYIN_LITE, SettingsDestination.DouyinLite),
    GlassApplication("Музыка и видео", "Kuaishou", ModuleScopePackage.KUAISHOU, SettingsDestination.Kuaishou),
    GlassApplication("Музыка и видео", "Kuaishou Lite", ModuleScopePackage.KUAISHOU_LITE, SettingsDestination.KuaishouLite),
    GlassApplication("Соцсети и общение", "WeChat", ModuleScopePackage.WECHAT, SettingsDestination.Wechat),
    GlassApplication("Соцсети и общение", "QQ", ModuleScopePackage.QQ, SettingsDestination.QQ),
    GlassApplication("Соцсети и общение", "Xiaomi Community", ModuleScopePackage.XIAOMI_COMMUNITY, SettingsDestination.XiaomiCommunity),
    GlassApplication("Покупки и сервисы", "Pinduoduo", ModuleScopePackage.PINDUODUO, SettingsDestination.Pinduoduo),
    GlassApplication("Покупки и сервисы", "Taobao", ModuleScopePackage.TAOBAO, SettingsDestination.Taobao),
    GlassApplication("Покупки и сервисы", "JD.com", ModuleScopePackage.JINGDONG, SettingsDestination.Jingdong),
    GlassApplication("Покупки и сервисы", "Xianyu", ModuleScopePackage.XIANYU, SettingsDestination.Xianyu),
    GlassApplication("Покупки и сервисы", "Douyin Mall", ModuleScopePackage.DOUYIN_MALL, SettingsDestination.DouyinMall),
    GlassApplication("Покупки и сервисы", "Cainiao", ModuleScopePackage.CAINIAO, SettingsDestination.Cainiao),
    GlassApplication("Системные приложения", "GetApps (Магазин приложений)", ModuleScopePackage.MARKET, SettingsDestination.Market),
)

/** Query only supported packages on IO, then refresh on package changes; never during composition. */
@Composable
internal fun rememberInstalledGlassPackages(): Set<String>? {
    val context = LocalContext.current.applicationContext
    var installed by remember { mutableStateOf<Set<String>?>(null) }
    val scope = rememberCoroutineScope()
    DisposableEffect(context) {
        var pending: Job? = null
        fun refresh() {
            pending?.cancel()
            pending = scope.launch {
                installed = withContext(Dispatchers.IO) {
                    glassApplications.mapNotNull { item ->
                        try {
                            context.packageManager.getApplicationInfo(item.packageName, 0)
                            item.packageName
                        } catch (_: android.content.pm.PackageManager.NameNotFoundException) { null }
                    }.toSet()
                }
            }
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (glassApplications.any { it.packageName == intent.data?.schemeSpecificPart }) refresh()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED); addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED); addDataScheme("package")
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        refresh()
        onDispose { pending?.cancel(); context.unregisterReceiver(receiver) }
    }
    return installed
}

@Composable
internal fun InstalledGlassApplications(onNavigate: (SettingsDestination) -> Unit) {
    val installed = rememberInstalledGlassPackages()
    val context = LocalContext.current
    val groups = remember(installed) {
        glassApplications.filter { installed?.contains(it.packageName) == true }.groupBy { it.category }
    }
        if (installed == null || groups.isEmpty()) SettingsSection {
        SettingItem(if (installed == null) "Поиск установленных приложений…" else "Поддерживаемые приложения не установлены", "")
    }
    groups.forEach { (category, apps) ->
        SettingsSection(topLabel = category) {
            apps.forEach { app ->
                NavigationSettingItem(app.name, "", onClick = { onNavigate(app.destination) },
                    leadingContent = { HomeAppIcon(app.packageName) })
            }
        }
    }
    SettingsSection(topLabel = "Другие приложения с полноценным эффектом матового стекла") {
        NavigationSettingItem("F1Info", "", onClick = { context.openWebPage("https://github.com/AritxOnly/F1Info") })
        NavigationSettingItem("HyperPiliPlus", "", onClick = { context.openWebPage("https://github.com/AritxOnly/Hyper-PiliPlus") })
    }
}
