import React from 'react';
import {
  Camera,
  Check,
  ChevronDown,
  ChevronUp,
  CircleDot,
  Heart,
  Image as ImageIcon,
  Images,
  Layers,
  RotateCcw,
  Scan,
  Share2,
  Shuffle,
  SlidersHorizontal,
  Trash2,
} from 'lucide-react';
import { PHOTO_CATEGORIES, type MediaItem, type PhotoCategory } from '../types';
import { extractAmbientColor } from '../utils/ambientColor';
import { formatBytes, formatRelativeTimeZh } from '../utils/offlineGeocoder';

interface PhotoBlindBoxProps {
  deck: MediaItem[];
  currentIndex: number;
  category: PhotoCategory;
  pendingTrashIds: Set<string>;
  canUndo: boolean;
  sameDayCount: number;
  immersive: boolean;
  onToggleImmersive: () => void;
  onChangeCategory: (cat: PhotoCategory) => void;
  onOpenGroupSizeModal: () => void;
  onNextPhoto: () => void;
  onPrevPhoto: () => void;
  onSwipeUpTrash: (item: MediaItem) => void;
  onUndo: () => void;
  onToggleFavorite: (item: MediaItem) => void;
  onOpenDetails: (item: MediaItem) => void;
  onOpenBackToThatDay: (item: MediaItem) => void;
  onOpenBatchConfirm: () => void;
  onDrawNewBatch: () => void;
  onShare: (item: MediaItem) => void;
}

const CATEGORY_ICON: Record<PhotoCategory, React.ReactNode> = {
  all: <ImageIcon className="h-4 w-4" />,
  screenshot: <Scan className="h-4 w-4" />,
  selfie: <Camera className="h-4 w-4" />,
  live: <CircleDot className="h-4 w-4" />,
  gif: <Layers className="h-4 w-4" />,
};

