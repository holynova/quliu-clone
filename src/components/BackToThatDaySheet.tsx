import React from 'react';
import { Calendar, Check, Heart, Play, Trash2, X } from 'lucide-react';
import type { MediaItem } from '../types';
import { formatBytes, formatDayHeadingZh, formatDuration } from '../utils/offlineGeocoder';

interface BackToThatDaySheetProps {
  anchorItem: MediaItem | null;
  dayItems: MediaItem[];
  pendingTrashIds: Set<string>;
  onToggleTrash: (item: MediaItem) => void;
  onToggleFavorite: (item: MediaItem) => void;
  onSelectPhoto: (item: MediaItem) => void;
  onClose: () => void;
}

export const BackToThatDaySheet: React.FC<BackToThatDaySheetProps> = ({
  anchorItem,
  dayItems,
  pendingTrashIds,
  onToggleTrash,
  onToggleFavorite,
  onSelectPhoto,
  onClose,
}) => {
  if (!anchorItem) return null;

  const markedCount = dayItems.filter((i) => pendingTrashIds.has(i.id)).length;
  const markedBytes = dayItems
    .filter((i) => pendingTrashIds.has(i.id))
    .reduce((acc, cur) => acc + cur.sizeBytes, 0);

  return (
    <div
      className="absolute inset-0 z-50 flex flex-col bg-[#0B0B0F]/[0.96] backdrop-blur-xl"
    >
      {/* Header */}
      <div className="flex items-center justify-between px-5 pt-5 pb-3 border-b border-white/10">
        <div>
          <div className="flex items-center gap-2 text-[12px] text-[#6E7EFF] font-medium">
            <Calendar className="h-3.5 w-3.5" />
            <span>回到那天</span>
          </div>
          <h2 className="mt-0.5 text-[20px] font-bold text-white">
            {formatDayHeadingZh(anchorItem.takenAt)}
          </h2>
          <p className="text-[12px] text-white/55 mt-0.5">
            当天共 {dayItems.length} 项回忆
            {anchorItem.location ? ` · ${anchorItem.location.provinceCity}` : ''}
          </p>
        </div>
        <button
          type="button"
          onClick={onClose}
          aria-label="关闭回到那天"
          className="flex h-10 w-10 items-center justify-center rounded-full bg-white/10 text-white transition hover:bg-white/20"
        >
          <X className="h-5 w-5" />
        </button>
      </div>

      {/* 2-Column Story Grid */}
      <div className="flex-1 overflow-y-auto px-4 py-4">
        <div className="grid grid-cols-2 gap-3">
          {dayItems.map((item) => {
            const isMarked = pendingTrashIds.has(item.id);
            const isAnchor = item.id === anchorItem.id;
            const d = new Date(item.takenAt);
            const hm = `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`;

            return (
              <div
                key={item.id}
                className={`group relative overflow-hidden rounded-2xl border transition-all ${
                  isMarked
                    ? 'border-[#FF4D4F]/70 opacity-60'
                    : isAnchor
                      ? 'border-[#5B6CF9]'
                      : 'border-white/10'
                } bg-[#16161C]`}
              >
                <div
                  className="relative aspect-[3/4] w-full cursor-pointer overflow-hidden"
                  onClick={() => onSelectPhoto(item)}
                >
                  <img
                    src={item.kind === 'video' ? item.posterUrl || item.url : item.url}
                    alt={item.fileName}
                    className="h-full w-full object-cover transition-transform duration-300 group-hover:scale-105"
                  />

                  {/* Top-left time + video duration pill */}
                  <div className="absolute left-2 top-2 flex items-center gap-1 rounded-full bg-black/55 px-2 py-0.5 text-[11px] font-medium text-white backdrop-blur-md tabular-nums">
                    {item.kind === 'video' && <Play className="h-2.5 w-2.5 fill-white" />}
                    <span>{item.kind === 'video' ? formatDuration(item.durationSec) : hm}</span>
                  </div>

                  {/* Current anchor badge */}
                  {isAnchor && (
                    <div className="absolute right-2 top-2 rounded-full bg-[#5B6CF9] px-2 py-0.5 text-[10px] font-semibold text-white">
                      当前
                    </div>
                  )}

                  {/* Trashed overlay */}
                  {isMarked && (
                    <div className="absolute inset-0 flex items-center justify-center bg-[#FF4D4F]/25">
                      <span className="rounded-full bg-[#FF4D4F] px-2.5 py-1 text-[11px] font-semibold text-white">
                        已标待删
                      </span>
                    </div>
                  )}
                </div>

                {/* Quick Day-Story Controls: Favorite + Toggle Trash */}
                <div className="flex items-center justify-between px-2.5 py-2 bg-[#14141A]">
                  <span className="text-[11px] text-white/55 tabular-nums">
                    {formatBytes(item.sizeBytes)}
                  </span>
                  <div className="flex items-center gap-1.5">
                    <button
                      type="button"
                      onClick={() => onToggleFavorite(item)}
                      aria-label="收藏"
                      className="flex h-7 w-7 items-center justify-center rounded-full bg-white/[0.08] transition hover:bg-white/[0.16]"
                    >
                      <Heart
                        className={`h-3.5 w-3.5 ${
                          item.isFavorite ? 'fill-[#FF4D4F] text-[#FF4D4F]' : 'text-white/75'
                        }`}
                      />
                    </button>
                    <button
                      type="button"
                      onClick={() => onToggleTrash(item)}
                      aria-label={isMarked ? '恢复保留' : '标记删除'}
                      className={`flex h-7 w-7 items-center justify-center rounded-full transition ${
                        isMarked
                          ? 'bg-[#FF4D4F] text-white'
                          : 'bg-white/[0.08] text-white/75 hover:bg-[#FF4D4F]/25 hover:text-[#FF4D4F]'
                      }`}
                    >
                      {isMarked ? <Check className="h-3.5 w-3.5" /> : <Trash2 className="h-3.5 w-3.5" />}
                    </button>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      </div>

      {/* Footer summary */}
      <div className="border-t border-white/10 bg-[#111116] px-5 py-3.5 flex items-center justify-between">
        <div className="text-[12px] text-white/65">
          {markedCount > 0 ? (
            <span>
              本日已标记 <strong className="text-[#FF4D4F]">{markedCount} 项</strong>待删（{formatBytes(markedBytes)}）
            </span>
          ) : (
            <span>顺手点垃圾桶，可同时清理当天连拍废片</span>
          )}
        </div>
        <button
          type="button"
          onClick={onClose}
          className="rounded-full bg-[#5B6CF9] px-4 py-1.5 text-[13px] font-semibold text-white"
        >
          返回盲盒
        </button>
      </div>
    </div>
  );
};
