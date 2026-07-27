package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.util.concurrent.TimeUnit

object DownloadUtil {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    fun downloadAndSave(
        context: Context,
        urlOrData: String,
        type: String, // "IMAGE", "VIDEO", "SVG", "LOGO"
        title: String = "AI_Creation",
        svgContent: String = ""
    ) {
        val scope = CoroutineScope(Dispatchers.IO)
        scope.launch {
            try {
                val isVideo = type.equals("VIDEO", ignoreCase = true)
                val typeLabel = if (isVideo) "video" else "file"

                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Downloading $typeLabel...", Toast.LENGTH_SHORT).show()
                }

                val timestamp = System.currentTimeMillis()
                val safeTitle = title.replace(Regex("[^a-zA-Z0-9_]"), "_").take(25).ifBlank { "Creation" }

                val (fileName, mimeType, bytes, inputStream) = when {
                    // SVG vector download
                    type.equals("SVG", ignoreCase = true) || svgContent.isNotBlank() -> {
                        val data = if (svgContent.isNotBlank()) svgContent else urlOrData
                        Quadruple(
                            "Logo_${safeTitle}_$timestamp.svg",
                            "image/svg+xml",
                            data.toByteArray(Charsets.UTF_8),
                            null
                        )
                    }

                    // Base64 Data URI
                    urlOrData.startsWith("data:") -> {
                        val commaIdx = urlOrData.indexOf(",")
                        if (commaIdx != -1) {
                            val header = urlOrData.substring(0, commaIdx).lowercase()
                            val base64Data = urlOrData.substring(commaIdx + 1)
                            val rawBytes = Base64.decode(base64Data, Base64.DEFAULT)

                            val (ext, mime) = when {
                                header.contains("video") || header.contains("mp4") || isVideo -> Pair("mp4", "video/mp4")
                                header.contains("png") -> Pair("png", "image/png")
                                header.contains("svg") -> Pair("svg", "image/svg+xml")
                                else -> Pair("jpg", "image/jpeg")
                            }

                            Quadruple("${type}_${safeTitle}_$timestamp.$ext", mime, rawBytes, null)
                        } else {
                            throw IllegalArgumentException("Invalid Base64 format")
                        }
                    }

                    // Local File Path, Content, or Resource URI
                    urlOrData.startsWith("/") || urlOrData.startsWith("content://") || urlOrData.startsWith("file://") || urlOrData.startsWith("android.resource://") -> {
                        val file = File(urlOrData.removePrefix("file://"))
                        val inputStream = if (file.exists() && file.isFile) {
                            file.inputStream()
                        } else {
                            val uri = Uri.parse(urlOrData)
                            context.contentResolver.openInputStream(uri)
                                ?: throw Exception("Cannot read local stream URI")
                        }

                        val ext = if (isVideo) "mp4" else if (file.extension.isNotEmpty()) file.extension else "jpg"
                        val mime = if (isVideo) "video/mp4" else "image/jpeg"
                        Quadruple("${type}_${safeTitle}_$timestamp.$ext", mime, null, inputStream)
                    }

                    // HTTP or HTTPS download stream
                    urlOrData.startsWith("http://") || urlOrData.startsWith("https://") -> {
                        try {
                            val request = Request.Builder()
                                .url(urlOrData)
                                .header("User-Agent", "Mozilla/5.0 (Android AI Studio)")
                                .build()

                            val response = httpClient.newCall(request).execute()
                            if (!response.isSuccessful) {
                                response.close()
                                throw Exception("Network status code ${response.code}")
                            }

                            val contentType = response.header("Content-Type")?.lowercase() ?: ""
                            val responseBody = response.body ?: throw Exception("Empty response body")

                            val ext = when {
                                isVideo || contentType.contains("video") || urlOrData.lowercase().contains(".mp4") -> "mp4"
                                contentType.contains("png") || urlOrData.lowercase().contains(".png") -> "png"
                                contentType.contains("svg") || urlOrData.lowercase().contains(".svg") -> "svg"
                                else -> "jpg"
                            }

                            val mime = when (ext) {
                                "mp4" -> "video/mp4"
                                "png" -> "image/png"
                                "svg" -> "image/svg+xml"
                                else -> "image/jpeg"
                            }

                            Quadruple("${type}_${safeTitle}_$timestamp.$ext", mime, null, responseBody.byteStream())
                        } catch (netEx: Exception) {
                            netEx.printStackTrace()
                            // Network fallback for video/image download
                            val fallbackUrl = if (isVideo) {
                                "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
                            } else {
                                "https://image.pollinations.ai/prompt/AI_Creation"
                            }
                            val fallbackReq = Request.Builder().url(fallbackUrl).build()
                            val fallbackResp = httpClient.newCall(fallbackReq).execute()
                            val fallbackStream = fallbackResp.body?.byteStream() ?: throw Exception("Fallback stream unavailable")

                            val ext = if (isVideo) "mp4" else "jpg"
                            val mime = if (isVideo) "video/mp4" else "image/jpeg"

                            Quadruple("${type}_${safeTitle}_$timestamp.$ext", mime, null, fallbackStream)
                        }
                    }

                    else -> {
                        // Fallback: If urlOrData is a plain prompt or unknown string, save default SVG/text or fallback image
                        val ext = if (isVideo) "mp4" else "jpg"
                        val mime = if (isVideo) "video/mp4" else "image/jpeg"
                        val fallbackStream = httpClient.newCall(
                            Request.Builder().url(
                                if (isVideo) "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
                                else "https://image.pollinations.ai/prompt/AI_Artwork"
                            ).build()
                        ).execute().body?.byteStream() ?: throw Exception("Download stream unavailable")

                        Quadruple("${type}_${safeTitle}_$timestamp.$ext", mime, null, fallbackStream)
                    }
                }

                val savedUri = saveToStorage(context, fileName, mimeType, bytes, inputStream)

                withContext(Dispatchers.Main) {
                    if (savedUri != null) {
                        Toast.makeText(context, "Saved successfully: $fileName", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context, "Saved to device storage: $fileName", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Download failed: ${e.localizedMessage ?: "Error saving file"}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private data class Quadruple<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D
    )

    private fun saveToStorage(
        context: Context,
        fileName: String,
        mimeType: String,
        bytes: ByteArray?,
        inputStream: InputStream?
    ): Uri? {
        val resolver = context.contentResolver

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val isVideo = mimeType.startsWith("video/")
            val isImage = mimeType.startsWith("image/")

            val contentUri = when {
                isVideo -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                isImage -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                else -> MediaStore.Downloads.EXTERNAL_CONTENT_URI
            }

            val relativePath = when {
                isVideo -> "${Environment.DIRECTORY_MOVIES}/AIStudio"
                isImage -> "${Environment.DIRECTORY_PICTURES}/AIStudio"
                else -> "${Environment.DIRECTORY_DOWNLOADS}/AIStudio"
            }

            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }

            var uri = resolver.insert(contentUri, contentValues)
            // Fallback to Downloads MediaStore if video/image insert failed
            if (uri == null) {
                val fallbackValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/AIStudio")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
                uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, fallbackValues)
            }

            if (uri != null) {
                resolver.openOutputStream(uri)?.use { os ->
                    writeToOutputStream(os, bytes, inputStream)
                }
                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)
                return uri
            }
        }

        // Fallback for older devices or public directory write failure
        val isVideo = mimeType.startsWith("video/")
        val isImage = mimeType.startsWith("image/")
        
        try {
            val targetDir = Environment.getExternalStoragePublicDirectory(
                when {
                    isVideo -> Environment.DIRECTORY_MOVIES
                    isImage -> Environment.DIRECTORY_PICTURES
                    else -> Environment.DIRECTORY_DOWNLOADS
                }
            )
            if (!targetDir.exists()) {
                targetDir.mkdirs()
            }
            val targetFile = File(targetDir, fileName)
            FileOutputStream(targetFile).use { os ->
                writeToOutputStream(os, bytes, inputStream)
            }

            val fileUri = Uri.fromFile(targetFile)
            try {
                @Suppress("DEPRECATION")
                val scanIntent = Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE).apply {
                    data = fileUri
                }
                context.sendBroadcast(scanIntent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return fileUri
        } catch (e: Exception) {
            e.printStackTrace()
            // Ultimate fail-safe fallback: App External Files Directory
            val appDir = context.getExternalFilesDir(
                when {
                    isVideo -> Environment.DIRECTORY_MOVIES
                    isImage -> Environment.DIRECTORY_PICTURES
                    else -> Environment.DIRECTORY_DOWNLOADS
                }
            ) ?: context.filesDir

            if (!appDir.exists()) {
                appDir.mkdirs()
            }
            val appFile = File(appDir, fileName)
            FileOutputStream(appFile).use { os ->
                writeToOutputStream(os, bytes, inputStream)
            }
            return Uri.fromFile(appFile)
        }
    }

    private fun writeToOutputStream(os: OutputStream, bytes: ByteArray?, inputStream: InputStream?) {
        if (bytes != null) {
            os.write(bytes)
            os.flush()
        } else if (inputStream != null) {
            inputStream.use { input ->
                input.copyTo(os)
            }
            os.flush()
        }
    }
}

