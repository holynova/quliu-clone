package com.quliu.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.quliu.app.BuildConfig
import com.quliu.app.data.model.BatchSettings
import com.quliu.app.data.model.MediaItem
import com.quliu.app.data.model.MediaKind
import com.quliu.app.ui.theme.LingerColors
import com.quliu.app.util.OfflineCityGeocoder
import java.util.Locale

/**
 * Exact quliu_07.jpg Photo Detail Sheet:
 * Hero relative time, 4-box EXIF grid, file info, offline topographic map + altitude pill, and Back-to-That-Day button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoDetailSheet(
    item: MediaItem,
    sameDayCount: Int,
    onOpenBackToThatDay: (MediaItem) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF141317),
        contentColor = Color.White,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF241B1A), Color(0xFF141317), Color(0xFF0A0A0D))
                    )
                )
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = OfflineCityGeocoder.formatRelativeTimeZh(item.takenAtMillis),
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = OfflineCityGeocoder.formatFullDateTimeZh(item.takenAtMillis),
                color = LingerColors.TextSecondary,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            HorizontalDivider(color = LingerColors.Hairline, modifier = Modifier.padding(vertical = 18.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.CameraAlt, null, tint = LingerColors.TextMuted, modifier = Modifier.size(14.dp))
                Text("相片信息", color = LingerColors.TextMuted, fontSize = 12.sp)
            }

            Spacer(Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("设备", color = LingerColors.TextSecondary, fontSize = 14.sp)
                Text(item.exif.deviceModel, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }

            Spacer(Modifier.height(14.dp))

            // 4-Box EXIF Parameters (f/aperture, shutter, ISO, focal length)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ExifBox(item.exif.aperture, "光圈", Modifier.weight(1f))
                ExifBox(item.exif.shutter, "快门", Modifier.weight(1f))
                ExifBox(item.exif.iso, "感光度", Modifier.weight(1f))
                ExifBox(item.exif.focalLength, "焦距", Modifier.weight(1f))
            }

            Spacer(Modifier.height(16.dp))

            MetaRow("文件名", item.displayName)
            Spacer(Modifier.height(8.dp))
            MetaRow("分辨率", if (item.width > 0 && item.height > 0) "${item.width} × ${item.height}" else "本地媒体")
            Spacer(Modifier.height(8.dp))
            MetaRow("文件大小", OfflineCityGeocoder.formatBytes(item.sizeBytes))

            if (item.provinceCity != null || (item.latitude != null && item.longitude != null)) {
                HorizontalDivider(color = LingerColors.Hairline, modifier = Modifier.padding(vertical = 18.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.NearMe, null, tint = LingerColors.TextMuted, modifier = Modifier.size(14.dp))
                    Text("拍摄位置", color = LingerColors.TextMuted, fontSize = 12.sp)
                }

                Spacer(Modifier.height(10.dp))

                // Stylized Offline Topographic Map Card (zero network, matches quliu_07.jpg)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                        .background(Color(0xFF426956))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val hill1 = Path().apply {
                            moveTo(0f, h * 0.65f)
                            cubicTo(w * 0.25f, h * 0.45f, w * 0.55f, h * 0.80f, w, h * 0.38f)
                            lineTo(w, h)
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(hill1, Color(0xFF2E5449))
                        drawCircle(Color(0x88234848), radius = h * 0.22f, center = Offset(w * 0.24f, h * 0.36f))
                        drawCircle(Color(0x77234848), radius = h * 0.28f, center = Offset(w * 0.80f, h * 0.68f))
                        val road = Path().apply {
                            moveTo(w * 0.32f, h)
                            cubicTo(w * 0.44f, h * 0.65f, w * 0.56f, h * 0.45f, w * 0.68f, 0f)
                        }
                        drawPath(road, Color.White.copy(alpha = 0.22f), style = Stroke(width = 5f))
                        val trail = Path().apply {
                            moveTo(w * 0.1f, h)
                            cubicTo(w * 0.35f, h * 0.72f, w * 0.62f, h * 0.32f, w, h * 0.38f)
                        }
                        drawPath(
                            trail,
                            Color.White.copy(alpha = 0.15f),
                            style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)))
                        )
                    }

                    // Landmark Badge
                    if (!item.landmark.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(x = 34.dp, y = 24.dp)
                                .clip(CircleShape)
                                .background(Color(0xCC1C2230))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.Star, null, tint = LingerColors.IndigoBright, modifier = Modifier.size(12.dp))
                            Text(item.landmark, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    // Center Glowing Green GPS Pin
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.align(Alignment.Center)) {
                        Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(Color(0x4434D399)))
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF22C55E))
                                .border(2.dp, Color.White, CircleShape)
                        )
                    }

                    // Coordinates Bottom-Left
                    if (item.latitude != null && item.longitude != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.48f))
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.2f°N, %.2f°E", item.latitude, item.longitude),
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = 10.sp
                            )
                        }
                    }

                    // Altitude White Capsule Bottom-Right (quliu_07.jpg)
                    item.exif.altitudeM?.let { alt ->
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.94f))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "海拔 $alt m",
                                color = Color(0xFF111216),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.landmark ?: "拍摄地",
                        color = LingerColors.TextSecondary,
                        fontSize = 14.sp,
                        maxLines = 1
                    )
                    Text(
                        text = item.provinceCity ?: "",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            // Bottom Controls: Symmetric 48dp touch targets & centered collapse pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(Modifier.size(48.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .width(176.dp)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable { onDismiss() }
                ) {
                    Icon(Icons.Rounded.KeyboardArrowDown, "收起", tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Box(modifier = Modifier.size(48.dp)) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                            .clickable { onOpenBackToThatDay(item) }
                    ) {
                        Icon(Icons.Rounded.Collections, "回到那天", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    if (sameDayCount > 1) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 2.dp, y = (-2).dp)
                                .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                                .clip(CircleShape)
                                .background(LingerColors.Indigo)
                                .padding(horizontal = 4.dp)
                        ) {
                            Text(
                                text = sameDayCount.toString(),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExifBox(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
            .padding(horizontal = 6.dp, vertical = 10.dp)
    ) {
        Text(
            text = value,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            style = TextStyle(fontFeatureSettings = "tnum"),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            color = LingerColors.TextMuted,
            fontSize = 11.sp,
            maxLines = 1,
            modifier = Modifier.padding(top = 3.dp)
        )
    }
}

@Composable
private fun MetaRow(label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.35f)))
            Text(label, color = LingerColors.TextSecondary, fontSize = 14.sp)
        }
        Text(
            text = value,
            color = Color.White.copy(alpha = 0.94f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
            style = TextStyle(fontFeatureSettings = "tnum"),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Full-Screen "回到那天" Sheet — 2-Column chronological same-day story & burst cleanup
 */
