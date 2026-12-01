import React from 'react';
import {
  ChevronUp,
  Heart,
  Pause,
  Play,
  RotateCcw,
  Share2,
  Trash2,
  Volume2,
  VolumeX,
} from 'lucide-react';
import type { MediaItem } from '../types';
import { formatBytes, formatRelativeTimeZh } from '../utils/offlineGeocoder';

interface VideoFeedProps {
  videos: MediaItem[];
  currentIndex: number;
  canUndo: boolean;
  onChangeIndex: (nextIndex: number) => void;
  onToggleFavorite: (item: MediaItem) => void;
  onDeleteVideo: (item: MediaItem) => void;
  onUndo: () => void;
  onOpenDetails: (item: MediaItem) => void;
  onShare: (item: MediaItem) => void;
}

export const VideoFeed: React.FC<VideoFeedProps> = ({
  videos,
  currentIndex,
  canUndo,
  onChangeIndex,
  onToggleFavorite,
  onDeleteVideo,
  onUndo,
  onOpenDetails,
  onShare,
}) => {
  const videoRef = React.useRef<HTMLVideoElement | null>(null);
  const [paused, setPaused] = React.useState(false);
  const [muted, setMuted] = React.useState(true);
  const [progress, setProgress] = React.useState(0);
  const [dragY, setDragY] = React.useState(0);
  const startYRef = React.useRef<number | null>(null);

  const safeIdx = Math.min(Math.max(0, currentIndex), Math.max(0, videos.length - 1));
  const activeVideo = videos[safeIdx] ?? null;

  React.useEffect(() => {
    setPaused(false);
    setProgress(0);
    const el = videoRef.current;
    if (el) {
      el.currentTime = 0;
      el.play().catch(() => {});
    }
  }, [activeVideo?.id]);

  // Keyboard up/down navigation for videos
  React.useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (!activeVideo) return;
      if (e.key === 'ArrowDown' && safeIdx < videos.length - 1) {
        e.preventDefault();
        onChangeIndex(safeIdx + 1);
      } else if (e.key === 'ArrowUp' && safeIdx > 0) {
        e.preventDefault();
        onChangeIndex(safeIdx - 1);
      }
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [activeVideo, safeIdx, videos.length, onChangeIndex]);

  const togglePlay = () => {
    const el = videoRef.current;
    if (!el) return;
    if (el.paused) {
      el.play().catch(() => {});
      setPaused(false);
    } else {
      el.pause();
      setPaused(true);
    }
  };

  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    startYRef.current = e.clientY;
    setDragY(0);
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    if (startYRef.current === null) return;
    setDragY(e.clientY - startYRef.current);
  };

  const handlePointerUp = () => {
    if (startYRef.current === null) return;
    const dy = dragY;
    startYRef.current = null;
    setDragY(0);

    if (Math.abs(dy) < 12) {
      togglePlay();
      return;
    }
    if (dy < -65 && safeIdx < videos.length - 1) {
      onChangeIndex(safeIdx + 1);
    } else if (dy > 65 && safeIdx > 0) {
      onChangeIndex(safeIdx - 1);
    }
  };

  if (!activeVideo) {
    return (
      <div className="flex h-full w-full flex-col items-center justify-center bg-[#09090C] px-8 text-center">
        <div className="mb-4 flex h-16 w-16 items-center justify-center rounded-2xl bg-white/[0.08] text-white/55">
          <Play className="h-7 w-7" />
        </div>
        <h3 className="text-[18px] font-semibold text-white">所有视频都刷完啦</h3>
        <p className="mt-1.5 text-[13px] text-white/55">
          导入本地文件夹或重置演示数据，继续刷你自己的短视频
        </p>
      </div>
    );
  }

  return (
    <div className="relative h-full w-full overflow-hidden bg-black select-none">
      {/* Full-bleed Vertical Video Canvas (quliu_03.jpg) */}
      <div
        className="relative h-full w-full touch-none cursor-pointer transition-transform duration-200"
        style={{ transform: `translateY(${dragY * 0.25}px)` }}
        onPointerDown={handlePointerDown}
        onPointerMove={handlePointerMove}
        onPointerUp={handlePointerUp}
        onWheel={(e) => {
          if (e.deltaY > 45 && safeIdx < videos.length - 1) {
            onChangeIndex(safeIdx + 1);
          } else if (e.deltaY < -45 && safeIdx > 0) {
            onChangeIndex(safeIdx - 1);
          }
        }}
      >
        <video
          ref={videoRef}
          key={activeVideo.id}
          src={activeVideo.url}
          poster={activeVideo.posterUrl}
          autoPlay
          loop
          muted={muted}
          playsInline
          onTimeUpdate={(e) => {
            const v = e.currentTarget;
            if (v.duration > 0) {
              setProgress((v.currentTime / v.duration) * 100);
            }
          }}
          className="h-full w-full object-cover"
        />

        {/* Subtle Bottom Gradient Scrim */}
        <div className="pointer-events-none absolute inset-x-0 bottom-0 h-56 bg-gradient-to-t from-black/[0.88] via-black/[0.38] to-transparent" />

        {/* Center Pause Indicator */}
        {paused && (
          <div className="pointer-events-none absolute left-1/2 top-1/2 flex h-16 w-16 -translate-x-1/2 -translate-y-1/2 items-center justify-center rounded-full bg-black/55 text-white backdrop-blur-md">
            <Play className="ml-1 h-7 w-7 fill-white" />
          </div>
        )}
      </div>

      {/* Top Overlay: Video index & Sound toggle */}
      <div className="absolute inset-x-0 top-4 z-20 flex items-center justify-between px-4">
        <div className="rounded-full bg-black/45 px-3 py-1 text-[12px] font-medium text-white/90 backdrop-blur-md tabular-nums">
          短视频 · {safeIdx + 1} / {videos.length} · {formatBytes(activeVideo.sizeBytes)}
        </div>
        <button
          type="button"
          onClick={() => setMuted((m) => !m)}
          aria-label={muted ? '取消静音' : '静音'}
          className="flex h-9 w-9 items-center justify-center rounded-full bg-black/45 text-white backdrop-blur-md hover:bg-black/65"
        >
          {muted ? <VolumeX className="h-4 w-4" /> : <Volume2 className="h-4 w-4" />}
        </button>
      </div>

      {/* Right-Side Vertical Floating Dark-Glass Rail (exact quliu_03.jpg: Heart / Share / Trash / Undo) */}
      <div className="absolute right-4 bottom-32 z-30 flex flex-col items-center gap-3.5">
        <button
          type="button"
          onClick={() => onToggleFavorite(activeVideo)}
          aria-label="收藏视频"
          className="flex h-12 w-12 items-center justify-center rounded-full border border-white/[0.12] bg-black/[0.58] backdrop-blur-xl transition active:scale-90"
        >
          <Heart
            className={`h-5 w-5 ${
              activeVideo.isFavorite ? 'fill-[#FF4D4F] text-[#FF4D4F]' : 'text-white'
            }`}
          />
        </button>

        <button
          type="button"
          onClick={() => onShare(activeVideo)}
          aria-label="分享视频"
          className="flex h-12 w-12 items-center justify-center rounded-full border border-white/[0.12] bg-black/[0.58] text-white backdrop-blur-xl transition active:scale-90"
        >
          <Share2 className="h-5 w-5" />
        </button>

        <button
          type="button"
          onClick={() => onDeleteVideo(activeVideo)}
          aria-label="删除视频"
          className="flex h-12 w-12 items-center justify-center rounded-full border border-white/[0.12] bg-black/[0.58] text-white backdrop-blur-xl transition hover:bg-[#FF4D4F] active:scale-90"
        >
          <Trash2 className="h-5 w-5" />
        </button>

        <button
          type="button"
          disabled={!canUndo}
          onClick={onUndo}
          aria-label="撤销删除"
          className="flex h-12 w-12 items-center justify-center rounded-full border border-white/10 bg-black/40 text-white backdrop-blur-xl transition disabled:opacity-35 active:scale-90"
        >
          <RotateCcw className="h-5 w-5" />
        </button>
      </div>

      {/* Bottom-Left Relative Time + Location + Playback Progress Bar (exact quliu_03.jpg) */}
      <div className="absolute inset-x-4 bottom-[96px] z-20">
        <button
          type="button"
          onClick={() => onOpenDetails(activeVideo)}
          className="text-left group"
        >
          <div className="text-[16px] font-bold text-white drop-shadow">
            {formatRelativeTimeZh(activeVideo.takenAt)}
          </div>
          <div className="mt-0.5 flex items-center gap-1 text-[13px] text-white/85">
            <span>{activeVideo.location?.provinceCity ?? activeVideo.fileName}</span>
            <ChevronUp className="h-3.5 w-3.5 text-white/70 transition-transform group-hover:-translate-y-0.5" />
          </div>
        </button>

        {/* Playback Progress Track */}
        <div className="mt-3 flex items-center gap-2">
          <div className="h-[2.5px] flex-1 overflow-hidden rounded-full bg-white/25">
            <div
              className="h-full rounded-full bg-white transition-all duration-100"
              style={{ width: `${progress}%` }}
            />
          </div>
          <button
            type="button"
            onClick={togglePlay}
            aria-label={paused ? '继续播放' : '暂停播放'}
            className="text-white/70 hover:text-white"
          >
            {paused ? <Play className="h-3.5 w-3.5" /> : <Pause className="h-3.5 w-3.5" />}
          </button>
        </div>
      </div>
    </div>
  );
};
