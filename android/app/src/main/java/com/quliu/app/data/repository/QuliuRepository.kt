package com.quliu.app.data.repository

import android.Manifest
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.IntentSender
import android.content.pm.PackageManager
import android.media.MediaMetadataRetriever
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import java.io.File
import androidx.exifinterface.media.ExifInterface
import com.quliu.app.data.db.DemoTrashedEntity
import com.quliu.app.data.db.DoneStatsEntity
import com.quliu.app.data.db.MediaMetaCacheEntity
import com.quliu.app.data.db.QuliuDao
import com.quliu.app.data.model.BatchSettings
import com.quliu.app.data.model.CategoryDoneStats
import com.quliu.app.data.model.DoneStats
import com.quliu.app.data.model.ExifMetadata
import com.quliu.app.data.model.MediaItem
import com.quliu.app.data.model.MediaKind
import com.quliu.app.data.model.PhotoCategory
import com.quliu.app.util.AmbientColorExtractor
import com.quliu.app.util.OfflineCityGeocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.roundToInt

class QuliuRepository(
    private val context: Context,
    private val dao: QuliuDao
) {
    private val prefs = context.getSharedPreferences("quliu_prefs", Context.MODE_PRIVATE)

    fun loadBatchSettings(): BatchSettings {
        val p = prefs.getInt("photo_group_size", 30)
        val v = prefs.getInt("video_group_size", 15)
        return BatchSettings(
            photoGroupSize = if (p in BatchSettings.OPTIONS) p else 30,
            videoGroupSize = if (v in BatchSettings.OPTIONS) v else 15
        )
    }

    fun saveBatchSettings(settings: BatchSettings) {
        prefs.edit()
            .putInt("photo_group_size", settings.photoGroupSize)
            .putInt("video_group_size", settings.videoGroupSize)
            .apply()
    }

    fun hasSeenGestureHint(): Boolean = prefs.getBoolean("has_seen_gesture_hint", false)

    fun markGestureHintSeen() {
        prefs.edit().putBoolean("has_seen_gesture_hint", true).apply()
    }

    fun hasMediaLocationPermission(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_MEDIA_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun clearMissingLocationCache() = withContext(Dispatchers.IO) {
        dao.clearMissingLocationCache()
    }
    suspend fun loadLibrary(useDemo: Boolean): List<MediaItem> = withContext(Dispatchers.IO) {
        val metaMap = dao.getAllMetaCache().associateBy { it.mediaId }
        if (useDemo) {
            val trashed = dao.getDemoTrashedIds().toSet()
            DemoMediaProvider.createDemoItems()
                .filterNot { trashed.contains(it.id) }
                .map { item ->
                    val m = metaMap[item.id]
                    if (m != null) item.copy(isFavorite = m.isFavorite) else item
                }
        } else {
            (queryDeviceImages(metaMap) + queryDeviceVideos(metaMap))
                .sortedByDescending { it.takenAtMillis }
        }
    }

    private fun queryDeviceImages(metaMap: Map<Long, MediaMetaCacheEntity>): List<MediaItem> {
        val list = mutableListOf<MediaItem>()
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else MediaStore.Images.Media.EXTERNAL_CONTENT_URI

        val proj = mutableListOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_TAKEN,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT,
            MediaStore.Images.Media.MIME_TYPE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            proj.add(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            proj.add(MediaStore.Images.Media.IS_FAVORITE)
        }

        val sel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            "${MediaStore.Images.Media.IS_TRASHED} = 0 AND ${MediaStore.Images.Media.SIZE} > 0"
        } else "${MediaStore.Images.Media.SIZE} > 0"

        val sort = "${MediaStore.Images.Media.DATE_TAKEN} DESC, ${MediaStore.Images.Media.DATE_ADDED} DESC"

        runCatching {
            context.contentResolver.query(collection, proj.toTypedArray(), sel, null, sort)?.use { c ->
                val idCol = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameCol = c.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                val takenCol = c.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN)
                val addedCol = c.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
                val sizeCol = c.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
                val wCol = c.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
                val hCol = c.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
                val mimeCol = c.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
                val bucketCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    c.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
                } else -1
                val favCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    c.getColumnIndex(MediaStore.Images.Media.IS_FAVORITE)
                } else -1

                while (c.moveToNext()) {
                    val id = c.getLong(idCol)
                    val name = c.getString(nameCol) ?: "IMG_$id.jpg"
                    val rawTaken = c.getLong(takenCol)
                    val rawAdded = c.getLong(addedCol)
                    val takenAt = when {
                        rawTaken > 100_000_000_000L -> rawTaken
                        rawAdded > 0L -> rawAdded * 1000L
                        else -> System.currentTimeMillis()
                    }
                    val mime = c.getString(mimeCol) ?: ""
                    val bucket = if (bucketCol >= 0) c.getString(bucketCol) ?: "" else ""
                    val sysFav = favCol >= 0 && c.getInt(favCol) == 1
                    val lower = name.lowercase(Locale.US)
                    val category = when {
                        bucket.contains("screenshot", true) || lower.contains("screenshot") || name.contains("截屏") ->
                            PhotoCategory.SCREENSHOT
                        mime.equals("image/gif", true) || lower.endsWith(".gif") ->
                            PhotoCategory.GIF
                        lower.contains("mvimg") || lower.contains("live") || lower.contains("motion") ->
                            PhotoCategory.LIVE
                        bucket.contains("selfie", true) || lower.contains("selfie") || lower.contains("front") ->
                            PhotoCategory.SELFIE
                        else -> PhotoCategory.ALL
                    }

                    val cached = metaMap[id]
                    val uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id).toString()
                    val resolvedCity = cached?.let {
                        if (it.latitude != null && it.longitude != null) {
                            OfflineCityGeocoder.formatLocationOrCoords(it.latitude, it.longitude) ?: it.provinceCity
                        } else it.provinceCity
                    }

                    list.add(
                        MediaItem(
                            id = id,
                            kind = MediaKind.PHOTO,
                            category = category,
                            contentUri = uri,
                            displayName = name,
                            takenAtMillis = takenAt,
                            width = c.getInt(wCol),
                            height = c.getInt(hCol),
                            sizeBytes = c.getLong(sizeCol),
                            isFavorite = cached?.isFavorite ?: sysFav,
                            ambientColorArgb = cached?.ambientColorArgb ?: 0xFF2B231D.toInt(),
                            exif = ExifMetadata(
                                deviceModel = cached?.deviceModel ?: Build.MODEL.orEmpty().ifBlank { "手机相机" },
                                aperture = cached?.aperture ?: "f1.8",
                                shutter = cached?.shutter ?: "1/125 s",
                                iso = cached?.iso ?: "ISO 100",
                                focalLength = cached?.focalLength ?: "26 mm",
                                altitudeM = cached?.altitudeM
                            ),
                            provinceCity = resolvedCity,
                            latitude = cached?.latitude,
                            longitude = cached?.longitude,
                            isDemo = false,
                            exifLoaded = cached?.deviceModel != null
                        )
                    )
                }
            }
        }
        return list
    }

    private fun queryDeviceVideos(metaMap: Map<Long, MediaMetaCacheEntity>): List<MediaItem> {
        val list = mutableListOf<MediaItem>()
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else MediaStore.Video.Media.EXTERNAL_CONTENT_URI

        val proj = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DATE_TAKEN,
            MediaStore.Video.Media.DATE_ADDED,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.WIDTH,
            MediaStore.Video.Media.HEIGHT,
            MediaStore.Video.Media.DURATION
        )
        val sel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            "${MediaStore.Video.Media.IS_TRASHED} = 0 AND ${MediaStore.Video.Media.SIZE} > 0"
        } else "${MediaStore.Video.Media.SIZE} > 0"

        val sort = "${MediaStore.Video.Media.DATE_TAKEN} DESC, ${MediaStore.Video.Media.DATE_ADDED} DESC"

        runCatching {
            context.contentResolver.query(collection, proj, sel, null, sort)?.use { c ->
                val idCol = c.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val nameCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                val takenCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_TAKEN)
                val addedCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
                val sizeCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                val wCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
                val hCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
                val durCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)

                while (c.moveToNext()) {
                    val rawId = c.getLong(idCol)
                    val uniqueId = rawId + 1_000_000_000_000L
                    val name = c.getString(nameCol) ?: "VID_$rawId.mp4"
                    val rawTaken = c.getLong(takenCol)
                    val rawAdded = c.getLong(addedCol)
                    val takenAt = when {
                        rawTaken > 100_000_000_000L -> rawTaken
                        rawAdded > 0L -> rawAdded * 1000L
                        else -> System.currentTimeMillis()
                    }
                    val cached = metaMap[uniqueId]
                    val uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, rawId).toString()
                    val resolvedCity = cached?.let {
                        if (it.latitude != null && it.longitude != null) {
                            OfflineCityGeocoder.formatLocationOrCoords(it.latitude, it.longitude) ?: it.provinceCity
                        } else it.provinceCity
                    }

                    list.add(
                        MediaItem(
                            id = uniqueId,
                            kind = MediaKind.VIDEO,
                            category = PhotoCategory.ALL,
                            contentUri = uri,
                            displayName = name,
                            takenAtMillis = takenAt,
                            width = c.getInt(wCol),
                            height = c.getInt(hCol),
                            sizeBytes = c.getLong(sizeCol),
                            durationMs = c.getLong(durCol),
                            isFavorite = cached?.isFavorite ?: false,
                            ambientColorArgb = cached?.ambientColorArgb ?: 0xFF1A2230.toInt(),
                            exif = ExifMetadata(
                                deviceModel = cached?.deviceModel ?: Build.MODEL.orEmpty().ifBlank { "手机录像" },
                                aperture = cached?.aperture ?: "f1.8",
                                shutter = cached?.shutter ?: "1/60 s",
                                iso = cached?.iso ?: "ISO 100",
                                focalLength = cached?.focalLength ?: "24 mm",
                                altitudeM = cached?.altitudeM
                            ),
                            provinceCity = resolvedCity,
                            latitude = cached?.latitude,
                            longitude = cached?.longitude,
                            isDemo = false,
                            exifLoaded = cached?.deviceModel != null
                        )
                    )
                }
            }
        }
        return list
    }

    /**
     * Enriches a single viewed photo/video with real EXIF parameters (aperture/shutter/ISO/focal/model/altitude),
     * offline GPS city name, and extracted ambient color, then caches in Room.
     */
    suspend fun enrichItemMetadata(item: MediaItem): MediaItem = withContext(Dispatchers.IO) {
        if (item.isDemo) {
            val ambient = AmbientColorExtractor.extract(context, item.posterUri ?: item.contentUri, item.ambientColorArgb)
            return@withContext item.copy(ambientColorArgb = ambient)
        }

        val ambient = AmbientColorExtractor.extract(context, item.contentUri, item.ambientColorArgb)
        val baseUri = Uri.parse(item.contentUri)
        val originalUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching { MediaStore.setRequireOriginal(baseUri) }.getOrDefault(baseUri)
        } else baseUri

        var exifMeta = item.exif
        var lat = item.latitude
        var lng = item.longitude
        var city = item.provinceCity
        var takenMillis = item.takenAtMillis

        if (item.kind == MediaKind.PHOTO) {
            val exifInterface = runCatching {
                context.contentResolver.openFileDescriptor(originalUri, "r")?.use { ExifInterface(it.fileDescriptor) }
            }.getOrNull() ?: runCatching {
                context.contentResolver.openInputStream(originalUri)?.use { ExifInterface(it) }
            }.getOrNull() ?: runCatching {
                context.contentResolver.openFileDescriptor(baseUri, "r")?.use { ExifInterface(it.fileDescriptor) }
            }.getOrNull()

            if (exifInterface != null) {
                val exifDateOrig = exifInterface.dateTimeOriginal
                if (exifDateOrig != null && exifDateOrig > 100_000_000_000L) {
                    takenMillis = exifDateOrig
                }

                val make = exifInterface.getAttribute(ExifInterface.TAG_MAKE)?.trim().orEmpty()
                val model = exifInterface.getAttribute(ExifInterface.TAG_MODEL)?.trim().orEmpty()
                val device = when {
                    model.isNotEmpty() && make.isNotEmpty() && !model.startsWith(make, true) -> "$make $model"
                    model.isNotEmpty() -> model
                    else -> item.exif.deviceModel
                }
                val fNum = exifInterface.getAttributeDouble(ExifInterface.TAG_F_NUMBER, -1.0)
                val aperture = if (fNum > 0) "f${String.format(Locale.US, "%.2f", fNum).trimEnd('0').trimEnd('.')}" else item.exif.aperture

                val exp = exifInterface.getAttributeDouble(ExifInterface.TAG_EXPOSURE_TIME, -1.0)
                val shutter = when {
                    exp >= 1.0 -> String.format(Locale.US, "%.1f s", exp)
                    exp > 0.0 -> "1/${(1.0 / exp).roundToInt().coerceAtLeast(1)} s"
                    else -> item.exif.shutter
                }

                val isoRaw = exifInterface.getAttribute(ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY)
                    ?: exifInterface.getAttribute(ExifInterface.TAG_ISO_SPEED)
                val iso = if (!isoRaw.isNullOrBlank()) "ISO ${isoRaw.split(",").first().trim()}" else item.exif.iso

                val fl35 = exifInterface.getAttributeInt(ExifInterface.TAG_FOCAL_LENGTH_IN_35MM_FILM, -1)
                val flRaw = exifInterface.getAttributeDouble(ExifInterface.TAG_FOCAL_LENGTH, -1.0)
                val focal = when {
                    fl35 > 0 -> "$fl35 mm"
                    flRaw > 0 -> "${flRaw.roundToInt()} mm"
                    else -> item.exif.focalLength
                }

                val altVal = exifInterface.getAltitude(Double.NaN)
                val altM = if (!altVal.isNaN()) altVal.roundToInt() else null

                exifMeta = ExifMetadata(device, aperture, shutter, iso, focal, altM)

                val ll = exifInterface.latLong
                if (ll != null && (ll[0] != 0.0 || ll[1] != 0.0)) {
                    lat = ll[0]
                    lng = ll[1]
                    city = OfflineCityGeocoder.formatLocationOrCoords(ll[0], ll[1])
                } else if (lat != null && lng != null) {
                    city = OfflineCityGeocoder.formatLocationOrCoords(lat, lng)
                }
            }
        } else {
            // Video ISO-6709 GPS metadata
            runCatching {
                val r = MediaMetadataRetriever()
                try {
                    runCatching { r.setDataSource(context, originalUri) }
                        .onFailure { r.setDataSource(context, baseUri) }
                    val loc = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_LOCATION)
                    if (!loc.isNullOrBlank()) {
                        val m = Regex("""([+-]\d+(?:\.\d+)?)([+-]\d+(?:\.\d+)?)""").find(loc)
                        if (m != null) {
                            val la = m.groupValues[1].toDoubleOrNull()
                            val ln = m.groupValues[2].toDoubleOrNull()
                            if (la != null && ln != null && (la != 0.0 || ln != 0.0)) {
                                lat = la
                                lng = ln
                                city = OfflineCityGeocoder.formatLocationOrCoords(la, ln)
                            }
                        }
                    }
                } finally {
                    runCatching { r.release() }
                }
            }
        }

        val updated = item.copy(
            takenAtMillis = takenMillis,
            ambientColorArgb = ambient,
            exif = exifMeta,
            provinceCity = city,
            latitude = lat,
            longitude = lng,
            exifLoaded = true
        )

        if (hasMediaLocationPermission() || (lat != null && lng != null)) {
            dao.upsertMetaCache(
                MediaMetaCacheEntity(
                    mediaId = item.id,
                    isFavorite = item.isFavorite,
                    ambientColorArgb = ambient,
                    deviceModel = exifMeta.deviceModel,
                    aperture = exifMeta.aperture,
                    shutter = exifMeta.shutter,
                    iso = exifMeta.iso,
                    focalLength = exifMeta.focalLength,
                    altitudeM = exifMeta.altitudeM,
                    provinceCity = city,
                    latitude = lat,
                    longitude = lng
                )
            )
        }
        updated
    }

    suspend fun toggleFavorite(item: MediaItem): Boolean = withContext(Dispatchers.IO) {
        val next = !item.isFavorite
        val prev = dao.getMetaCache(item.id)
        dao.upsertMetaCache(
            (prev ?: MediaMetaCacheEntity(mediaId = item.id)).copy(isFavorite = next)
        )
        next
    }

    suspend fun loadStats(): DoneStats = withContext(Dispatchers.IO) {
        val e = dao.getStats() ?: return@withContext DoneStats()
        DoneStats(
            photos = CategoryDoneStats(e.photoViewed, e.photoDeleted, e.photoFreedBytes),
            screenshots = CategoryDoneStats(e.screenshotViewed, e.screenshotDeleted, e.screenshotFreedBytes),
            videos = CategoryDoneStats(e.videoViewed, e.videoDeleted, e.videoFreedBytes)
        )
    }

    suspend fun saveStats(stats: DoneStats) = withContext(Dispatchers.IO) {
        dao.upsertStats(
            DoneStatsEntity(
                id = 1,
                photoViewed = stats.photos.viewed,
                photoDeleted = stats.photos.deleted,
                photoFreedBytes = stats.photos.freedBytes,
                screenshotViewed = stats.screenshots.viewed,
                screenshotDeleted = stats.screenshots.deleted,
                screenshotFreedBytes = stats.screenshots.freedBytes,
                videoViewed = stats.videos.viewed,
                videoDeleted = stats.videos.deleted,
                videoFreedBytes = stats.videos.freedBytes
            )
        )
    }

    fun hasDirectDeletePermission(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.R || Environment.isExternalStorageManager()
    }

    fun createSystemTrashIntentSender(items: List<MediaItem>): IntentSender? {
        val uris = items.filterNot { it.isDemo }.map { Uri.parse(it.contentUri) }
        if (uris.isEmpty()) return null
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            MediaStore.createTrashRequest(context.contentResolver, uris, true).intentSender
        } else null
    }

    /**
     * Deletes/trashes demo items and (when MANAGE_EXTERNAL_STORAGE or < API 30 is active) real device media
     * directly without triggering the Android system confirmation popup.
     * Returns the subset of items that actually succeeded.
     */
    suspend fun executeDirectTrashOrDemo(items: List<MediaItem>): List<MediaItem> = withContext(Dispatchers.IO) {
        val succeeded = mutableListOf<MediaItem>()
        val demos = items.filter { it.isDemo }
        if (demos.isNotEmpty()) {
            val now = System.currentTimeMillis()
            dao.insertDemoTrashed(demos.map { DemoTrashedEntity(it.id, now) })
            succeeded.addAll(demos)
        }

        val reals = items.filterNot { it.isDemo }
        if (reals.isNotEmpty() && hasDirectDeletePermission()) {
            for (real in reals) {
                val uri = Uri.parse(real.contentUri)
                var removed = false

                // 1. Prefer moving to MediaStore trash silently if OS permits
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    removed = runCatching {
                        val cv = ContentValues().apply {
                            put(MediaStore.MediaColumns.IS_TRASHED, 1)
                        }
                        context.contentResolver.update(uri, cv, null, null) > 0
                    }.getOrDefault(false)
                }

                // 2. Otherwise direct ContentResolver.delete (permitted with MANAGE_EXTERNAL_STORAGE)
                if (!removed) {
                    removed = runCatching {
                        context.contentResolver.delete(uri, null, null) > 0
                    }.getOrDefault(false)
                }

                // 3. Fallback: direct File.delete via DATA path + media rescan
                if (!removed) {
                    val filePath = runCatching {
                        context.contentResolver.query(
                            uri,
                            arrayOf(MediaStore.MediaColumns.DATA),
                            null,
                            null,
                            null
                        )?.use { c ->
                            if (c.moveToFirst()) c.getString(0) else null
                        }
                    }.getOrNull()
                    if (!filePath.isNullOrBlank()) {
                        val f = File(filePath)
                        if (f.exists() && f.delete()) {
                            removed = true
                            MediaScannerConnection.scanFile(context, arrayOf(filePath), null, null)
                        }
                    }
                }

                if (removed) {
                    succeeded.add(real)
                }
            }
        }
        succeeded
    }

    suspend fun restoreDemoItem(id: Long) = withContext(Dispatchers.IO) {
        dao.restoreDemoTrashed(id)
    }

    suspend fun resetAllDemoAndStats() = withContext(Dispatchers.IO) {
        dao.clearDemoTrashed()
        dao.clearStats()
    }
}
