package com.quliu.app

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.quliu.app.data.model.MainTab
import com.quliu.app.data.model.MediaItem
import com.quliu.app.data.model.MediaKind
import com.quliu.app.data.model.PhotoCategory
import com.quliu.app.ui.ConfirmDialogState
import com.quliu.app.ui.QuliuViewModel
import com.quliu.app.ui.UndoAction
import com.quliu.app.ui.components.BackToThatDaySheet
import com.quliu.app.ui.components.BatchConfirmSheet
import com.quliu.app.ui.components.GroupSizeSheet
import com.quliu.app.ui.components.PhotoDetailSheet
import com.quliu.app.ui.components.QuliuConfirmDialog
import com.quliu.app.ui.components.SettingsSheet
import com.quliu.app.ui.screens.PhotoBlindBoxScreen
import com.quliu.app.ui.screens.StatsScreen
import com.quliu.app.ui.screens.VideoFeedScreen
import com.quliu.app.ui.theme.LingerColors
import com.quliu.app.ui.theme.QuliuTheme
import com.quliu.app.util.OfflineCityGeocoder
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: QuliuViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            QuliuTheme {
                QuliuRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun QuliuRoot(viewModel: QuliuViewModel) {
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDirectDeletePermission()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val requiredPermissions = remember {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
                Manifest.permission.ACCESS_MEDIA_LOCATION
            )
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.ACCESS_MEDIA_LOCATION
            )
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.ACCESS_MEDIA_LOCATION
            )
            else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    fun hasPhotoPermission(): Boolean = requiredPermissions.any { p ->
        p != Manifest.permission.ACCESS_MEDIA_LOCATION &&
            ContextCompat.checkSelfPermission(context, p) == PackageManager.PERMISSION_GRANTED
    }

    fun hasLocationPermission(): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_MEDIA_LOCATION) == PackageManager.PERMISSION_GRANTED

    var locationGranted by remember { mutableStateOf(hasLocationPermission()) }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        locationGranted = granted || hasLocationPermission()
        if (locationGranted) viewModel.onLocationPermissionGranted()
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        locationGranted = hasLocationPermission()
        viewModel.onPermissionStatusChanged(hasPhotoPermission())
        if (locationGranted) viewModel.onLocationPermissionGranted()
    }

    val trashLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { res ->
        viewModel.onSystemTrashResult(res.resultCode == Activity.RESULT_OK)
    }

    LaunchedEffect(Unit) {
        val granted = hasPhotoPermission()
        locationGranted = hasLocationPermission()
        viewModel.onPermissionStatusChanged(granted)
        if (granted && !locationGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            locationLauncher.launch(Manifest.permission.ACCESS_MEDIA_LOCATION)
        }
    }

    LaunchedEffect(state.pendingTrashSender) {
        state.pendingTrashSender?.let { sender ->
            trashLauncher.launch(IntentSenderRequest.Builder(sender).build())
        }
    }

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { msg ->
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(msg)
            }
            viewModel.clearToast()
        }
    }

    // Sync Android system bars with Immersive Mode
    LaunchedEffect(state.immersive) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (state.immersive) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    BackHandler(
        enabled = state.backToDayAnchorId != null ||
            state.detailItemId != null ||
            state.immersive ||
            state.activeTab != MainTab.PHOTOS
    ) {
        when {
            state.backToDayAnchorId != null -> viewModel.openBackToThatDay(null)
            state.detailItemId != null -> viewModel.openDetail(null)
            state.immersive -> viewModel.toggleImmersive()
            else -> viewModel.selectTab(MainTab.PHOTOS)
        }
    }

    fun shareMedia(item: MediaItem) {
        if (item.isDemo) {
            viewModel.showToast("已准备分享「${item.displayName}」")
            return
        }
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = if (item.kind == MediaKind.VIDEO) "video/*" else "image/*"
                putExtra(Intent.EXTRA_STREAM, Uri.parse(item.contentUri))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "分享回忆"))
        }.onFailure {
            viewModel.showToast("无法调起系统分享")
        }
    }

    val showOnboarding = !state.hasMediaPermission && !state.useDemoMode && !state.isLoading

    Box(modifier = Modifier.fillMaxSize().background(LingerColors.Background)) {
        when {
            state.isLoading -> {
                CircularProgressIndicator(
                    color = LingerColors.Indigo,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            showOnboarding -> {
                QuliuOnboardingScreen(
                    onRequestPermission = { permLauncher.launch(requiredPermissions) },
                    onStartDemo = { viewModel.enableDemoMode() }
                )
            }

            else -> {
                val photoDeck = state.photoDeck
                val videoDeck = state.videoDeck
                val activePhoto = photoDeck.getOrNull(state.photoIndex)

                when (state.activeTab) {
                    MainTab.PHOTOS -> PhotoBlindBoxScreen(
                        deck = photoDeck,
                        currentIndex = state.photoIndex,
                        category = state.category,
                        pendingTrashCount = state.pendingTrashIds.size,
                        canUndo = state.undoStack.any { it is UndoAction.PhotoMarked },
                        sameDayCount = viewModel.getSameDayItems(activePhoto).size,
                        immersive = state.immersive,
                        showGestureHintOnce = state.showGestureHintOnce,
                        onDismissGestureHint = { viewModel.dismissGestureHintForever() },
                        onItemVisible = { viewModel.onItemViewed(it) },
                        onToggleImmersive = { viewModel.toggleImmersive() },
                        onChangeCategory = { viewModel.changeCategory(it) },
                        onOpenGroupSize = { viewModel.setGroupSizeSheetOpen(true) },
                        onNextPhoto = { viewModel.nextPhoto() },
                        onPrevPhoto = { viewModel.prevPhoto() },
                        onSwipeUpTrash = { viewModel.markPhotoForBatchTrash(it) },
                        onUndo = { viewModel.undoLastAction() },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onOpenDetails = { viewModel.openDetail(it.id) },
                        onOpenBackToThatDay = { viewModel.openBackToThatDay(it.id) },
                        onOpenBatchConfirm = { viewModel.setBatchConfirmSheetOpen(true) },
                        onDrawNewBatch = { viewModel.drawNewPhotoBatch() },
                        onShare = { shareMedia(it) }
                    )

                    MainTab.VIDEOS -> VideoFeedScreen(
                        videos = videoDeck,
                        currentIndex = state.videoIndex,
                        canUndo = state.undoStack.any { it is UndoAction.DemoVideoDeleted },
                        onIndexChanged = { viewModel.setVideoIndex(it) },
                        onItemVisible = { viewModel.onItemViewed(it) },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onDeleteVideo = { viewModel.requestDeleteSingleVideo(it) },
                        onUndo = { viewModel.undoLastAction() },
                        onOpenDetails = { viewModel.openDetail(it.id) },
                        onShare = { shareMedia(it) }
                    )

                    MainTab.STATS -> {
                        val libPhotos = remember(state.allItems) {
                            state.allItems.count { it.kind == MediaKind.PHOTO && it.category != PhotoCategory.SCREENSHOT }
                        }
                        val libScreenshots = remember(state.allItems) {
                            state.allItems.count { it.kind == MediaKind.PHOTO && it.category == PhotoCategory.SCREENSHOT }
                        }
                        val libVideos = remember(state.allItems) {
                            state.allItems.count { it.kind == MediaKind.VIDEO }
                        }
                        StatsScreen(
                            stats = state.stats,
                            totalLibraryCount = state.allItems.size,
                            useDemoMode = state.useDemoMode,
                            libraryPhotoCount = libPhotos,
                            libraryScreenshotCount = libScreenshots,
                            libraryVideoCount = libVideos,
                            onSwitchLibrary = {
                                if (state.useDemoMode) {
                                    if (hasPhotoPermission()) viewModel.switchToDevicePhotos()
                                    else permLauncher.launch(requiredPermissions)
                                } else {
                                    viewModel.enableDemoMode()
                                }
                            },
                            onOpenSettings = { viewModel.setSettingsSheetOpen(true) }
                        )
                    }
                }

                // Floating 3-Tab Dark-Glass Dock (exact quliu_03.jpg)
                AnimatedVisibility(
                    visible = !(state.immersive && state.activeTab == MainTab.PHOTOS),
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut() + slideOutVertically { it / 2 },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 14.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .width(264.dp)
                            .clip(CircleShape)
                            .background(Color(0xD6181820))
                            .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                            .padding(5.dp)
                    ) {
                        DockTabButton(
                            icon = Icons.Rounded.Layers,
                            desc = "照片盲盒",
                            active = state.activeTab == MainTab.PHOTOS,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.selectTab(MainTab.PHOTOS) }
                        )
                        DockTabButton(
                            icon = Icons.Rounded.SmartDisplay,
                            desc = "短视频",
                            active = state.activeTab == MainTab.VIDEOS,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.selectTab(MainTab.VIDEOS) }
                        )
                        DockTabButton(
                            icon = Icons.Rounded.Person,
                            desc = "使用统计",
                            active = state.activeTab == MainTab.STATS,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.selectTab(MainTab.STATS) }
                        )
                    }
                }
            }
        }

        // Overlays & Sheets
        state.detailItemId?.let { id ->
            state.itemById[id]?.let { item ->
                PhotoDetailSheet(
                    item = item,
                    sameDayCount = viewModel.getSameDayItems(item).size,
                    onOpenBackToThatDay = { viewModel.openBackToThatDay(it.id) },
                    onDismiss = { viewModel.openDetail(null) }
                )
            }
        }

        state.backToDayAnchorId?.let { id ->
            state.itemById[id]?.let { anchor ->
                BackToThatDaySheet(
                    anchor = anchor,
                    dayItems = viewModel.getSameDayItems(anchor),
                    pendingTrashIds = state.pendingTrashIds,
                    onToggleTrash = { viewModel.togglePendingTrashInDaySheet(it) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onSelectPhoto = {
                        viewModel.openBackToThatDay(null)
                        viewModel.openDetail(it.id)
                    },
                    onClose = { viewModel.openBackToThatDay(null) }
                )
            }
        }

        if (state.groupSizeSheetOpen) {
            GroupSizeSheet(
                settings = state.settings,
                onSave = { p, v -> viewModel.updateGroupSizes(p, v) },
                onDismiss = { viewModel.setGroupSizeSheetOpen(false) }
            )
        }

        if (state.batchConfirmSheetOpen) {
            val map = state.itemById
            val pending = state.pendingTrashIds.mapNotNull { map[it] }
            BatchConfirmSheet(
                items = pending,
                onRestore = { viewModel.restorePendingTrashItem(it) },
                onConfirmDelete = { viewModel.commitPendingBatchTrash() },
                onDismiss = { viewModel.setBatchConfirmSheetOpen(false) }
            )
        }

        if (state.settingsSheetOpen) {
            SettingsSheet(
                useDemoMode = state.useDemoMode,
                hasLocationPermission = locationGranted,
                hasDirectDeletePermission = state.hasDirectDeletePermission,
                onOpenGroupSize = {
                    viewModel.setSettingsSheetOpen(false)
                    viewModel.setGroupSizeSheetOpen(true)
                },
                onRequestLocationPermission = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        locationLauncher.launch(Manifest.permission.ACCESS_MEDIA_LOCATION)
                    }
                },
                onRequestDirectDeletePermission = {
                    viewModel.setSettingsSheetOpen(false)
                    openAllFilesAccessSettings(context)
                },
                onSwitchLibrary = {
                    if (state.useDemoMode) {
                        if (hasPhotoPermission()) viewModel.switchToDevicePhotos()
                        else permLauncher.launch(requiredPermissions)
                    } else {
                        viewModel.enableDemoMode()
                    }
                },
                onResetDemo = { viewModel.requestResetDemo() },
                onDismiss = { viewModel.setSettingsSheetOpen(false) }
            )
        }

        // Custom In-App Secondary Confirmation Dialogs
        state.confirmDialog?.let { dlg ->
            when (dlg) {
                is ConfirmDialogState.DeleteSingleVideo -> {
                    QuliuConfirmDialog(
                        icon = Icons.Rounded.DeleteOutline,
                        iconTint = LingerColors.CoralRed,
                        title = "确认删除这条短视频？",
                        message = "${dlg.video.displayName} · ${OfflineCityGeocoder.formatBytes(dlg.video.sizeBytes)}",
                        confirmText = "确认删除",
                        confirmColor = LingerColors.CoralRed,
                        onConfirm = { viewModel.confirmSingleVideoDelete(dlg.video) },
                        onDismiss = { viewModel.dismissConfirmDialog() }
                    )
                }

                ConfirmDialogState.ResetDemo -> {
                    QuliuConfirmDialog(
                        icon = Icons.Rounded.Refresh,
                        iconTint = LingerColors.CoralRed,
                        title = "重置演示相册与统计？",
                        message = "将恢复所有演示照片、短视频，并清空当前 Done List 记录。",
                        confirmText = "确认重置",
                        confirmColor = LingerColors.CoralRed,
                        onConfirm = { viewModel.resetDemoAndStats() },
                        onDismiss = { viewModel.dismissConfirmDialog() }
                    )
                }

                is ConfirmDialogState.RequestDirectDeletePermission -> {
                    val count = dlg.pendingItems.size
                    val bytes = OfflineCityGeocoder.formatBytes(dlg.pendingItems.sumOf { it.sizeBytes })
                    QuliuConfirmDialog(
                        icon = Icons.Rounded.FolderOpen,
                        iconTint = LingerColors.IndigoBright,
                        title = "开启免系统弹窗直接清理",
                        message = "开启「允许管理所有文件」后，删除这 $count 项（$bytes）及后续清理将全程使用去留确认框，不再弹出系统白色弹窗。",
                        confirmText = "去开启权限",
                        confirmColor = LingerColors.Indigo,
                        secondaryActionText = "仅本次使用系统确认删除",
                        onSecondaryAction = { viewModel.fallbackSystemTrashForPending(dlg.pendingItems) },
                        onConfirm = {
                            viewModel.markPendingForDirectDeleteGrant(dlg.pendingItems)
                            openAllFilesAccessSettings(context)
                        },
                        onDismiss = { viewModel.dismissConfirmDialog() }
                    )
                }
            }
        }

        // Minimal Dark Toast / Snackbar positioned cleanly below top bar controls
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp, start = 24.dp, end = 24.dp)
                .wrapContentWidth()
        ) { data ->
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xEE181822))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = data.visuals.message,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

private fun openAllFilesAccessSettings(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
    val pkgIntent = Intent(
        Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
        Uri.parse("package:${context.packageName}")
    )
    runCatching {
        context.startActivity(pkgIntent)
    }.onFailure {
        runCatching {
            context.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
        }
    }
}

@Composable
private fun DockTabButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(48.dp)
            .clip(CircleShape)
            .background(if (active) Color.White.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(onClick = onClick)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = if (active) LingerColors.IndigoBright else Color.White.copy(alpha = 0.58f),
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun QuliuOnboardingScreen(
    onRequestPermission: () -> Unit,
    onStartDemo: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A2044), LingerColors.Background)
                )
            )
            .padding(horizontal = 32.dp)
    ) {
        Text(
            text = "去留",
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "随机回顾照片盲盒 · 轻松完成相册整理\n纯本地离线运行 · 零网络权限",
            color = LingerColors.TextSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
        Spacer(Modifier.height(36.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(CircleShape)
                .background(LingerColors.Indigo)
                .clickable(onClick = onRequestPermission)
        ) {
            Icon(Icons.Rounded.PhotoLibrary, null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("授权读取系统相册", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(14.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
                .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                .clickable(onClick = onStartDemo)
        ) {
            Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text("体验演示相册", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        }
    }
}
