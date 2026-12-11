package com.quliu.app.util

import java.time.Instant
import java.time.ZoneId
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sqrt

object OfflineCityGeocoder {

    private data class CityCoord(val name: String, val lat: Double, val lng: Double)

    private val CITIES = listOf(
        // Direct-controlled municipalities & SARs / Taiwan
        CityCoord("北京市", 39.9042, 116.4074),
        CityCoord("上海市", 31.2304, 121.4737),
        CityCoord("天津市", 39.0842, 117.2009),
        CityCoord("重庆市", 29.5630, 106.5516),
        CityCoord("中国香港", 22.3193, 114.1694),
        CityCoord("中国澳门", 22.1987, 113.5439),
        CityCoord("中国台北", 25.0330, 121.5654),
        CityCoord("中国高雄", 22.6273, 120.3014),
        CityCoord("中国台中", 24.1477, 120.6736),

        // Zhejiang
        CityCoord("浙江省杭州市", 30.2741, 120.1551),
        CityCoord("浙江省宁波市", 29.8683, 121.5440),
        CityCoord("浙江省温州市", 28.0006, 120.6721),
        CityCoord("浙江省嘉兴市", 30.7469, 120.7555),
        CityCoord("浙江省湖州市", 30.8943, 120.0868),
        CityCoord("浙江省绍兴市", 30.0303, 120.5802),
        CityCoord("浙江省金华市", 29.0791, 119.6474),
        CityCoord("浙江省义乌市", 29.3068, 120.0750),
        CityCoord("浙江省衢州市", 28.9359, 118.8742),
        CityCoord("浙江省舟山市", 29.9853, 122.2072),
        CityCoord("浙江省台州市", 28.6564, 121.4208),
        CityCoord("浙江省丽水市", 28.4676, 119.9229),

        // Jiangsu
        CityCoord("江苏省南京市", 32.0603, 118.7969),
        CityCoord("江苏省无锡市", 31.4912, 120.3119),
        CityCoord("江苏省徐州市", 34.2044, 117.2859),
        CityCoord("江苏省常州市", 31.8107, 119.9741),
        CityCoord("江苏省苏州市", 31.2990, 120.5853),
        CityCoord("江苏省昆山市", 31.3846, 120.9807),
        CityCoord("江苏省南通市", 31.9802, 120.8943),
        CityCoord("江苏省连云港市", 34.5967, 119.2216),
        CityCoord("江苏省淮安市", 33.6104, 119.0153),
        CityCoord("江苏省盐城市", 33.3474, 120.1636),
        CityCoord("江苏省扬州市", 32.3942, 119.4129),
        CityCoord("江苏省镇江市", 32.1878, 119.4258),
        CityCoord("江苏省泰州市", 32.4558, 119.9231),
        CityCoord("江苏省宿迁市", 33.9632, 118.2755),

        // Anhui
        CityCoord("安徽省合肥市", 31.8206, 117.2272),
        CityCoord("安徽省芜湖市", 31.3529, 118.4329),
        CityCoord("安徽省蚌埠市", 32.9163, 117.3897),
        CityCoord("安徽省淮南市", 32.6255, 116.9999),
        CityCoord("安徽省马鞍山市", 31.6705, 118.5061),
        CityCoord("安徽省淮北市", 33.9558, 116.7983),
        CityCoord("安徽省铜陵市", 30.9445, 117.8121),
        CityCoord("安徽省安庆市", 30.5435, 117.0635),
        CityCoord("安徽省黄山市", 29.7147, 118.3375),
        CityCoord("安徽省滁州市", 32.2557, 118.3335),
        CityCoord("安徽省阜阳市", 32.8901, 115.8142),
        CityCoord("安徽省宿州市", 33.6461, 116.9641),
        CityCoord("安徽省六安市", 31.7359, 116.5232),
        CityCoord("安徽省亳州市", 33.8446, 115.7787),
        CityCoord("安徽省池州市", 30.6648, 117.4916),
        CityCoord("安徽省宣城市", 30.9407, 118.7588),

        // Fujian
        CityCoord("福建省福州市", 26.0745, 119.2965),
        CityCoord("福建省福州市平潭县", 25.5037, 119.7912),
        CityCoord("福建省厦门市", 24.4798, 118.0894),
        CityCoord("福建省莆田市", 25.4541, 119.0078),
        CityCoord("福建省三明市", 26.2634, 117.6387),
        CityCoord("福建省泉州市", 24.8741, 118.6757),
        CityCoord("福建省漳州市", 24.5130, 117.6471),
        CityCoord("福建省南平市", 26.6418, 118.1777),
        CityCoord("福建省龙岩市", 25.0751, 117.0177),
        CityCoord("福建省宁德市", 26.6657, 119.5479),

        // Jiangxi
        CityCoord("江西省南昌市", 28.6829, 115.8582),
        CityCoord("江西省景德镇市", 29.2688, 117.1784),
        CityCoord("江西省萍乡市", 27.6229, 113.8543),
        CityCoord("江西省九江市", 29.7051, 116.0019),
        CityCoord("江西省新余市", 27.8178, 114.9173),
        CityCoord("江西省鹰潭市", 28.2602, 117.0692),
        CityCoord("江西省赣州市", 25.8318, 114.9350),
        CityCoord("江西省吉安市", 27.1130, 114.9929),
        CityCoord("江西省宜春市", 27.8156, 114.4168),
        CityCoord("江西省抚州市", 27.9492, 116.3584),
        CityCoord("江西省上饶市", 28.4549, 117.9434),
        CityCoord("江西省婺源县", 29.2481, 117.8615),

        // Shandong
        CityCoord("山东省济南市", 36.6512, 117.1201),
        CityCoord("山东省青岛市", 36.0671, 120.3826),
        CityCoord("山东省淄博市", 36.8135, 118.0550),
        CityCoord("山东省枣庄市", 34.8105, 117.3237),
        CityCoord("山东省东营市", 37.4347, 118.6747),
        CityCoord("山东省烟台市", 37.4638, 121.4479),
        CityCoord("山东省潍坊市", 36.7069, 119.1619),
        CityCoord("山东省济宁市", 35.4149, 116.5871),
        CityCoord("山东省泰安市", 36.2003, 117.0876),
        CityCoord("山东省威海市", 37.5131, 122.1204),
        CityCoord("山东省日照市", 35.4167, 119.5269),
        CityCoord("山东省临沂市", 35.1047, 118.3564),
        CityCoord("山东省德州市", 37.4341, 116.3575),
        CityCoord("山东省聊城市", 36.4567, 115.9854),
        CityCoord("山东省滨州市", 37.3820, 117.9707),
        CityCoord("山东省菏泽市", 35.2337, 115.4807),

        // Guangdong, Guangxi, Hainan
        CityCoord("广东省广州市", 23.1291, 113.2644),
        CityCoord("广东省韶关市", 24.8104, 113.5975),
        CityCoord("广东省深圳市", 22.5431, 114.0579),
        CityCoord("广东省珠海市", 22.2710, 113.5767),
        CityCoord("广东省汕头市", 23.3541, 116.6820),
        CityCoord("广东省佛山市", 23.0215, 113.1214),
        CityCoord("广东省江门市", 22.5787, 113.0819),
        CityCoord("广东省湛江市", 21.2707, 110.3594),
        CityCoord("广东省茂名市", 21.6630, 110.9254),
        CityCoord("广东省肇庆市", 23.0472, 112.4651),
        CityCoord("广东省惠州市", 23.1118, 114.4162),
        CityCoord("广东省梅州市", 24.2886, 116.1222),
        CityCoord("广东省汕尾市", 22.7862, 115.3753),
        CityCoord("广东省河源市", 23.7435, 114.7004),
        CityCoord("广东省阳江市", 21.8580, 111.9822),
        CityCoord("广东省清远市", 23.6818, 113.0560),
        CityCoord("广东省东莞市", 23.0207, 113.7518),
        CityCoord("广东省中山市", 22.5176, 113.3928),
        CityCoord("广东省潮州市", 23.6570, 116.6226),
        CityCoord("广东省揭阳市", 23.5499, 116.3728),
        CityCoord("广东省云浮市", 22.9150, 112.0444),
        CityCoord("广西南宁市", 22.8170, 108.3665),
        CityCoord("广西柳州市", 24.3255, 109.4159),
        CityCoord("广西桂林市", 25.2740, 110.2993),
        CityCoord("广西阳朔县", 24.7784, 110.4966),
        CityCoord("广西梧州市", 23.4770, 111.2792),
        CityCoord("广西北海市", 21.4812, 109.1199),
        CityCoord("广西防城港市", 21.6869, 108.3547),
        CityCoord("广西钦州市", 21.9810, 108.6541),
        CityCoord("广西贵港市", 23.1115, 109.5989),
        CityCoord("广西玉林市", 22.6545, 110.1810),
        CityCoord("广西百色市", 23.9024, 106.6184),
        CityCoord("广西贺州市", 24.4036, 111.5667),
        CityCoord("广西河池市", 24.6929, 108.0853),
        CityCoord("广西崇左市", 22.3773, 107.3650),
        CityCoord("海南省海口市", 20.0440, 110.1999),
        CityCoord("海南省三亚市", 18.2528, 109.5119),
        CityCoord("海南省万宁市", 18.7953, 110.3897),
        CityCoord("海南省儋州市", 19.5211, 109.5809),

        // Hubei, Hunan, Henan
        CityCoord("湖北省武汉市", 30.5928, 114.3055),
        CityCoord("湖北省黄石市", 30.2000, 115.0389),
        CityCoord("湖北省十堰市", 32.6294, 110.7980),
        CityCoord("湖北省宜昌市", 30.6920, 111.2865),
        CityCoord("湖北省襄阳市", 32.0090, 112.1224),
        CityCoord("湖北省鄂州市", 30.3919, 114.8949),
        CityCoord("湖北省荆门市", 31.0354, 112.1994),
        CityCoord("湖北省孝感市", 30.9246, 113.9169),
        CityCoord("湖北省荆州市", 30.3351, 112.2397),
        CityCoord("湖北省黄冈市", 30.4539, 114.8723),
        CityCoord("湖北省咸宁市", 29.8414, 114.3225),
        CityCoord("湖北省随州市", 31.6902, 113.3825),
        CityCoord("湖北省恩施州", 30.2722, 109.4869),
        CityCoord("湖南省长沙市", 28.2282, 112.9388),
        CityCoord("湖南省株洲市", 27.8278, 113.1338),
        CityCoord("湖南省湘潭市", 27.8297, 112.9440),
        CityCoord("湖南省衡阳市", 26.8938, 112.5719),
        CityCoord("湖南省邵阳市", 27.2389, 111.4678),
        CityCoord("湖南省岳阳市", 29.3571, 113.1292),
        CityCoord("湖南省常德市", 29.0317, 111.6985),
        CityCoord("湖南省张家界市", 29.1171, 110.4792),
        CityCoord("湖南省益阳市", 28.5539, 112.3552),
        CityCoord("湖南省郴州市", 25.7705, 113.0147),
        CityCoord("湖南省永州市", 26.4203, 111.6134),
        CityCoord("湖南省怀化市", 27.5697, 110.0016),
        CityCoord("湖南省娄底市", 27.7017, 111.9945),
        CityCoord("湖南省湘西州", 28.3119, 109.7392),
        CityCoord("河南省郑州市", 34.7466, 113.6253),
        CityCoord("河南省开封市", 34.7972, 114.3076),
        CityCoord("河南省洛阳市", 34.6197, 112.4540),
        CityCoord("河南省平顶山市", 33.7662, 113.1928),
        CityCoord("河南省安阳市", 36.0976, 114.3928),
        CityCoord("河南省鹤壁市", 35.7472, 114.2973),
        CityCoord("河南省新乡市", 35.3030, 113.9268),
        CityCoord("河南省焦作市", 35.2159, 113.2418),
        CityCoord("河南省濮阳市", 35.7621, 115.0293),
        CityCoord("河南省许昌市", 34.0355, 113.8526),
        CityCoord("河南省漯河市", 33.5814, 114.0165),
        CityCoord("河南省三门峡市", 34.7724, 111.2002),
        CityCoord("河南省南阳市", 32.9908, 112.5283),
        CityCoord("河南省商丘市", 34.4142, 115.6564),
        CityCoord("河南省信阳市", 32.1470, 114.0913),
        CityCoord("河南省周口市", 33.6261, 114.6969),
        CityCoord("河南省驻马店市", 33.0115, 114.0223),

        // Hebei, Shanxi, Inner Mongolia
        CityCoord("河北省石家庄市", 38.0428, 114.5149),
        CityCoord("河北省唐山市", 39.6309, 118.1802),
        CityCoord("河北省秦皇岛市", 39.9354, 119.5996),
        CityCoord("河北省邯郸市", 36.6256, 114.5390),
        CityCoord("河北省邢台市", 37.0706, 114.5048),
        CityCoord("河北省保定市", 38.8739, 115.4648),
        CityCoord("河北省张家口市", 40.7676, 114.8863),
        CityCoord("河北省承德市", 40.9541, 117.9624),
        CityCoord("河北省沧州市", 38.3045, 116.8388),
        CityCoord("河北省廊坊市", 39.5380, 116.6838),
        CityCoord("河北省衡水市", 37.7392, 115.6690),
        CityCoord("山西省太原市", 37.8706, 112.5489),
        CityCoord("山西省大同市", 40.0768, 113.3001),
        CityCoord("山西省阳泉市", 37.8567, 113.5805),
        CityCoord("山西省长治市", 36.1954, 113.1163),
        CityCoord("山西省晋城市", 35.4907, 112.8513),
        CityCoord("山西省朔州市", 39.3316, 112.4328),
        CityCoord("山西省晋中市", 37.6870, 112.7527),
        CityCoord("山西省平遥县", 37.2022, 112.1753),
        CityCoord("山西省运城市", 35.0264, 111.0073),
        CityCoord("山西省忻州市", 38.4167, 112.7342),
        CityCoord("山西省临汾市", 36.0880, 111.5189),
        CityCoord("山西省吕梁市", 37.5193, 111.1417),
        CityCoord("内蒙古呼和浩特市", 40.8414, 111.7519),
        CityCoord("内蒙古包头市", 40.6574, 109.8404),
        CityCoord("内蒙古赤峰市", 42.2578, 118.8869),
        CityCoord("内蒙古通辽市", 43.6525, 122.2442),
        CityCoord("内蒙古鄂尔多斯市", 39.6083, 109.7813),
        CityCoord("内蒙古呼伦贝尔市", 49.2116, 119.7657),
        CityCoord("内蒙古巴彦淖尔市", 40.7432, 107.3877),
        CityCoord("内蒙古锡林郭勒盟", 43.9335, 116.0482),

        // Liaoning, Jilin, Heilongjiang
        CityCoord("辽宁省沈阳市", 41.8057, 123.4315),
        CityCoord("辽宁省大连市", 38.9140, 121.6147),
        CityCoord("辽宁省鞍山市", 41.1085, 122.9946),
        CityCoord("辽宁省抚顺市", 41.8809, 123.9572),
        CityCoord("辽宁省本溪市", 41.2942, 123.7665),
        CityCoord("辽宁省丹东市", 40.0008, 124.3544),
        CityCoord("辽宁省锦州市", 41.1073, 121.1270),
        CityCoord("辽宁省营口市", 40.6670, 122.2354),
        CityCoord("辽宁省盘锦市", 41.1199, 122.0707),
        CityCoord("辽宁省葫芦岛市", 40.7110, 120.8369),
        CityCoord("吉林省长春市", 43.8171, 125.3235),
        CityCoord("吉林省吉林市", 43.8379, 126.5496),
        CityCoord("吉林省四平市", 43.1664, 124.3504),
        CityCoord("吉林省通化市", 41.7284, 125.9397),
        CityCoord("吉林省松原市", 45.1418, 124.8251),
        CityCoord("吉林省延边州", 42.8913, 129.5089),
        CityCoord("黑龙江省哈尔滨市", 45.8038, 126.5350),
        CityCoord("黑龙江省齐齐哈尔市", 47.3543, 123.9182),
        CityCoord("黑龙江省大庆市", 46.5893, 125.1046),
        CityCoord("黑龙江省伊春市", 47.7275, 128.8407),
        CityCoord("黑龙江省佳木斯市", 46.7999, 130.3189),
        CityCoord("黑龙江省牡丹江市", 44.5517, 129.6332),
        CityCoord("黑龙江省黑河市", 50.2452, 127.5285),
        CityCoord("黑龙江省漠河市", 52.9720, 122.5363),

        // Sichuan, Yunnan, Guizhou, Tibet
        CityCoord("四川省成都市", 30.5728, 104.0668),
        CityCoord("四川省攀枝花市", 26.5823, 101.7186),
        CityCoord("四川省泸州市", 28.8718, 105.4423),
        CityCoord("四川省德阳市", 31.1269, 104.3979),
        CityCoord("四川省绵阳市", 31.4675, 104.6791),
        CityCoord("四川省广元市", 32.4354, 105.8434),
        CityCoord("四川省遂宁市", 30.5328, 105.5929),
        CityCoord("四川省内江市", 29.5802, 105.0584),
        CityCoord("四川省乐山市", 29.5521, 103.7656),
        CityCoord("四川省南充市", 30.8378, 106.1107),
        CityCoord("四川省眉山市", 30.0754, 103.8485),
        CityCoord("四川省宜宾市", 28.7518, 104.6434),
        CityCoord("四川省达州市", 31.2096, 107.4680),
        CityCoord("四川省雅安市", 29.9805, 103.0133),
        CityCoord("四川省阿坝州", 31.8994, 102.2247),
        CityCoord("四川省九寨沟县", 33.2600, 103.9186),
        CityCoord("四川省甘孜州", 30.0499, 101.9623),
        CityCoord("四川省稻城县", 29.0378, 100.2981),
        CityCoord("四川省凉山州西昌市", 27.8944, 102.2641),
        CityCoord("云南省昆明市", 24.8801, 102.8329),
        CityCoord("云南省曲靖市", 25.4900, 103.7962),
        CityCoord("云南省玉溪市", 24.3520, 102.5465),
        CityCoord("云南省保山市", 25.1121, 99.1618),
        CityCoord("云南省腾冲市", 25.0206, 98.4909),
        CityCoord("云南省丽江市", 26.8550, 100.2278),
        CityCoord("云南省红河州", 23.3631, 103.3748),
        CityCoord("云南省大理市", 25.6065, 100.2676),
        CityCoord("云南省西双版纳", 22.0077, 100.7979),
        CityCoord("云南省香格里拉市", 27.8269, 99.7060),
        CityCoord("贵州省贵阳市", 26.6470, 106.6302),
        CityCoord("贵州省六盘水市", 26.5935, 104.8304),
        CityCoord("贵州省遵义市", 27.7257, 106.9274),
        CityCoord("贵州省安顺市", 26.2531, 105.9476),
        CityCoord("贵州省毕节市", 27.2985, 105.3050),
        CityCoord("贵州省黔东南州", 26.5835, 107.9810),
        CityCoord("西藏拉萨市", 29.6500, 91.1000),
        CityCoord("西藏日喀则市", 29.2669, 88.8806),
        CityCoord("西藏林芝市", 29.6491, 94.3615),
        CityCoord("西藏阿里地区", 32.5010, 80.1058),

        // Shaanxi, Gansu, Qinghai, Ningxia, Xinjiang
        CityCoord("陕西省西安市", 34.3416, 108.9398),
        CityCoord("陕西省宝鸡市", 34.3619, 107.2375),
        CityCoord("陕西省咸阳市", 34.3296, 108.7090),
        CityCoord("陕西省渭南市", 34.4994, 109.5098),
        CityCoord("陕西省延安市", 36.5854, 109.4897),
        CityCoord("陕西省汉中市", 33.0675, 107.0233),
        CityCoord("陕西省榆林市", 38.2853, 109.7346),
        CityCoord("陕西省安康市", 32.6848, 109.0293),
        CityCoord("甘肃省兰州市", 36.0611, 103.8343),
        CityCoord("甘肃省嘉峪关市", 39.7731, 98.2892),
        CityCoord("甘肃省天水市", 34.5809, 105.7249),
        CityCoord("甘肃省张掖市", 38.9259, 100.4498),
        CityCoord("甘肃省酒泉市", 39.7325, 98.4944),
        CityCoord("甘肃省敦煌市", 40.1421, 94.6619),
        CityCoord("甘肃省甘南州", 34.9863, 102.9112),
        CityCoord("青海省西宁市", 36.6171, 101.7782),
        CityCoord("青海省海西州", 37.3760, 97.3700),
        CityCoord("青海省格尔木市", 36.4024, 94.9033),
        CityCoord("宁夏银川市", 38.4872, 106.2309),
        CityCoord("宁夏中卫市", 37.5149, 105.1968),
        CityCoord("新疆乌鲁木齐市", 43.8256, 87.6168),
        CityCoord("新疆克拉玛依市", 45.5799, 84.8892),
        CityCoord("新疆吐鲁番市", 42.9513, 89.1898),
        CityCoord("新疆哈密市", 42.8185, 93.5149),
        CityCoord("新疆库尔勒市", 41.7641, 86.1453),
        CityCoord("新疆阿克苏市", 41.1688, 80.2606),
        CityCoord("新疆喀什市", 39.4704, 75.9898),
        CityCoord("新疆伊犁州", 43.9169, 81.3241),
        CityCoord("新疆阿勒泰市", 47.8449, 88.1413),

        // Global Destinations
        CityCoord("日本·东京都", 35.6762, 139.6503),
        CityCoord("日本·京都市", 35.0116, 135.7681),
        CityCoord("日本·大阪市", 34.6937, 135.5023),
        CityCoord("日本·札幌市", 43.0618, 141.3545),
        CityCoord("日本·冲绳", 26.2124, 127.6809),
        CityCoord("日本·福冈市", 33.5902, 130.4017),
        CityCoord("日本·名古屋市", 35.1815, 136.9066),
        CityCoord("韩国·首尔", 37.5665, 126.9780),
        CityCoord("韩国·釜山", 35.1796, 129.0756),
        CityCoord("韩国·济州岛", 33.4996, 126.5312),
        CityCoord("新加坡", 1.3521, 103.8198),
        CityCoord("泰国·曼谷", 13.7563, 100.5018),
        CityCoord("泰国·清迈", 18.7883, 98.9853),
        CityCoord("泰国·普吉岛", 7.8804, 98.3923),
        CityCoord("马来西亚·吉隆坡", 3.1390, 101.6869),
        CityCoord("印尼·巴厘岛", -8.4095, 115.1889),
        CityCoord("越南·胡志明市", 10.8231, 106.6297),
        CityCoord("越南·河内", 21.0278, 105.8342),
        CityCoord("英国·伦敦", 51.5074, -0.1278),
        CityCoord("法国·巴黎", 48.8566, 2.3522),
        CityCoord("意大利·罗马", 41.9028, 12.4964),
        CityCoord("意大利·米兰", 45.4642, 9.1900),
        CityCoord("瑞士·苏黎世", 47.3769, 8.5417),
        CityCoord("西班牙·巴塞罗那", 41.3874, 2.1686),
        CityCoord("德国·柏林", 52.5200, 13.4050),
        CityCoord("德国·慕尼黑", 48.1351, 11.5820),
        CityCoord("美国·纽约", 40.7128, -74.0060),
        CityCoord("美国·洛杉矶", 34.0522, -118.2437),
        CityCoord("美国·旧金山", 37.7749, -122.4194),
        CityCoord("美国·西雅图", 47.6062, -122.3321),
        CityCoord("加拿大·温哥华", 49.2827, -123.1207),
        CityCoord("加拿大·多伦多", 43.6532, -79.3832),
        CityCoord("澳大利亚·悉尼", -33.8688, 151.2093),
        CityCoord("澳大利亚·墨尔本", -37.8136, 144.9631),
        CityCoord("新西兰·奥克兰", -36.8509, 174.7645),
        CityCoord("阿联酋·迪拜", 25.2048, 55.2708)
    )

