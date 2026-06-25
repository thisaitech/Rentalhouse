package com.example.rentalhub.data.local

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileImageStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun saveProfileImage(userId: Long, sourceUri: Uri): String? {
        return try {
            val file = profileFile(userId)
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            }
            file.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun profileFile(userId: Long): File =
        File(context.filesDir, "profile_$userId.jpg")
}
