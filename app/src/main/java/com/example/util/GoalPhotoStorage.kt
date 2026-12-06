package com.example.util

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object GoalPhotoStorage {
    /**
     * Copies a photo picked via the zero-permission Android Photo Picker into
     * app-private internal storage so it persists permanently without storage permissions.
     */
    suspend fun copyPickedPhotoToInternal(context: Context, sourceUri: Uri): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.filesDir, "goal_photos").apply { mkdirs() }
                val destFile = File(dir, "goal_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null
                destFile.absolutePath
            }.getOrNull()
        }
}
