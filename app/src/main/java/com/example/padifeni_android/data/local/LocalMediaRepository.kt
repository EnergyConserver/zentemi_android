package com.example.padifeni_android.data.local

import android.content.Context
import java.util.UUID

/**
 * Resuelve los recursos multimedia locales empaquetados en el APK (`res/drawable` y `res/raw`)
 * a partir del UUID de cada término del catálogo.
 *
 * @property context Contexto usado para resolver identificadores de recursos por nombre.
 */
class LocalMediaRepository(private val context: Context) {

    /** Normaliza un UUID válido reemplazando guiones por guiones bajos para empatar nombres de recursos Android. */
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

    /** Devuelve el `R.drawable.img_<uuid>` asociado o `null` si no existe recurso local. */
    fun imageId(uuid: String): Int? = resource(uuid, "img", "drawable")
    /** Devuelve el `R.raw.audio_<uuid>` asociado o `null` si no existe pista local. */
    fun audioId(uuid: String): Int? = resource(uuid, "audio", "raw")
}