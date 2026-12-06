package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ReadingRecordEntity
import com.example.data.ShelfItemEntity
import com.example.model.ShelfDefaults
import com.example.ui.components.EraFilterChip
import com.example.ui.components.NianLunCard
import com.example.ui.components.StatusPill
import com.example.ui.components.TonalActionButton
import com.example.ui.theme.BookFinishedGreen
import com.example.ui.theme.BookPageEdgeColor
import com.example.ui.theme.BookRibbonGold
import com.example.ui.theme.LocalNianLunStyle
import com.example.ui.theme.PaperCardBgDark
import com.example.ui.theme.PaperCardBgLight
import com.example.ui.theme.PaperCardInkDark
import com.example.ui.theme.PaperCardInkLight
import com.example.ui.theme.RackRailBottomDark
import com.example.ui.theme.RackRailBottomLight
import com.example.ui.theme.RackRailTopDark
import com.example.ui.theme.RackRailTopLight
import com.example.ui.theme.ShelfCabinetBorderDark
import com.example.ui.theme.ShelfCabinetBorderLight
import com.example.ui.theme.ShelfCabinetBottomDark
import com.example.ui.theme.ShelfCabinetBottomLight
import com.example.ui.theme.ShelfCabinetTopDark
import com.example.ui.theme.ShelfCabinetTopLight
import com.example.ui.theme.ShelfPlankBottomDark
import com.example.ui.theme.ShelfPlankBottomLight
import com.example.ui.theme.ShelfPlankMidDark
import com.example.ui.theme.ShelfPlankMidLight
import com.example.ui.theme.ShelfPlankTopDark
import com.example.ui.theme.ShelfPlankTopLight
import com.example.ui.theme.parseHexColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookshelfScreen(
    isTablet: Boolean,
    shelfItems: List<ShelfItemEntity>,
    records: List<ReadingRecordEntity>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    onAddBook: () -> Unit,
    onAddPeriodical: () -> Unit,
    onClickItem: (ShelfItemEntity) -> Unit
) {
    val eraStyle = LocalNianLunStyle.current
    val allCategories = shelfItems.map { it.category }.filter { it.isNotBlank() }.distinct()
    val effectiveCat = if (selectedCategory != "all" && selectedCategory !in allCategories) "all" else selectedCategory
    val filtered = if (effectiveCat == "all") shelfItems else shelfItems.filter { it.category == effectiveCat }
    val books = filtered.filter { it.type == "book" }
    val periodicals = filtered.filter { it.type == "periodical" }

    fun recordsFor(item: ShelfItemEntity): List<ReadingRecordEntity> {
        val norm = ShelfDefaults.normalizeWorkTitle(item.title)
        return records.filter { r ->
            (r.shelfItemId.isNotEmpty() && r.shelfItemId == item.id) ||
                (norm.isNotEmpty() && ShelfDefaults.normalizeWorkTitle(r.book) == norm)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Header & Category Bar
        NianLunCard(modifier = Modifier.fillMaxWidth()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = "📚 书架与报刊架",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "上方书架陈列在读与藏书，下方报刊架展示订阅期刊与报纸；点击任意作品按时间索引足迹",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onAddBook,
                        shape = RoundedCornerShape(eraStyle.buttonRadius),
                        modifier = Modifier.testTag("shelf_add_book_btn")
                    ) {
                        Text("＋ 加入书籍")
                    }
                    TonalActionButton(
                        text = "＋ 加入报刊",
                        onClick = onAddPeriodical,
                        minHeight = 40.dp,
                        modifier = Modifier.testTag("shelf_add_paper_btn")
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EraFilterChip(
                    label = "全部类别 (${shelfItems.size})",
                    selected = effectiveCat == "all",
                    onClick = { onSelectCategory("all") }
                )
                allCategories.forEach { cat ->
                    val cnt = shelfItems.count { it.category == cat }
                    EraFilterChip(
                        label = "$cat ($cnt)",
                        selected = effectiveCat == cat,
                        onClick = { onSelectCategory(cat) }
                    )
                }
            }
        }

        // Upper Wooden Bookshelf Cabinet
        NianLunCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "🪵 我的书架",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        StatusPill("${books.size} 本")
                    }
                    Text(
                        text = "丝带标记为「在读」，绿色印章为「已读完」 · 点击书籍查看阅读足迹",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onAddBook) {
                    Text("＋ 摆上新书")
                }
            }

            Spacer(Modifier.height(12.dp))

            val cabinetShape = RoundedCornerShape((eraStyle.cardRadius * 0.78f).coerceAtLeast(6.dp))
            val cabinetBrush = if (eraStyle.isDark) {
                Brush.verticalGradient(listOf(ShelfCabinetTopDark, ShelfCabinetBottomDark))
            } else {
                Brush.verticalGradient(listOf(ShelfCabinetTopLight, ShelfCabinetBottomLight))
            }
            val cabinetBorder = if (eraStyle.isDark) ShelfCabinetBorderDark else ShelfCabinetBorderLight
            val plankBrush = if (eraStyle.isDark) {
                Brush.verticalGradient(listOf(ShelfPlankTopDark, ShelfPlankMidDark, ShelfPlankBottomDark))
            } else {
                Brush.verticalGradient(listOf(ShelfPlankTopLight, ShelfPlankMidLight, ShelfPlankBottomLight))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cabinetShape)
                    .background(cabinetBrush)
                    .border(2.dp, cabinetBorder, cabinetShape)
                    .padding(horizontal = 14.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                if (books.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("📚", fontSize = 38.sp)
                        Text(
                            text = "当前类别的书架还是空的，放上你正在读的书吧",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = onAddBook) { Text("＋ 加入第一本书") }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(15.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(plankBrush)
                    )
                } else {
                    val perRow = if (isTablet) 5 else 3
                    books.chunked(perRow).forEach { tierBooks ->
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                tierBooks.forEach { book ->
                                    val recs = recordsFor(book)
                                    val totalMins = recs.sumOf { it.duration }
                                    PhysicalBookCover(
                                        book = book,
                                        recordCount = recs.size,
                                        totalMins = totalMins,
                                        onClick = { onClickItem(book) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                // Keep grid aligned on last incomplete shelf row
                                repeat(perRow - tierBooks.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(15.dp)
                                    .shadow(6.dp, RoundedCornerShape(5.dp))
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(plankBrush)
                            )
                        }
                    }
                }
            }
        }

        // Lower Tiered Periodical Rack
        NianLunCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "📰 报刊架",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        StatusPill("${periodicals.size} 份")
                    }
                    Text(
                        text = "按报社抬头与刊期陈列 · 点击报刊查看按时间顺序记录的阅读轨迹",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onAddPeriodical) {
                    Text("＋ 上架新报刊")
                }
            }

            Spacer(Modifier.height(12.dp))

            val rackShape = RoundedCornerShape((eraStyle.cardRadius * 0.78f).coerceAtLeast(6.dp))
            val railBrush = if (eraStyle.isDark) {
                Brush.verticalGradient(listOf(RackRailTopDark, RackRailBottomDark))
            } else {
                Brush.verticalGradient(listOf(RackRailTopLight, RackRailBottomLight))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(rackShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceContainer,
                                MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    )
                    .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, rackShape)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                if (periodicals.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("📰", fontSize = 34.sp)
                        Text(
                            text = "报刊架上暂无报纸或杂志，点击添加订阅报刊吧",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TonalActionButton(text = "＋ 上架第一份报刊", onClick = onAddPeriodical)
                    }
                } else {
                    val perRow = if (isTablet) 4 else 2
                    periodicals.chunked(perRow).forEach { tierPapers ->
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                tierPapers.forEach { paper ->
                                    val recs = recordsFor(paper)
                                    PeriodicalRackCard(
                                        paper = paper,
                                        recordCount = recs.size,
                                        isDark = eraStyle.isDark,
                                        onClick = { onClickItem(paper) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(perRow - tierPapers.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .shadow(4.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(railBrush)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhysicalBookCover(
    book: ShelfItemEntity,
    recordCount: Int,
    totalMins: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coverColor = parseHexColor(book.color)
    val darkCover = lerp(coverColor, Color.Black, 0.30f)
    val bookShape = RoundedCornerShape(topStart = 3.dp, topEnd = 9.dp, bottomEnd = 9.dp, bottomStart = 3.dp)

    Box(
        modifier = modifier
            .height(162.dp)
            .padding(end = 3.dp)
            .clickable(onClick = onClick)
            .testTag("book_item_${book.id}")
    ) {
        // Right paper edge effect
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight(0.95f)
                .width(6.dp)
                .clip(RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp))
                .background(BookPageEdgeColor)
        )

        // Main cover
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 3.dp)
                .fillMaxHeight()
                .shadow(5.dp, bookShape)
                .clip(bookShape)
                .background(Brush.linearGradient(listOf(coverColor, darkCover)))
        ) {
            // Spine groove
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(start = 7.dp)
                    .width(2.dp)
                    .background(Color.Black.copy(alpha = 0.25f))
            )

            // Status marker: finished seal or reading gold ribbon
            if (book.status == "finished") {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = "已读完",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BookFinishedGreen,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 10.dp)
                        .width(12.dp)
                        .height(19.dp)
                        .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                        .background(BookRibbonGold)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 9.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = book.category.ifBlank { "综合" },
                        fontSize = 9.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }

                Text(
                    text = book.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    lineHeight = 16.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Column {
                    Text(
                        text = if (recordCount > 0) "已录${recordCount}次·${totalMins}m" else "点击记录阅读",
                        fontSize = 9.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color.White.copy(alpha = 0.24f))
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = book.author.ifBlank { "佚名" },
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun PeriodicalRackCard(
    paper: ShelfItemEntity,
    recordCount: Int,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mastheadColor = parseHexColor(paper.color, Color(0xFF1E40AF))
    val bgColor = if (isDark) PaperCardBgDark else PaperCardBgLight
    val inkColor = if (isDark) PaperCardInkDark else PaperCardInkLight
    val cardShape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 2.dp, bottomEnd = 2.dp)

    Surface(
        modifier = modifier
            .height(152.dp)
            .clickable(onClick = onClick)
            .testTag("paper_item_${paper.id}"),
        shape = cardShape,
        color = bgColor,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxHeight()) {
            // Publisher masthead
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(mastheadColor)
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = paper.publisher.ifBlank { "报社" },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (paper.status == "finished") "✓" else "●",
                    fontSize = 10.sp,
                    color = Color.White
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = paper.category.ifBlank { "报刊" },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = mastheadColor
                    )
                    Text(
                        text = paper.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = inkColor,
                        lineHeight = 17.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Decorative newspaper text columns
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(inkColor.copy(alpha = 0.25f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(inkColor.copy(alpha = 0.25f))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🗓 ${paper.issueTime.ifBlank { "最新一期" }}",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${recordCount}条",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
