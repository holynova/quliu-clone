package com.quliu.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesomeMotion
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GifBox
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhotoCameraFront
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import coil.imageLoader
import coil.request.ImageRequest
import coil.size.Precision
import com.quliu.app.data.model.MediaItem
import com.quliu.app.data.model.PhotoCategory
import com.quliu.app.ui.theme.LingerColors
import com.quliu.app.util.OfflineCityGeocoder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

private fun categoryIcon(cat: PhotoCategory): ImageVector = when (cat) {
    PhotoCategory.ALL -> Icons.Rounded.Image
    PhotoCategory.SCREENSHOT -> Icons.Rounded.Screenshot
    PhotoCategory.SELFIE -> Icons.Rounded.PhotoCameraFront
    PhotoCategory.LIVE -> Icons.Rounded.AutoAwesomeMotion
    PhotoCategory.GIF -> Icons.Rounded.GifBox
}

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float {
    val t = fraction.coerceIn(0f, 1f)
    return start + (stop - start) * t
}

private val IconTextShadow = Shadow(
    color = Color.Black.copy(alpha = 0.72f),
    offset = Offset(0f, 2f),
    blurRadius = 6f
)

@Composable
private fun ShadowedIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Box(contentAlignment = Alignment.Center) {
        Icon(
            imageVector = imageVector,
            contentDescription = null,
            tint = Color.Black.copy(alpha = 0.45f),
            modifier = modifier.offset(y = 1.dp)
        )
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier
        )
    }
}

