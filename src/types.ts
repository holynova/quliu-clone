export type MainTab = 'photos' | 'videos' | 'stats';

export type PhotoCategory = 'all' | 'screenshot' | 'selfie' | 'live' | 'gif';

export interface ExifInfo {
  deviceModel: string;
  aperture: string;     // e.g. "f1.8"
  shutter: string;      // e.g. "1/714 s"
  iso: string;          // e.g. "ISO 20"
  focalLength: string;  // e.g. "28 mm"
}

export interface LocationInfo {
  provinceCity: string; // e.g. "甘肃省酒泉市敦煌市"
  landmark?: string;    // e.g. "九层楼"
  lat: number;
  lng: number;
  altitudeM?: number;   // e.g. 1346
}

export interface MediaItem {
  id: string;
  kind: 'photo' | 'video';
  category: Exclude<PhotoCategory, 'all'> | 'normal';
  url: string;
  posterUrl?: string;
  fileName: string;
  takenAt: number; // epoch ms
  width: number;
  height: number;
  sizeBytes: number;
  durationSec?: number;
  isFavorite: boolean;
  isDeleted: boolean;
  ambientHex: string; // fallback ambient hue
  exif: ExifInfo;
  location?: LocationInfo;
  caption?: string;
  isLocalFile?: boolean;
}

export interface CategoryDoneStats {
  viewed: number;
  deleted: number;
  freedBytes: number;
}

export interface DoneStats {
  photos: CategoryDoneStats;
  screenshots: CategoryDoneStats;
  videos: CategoryDoneStats;
}

export interface BatchSettings {
  photoGroupSize: 15 | 20 | 30 | 50 | 100;
  videoGroupSize: 15 | 20 | 30 | 50 | 100;
  hapticFeedback: boolean;
  immersiveAutoHide: boolean;
}

export const PHOTO_CATEGORIES: { id: PhotoCategory; label: string }[] = [
  { id: 'all', label: '照片' },
  { id: 'screenshot', label: '截屏' },
  { id: 'selfie', label: '自拍' },
  { id: 'live', label: '实况' },
  { id: 'gif', label: '动图' },
];

export const GROUP_SIZE_OPTIONS: Array<15 | 20 | 30 | 50 | 100> = [15, 20, 30, 50, 100];
