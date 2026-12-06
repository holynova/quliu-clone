package com.quliu.app.ui.screens

import android.net.Uri
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.quliu.app.data.model.MediaItem
import com.quliu.app.ui.theme.LingerColors
import com.quliu.app.util.OfflineCityGeocoder
import kotlinx.coroutines.delay

/**
 * Tab 2: "刷自己的短视频" (exact quliu_03.jpg full-screen vertical video feed)
 * Uses AndroidX Media3 ExoPlayer for real MP4 / MOV playback with right-side floating 4-button rail.
 */
@OptIn(UnstableApi::class)
@Composable
fun VideoFeedScreen(
    videos: List<MediaItem>,
    currentIndex: Int,
    canUndo: Boolean,
    onIndexChanged: (Int) -> Unit,
    onItemVisible: (MediaItem) -> Unit,
    onToggleFavorite: (MediaItem) -> Unit,
    onDeleteVideo: (MediaItem) -> Unit,
    onUndo: () -> Unit,
    onOpenDetails: (MediaItem) -> Unit,
    onShare: (MediaItem) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    if (videos.isEmpty()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(LingerColors.Background)
                .padding(32.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.Videocam, null, tint = LingerColors.TextMuted, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(14.dp))
                Text("暂无可刷的短视频", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("拍下生活片段，或切换到演示相册体验刷短视频", color = LingerColors.TextSecondary, fontSize = 13.sp)
            }
        }
        return
    }

    val pagerState = rememberPagerState(
        initialPage = currentIndex.coerceIn(0, videos.lastIndex),
        pageCount = { videos.size }
    )
    var muted by remember { mutableStateOf(false) }

    LaunchedEffect(pagerState.currentPage, videos.size) {
        val safe = pagerState.currentPage.coerceIn(0, videos.lastIndex)
        onIndexChanged(safe)
        videos.getOrNull(safe)?.let(onItemVisible)
    }

    // Shared ExoPlayer instance bound cleanly to active page
    var firstFrameRendered by remember { mutableStateOf(false) }
    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE
            playWhenReady = true
            addListener(object : Player.Listener {
                override fun onRenderedFirstFrame() {
                    firstFrameRendered = true
                }
            })
        }
    }

    var isPaused by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }

    val activeVideo = videos.getOrNull(pagerState.currentPage.coerceIn(0, videos.lastIndex))

    LaunchedEffect(activeVideo?.contentUri) {
        val uriStr = activeVideo?.contentUri ?: return@LaunchedEffect
        firstFrameRendered = false
        isPaused = false
        progress = 0f
        exoPlayer.setMediaItem(androidx.media3.common.MediaItem.fromUri(Uri.parse(uriStr)))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    LaunchedEffect(muted) {
        exoPlayer.volume = if (muted) 0f else 1f
    }

    LaunchedEffect(exoPlayer, activeVideo?.id) {
        while (true) {
            val dur = exoPlayer.duration
            if (dur > 0L) {
                progress = (exoPlayer.currentPosition.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
            }
            delay(120)
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        VerticalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val video = videos[page]
            val isCurrent = page == pagerState.currentPage

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable {
                        if (isCurrent) {
                            if (exoPlayer.isPlaying) {
                                exoPlayer.pause()
                                isPaused = true
                            } else {
                                exoPlayer.play()
                                isPaused = false
                            }
                        }
                    }
            ) {
                // Live Media3 Video Surface on active page
                if (isCurrent) {
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                useController = false
                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                player = exoPlayer
                            }
                        },
                        update = { view ->
                            if (view.player !== exoPlayer) view.player = exoPlayer
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Poster thumbnail covers SurfaceView until first decoded video frame renders (eliminates black flash)
                if (!isCurrent || !firstFrameRendered) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(video.posterUri ?: video.contentUri)
                            .size(1080)
                            .crossfade(false)
                            .build(),
                        contentDescription = video.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Bottom Gradient Scrim
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(230.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xD9000000))
                            )
                        )
                )

                if (isCurrent && isPaused) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f))
                    ) {
                        Icon(Icons.Rounded.PlayArrow, "播放", tint = Color.White, modifier = Modifier.size(34.dp))
                    }
                }
            }
        }

        if (activeVideo != null) {
            // Top Overlay: Counter & Sound Toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.48f))
                        .padding(horizontal = 13.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "短视频 · ${pagerState.currentPage + 1}/${videos.size} · ${OfflineCityGeocoder.formatBytes(activeVideo.sizeBytes)}",
                        color = Color.White.copy(alpha = 0.94f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.48f))
                        .clickable { muted = !muted }
                ) {
                    Icon(
                        imageVector = if (muted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = if (muted) "取消静音" else "静音",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Right-Side Floating 4-Button Dark-Glass Rail (exact quliu_03.jpg!)
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 16.dp, bottom = 128.dp)
            ) {
                VideoRailButton(
                    icon = if (activeVideo.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    tint = if (activeVideo.isFavorite) LingerColors.CoralRed else Color.White,
                    desc = "收藏视频",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleFavorite(activeVideo)
                    }
                )
                VideoRailButton(
                    icon = Icons.Rounded.Share,
                    tint = Color.White,
                    desc = "分享视频",
                    onClick = { onShare(activeVideo) }
                )
                VideoRailButton(
                    icon = Icons.Rounded.DeleteOutline,
                    tint = Color.White,
                    desc = "删除视频",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDeleteVideo(activeVideo)
                    }
                )
                VideoRailButton(
                    icon = Icons.Rounded.Replay,
                    tint = if (canUndo) Color.White else Color.White.copy(alpha = 0.35f),
                    desc = "撤销删除",
                    enabled = canUndo,
                    onClick = onUndo
                )
            }

            // Bottom-Left Relative Time + Location + Playback Progress Bar (safe clearance from right rail)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, bottom = 92.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(end = 72.dp)
                        .clickable { onOpenDetails(activeVideo) }
                ) {
                    Text(
                        text = OfflineCityGeocoder.formatRelativeTimeZh(activeVideo.takenAtMillis),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 3.dp)
                    ) {
                        Text(
                            text = activeVideo.provinceCity ?: activeVideo.displayName,
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "视频详情",
                            tint = Color.White.copy(alpha = 0.75f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.28f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                    }
                    Icon(
                        imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.75f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoRailButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    desc: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = if (enabled) 0.56f else 0.34f))
            .border(1.dp, Color.White.copy(alpha = if (enabled) 0.14f else 0.08f), CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Icon(imageVector = icon, contentDescription = desc, tint = tint, modifier = Modifier.size(22.dp))
    }
}