@Composable
fun PhotoBlindBoxScreen(
    deck: List<MediaItem>,
    currentIndex: Int,
    category: PhotoCategory,
    pendingTrashCount: Int,
    canUndo: Boolean,
    sameDayCount: Int,
    immersive: Boolean,
    showGestureHintOnce: Boolean,
    onDismissGestureHint: () -> Unit,
    onItemVisible: (MediaItem) -> Unit,
    onToggleImmersive: () -> Unit,
    onChangeCategory: (PhotoCategory) -> Unit,
    onOpenGroupSize: () -> Unit,
    onNextPhoto: () -> Unit,
    onPrevPhoto: () -> Unit,
    onSwipeUpTrash: (MediaItem) -> Unit,
    onUndo: () -> Unit,
    onToggleFavorite: (MediaItem) -> Unit,
    onOpenDetails: (MediaItem) -> Unit,
    onOpenBackToThatDay: (MediaItem) -> Unit,
    onOpenBatchConfirm: () -> Unit,
    onDrawNewBatch: () -> Unit,
    onShare: (MediaItem) -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val imageLoader = remember(context) { context.imageLoader }

    val isBatchFinished = deck.isNotEmpty() && currentIndex >= deck.size
    val activeItem = if (!isBatchFinished) deck.getOrNull(currentIndex) else null
    val prevItem = if (currentIndex > 0) deck.getOrNull(currentIndex - 1) else null
    val nextItem = if (!isBatchFinished) deck.getOrNull(currentIndex + 1) else null

    LaunchedEffect(activeItem?.id) {
        if (activeItem != null) onItemVisible(activeItem)
    }

    LaunchedEffect(showGestureHintOnce) {
        if (showGestureHintOnce) {
            delay(3500)
            onDismissGestureHint()
        }
    }

    // Prefetch adjacent photos at exact hero resolution & memoryCacheKey for zero-flicker switching
    LaunchedEffect(currentIndex, deck) {
        if (deck.isEmpty()) return@LaunchedEffect
        val start = (currentIndex - 2).coerceAtLeast(0)
        val end = (currentIndex + 3).coerceAtMost(deck.lastIndex)
        for (idx in start..end) {
            val item = deck.getOrNull(idx) ?: continue
            imageLoader.enqueue(
                ImageRequest.Builder(context)
                    .data(item.contentUri)
                    .size(1080)
                    .precision(Precision.INEXACT)
                    .memoryCacheKey("hero_${item.id}")
                    .build()
            )
        }
    }

    val targetAmbient = Color(activeItem?.ambientColorArgb ?: 0xFF2B231D.toInt())
    val animatedAmbient by animateColorAsState(
        targetValue = targetAmbient,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "ambient_backdrop"
    )

    var menuExpanded by remember { mutableStateOf(false) }
    val dragX = remember { Animatable(0f) }
    val dragY = remember { Animatable(0f) }
    var isTransitioning by remember { mutableStateOf(false) }
    var isFlyingTrash by remember { mutableStateOf(false) }
    var heartPopTrigger by remember { mutableLongStateOf(0L) }
    val heartScale = remember { Animatable(0f) }

    LaunchedEffect(heartPopTrigger) {
        if (heartPopTrigger > 0L) {
            heartScale.snapTo(0.35f)
            heartScale.animateTo(1.25f, spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium))
            delay(240)
            heartScale.animateTo(0f, tween(200))
        }
    }

    fun triggerTrashFly(item: MediaItem, stageHeightPx: Float) {
        if (isTransitioning || isFlyingTrash) return
        isTransitioning = true
        isFlyingTrash = true
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch {
            dragY.animateTo(-stageHeightPx * 1.15f, tween(durationMillis = 210, easing = FastOutSlowInEasing))
            onSwipeUpTrash(item)
            dragX.snapTo(0f)
            dragY.snapTo(0f)
            isFlyingTrash = false
            isTransitioning = false
        }
    }

    val upRatio = ((-dragY.value) / with(density) { 160.dp.toPx() }).coerceIn(0f, 1f)
    val upBlurDp = (upRatio * 12f).dp
    val progressFrac = if (deck.isNotEmpty()) {
        ((currentIndex + 1).coerceAtMost(deck.size).toFloat() / deck.size.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(animatedAmbient, Color(0xFF141317), LingerColors.Background)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Bar: True-Centered Progress Track + Category Pill + Action Cluster
        AnimatedVisibility(
            visible = !immersive,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .zIndex(10f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Left: Borderless Category Trigger (Proposal A)
                Box(modifier = Modifier.align(Alignment.CenterStart)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { menuExpanded = true }
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = category.label,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            style = TextStyle(shadow = IconTextShadow),
                            maxLines = 1
                        )
                        ShadowedIcon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "切换分类",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier
                            .width(196.dp)
                            .background(Color(0xEB201C19))
                    ) {
                        PhotoCategory.entries.forEach { cat ->
                            val selected = cat == category
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(modifier = Modifier.width(18.dp)) {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = categoryIcon(cat),
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.85f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = cat.label,
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                    }
                                },
                                onClick = {
                                    menuExpanded = false
                                    onChangeCategory(cat)
                                }
                            )
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.12f), modifier = Modifier.padding(vertical = 4.dp))
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Spacer(Modifier.width(18.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text("调整每组数量", color = Color.White, fontSize = 14.sp)
                                }
                            },
                            onClick = {
                                menuExpanded = false
                                onOpenGroupSize()
                            }
                        )
                    }
                }

                // Center: Mathematically Centered Progress Track + Counter
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.24f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progressFrac)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                    }
                    if (deck.isNotEmpty()) {
                        Text(
                            text = "${(currentIndex + 1).coerceAtMost(deck.size)} / ${deck.size}",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                // Right: Borderless Pending Trash Trigger + Share Button (Proposal A, 44-48dp hit targets)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    if (pendingTrashCount > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenBatchConfirm() }
                                .padding(horizontal = 10.dp, vertical = 9.dp)
                        ) {
                            ShadowedIcon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "待删清单",
                                tint = LingerColors.CoralRed,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = pendingTrashCount.toString(),
                                color = LingerColors.CoralRed,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(fontFeatureSettings = "tnum", shadow = IconTextShadow)
                            )
                        }
                    }

                    if (activeItem != null) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .clickable { onShare(activeItem) }
                        ) {
                            ShadowedIcon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "分享",
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }
        }

        val stageBottomPadding by animateDpAsState(
            targetValue = when {
                immersive -> 0.dp
                showGestureHintOnce -> 114.dp
                else -> 88.dp
            },
            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
            label = "stage_bottom_padding"
        )

        // Main Card Stage
        BoxWithConstraints(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = if (immersive) 0.dp else 62.dp,
                    bottom = stageBottomPadding
                )
        ) {
            val stageWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
            val stageHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

            when {
                deck.isEmpty() -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = null,
                            tint = LingerColors.TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "该分类暂无照片",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "切换回「照片」即可继续抽取随机盲盒",
                            color = LingerColors.TextSecondary,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(20.dp))
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(CircleShape)
                                .background(LingerColors.Indigo)
                                .clickable { onChangeCategory(PhotoCategory.ALL) }
                                .padding(horizontal = 24.dp, vertical = 12.dp)
                        ) {
                            Text("查看全部照片", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                isBatchFinished -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .padding(horizontal = 28.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xDC16161E))
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
                            .padding(24.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(LingerColors.Indigo.copy(alpha = 0.22f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = null,
                                tint = LingerColors.IndigoBright,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Text("本组盲盒已看完", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (pendingTrashCount > 0) {
                                "你在本组中标记了 $pendingTrashCount 张废片，确认后即可移入回收站。"
                            } else {
                                "这组回忆都很珍贵，已全部妥善保留。"
                            },
                            color = LingerColors.TextSecondary,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                        Spacer(Modifier.height(22.dp))
                        if (pendingTrashCount > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(CircleShape)
                                    .background(LingerColors.CoralRed)
                                    .clickable { onOpenBatchConfirm() }
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("批量确认删除 ($pendingTrashCount)", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(CircleShape)
                                .background(LingerColors.Indigo)
                                .clickable { onDrawNewBatch() }
                        ) {
                            Icon(Icons.Rounded.Shuffle, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("再抽一组盲盒", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                activeItem != null -> {
                    val horizontalProgress = (dragX.value / stageWidthPx).coerceIn(-1f, 1f)
                    val leftSwipeFrac = (-horizontalProgress).coerceIn(0f, 1f)
                    val rightSwipeFrac = horizontalProgress.coerceIn(0f, 1f)
                    val trashFlyFrac = if (isFlyingTrash) ((-dragY.value) / (stageHeightPx * 1.15f)).coerceIn(0f, 1f) else 0f
                    val restPeekOffsetPx = stageWidthPx * 0.56f

                    val horizontalThresholdPx = with(density) { 28.dp.toPx() }
                    val upThresholdPx = with(density) { 74.dp.toPx() }
                    val downDetailThresholdPx = with(density) { 68.dp.toPx() }
                    val dragSlopPx = with(density) { 7.dp.toPx() }

                    // Persistent keyed card stack (next / prev / active) eliminates image flicker on switch
                    val slotEntries = buildList {
                        if (nextItem != null) add(nextItem to 1)
                        if (prevItem != null) add(prevItem to -1)
                        add(activeItem to 0)
                    }

                    slotEntries.forEach { (slotItem, slotPos) ->
                        key(slotItem.id) {
                            val isPrimary = slotPos == 0
                            val cardFractionW = if (immersive) 1f else 0.92f
                            val cardFractionH = if (immersive) 0.96f else 0.94f
                            val cornerRadius = if (immersive) 0.dp else 26.dp

                            val itemTx: Float
                            val itemTy: Float
                            val itemRot: Float
                            val itemScaleX: Float
                            val itemScaleY: Float
                            val itemAlpha: Float
                            val itemZ: Float

                            when (slotPos) {
                                0 -> {
                                    itemTx = dragX.value
                                    itemTy = dragY.value
                                    val horizScale = 1f - maxOf(leftSwipeFrac, rightSwipeFrac) * 0.06f
                                    itemScaleX = if (upRatio > 0f) 1f - upRatio * 0.14f else horizScale
                                    itemScaleY = if (upRatio > 0f) 1f + upRatio * 0.10f else horizScale
                                    itemRot = horizontalProgress * -9.5f
                                    itemAlpha = 1f - maxOf(leftSwipeFrac, rightSwipeFrac) * 0.35f
                                    itemZ = 3f
                                }
                                1 -> {
                                    // Next card smoothly glides into center during left swipe or upward trash exit
                                    val bringIn = maxOf(leftSwipeFrac, trashFlyFrac)
                                    val startX = if (immersive) stageWidthPx else restPeekOffsetPx
                                    val startAlpha = if (immersive) 0f else 0.36f
                                    val startScale = if (immersive) 0.95f else 0.84f
                                    val startRot = if (immersive) 0f else 5.5f
                                    itemTx = lerpFloat(startX, 0f, bringIn)
                                    itemTy = 0f
                                    itemScaleX = lerpFloat(startScale, 1f, bringIn)
                                    itemScaleY = lerpFloat(startScale, 1f, bringIn)
                                    itemRot = lerpFloat(startRot, 0f, bringIn)
                                    itemAlpha = lerpFloat(startAlpha, 1f, bringIn) * (1f - rightSwipeFrac * 0.7f)
                                    itemZ = if (bringIn > 0.48f) 4f else 1f
                                }
                                else -> {
                                    // Previous card smoothly glides into center during right swipe
                                    val startX = if (immersive) -stageWidthPx else -restPeekOffsetPx
                                    val startAlpha = if (immersive) 0f else 0.36f
                                    val startScale = if (immersive) 0.95f else 0.84f
                                    val startRot = if (immersive) 0f else -5.5f
                                    itemTx = lerpFloat(startX, 0f, rightSwipeFrac)
                                    itemTy = 0f
                                    itemScaleX = lerpFloat(startScale, 1f, rightSwipeFrac)
                                    itemScaleY = lerpFloat(startScale, 1f, rightSwipeFrac)
                                    itemRot = lerpFloat(startRot, 0f, rightSwipeFrac)
                                    itemAlpha = lerpFloat(startAlpha, 1f, rightSwipeFrac) * (1f - leftSwipeFrac * 0.7f)
                                    itemZ = if (rightSwipeFrac > 0.48f) 4f else 1f
                                }
                            }

                            val interactionModifiers = if (isPrimary) {
                                Modifier
                                    // Two-finger pinch-in -> "回到那天"
                                    .pointerInput(slotItem.id) {
                                        awaitEachGesture {
                                            awaitFirstDown(requireUnconsumed = false)
                                            var pinchTriggered = false
                                            do {
                                                val ev = awaitPointerEvent()
                                                if (ev.changes.count { it.pressed } >= 2 && !pinchTriggered) {
                                                    val zoom = ev.calculateZoom()
                                                    if (zoom < 0.86f) {
                                                        pinchTriggered = true
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onOpenBackToThatDay(slotItem)
                                                    }
                                                }
                                            } while (ev.changes.any { it.pressed })
                                        }
                                    }
                                    // Tap = Immersive, Double-Tap = Heart Favorite
                                    .pointerInput(slotItem.id) {
                                        detectTapGestures(
                                            onTap = { onToggleImmersive() },
                                            onDoubleTap = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                heartPopTrigger = System.currentTimeMillis()
                                                onToggleFavorite(slotItem)
                                            }
                                        )
                                    }
                                    // Axis-locked sensitive drag & fling
                                    .pointerInput(slotItem.id, prevItem?.id, nextItem?.id, deck.size) {
                                        val velocityTracker = VelocityTracker()
                                        awaitEachGesture {
                                            val down = awaitFirstDown(requireUnconsumed = false)
                                            if (isTransitioning || isFlyingTrash) return@awaitEachGesture
                                            velocityTracker.resetTracking()
                                            velocityTracker.addPosition(down.uptimeMillis, down.position)

                                            var totalDx = 0f
                                            var totalDy = 0f
                                            var lockedAxis = 0 // 0=none, 1=horizontal, 2=vertical
                                            var multiTouch = false

                                            while (true) {
                                                val ev = awaitPointerEvent()
                                                if (ev.changes.count { it.pressed } >= 2) {
                                                    multiTouch = true
                                                    break
                                                }
                                                val change = ev.changes.firstOrNull { it.id == down.id } ?: ev.changes.firstOrNull() ?: break
                                                if (change.changedToUpIgnoreConsumed()) {
                                                    break
                                                }

                                                val delta = change.positionChange()
                                                totalDx += delta.x
                                                totalDy += delta.y
                                                velocityTracker.addPosition(change.uptimeMillis, change.position)

                                                if (lockedAxis == 0) {
                                                    if (hypot(totalDx, totalDy) > dragSlopPx) {
                                                        lockedAxis = if (abs(totalDx) >= abs(totalDy) * 0.85f) 1 else 2
                                                    }
                                                }

                                                if (lockedAxis == 1) {
                                                    change.consume()
                                                    val rawTarget = totalDx * 1.12f
                                                    val clampedX = if (prevItem == null && rawTarget > 0f) {
                                                        rawTarget * 0.30f
                                                    } else {
                                                        rawTarget
                                                    }
                                                    scope.launch {
                                                        dragX.snapTo(clampedX)
                                                        dragY.snapTo(0f)
                                                    }
                                                } else if (lockedAxis == 2) {
                                                    change.consume()
                                                    scope.launch {
                                                        dragX.snapTo(totalDx * 0.14f)
                                                        dragY.snapTo(totalDy)
                                                    }
                                                }
                                            }

                                            if (multiTouch || lockedAxis == 0) {
                                                if (dragX.value != 0f || dragY.value != 0f) {
                                                    scope.launch {
                                                        launch { dragX.animateTo(0f, spring(stiffness = Spring.StiffnessMedium)) }
                                                        launch { dragY.animateTo(0f, spring(stiffness = Spring.StiffnessMedium)) }
                                                    }
                                                }
                                                return@awaitEachGesture
                                            }

                                            val v = runCatching { velocityTracker.calculateVelocity() }.getOrNull()
                                            val vx = v?.x ?: 0f
                                            val vy = v?.y ?: 0f
                                            val curDx = dragX.value
                                            val curDy = dragY.value

                                            if (lockedAxis == 1) {
                                                val goNext = curDx < -horizontalThresholdPx || (curDx < -12f && vx < -160f)
                                                val goPrev = (curDx > horizontalThresholdPx || (curDx > 12f && vx > 160f)) && prevItem != null

                                                when {
                                                    goNext -> {
                                                        isTransitioning = true
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        scope.launch {
                                                            dragX.animateTo(
                                                                -stageWidthPx,
                                                                tween(durationMillis = 155, easing = FastOutSlowInEasing)
                                                            )
                                                            onNextPhoto()
                                                            dragX.snapTo(0f)
                                                            dragY.snapTo(0f)
                                                            isTransitioning = false
                                                        }
                                                    }
                                                    goPrev -> {
                                                        isTransitioning = true
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        scope.launch {
                                                            dragX.animateTo(
                                                                stageWidthPx,
                                                                tween(durationMillis = 155, easing = FastOutSlowInEasing)
                                                            )
                                                            onPrevPhoto()
                                                            dragX.snapTo(0f)
                                                            dragY.snapTo(0f)
                                                            isTransitioning = false
                                                        }
                                                    }
                                                    else -> {
                                                        scope.launch {
                                                            launch { dragX.animateTo(0f, spring(stiffness = Spring.StiffnessMedium)) }
                                                            launch { dragY.animateTo(0f, spring(stiffness = Spring.StiffnessMedium)) }
                                                        }
                                                    }
                                                }
                                            } else {
                                                when {
                                                    curDy < -upThresholdPx || (curDy < -24f && vy < -320f) -> {
                                                        triggerTrashFly(slotItem, stageHeightPx)
                                                    }
                                                    curDy > downDetailThresholdPx || (curDy > 24f && vy > 320f) -> {
                                                        scope.launch {
                                                            dragX.snapTo(0f)
                                                            dragY.snapTo(0f)
                                                        }
                                                        onOpenDetails(slotItem)
                                                    }
                                                    else -> {
                                                        scope.launch {
                                                            launch { dragX.animateTo(0f, spring(stiffness = Spring.StiffnessMedium)) }
                                                            launch { dragY.animateTo(0f, spring(stiffness = Spring.StiffnessMedium)) }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                            } else {
                                Modifier
                            }

                            Box(
                                modifier = Modifier
                                    .zIndex(itemZ)
                                    .fillMaxWidth(cardFractionW)
                                    .fillMaxHeight(cardFractionH)
                                    .offset { IntOffset(itemTx.roundToInt(), itemTy.roundToInt()) }
                                    .graphicsLayer {
                                        scaleX = itemScaleX
                                        scaleY = itemScaleY
                                        rotationZ = itemRot
                                        alpha = itemAlpha.coerceIn(0f, 1f)
                                    }
                                    .shadow(if (isPrimary) 24.dp else 10.dp, RoundedCornerShape(cornerRadius))
                                    .clip(RoundedCornerShape(cornerRadius))
                                    .background(Color(0xFF0E0E13))
                                    .then(interactionModifiers)
                            ) {
                                var measuredAspect by remember(slotItem.id) {
                                    val fallback = if (slotItem.width > 0 && slotItem.height > 0) {
                                        slotItem.width.toFloat() / slotItem.height.toFloat()
                                    } else {
                                        0.75f
                                    }
                                    mutableFloatStateOf(fallback)
                                }
                                val isLandscapeOrSquare = measuredAspect > 0.95f
                                val heroRequest = remember(slotItem.id, slotItem.contentUri) {
                                    ImageRequest.Builder(context)
                                        .data(slotItem.contentUri)
                                        .size(1080)
                                        .precision(Precision.INEXACT)
                                        .memoryCacheKey("hero_${slotItem.id}")
                                        .placeholderMemoryCacheKey("hero_${slotItem.id}")
                                        .crossfade(false)
                                        .build()
                                }

                                // Soft ambient backdrop for landscape/square photos so zero horizontal framing is lost
                                if (isLandscapeOrSquare && !immersive) {
                                    AsyncImage(
                                        model = heroRequest,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .blur(36.dp)
                                            .graphicsLayer { alpha = 0.42f }
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.30f))
                                    )
                                }

                                AsyncImage(
                                    model = heroRequest,
                                    contentDescription = slotItem.displayName,
                                    contentScale = if (immersive || isLandscapeOrSquare) ContentScale.Fit else ContentScale.Crop,
                                    onSuccess = { state ->
                                        val drawable = state.result.drawable
                                        if (drawable.intrinsicWidth > 0 && drawable.intrinsicHeight > 0) {
                                            measuredAspect = drawable.intrinsicWidth.toFloat() / drawable.intrinsicHeight.toFloat()
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .then(if (isPrimary && upBlurDp > 0.5.dp) Modifier.blur(upBlurDp) else Modifier)
                                )

                                // Bottom Scrim & Metadata on non-immersive card
                                if (!immersive) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth()
                                            .height(196.dp)
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(Color.Transparent, Color(0xDC000000))
                                                )
                                            )
                                    )
                                }

                                if (isPrimary && slotItem.isFavorite && !immersive) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(14.dp)
                                            .size(32.dp)
                                    ) {
                                        ShadowedIcon(
                                            imageVector = Icons.Rounded.Favorite,
                                            contentDescription = "已收藏",
                                            tint = LingerColors.CoralRed,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                }

                                if (isPrimary && heartScale.value > 0.02f) {
                                    Icon(
                                        imageVector = Icons.Rounded.Favorite,
                                        contentDescription = null,
                                        tint = LingerColors.CoralRed,
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .size(96.dp)
                                            .graphicsLayer {
                                                scaleX = heartScale.value
                                                scaleY = heartScale.value
                                                alpha = heartScale.value.coerceIn(0f, 1f)
                                            }
                                    )
                                }

                                if (isPrimary && !immersive) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp)
                                    ) {
                                        // Full-width Date, Time & Location Metadata (compact non-truncating date/time)
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onOpenDetails(slotItem) }
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = OfflineCityGeocoder.formatDateTimeDotZh(slotItem.takenAtMillis),
                                                    color = Color.White,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    style = TextStyle(fontFeatureSettings = "tnum", shadow = IconTextShadow),
                                                    maxLines = 1,
                                                    modifier = Modifier
                                                        .weight(1f, fill = false)
                                                        .alignByBaseline()
                                                )
                                                Text(
                                                    text = "${OfflineCityGeocoder.formatRelativeTimeZh(slotItem.takenAtMillis)} · ${OfflineCityGeocoder.formatBytes(slotItem.sizeBytes)}",
                                                    color = Color.White.copy(alpha = 0.78f),
                                                    fontSize = 12.sp,
                                                    style = TextStyle(fontFeatureSettings = "tnum", shadow = IconTextShadow),
                                                    maxLines = 1,
                                                    modifier = Modifier.alignByBaseline()
                                                )
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 4.dp)
                                            ) {
                                                ShadowedIcon(
                                                    imageVector = Icons.Rounded.LocationOn,
                                                    contentDescription = null,
                                                    tint = if (slotItem.provinceCity != null) LingerColors.IndigoBright else Color.White.copy(alpha = 0.62f),
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Text(
                                                    text = slotItem.provinceCity ?: if (slotItem.category == PhotoCategory.SCREENSHOT) "屏幕截图 · 本地" else "未记录拍摄地点",
                                                    color = if (slotItem.provinceCity != null) Color.White.copy(alpha = 0.94f) else Color.White.copy(alpha = 0.72f),
                                                    fontSize = 13.5.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    style = TextStyle(shadow = IconTextShadow),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                ShadowedIcon(
                                                    imageVector = Icons.Rounded.KeyboardArrowUp,
                                                    contentDescription = "查看详情",
                                                    tint = Color.White.copy(alpha = 0.78f),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }

                                        // Borderless Action Bar (Proposal A)
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                // Back to That Day
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                    modifier = Modifier
                                                        .defaultMinSize(minHeight = 44.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .clickable { onOpenBackToThatDay(slotItem) }
                                                        .padding(horizontal = 6.dp, vertical = 8.dp)
                                                ) {
                                                    ShadowedIcon(
                                                        imageVector = Icons.Rounded.Collections,
                                                        contentDescription = "回到那天",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Text(
                                                        text = if (sameDayCount > 1) "那天 $sameDayCount" else "那天",
                                                        color = Color.White,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        style = TextStyle(fontFeatureSettings = "tnum", shadow = IconTextShadow),
                                                        maxLines = 1
                                                    )
                                                }

                                                if (canUndo) {
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier
                                                            .size(44.dp)
                                                            .clip(CircleShape)
                                                            .clickable { onUndo() }
                                                    ) {
                                                        ShadowedIcon(
                                                            imageVector = Icons.Rounded.Replay,
                                                            contentDescription = "撤销",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                // Favorite Button
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(CircleShape)
                                                        .clickable {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            onToggleFavorite(slotItem)
                                                        }
                                                ) {
                                                    ShadowedIcon(
                                                        imageVector = if (slotItem.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                        contentDescription = "收藏",
                                                        tint = if (slotItem.isFavorite) LingerColors.CoralRed else Color.White,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }

                                                // Delete Button
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(CircleShape)
                                                        .clickable { triggerTrashFly(slotItem, stageHeightPx) }
                                                ) {
                                                    ShadowedIcon(
                                                        imageVector = Icons.Rounded.DeleteOutline,
                                                        contentDescription = "删除",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Upward Delete Cue Pill
                    if (upRatio > 0.14f) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .zIndex(10f)
                                .padding(top = 12.dp)
                                .clip(CircleShape)
                                .background(LingerColors.CoralRed.copy(alpha = 0.94f))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (upRatio > 0.46f) "松手移入待删" else "继续上滑删除",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // First-Run Gesture Hint (fades out after ~3.5s and stays hidden)
        AnimatedVisibility(
            visible = showGestureHintOnce && !immersive && activeItem != null,
            enter = fadeIn(tween(240)),
            exit = fadeOut(tween(450)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp)
                .padding(bottom = 82.dp)
        ) {
            Text(
                text = "上滑删除 · 左右切换 · 双击心动 · 双指捏合回到那天",
                color = Color.White.copy(alpha = 0.62f),
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
