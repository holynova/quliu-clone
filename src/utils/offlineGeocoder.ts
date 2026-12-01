interface CityRecord {
  provinceCity: string;
  lat: number;
  lng: number;
}

const OFFLINE_CITIES: CityRecord[] = [
  { provinceCity: '北京市', lat: 39.9042, lng: 116.4074 },
  { provinceCity: '上海市', lat: 31.2304, lng: 121.4737 },
  { provinceCity: '广东省广州市', lat: 23.1291, lng: 113.2644 },
  { provinceCity: '广东省深圳市', lat: 22.5431, lng: 114.0579 },
  { provinceCity: '浙江省杭州市', lat: 30.2741, lng: 120.1551 },
  { provinceCity: '浙江省宁波市', lat: 29.8683, lng: 121.5440 },
  { provinceCity: '江苏省南京市', lat: 32.0603, lng: 118.7969 },
  { provinceCity: '江苏省苏州市', lat: 31.2990, lng: 120.5853 },
  { provinceCity: '福建省福州市平潭县', lat: 25.5037, lng: 119.7912 },
  { provinceCity: '福建省厦门市', lat: 24.4798, lng: 118.0894 },
  { provinceCity: '四川省成都市', lat: 30.5728, lng: 104.0668 },
  { provinceCity: '重庆市', lat: 29.5630, lng: 106.5516 },
  { provinceCity: '湖北省武汉市', lat: 30.5928, lng: 114.3055 },
  { provinceCity: '湖南省长沙市', lat: 28.2282, lng: 112.9388 },
  { provinceCity: '陕西省西安市', lat: 34.3416, lng: 108.9398 },
  { provinceCity: '山东省青岛市', lat: 36.0671, lng: 120.3826 },
  { provinceCity: '云南省大理市', lat: 25.6065, lng: 100.2676 },
  { provinceCity: '云南省丽江市', lat: 26.8550, lng: 100.2278 },
  { provinceCity: '海南省三亚市', lat: 18.2528, lng: 109.5119 },
  { provinceCity: '甘肃省酒泉市敦煌市', lat: 40.1421, lng: 94.6619 },
  { provinceCity: '西藏自治区拉萨市', lat: 29.6500, lng: 91.1000 },
  { provinceCity: '新疆维吾尔自治区乌鲁木齐市', lat: 43.8256, lng: 87.6168 },
  { provinceCity: '日本·京都市', lat: 35.0116, lng: 135.7681 },
  { provinceCity: '日本·东京都', lat: 35.6762, lng: 139.6503 },
  { provinceCity: '中国香港', lat: 22.3193, lng: 114.1694 },
  { provinceCity: '中国台北', lat: 25.0330, lng: 121.5654 },
  { provinceCity: '新加坡', lat: 1.3521, lng: 103.8198 },
];

export function lookupOfflineCity(lat: number, lng: number): string | undefined {
  if (!Number.isFinite(lat) || !Number.isFinite(lng) || (lat === 0 && lng === 0)) {
    return undefined;
  }
  const cosLat = Math.cos((lat * Math.PI) / 180);
  let best: CityRecord | null = null;
  let bestDist = Infinity;

  for (const city of OFFLINE_CITIES) {
    const dLat = (lat - city.lat) * 111;
    const dLng = (lng - city.lng) * 111 * cosLat;
    const dist = Math.sqrt(dLat * dLat + dLng * dLng);
    if (dist < bestDist) {
      bestDist = dist;
      best = city;
    }
  }
  return best && bestDist <= 165 ? best.provinceCity : undefined;
}

export function formatRelativeTimeZh(timestampMs: number, nowMs = Date.now()): string {
  const diffMs = Math.max(0, nowMs - timestampMs);
  const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24));
  if (diffDays === 0) return '今天';
  if (diffDays === 1) return '昨天';
  if (diffDays < 30) return `${diffDays} 天前`;
  const diffMonths = Math.floor(diffDays / 30);
  if (diffMonths < 12) return `${diffMonths} 个月前`;
  const diffYears = Math.floor(diffDays / 365);
  return `${diffYears} 年前`;
}

const WEEKDAYS_ZH = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六'];

export function formatFullDateTimeZh(timestampMs: number): string {
  const d = new Date(timestampMs);
  const y = d.getFullYear();
  const m = d.getMonth() + 1;
  const day = d.getDate();
  const wd = WEEKDAYS_ZH[d.getDay()];
  const hh = String(d.getHours()).padStart(2, '0');
  const mm = String(d.getMinutes()).padStart(2, '0');
  return `${y}年${m}月${day}日 ${wd} ${hh}:${mm}`;
}

export function formatDayKey(timestampMs: number): string {
  const d = new Date(timestampMs);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}

export function formatDayHeadingZh(timestampMs: number): string {
  const d = new Date(timestampMs);
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日`;
}

export function formatBytes(bytes: number): string {
  if (bytes <= 0) return '0 B';
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(0)} KB`;
  if (bytes < 1024 * 1024 * 1024) return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
  return `${(bytes / (1024 * 1024 * 1024)).toFixed(2)} GB`;
}

export function formatDuration(seconds?: number): string {
  if (!seconds || seconds <= 0) return '0:05';
  const m = Math.floor(seconds / 60);
  const s = Math.floor(seconds % 60);
  return `${m}:${String(s).padStart(2, '0')}`;
}
