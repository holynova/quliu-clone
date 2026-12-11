package com.quliu.app.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quliu.app.BuildConfig
import com.quliu.app.data.model.CategoryDoneStats
import com.quliu.app.data.model.DoneStats
import com.quliu.app.ui.theme.LingerColors
import com.quliu.app.util.OfflineCityGeocoder
import kotlin.math.max
import kotlin.math.roundToInt

private data class ChartSegment(
    val label: String,
    val value: Long,
    val color: Color,
    val icon: ImageVector,
    val stats: CategoryDoneStats,
    val libraryCount: Int
)

/**
 * Tab 3: Graphical Statistics & Local-First Status Dashboard.
 * Zero emoji, zero serif/italic, tabular numerals throughout.
 */
@Composable
fun StatsScreen(
    stats: DoneStats,
    totalLibraryCount: Int,
    useDemoMode: Boolean,
    libraryPhotoCount: Int = 0,
    libraryScreenshotCount: Int = 0,
    libraryVideoCount: Int = 0,
    onSwitchLibrary: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var revealStarted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealStarted = true }
    val chartProgress by animateFloatAsState(
        targetValue = if (revealStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing),
        label = "chart_reveal"
    )

    val segments = remember(stats, libraryPhotoCount, libraryScreenshotCount, libraryVideoCount) {
        listOf(
            ChartSegment(
                label = "照片",
                value = stats.photos.freedBytes,
                color = LingerColors.IndigoBright,
                icon = Icons.Rounded.Image,
                stats = stats.photos,
                libraryCount = libraryPhotoCount
            ),
            ChartSegment(
                label = "截屏",
                value = stats.screenshots.freedBytes,
                color = LingerColors.CoralRed,
                icon = Icons.Rounded.Screenshot,
                stats = stats.screenshots,
                libraryCount = libraryScreenshotCount
            ),
            ChartSegment(
                label = "视频",
                value = stats.videos.freedBytes,
                color = LingerColors.LimeGreen,
                icon = Icons.Rounded.Videocam,
                stats = stats.videos,
                libraryCount = libraryVideoCount
            )
        )
    }

    val totalViewed = stats.photos.viewed + stats.screenshots.viewed + stats.videos.viewed
    val totalDeleted = stats.photos.deleted + stats.screenshots.deleted + stats.videos.deleted

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LingerColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 112.dp)
    ) {
        // Header Row (baseline-aligned title + version + borderless 48dp gear)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "使用统计",
                    color = LingerColors.TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.alignByBaseline()
                )
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    color = LingerColors.TextMuted,
                    fontSize = 12.sp,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    modifier = Modifier.alignByBaseline()
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { onOpenSettings() }
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "盲盒与设置",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Compact Local Privacy & Library Source Strip
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(LingerColors.Surface)
                .border(1.dp, LingerColors.Hairline, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 11.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(LingerColors.Indigo.copy(alpha = 0.16f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = LingerColors.IndigoBright,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Column {
                    Text(
                        text = if (useDemoMode) "当前 · 演示图库" else "纯本地运行 · 零联网",
                        color = LingerColors.TextPrimary,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        text = "已索引 $totalLibraryCount 项媒体 · 已浏览 $totalViewed 项",
                        color = LingerColors.TextMuted,
                        fontSize = 12.sp,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .defaultMinSize(minHeight = 36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable { onSwitchLibrary() }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(
                    text = if (useDemoMode) "切回真机" else "体验演示",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Chart 1: Multi-Segment Donut Ring (Reclaimed Space + Distribution)
        ReclaimedDonutCard(
            segments = segments,
            totalFreedBytes = stats.totalFreedBytes,
            totalDeleted = totalDeleted,
            progress = chartProgress
        )

        Spacer(Modifier.height(14.dp))

        // Chart 2: Grouped Vertical Bar Chart (Viewed vs Deleted across Categories)
        ViewedDeletedBarChartCard(
            segments = segments,
            totalViewed = totalViewed,
            totalDeleted = totalDeleted,
            progress = chartProgress
        )

        Spacer(Modifier.height(14.dp))

        // Chart 3: Library Footprint Stacked Bar + Per-Category Cleanup Rate
        CategoryEfficiencyCard(
            segments = segments,
            totalLibraryCount = totalLibraryCount,
            progress = chartProgress
        )
    }
}

@Composable
private fun ReclaimedDonutCard(
    segments: List<ChartSegment>,
    totalFreedBytes: Long,
    totalDeleted: Int,
    progress: Float
) {
    val hasFreed = totalFreedBytes > 0L
    val totalLibrary = segments.sumOf { it.libraryCount }.coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF191B28), LingerColors.Surface)
                )
            )
            .border(1.dp, LingerColors.Hairline, RoundedCornerShape(22.dp))
            .padding(18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = "空间释放分布",
                    color = LingerColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (hasFreed) "按清理释放字节占比" else "暂无清理记录，展示当前相册占比预览",
                    color = LingerColors.TextMuted,
                    fontSize = 12.sp
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(LingerColors.LimeGreen.copy(alpha = 0.14f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "清理 $totalDeleted 项",
                    color = LingerColors.LimeGreen,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Left: Animated Multi-Segment Donut Ring
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(144.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 15.dp.toPx()
                    val pad = strokePx / 2f + 2.dp.toPx()
                    val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
                    val topLeft = Offset(pad, pad)

                    // Base ring track
                    drawArc(
                        color = Color.White.copy(alpha = 0.08f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )

                    val activeSegments = segments.filter { seg ->
                        if (hasFreed) seg.value > 0L else seg.libraryCount > 0
                    }
                    val denominator = if (hasFreed) {
                        totalFreedBytes.toFloat()
                    } else {
                        totalLibrary.toFloat()
                    }.coerceAtLeast(1f)

                    val gapDeg = if (activeSegments.size > 1) 20f else 0f
                    val totalSweepBudget = (360f - gapDeg * activeSegments.size).coerceAtLeast(1f) * progress
                    var currentAngle = -90f

                    activeSegments.forEach { seg ->
                        val rawFrac = if (hasFreed) seg.value / denominator else seg.libraryCount / denominator
                        val sweep = (rawFrac * totalSweepBudget).coerceAtLeast(if (rawFrac > 0f) 2f else 0f)
                        drawArc(
                            color = if (hasFreed) seg.color else seg.color.copy(alpha = 0.52f),
                            startAngle = currentAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                        currentAngle += sweep + gapDeg
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (hasFreed) "已省空间" else "待清理",
                        color = LingerColors.TextMuted,
                        fontSize = 11.sp
                    )
                    Text(
                        text = OfflineCityGeocoder.formatBytes(totalFreedBytes),
                        color = LingerColors.TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }

            // Right: Color-coded Legend with mini share bars
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                segments.forEach { seg ->
                    val share = if (hasFreed) {
                        seg.value.toFloat() / totalFreedBytes.coerceAtLeast(1L).toFloat()
                    } else {
                        seg.libraryCount.toFloat() / totalLibrary.toFloat()
                    }.coerceIn(0f, 1f)
                    val pct = (share * 100f).roundToInt()

                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(seg.color)
                                )
                                Text(
                                    text = seg.label,
                                    color = LingerColors.TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "$pct%",
                                    color = LingerColors.TextMuted,
                                    fontSize = 12.sp,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                            Text(
                                text = if (hasFreed) {
                                    OfflineCityGeocoder.formatBytes(seg.value)
                                } else {
                                    "${seg.libraryCount} 项"
                                },
                                color = LingerColors.TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth((share * progress).coerceIn(0f, 1f))
                                    .clip(CircleShape)
                                    .background(if (hasFreed) seg.color else seg.color.copy(alpha = 0.55f))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ViewedDeletedBarChartCard(
    segments: List<ChartSegment>,
    totalViewed: Int,
    totalDeleted: Int,
    progress: Float
) {
    val maxCount = max(
        4,
        segments.maxOfOrNull { max(it.stats.viewed, it.stats.deleted) } ?: 0
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(LingerColors.Surface)
            .border(1.dp, LingerColors.Hairline, RoundedCornerShape(22.dp))
            .padding(18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoGraph,
                    contentDescription = null,
                    tint = LingerColors.IndigoBright,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "浏览与清理对比",
                    color = LingerColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LegendDot(color = LingerColors.IndigoBright, label = "浏览 $totalViewed")
                LegendDot(color = LingerColors.CoralRed, label = "清理 $totalDeleted")
            }
        }

        Spacer(Modifier.height(14.dp))

        val headroom = 22.dp
        val plotHeight = 132.dp
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            // Y-axis numeric ticks aligned exactly to top/mid/baseline of the plot area
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End,
                modifier = Modifier
                    .padding(top = headroom)
                    .width(28.dp)
                    .height(plotHeight)
                    .padding(end = 6.dp)
            ) {
                Text(
                    text = maxCount.toString(),
                    color = LingerColors.TextMuted,
                    fontSize = 10.sp,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Text(
                    text = (maxCount / 2).toString(),
                    color = LingerColors.TextMuted,
                    fontSize = 10.sp,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Text(
                    text = "0",
                    color = LingerColors.TextMuted,
                    fontSize = 10.sp,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(headroom + plotHeight)
                ) {
                    // Horizontal dashed reference lines mapped strictly across plotHeight
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(plotHeight)
                    ) {
                        val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                        val gridColor = Color.White.copy(alpha = 0.08f)
                        drawLine(gridColor, Offset(0f, 1f), Offset(size.width, 1f), strokeWidth = 1f, pathEffect = dash)
                        drawLine(gridColor, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), strokeWidth = 1f, pathEffect = dash)
                        drawLine(Color.White.copy(alpha = 0.16f), Offset(0f, size.height - 1f), Offset(size.width, size.height - 1f), strokeWidth = 1.5f)
                    }

                    // 3 grouped vertical bar pairs mapped linearly against plotHeight
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp)
                    ) {
                        segments.forEach { seg ->
                            val viewedFrac = (seg.stats.viewed.toFloat() / maxCount.toFloat()) * progress
                            val deletedFrac = (seg.stats.deleted.toFloat() / maxCount.toFloat()) * progress

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Bottom,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            ) {
                                VerticalBarWithLabel(
                                    count = seg.stats.viewed,
                                    fraction = viewedFrac,
                                    plotHeight = plotHeight,
                                    topColor = Color(0xFF8B9AFF),
                                    bottomColor = LingerColors.Indigo,
                                    modifier = Modifier.weight(1f)
                                )
                                VerticalBarWithLabel(
                                    count = seg.stats.deleted,
                                    fraction = deletedFrac,
                                    plotHeight = plotHeight,
                                    topColor = Color(0xFFFF7A7C),
                                    bottomColor = LingerColors.CoralRed,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // X-axis Category Labels aligned under the 3 groups
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                ) {
                    segments.forEach { seg ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = seg.label,
                                color = LingerColors.TextSecondary,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerticalBarWithLabel(
    count: Int,
    fraction: Float,
    plotHeight: androidx.compose.ui.unit.Dp,
    topColor: Color,
    bottomColor: Color,
    modifier: Modifier = Modifier
) {
    val barHeight = plotHeight * fraction.coerceIn(if (count > 0) 0.04f else 0.025f, 1f)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
        modifier = modifier.fillMaxHeight()
    ) {
        Text(
            text = count.toString(),
            color = if (count > 0) Color.White else LingerColors.TextMuted,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            style = TextStyle(fontFeatureSettings = "tnum"),
            maxLines = 1
        )
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(18.dp)
                .height(barHeight)
                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                .background(
                    Brush.verticalGradient(
                        colors = if (count > 0) {
                            listOf(topColor, bottomColor)
                        } else {
                            listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.06f))
                        }
                    )
                )
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            color = LingerColors.TextMuted,
            fontSize = 11.5.sp,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
    }
}

@Composable
private fun CategoryEfficiencyCard(
    segments: List<ChartSegment>,
    totalLibraryCount: Int,
    progress: Float
) {
    val denom = totalLibraryCount.coerceAtLeast(segments.sumOf { it.libraryCount }).coerceAtLeast(1)

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(LingerColors.Surface)
            .border(1.dp, LingerColors.Hairline, RoundedCornerShape(22.dp))
            .padding(18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "相册构成与清理率",
                color = LingerColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "共 $totalLibraryCount 项",
                color = LingerColors.TextMuted,
                fontSize = 12.sp,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }

        // 100% Stacked Horizontal Library Composition Bar (animates cleanly left-to-right)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.06f))
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .fillMaxWidth(progress.coerceAtLeast(0.01f))
                    .fillMaxHeight()
            ) {
                segments.forEach { seg ->
                    if (seg.libraryCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(seg.libraryCount.toFloat())
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(seg.color)
                        )
                    }
                }
            }
        }

        segments.forEach { seg ->
            val cleanupRate = if (seg.stats.viewed > 0) {
                (seg.stats.deleted.toFloat() / seg.stats.viewed.toFloat()).coerceIn(0f, 1f)
            } else 0f
            val ratePct = (cleanupRate * 100f).roundToInt()

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(seg.color.copy(alpha = 0.14f))
                ) {
                    Icon(
                        imageVector = seg.icon,
                        contentDescription = null,
                        tint = seg.color,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${seg.label} (${seg.libraryCount})",
                            color = LingerColors.TextPrimary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                        Text(
                            text = "清理率 $ratePct% · 省 ${OfflineCityGeocoder.formatBytes(seg.stats.freedBytes)}",
                            color = LingerColors.TextMuted,
                            fontSize = 11.5.sp,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((cleanupRate * progress).coerceIn(0f, 1f))
                                .clip(CircleShape)
                                .background(seg.color)
                        )
                    }
                }
            }
        }
    }
}
