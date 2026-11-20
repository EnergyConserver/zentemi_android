package com.example.padifeni_android.data.local

import android.content.Context
import java.util.UUID

class LocalMediaRepository(private val context: Context) {

    private fun normalized(uuid: String): String? = try {
        UUID.fromString(uuid).toString().replace("-", "_")
    } catch (_: IllegalArgumentException) {
        null
    }

    private fun resource(uuid: String, prefix: String, type: String): Int? {
        val key = normalized(uuid) ?: return null
        val id = context.resources.getIdentifier("${prefix}_$key", type, context.packageName)
        return id.takeIf { it != 0 }
    }

    fun imageId(uuid: String): Int? = resource(uuid, "img", "drawable")
    fun audioId(uuid: String): Int? = resource(uuid, "audio", "raw")
}