    private const val MAX_RADIUS_KM = 185.0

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

    fun formatLocationOrCoords(lat: Double?, lng: Double?): String? {
        if (lat == null || lng == null) return null
        if (lat == 0.0 && lng == 0.0) return null
        if (lat !in -90.0..90.0 || lng !in -180.0..180.0) return null
        lookupCity(lat, lng)?.let { return it }
        val ns = if (lat >= 0) "N" else "S"
        val ew = if (lng >= 0) "E" else "W"
        return String.format(Locale.US, "%.2f°%s, %.2f°%s", abs(lat), ns, abs(lng), ew)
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

    fun formatDateTimeCompactZh(takenAtMillis: Long): String {
        val zdt = Instant.ofEpochMilli(takenAtMillis).atZone(ZoneId.systemDefault())
        return String.format(
            Locale.CHINA,
            "%d年%d月%d日 %02d:%02d",
            zdt.year, zdt.monthValue, zdt.dayOfMonth, zdt.hour, zdt.minute
        )
    }

    fun formatDateTimeDotZh(takenAtMillis: Long): String {
        val zdt = Instant.ofEpochMilli(takenAtMillis).atZone(ZoneId.systemDefault())
        return String.format(
            Locale.US,
            "%04d·%02d·%02d %02d:%02d",
            zdt.year, zdt.monthValue, zdt.dayOfMonth, zdt.hour, zdt.minute
        )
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
