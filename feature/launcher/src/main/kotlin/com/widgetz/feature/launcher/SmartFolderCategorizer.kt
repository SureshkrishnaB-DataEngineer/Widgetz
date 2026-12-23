package com.widgetz.feature.launcher

import com.widgetz.core.model.DeviceAppInfo

/**
 * FR-503: Offline rule-based Smart Folders categorizer for the built-in launcher.
 * Zero permissions, zero network calls, 100% deterministic.
 */
object SmartFolderCategorizer {
    fun categorize(apps: List<DeviceAppInfo>): Map<String, List<DeviceAppInfo>> {
        val buckets = linkedMapOf<String, MutableList<DeviceAppInfo>>()
        apps.forEach { app ->
            val key = "${app.label} ${app.packageName}".lowercase()
            val folder = when {
                key.contains("chat") || key.contains("mail") || key.contains("msg") ||
                    key.contains("sms") || key.contains("social") || key.contains("phone") ||
                    key.contains("dial") || key.contains("whatsapp") || key.contains("telegram") -> "Social"
                key.contains("music") || key.contains("video") || key.contains("photo") ||
                    key.contains("gallery") || key.contains("camera") || key.contains("youtube") ||
                    key.contains("spotify") || key.contains("media") -> "Media"
                key.contains("note") || key.contains("calendar") || key.contains("doc") ||
                    key.contains("office") || key.contains("task") || key.contains("drive") -> "Productivity"
                key.contains("file") || key.contains("clock") || key.contains("calc") ||
                    key.contains("setting") || key.contains("store") || key.contains("map") -> "Tools"
                else -> "Explore"
            }
            buckets.getOrPut(folder) { mutableListOf() }.add(app)
        }
        return buckets
    }
}
