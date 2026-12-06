package com.quliu.app.ui

import android.app.Application
import android.content.IntentSender
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.quliu.app.data.db.QuliuDatabase
import com.quliu.app.data.model.BatchSettings
import com.quliu.app.data.model.DoneStats
import com.quliu.app.data.model.MainTab
import com.quliu.app.data.model.MediaItem
import com.quliu.app.data.model.MediaKind
import com.quliu.app.data.model.PhotoCategory
import com.quliu.app.data.repository.QuliuRepository
import com.quliu.app.util.OfflineCityGeocoder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UndoAction {
    data class PhotoMarked(val itemId: Long, val previousIndex: Int) : UndoAction
    data class DemoVideoDeleted(val item: MediaItem) : UndoAction
}

sealed interface ConfirmDialogState {
    data class DeleteSingleVideo(val video: MediaItem) : ConfirmDialogState
    data object ResetDemo : ConfirmDialogState
    data class RequestDirectDeletePermission(
        val pendingItems: List<MediaItem>,
        val isBatchPhoto: Boolean
    ) : ConfirmDialogState
}

data class QuliuUiState(
    val isLoading: Boolean = true,
    val hasMediaPermission: Boolean = false,
    val hasDirectDeletePermission: Boolean = false,
    val useDemoMode: Boolean = false,
    val activeTab: MainTab = MainTab.PHOTOS,
    val category: PhotoCategory = PhotoCategory.ALL,
    val immersive: Boolean = false,
    val settings: BatchSettings = BatchSettings(),
    val allItems: List<MediaItem> = emptyList(),
    val photoDeckIds: List<Long> = emptyList(),
    val photoIndex: Int = 0,
    val videoDeckIds: List<Long> = emptyList(),
    val videoIndex: Int = 0,
    val pendingTrashIds: Set<Long> = emptySet(),
    val undoStack: List<UndoAction> = emptyList(),
    val stats: DoneStats = DoneStats(),
    val detailItemId: Long? = null,
    val backToDayAnchorId: Long? = null,
    val groupSizeSheetOpen: Boolean = false,
    val batchConfirmSheetOpen: Boolean = false,
    val settingsSheetOpen: Boolean = false,
    val confirmDialog: ConfirmDialogState? = null,
    val pendingTrashSender: IntentSender? = null,
    val toastMessage: String? = null
) {
    val itemById: Map<Long, MediaItem>
        get() = allItems.associateBy { it.id }

    val photoDeck: List<MediaItem>
        get() {
            val map = itemById
            return photoDeckIds.mapNotNull { map[it] }
        }

    val videoDeck: List<MediaItem>
        get() {
            val map = itemById
            return videoDeckIds.mapNotNull { map[it] }
        }
}

class QuliuViewModel(application: Application) : AndroidViewModel(application) {
    private val db = QuliuDatabase.getInstance(application)
    private val repo = QuliuRepository(application, db.dao())

    private val _uiState = MutableStateFlow(QuliuUiState())
    val uiState: StateFlow<QuliuUiState> = _uiState.asStateFlow()

    private val viewedSessionIds = HashSet<Long>()
    private val enrichedSessionIds = HashSet<Long>()
    private var pendingSystemTrashItems: List<MediaItem> = emptyList()
    private var pendingAfterDirectPermItems: List<MediaItem> = emptyList()

    fun refreshDirectDeletePermission() {
        val granted = repo.hasDirectDeletePermission()
        _uiState.update { it.copy(hasDirectDeletePermission = granted) }
        if (granted && pendingAfterDirectPermItems.isNotEmpty()) {
            val items = pendingAfterDirectPermItems
            pendingAfterDirectPermItems = emptyList()
            executeDeletionNow(items, allowSystemFallback = true)
        }
    }

