package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.ui.theme.SurfaceLighter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Memory-bounded, background-decoded drawable bitmap cache.
 *
 * Eliminates UI-thread JPEG decoding stalls caused by [painterResource] on large bundled
 * posters and thumbnails by decoding downsampled bitmaps strictly on [Dispatchers.IO]
 * using `BitmapFactory.Options.inSampleSize` and `RGB_565` (half memory & 2x faster GPU upload).
 */
object FastBitmapVault {
    // 28 MB cache — holds all 14 thumbnails + active full-size Gym posters + app logos effortlessly
    private const val CACHE_SIZE_KB = 28 * 1024

    private val cache = object : LruCache<String, ImageBitmap>(CACHE_SIZE_KB) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            // Approximate KB (RGB_565 = 2 bytes/px, ARGB_8888 = 4 bytes/px; estimate conservatively at 3)
            return ((value.width * value.height * 3) / 1024).coerceAtLeast(1)
        }
    }

    private fun key(@DrawableRes resId: Int, maxPx: Int): String = "${resId}_$maxPx"

    fun getCached(@DrawableRes resId: Int, maxPx: Int): ImageBitmap? = cache.get(key(resId, maxPx))

    suspend fun load(
        context: Context,
        @DrawableRes resId: Int,
        maxPx: Int,
        opaque: Boolean = true
    ): ImageBitmap? {
        val k = key(resId, maxPx)
        cache.get(k)?.let { return it }

        val appCtx = context.applicationContext
        return withContext(Dispatchers.IO) {
            cache.get(k)?.let { return@withContext it }
            val decoded = decodeSampledBitmap(appCtx, resId, maxPx, opaque) ?: return@withContext null
            val imageBitmap = decoded.asImageBitmap()
            cache.put(k, imageBitmap)
            imageBitmap
        }
    }

    suspend fun prewarm(
        context: Context,
        resIds: List<Int>,
        maxPx: Int,
        opaque: Boolean = true
    ) {
        val appCtx = context.applicationContext
        withContext(Dispatchers.IO) {
            for (resId in resIds) {
                val k = key(resId, maxPx)
                if (cache.get(k) != null) continue
                val decoded = decodeSampledBitmap(appCtx, resId, maxPx, opaque)
                if (decoded != null) {
                    cache.put(k, decoded.asImageBitmap())
                }
            }
        }
    }

    private fun decodeSampledBitmap(
        context: Context,
        @DrawableRes resId: Int,
        maxPx: Int,
        opaque: Boolean
    ): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, resId, bounds)
            val rawW = bounds.outWidth
            val rawH = bounds.outHeight
            if (rawW <= 0 || rawH <= 0) return null

            var sampleSize = 1
            while ((rawW / (sampleSize * 2)) >= maxPx && (rawH / (sampleSize * 2)) >= maxPx) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = if (opaque) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeResource(context.resources, resId, decodeOpts)
        } catch (_: Throwable) {
            null
        }
    }
}

/**
 * Drop-in zero-jank replacement for `Image(painterResource(...))` on large JPEG/PNG drawables.
 * Reads synchronously from [FastBitmapVault] if already cached (0ms), otherwise decodes off the
 * main thread on [Dispatchers.IO] so scrolling, swiping, and tab switches never drop frames.
 */
@Composable
fun FastDrawableImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    maxPx: Int,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    opaque: Boolean = true,
    placeholderColor: Color = SurfaceLighter
) {
    val context = LocalContext.current
    var bitmap by remember(resId, maxPx) {
        mutableStateOf(FastBitmapVault.getCached(resId, maxPx))
    }

    LaunchedEffect(resId, maxPx) {
        if (bitmap == null) {
            bitmap = FastBitmapVault.load(context, resId, maxPx, opaque)
        }
    }

    val loaded = bitmap
    if (loaded != null) {
        Image(
            bitmap = loaded,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Box(modifier = modifier.background(placeholderColor))
    }
}
