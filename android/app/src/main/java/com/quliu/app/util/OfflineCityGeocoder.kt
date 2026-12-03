package com.quliu.app.util

import java.time.Instant
import java.time.ZoneId
import java.util.Locale
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sqrt

object OfflineCityGeocoder {

    private data class CityCoord(val name: String, val lat: Double, val lng: Double)

    private val CITIES = listOf(
        CityCoord("北京市", 39.9042, 116.4074),
        CityCoord("上海市", 31.2304, 121.4737),
        CityCoord("天津市", 39.0842, 117.2009),
        CityCoord("重庆市", 29.5630, 106.5516),
        CityCoord("中国香港", 22.3193, 114.1694),
        CityCoord("中国澳门", 22.1987, 113.5439),
        CityCoord("中国台北", 25.0330, 121.5654),
        CityCoord("浙江省杭州市", 30.2741, 120.1551),
        CityCoord("浙江省宁波市", 29.8683, 121.5440),
        CityCoord("浙江省温州市", 28.0006, 120.6721),
        CityCoord("浙江省嘉兴市", 30.7469, 120.7555),
        CityCoord("浙江省湖州市", 30.8943, 120.0868),
        CityCoord("浙江省绍兴市", 30.0303, 120.5802),
        CityCoord("浙江省金华市", 29.0791, 119.6474),
        CityCoord("浙江省舟山市", 29.9853, 122.2072),
        CityCoord("浙江省台州市", 28.6564, 121.4208),
        CityCoord("江苏省南京市", 32.0603, 118.7969),
        CityCoord("江苏省苏州市", 31.2990, 120.5853),
        CityCoord("江苏省无锡市", 31.4912, 120.3119),
        CityCoord("江苏省常州市", 31.8107, 119.9741),
        CityCoord("江苏省南通市", 31.9802, 120.8943),
        CityCoord("江苏省扬州市", 32.3942, 119.4129),
        CityCoord("江苏省徐州市", 34.2044, 117.2859),
        CityCoord("江苏省镇江市", 32.1878, 119.4258),
        CityCoord("安徽省合肥市", 31.8206, 117.2272),
        CityCoord("安徽省芜湖市", 31.3529, 118.4329),
        CityCoord("安徽省黄山市", 29.7147, 118.3375),
        CityCoord("福建省福州市", 26.0745, 119.2965),
        CityCoord("福建省福州市平潭县", 25.5037, 119.7912),
        CityCoord("福建省厦门市", 24.4798, 118.0894),
        CityCoord("福建省泉州市", 24.8741, 118.6757),
        CityCoord("山东省济南市", 36.6512, 117.1201),
        CityCoord("山东省青岛市", 36.0671, 120.3826),
        CityCoord("山东省烟台市", 37.4638, 121.4479),
        CityCoord("山东省威海市", 37.5131, 122.1204),
        CityCoord("江西省南昌市", 28.6829, 115.8582),
        CityCoord("江西省景德镇市", 29.2688, 117.1784),
        CityCoord("广东省广州市", 23.1291, 113.2644),
        CityCoord("广东省深圳市", 22.5431, 114.0579),
        CityCoord("广东省珠海市", 22.2710, 113.5767),
        CityCoord("广东省佛山市", 23.0215, 113.1214),
        CityCoord("广东省东莞市", 23.0207, 113.7518),
        CityCoord("广东省中山市", 22.5176, 113.3928),
        CityCoord("广东省惠州市", 23.1118, 114.4162),
        CityCoord("广东省汕头市", 23.3541, 116.6820),
        CityCoord("广西壮族自治区南宁市", 22.8170, 108.3665),
        CityCoord("广西壮族自治区桂林市", 25.2740, 110.2993),
        CityCoord("广西壮族自治区北海市", 21.4812, 109.1199),
        CityCoord("海南省海口市", 20.0440, 110.1999),
        CityCoord("海南省三亚市", 18.2528, 109.5119),
        CityCoord("湖北省武汉市", 30.5928, 114.3055),
        CityCoord("湖北省宜昌市", 30.6920, 111.2865),
        CityCoord("湖南省长沙市", 28.2282, 112.9388),
        CityCoord("湖南省张家界市", 29.1171, 110.4792),
        CityCoord("河南省郑州市", 34.7466, 113.6253),
        CityCoord("河南省洛阳市", 34.6197, 112.4540),
        CityCoord("河北省石家庄市", 38.0428, 114.5149),
        CityCoord("河北省秦皇岛市", 39.9354, 119.5996),
        CityCoord("山西省太原市", 37.8706, 112.5489),
        CityCoord("山西省大同市", 40.0768, 113.3001),
        CityCoord("内蒙古呼和浩特市", 40.8414, 111.7519),
        CityCoord("辽宁省沈阳市", 41.8057, 123.4315),
        CityCoord("辽宁省大连市", 38.9140, 121.6147),
        CityCoord("吉林省长春市", 43.8171, 125.3235),
        CityCoord("黑龙江省哈尔滨市", 45.8038, 126.5350),
        CityCoord("四川省成都市", 30.5728, 104.0668),
        CityCoord("四川省绵阳市", 31.4675, 104.6791),
        CityCoord("四川省乐山市", 29.5521, 103.7656),
        CityCoord("云南省昆明市", 24.8801, 102.8329),
        CityCoord("云南省大理市", 25.6065, 100.2676),
        CityCoord("云南省丽江市", 26.8550, 100.2278),
        CityCoord("云南省西双版纳", 22.0077, 100.7979),
        CityCoord("贵州省贵阳市", 26.6470, 106.6302),
        CityCoord("西藏自治区拉萨市", 29.6500, 91.1000),
        CityCoord("陕西省西安市", 34.3416, 108.9398),
        CityCoord("甘肃省兰州市", 36.0611, 103.8343),
        CityCoord("甘肃省酒泉市敦煌市", 40.1421, 94.6619),
        CityCoord("青海省西宁市", 36.6171, 101.7782),
        CityCoord("宁夏银川市", 38.4872, 106.2309),
        CityCoord("新疆乌鲁木齐市", 43.8256, 87.6168),
        CityCoord("新疆喀什市", 39.4704, 75.9898),
        CityCoord("日本·东京都", 35.6762, 139.6503),
        CityCoord("日本·京都市", 35.0116, 135.7681),
        CityCoord("日本·大阪市", 34.6937, 135.5023),
        CityCoord("韩国·首尔", 37.5665, 126.9780),
        CityCoord("新加坡", 1.3521, 103.8198),
        CityCoord("泰国·曼谷", 13.7563, 100.5018),
        CityCoord("英国·伦敦", 51.5074, -0.1278),
        CityCoord("法国·巴黎", 48.8566, 2.3522),
        CityCoord("美国·纽约", 40.7128, -74.0060),
        CityCoord("美国·旧金山", 37.7749, -122.4194),
        CityCoord("澳大利亚·悉尼", -33.8688, 151.2093)
    )

