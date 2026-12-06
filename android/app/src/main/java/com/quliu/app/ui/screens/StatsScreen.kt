package com.quliu.app.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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

/**
 * Tab 3: "使用统计" Done List Screen
 */
@Composable
fun StatsScreen(
    stats: DoneStats,
    totalLibraryCount: Int,
    useDemoMode: Boolean,
    onSwitchLibrary: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val totalFreed = stats.totalFreedBytes
    val photoPct = if (totalFreed > 0L) ((stats.photos.freedBytes * 100L) / totalFreed).toInt() else 0
    val scrPct = if (totalFreed > 0L) ((stats.screenshots.freedBytes * 100L) / totalFreed).toInt() else 0
    val vidPct = if (totalFreed > 0L) (100 - photoPct - scrPct).coerceAtLeast(0) else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A2044), LingerColors.Background, Color(0xFF060609))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp, bottom = 116.dp)
    ) {
        // Header: 使用统计 + v1.1.0 + Settings Gear (48dp target, optical baseline alignment)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "使用统计",
                    color = Color.White,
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
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                    .clickable { onOpenSettings() }
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = "设置", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(Modifier.height(16.dp))

        // Cobalt Banner Card (Linger Local — Clean SansSerif, zero italic/serif)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(LingerColors.Indigo, Color(0xFF535CEB), LingerColors.IndigoDeep)
                    )
                )
                .clickable { onSwitchLibrary() }
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Linger Local",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("纯本地零上传", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Text(
                    text = if (useDemoMode) {
                        "当前为演示相册（$totalLibraryCount 项）· 点击切换本机相册"
                    } else {
                        "已连接本机系统相册（$totalLibraryCount 项）· 点击切换演示"
                    },
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
            ) {
                Icon(Icons.Rounded.PhotoLibrary, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(Modifier.height(14.dp))

        StatsCategoryCard("照片", Icons.Rounded.Image, stats.photos)
        Spacer(Modifier.height(12.dp))
        StatsCategoryCard("截屏", Icons.Rounded.Screenshot, stats.screenshots)
        Spacer(Modifier.height(12.dp))
        StatsCategoryCard("视频", Icons.Rounded.PlayCircleOutline, stats.videos)
        Spacer(Modifier.height(12.dp))

        // Reclaimed Space Summary Card with 3-Color Stacked Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(LingerColors.Surface.copy(alpha = 0.94f))
                .border(1.dp, LingerColors.Hairline, RoundedCornerShape(20.dp))
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Storage, null, tint = LingerColors.TextSecondary, modifier = Modifier.size(16.dp))
                Text("腾出空间", color = LingerColors.TextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }

            Text(
                text = OfflineCityGeocoder.formatBytes(totalFreed),
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                style = TextStyle(fontFeatureSettings = "tnum"),
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                if (totalFreed > 0L) {
                    if (photoPct > 0) Box(Modifier.weight(photoPct.toFloat()).fillMaxHeight().clip(CircleShape).background(LingerColors.Indigo))
                    if (scrPct > 0) Box(Modifier.weight(scrPct.toFloat()).fillMaxHeight().clip(CircleShape).background(LingerColors.CoralRed))
                    if (vidPct > 0) Box(Modifier.weight(vidPct.toFloat()).fillMaxHeight().clip(CircleShape).background(LingerColors.LimeGreen))
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                LegendDot("照片 $photoPct%", LingerColors.Indigo)
                LegendDot("截屏 $scrPct%", LingerColors.CoralRed)
                LegendDot("视频 $vidPct%", LingerColors.LimeGreen)
            }
        }
    }
}

@Composable
private fun StatsCategoryCard(
    title: String,
    icon: ImageVector,
    data: CategoryDoneStats
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(LingerColors.Surface.copy(alpha = 0.94f))
            .border(1.dp, LingerColors.Hairline, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, null, tint = LingerColors.TextSecondary, modifier = Modifier.size(16.dp))
            Text(title, color = LingerColors.TextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }

        Spacer(Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            StatColumn(
                label = "查看",
                value = data.viewed.toString(),
                icon = Icons.Rounded.Visibility,
                tint = LingerColors.IndigoBright,
                modifier = Modifier.weight(1f)
            )
            StatColumn(
                label = "删除",
                value = data.deleted.toString(),
                icon = Icons.Rounded.DeleteOutline,
                tint = LingerColors.CoralRed,
                modifier = Modifier.weight(1f)
            )
            StatColumn(
                label = "清理",
                value = OfflineCityGeocoder.formatBytes(data.freedBytes),
                icon = Icons.Rounded.Storage,
                tint = LingerColors.LimeGreen,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatColumn(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(13.dp))
            Text(label, color = tint, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
        Text(
            text = value,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(fontFeatureSettings = "tnum"),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun LegendDot(text: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(
            text = text,
            color = LingerColors.TextSecondary,
            fontSize = 12.sp,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
    }
}
