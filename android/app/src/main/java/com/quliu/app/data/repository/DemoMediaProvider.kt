package com.quliu.app.data.repository

import com.quliu.app.data.model.ExifMetadata
import com.quliu.app.data.model.MediaItem
import com.quliu.app.data.model.MediaKind
import com.quliu.app.data.model.PhotoCategory
import java.time.ZonedDateTime

object DemoMediaProvider {
    private fun ts(iso: String): Long = ZonedDateTime.parse(iso).toInstant().toEpochMilli()

    private const val P = "file:///android_asset/demo_media/photos/"
    private const val V = "file:///android_asset/demo_media/videos/"

    fun createDemoItems(): List<MediaItem> = listOf(
        // Story 1: 2020-11-02 敦煌秋日 (3 photos + 1 video on same day for "回到那天")
        MediaItem(
            id = 1001L, kind = MediaKind.PHOTO, category = PhotoCategory.LIVE,
            contentUri = "${P}01-sunset.jpg", displayName = "IMG_5825.HEIC",
            takenAtMillis = ts("2020-11-02T18:12:00+08:00"), width = 3024, height = 4032,
            sizeBytes = 3_890_000L, isFavorite = true, ambientColorArgb = 0xFF633824.toInt(),
            exif = ExifMetadata("Apple iPhone SE (2nd generation)", "f1.8", "1/320 s", "ISO 64", "28 mm", 1245),
            provinceCity = "甘肃省酒泉市敦煌市", landmark = "大漠日落观景台",
            latitude = 40.0951, longitude = 94.6512, isDemo = true, exifLoaded = true
        ),
        MediaItem(
            id = 1002L, kind = MediaKind.PHOTO, category = PhotoCategory.LIVE,
            contentUri = "${P}02-autumn.jpg", displayName = "IMG_5812.HEIC",
            takenAtMillis = ts("2020-11-02T15:23:00+08:00"), width = 2028, height = 2704,
            sizeBytes = 3_480_000L, isFavorite = false, ambientColorArgb = 0xFF4F3618.toInt(),
            exif = ExifMetadata("Apple iPhone SE (2nd generation)", "f1.8", "1/714 s", "ISO 20", "28 mm", 1346),
            provinceCity = "甘肃省酒泉市敦煌市", landmark = "九层楼",
            latitude = 40.0419, longitude = 94.8091, isDemo = true, exifLoaded = true
        ),
        MediaItem(
            id = 1003L, kind = MediaKind.PHOTO, category = PhotoCategory.ALL,
            contentUri = "${P}06-mountain.jpg", displayName = "IMG_5819.HEIC",
            takenAtMillis = ts("2020-11-02T16:40:00+08:00"), width = 3024, height = 4032,
            sizeBytes = 4_120_000L, isFavorite = false, ambientColorArgb = 0xFF253944.toInt(),
            exif = ExifMetadata("Apple iPhone SE (2nd generation)", "f1.8", "1/1250 s", "ISO 25", "28 mm", 1218),
            provinceCity = "甘肃省酒泉市敦煌市", landmark = "鸣沙山月牙泉",
            latitude = 40.0886, longitude = 94.6689, isDemo = true, exifLoaded = true
        ),

        // Story 2: 2025-11-08 上海安福路猫连拍 (sharp + 2 blurs for burst cleanup in "回到那天")
        MediaItem(
            id = 1004L, kind = MediaKind.PHOTO, category = PhotoCategory.LIVE,
            contentUri = "${P}05-cat.jpg", displayName = "IMG_8901.HEIC",
            takenAtMillis = ts("2025-11-08T14:15:00+08:00"), width = 3024, height = 4032,
            sizeBytes = 4_250_000L, isFavorite = true, ambientColorArgb = 0xFF254236.toInt(),
            exif = ExifMetadata("vivo X200 Pro", "f1.57", "1/120 s", "ISO 160", "35 mm", 12),
            provinceCity = "上海市徐汇区", landmark = "安福路",
            latitude = 31.2136, longitude = 121.4426, isDemo = true, exifLoaded = true
        ),
        MediaItem(
            id = 1005L, kind = MediaKind.PHOTO, category = PhotoCategory.ALL,
            contentUri = "${P}05-cat-blur1.jpg", displayName = "IMG_8902_BLUR.JPG",
            takenAtMillis = ts("2025-11-08T14:15:18+08:00"), width = 3024, height = 4032,
            sizeBytes = 3_910_000L, isFavorite = false, ambientColorArgb = 0xFF2B3F37.toInt(),
            exif = ExifMetadata("vivo X200 Pro", "f1.57", "1/30 s", "ISO 400", "35 mm", 12),
            provinceCity = "上海市徐汇区", landmark = "安福路",
            latitude = 31.2136, longitude = 121.4426, isDemo = true, exifLoaded = true
        ),
        MediaItem(
            id = 1006L, kind = MediaKind.PHOTO, category = PhotoCategory.GIF,
            contentUri = "${P}05-cat-blur2.jpg", displayName = "IMG_8903_BURST.GIF",
            takenAtMillis = ts("2025-11-08T14:15:24+08:00"), width = 1440, height = 1920,
            sizeBytes = 6_480_000L, isFavorite = false, ambientColorArgb = 0xFF334039.toInt(),
            exif = ExifMetadata("vivo X200 Pro", "f1.57", "1/25 s", "ISO 640", "35 mm", 12),
            provinceCity = "上海市徐汇区", landmark = "安福路",
            latitude = 31.2136, longitude = 121.4426, isDemo = true, exifLoaded = true
        ),

        // Story 3: 2024-04-12 京都春夜
        MediaItem(
            id = 1007L, kind = MediaKind.PHOTO, category = PhotoCategory.LIVE,
            contentUri = "${P}03-kyoto.jpg", displayName = "DSCF4021.JPG",
            takenAtMillis = ts("2024-04-12T18:48:00+09:00"), width = 4000, height = 5333,
            sizeBytes = 7_820_000L, isFavorite = true, ambientColorArgb = 0xFF4B2F1F.toInt(),
            exif = ExifMetadata("FUJIFILM X100VI", "f2.0", "1/160 s", "ISO 800", "35 mm", 68),
            provinceCity = "日本·京都市东山区", landmark = "八坂之塔",
            latitude = 34.9985, longitude = 135.7793, isDemo = true, exifLoaded = true
        ),
        MediaItem(
            id = 1008L, kind = MediaKind.PHOTO, category = PhotoCategory.ALL,
            contentUri = "${P}10-flowers.jpg", displayName = "DSCF4009.JPG",
            takenAtMillis = ts("2024-04-12T11:32:00+09:00"), width = 4000, height = 5333,
            sizeBytes = 5_640_000L, isFavorite = false, ambientColorArgb = 0xFF4F3542.toInt(),
            exif = ExifMetadata("FUJIFILM X100VI", "f2.8", "1/1000 s", "ISO 125", "35 mm", 94),
            provinceCity = "日本·京都市左京区", landmark = "哲学之道",
            latitude = 35.0268, longitude = 135.7955, isDemo = true, exifLoaded = true
        ),

        // Story 4: 2026-11-09 福建平潭海边遛狗
        MediaItem(
            id = 1009L, kind = MediaKind.PHOTO, category = PhotoCategory.LIVE,
            contentUri = "${P}07-dog.jpg", displayName = "IMG_9410.HEIC",
            takenAtMillis = ts("2026-11-09T10:25:00+08:00"), width = 3024, height = 4032,
            sizeBytes = 4_920_000L, isFavorite = true, ambientColorArgb = 0xFF1F414C.toInt(),
            exif = ExifMetadata("iPhone 16 Pro", "f1.78", "1/1400 s", "ISO 50", "24 mm", 28),
            provinceCity = "福建省福州市平潭县", landmark = "北部生态廊道",
            latitude = 25.6301, longitude = 119.7761, isDemo = true, exifLoaded = true
        ),
        MediaItem(
            id = 1010L, kind = MediaKind.PHOTO, category = PhotoCategory.ALL,
            contentUri = "${P}11-coast.jpg", displayName = "IMG_9416.HEIC",
            takenAtMillis = ts("2026-11-09T11:10:00+08:00"), width = 3024, height = 4032,
            sizeBytes = 5_180_000L, isFavorite = false, ambientColorArgb = 0xFF1B4752.toInt(),
            exif = ExifMetadata("iPhone 16 Pro", "f2.2", "1/2000 s", "ISO 40", "13 mm", 14),
            provinceCity = "福建省福州市平潭县", landmark = "长江澳风车田",
            latitude = 25.6122, longitude = 119.7544, isDemo = true, exifLoaded = true
        ),

        // Additional categories: 自拍 / 截屏 / 动图
        MediaItem(
            id = 1011L, kind = MediaKind.PHOTO, category = PhotoCategory.SELFIE,
            contentUri = "${P}12-portrait.jpg", displayName = "IMG_7211_SELFIE.HEIC",
            takenAtMillis = ts("2025-08-21T16:05:00+08:00"), width = 2316, height = 3088,
            sizeBytes = 3_620_000L, isFavorite = false, ambientColorArgb = 0xFF35353A.toInt(),
            exif = ExifMetadata("iPhone 16 Pro", "f1.9", "1/240 s", "ISO 80", "23 mm", 18),
            provinceCity = "浙江省杭州市西湖区", landmark = "天目里",
            latitude = 30.2683, longitude = 120.0972, isDemo = true, exifLoaded = true
        ),
        MediaItem(
            id = 1012L, kind = MediaKind.PHOTO, category = PhotoCategory.SCREENSHOT,
            contentUri = "${P}04-coffee.jpg", displayName = "Screenshot_20260318_0930.PNG",
            takenAtMillis = ts("2026-03-18T09:30:00+08:00"), width = 1179, height = 2556,
            sizeBytes = 2_840_000L, isFavorite = false, ambientColorArgb = 0xFF4F3822.toInt(),
            exif = ExifMetadata("iPhone 16 Pro", "f1.8", "1/100 s", "ISO 125", "26 mm", 22),
            provinceCity = "广东省深圳市南山区", landmark = "华侨城创意园",
            latitude = 22.5364, longitude = 113.9935, isDemo = true, exifLoaded = true
        ),
        MediaItem(
            id = 1013L, kind = MediaKind.PHOTO, category = PhotoCategory.SCREENSHOT,
            contentUri = "${P}09-brunch.jpg", displayName = "Screenshot_20260711_1218.PNG",
            takenAtMillis = ts("2026-07-11T12:18:00+08:00"), width = 1179, height = 2556,
            sizeBytes = 3_150_000L, isFavorite = false, ambientColorArgb = 0xFF473624.toInt(),
            exif = ExifMetadata("vivo X200 Pro", "f1.6", "1/120 s", "ISO 100", "24 mm", 502),
            provinceCity = "四川省成都市锦江区", landmark = "太古里",
            latitude = 30.6531, longitude = 104.0835, isDemo = true, exifLoaded = true
        ),
        MediaItem(
            id = 1014L, kind = MediaKind.PHOTO, category = PhotoCategory.GIF,
            contentUri = "${P}08-citynight.jpg", displayName = "IMG_6302_NIGHT.GIF",
            takenAtMillis = ts("2025-12-24T21:42:00+08:00"), width = 3024, height = 4032,
            sizeBytes = 8_940_000L, isFavorite = false, ambientColorArgb = 0xFF1F2B49.toInt(),
            exif = ExifMetadata("iPhone 16 Pro", "f1.78", "1/15 s", "ISO 1250", "24 mm", 9),
            provinceCity = "中国香港九龙", landmark = "维多利亚港",
            latitude = 22.2932, longitude = 114.1722, isDemo = true, exifLoaded = true
        ),

        // 4 Real H.264 MP4 Short Videos ("刷自己的短视频" Feed!)
        MediaItem(
            id = 2001L, kind = MediaKind.VIDEO, category = PhotoCategory.ALL,
            contentUri = "${V}vid-dog.mp4", posterUri = "${P}07-dog.jpg",
            displayName = "VID_20261109_1028.MP4",
            takenAtMillis = ts("2026-11-09T10:28:00+08:00"), width = 720, height = 1280,
            sizeBytes = 48_600_000L, durationMs = 5_000L, isFavorite = true,
            ambientColorArgb = 0xFF1C3E48.toInt(),
            exif = ExifMetadata("iPhone 16 Pro", "f1.78", "1/60 s", "ISO 64", "24 mm", 28),
            provinceCity = "福建省福州市平潭县", landmark = "北部生态廊道",
            latitude = 25.6301, longitude = 119.7761, isDemo = true, exifLoaded = true
        ),
        MediaItem(
            id = 2002L, kind = MediaKind.VIDEO, category = PhotoCategory.ALL,
            contentUri = "${V}vid-coast.mp4", posterUri = "${P}11-coast.jpg",
            displayName = "VID_20260803_1712.MP4",
            takenAtMillis = ts("2026-08-03T17:12:00+08:00"), width = 720, height = 1280,
            sizeBytes = 94_200_000L, durationMs = 5_000L, isFavorite = false,
            ambientColorArgb = 0xFF18424D.toInt(),
            exif = ExifMetadata("vivo X200 Pro", "f1.57", "1/120 s", "ISO 50", "23 mm", 6),
            provinceCity = "海南省三亚市天涯区", landmark = "椰梦长廊",
            latitude = 18.2683, longitude = 109.4612, isDemo = true, exifLoaded = true
        ),
        MediaItem(
            id = 2003L, kind = MediaKind.VIDEO, category = PhotoCategory.ALL,
            contentUri = "${V}vid-citynight.mp4", posterUri = "${P}08-citynight.jpg",
            displayName = "VID_20251224_2150.MP4",
            takenAtMillis = ts("2025-12-24T21:50:00+08:00"), width = 720, height = 1280,
            sizeBytes = 128_500_000L, durationMs = 5_000L, isFavorite = false,
            ambientColorArgb = 0xFF1C2542.toInt(),
            exif = ExifMetadata("iPhone 16 Pro", "f1.78", "1/30 s", "ISO 1600", "24 mm", 8),
            provinceCity = "中国香港九龙", landmark = "尖沙咀海滨",
            latitude = 22.2932, longitude = 114.1722, isDemo = true, exifLoaded = true
        ),
        MediaItem(
            id = 2004L, kind = MediaKind.VIDEO, category = PhotoCategory.ALL,
            contentUri = "${V}vid-sunset.mp4", posterUri = "${P}01-sunset.jpg",
            displayName = "VID_20201102_1815.MP4",
            takenAtMillis = ts("2020-11-02T18:15:00+08:00"), width = 720, height = 1280,
            sizeBytes = 72_400_000L, durationMs = 5_000L, isFavorite = false,
            ambientColorArgb = 0xFF5A3220.toInt(),
            exif = ExifMetadata("Apple iPhone SE (2nd generation)", "f1.8", "1/60 s", "ISO 100", "28 mm", 1245),
            provinceCity = "甘肃省酒泉市敦煌市", landmark = "鸣沙山日落",
            latitude = 40.0951, longitude = 94.6512, isDemo = true, exifLoaded = true
        )
    )
}