export const PhotoBlindBox: React.FC<PhotoBlindBoxProps> = ({
  deck,
  currentIndex,
  category,
  pendingTrashIds,
  canUndo,
  sameDayCount,
  immersive,
  onToggleImmersive,
  onChangeCategory,
  onOpenGroupSizeModal,
  onNextPhoto,
  onPrevPhoto,
  onSwipeUpTrash,
  onUndo,
  onToggleFavorite,
  onOpenDetails,
  onOpenBackToThatDay,
  onOpenBatchConfirm,
  onDrawNewBatch,
  onShare,
}) => {
  const [menuOpen, setMenuOpen] = React.useState(false);
  const [ambientHex, setAmbientHex] = React.useState('#2d231c');
  const [dragOffset, setDragOffset] = React.useState({ x: 0, y: 0 });
  const [isDragging, setIsDragging] = React.useState(false);
  const [flyingTrash, setFlyingTrash] = React.useState(false);
  const [heartBurst, setHeartBurst] = React.useState<{ x: number; y: number; key: number } | null>(null);

  const dragStartRef = React.useRef<{ x: number; y: number; t: number } | null>(null);
  const lastTapRef = React.useRef<number>(0);
  const singleTapTimerRef = React.useRef<number | null>(null);

  const isBatchFinished = deck.length > 0 && currentIndex >= deck.length;
  const activeItem = !isBatchFinished ? deck[currentIndex] : null;
  const prevItem = currentIndex > 0 ? deck[currentIndex - 1] : null;
  const nextItem = currentIndex + 1 < deck.length ? deck[currentIndex + 1] : null;

  // Dynamic ambient backdrop extracted from active photo (signature Linger aesthetic)
  React.useEffect(() => {
    if (!activeItem) return;
    let alive = true;
    setAmbientHex(activeItem.ambientHex);
    extractAmbientColor(activeItem.url, activeItem.ambientHex).then((hex) => {
      if (alive) setAmbientHex(hex);
    });
    return () => {
      alive = false;
    };
  }, [activeItem?.id, activeItem?.url, activeItem?.ambientHex]);

  // Keyboard shortcuts for silky desktop testing & power users
  React.useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (!activeItem || flyingTrash) return;
      if (e.key === 'ArrowRight') {
        e.preventDefault();
        onNextPhoto();
      } else if (e.key === 'ArrowLeft') {
        e.preventDefault();
        onPrevPhoto();
      } else if (e.key === 'ArrowUp' || e.key === 'Backspace') {
        e.preventDefault();
        triggerTrashFly(activeItem);
      } else if (e.key === ' ') {
        e.preventDefault();
        onToggleImmersive();
      } else if (e.key.toLowerCase() === 'l') {
        onToggleFavorite(activeItem);
      } else if (e.key.toLowerCase() === 'i') {
        onOpenDetails(activeItem);
      } else if (e.key.toLowerCase() === 'b') {
        onOpenBackToThatDay(activeItem);
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [activeItem, flyingTrash, onNextPhoto, onPrevPhoto, onToggleImmersive, onToggleFavorite, onOpenDetails, onOpenBackToThatDay]);

  const triggerTrashFly = React.useCallback(
    (item: MediaItem) => {
      if (flyingTrash) return;
      setFlyingTrash(true);
      setDragOffset({ x: 0, y: 0 });
      window.setTimeout(() => {
        setFlyingTrash(false);
        onSwipeUpTrash(item);
      }, 280);
    },
    [flyingTrash, onSwipeUpTrash]
  );

  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    if (!activeItem || flyingTrash) return;
    setMenuOpen(false);
    e.currentTarget.setPointerCapture(e.pointerId);
    dragStartRef.current = { x: e.clientX, y: e.clientY, t: performance.now() };
    setIsDragging(true);
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    if (!isDragging || !dragStartRef.current) return;
    const dx = e.clientX - dragStartRef.current.x;
    const dy = e.clientY - dragStartRef.current.y;
    setDragOffset({ x: dx, y: dy });
  };

  const handlePointerUp = (e: React.PointerEvent<HTMLDivElement>) => {
    if (!isDragging || !dragStartRef.current || !activeItem) return;
    const dx = e.clientX - dragStartRef.current.x;
    const dy = e.clientY - dragStartRef.current.y;
    const dt = Math.max(1, performance.now() - dragStartRef.current.t);
    const vy = (dy / dt) * 1000;
    const vx = (dx / dt) * 1000;

    setIsDragging(false);
    dragStartRef.current = null;

    // 1. Tap / Double-tap detection
    if (Math.abs(dx) < 10 && Math.abs(dy) < 10) {
      setDragOffset({ x: 0, y: 0 });
      const now = performance.now();
      const rect = e.currentTarget.getBoundingClientRect();
      if (now - lastTapRef.current < 270) {
        if (singleTapTimerRef.current) {
          window.clearTimeout(singleTapTimerRef.current);
          singleTapTimerRef.current = null;
        }
        lastTapRef.current = 0;
        setHeartBurst({
          x: e.clientX - rect.left,
          y: e.clientY - rect.top,
          key: Date.now(),
        });
        onToggleFavorite(activeItem);
      } else {
        lastTapRef.current = now;
        singleTapTimerRef.current = window.setTimeout(() => {
          onToggleImmersive();
        }, 260);
      }
      return;
    }

    // 2. Upward swipe -> Perspective Motion-Blur Delete (signature Linger gesture)
    if (dy < -88 || (dy < -42 && vy < -420 && Math.abs(dy) > Math.abs(dx))) {
      triggerTrashFly(activeItem);
      return;
    }

    // 3. Downward swipe -> Open Photo Details
    if (dy > 95 && Math.abs(dy) > Math.abs(dx) * 1.2) {
      setDragOffset({ x: 0, y: 0 });
      onOpenDetails(activeItem);
      return;
    }

    // 4. Left / Right swipe -> Next / Previous random photo
    if (dx < -65 || (dx < -35 && vx < -350)) {
      setDragOffset({ x: 0, y: 0 });
      onNextPhoto();
      return;
    }
    if (dx > 65 || (dx > 35 && vx > 350)) {
      setDragOffset({ x: 0, y: 0 });
      onPrevPhoto();
      return;
    }

    // Snap back
    setDragOffset({ x: 0, y: 0 });
  };

  // Upward drag transforms (recreating quliu_02.jpg perspective stretch + blur!)
  const upRatio = Math.max(0, Math.min(1, -dragOffset.y / 170));
  const upBlurPx = upRatio * 10;
  const cardScaleX = 1 - upRatio * 0.14;
  const cardScaleY = 1 + upRatio * 0.12;
  const cardRotateZ = dragOffset.x * 0.032;
  const progressPct = deck.length > 0 ? Math.min(100, ((Math.min(currentIndex + 1, deck.length)) / deck.length) * 100) : 0;
  const currentCatLabel = PHOTO_CATEGORIES.find((c) => c.id === category)?.label ?? '照片';

  return (
    <div
      className="relative flex h-full w-full flex-col overflow-hidden transition-colors duration-700"
      style={{
        background: `radial-gradient(120% 85% at 50% 18%, ${ambientHex} 0%, #141317 62%, #09090C 100%)`,
      }}
    >
      {/* Top Bar: Category Dropdown + Thin Progress Bar + Share/Trash Pill */}
      <div
        className={`relative z-30 flex items-center justify-between px-4 pt-4 pb-2 transition-opacity duration-300 ${
          immersive ? 'opacity-0 pointer-events-none' : 'opacity-100'
        }`}
      >
        {/* Left: Category Dropdown Trigger */}
        <div className="relative">
          <button
            type="button"
            onClick={() => setMenuOpen((v) => !v)}
            className="flex h-10 items-center gap-1.5 rounded-full border border-white/15 bg-black/[0.28] px-3.5 text-[13px] font-medium text-white backdrop-blur-xl transition hover:bg-black/45"
          >
            <span>{currentCatLabel}</span>
            <ChevronDown className={`h-3.5 w-3.5 transition-transform ${menuOpen ? 'rotate-180' : ''}`} />
          </button>

          {/* Frosted Popover Menu (exact quliu_06.jpg structure) */}
          {menuOpen && (
            <div className="absolute left-0 top-12 z-50 w-48 overflow-hidden rounded-2xl border border-white/[0.16] bg-[#2A1D12]/[0.88] p-1.5 shadow-2xl backdrop-blur-2xl">
              {PHOTO_CATEGORIES.map((cat) => {
                const selected = cat.id === category;
                return (
                  <button
                    key={cat.id}
                    type="button"
                    onClick={() => {
                      setMenuOpen(false);
                      onChangeCategory(cat.id);
                    }}
                    className="flex w-full items-center gap-2.5 rounded-xl px-3 py-2.5 text-left text-[14px] text-white transition hover:bg-white/10"
                  >
                    <span className="w-4 text-white">
                      {selected ? <Check className="h-4 w-4" /> : null}
                    </span>
                    <span className="text-white/80">{CATEGORY_ICON[cat.id]}</span>
                    <span className={selected ? 'font-semibold' : 'font-normal text-white/90'}>
                      {cat.label}
                    </span>
                  </button>
                );
              })}
              <div className="my-1.5 h-px bg-white/[0.12] mx-2" />
              <button
                type="button"
                onClick={() => {
                  setMenuOpen(false);
                  onOpenGroupSizeModal();
                }}
                className="flex w-full items-center gap-2.5 rounded-xl px-3 py-2.5 text-left text-[14px] text-white/90 transition hover:bg-white/10"
              >
                <span className="w-4" />
                <SlidersHorizontal className="h-4 w-4 text-white/80" />
                <span>调整每组数量</span>
              </button>
            </div>
          )}
        </div>

        {/* Center: Minimal Thin Group Progress Track (quliu_02 / quliu_04) */}
        <div className="mx-3 flex flex-1 flex-col items-center">
          <div className="h-[3.5px] w-28 overflow-hidden rounded-full bg-white/[0.22]">
            <div
              className="h-full rounded-full bg-white transition-all duration-300"
              style={{ width: `${progressPct}%` }}
            />
          </div>
          {deck.length > 0 && (
            <span className="mt-1 text-[10px] text-white/50 tabular-nums">
              {Math.min(currentIndex + 1, deck.length)} / {deck.length}
            </span>
          )}
        </div>

        {/* Right: Pending Trash Pill or Share Button */}
        <div className="flex items-center gap-2">
          {pendingTrashIds.size > 0 && (
            <button
              type="button"
              onClick={onOpenBatchConfirm}
              className="flex h-10 items-center gap-1.5 rounded-full border border-[#FF4D4F]/45 bg-[#FF4D4F]/[0.22] px-3 text-[12px] font-semibold text-[#FF8082] backdrop-blur-xl transition hover:bg-[#FF4D4F]/35 tabular-nums"
            >
              <Trash2 className="h-3.5 w-3.5" />
              <span>{pendingTrashIds.size}</span>
            </button>
          )}
          {activeItem && (
            <button
              type="button"
              onClick={() => onShare(activeItem)}
              aria-label="分享照片"
              className="flex h-10 w-10 items-center justify-center rounded-full border border-white/15 bg-black/[0.28] text-white backdrop-blur-xl transition hover:bg-black/45"
            >
              <Share2 className="h-4 w-4" />
            </button>
          )}
        </div>
      </div>

      {/* Main Card Stage */}
      <div className="relative flex flex-1 items-center justify-center px-3 pb-24 pt-1 select-none">
        {deck.length === 0 ? (
          <div className="flex flex-col items-center text-center px-8">
            <div className="flex h-16 w-16 items-center justify-center rounded-2xl bg-white/[0.08] text-white/60 mb-4">
              <ImageIcon className="h-7 w-7" />
            </div>
            <h3 className="text-[18px] font-semibold text-white">该分类暂无更多照片</h3>
            <p className="mt-1.5 text-[13px] text-white/55">
              切换「照片」分类，或导入你本地相册继续开盲盒
            </p>
            <button
              type="button"
              onClick={() => onChangeCategory('all')}
              className="mt-5 rounded-full bg-[#5B6CF9] px-6 py-2.5 text-[14px] font-semibold text-white"
            >
              查看全部照片
            </button>
          </div>
        ) : isBatchFinished ? (
          /* End of Group Batch Review / Draw Next Blind Box */
          <div className="w-full max-w-[330px] rounded-[28px] border border-white/[0.14] bg-[#16161D]/85 p-6 text-center backdrop-blur-2xl shadow-2xl">
            <div className="mx-auto mb-4 flex h-14 w-14 items-center justify-center rounded-2xl bg-[#5B6CF9]/20 text-[#6E7EFF]">
              <Shuffle className="h-7 w-7" />
            </div>
            <h3 className="text-[20px] font-bold text-white">本组盲盒已看完</h3>
            <p className="mt-2 text-[13px] leading-relaxed text-white/65">
              {pendingTrashIds.size > 0
                ? `你在本组中标记了 ${pendingTrashIds.size} 张废片，确认后即可腾出空间。`
                : '这组回忆都很珍贵，全部已妥善保留。'}
            </p>
            <div className="mt-6 space-y-2.5">
              {pendingTrashIds.size > 0 && (
                <button
                  type="button"
                  onClick={onOpenBatchConfirm}
                  className="flex h-12 w-full items-center justify-center gap-2 rounded-full bg-[#FF4D4F] text-[15px] font-semibold text-white transition hover:bg-[#ff6264]"
                >
                  <Trash2 className="h-4 w-4" />
                  <span>批量确认删除 ({pendingTrashIds.size})</span>
                </button>
              )}
              <button
                type="button"
                onClick={onDrawNewBatch}
                className="flex h-12 w-full items-center justify-center gap-2 rounded-full bg-[#5B6CF9] text-[15px] font-semibold text-white transition hover:bg-[#6E7EFF]"
              >
                <Shuffle className="h-4 w-4" />
                <span>再抽一组盲盒</span>
              </button>
            </div>
          </div>
        ) : activeItem ? (
          <>
            {/* Subtle Tilted Background Peeking Neighbor Cards (matches quliu_05 & quliu_06) */}
            {!immersive && prevItem && (
              <div className="pointer-events-none absolute left-[-42%] top-1/2 h-[66%] w-[68%] -translate-y-1/2 -rotate-6 overflow-hidden rounded-[24px] opacity-35 shadow-xl">
                <img src={prevItem.url} alt="" className="h-full w-full object-cover" />
              </div>
            )}
            {!immersive && nextItem && (
              <div className="pointer-events-none absolute right-[-42%] top-1/2 h-[66%] w-[68%] -translate-y-1/2 rotate-6 overflow-hidden rounded-[24px] opacity-35 shadow-xl">
                <img src={nextItem.url} alt="" className="h-full w-full object-cover" />
              </div>
            )}

            {/* Upward Delete Cue Pill */}
            {upRatio > 0.16 && (
              <div
                className="pointer-events-none absolute top-3 z-40 flex items-center gap-1.5 rounded-full bg-[#FF4D4F]/90 px-4 py-1.5 text-[13px] font-semibold text-white shadow-lg backdrop-blur-md transition-opacity"
                style={{ opacity: Math.min(1, upRatio * 1.4) }}
              >
                <Trash2 className="h-3.5 w-3.5" />
                <span>{upRatio > 0.52 ? '松手移入待删' : '继续上滑删除'}</span>
              </div>
            )}

            {/* Active Interactive Hero Photo Card */}
            <div
              onPointerDown={handlePointerDown}
              onPointerMove={handlePointerMove}
              onPointerUp={handlePointerUp}
              onPointerCancel={() => {
                setIsDragging(false);
                setDragOffset({ x: 0, y: 0 });
              }}
              className={`relative z-20 flex touch-none cursor-grab active:cursor-grabbing flex-col overflow-hidden bg-black shadow-[0_24px_60px_rgba(0,0,0,0.55)] ${
                immersive
                  ? 'h-[88%] w-full rounded-none'
                  : 'h-[92%] w-[94%] rounded-[26px]'
              } ${flyingTrash ? 'animate-trash-fly' : isDragging ? '' : 'transition-all duration-300 ease-out'}`}
              style={
                flyingTrash
                  ? undefined
                  : {
                      transform: `translate3d(${dragOffset.x}px, ${dragOffset.y}px, 0) scale(${cardScaleX}, ${cardScaleY}) rotate(${cardRotateZ}deg)`,
                      filter: upBlurPx > 0.2 ? `blur(${upBlurPx.toFixed(1)}px)` : 'none',
                    }
              }
            >
              <img
                src={activeItem.url}
                alt={activeItem.fileName}
                draggable={false}
                className="h-full w-full object-cover"
              />

              {/* Subtle Top & Bottom Scrim for Legible Metadata */}
              {!immersive && (
                <div className="pointer-events-none absolute inset-x-0 bottom-0 h-44 bg-gradient-to-t from-black/[0.82] via-black/[0.32] to-transparent" />
              )}

              {/* Favorite Badge Top-Left if Favorited */}
              {activeItem.isFavorite && !immersive && (
                <div className="absolute left-3.5 top-3.5 flex h-8 w-8 items-center justify-center rounded-full bg-black/45 backdrop-blur-md">
                  <Heart className="h-4 w-4 fill-[#FF4D4F] text-[#FF4D4F]" />
                </div>
              )}

              {/* Double-Tap Heart Pop Animation (quliu_04.jpg) */}
              {heartBurst && (
                <div
                  key={heartBurst.key}
                  className="pointer-events-none absolute z-40 animate-heart-pop"
                  style={{ left: heartBurst.x, top: heartBurst.y }}
                >
                  <Heart className="h-24 w-24 fill-[#FF4D4F] text-[#FF4D4F] drop-shadow-[0_10px_24px_rgba(255,77,79,0.55)]" />
                </div>
              )}

              {/* Bottom In-Card Metadata + Quick Actions */}
              {!immersive && (
                <div
                  className="absolute inset-x-0 bottom-0 z-30 flex items-end justify-between px-4 pb-4"
                  onPointerDown={(e) => e.stopPropagation()}
                >
                  <button
                    type="button"
                    onClick={() => onOpenDetails(activeItem)}
                    className="text-left group"
                  >
                    <div className="flex items-center gap-2">
                      <span className="text-[17px] font-bold text-white drop-shadow">
                        {formatRelativeTimeZh(activeItem.takenAt)}
                      </span>
                      <span className="text-[11px] text-white/65 tabular-nums">
                        {formatBytes(activeItem.sizeBytes)}
                      </span>
                    </div>
                    <div className="mt-0.5 flex items-center gap-1 text-[13px] text-white/[0.82]">
                      <span>{activeItem.location?.provinceCity ?? activeItem.exif.deviceModel}</span>
                      <ChevronUp className="h-3.5 w-3.5 text-white/65 transition-transform group-hover:-translate-y-0.5" />
                    </div>
                  </button>

                  {/* Action Cluster: Undo / Back-to-That-Day / Favorite / Trash */}
                  <div className="flex items-center gap-2">
                    {canUndo && (
                      <button
                        type="button"
                        onClick={onUndo}
                        aria-label="撤销上一步"
                        className="flex h-9 w-9 items-center justify-center rounded-full bg-black/[0.48] text-white/90 backdrop-blur-md transition hover:bg-black/70"
                      >
                        <RotateCcw className="h-4 w-4" />
                      </button>
                    )}
                    <button
                      type="button"
                      onClick={() => onOpenBackToThatDay(activeItem)}
                      aria-label="回到那天"
                      title="回到那天"
                      className="relative flex h-9 items-center gap-1 rounded-full bg-black/[0.48] px-3 text-[12px] font-medium text-white backdrop-blur-md transition hover:bg-[#5B6CF9]"
                    >
                      <Images className="h-3.5 w-3.5" />
                      <span>那天</span>
                      {sameDayCount > 1 && (
                        <span className="text-[10px] text-white/75 tabular-nums">({sameDayCount})</span>
                      )}
                    </button>
                    <button
                      type="button"
                      onClick={() => onToggleFavorite(activeItem)}
                      aria-label="收藏"
                      className="flex h-9 w-9 items-center justify-center rounded-full bg-black/[0.48] backdrop-blur-md transition hover:bg-black/70"
                    >
                      <Heart
                        className={`h-4 w-4 ${
                          activeItem.isFavorite ? 'fill-[#FF4D4F] text-[#FF4D4F]' : 'text-white'
                        }`}
                      />
                    </button>
                    <button
                      type="button"
                      onClick={() => triggerTrashFly(activeItem)}
                      aria-label="上滑删除"
                      className="flex h-9 w-9 items-center justify-center rounded-full bg-black/[0.48] text-white transition hover:bg-[#FF4D4F]"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                </div>
              )}
            </div>
          </>
        ) : null}
      </div>

      {/* Subtle Gesture Hint Strip above Bottom Dock */}
      {!immersive && activeItem && (
        <div className="pointer-events-none absolute inset-x-0 bottom-[84px] z-20 text-center text-[11px] text-white/45">
          上滑删除 · 左右切换 · 双击心动 · 单击沉浸
        </div>
      )}
    </div>
  );
};