    fun onPermissionStatusChanged(granted: Boolean) {
        _uiState.update {
            it.copy(
                hasMediaPermission = granted,
                hasDirectDeletePermission = repo.hasDirectDeletePermission()
            )
        }
        if (granted && !_uiState.value.useDemoMode) {
            refreshLibrary(useDemo = false)
        } else if (!granted && _uiState.value.allItems.isEmpty()) {
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun enableDemoMode() {
        _uiState.update { it.copy(useDemoMode = true, settingsSheetOpen = false) }
        refreshLibrary(useDemo = true)
    }

    fun switchToDevicePhotos() {
        _uiState.update { it.copy(useDemoMode = false, settingsSheetOpen = false) }
        refreshLibrary(useDemo = false)
    }

    fun onLocationPermissionGranted() {
        synchronized(enrichedSessionIds) { enrichedSessionIds.clear() }
        val s = _uiState.value
        s.photoDeck.getOrNull(s.photoIndex)?.let { ensureEnriched(it) }
    }

    fun refreshLibrary(useDemo: Boolean = _uiState.value.useDemoMode) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val items = repo.loadLibrary(useDemo)
            val stats = repo.loadStats()
            val cur = _uiState.value
            val pDeck = buildRandomPhotoDeck(items, cur.category, cur.settings.photoGroupSize)
            val vDeck = buildRandomVideoDeck(items, cur.settings.videoGroupSize)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    allItems = items,
                    stats = stats,
                    photoDeckIds = pDeck,
                    photoIndex = 0,
                    videoDeckIds = vDeck,
                    videoIndex = 0,
                    pendingTrashIds = emptySet(),
                    undoStack = emptyList()
                )
            }
        }
    }

    private fun buildRandomPhotoDeck(
        source: List<MediaItem>,
        category: PhotoCategory,
        groupSize: Int
    ): List<Long> {
        val candidates = source.filter { item ->
            item.kind == MediaKind.PHOTO && (category == PhotoCategory.ALL || item.category == category)
        }.shuffled().toMutableList()

        // Ensure first demo card isn't an intentional blur sample for crisp first impression
        if (candidates.size > 1 && candidates[0].displayName.contains("BLUR", ignoreCase = true)) {
            val sharpIdx = candidates.indexOfFirst { !it.displayName.contains("BLUR", ignoreCase = true) }
            if (sharpIdx > 0) {
                val tmp = candidates[0]
                candidates[0] = candidates[sharpIdx]
                candidates[sharpIdx] = tmp
            }
        }
        return candidates.take(groupSize).map { it.id }
    }

    private fun buildRandomVideoDeck(source: List<MediaItem>, groupSize: Int): List<Long> {
        return source.filter { it.kind == MediaKind.VIDEO }.shuffled().take(groupSize).map { it.id }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(activeTab = tab, immersive = false) }
    }

    fun toggleImmersive() {
        _uiState.update { it.copy(immersive = !it.immersive) }
    }

    fun changeCategory(category: PhotoCategory) {
        val s = _uiState.value
        val nextDeck = buildRandomPhotoDeck(s.allItems, category, s.settings.photoGroupSize)
        _uiState.update {
            it.copy(
                category = category,
                photoDeckIds = nextDeck,
                photoIndex = 0
            )
        }
    }

    fun updateGroupSizes(photoSize: Int, videoSize: Int) {
        val s = _uiState.value
        val nextSettings = BatchSettings(photoSize, videoSize)
        val pDeck = buildRandomPhotoDeck(s.allItems, s.category, photoSize)
        val vDeck = buildRandomVideoDeck(s.allItems, videoSize)
        _uiState.update {
            it.copy(
                settings = nextSettings,
                photoDeckIds = pDeck,
                photoIndex = 0,
                videoDeckIds = vDeck,
                videoIndex = 0,
                groupSizeSheetOpen = false,
                toastMessage = "已调整：照片 $photoSize 张/组 · 视频 $videoSize 条/组"
            )
        }
    }

    fun drawNewPhotoBatch() {
        val s = _uiState.value
        val pDeck = buildRandomPhotoDeck(s.allItems, s.category, s.settings.photoGroupSize)
        _uiState.update {
            it.copy(
                photoDeckIds = pDeck,
                photoIndex = 0,
                toastMessage = "已为你重新洗牌抽取一组新盲盒"
            )
        }
    }

    fun nextPhoto() {
        _uiState.update { s ->
            val maxIdx = s.photoDeckIds.size // == size triggers end-of-batch review card
            s.copy(photoIndex = (s.photoIndex + 1).coerceAtMost(maxIdx))
        }
    }

    fun prevPhoto() {
        _uiState.update { s ->
            s.copy(photoIndex = (s.photoIndex - 1).coerceAtLeast(0))
        }
    }

    fun setVideoIndex(idx: Int) {
        _uiState.update { s ->
            val clamped = idx.coerceIn(0, (s.videoDeckIds.size - 1).coerceAtLeast(0))
            s.copy(videoIndex = clamped)
        }
    }

    fun onItemViewed(item: MediaItem) {
        ensureEnriched(item)
        if (!viewedSessionIds.add(item.id)) return
        viewModelScope.launch {
            val next = _uiState.value.stats.let { st ->
                when {
                    item.kind == MediaKind.VIDEO -> st.copy(videos = st.videos.copy(viewed = st.videos.viewed + 1))
                    item.category == PhotoCategory.SCREENSHOT -> st.copy(
                        screenshots = st.screenshots.copy(viewed = st.screenshots.viewed + 1)
                    )
                    else -> st.copy(photos = st.photos.copy(viewed = st.photos.viewed + 1))
                }
            }
            _uiState.update { it.copy(stats = next) }
            repo.saveStats(next)
        }
    }

    fun ensureEnriched(item: MediaItem) {
        synchronized(enrichedSessionIds) {
            if (!enrichedSessionIds.add(item.id)) return
        }
        viewModelScope.launch {
            val enriched = repo.enrichItemMetadata(item)
            _uiState.update { s ->
                s.copy(allItems = s.allItems.map { if (it.id == enriched.id) enriched else it })
            }
        }
    }

    fun markPhotoForBatchTrash(item: MediaItem) {
        _uiState.update { s ->
            s.copy(
                pendingTrashIds = s.pendingTrashIds + item.id,
                undoStack = s.undoStack + UndoAction.PhotoMarked(item.id, s.photoIndex),
                photoIndex = (s.photoIndex + 1).coerceAtMost(s.photoDeckIds.size),
                toastMessage = "已标记待删 · 本组结束后统一确认"
            )
        }
    }

    fun togglePendingTrashInDaySheet(item: MediaItem) {
        _uiState.update { s ->
            val next = if (s.pendingTrashIds.contains(item.id)) {
                s.pendingTrashIds - item.id
            } else {
                s.pendingTrashIds + item.id
            }
            s.copy(pendingTrashIds = next)
        }
    }

    fun restorePendingTrashItem(id: Long) {
        _uiState.update { s -> s.copy(pendingTrashIds = s.pendingTrashIds - id) }
    }

    fun undoLastAction() {
        val last = _uiState.value.undoStack.lastOrNull() ?: return
        _uiState.update { it.copy(undoStack = it.undoStack.dropLast(1)) }
        when (last) {
            is UndoAction.PhotoMarked -> {
                _uiState.update { s ->
                    s.copy(
                        pendingTrashIds = s.pendingTrashIds - last.itemId,
                        photoIndex = last.previousIndex.coerceIn(0, (s.photoDeckIds.size - 1).coerceAtLeast(0)),
                        toastMessage = "已撤回上一张照片"
                    )
                }
            }
            is UndoAction.DemoVideoDeleted -> {
                viewModelScope.launch {
                    repo.restoreDemoItem(last.item.id)
                    val st = _uiState.value.stats
                    val nextStats = st.copy(
                        videos = st.videos.copy(
                            deleted = (st.videos.deleted - 1).coerceAtLeast(0),
                            freedBytes = (st.videos.freedBytes - last.item.sizeBytes).coerceAtLeast(0L)
                        )
                    )
                    repo.saveStats(nextStats)
                    val refreshed = repo.loadLibrary(useDemo = true)
                    _uiState.update { s ->
                        val nextVids = listOf(last.item.id) + s.videoDeckIds.filterNot { it == last.item.id }
                        s.copy(
                            allItems = refreshed,
                            videoDeckIds = nextVids,
                            videoIndex = 0,
                            stats = nextStats,
                            toastMessage = "已恢复上一条视频"
                        )
                    }
                }
            }
        }
    }

    fun toggleFavorite(item: MediaItem) {
        viewModelScope.launch {
            val nextFav = repo.toggleFavorite(item)
            _uiState.update { s ->
                s.copy(
                    allItems = s.allItems.map { if (it.id == item.id) it.copy(isFavorite = nextFav) else it },
                    toastMessage = if (nextFav) "已珍藏心动瞬间" else "已取消收藏"
                )
            }
        }
    }

    fun requestDeleteSingleVideo(video: MediaItem) {
        _uiState.update { it.copy(confirmDialog = ConfirmDialogState.DeleteSingleVideo(video)) }
    }

    fun requestResetDemo() {
        _uiState.update { it.copy(confirmDialog = ConfirmDialogState.ResetDemo) }
    }

    fun dismissConfirmDialog() {
        pendingAfterDirectPermItems = emptyList()
        _uiState.update { it.copy(confirmDialog = null) }
    }

    fun markPendingForDirectDeleteGrant(items: List<MediaItem>) {
        pendingAfterDirectPermItems = items
        _uiState.update { it.copy(confirmDialog = null) }
    }

    fun confirmSingleVideoDelete(video: MediaItem) {
        _uiState.update { it.copy(confirmDialog = null) }
        if (video.isDemo || repo.hasDirectDeletePermission()) {
            executeDeletionNow(listOf(video), allowSystemFallback = true)
        } else {
            _uiState.update {
                it.copy(confirmDialog = ConfirmDialogState.RequestDirectDeletePermission(listOf(video), isBatchPhoto = false))
            }
        }
    }

    fun commitPendingBatchTrash() {
        val map = _uiState.value.itemById
        val items = _uiState.value.pendingTrashIds.mapNotNull { map[it] }
        if (items.isEmpty()) {
            _uiState.update { it.copy(batchConfirmSheetOpen = false) }
            return
        }
        val hasReal = items.any { !it.isDemo }
        if (!hasReal || repo.hasDirectDeletePermission()) {
            _uiState.update { it.copy(batchConfirmSheetOpen = false) }
            executeDeletionNow(items, allowSystemFallback = true)
        } else {
            _uiState.update {
                it.copy(
                    batchConfirmSheetOpen = false,
                    confirmDialog = ConfirmDialogState.RequestDirectDeletePermission(items, isBatchPhoto = true)
                )
            }
        }
    }

    fun fallbackSystemTrashForPending(items: List<MediaItem>) {
        _uiState.update { it.copy(confirmDialog = null) }
        val sender = repo.createSystemTrashIntentSender(items)
        if (sender != null) {
            pendingSystemTrashItems = items
            _uiState.update { it.copy(pendingTrashSender = sender) }
        } else {
            executeDeletionNow(items, allowSystemFallback = false)
        }
    }

    private fun executeDeletionNow(items: List<MediaItem>, allowSystemFallback: Boolean) {
        viewModelScope.launch {
            val succeeded = repo.executeDirectTrashOrDemo(items)
            val succeededIds = succeeded.map { it.id }.toSet()
            val remainingReal = items.filterNot { succeededIds.contains(it.id) || it.isDemo }
            if (succeeded.isNotEmpty()) {
                val addDemoUndo = succeeded.size == 1 && succeeded.first().isDemo && succeeded.first().kind == MediaKind.VIDEO
                finalizeDeletion(succeeded, addDemoVideoUndo = addDemoUndo)
            }
            if (remainingReal.isNotEmpty()) {
                if (allowSystemFallback) {
                    val sender = repo.createSystemTrashIntentSender(remainingReal)
                    if (sender != null) {
                        pendingSystemTrashItems = remainingReal
                        _uiState.update { it.copy(pendingTrashSender = sender) }
                        return@launch
                    }
                }
                _uiState.update { it.copy(toastMessage = "部分文件未获得系统修改权限，请开启所有文件管理权限") }
            }
        }
    }

    fun onSystemTrashResult(approved: Boolean) {
        val items = pendingSystemTrashItems
        pendingSystemTrashItems = emptyList()
        _uiState.update { it.copy(pendingTrashSender = null) }
        if (approved && items.isNotEmpty()) {
            viewModelScope.launch {
                finalizeDeletion(items, addDemoVideoUndo = false)
            }
        } else if (!approved) {
            _uiState.update { it.copy(toastMessage = "已取消删除，所有回忆均已保留") }
        }
    }

    private suspend fun finalizeDeletion(deletedItems: List<MediaItem>, addDemoVideoUndo: Boolean) {
        val deletedIds = deletedItems.map { it.id }.toSet()
        var pDel = 0; var pBytes = 0L
        var sDel = 0; var sBytes = 0L
        var vDel = 0; var vBytes = 0L
        for (item in deletedItems) {
            when {
                item.kind == MediaKind.VIDEO -> { vDel++; vBytes += item.sizeBytes }
                item.category == PhotoCategory.SCREENSHOT -> { sDel++; sBytes += item.sizeBytes }
                else -> { pDel++; pBytes += item.sizeBytes }
            }
        }
        val curStats = _uiState.value.stats
        val nextStats = DoneStats(
            photos = curStats.photos.copy(deleted = curStats.photos.deleted + pDel, freedBytes = curStats.photos.freedBytes + pBytes),
            screenshots = curStats.screenshots.copy(deleted = curStats.screenshots.deleted + sDel, freedBytes = curStats.screenshots.freedBytes + sBytes),
            videos = curStats.videos.copy(deleted = curStats.videos.deleted + vDel, freedBytes = curStats.videos.freedBytes + vBytes)
        )
        repo.saveStats(nextStats)
        val refreshed = repo.loadLibrary(_uiState.value.useDemoMode)
        val totalFreed = pBytes + sBytes + vBytes

        _uiState.update { s ->
            val nextPhotoIds = s.photoDeckIds.filterNot { deletedIds.contains(it) }
            val nextVideoIds = s.videoDeckIds.filterNot { deletedIds.contains(it) }
            val nextUndo = if (addDemoVideoUndo && deletedItems.size == 1) {
                s.undoStack + UndoAction.DemoVideoDeleted(deletedItems.first())
            } else emptyList()
            s.copy(
                allItems = refreshed,
                photoDeckIds = nextPhotoIds,
                photoIndex = s.photoIndex.coerceIn(0, nextPhotoIds.size),
                videoDeckIds = nextVideoIds,
                videoIndex = s.videoIndex.coerceIn(0, (nextVideoIds.size - 1).coerceAtLeast(0)),
                pendingTrashIds = s.pendingTrashIds - deletedIds,
                undoStack = nextUndo,
                stats = nextStats,
                batchConfirmSheetOpen = false,
                toastMessage = "已清理 ${deletedItems.size} 项 · 腾出 ${OfflineCityGeocoder.formatBytes(totalFreed)}"
            )
        }
    }

    fun getSameDayItems(anchor: MediaItem?): List<MediaItem> {
        if (anchor == null) return emptyList()
        val key = OfflineCityGeocoder.formatDayKey(anchor.takenAtMillis)
        return _uiState.value.allItems
            .filter { OfflineCityGeocoder.formatDayKey(it.takenAtMillis) == key }
            .sortedBy { it.takenAtMillis }
    }

    fun openDetail(id: Long?) {
        _uiState.update { it.copy(detailItemId = id) }
        if (id != null) {
            _uiState.value.itemById[id]?.let { ensureEnriched(it) }
        }
    }

    fun openBackToThatDay(id: Long?) {
        _uiState.update { it.copy(detailItemId = null, backToDayAnchorId = id) }
    }

    fun setGroupSizeSheetOpen(open: Boolean) {
        _uiState.update { it.copy(groupSizeSheetOpen = open) }
    }

    fun setBatchConfirmSheetOpen(open: Boolean) {
        _uiState.update { it.copy(batchConfirmSheetOpen = open) }
    }

    fun setSettingsSheetOpen(open: Boolean) {
        _uiState.update { it.copy(settingsSheetOpen = open) }
    }

    fun resetDemoAndStats() {
        viewModelScope.launch {
            repo.resetAllDemoAndStats()
            viewedSessionIds.clear()
            refreshLibrary(useDemo = true)
            _uiState.update {
                it.copy(
                    confirmDialog = null,
                    settingsSheetOpen = false,
                    toastMessage = "演示相册与统计已重置"
                )
            }
        }
    }

    fun showToast(msg: String) {
        _uiState.update { it.copy(toastMessage = msg) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}