    private const val MAX_RADIUS_KM = 165.0

    fun lookupCity(lat: Double, lng: Double): String? {
        if (lat == 0.0 && lng == 0.0) return null
        if (lat !in -90.0..90.0 || lng !in -180.0..180.0) return null
        var bestName: String? = null
        var bestDist = Double.MAX_VALUE
        val cosLat = cos(Math.toRadians(lat))
        for (c in CITIES) {
            val dLat = (lat - c.lat) * 111.0
            val dLng = (lng - c.lng) * 111.0 * cosLat
            val dist = sqrt(dLat.pow(2) + dLng.pow(2))
            if (dist < bestDist) {
                bestDist = dist
                bestName = c.name
            }
        }
        return if (bestDist <= MAX_RADIUS_KM) bestName else null
    }

    private val WEEKDAYS = arrayOf("", "星期一", "星期二", "星期三", "星期四", "星期五", "星期六", "星期日")

    fun formatRelativeTimeZh(takenAtMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val diffDays = ((nowMillis - takenAtMillis).coerceAtLeast(0L) / (1000L * 60 * 60 * 24)).toInt()
        return when {
            diffDays == 0 -> "今天"
            diffDays == 1 -> "昨天"
            diffDays < 30 -> "$diffDays 天前"
            diffDays < 365 -> "${diffDays / 30} 个月前"
            else -> "${diffDays / 365} 年前"
        }
    }

    fun formatFullDateTimeZh(takenAtMillis: Long): String {
        val zdt = Instant.ofEpochMilli(takenAtMillis).atZone(ZoneId.systemDefault())
        val wd = WEEKDAYS.getOrElse(zdt.dayOfWeek.value) { "" }
        return String.format(
            Locale.CHINA,
            "%d年%d月%d日 %s %02d:%02d",
            zdt.year, zdt.monthValue, zdt.dayOfMonth, wd, zdt.hour, zdt.minute
        )
    }

    fun formatDayHeadingZh(takenAtMillis: Long): String {
        val zdt = Instant.ofEpochMilli(takenAtMillis).atZone(ZoneId.systemDefault())
        return "${zdt.year}年${zdt.monthValue}月${zdt.dayOfMonth}日"
    }

    fun formatTimeHm(takenAtMillis: Long): String {
        val zdt = Instant.ofEpochMilli(takenAtMillis).atZone(ZoneId.systemDefault())
        return String.format(Locale.US, "%02d:%02d", zdt.hour, zdt.minute)
    }

    fun formatDayKey(takenAtMillis: Long): String {
        val zdt = Instant.ofEpochMilli(takenAtMillis).atZone(ZoneId.systemDefault())
        return String.format(Locale.US, "%04d-%02d-%02d", zdt.year, zdt.monthValue, zdt.dayOfMonth)
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format(Locale.US, "%.0f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)
        val gb = mb / 1024.0
        return String.format(Locale.US, "%.2f GB", gb)
    }

    fun formatDurationMs(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(1L)
        val m = totalSec / 60
        val s = totalSec % 60
        return String.format(Locale.US, "%d:%02d", m, s)
    }
}
