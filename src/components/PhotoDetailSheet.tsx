import React from 'react';
import { Camera, ChevronDown, Images, Navigation, Star } from 'lucide-react';
import type { MediaItem } from '../types';
import {
  formatBytes,
  formatFullDateTimeZh,
  formatRelativeTimeZh,
} from '../utils/offlineGeocoder';

interface PhotoDetailSheetProps {
  item: MediaItem | null;
  sameDayCount: number;
  onClose: () => void;
  onOpenBackToThatDay: (item: MediaItem) => void;
}

export const PhotoDetailSheet: React.FC<PhotoDetailSheetProps> = ({
  item,
  sameDayCount,
  onClose,
  onOpenBackToThatDay,
}) => {
  if (!item) return null;

  const loc = item.location;

  return (
    <div
      className="absolute inset-0 z-50 flex flex-col justify-end bg-black/65 backdrop-blur-md"
      onClick={onClose}
    >
      <div
        className="max-h-[88%] overflow-y-auto rounded-t-[30px] border-t border-white/[0.12] bg-gradient-to-b from-[#231B1A] via-[#131214] to-[#0A0A0D] px-5 pt-6 pb-7 shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Hero Relative Time & Exact Timestamp */}
        <h2 className="text-[28px] font-bold tracking-tight text-white leading-tight">
          {formatRelativeTimeZh(item.takenAt)}
        </h2>
        <p className="mt-1 text-[14px] text-white/75 tabular-nums">
          {formatFullDateTimeZh(item.takenAt)}
        </p>

        <div className="my-5 h-px bg-white/10" />

        {/* Camera & EXIF 4-box Grid (authentic Linger layout) */}
        <div className="flex items-center gap-1.5 text-[12px] text-white/45 mb-3">
          <Camera className="h-3.5 w-3.5" />
          <span>相片信息</span>
        </div>

        <div className="flex items-center justify-between text-[14px] mb-3.5">
          <span className="text-white/55">设备</span>
          <span className="font-medium text-white">{item.exif.deviceModel}</span>
        </div>

        <div className="grid grid-cols-4 gap-2 mb-4">
          {[
            { value: item.exif.aperture, label: '光圈' },
            { value: item.exif.shutter, label: '快门' },
            { value: item.exif.iso, label: '感光度' },
            { value: item.exif.focalLength, label: '焦距' },
          ].map((box) => (
            <div
              key={box.label}
              className="rounded-xl border border-white/[0.12] bg-white/[0.04] px-2 py-2.5 text-center"
            >
              <div className="text-[12px] font-semibold text-white tabular-nums truncate">
                {box.value}
              </div>
              <div className="mt-1 text-[10px] text-white/45">{box.label}</div>
            </div>
          ))}
        </div>

        <div className="space-y-2.5 text-[13px]">
          <div className="flex items-center justify-between">
            <span className="text-white/55 flex items-center gap-2">
              <span className="h-1 w-1 rounded-full bg-white/35" />
              文件名
            </span>
            <span className="font-medium text-white/90 tabular-nums truncate max-w-[60%]">
              {item.fileName}
            </span>
          </div>
          <div className="flex items-center justify-between">
            <span className="text-white/55 flex items-center gap-2">
              <span className="h-1 w-1 rounded-full bg-white/35" />
              分辨率
            </span>
            <span className="font-medium text-white/90 tabular-nums">
              {item.width} × {item.height}
            </span>
          </div>
          <div className="flex items-center justify-between">
            <span className="text-white/55 flex items-center gap-2">
              <span className="h-1 w-1 rounded-full bg-white/35" />
              文件大小
            </span>
            <span className="font-medium text-white/90 tabular-nums">
              {formatBytes(item.sizeBytes)}
            </span>
          </div>
        </div>

        {/* Location Card with Offline Styled Map + Altitude Chip */}
        {loc && (
          <>
            <div className="my-5 h-px bg-white/10" />
            <div className="flex items-center gap-1.5 text-[12px] text-white/45 mb-3">
              <Navigation className="h-3.5 w-3.5" />
              <span>拍摄位置</span>
            </div>

            <div className="relative h-[132px] w-full overflow-hidden rounded-2xl border border-white/10 bg-[#355A4A]">
              {/* Offline Topographic SVG Map Pattern */}
              <svg
                viewBox="0 0 360 140"
                className="absolute inset-0 h-full w-full"
                preserveAspectRatio="xMidYMid slice"
              >
                <rect width="360" height="140" fill="#426956" />
                <path
                  d="M-10,95 C40,70 70,110 120,85 C170,60 220,105 270,70 C310,45 340,65 370,50 L370,150 L-10,150 Z"
                  fill="#2E5449"
                />
                <path
                  d="M0,25 C65,45 100,15 160,35 C220,55 275,20 360,35 L360,0 L0,0 Z"
                  fill="#4D7861"
                />
                <path
                  d="M118,140 C138,108 158,88 184,70 C210,52 225,28 242,0"
                  fill="none"
                  stroke="rgba(255,255,255,0.22)"
                  strokeWidth="2.5"
                />
                <path
                  d="M35,140 C75,115 128,112 184,70 C240,28 295,62 360,48"
                  fill="none"
                  stroke="rgba(255,255,255,0.14)"
                  strokeWidth="1.5"
                  strokeDasharray="4 4"
                />
                <circle cx="88" cy="52" r="24" fill="#234848" opacity="0.65" />
                <circle cx="290" cy="96" r="32" fill="#234848" opacity="0.55" />
              </svg>

              {/* Landmark Badge */}
              {loc.landmark && (
                <div className="absolute left-[54%] top-[24%] flex items-center gap-1 rounded-full bg-[#1C2230]/80 px-2.5 py-0.5 text-[11px] font-medium text-white backdrop-blur-md">
                  <Star className="h-3 w-3 fill-[#6E7EFF] text-[#6E7EFF]" />
                  <span>{loc.landmark}</span>
                </div>
              )}

              {/* Center Glowing Green GPS Pin */}
              <div className="absolute left-1/2 top-1/2 -translate-x-1/2 -translate-y-1/2">
                <span className="absolute -inset-2.5 rounded-full bg-[#34D399]/25" />
                <span className="relative block h-4 w-4 rounded-full border-2 border-white bg-[#22C55E] shadow-lg" />
              </div>

              {/* Offline Coordinate Pill Bottom-Left */}
              <div className="absolute bottom-2.5 left-2.5 rounded-full bg-black/45 px-2.5 py-0.5 text-[10px] text-white/85 backdrop-blur-md tabular-nums">
                {loc.lat.toFixed(2)}°N, {loc.lng.toFixed(2)}°E
              </div>

              {/* Altitude Capsule Bottom-Right */}
              {loc.altitudeM !== undefined && (
                <div className="absolute bottom-2.5 right-2.5 rounded-full bg-white/[0.92] px-2.5 py-0.5 text-[11px] font-semibold text-[#111216] tabular-nums shadow">
                  海拔 {loc.altitudeM} m
                </div>
              )}
            </div>

            <div className="mt-2.5 flex items-center justify-between text-[13px]">
              <span className="text-white/55">{loc.landmark ?? '拍摄地'}</span>
              <span className="font-medium text-white">{loc.provinceCity}</span>
            </div>
          </>
        )}

        {/* Bottom Controls: Close Chevron + Back to That Day Button */}
        <div className="mt-6 flex items-center justify-between gap-3">
          <div className="w-11" />
          <button
            type="button"
            onClick={onClose}
            aria-label="收起照片详情"
            className="flex h-11 flex-1 max-w-[200px] items-center justify-center rounded-full bg-white/10 text-white/85 transition hover:bg-white/[0.16]"
          >
            <ChevronDown className="h-5 w-5" />
          </button>
          <button
            type="button"
            onClick={() => onOpenBackToThatDay(item)}
            title="回到那天"
            className="relative flex h-11 w-11 items-center justify-center rounded-full border border-white/15 bg-white/10 text-white transition hover:bg-[#5B6CF9]"
          >
            <Images className="h-5 w-5" />
            {sameDayCount > 1 && (
              <span className="absolute -top-1 -right-1 flex h-4 min-w-4 items-center justify-center rounded-full bg-[#5B6CF9] px-1 text-[10px] font-bold text-white tabular-nums">
                {sameDayCount}
              </span>
            )}
          </button>
        </div>
      </div>
    </div>
  );
};
