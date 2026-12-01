import React from 'react';
import { Hash } from 'lucide-react';
import { GROUP_SIZE_OPTIONS, type BatchSettings } from '../types';

interface GroupSizeModalProps {
  open: boolean;
  settings: BatchSettings;
  onSave: (photoSize: 15 | 20 | 30 | 50 | 100, videoSize: 15 | 20 | 30 | 50 | 100) => void;
  onClose: () => void;
}

export const GroupSizeModal: React.FC<GroupSizeModalProps> = ({
  open,
  settings,
  onSave,
  onClose,
}) => {
  const [photoSize, setPhotoSize] = React.useState(settings.photoGroupSize);
  const [videoSize, setVideoSize] = React.useState(settings.videoGroupSize);

  React.useEffect(() => {
    if (open) {
      setPhotoSize(settings.photoGroupSize);
      setVideoSize(settings.videoGroupSize);
    }
  }, [open, settings.photoGroupSize, settings.videoGroupSize]);

  if (!open) return null;

  return (
    <div
      className="absolute inset-0 z-50 flex items-end justify-center bg-black/55 backdrop-blur-sm p-4"
      onClick={onClose}
    >
      <div
        className="w-full rounded-[28px] border border-white/15 bg-[#1B1B21]/[0.92] backdrop-blur-2xl p-5 shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center gap-2.5 mb-5">
          <span className="flex h-6 w-6 items-center justify-center rounded-full bg-[#5B6CF9]/20 text-[#6E7EFF]">
            <Hash className="h-3.5 w-3.5" />
          </span>
          <h3 className="text-[16px] font-semibold text-white">每组数量</h3>
        </div>

        <div className="space-y-4">
          <div>
            <p className="mb-2 text-[13px] text-white/65">照片每组数量</p>
            <div className="grid grid-cols-5 rounded-full bg-white/10 p-1">
              {GROUP_SIZE_OPTIONS.map((n) => {
                const active = photoSize === n;
                return (
                  <button
                    key={n}
                    type="button"
                    onClick={() => setPhotoSize(n)}
                    className={`rounded-full py-1.5 text-[13px] font-medium tabular-nums transition-all ${
                      active
                        ? 'bg-[#5B6CF9] text-white shadow-sm'
                        : 'text-white/75 hover:text-white'
                    }`}
                  >
                    {n}
                  </button>
                );
              })}
            </div>
          </div>

          <div>
            <p className="mb-2 text-[13px] text-white/65">视频每组数量</p>
            <div className="grid grid-cols-5 rounded-full bg-white/10 p-1">
              {GROUP_SIZE_OPTIONS.map((n) => {
                const active = videoSize === n;
                return (
                  <button
                    key={n}
                    type="button"
                    onClick={() => setVideoSize(n)}
                    className={`rounded-full py-1.5 text-[13px] font-medium tabular-nums transition-all ${
                      active
                        ? 'bg-[#5B6CF9] text-white shadow-sm'
                        : 'text-white/75 hover:text-white'
                    }`}
                  >
                    {n}
                  </button>
                );
              })}
            </div>
          </div>
        </div>

        <div className="mt-7 grid grid-cols-2 gap-3">
          <button
            type="button"
            onClick={onClose}
            className="h-12 rounded-full bg-white/[0.12] text-[15px] font-medium text-white/85 transition hover:bg-white/[0.18]"
          >
            取消
          </button>
          <button
            type="button"
            onClick={() => {
              onSave(photoSize, videoSize);
              onClose();
            }}
            className="h-12 rounded-full bg-[#5B6CF9] text-[15px] font-semibold text-white transition hover:bg-[#6E7EFF]"
          >
            确认
          </button>
        </div>
      </div>
    </div>
  );
};
