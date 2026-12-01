import React from 'react';
import { RotateCcw, Trash2, X } from 'lucide-react';
import type { MediaItem } from '../types';
import { formatBytes } from '../utils/offlineGeocoder';

interface BatchConfirmSheetProps {
  open: boolean;
  items: MediaItem[];
  onRestoreItem: (id: string) => void;
  onConfirmDelete: () => void;
  onClose: () => void;
}

export const BatchConfirmSheet: React.FC<BatchConfirmSheetProps> = ({
  open,
  items,
  onRestoreItem,
  onConfirmDelete,
  onClose,
}) => {
  if (!open) return null;

  const totalBytes = items.reduce((sum, i) => sum + i.sizeBytes, 0);

  return (
    <div
      className="absolute inset-0 z-50 flex items-end justify-center bg-black/65 backdrop-blur-md p-3"
      onClick={onClose}
    >
      <div
        className="w-full max-h-[82%] flex flex-col rounded-[28px] border border-white/[0.14] bg-[#16161C] p-5 shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-start justify-between">
          <div>
            <h3 className="text-[18px] font-bold text-white">
              确认移入回收站（{items.length} 项）
            </h3>
            <p className="mt-1 text-[12px] text-white/55 tabular-nums">
              预计腾出 <span className="text-[#A3E635] font-semibold">{formatBytes(totalBytes)}</span> · 点击任意照片可撤回保留
            </p>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="关闭确认弹窗"
            className="flex h-9 w-9 items-center justify-center rounded-full bg-white/10 text-white/80 hover:bg-white/20"
          >
            <X className="h-4 w-4" />
          </button>
        </div>

        {items.length === 0 ? (
          <div className="py-12 text-center text-[13px] text-white/55">
            待删清单已清空，所有照片均已保留
          </div>
        ) : (
          <div className="my-4 grid grid-cols-3 gap-2.5 overflow-y-auto pr-0.5 max-h-[300px]">
            {items.map((item) => (
              <button
                key={item.id}
                type="button"
                onClick={() => onRestoreItem(item.id)}
                className="group relative aspect-square overflow-hidden rounded-xl border border-white/10 bg-black"
              >
                <img
                  src={item.kind === 'video' ? item.posterUrl || item.url : item.url}
                  alt={item.fileName}
                  className="h-full w-full object-cover transition group-hover:opacity-75"
                />
                <span className="absolute right-1.5 top-1.5 flex h-6 w-6 items-center justify-center rounded-full bg-black/70 text-white">
                  <RotateCcw className="h-3 w-3" />
                </span>
                <span className="absolute bottom-1 left-1 rounded bg-black/65 px-1.5 py-0.5 text-[10px] text-white/85 tabular-nums">
                  {formatBytes(item.sizeBytes)}
                </span>
              </button>
            ))}
          </div>
        )}

        <div className="mt-2 grid grid-cols-2 gap-3">
          <button
            type="button"
            onClick={onClose}
            className="h-12 rounded-full bg-white/10 text-[14px] font-medium text-white/85 hover:bg-white/[0.16]"
          >
            继续看本组
          </button>
          <button
            type="button"
            disabled={items.length === 0}
            onClick={onConfirmDelete}
            className="flex h-12 items-center justify-center gap-1.5 rounded-full bg-[#FF4D4F] text-[14px] font-semibold text-white transition hover:bg-[#ff6264] disabled:opacity-40"
          >
            <Trash2 className="h-4 w-4" />
            <span>删除 {items.length} 项</span>
          </button>
        </div>
      </div>
    </div>
  );
};
