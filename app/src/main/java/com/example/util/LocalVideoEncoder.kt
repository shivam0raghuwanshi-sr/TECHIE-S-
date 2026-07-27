package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.sin

object LocalVideoEncoder {

    suspend fun createCinematicVideo(
        context: Context,
        prompt: String,
        style: String,
        motionStyle: String,
        aspectRatio: String,
        posterImageUrl: String
    ): String = withContext(Dispatchers.IO) {
        val (rawWidth, rawHeight) = when (aspectRatio) {
            "9:16" -> Pair(360, 640)
            "1:1" -> Pair(480, 480)
            else -> Pair(640, 360) // 16:9
        }

        // Align dimensions to 16 for AVC encoder
        val encWidth = (rawWidth / 16) * 16
        val encHeight = (rawHeight / 16) * 16

        val outputDir = File(context.filesDir, "generated_videos").apply { mkdirs() }
        val outputFile = File(outputDir, "video_${System.currentTimeMillis()}.mp4")

        val frameRate = 15
        val durationSeconds = 3
        val totalFrames = frameRate * durationSeconds
        val bitRate = 1_500_000 // 1.5 Mbps

        var codec: MediaCodec? = null
        var muxer: MediaMuxer? = null

        try {
            val baseBitmap = loadBitmapFromUrlOrBase64(posterImageUrl, encWidth, encHeight)
                ?: createFallbackPosterBitmap(encWidth, encHeight, prompt, style)

            val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, encWidth, encHeight).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar)
                setInteger(MediaFormat.KEY_BIT_RATE, bitRate)
                setInteger(MediaFormat.KEY_FRAME_RATE, frameRate)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }

            codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec.start()

            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var trackIndex = -1
            var muxerStarted = false

            val bufferInfo = MediaCodec.BufferInfo()

            val frameBitmap = Bitmap.createBitmap(encWidth, encHeight, Bitmap.Config.ARGB_8888)
            val frameCanvas = Canvas(frameBitmap)

            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = encHeight * 0.045f
                isFakeBoldText = true
            }
            val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#00E5FF")
                textSize = encHeight * 0.028f
                isFakeBoldText = true
            }
            val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG)

            val displayTitle = prompt.take(38) + if (prompt.length > 38) "..." else ""
            val nv12Bytes = ByteArray(encWidth * encHeight * 3 / 2)

            for (i in 0 until totalFrames) {
                val progress = i.toFloat() / totalFrames // 0.0 to 1.0

                frameCanvas.drawColor(Color.BLACK)

                // Motion camera effect (Pan / Zoom)
                val matrix = Matrix()
                val scaleFactor = when (motionStyle) {
                    "Dynamic Zoom" -> 1.0f + (progress * 0.22f)
                    "Dolly Zoom" -> 1.25f - (progress * 0.18f)
                    "Orbit View" -> 1.12f + (sin(progress * Math.PI.toFloat()) * 0.08f)
                    else -> 1.15f // Cinematic Pan
                }

                val dx = when (motionStyle) {
                    "Cinematic Pan" -> (progress - 0.5f) * (encWidth * 0.12f)
                    "3D Motion" -> sin(progress * Math.PI.toFloat() * 2f) * (encWidth * 0.06f)
                    else -> 0f
                }
                val dy = when (motionStyle) {
                    "Cinematic Pan" -> sin(progress * Math.PI.toFloat()) * (encHeight * 0.04f)
                    else -> 0f
                }

                val scaledW = encWidth * scaleFactor
                val scaledH = encHeight * scaleFactor
                val tx = (encWidth - scaledW) / 2f + dx
                val ty = (encHeight - scaledH) / 2f + dy

                matrix.postScale(scaledW / baseBitmap.width, scaledH / baseBitmap.height)
                matrix.postTranslate(tx, ty)

                frameCanvas.drawBitmap(baseBitmap, matrix, paint)

                // Dynamic Lighting / Lens Flare Sweep
                val flareX = encWidth * (0.15f + progress * 0.7f)
                val flareY = encHeight * 0.28f
                val flareGradient = LinearGradient(
                    flareX - 180f, flareY - 180f, flareX + 180f, flareY + 180f,
                    Color.argb(40, 255, 230, 180), Color.TRANSPARENT, Shader.TileMode.CLAMP
                )
                overlayPaint.shader = flareGradient
                frameCanvas.drawCircle(flareX, flareY, 260f, overlayPaint)
                overlayPaint.shader = null

                // Lower Third Banner Overlay
                val bannerHeight = encHeight * 0.20f
                val topG = encHeight - bannerHeight
                val bgGradient = LinearGradient(
                    0f, topG - 30f, 0f, encHeight.toFloat(),
                    Color.TRANSPARENT, Color.argb(220, 10, 14, 26), Shader.TileMode.CLAMP
                )
                overlayPaint.shader = bgGradient
                frameCanvas.drawRect(0f, topG - 30f, encWidth.toFloat(), encHeight.toFloat(), overlayPaint)
                overlayPaint.shader = null

                // Title + Motion Tag Text
                frameCanvas.drawText(displayTitle, encWidth * 0.05f, encHeight - (bannerHeight * 0.45f), textPaint)
                frameCanvas.drawText("⚡ VEO CINEMATIC • $motionStyle • $style", encWidth * 0.05f, encHeight - (bannerHeight * 0.15f), tagPaint)

                // Convert frameBitmap to NV12 bytes
                convertBitmapToNv12(frameBitmap, encWidth, encHeight, nv12Bytes)

                // Feed to MediaCodec
                var inputQueued = false
                while (!inputQueued) {
                    val inputIndex = codec.dequeueInputBuffer(10000)
                    if (inputIndex >= 0) {
                        val inputBuffer = codec.getInputBuffer(inputIndex)
                        if (inputBuffer != null) {
                            inputBuffer.clear()
                            inputBuffer.put(nv12Bytes)
                            val pts = i * 1_000_000L / frameRate
                            codec.queueInputBuffer(inputIndex, 0, nv12Bytes.size, pts, 0)
                            inputQueued = true
                        }
                    }
                    val (tIdx, mStarted) = drainEncoder(codec, muxer, bufferInfo, false, trackIndex, muxerStarted)
                    trackIndex = tIdx
                    muxerStarted = mStarted
                }
            }

            // Signal EOS
            val inputIndex = codec.dequeueInputBuffer(10000)
            if (inputIndex >= 0) {
                val pts = totalFrames * 1_000_000L / frameRate
                codec.queueInputBuffer(inputIndex, 0, 0, pts, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
            }

            // Drain remaining buffers
            drainEncoder(codec, muxer, bufferInfo, true, trackIndex, muxerStarted)

            if (outputFile.exists() && outputFile.length() > 0) {
                outputFile.absolutePath
            } else ""
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        } finally {
            try { codec?.stop(); codec?.release() } catch (e: Exception) {}
            try { muxer?.stop(); muxer?.release() } catch (e: Exception) {}
        }
    }

    private fun drainEncoder(
        codec: MediaCodec,
        muxer: MediaMuxer,
        bufferInfo: MediaCodec.BufferInfo,
        endOfStream: Boolean,
        currentTrackIndex: Int,
        isMuxerStarted: Boolean
    ): Pair<Int, Boolean> {
        var trackIndex = currentTrackIndex
        var muxerStarted = isMuxerStarted

        while (true) {
            val outputBufferIndex = codec.dequeueOutputBuffer(bufferInfo, 10000)
            if (outputBufferIndex == MediaCodec.INFO_TRY_AGAIN_LATER) {
                if (!endOfStream) break
            } else if (outputBufferIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                if (!muxerStarted) {
                    val newFormat = codec.outputFormat
                    trackIndex = muxer.addTrack(newFormat)
                    muxer.start()
                    muxerStarted = true
                }
            } else if (outputBufferIndex >= 0) {
                val encodedData = codec.getOutputBuffer(outputBufferIndex)
                if (encodedData != null && bufferInfo.size > 0 && muxerStarted) {
                    encodedData.position(bufferInfo.offset)
                    encodedData.limit(bufferInfo.offset + bufferInfo.size)
                    muxer.writeSampleData(trackIndex, encodedData, bufferInfo)
                }
                codec.releaseOutputBuffer(outputBufferIndex, false)
                if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                    break
                }
            }
        }
        return Pair(trackIndex, muxerStarted)
    }

    private fun convertBitmapToNv12(bitmap: Bitmap, width: Int, height: Int, outNv12: ByteArray) {
        val argb = IntArray(width * height)
        bitmap.getPixels(argb, 0, width, 0, 0, width, height)
        var yIndex = 0
        var uvIndex = width * height

        var rowPtr = 0
        for (j in 0 until height) {
            val isEvenRow = (j and 1) == 0
            for (i in 0 until width) {
                val color = argb[rowPtr++]
                val r = (color shr 16) and 0xFF
                val g = (color shr 8) and 0xFF
                val b = color and 0xFF

                val y = ((66 * r + 129 * g + 25 * b + 128) shr 8) + 16
                outNv12[yIndex++] = if (y > 235) 235.toByte() else if (y < 16) 16.toByte() else y.toByte()

                if (isEvenRow && (i and 1) == 0) {
                    val u = ((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128
                    val v = ((112 * r - 94 * g - 18 * b + 128) shr 8) + 128
                    outNv12[uvIndex++] = if (u > 240) 240.toByte() else if (u < 16) 16.toByte() else u.toByte()
                    outNv12[uvIndex++] = if (v > 240) 240.toByte() else if (v < 16) 16.toByte() else v.toByte()
                }
            }
        }
    }

    private fun loadBitmapFromUrlOrBase64(urlOrData: String, width: Int, height: Int): Bitmap? {
        return try {
            if (urlOrData.startsWith("data:image/")) {
                val commaIdx = urlOrData.indexOf(",")
                if (commaIdx != -1) {
                    val base64 = urlOrData.substring(commaIdx + 1)
                    val bytes = Base64.decode(base64, Base64.DEFAULT)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                } else null
            } else if (urlOrData.startsWith("http://") || urlOrData.startsWith("https://")) {
                val url = URL(urlOrData)
                val connection = url.openConnection() as HttpURLConnection
                connection.connectTimeout = 8000
                connection.readTimeout = 8000
                connection.doInput = true
                connection.connect()
                val input: InputStream = connection.inputStream
                BitmapFactory.decodeStream(input)
            } else if (urlOrData.startsWith("/")) {
                BitmapFactory.decodeFile(urlOrData)
            } else null
        } catch (e: Exception) {
            null
        }
    }

    private fun createFallbackPosterBitmap(w: Int, h: Int, text: String, style: String): Bitmap {
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.parseColor("#0A0E1A"))

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), Color.parseColor("#00E5FF"), Color.parseColor("#A855F7"), Shader.TileMode.CLAMP)
        }
        canvas.drawCircle(w / 2f, h / 2f, Math.min(w, h) * 0.35f, paint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = h * 0.05f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText(text.take(30).uppercase(), w / 2f, h / 2f, textPaint)
        return bitmap
    }
}
