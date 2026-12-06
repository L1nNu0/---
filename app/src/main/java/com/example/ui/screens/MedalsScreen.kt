package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EarnedMedal
import com.example.model.MedalTier
import com.example.model.ReadingMood
import com.example.ui.components.EraFilterChip
import com.example.ui.components.NianLunCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalNianLunStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MedalsScreen(
    isTablet: Boolean,
    medals: List<EarnedMedal>,
    selectedFilter: String,
    flippedDates: Set<String>,
    onSelectFilter: (String) -> Unit,
    onToggleFlip: (String) -> Unit,
    onJumpToDate: (String) -> Unit,
    onGoCheckIn: () -> Unit
) {
    val eraStyle = LocalNianLunStyle.current

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Header & Tier Guide
        NianLunCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🏅 阅读年轮勋章墙",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "每日达成阅读目标即可点亮对应时长等级的年轮勋章；点击任意勋章可 3D 翻转查看当日阅读记录",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                StatusPill("已获 ${medals.size} 枚", achieved = true)
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MedalTier.entries.reversed().forEach { tier ->
                    Surface(
                        shape = RoundedCornerShape((eraStyle.cardRadius * 0.6f).coerceAtLeast(4.dp)),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(tier.primaryColor)
                            )
                            Column {
                                Text(
                                    text = tier.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = tier.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Filter Chips
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EraFilterChip(
                label = "全部 (${medals.size})",
                selected = selectedFilter == "all",
                onClick = { onSelectFilter("all") }
            )
            MedalTier.entries.forEach { tier ->
                val count = medals.count { it.tier == tier }
                EraFilterChip(
                    label = "${tier.title} ($count)",
                    selected = selectedFilter == tier.id,
                    onClick = { onSelectFilter(tier.id) }
                )
            }
        }

        val filtered = if (selectedFilter == "all") {
            medals
        } else {
            medals.filter { it.tier.id == selectedFilter }
        }

        if (filtered.isEmpty()) {
            NianLunCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("🏅", fontSize = 42.sp)
                    Text(
                        text = "该分类下暂无勋章，完成每日阅读时间挑战即可点亮！",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onGoCheckIn,
                        shape = RoundedCornerShape(eraStyle.buttonRadius)
                    ) {
                        Text("去打卡赢勋章")
                    }
                }
            }
        } else {
            val cols = if (isTablet) 3 else 1
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                filtered.chunked(cols).forEach { rowMedals ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        rowMedals.forEach { medal ->
                            FlippableMedalCard(
                                medal = medal,
                                isFlipped = medal.date in flippedDates,
                                onToggleFlip = { onToggleFlip(medal.date) },
                                onJumpToDate = { onJumpToDate(medal.date) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(cols - rowMedals.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlippableMedalCard(
    medal: EarnedMedal,
    isFlipped: Boolean,
    onToggleFlip: () -> Unit,
    onJumpToDate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val eraStyle = LocalNianLunStyle.current
    val density = LocalDensity.current.density
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing),
        label = "medal_flip_${medal.date}"
    )

    val cardShape = RoundedCornerShape(eraStyle.cardRadius)

    Box(
        modifier = modifier
            .height(292.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
            .clip(cardShape)
            .clickable(onClick = onToggleFlip)
            .testTag("medal_card_${medal.date}")
    ) {
        if (rotation <= 90f) {
            // Front Face
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = cardShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = eraStyle.cardElevation,
                border = if (eraStyle.cardBorderWidth > 0.dp) {
                    BorderStroke(eraStyle.cardBorderWidth, eraStyle.cardBorderColor)
                } else null
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    medal.tier.primaryColor.copy(alpha = 0.22f),
                                    Color.Transparent
                                ),
                                center = Offset(300f, 60f),
                                radius = 420f
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = medal.date,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "↻ 点击翻面",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        MedalCanvasGraphic(
                            tier = medal.tier,
                            totalMins = medal.totalMins,
                            modifier = Modifier.size(118.dp)
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = medal.tier.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = medal.tier.primaryColor
                            )
                            Text(
                                text = medal.tier.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(modifier = Modifier.fillMaxWidth()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "共读 ${medal.records.size} 本/次",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${medal.totalPages} 页 · ${medal.totalMins} 分钟",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Back Face (un-mirrored by rotating 180° around Y)
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f },
                shape = cardShape,
                color = MaterialTheme.colorScheme.surfaceContainer,
                shadowElevation = eraStyle.cardElevation,
                border = if (eraStyle.cardBorderWidth > 0.dp) {
                    BorderStroke(eraStyle.cardBorderWidth, eraStyle.cardBorderColor)
                } else null
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📖 ${medal.date} 阅读记录",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${medal.totalMins}分钟",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = medal.tier.primaryColor
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        medal.records.forEach { rec ->
                            val mood = ReadingMood.fromId(rec.mood)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, mood.color.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(9.dp)) {
                                    Text(
                                        text = rec.book,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "🕒 ${rec.startTime}-${rec.endTime} · 📄 ${rec.pages}页 · ⏱ ${rec.duration}分 · ${mood.emoji}${mood.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (rec.notes.isNotBlank()) {
                                        Text(
                                            text = "“${rec.notes}”",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(top = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(top = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onJumpToDate,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("在日历中查看 →", fontSize = 12.sp)
                        }
                        Text(
                            text = "↺ 翻回正面",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MedalCanvasGraphic(
    tier: MedalTier,
    totalMins: Int,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h * 0.45f
            val r = minOf(w, h) * 0.37f

            // Ribbon tails
            val leftRibbon = Path().apply {
                moveTo(cx - r * 0.45f, cy + r * 0.78f)
                lineTo(cx - r * 0.65f, h * 0.96f)
                lineTo(cx - r * 0.25f, h * 0.88f)
                lineTo(cx - r * 0.08f, h * 0.97f)
                lineTo(cx - r * 0.04f, cy + r * 0.80f)
                close()
            }
            val rightRibbon = Path().apply {
                moveTo(cx + r * 0.45f, cy + r * 0.78f)
                lineTo(cx + r * 0.65f, h * 0.96f)
                lineTo(cx + r * 0.25f, h * 0.88f)
                lineTo(cx + r * 0.08f, h * 0.97f)
                lineTo(cx + r * 0.04f, cy + r * 0.80f)
                close()
            }
            drawPath(leftRibbon, color = tier.rimColor.copy(alpha = 0.85f))
            drawPath(rightRibbon, color = tier.primaryColor.copy(alpha = 0.92f))

            // Main medallion disc
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(tier.secondaryColor, tier.primaryColor, tier.rimColor),
                    start = Offset(cx - r, cy - r),
                    end = Offset(cx + r, cy + r)
                ),
                radius = r,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = tier.secondaryColor,
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = 2.5.dp.toPx())
            )
            // Dashed outer ring
            drawCircle(
                color = Color.White.copy(alpha = 0.65f),
                radius = r * 0.84f,
                center = Offset(cx, cy),
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                )
            )
            // Concentric broken tree rings
            drawCircle(
                color = tier.rimColor.copy(alpha = 0.28f),
                radius = r * 0.68f,
                center = Offset(cx, cy)
            )
            drawArc(
                color = tier.secondaryColor.copy(alpha = 0.9f),
                startAngle = -50f,
                sweepAngle = 290f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.56f, cy - r * 0.56f),
                size = Size(r * 1.12f, r * 1.12f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(
            modifier = Modifier.padding(bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$totalMins",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = "MINUTES",
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = tier.secondaryColor,
                letterSpacing = 0.8.sp
            )
        }
    }
}
