package com.quliu.app.data.model

enum class MainTab {
    PHOTOS,
    VIDEOS,
    STATS
}

enum class MediaKind {
    PHOTO,
    VIDEO
}

enum class PhotoCategory(val label: String) {
    ALL("照片"),
    SCREENSHOT("截屏"),
    SELFIE("自拍"),
    LIVE("实况"),
    GIF("动图")
}

data class ExifMetadata(
    val deviceModel: String = "手机相机",
    val aperture: String = "f1.8",
    val shutter: String = "1/125 s",
    val iso: String = "ISO 100",
    val focalLength: String = "26 mm",
    val altitudeM: Int? = null
)

data class MediaItem(
    val id: Long,
    val kind: MediaKind,
    val category: PhotoCategory,
    val contentUri: String,
    val posterUri: String? = null,
    val displayName: String,
    val takenAtMillis: Long,
    val width: Int,
    val height: Int,
    val sizeBytes: Long,
    val durationMs: Long = 0L,
    val isFavorite: Boolean = false,
    val ambientColorArgb: Int = 0xFF2B231D.toInt(),
    val exif: ExifMetadata = ExifMetadata(),
    val provinceCity: String? = null,
    val landmark: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isDemo: Boolean = false,
    val exifLoaded: Boolean = false
)

data class CategoryDoneStats(
    val viewed: Int = 0,
    val deleted: Int = 0,
    val freedBytes: Long = 0L
)

data class DoneStats(
    val photos: CategoryDoneStats = CategoryDoneStats(),
    val screenshots: CategoryDoneStats = CategoryDoneStats(),
    val videos: CategoryDoneStats = CategoryDoneStats()
) {
    val totalFreedBytes: Long
        get() = photos.freedBytes + screenshots.freedBytes + videos.freedBytes
}

data class BatchSettings(
    val photoGroupSize: Int = 30,
    val videoGroupSize: Int = 15
) {
    companion object {
        val OPTIONS = listOf(15, 20, 30, 50, 100)
    }
}
