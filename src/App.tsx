import React from 'react';
import { Clapperboard, Download, Github, Layers, User } from 'lucide-react';
import { BackToThatDaySheet } from './components/BackToThatDaySheet';
import { BatchConfirmSheet } from './components/BatchConfirmSheet';
import { GroupSizeModal } from './components/GroupSizeModal';
import { PhotoBlindBox } from './components/PhotoBlindBox';
import { PhotoDetailSheet } from './components/PhotoDetailSheet';
import { StatsScreen } from './components/StatsScreen';
import { VideoFeed } from './components/VideoFeed';
import { createDemoLibrary } from './data/demoLibrary';
import type { BatchSettings, DoneStats, MainTab, MediaItem, PhotoCategory } from './types';
import { parseLocalMediaFiles } from './utils/localFolderLoader';
import { formatBytes, formatDayKey } from './utils/offlineGeocoder';

const STATS_KEY = 'quliu_clone_done_stats_v1';
const SETTINGS_KEY = 'quliu_clone_settings_v1';

const DEFAULT_STATS: DoneStats = {
  photos: { viewed: 142, deleted: 38, freedBytes: 164_000_000 },
  screenshots: { viewed: 46, deleted: 21, freedBytes: 58_400_000 },
  videos: { viewed: 19, deleted: 6, freedBytes: 412_000_000 },
};

const DEFAULT_SETTINGS: BatchSettings = {
  photoGroupSize: 30,
  videoGroupSize: 15,
  hapticFeedback: true,
  immersiveAutoHide: false,
};

function shuffle<T>(arr: T[]): T[] {
  const copy = [...arr];
  for (let i = copy.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [copy[i], copy[j]] = [copy[j], copy[i]];
  }
  return copy;
}

function loadJson<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(key);
    if (!raw) return fallback;
    return { ...fallback, ...JSON.parse(raw) };
  } catch {
    return fallback;
  }
}

