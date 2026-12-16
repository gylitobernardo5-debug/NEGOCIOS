package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class DigitalFileManager(private val context: Context) {

    private val imagesDir: File by lazy {
        File(context.filesDir, "product_images").apply { mkdirs() }
    }

    private val productsDir: File by lazy {
        File(context.filesDir, "digital_products").apply { mkdirs() }
    }

    suspend fun copyImageToInternalStorage(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val destFile = File(imagesDir, "cover_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext Result.failure(IllegalStateException("Não foi possível ler a imagem selecionada."))
            Result.success(destFile.absolutePath)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    data class CopiedDigitalFile(
        val absolutePath: String,
        val displayName: String,
        val sizeLabel: String
    )

    suspend fun copyDigitalFileToInternalStorage(uri: Uri): Result<CopiedDigitalFile> = withContext(Dispatchers.IO) {
        try {
            val displayName = resolveDisplayName(uri) ?: "ficheiro_digital_${System.currentTimeMillis()}"
            val safeName = displayName.replace(Regex("[^a-zA-Z0-9._\\-]"), "_")
            val destFile = File(productsDir, "${UUID.randomUUID()}_$safeName")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext Result.failure(IllegalStateException("Não foi possível ler o ficheiro selecionado."))

            val sizeBytes = destFile.length()
            val sizeLabel = formatBytes(sizeBytes)
            Result.success(
                CopiedDigitalFile(
                    absolutePath = destFile.absolutePath,
                    displayName = displayName,
                    sizeLabel = sizeLabel
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun ensureBundledStarterDeliverable(fileName: String, title: String, contentBody: String): String =
        withContext(Dispatchers.IO) {
            val safeName = fileName.replace(Regex("[^a-zA-Z0-9._\\-]"), "_")
            val target = File(productsDir, safeName)
            if (!target.exists()) {
                target.writeText(
                    buildString {
                        appendLine("====================================================")
                        appendLine("MURIBA MARKET — ENTREGA DIGITAL OFICIAL")
                        appendLine("Produto: $title")
                        appendLine("====================================================")
                        appendLine()
                        appendLine(contentBody)
                    }
                )
            }
            target.absolutePath
        }

    fun openOrShareUnlockedFile(fileUriOrPath: String, fileName: String): Result<Unit> {
        return try {
            if (fileUriOrPath.startsWith("https://", ignoreCase = true)) {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(fileUriOrPath)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                return Result.success(Unit)
            }

            val file = File(fileUriOrPath)
            if (!file.exists()) {
                return Result.failure(IllegalStateException("Ficheiro não encontrado no dispositivo."))
            }

            val authority = "${context.packageName}.fileprovider"
            val contentUri = FileProvider.getUriForFile(context, authority, file)
            val mimeType = guessMimeType(fileName)

            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(viewIntent, "Abrir $fileName").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun resolveDisplayName(uri: Uri): String? {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIdx != -1 && cursor.moveToFirst()) {
                return cursor.getString(nameIdx)
            }
        }
        return uri.lastPathSegment
    }

    private fun formatBytes(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format("%.1f KB", kb)
        val mb = kb / 1024.0
        return String.format("%.1f MB", mb)
    }

    private fun guessMimeType(fileName: String): String {
        val lower = fileName.lowercase()
        return when {
            lower.endsWith(".pdf") -> "application/pdf"
            lower.endsWith(".zip") -> "application/zip"
            lower.endsWith(".mp4") -> "video/mp4"
            lower.endsWith(".mp3") -> "audio/mpeg"
            lower.endsWith(".png") -> "image/png"
            lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
            else -> "text/plain"
        }
    }
}
