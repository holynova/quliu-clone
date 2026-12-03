import React from 'react';
import {
  Download,
  Eye,
  FolderOpen,
  Github,
  HardDrive,
  Image as ImageIcon,
  PlayCircle,
  RotateCcw,
  Scan,
  Settings,
  SlidersHorizontal,
  Trash2,
  X,
} from 'lucide-react';
import type { DoneStats } from '../types';
import { formatBytes } from '../utils/offlineGeocoder';

interface StatsScreenProps {
  stats: DoneStats;
  libraryCount: number;
  isLocalLibrary: boolean;
  importing: boolean;
  onImportLocalFiles: (files: FileList) => void;
  onOpenGroupSizeModal: () => void;
  onResetAll: () => void;
}

export const StatsScreen: React.FC<StatsScreenProps> = ({
  stats,
  libraryCount,
  isLocalLibrary,
  importing,
  onImportLocalFiles,
  onOpenGroupSizeModal,
  onResetAll,
}) => {
  const [settingsOpen, setSettingsOpen] = React.useState(false);
  const fileInputRef = React.useRef<HTMLInputElement | null>(null);

  const totalFreed =
    stats.photos.freedBytes + stats.screenshots.freedBytes + stats.videos.freedBytes;
  const photoPct = totalFreed > 0 ? Math.round((stats.photos.freedBytes / totalFreed) * 100) : 0;
  const scrPct = totalFreed > 0 ? Math.round((stats.screenshots.freedBytes / totalFreed) * 100) : 0;
  const vidPct = totalFreed > 0 ? Math.max(0, 100 - photoPct - scrPct) : 0;

  const cards = [
    {
      key: 'photos',
      title: '照片',
      icon: <ImageIcon className="h-4 w-4 text-white/65" />,
      data: stats.photos,
    },
    {
      key: 'screenshots',
      title: '截屏',
      icon: <Scan className="h-4 w-4 text-white/65" />,
      data: stats.screenshots,
    },
    {
      key: 'videos',
      title: '视频',
      icon: <PlayCircle className="h-4 w-4 text-white/65" />,
      data: stats.videos,
    },
  ];

  return (
    <div
      className="relative flex h-full w-full flex-col overflow-y-auto px-4 pt-5 pb-28"
      style={{
        background:
          'radial-gradient(120% 45% at 50% 0%, rgba(55, 68, 168, 0.34) 0%, #09090D 52%, #07070A 100%)',
      }}
    >
      {/* Hidden Folder/Multi-file Picker */}
      <input
        ref={fileInputRef}
        type="file"
        multiple
        accept="image/*,video/*"
        // @ts-expect-error webkitdirectory is supported across Chromium/Safari for local folder import
        webkitdirectory=""
        className="hidden"
        onChange={(e) => {
          if (e.target.files && e.target.files.length > 0) {
            onImportLocalFiles(e.target.files);
            e.target.value = '';
          }
        }}
      />

      {/* Top Header (quliu_08.jpg) */}
      <div className="flex items-center justify-between mb-5">
        <div className="flex items-baseline gap-2">
          <h1 className="text-[24px] font-bold tracking-tight text-white">使用统计</h1>
          <span className="text-[12px] font-medium text-white/45 tabular-nums">v1.0.0</span>
        </div>
        <div className="flex items-center gap-2">
          <a
            href="https://github.com/holynova/quliu-clone"
            target="_blank"
            rel="noopener noreferrer"
            aria-label="GitHub 仓库"
            title="GitHub 仓库"
            className="flex h-10 w-10 items-center justify-center rounded-full border border-white/[0.12] bg-white/[0.08] text-white transition hover:bg-white/[0.16]"
          >
            <Github className="h-4 w-4" />
          </a>
          <button
            type="button"
            onClick={() => setSettingsOpen(true)}
            aria-label="设置"
            className="flex h-10 w-10 items-center justify-center rounded-full border border-white/[0.12] bg-white/[0.08] text-white transition hover:bg-white/[0.16]"
          >
            <Settings className="h-4 w-4" />
          </button>
        </div>
      </div>

      {/* Local Library Banner (replaces Linger Pro paywall with 100% Free Local Album Import!) */}
      <button
        type="button"
        disabled={importing}
        onClick={() => fileInputRef.current?.click()}
        className="mb-4 flex w-full items-center justify-between rounded-[22px] bg-gradient-to-r from-[#5B6CF9] via-[#535CEB] to-[#3E39C9] px-5 py-4 text-left shadow-[0_12px_30px_rgba(91,108,249,0.28)] transition hover:brightness-110 active:scale-[0.99]"
      >
        <div>
          <div className="flex items-center gap-2">
            <span className="font-serif text-[20px] font-semibold italic tracking-wide text-white">
              Linger Local
            </span>
            <span className="rounded-full bg-white/[0.18] px-2 py-0.5 text-[10px] font-semibold text-white">
              纯本地零上传
            </span>
          </div>
          <p className="mt-1 text-[12px] text-white/[0.82]">
            {importing
              ? '正在离线解析 EXIF 与拍摄城市...'
              : isLocalLibrary
                ? `已接入本机图库（${libraryCount} 项）· 点击更换文件夹`
                : `当前为演示相册（${libraryCount} 项）· 点击导入本地文件夹`}
          </p>
        </div>
        <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-white/[0.18] text-white">
          <FolderOpen className="h-5 w-5" />
        </span>
      </button>

      {/* Native Android Release APK Download Card */}
      <a
        href="https://github.com/holynova/quliu-clone/releases/download/v1.0.0/Quliu-v1.0.0-release.apk"
        target="_blank"
        rel="noopener noreferrer"
        className="mb-4 flex w-full items-center justify-between rounded-[20px] border border-white/10 bg-[#15151C]/90 px-4 py-3.5 text-left transition hover:bg-white/[0.08]"
      >
        <div>
          <div className="flex items-center gap-2 text-[14px] font-semibold text-white">
            <span>下载 Android 原生客户端</span>
            <span className="rounded-full bg-[#A3E635]/15 px-2 py-0.5 text-[10px] font-semibold text-[#A3E635]">
              v1.0.0 APK
            </span>
          </div>
          <p className="mt-0.5 text-[11px] text-white/55">
            直连手机相册 · 系统回收站安全删片 · 零网络权限
          </p>
        </div>
        <span className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-white/10 text-white">
          <Download className="h-4 w-4" />
        </span>
      </a>

      {/* Three Done-List Breakdown Cards (exact quliu_08.jpg 3-column layout) */}
      <div className="space-y-3">
        {cards.map((card) => (
          <div
            key={card.key}
            className="rounded-[22px] border border-white/10 bg-[#15151C]/90 px-4 py-4"
          >
            <div className="mb-3 flex items-center gap-2 text-[13px] font-medium text-white/75">
              {card.icon}
              <span>{card.title}</span>
            </div>

            <div className="grid grid-cols-3 gap-2">
              <div>
                <div className="flex items-center gap-1 text-[11px] font-medium text-[#6E7EFF]">
                  <Eye className="h-3 w-3" />
                  <span>查看</span>
                </div>
                <div className="mt-1 text-[20px] font-bold text-white tabular-nums">
                  {card.data.viewed.toLocaleString()}
                </div>
              </div>

              <div>
                <div className="flex items-center gap-1 text-[11px] font-medium text-[#FF4D4F]">
                  <Trash2 className="h-3 w-3" />
                  <span>删除</span>
                </div>
                <div className="mt-1 text-[20px] font-bold text-white tabular-nums">
                  {card.data.deleted.toLocaleString()}
                </div>
              </div>

              <div>
                <div className="flex items-center gap-1 text-[11px] font-medium text-[#A3E635]">
                  <HardDrive className="h-3 w-3" />
                  <span>清理</span>
                </div>
                <div className="mt-1 text-[20px] font-bold text-white tabular-nums">
                  {formatBytes(card.data.freedBytes)}
                </div>
              </div>
            </div>
          </div>
        ))}

        {/* Reclaimed Space Summary Card with 3-Color Stacked Bar (quliu_08.jpg bottom card) */}
        <div className="rounded-[22px] border border-white/10 bg-[#15151C]/90 px-4 py-4">
          <div className="flex items-center gap-2 text-[13px] font-medium text-white/75">
            <HardDrive className="h-4 w-4 text-white/65" />
            <span>腾出空间</span>
          </div>

          <div className="mt-2 text-[28px] font-bold tracking-tight text-white tabular-nums">
            {formatBytes(totalFreed)}
          </div>

          {/* Stacked Bar */}
          <div className="mt-3.5 flex h-2 w-full gap-1 overflow-hidden rounded-full bg-white/10">
            {totalFreed > 0 ? (
              <>
                {photoPct > 0 && (
                  <div
                    className="h-full rounded-full bg-[#5B6CF9]"
                    style={{ width: `${photoPct}%` }}
                  />
                )}
                {scrPct > 0 && (
                  <div
                    className="h-full rounded-full bg-[#FF4D4F]"
                    style={{ width: `${scrPct}%` }}
                  />
                )}
                {vidPct > 0 && (
                  <div
                    className="h-full rounded-full bg-[#A3E635]"
                    style={{ width: `${vidPct}%` }}
                  />
                )}
              </>
            ) : (
              <div className="h-full w-full rounded-full bg-white/[0.08]" />
            )}
          </div>

          {/* Legend */}
          <div className="mt-3 flex items-center justify-between text-[11px] text-white/65 tabular-nums">
            <span className="flex items-center gap-1.5">
              <span className="h-2 w-2 rounded-full bg-[#5B6CF9]" />
              照片 {photoPct}%
            </span>
            <span className="flex items-center gap-1.5">
              <span className="h-2 w-2 rounded-full bg-[#FF4D4F]" />
              截屏 {scrPct}%
            </span>
            <span className="flex items-center gap-1.5">
              <span className="h-2 w-2 rounded-full bg-[#A3E635]" />
              视频 {vidPct}%
            </span>
          </div>
        </div>
      </div>

      {/* Settings Drawer */}
      {settingsOpen && (
        <div
          className="absolute inset-0 z-50 flex items-end bg-black/65 backdrop-blur-sm p-3"
          onClick={() => setSettingsOpen(false)}
        >
          <div
            className="w-full rounded-[26px] border border-white/[0.14] bg-[#17171F] p-5 shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-[17px] font-bold text-white">偏好设置</h3>
              <button
                type="button"
                onClick={() => setSettingsOpen(false)}
                className="flex h-8 w-8 items-center justify-center rounded-full bg-white/10 text-white"
              >
                <X className="h-4 w-4" />
              </button>
            </div>

            <div className="space-y-2">
              <button
                type="button"
                onClick={() => {
                  setSettingsOpen(false);
                  onOpenGroupSizeModal();
                }}
                className="flex w-full items-center justify-between rounded-2xl bg-white/[0.05] px-4 py-3.5 text-left transition hover:bg-white/10"
              >
                <span className="flex items-center gap-3 text-[14px] text-white">
                  <SlidersHorizontal className="h-4 w-4 text-[#6E7EFF]" />
                  调整每组盲盒数量
                </span>
                <span className="text-[12px] text-white/50">15 / 20 / 30 / 50 / 100</span>
              </button>

              <button
                type="button"
                onClick={() => {
                  setSettingsOpen(false);
                  fileInputRef.current?.click();
                }}
                className="flex w-full items-center justify-between rounded-2xl bg-white/[0.05] px-4 py-3.5 text-left transition hover:bg-white/10"
              >
                <span className="flex items-center gap-3 text-[14px] text-white">
                  <FolderOpen className="h-4 w-4 text-[#A3E635]" />
                  导入本地照片/视频文件夹
                </span>
                <span className="text-[12px] text-white/50">离线解析 EXIF</span>
              </button>

              <button
                type="button"
                onClick={() => {
                  setSettingsOpen(false);
                  onResetAll();
                }}
                className="flex w-full items-center justify-between rounded-2xl bg-white/[0.05] px-4 py-3.5 text-left transition hover:bg-[#FF4D4F]/15"
              >
                <span className="flex items-center gap-3 text-[14px] text-[#FF8082]">
                  <RotateCcw className="h-4 w-4" />
                  重置演示相册与统计数据
                </span>
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
