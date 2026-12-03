package com.quliu.app

import android.app.Application
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import android.util.Size
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.DataSource
import coil.decode.VideoFrameDecoder
import coil.disk.DiskCache
import coil.fetch.DrawableResult
import coil.fetch.FetchResult
import coil.fetch.Fetcher
import coil.memory.MemoryCache
import coil.request.Options
import coil.size.pxOrElse

class QuliuApp : Application(), ImageLoaderFactory {
    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .components {
                add(MediaStoreVideoThumbnailFetcher.Factory())
                add(VideoFrameDecoder.Factory())
            }
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("quliu_img_cache"))
                    .maxSizeBytes(128L * 1024L * 1024L)
                    .build()
            }
            .crossfade(false)
            .build()
    }
}

private class MediaStoreVideoThumbnailFetcher(
    private val uri: Uri,
    private val options: Options
) : Fetcher {
    override suspend fun fetch(): FetchResult? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val reqW = options.size.width.pxOrElse { 512 }.coerceIn(128, 1080)
        val reqH = options.size.height.pxOrElse { 512 }.coerceIn(128, 1080)
        val bmp = runCatching {
            options.context.contentResolver.loadThumbnail(uri, Size(reqW, reqH), null)
        }.getOrNull() ?: return null
        return DrawableResult(
            drawable = BitmapDrawable(options.context.resources, bmp),
            isSampled = true,
            dataSource = DataSource.DISK
        )
    }

    class Factory : Fetcher.Factory<Uri> {
        override fun create(data: Uri, options: Options, imageLoader: ImageLoader): Fetcher? {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
            val isMediaVideo = data.scheme == "content" &&
                data.authority == "media" &&
                data.toString().contains("/video/", ignoreCase = true)
            return if (isMediaVideo) MediaStoreVideoThumbnailFetcher(data, options) else null
        }
    }
}
