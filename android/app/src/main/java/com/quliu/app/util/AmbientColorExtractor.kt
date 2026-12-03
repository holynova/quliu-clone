package com.quliu.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.util.Size

/**
 * Extracts a deep atmospheric ambient tint from any local asset or MediaStore image
 * so the background breathes dynamically with each photo (matching Linger's living backdrop).
 */
object AmbientColorExtractor {

    fun extract(context: Context, uriString: String, fallbackArgb: Int): Int = runCatching {
        val bmp = decodeTinyBitmap(context, uriString) ?: return@runCatching fallbackArgb
        val w = bmp.width
        val h = bmp.height
        val pixels = IntArray(w * h)
        bmp.getPixels(pixels, 0, w, 0, 0, w, h)
        bmp.recycle()

        var rSum = 0.0
        var gSum = 0.0
        var bSum = 0.0
        var weightSum = 0.0

        for (px in pixels) {
            val r = Color.red(px)
            val g = Color.green(px)
            val b = Color.blue(px)
            val max = maxOf(r, g, b)
            val min = minOf(r, g, b)
            val sat = if (max == 0) 0.0 else (max - min).toDouble() / max
            val weight = 0.5 + sat * 2.4
            rSum += r * weight
            gSum += g * weight
            bSum += b * weight
            weightSum += weight
        }

        if (weightSum <= 0.0) return@runCatching fallbackArgb
        val dr = ((rSum / weightSum) * 0.44).toInt().coerceIn(14, 108)
        val dg = ((gSum / weightSum) * 0.44).toInt().coerceIn(14, 108)
        val db = ((bSum / weightSum) * 0.44).toInt().coerceIn(14, 108)
        Color.rgb(dr, dg, db)
    }.getOrDefault(fallbackArgb)

    private fun decodeTinyBitmap(context: Context, uriString: String): Bitmap? {
        if (uriString.startsWith("file:///android_asset/")) {
            val assetPath = uriString.removePrefix("file:///android_asset/")
            val opts = BitmapFactory.Options().apply { inSampleSize = 16 }
            return context.assets.open(assetPath).use { BitmapFactory.decodeStream(it, null, opts) }
        }
        val uri = Uri.parse(uriString)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val thumb = runCatching {
                context.contentResolver.loadThumbnail(uri, Size(48, 48), null)
            }.getOrNull()
            if (thumb != null) return thumb
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = 16 }
        return context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        }
    }
}