export function App() {
  const [library, setLibrary] = React.useState<MediaItem[]>(() => createDemoLibrary());
  const [isLocalLibrary, setIsLocalLibrary] = React.useState(false);
  const [importing, setImporting] = React.useState(false);

  const [activeTab, setActiveTab] = React.useState<MainTab>('photos');
  const [category, setCategory] = React.useState<PhotoCategory>('all');
  const [immersive, setImmersive] = React.useState(false);

  const [settings, setSettings] = React.useState<BatchSettings>(() =>
    loadJson(SETTINGS_KEY, DEFAULT_SETTINGS)
  );
  const [stats, setStats] = React.useState<DoneStats>(() => loadJson(STATS_KEY, DEFAULT_STATS));

  // Photo Blind-Box batch state
  const [photoDeckIds, setPhotoDeckIds] = React.useState<string[]>([]);
  const [photoIndex, setPhotoIndex] = React.useState(0);
  const [pendingTrashIds, setPendingTrashIds] = React.useState<Set<string>>(() => new Set());
  const [undoStack, setUndoStack] = React.useState<
    Array<{ kind: 'photo-mark'; id: string; prevIndex: number } | { kind: 'video-delete'; id: string }>
  >([]);

  // Video Feed state
  const [videoDeckIds, setVideoDeckIds] = React.useState<string[]>([]);
  const [videoIndex, setVideoIndex] = React.useState(0);

  // Overlays & Toast
  const [groupSizeModalOpen, setGroupSizeModalOpen] = React.useState(false);
  const [batchConfirmOpen, setBatchConfirmOpen] = React.useState(false);
  const [detailItemId, setDetailItemId] = React.useState<string | null>(null);
  const [backToDayAnchorId, setBackToDayAnchorId] = React.useState<string | null>(null);
  const [toast, setToast] = React.useState<string | null>(null);

  const viewedIdsThisSession = React.useRef<Set<string>>(new Set());
  const toastTimerRef = React.useRef<number | null>(null);

  const showToast = React.useCallback((msg: string) => {
    setToast(msg);
    if (toastTimerRef.current) window.clearTimeout(toastTimerRef.current);
    toastTimerRef.current = window.setTimeout(() => setToast(null), 2200);
  }, []);

  React.useEffect(() => {
    try {
      localStorage.setItem(STATS_KEY, JSON.stringify(stats));
    } catch {
      // ignore storage quota
    }
  }, [stats]);

  React.useEffect(() => {
    try {
      localStorage.setItem(SETTINGS_KEY, JSON.stringify(settings));
    } catch {
      // ignore
    }
  }, [settings]);

  const itemById = React.useMemo(() => {
    const map = new Map<string, MediaItem>();
    for (const item of library) map.set(item.id, item);
    return map;
  }, [library]);

  const drawPhotoBatch = React.useCallback(
    (sourceLibrary: MediaItem[], cat: PhotoCategory, groupSize: number) => {
      const candidates = sourceLibrary.filter((item) => {
        if (item.kind !== 'photo' || item.isDeleted) return false;
        if (cat === 'all') return true;
        return item.category === cat;
      });
      const shuffled = shuffle(candidates);
      // Keep a crisp hero photo first if the initial shuffle landed on an intentional blur sample
      if (shuffled.length > 1 && shuffled[0].fileName.includes('BLUR')) {
        const sharpIdx = shuffled.findIndex((i) => !i.fileName.includes('BLUR'));
        if (sharpIdx > 0) {
          [shuffled[0], shuffled[sharpIdx]] = [shuffled[sharpIdx], shuffled[0]];
        }
      }
      const picked = shuffled.slice(0, groupSize).map((i) => i.id);
      setPhotoDeckIds(picked);
      setPhotoIndex(0);
    },
    []
  );

  const drawVideoBatch = React.useCallback((sourceLibrary: MediaItem[], groupSize: number) => {
    const candidates = sourceLibrary.filter((i) => i.kind === 'video' && !i.isDeleted);
    setVideoDeckIds(shuffle(candidates).slice(0, groupSize).map((i) => i.id));
    setVideoIndex(0);
  }, []);

  // Initial blind box deal on mount
  React.useEffect(() => {
    drawPhotoBatch(library, 'all', settings.photoGroupSize);
    drawVideoBatch(library, settings.videoGroupSize);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const photoDeck = React.useMemo(
    () =>
      photoDeckIds
        .map((id) => itemById.get(id))
        .filter((i): i is MediaItem => Boolean(i) && !i!.isDeleted),
    [photoDeckIds, itemById]
  );

  const videoDeck = React.useMemo(
    () =>
      videoDeckIds
        .map((id) => itemById.get(id))
        .filter((i): i is MediaItem => Boolean(i) && !i!.isDeleted),
    [videoDeckIds, itemById]
  );

  const activePhoto = photoIndex < photoDeck.length ? photoDeck[photoIndex] : null;
  const activeVideo = videoDeck[Math.min(videoIndex, Math.max(0, videoDeck.length - 1))] ?? null;

  // Record "viewed" Done-List counter whenever a new card or video appears
  React.useEffect(() => {
    const current = activeTab === 'photos' ? activePhoto : activeTab === 'videos' ? activeVideo : null;
    if (!current || viewedIdsThisSession.current.has(current.id)) return;
    viewedIdsThisSession.current.add(current.id);
    setStats((prev) => {
      if (current.kind === 'video') {
        return { ...prev, videos: { ...prev.videos, viewed: prev.videos.viewed + 1 } };
      }
      if (current.category === 'screenshot') {
        return {
          ...prev,
          screenshots: { ...prev.screenshots, viewed: prev.screenshots.viewed + 1 },
        };
      }
      return { ...prev, photos: { ...prev.photos, viewed: prev.photos.viewed + 1 } };
    });
  }, [activeTab, activePhoto?.id, activeVideo?.id]);

  const getSameDayItems = React.useCallback(
    (anchor: MediaItem | null): MediaItem[] => {
      if (!anchor) return [];
      const dayKey = formatDayKey(anchor.takenAt);
      return library
        .filter((i) => !i.isDeleted && formatDayKey(i.takenAt) === dayKey)
        .sort((a, b) => a.takenAt - b.takenAt);
    },
    [library]
  );

  const handleToggleFavorite = React.useCallback(
    (item: MediaItem) => {
      const nextFav = !item.isFavorite;
      setLibrary((prev) =>
        prev.map((p) => (p.id === item.id ? { ...p, isFavorite: nextFav } : p))
      );
      showToast(nextFav ? '已珍藏心动瞬间' : '已取消收藏');
    },
    [showToast]
  );

  const handleSwipeUpTrashPhoto = React.useCallback(
    (item: MediaItem) => {
      setPendingTrashIds((prev) => {
        const next = new Set(prev);
        next.add(item.id);
        return next;
      });
      setUndoStack((prev) => [...prev, { kind: 'photo-mark', id: item.id, prevIndex: photoIndex }]);
      setPhotoIndex((idx) => idx + 1);
      showToast('已标记待删 · 本组结束后统一确认');
    },
    [photoIndex, showToast]
  );

  const handleDeleteVideoImmediate = React.useCallback(
    (video: MediaItem) => {
      setLibrary((prev) => prev.map((p) => (p.id === video.id ? { ...p, isDeleted: true } : p)));
      setStats((prev) => ({
        ...prev,
        videos: {
          ...prev.videos,
          deleted: prev.videos.deleted + 1,
          freedBytes: prev.videos.freedBytes + video.sizeBytes,
        },
      }));
      setUndoStack((prev) => [...prev, { kind: 'video-delete', id: video.id }]);
      showToast(`已移入回收站 · 释放 ${formatBytes(video.sizeBytes)}`);
    },
    [showToast]
  );

  const handleUndo = React.useCallback(() => {
    const last = undoStack[undoStack.length - 1];
    if (!last) return;
    setUndoStack((prev) => prev.slice(0, -1));

    if (last.kind === 'photo-mark') {
      setPendingTrashIds((prev) => {
        const next = new Set(prev);
        next.delete(last.id);
        return next;
      });
      setPhotoIndex(last.prevIndex);
      showToast('已撤回上一张照片');
    } else if (last.kind === 'video-delete') {
      const restored = itemById.get(last.id);
      setLibrary((prev) => prev.map((p) => (p.id === last.id ? { ...p, isDeleted: false } : p)));
      if (restored) {
        setStats((prev) => ({
          ...prev,
          videos: {
            ...prev.videos,
            deleted: Math.max(0, prev.videos.deleted - 1),
            freedBytes: Math.max(0, prev.videos.freedBytes - restored.sizeBytes),
          },
        }));
      }
      showToast('已恢复上一条视频');
    }
  }, [undoStack, itemById, showToast]);

  const handleConfirmBatchDelete = React.useCallback(() => {
    const idsToDelete = Array.from(pendingTrashIds);
    const itemsToDelete = idsToDelete
      .map((id) => itemById.get(id))
      .filter((i): i is MediaItem => Boolean(i) && !i!.isDeleted);

    if (itemsToDelete.length === 0) {
      setBatchConfirmOpen(false);
      return;
    }

    let photoDel = 0;
    let photoBytes = 0;
    let scrDel = 0;
    let scrBytes = 0;
    let vidDel = 0;
    let vidBytes = 0;

    for (const item of itemsToDelete) {
      if (item.kind === 'video') {
        vidDel++;
        vidBytes += item.sizeBytes;
      } else if (item.category === 'screenshot') {
        scrDel++;
        scrBytes += item.sizeBytes;
      } else {
        photoDel++;
        photoBytes += item.sizeBytes;
      }
    }

    const totalFreed = photoBytes + scrBytes + vidBytes;
    const deletedSet = new Set(idsToDelete);

    setLibrary((prev) =>
      prev.map((p) => (deletedSet.has(p.id) ? { ...p, isDeleted: true } : p))
    );
    setStats((prev) => ({
      photos: {
        ...prev.photos,
        deleted: prev.photos.deleted + photoDel,
        freedBytes: prev.photos.freedBytes + photoBytes,
      },
      screenshots: {
        ...prev.screenshots,
        deleted: prev.screenshots.deleted + scrDel,
        freedBytes: prev.screenshots.freedBytes + scrBytes,
      },
      videos: {
        ...prev.videos,
        deleted: prev.videos.deleted + vidDel,
        freedBytes: prev.videos.freedBytes + vidBytes,
      },
    }));
    setPendingTrashIds(new Set());
    setUndoStack([]);
    setBatchConfirmOpen(false);
    showToast(`已清理 ${itemsToDelete.length} 项 · 腾出 ${formatBytes(totalFreed)}`);
  }, [pendingTrashIds, itemById, showToast]);

  const handleImportLocalFiles = async (files: FileList) => {
    setImporting(true);
    try {
      const parsed = await parseLocalMediaFiles(files);
      if (parsed.length === 0) {
        showToast('未找到支持的照片或视频文件');
        return;
      }
      setLibrary(parsed);
      setIsLocalLibrary(true);
      setPendingTrashIds(new Set());
      setUndoStack([]);
      setCategory('all');
      drawPhotoBatch(parsed, 'all', settings.photoGroupSize);
      drawVideoBatch(parsed, settings.videoGroupSize);
      setActiveTab('photos');
      showToast(`已离线加载 ${parsed.length} 项本地媒体`);
    } finally {
      setImporting(false);
    }
  };

  const handleResetAll = () => {
    const fresh = createDemoLibrary();
    setLibrary(fresh);
    setIsLocalLibrary(false);
    setPendingTrashIds(new Set());
    setUndoStack([]);
    setCategory('all');
    setStats(DEFAULT_STATS);
    drawPhotoBatch(fresh, 'all', settings.photoGroupSize);
    drawVideoBatch(fresh, settings.videoGroupSize);
    showToast('演示相册与统计数据已重置');
  };

  const handleShare = (item: MediaItem) => {
    if (navigator.clipboard) {
      navigator.clipboard
        .writeText(`${item.fileName} · ${item.location?.provinceCity ?? '去留回忆'}`)
        .catch(() => {});
    }
    showToast(`已复制「${item.fileName}」回忆信息`);
  };

  const pendingTrashItems = React.useMemo(
    () =>
      Array.from(pendingTrashIds)
        .map((id) => itemById.get(id))
        .filter((i): i is MediaItem => Boolean(i) && !i!.isDeleted),
    [pendingTrashIds, itemById]
  );

  const detailItem = detailItemId ? itemById.get(detailItemId) ?? null : null;
  const backToDayAnchor = backToDayAnchorId ? itemById.get(backToDayAnchorId) ?? null : null;

  return (
    <div className="flex h-full w-full items-center justify-center bg-[#060608] sm:p-5">
      {/* Desktop Ambient Stage Wrapper -> Edge-to-Edge on Mobile */}
      <div className="relative flex h-full w-full max-w-[430px] sm:max-h-[880px] flex-col overflow-hidden bg-[#0A0A0D] sm:rounded-[44px] sm:border sm:border-white/[0.14] sm:shadow-[0_32px_100px_rgba(0,0,0,0.85)]">
        {/* Main Active Tab Surface */}
        <div className="relative flex-1 overflow-hidden">
          {activeTab === 'photos' && (
            <PhotoBlindBox
              deck={photoDeck}
              currentIndex={photoIndex}
              category={category}
              pendingTrashIds={pendingTrashIds}
              canUndo={undoStack.some((u) => u.kind === 'photo-mark')}
              sameDayCount={getSameDayItems(activePhoto).length}
              immersive={immersive}
              onToggleImmersive={() => setImmersive((v) => !v)}
              onChangeCategory={(cat) => {
                setCategory(cat);
                drawPhotoBatch(library, cat, settings.photoGroupSize);
              }}
              onOpenGroupSizeModal={() => setGroupSizeModalOpen(true)}
              onNextPhoto={() => setPhotoIndex((i) => Math.min(photoDeck.length, i + 1))}
              onPrevPhoto={() => setPhotoIndex((i) => Math.max(0, i - 1))}
              onSwipeUpTrash={handleSwipeUpTrashPhoto}
              onUndo={handleUndo}
              onToggleFavorite={handleToggleFavorite}
              onOpenDetails={(item) => setDetailItemId(item.id)}
              onOpenBackToThatDay={(item) => {
                setDetailItemId(null);
                setBackToDayAnchorId(item.id);
              }}
              onOpenBatchConfirm={() => setBatchConfirmOpen(true)}
              onDrawNewBatch={() => {
                drawPhotoBatch(library, category, settings.photoGroupSize);
                showToast('已为你重新洗牌抽取一组新盲盒');
              }}
              onShare={handleShare}
            />
          )}

          {activeTab === 'videos' && (
            <VideoFeed
              videos={videoDeck}
              currentIndex={videoIndex}
              canUndo={undoStack.some((u) => u.kind === 'video-delete')}
              onChangeIndex={setVideoIndex}
              onToggleFavorite={handleToggleFavorite}
              onDeleteVideo={handleDeleteVideoImmediate}
              onUndo={handleUndo}
              onOpenDetails={(item) => setDetailItemId(item.id)}
              onShare={handleShare}
            />
          )}

          {activeTab === 'stats' && (
            <StatsScreen
              stats={stats}
              libraryCount={library.filter((i) => !i.isDeleted).length}
              isLocalLibrary={isLocalLibrary}
              importing={importing}
              onImportLocalFiles={handleImportLocalFiles}
              onOpenGroupSizeModal={() => setGroupSizeModalOpen(true)}
              onResetAll={handleResetAll}
            />
          )}
        </div>

        {/* Floating 3-Tab Dark Glass Dock (exact quliu_03.jpg navigation bar) */}
        <div
          className={`pointer-events-none absolute inset-x-0 bottom-4 z-30 flex justify-center px-6 transition-all duration-300 ${
            immersive && activeTab === 'photos'
              ? 'translate-y-20 opacity-0'
              : 'translate-y-0 opacity-100'
          }`}
        >
          <nav
            aria-label="主导航"
            className="pointer-events-auto grid w-full max-w-[276px] grid-cols-3 rounded-full border border-white/[0.14] bg-[#18181F]/[0.82] p-1.5 shadow-[0_12px_36px_rgba(0,0,0,0.65)] backdrop-blur-2xl"
          >
            {[
              { id: 'photos' as const, label: '盲盒', icon: Layers },
              { id: 'videos' as const, label: '短视频', icon: Clapperboard },
              { id: 'stats' as const, label: '统计', icon: User },
            ].map((tab) => {
              const Icon = tab.icon;
              const active = activeTab === tab.id;
              return (
                <button
                  key={tab.id}
                  type="button"
                  onClick={() => {
                    setImmersive(false);
                    setActiveTab(tab.id);
                  }}
                  aria-label={tab.label}
                  className={`flex h-11 items-center justify-center rounded-full transition-all ${
                    active
                      ? 'bg-white/[0.14] text-[#6E7EFF] shadow-inner'
                      : 'text-white/55 hover:text-white/85'
                  }`}
                >
                  <Icon className="h-[20px] w-[20px]" />
                </button>
              );
            })}
          </nav>
        </div>

        {/* Modals & Sheets */}
        <GroupSizeModal
          open={groupSizeModalOpen}
          settings={settings}
          onSave={(photoGroupSize, videoGroupSize) => {
            setSettings((prev) => ({ ...prev, photoGroupSize, videoGroupSize }));
            drawPhotoBatch(library, category, photoGroupSize);
            drawVideoBatch(library, videoGroupSize);
            showToast(`已调整为：照片 ${photoGroupSize} 张/组 · 视频 ${videoGroupSize} 条/组`);
          }}
          onClose={() => setGroupSizeModalOpen(false)}
        />

        <PhotoDetailSheet
          item={detailItem}
          sameDayCount={getSameDayItems(detailItem).length}
          onClose={() => setDetailItemId(null)}
          onOpenBackToThatDay={(item) => {
            setDetailItemId(null);
            setBackToDayAnchorId(item.id);
          }}
        />

        <BackToThatDaySheet
          anchorItem={backToDayAnchor}
          dayItems={getSameDayItems(backToDayAnchor)}
          pendingTrashIds={pendingTrashIds}
          onToggleTrash={(item) => {
            setPendingTrashIds((prev) => {
              const next = new Set(prev);
              if (next.has(item.id)) next.delete(item.id);
              else next.add(item.id);
              return next;
            });
          }}
          onToggleFavorite={handleToggleFavorite}
          onSelectPhoto={(item) => {
            setBackToDayAnchorId(null);
            setDetailItemId(item.id);
          }}
          onClose={() => setBackToDayAnchorId(null)}
        />

        <BatchConfirmSheet
          open={batchConfirmOpen}
          items={pendingTrashItems}
          onRestoreItem={(id) => {
            setPendingTrashIds((prev) => {
              const next = new Set(prev);
              next.delete(id);
              return next;
            });
          }}
          onConfirmDelete={handleConfirmBatchDelete}
          onClose={() => setBatchConfirmOpen(false)}
        />

        {/* Floating Minimal Dark Toast */}
        {toast && (
          <div className="pointer-events-none absolute left-1/2 top-16 z-50 -translate-x-1/2 whitespace-nowrap rounded-full border border-white/15 bg-[#191922]/[0.92] px-4 py-2 text-[12px] font-medium text-white shadow-xl backdrop-blur-xl">
            {toast}
          </div>
        )}
      </div>

      {/* Desktop Keyboard Guide Rail (hidden on mobile screens) */}
      <aside className="hidden lg:flex ml-8 w-64 flex-col gap-5 text-white/75">
        <div>
          <div className="flex items-baseline gap-2.5">
            <h2 className="font-serif text-[28px] font-bold tracking-tight text-white">去留</h2>
            <span className="text-[12px] text-white/45 tabular-nums">v1.0.0</span>
          </div>
          <p className="mt-1 text-[13px] leading-relaxed text-white/55">
            随机回顾照片盲盒、刷自己的短视频、一键「回到那天」，用零压力的 Done List 完成相册断舍离。
          </p>
        </div>

        <div className="space-y-2.5 rounded-2xl border border-white/10 bg-white/[0.03] p-4 text-[12px]">
          <div className="font-semibold text-white/90 mb-1">手势与快捷键</div>
          <div className="flex justify-between">
            <span className="text-white/55">上滑 / ↑</span>
            <span>动态模糊删废片</span>
          </div>
          <div className="flex justify-between">
            <span className="text-white/55">左右滑 / ← →</span>
            <span>切换上/下一张</span>
          </div>
          <div className="flex justify-between">
            <span className="text-white/55">双击 / L</span>
            <span>红心珍藏心动</span>
          </div>
          <div className="flex justify-between">
            <span className="text-white/55">单击 / Space</span>
            <span>沉浸全宽模式</span>
          </div>
          <div className="flex justify-between">
            <span className="text-white/55">下滑 / I</span>
            <span>EXIF 详情与地图</span>
          </div>
          <div className="flex justify-between">
            <span className="text-white/55">点「那天」/ B</span>
            <span>回到那天全部回忆</span>
          </div>
        </div>

        <div className="flex flex-col gap-2.5">
          <a
            href="https://github.com/holynova/quliu-clone/releases/download/v1.0.0/Quliu-v1.0.0-release.apk"
            target="_blank"
            rel="noopener noreferrer"
            className="inline-flex items-center justify-center gap-2 rounded-full bg-[#5B6CF9] px-4 py-2.5 text-[13px] font-semibold text-white shadow-[0_8px_24px_rgba(91,108,249,0.35)] transition hover:brightness-110"
          >
            <Download className="h-4 w-4" />
            <span>下载 Android 客户端 (APK)</span>
          </a>
          <a
            href="https://github.com/holynova/quliu-clone"
            target="_blank"
            rel="noopener noreferrer"
            className="inline-flex items-center gap-2 px-1 text-[12px] text-white/60 transition hover:text-white"
          >
            <Github className="h-4 w-4" />
            <span>holynova/quliu-clone</span>
          </a>
        </div>
      </aside>
    </div>
  );
}

export default App;
