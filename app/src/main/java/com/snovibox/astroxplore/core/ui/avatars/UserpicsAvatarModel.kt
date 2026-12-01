package com.snovibox.astroxplore.core.ui.avatars

import android.content.Context

data class UserpicAvatarItem(
    val id: String,
    val filename: String,
    val assetUrl: String
)

object UserpicsAvatarRepository {
    fun getAvailableAvatars(context: Context): List<UserpicAvatarItem> {
        return try {
            val fileList = context.assets.list("avatars")
                ?.filter { it.endsWith(".svg", ignoreCase = true) }
                ?.sorted()
            if (!fileList.isNullOrEmpty()) {
                fileList.map { filename ->
                    UserpicAvatarItem(
                        id = filename,
                        filename = filename,
                        assetUrl = "file:///android_asset/avatars/$filename"
                    )
                }
            } else {
                fallbackAvatars()
            }
        } catch (_: Exception) {
            fallbackAvatars()
        }
    }

    fun resolveAvatar(context: Context, avatarId: String?): UserpicAvatarItem {
        val list = getAvailableAvatars(context)
        if (avatarId.isNullOrBlank()) {
            return list.firstOrNull() ?: fallbackAvatars().first()
        }
        val match = list.find { it.id.equals(avatarId, ignoreCase = true) || it.filename.equals(avatarId, ignoreCase = true) }
        if (match != null) return match

        // Handle legacy or extension-less IDs (e.g. "userpic_astro_001")
        val matchWithExt = list.find { it.filename.startsWith(avatarId, ignoreCase = true) }
        return matchWithExt ?: list.firstOrNull() ?: fallbackAvatars().first()
    }

    private fun fallbackAvatars(): List<UserpicAvatarItem> {
        return (1..95).map { index ->
            val numStr = String.format("%03d", index)
            val filename = "userpic_astro_$numStr.svg"
            UserpicAvatarItem(
                id = filename,
                filename = filename,
                assetUrl = "file:///android_asset/avatars/$filename"
            )
        }
    }
}
