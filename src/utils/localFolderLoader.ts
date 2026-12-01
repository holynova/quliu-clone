import exifr from 'exifr';
import type { MediaItem } from '../types';
import { lookupOfflineCity } from './offlineGeocoder';

const IMAGE_EXT = /\.(jpe?g|png|webp|heic|heif|gif|avif)$/i;
const VIDEO_EXT = /\.(mp4|mov|webm|m4v)$/i;

function formatShutter(exposureTime?: number): string {
  if (!exposureTime || !Number.isFinite(exposureTime)) return '1/125 s';
  if (exposureTime >= 1) return `${exposureTime.toFixed(1)} s`;
  return `1/${Math.max(1, Math.round(1 / exposureTime))} s`;
}

export async function parseLocalMediaFiles(fileList: FileList | File[]): Promise<MediaItem[]> {
  const files = Array.from(fileList).filter(
    (f) => IMAGE_EXT.test(f.name) || VIDEO_EXT.test(f.name) || f.type.startsWith('image/') || f.type.startsWith('video/')
  );

  // Cap single import pass to 250 files for instant zero-lag UX
  const selected = files.slice(0, 250);
  const items: MediaItem[] = [];

  for (let i = 0; i < selected.length; i++) {
    const file = selected[i];
    const isVideo = VIDEO_EXT.test(file.name) || file.type.startsWith('video/');
    const lower = file.name.toLowerCase();
    const isScreenshot = lower.includes('screenshot') || lower.includes('截屏') || lower.includes('screen_shot');
    const isGif = lower.endsWith('.gif') || file.type === 'image/gif';
    const isSelfie = lower.includes('selfie') || lower.includes('front');

    const objectUrl = URL.createObjectURL(file);
    let takenAt = file.lastModified || Date.now();
    let width = isVideo ? 1080 : 3024;
    let height = isVideo ? 1920 : 4032;
    let deviceModel = '本地相册设备';
    let aperture = 'f1.8';
    let shutter = '1/125 s';
    let iso = 'ISO 100';
    let focalLength = '26 mm';
    let location: MediaItem['location'] | undefined;

    if (!isVideo) {
      try {
        const meta = await exifr.parse(file, {
          gps: true,
          exif: true,
          tiff: true,
        });
        if (meta) {
          if (meta.DateTimeOriginal instanceof Date) {
            takenAt = meta.DateTimeOriginal.getTime();
          } else if (meta.CreateDate instanceof Date) {
            takenAt = meta.CreateDate.getTime();
          }
          if (meta.ExifImageWidth && meta.ExifImageHeight) {
            width = Number(meta.ExifImageWidth);
            height = Number(meta.ExifImageHeight);
          }
          const make = meta.Make ? String(meta.Make).trim() : '';
          const model = meta.Model ? String(meta.Model).trim() : '';
          if (model) {
            deviceModel = model.toLowerCase().startsWith(make.toLowerCase()) ? model : `${make} ${model}`.trim();
          }
          if (meta.FNumber) aperture = `f${Number(meta.FNumber).toFixed(1).replace(/\.0$/, '')}`;
          if (meta.ExposureTime) shutter = formatShutter(Number(meta.ExposureTime));
          if (meta.ISO) iso = `ISO ${meta.ISO}`;
          if (meta.FocalLengthIn35mmFormat || meta.FocalLength) {
            focalLength = `${Math.round(Number(meta.FocalLengthIn35mmFormat || meta.FocalLength))} mm`;
          }
          if (typeof meta.latitude === 'number' && typeof meta.longitude === 'number') {
            const city = lookupOfflineCity(meta.latitude, meta.longitude);
            location = {
              provinceCity: city ?? `${meta.latitude.toFixed(2)}°N, ${meta.longitude.toFixed(2)}°E`,
              lat: meta.latitude,
              lng: meta.longitude,
              altitudeM: typeof meta.GPSAltitude === 'number' ? Math.round(meta.GPSAltitude) : undefined,
            };
          }
        }
      } catch {
        // Ignore unreadable EXIF gracefully
      }
    }

    items.push({
      id: `local-${i}-${file.name}-${file.lastModified}`,
      kind: isVideo ? 'video' : 'photo',
      category: isVideo ? 'normal' : isScreenshot ? 'screenshot' : isGif ? 'gif' : isSelfie ? 'selfie' : 'normal',
      url: objectUrl,
      fileName: file.name,
      takenAt,
      width,
      height,
      sizeBytes: file.size,
      isFavorite: false,
      isDeleted: false,
      ambientHex: '#252634',
      exif: { deviceModel, aperture, shutter, iso, focalLength },
      location,
      isLocalFile: true,
    });
  }

  return items;
}
