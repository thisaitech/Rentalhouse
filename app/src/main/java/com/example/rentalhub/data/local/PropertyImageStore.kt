package com.example.rentalhub.data.local

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Copies picked property photos into app-private storage. Content URIs from the
 * photo picker are only readable for the lifetime of the picker grant, so the
 * bytes have to be owned by the app before the path can be persisted.
 */
@Singleton
class PropertyImageStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val directory: File
        get() = File(context.filesDir, "property_images").apply { mkdirs() }

    fun save(sourceUri: Uri): String? = try {
        val file = File(directory, "prop_${System.currentTimeMillis()}_${(0..9999).random()}.jpg")
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        if (file.length() > 0) file.absolutePath else null
    } catch (_: Exception) {
        null
    }

    fun delete(path: String) {
        runCatching { File(path).takeIf { it.startsWith(directory) }?.delete() }
    }
}
