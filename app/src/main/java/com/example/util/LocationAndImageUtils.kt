package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

data class LocationPreset(
    val labelKu: String,
    val latitude: Double,
    val longitude: Double
)

object LocationAndImageUtils {
    val halabjaPresets = listOf(
        LocationPreset("ناوەندی هەڵەبجە", 35.1785, 45.9868),
        LocationPreset("مۆنۆمێنتی هەڵەبجە", 35.1844, 45.9735),
        LocationPreset("تاڤگەی ئەحمەدئاوا", 35.3086, 46.0667),
        LocationPreset("سەرچاوەی زەڵم", 35.3097, 46.0861),
        LocationPreset("خورماڵ", 35.2994, 46.0289),
        LocationPreset("بیارە", 35.2256, 46.1208),
        LocationPreset("تەوێڵە", 35.2067, 46.1856),
        LocationPreset("شاخی شنروێ", 35.1583, 45.9958),
        LocationPreset("قەزای سیروان", 35.2336, 45.9017)
    )

    private val AT_COORDS_REGEX = Regex("""@(-?\d{1,2}\.\d+),(-?\d{1,3}\.\d+)""")
    private val QUERY_COORDS_REGEX = Regex("""(?:q|ll|destination|center|sll)=(-?\d{1,2}\.\d+)[,%2C+\s]+(-?\d{1,3}\.\d+)""")
    private val BANG_COORDS_REGEX = Regex("""!3d(-?\d{1,2}\.\d+)!4d(-?\d{1,3}\.\d+)""")
    private val PLAIN_COORDS_REGEX = Regex("""(-?\d{1,2}\.\d{3,})\s*[,،\s]\s*(-?\d{1,3}\.\d{3,})""")

    fun parseCoordinatesFromMapsInput(raw: String): Pair<Double, Double>? {
        val text = raw.trim()
        if (text.isEmpty()) return null
        val patterns = listOf(AT_COORDS_REGEX, QUERY_COORDS_REGEX, BANG_COORDS_REGEX, PLAIN_COORDS_REGEX)
        for (regex in patterns) {
            val match = regex.find(text) ?: continue
            val lat = match.groupValues[1].toDoubleOrNull() ?: continue
            val lng = match.groupValues[2].toDoubleOrNull() ?: continue
            if (lat in -90.0..90.0 && lng in -180.0..180.0) {
                return lat to lng
            }
        }
        return null
    }

    suspend fun encodeUriToBase64Jpeg(
        context: Context,
        uri: Uri,
        maxDimensionPx: Int = 900,
        maxBase64Chars: Int = 460_000
    ): String? = withContext(Dispatchers.IO) {
        try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val origW = boundsOpts.outWidth
            val origH = boundsOpts.outHeight
            if (origW <= 0 || origH <= 0) return@withContext null

            var sampleSize = 1
            while ((origW / sampleSize) > maxDimensionPx * 2 || (origH / sampleSize) > maxDimensionPx * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext null

            val maxSide = max(decoded.width, decoded.height)
            val scaled = if (maxSide > maxDimensionPx) {
                val scale = maxDimensionPx.toFloat() / maxSide.toFloat()
                val newW = (decoded.width * scale).roundToInt().coerceAtLeast(1)
                val newH = (decoded.height * scale).roundToInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(decoded, newW, newH, true).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            var quality = 76
            var resultBase64: String? = null
            val out = ByteArrayOutputStream()
            while (quality >= 36) {
                out.reset()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                if (encoded.length <= maxBase64Chars) {
                    resultBase64 = encoded
                    break
                }
                quality -= 10
            }
            scaled.recycle()
            resultBase64
        } catch (_: Exception) {
            null
        }
    }
}
