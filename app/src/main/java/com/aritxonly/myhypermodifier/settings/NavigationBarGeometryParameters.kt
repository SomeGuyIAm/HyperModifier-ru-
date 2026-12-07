package com.aritxonly.myhypermodifier

import org.json.JSONObject

internal data class NavigationBarGeometry(
    val leftMarginDp: Float = 0f,
    val maximumWidthDp: Float = 0f,
    val heightDp: Float = 0f,
) {
    fun normalized(): NavigationBarGeometry = copy(
        leftMarginDp = leftMarginDp.coerceIn(0f, 160f),
        maximumWidthDp = if (maximumWidthDp <= 0f) 0f
        else maximumWidthDp.coerceIn(160f, 600f),
        heightDp = if (heightDp <= 0f) 0f else heightDp.coerceIn(36f, 80f),
    )

    fun isEmpty(): Boolean = leftMarginDp == 0f && maximumWidthDp == 0f && heightDp == 0f
}

internal data class NavigationBarGeometryTarget(
    val key: String,
    val label: String,
)
internal object NavigationBarGeometryTargets {
    val all = listOf(
        NavigationBarGeometryTarget("QQ", "QQ"),
        NavigationBarGeometryTarget("微信", "WeChat"),
        NavigationBarGeometryTarget("Xiaomi Health", "Mi Fitness (Xiaomi Health)"),
        NavigationBarGeometryTarget("Market", "GetApps (Магазин приложений)"),
        NavigationBarGeometryTarget("MiHome", "Mi Home"),
        NavigationBarGeometryTarget("Amap", "Amap (Карты Gaode)"),
        NavigationBarGeometryTarget("Alipay classic", "Alipay"),
        NavigationBarGeometryTarget("Douyin", "Douyin"),
        NavigationBarGeometryTarget("Douyin Lite", "Douyin Lite"),
        NavigationBarGeometryTarget("快手", "Kuaishou"),
        NavigationBarGeometryTarget("快手极速版", "Kuaishou Lite"),
        NavigationBarGeometryTarget("QQ Music", "QQ Music"),
        NavigationBarGeometryTarget("Xiaomi Community", "Xiaomi Community"),
        NavigationBarGeometryTarget("Bilibili", "Bilibili"),
        NavigationBarGeometryTarget("PiliPlus", "PiliPlus"),
        NavigationBarGeometryTarget("Spotify", "Spotify"),
        NavigationBarGeometryTarget("拼多多", "Pinduoduo"),
        NavigationBarGeometryTarget("淘宝", "Taobao"),
        NavigationBarGeometryTarget("京东", "JD.com"),
        NavigationBarGeometryTarget("闲鱼", "Xianyu"),
        NavigationBarGeometryTarget("抖音商城", "Douyin Mall"),
        NavigationBarGeometryTarget("菜鸟", "Cainiao"),
    )
    val defaultKey: String = all.first().key
}

internal data class NavigationBarGeometryParameters(
    val syncAll: Boolean = false,
    val selectedTarget: String = NavigationBarGeometryTargets.defaultKey,
    val global: NavigationBarGeometry = NavigationBarGeometry(),
    val targets: Map<String, NavigationBarGeometry> = emptyMap(),
) {
    fun normalized(): NavigationBarGeometryParameters = copy(
        selectedTarget = selectedTarget.takeIf { key ->
            NavigationBarGeometryTargets.all.any { it.key == key }
        } ?: NavigationBarGeometryTargets.defaultKey,
        global = global.normalized(),
        targets = targets
            .filterKeys { key -> NavigationBarGeometryTargets.all.any { it.key == key } }
            .mapValues { (_, value) -> value.normalized() }
            .filterValues { value -> !value.isEmpty() },
    )

    fun activeGeometry(): NavigationBarGeometry =
        if (syncAll) global else targets[selectedTarget] ?: NavigationBarGeometry()

    fun withActiveGeometry(value: NavigationBarGeometry): NavigationBarGeometryParameters {
        val normalizedValue = value.normalized()
        return if (syncAll) {
            copy(global = normalizedValue)
        } else {
            copy(targets = if (normalizedValue.isEmpty()) {
                targets - selectedTarget
            } else {
                targets + (selectedTarget to normalizedValue)
            })
        }
    }

    fun encode(): String {
        val value = normalized()
        return JSONObject()
            .put("version", 1)
            .put("syncAll", value.syncAll)
            .put("selectedTarget", value.selectedTarget)
            .put("global", value.global.toJson())
            .put("targets", JSONObject().apply {
                value.targets.forEach { (key, geometry) -> put(key, geometry.toJson()) }
            })
            .toString()
    }

    companion object {
        val Default = NavigationBarGeometryParameters()

        fun decode(raw: String): NavigationBarGeometryParameters {
            if (raw.isBlank() || raw.length > 32_768) return Default
            return runCatching {
                val json = JSONObject(raw)
                require(json.optInt("version", 0) == 1)
                val targetsJson = json.optJSONObject("targets") ?: JSONObject()
                val targets = buildMap {
                    targetsJson.keys().forEach { key ->
                        targetsJson.optJSONObject(key)?.let { put(key, decodeGeometry(it)) }
                    }
                }
                NavigationBarGeometryParameters(
                    syncAll = json.optBoolean("syncAll", false),
                    selectedTarget = json.optString(
                        "selectedTarget",
                        NavigationBarGeometryTargets.defaultKey,
                    ),
                    global = json.optJSONObject("global")?.let(::decodeGeometry)
                        ?: NavigationBarGeometry(),
                    targets = targets,
                ).normalized()
            }.getOrDefault(Default)
        }

        private fun decodeGeometry(json: JSONObject) = NavigationBarGeometry(
            leftMarginDp = json.finiteFloat("leftMarginDp"),
            maximumWidthDp = json.finiteFloat("maximumWidthDp"),
            heightDp = json.finiteFloat("heightDp"),
        ).normalized()

        private fun JSONObject.finiteFloat(key: String): Float {
            val value = optDouble(key, 0.0)
            return if (value.isFinite()) value.toFloat() else 0f
        }
    }
}

private fun NavigationBarGeometry.toJson(): JSONObject = JSONObject()
    .put("leftMarginDp", leftMarginDp)
    .put("maximumWidthDp", maximumWidthDp)
    .put("heightDp", heightDp)
