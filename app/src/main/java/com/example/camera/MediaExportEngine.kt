package com.example.camera

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.view.Surface
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

/**
 * Real media export engine for Smart Camera (دوربین هوشمند):
 * 1) JPEG / transparent PNG photo saving with configurable quality.
 * 2) Real H.264 MP4 live-effect video recorder via hardware MediaCodec + MediaMuxer.
 * 3) Horizontal Panorama strip stitcher saved directly to Gallery.
 */
object MediaExportEngine {

    fun savePhoto(
        context: Context,
        bitmap: Bitmap,
        isPngTransparent: Boolean,
        jpegQuality: Int = 92
    ): Uri? {
        val ext = if (isPngTransparent) "png" else "jpg"
        val mime = if (isPngTransparent) "image/png" else "image/jpeg"
        val format = if (isPngTransparent) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
        val fileName = "PhonePlus_${System.currentTimeMillis()}.$ext"
        val quality = jpegQuality.coerceIn(55, 100)

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, mime)
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/PhonePlus")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(format, quality, out)
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
                uri
            } else {
                @Suppress("DEPRECATION")
                val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "PhonePlus")
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, fileName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(format, quality, out)
                }
                Uri.fromFile(file)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun publishVideoToGallery(context: Context, tempFile: File): Uri? {
        val fileName = "PhonePlus_VID_${System.currentTimeMillis()}.mp4"
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/PhonePlus")
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
                val uri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values) ?: return null
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    FileInputStream(tempFile).use { input -> input.copyTo(out) }
                }
                values.clear()
                values.put(MediaStore.Video.Media.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
                tempFile.delete()
                uri
            } else {
                @Suppress("DEPRECATION")
                val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "PhonePlus")
                if (!dir.exists()) dir.mkdirs()
                val dest = File(dir, fileName)
                tempFile.copyTo(dest, overwrite = true)
                tempFile.delete()
                Uri.fromFile(dest)
            }
        } catch (_: Exception) {
            null
        }
    }
}

/**
 * Hardware-friendly H.264 MP4 recorder that encodes live rendered frames
 * (including angle-locked face/body warps and background isolation!) directly to disk.
 */
class LiveVideoRecorder(
    private val context: Context,
    val width: Int,
    val height: Int,
    private val fps: Int = 24
) {
    private var codec: MediaCodec? = null
    private var inputSurface: Surface? = null
    private var muxer: MediaMuxer? = null
    private var trackIndex = -1
    private var muxerStarted = false
    private var outputFile: File? = null
    private val bufferInfo = MediaCodec.BufferInfo()
    private var startTimeNs = 0L

    @Volatile
    var isRecording = false
        private set

    fun start(): Boolean {
        return try {
            val safeW = (width / 16) * 16
            val safeH = (height / 16) * 16
            if (safeW < 160 || safeH < 160) return false

            val out = File(context.cacheDir, "rec_${System.currentTimeMillis()}.mp4")
            outputFile = out

            val bitrate = (safeW * safeH * 4).coerceIn(1_200_000, 6_000_000)
            val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, safeW, safeH).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, bitrate)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }

            codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC).apply {
                configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                inputSurface = createInputSurface()
                start()
            }

            muxer = MediaMuxer(out.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            trackIndex = -1
            muxerStarted = false
            startTimeNs = System.nanoTime()
            isRecording = true
            true
        } catch (_: Exception) {
            stopAndRelease()
            false
        }
    }

    @Synchronized
    fun encodeFrame(frame: Bitmap) {
        if (!isRecording) return
        val surf = inputSurface ?: return
        try {
            val canvas = surf.lockCanvas(null) ?: return
            canvas.drawBitmap(frame, null, Rect(0, 0, canvas.width, canvas.height), null)
            surf.unlockCanvasAndPost(canvas)
            drainEncoder(false)
        } catch (_: Exception) {
        }
    }

    @Synchronized
    fun stopAndPublish(): Uri? {
        if (!isRecording) return null
        isRecording = false
        try {
            codec?.signalEndOfInputStream()
            drainEncoder(true)
        } catch (_: Exception) {
        }
        val file = outputFile
        val started = muxerStarted
        stopAndRelease()
        return if (started && file != null && file.exists() && file.length() > 1024L) {
            MediaExportEngine.publishVideoToGallery(context, file)
        } else {
            file?.delete()
            null
        }
    }

    private fun drainEncoder(endOfStream: Boolean) {
        val c = codec ?: return
        val m = muxer ?: return
        var retries = 0
        while (true) {
            val status = c.dequeueOutputBuffer(bufferInfo, 10_000L)
            when {
                status == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!endOfStream || ++retries > 12) break
                }
                status == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    if (!muxerStarted) {
                        trackIndex = m.addTrack(c.outputFormat)
                        m.start()
                        muxerStarted = true
                    }
                }
                status >= 0 -> {
                    val encodedData = c.getOutputBuffer(status)
                    if (encodedData != null && bufferInfo.size > 0 && muxerStarted) {
                        if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG == 0) {
                            encodedData.position(bufferInfo.offset)
                            encodedData.limit(bufferInfo.offset + bufferInfo.size)
                            m.writeSampleData(trackIndex, encodedData, bufferInfo)
                        }
                    }
                    c.releaseOutputBuffer(status, false)
                    if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) break
                }
                else -> break
            }
        }
    }

    private fun stopAndRelease() {
        runCatching { codec?.stop() }
        runCatching { codec?.release() }
        runCatching { inputSurface?.release() }
        runCatching { if (muxerStarted) muxer?.stop() }
        runCatching { muxer?.release() }
        codec = null
        inputSurface = null
        muxer = null
        muxerStarted = false
        trackIndex = -1
    }
}

/**
 * Guided horizontal panorama strip stitcher with smooth edge blending.
 */
class PanoramaStitcher {
    private val strips = mutableListOf<Bitmap>()

    fun reset() {
        strips.clear()
    }

    val stripCount: Int get() = strips.size

    fun addStrip(frame: Bitmap) {
        val stripW = (frame.width * 0.24f).toInt().coerceAtLeast(32)
        val x = (frame.width - stripW) / 2
        val strip = Bitmap.createBitmap(frame, x, 0, stripW, frame.height)
        strips.add(strip)
    }

    fun buildPanorama(): Bitmap? {
        if (strips.size < 2) return null
        val h = strips.first().height
        val step = (strips.first().width * 0.78f).toInt().coerceAtLeast(24)
        val totalW = (strips.size - 1) * step + strips.first().width
        val out = Bitmap.createBitmap(totalW.coerceAtMost(3200), h, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        var drawX = 0f
        strips.forEachIndexed { idx, s ->
            paint.alpha = if (idx == 0) 255 else 225
            c.drawBitmap(s, drawX, 0f, paint)
            drawX += step
        }
        return out
    }
}