@Composable
fun BackToThatDaySheet(
    anchor: MediaItem,
    dayItems: List<MediaItem>,
    pendingTrashIds: Set<Long>,
    onToggleTrash: (MediaItem) -> Unit,
    onToggleFavorite: (MediaItem) -> Unit,
    onSelectPhoto: (MediaItem) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val markedItems = dayItems.filter { pendingTrashIds.contains(it.id) }
    val markedBytes = markedItems.sumOf { it.sizeBytes }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF50B0B0F))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(Icons.Rounded.CalendarMonth, null, tint = LingerColors.IndigoBright, modifier = Modifier.size(14.dp))
                    Text("回到那天", color = LingerColors.IndigoBright, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Text(
                    text = OfflineCityGeocoder.formatDayHeadingZh(anchor.takenAtMillis),
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Text(
                    text = "当天共 ${dayItems.size} 项回忆" + (anchor.provinceCity?.let { " · $it" } ?: ""),
                    color = LingerColors.TextSecondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f))
                    .clickable { onClose() }
            ) {
                Icon(Icons.Rounded.Close, "关闭回到那天", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }

        HorizontalDivider(color = LingerColors.Hairline)

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            items(dayItems, key = { it.id }) { item ->
                val marked = pendingTrashIds.contains(item.id)
                val isAnchor = item.id == anchor.id
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(LingerColors.Surface)
                        .border(
                            width = if (marked || isAnchor) 1.5.dp else 1.dp,
                            color = when {
                                marked -> LingerColors.CoralRed
                                isAnchor -> LingerColors.Indigo
                                else -> LingerColors.Hairline
                            },
                            shape = RoundedCornerShape(18.dp)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.76f)
                            .clickable { onSelectPhoto(item) }
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(item.posterUri ?: item.contentUri)
                                .size(540)
                                .build(),
                            contentDescription = item.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.6f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            if (item.kind == MediaKind.VIDEO) {
                                Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(12.dp))
                            }
                            Text(
                                text = if (item.kind == MediaKind.VIDEO) {
                                    OfflineCityGeocoder.formatDurationMs(item.durationMs)
                                } else OfflineCityGeocoder.formatTimeHm(item.takenAtMillis),
                                color = Color.White,
                                fontSize = 11.sp
                            )
                        }
                        if (isAnchor) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .clip(CircleShape)
                                    .background(LingerColors.Indigo)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text("当前", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (marked) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(LingerColors.CoralRed.copy(alpha = 0.32f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(LingerColors.CoralRed)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("已标待删", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = OfflineCityGeocoder.formatBytes(item.sizeBytes),
                            color = LingerColors.TextMuted,
                            fontSize = 12.sp,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            maxLines = 1
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .clickable { onToggleFavorite(item) }
                            ) {
                                Icon(
                                    imageVector = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "收藏",
                                    tint = if (item.isFavorite) LingerColors.CoralRed else Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (marked) LingerColors.CoralRed else Color.White.copy(alpha = 0.08f))
                                    .clickable { onToggleTrash(item) }
                            ) {
                                Icon(
                                    imageVector = if (marked) Icons.Rounded.Check else Icons.Rounded.DeleteOutline,
                                    contentDescription = if (marked) "取消待删" else "标记删除",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = LingerColors.Hairline)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF111116))
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Text(
                text = if (markedItems.isNotEmpty()) {
                    "本日已标 ${markedItems.size} 项待删（${OfflineCityGeocoder.formatBytes(markedBytes)}）"
                } else "顺手点垃圾桶，可同时清理当天连拍废片",
                color = LingerColors.TextSecondary,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 12.dp)
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(CircleShape)
                    .background(LingerColors.Indigo)
                    .clickable { onClose() }
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text("返回盲盒", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/**
 * Exact quliu_05.jpg Group Size Bottom Sheet (15 / 20 / 30 / 50 / 100)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupSizeSheet(
    settings: BatchSettings,
    onSave: (photoSize: Int, videoSize: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var photoSize by remember(settings.photoGroupSize) { mutableIntStateOf(settings.photoGroupSize) }
    var videoSize by remember(settings.videoGroupSize) { mutableIntStateOf(settings.videoGroupSize) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF1B1B22),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 22.dp)
                .navigationBarsPadding()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(LingerColors.Indigo.copy(alpha = 0.22f))
                ) {
                    Icon(Icons.Rounded.Tag, null, tint = LingerColors.IndigoBright, modifier = Modifier.size(15.dp))
                }
                Text("每组数量", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(18.dp))
            Text("照片每组数量", color = LingerColors.TextSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            SegmentedOptionRow(BatchSettings.OPTIONS, photoSize) { photoSize = it }

            Spacer(Modifier.height(18.dp))
            Text("视频每组数量", color = LingerColors.TextSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            SegmentedOptionRow(BatchSettings.OPTIONS, videoSize) { videoSize = it }

            Spacer(Modifier.height(26.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .clickable { onDismiss() }
                ) {
                    Text("取消", color = Color.White.copy(alpha = 0.88f), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(LingerColors.Indigo)
                        .clickable { onSave(photoSize, videoSize) }
                ) {
                    Text("确认", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun SegmentedOptionRow(
    options: List<Int>,
    selected: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.1f))
            .padding(4.dp)
    ) {
        options.forEach { n ->
            val active = n == selected
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(if (active) LingerColors.Indigo else Color.Transparent)
                    .clickable { onSelect(n) }
            ) {
                Text(
                    text = n.toString(),
                    color = if (active) Color.White else Color.White.copy(alpha = 0.78f),
                    fontSize = 14.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }
    }
}

/**
 * End-of-Group Batch Trash Confirmation Sheet
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchConfirmSheet(
    items: List<MediaItem>,
    onRestore: (Long) -> Unit,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val totalBytes = items.sumOf { it.sizeBytes }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val maxSheetHeight = (LocalConfiguration.current.screenHeightDp * 0.78f).dp

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF16161D),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxSheetHeight)
                .padding(horizontal = 20.dp)
                .padding(bottom = 22.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = "确认移入回收站（${items.size} 项）",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
            Text(
                text = "预计腾出 ${OfflineCityGeocoder.formatBytes(totalBytes)} · 点击照片可撤回保留",
                color = LingerColors.TextSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(Modifier.height(14.dp))

            if (items.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth().height(120.dp)
                ) {
                    Text("待删清单已清空，照片均已保留", color = LingerColors.TextMuted, fontSize = 14.sp)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(min = 104.dp, max = 240.dp)
                ) {
                    items(items, key = { it.id }) { item ->
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onRestore(item.id) }
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(item.posterUri ?: item.contentUri)
                                    .size(280)
                                    .build(),
                                contentDescription = item.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(5.dp)
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.72f))
                            ) {
                                Icon(Icons.Rounded.Replay, "保留", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(5.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.Black.copy(alpha = 0.68f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = OfflineCityGeocoder.formatBytes(item.sizeBytes),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable { onDismiss() }
                ) {
                    Text("继续看本组", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(if (items.isNotEmpty()) LingerColors.CoralRed else LingerColors.CoralRed.copy(alpha = 0.35f))
                        .clickable(enabled = items.isNotEmpty()) { onConfirmDelete() }
                ) {
                    Text(
                        text = "删除 ${items.size} 项",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }
        }
    }
}

/**
 * Custom In-App Secondary Confirmation Dialog (replaces Android system AlertDialog / delete popups)
 */
@Composable
fun QuliuConfirmDialog(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    message: String,
    confirmText: String,
    confirmColor: Color,
    dismissText: String = "取消",
    secondaryActionText: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xF716161F))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(26.dp))
                    .padding(horizontal = 22.dp, vertical = 24.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(iconTint.copy(alpha = 0.16f))
                        .border(1.dp, iconTint.copy(alpha = 0.32f), CircleShape)
                ) {
                    Icon(icon, null, tint = iconTint, modifier = Modifier.size(26.dp))
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = message,
                    color = LingerColors.TextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(22.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                            .clickable(onClick = onDismiss)
                    ) {
                        Text(dismissText, color = Color.White.copy(alpha = 0.92f), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(confirmColor)
                            .clickable(onClick = onConfirm)
                    ) {
                        Text(confirmText, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                if (secondaryActionText != null && onSecondaryAction != null) {
                    Spacer(Modifier.height(10.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onSecondaryAction)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = secondaryActionText,
                            color = LingerColors.TextMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

/**
 * Settings Sheet
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    useDemoMode: Boolean,
    hasLocationPermission: Boolean,
    hasDirectDeletePermission: Boolean,
    onOpenGroupSize: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onRequestDirectDeletePermission: () -> Unit,
    onSwitchLibrary: () -> Unit,
    onResetDemo: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF17171F),
        contentColor = Color.White
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("偏好设置", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    color = LingerColors.TextMuted,
                    fontSize = 12.sp,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
            Spacer(Modifier.height(4.dp))

            SettingsRow(Icons.Rounded.Tune, "调整每组盲盒数量", "15 / 20 / 30 / 50 / 100", LingerColors.IndigoBright, onOpenGroupSize)

            if (!useDemoMode && !hasLocationPermission) {
                SettingsRow(
                    Icons.Rounded.LocationOn,
                    "开启照片位置权限以显示城市",
                    "纯离线读取 EXIF 经纬度与海拔，绝不上传",
                    LingerColors.LimeGreen,
                    onRequestLocationPermission
                )
            }

            if (!useDemoMode) {
                SettingsRow(
                    Icons.Rounded.FolderOpen,
                    if (hasDirectDeletePermission) "免系统弹窗清理权限已开启" else "开启免系统弹窗直接清理",
                    if (hasDirectDeletePermission) "删除照片/视频全程使用去留自研确认框" else "授权后无需再看系统白色删除弹窗",
                    if (hasDirectDeletePermission) LingerColors.LimeGreen else LingerColors.IndigoBright,
                    onRequestDirectDeletePermission
                )
            }

            SettingsRow(
                Icons.Rounded.PhotoLibrary,
                if (useDemoMode) "切换到本机系统相册" else "切换到内置演示相册",
                if (useDemoMode) "直接整理手机照片与短视频" else "使用内置样片与短视频体验",
                Color.White,
                onSwitchLibrary
            )

            if (useDemoMode) {
                SettingsRow(
                    Icons.Rounded.Refresh,
                    "重置演示相册与统计数据",
                    "恢复所有演示照片、短视频及 Done List",
                    LingerColors.CoralRed,
                    onResetDemo
                )
            }

            Text(
                text = "github.com/holynova/quliu-clone · 纯本地离线 · 零网络权限",
                color = LingerColors.TextMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = LingerColors.TextMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = LingerColors.TextMuted, modifier = Modifier.size(18.dp))
    }
}
