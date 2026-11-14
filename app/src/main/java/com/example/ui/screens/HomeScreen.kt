package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.Screen
import com.example.ui.components.AlgorithmCard
import com.example.ui.components.CircularHeaderButton
import com.example.ui.components.EditorialFilterPill
import com.example.ui.components.FeaturedScannerBanner
import com.example.ui.components.GradientActionButton
import com.example.ui.components.StatCapsulePill
import com.example.ui.theme.CardCharcoal
import com.example.ui.theme.CardCharcoalElevated
import com.example.ui.theme.ElectricBlueDot
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.FlameAmber
import com.example.ui.theme.OledBlack
import com.example.ui.theme.RoseTicket
import com.example.ui.theme.SerifDisplayFamily
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletPrimaryLight

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val masteryStats by viewModel.masteryStats.collectAsState()
    val bestTime2x2 by viewModel.bestTime2x2.collectAsState()
    val bestTime3x3 by viewModel.bestTime3x3.collectAsState()
    val solves2x2 by viewModel.solves2x2.collectAsState()
    val solves3x3 by viewModel.solves3x3.collectAsState()
    val algos2x2 by viewModel.currentAlgorithms2x2.collectAsState()
    val algos3x3 by viewModel.currentAlgorithms3x3.collectAsState()

    val allFeedAlgos = remember(algos3x3, algos2x2) {
        (algos3x3.take(5) + algos2x2.take(4)).distinctBy { it.id }
    }
    val bookmarkedAlgos = remember(algos3x3, algos2x2) {
        (algos3x3 + algos2x2).filter { it.isBookmarked }
    }

    var selectedFilter by remember { mutableStateOf("Semua") }

    val displayedFeedAlgos = remember(selectedFilter, allFeedAlgos, bookmarkedAlgos, algos2x2, algos3x3) {
        when (selectedFilter) {
            "Disimpan" -> bookmarkedAlgos
            "2x2" -> algos2x2.take(6)
            "3x3" -> algos3x3.take(6)
            else -> allFeedAlgos.take(4)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(OledBlack)
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Signature Editorial Header ("rubikmaster." + circular/capsule pills on right)
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "rubikmaster.",
                    fontFamily = SerifDisplayFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 29.sp,
                    color = TextPrimary,
                    letterSpacing = (-0.5).sp
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCapsulePill(
                        icon = Icons.Default.AutoAwesome,
                        iconTint = ElectricBlueDot,
                        valueText = "${masteryStats.masteredAlgorithms}",
                        contentDescription = "Rumus Dikuasai",
                        onClick = { viewModel.navigateTo(Screen.Progress) }
                    )

                    StatCapsulePill(
                        icon = Icons.Default.LocalFireDepartment,
                        iconTint = FlameAmber,
                        valueText = "${solves2x2.size + solves3x3.size}",
                        contentDescription = "Total Solve Timer",
                        onClick = { viewModel.navigateTo(Screen.Timer) }
                    )

                    CircularHeaderButton(
                        icon = Icons.Default.PhotoCamera,
                        contentDescription = "AI Camera Scanner",
                        tint = RoseTicket,
                        onClick = { viewModel.navigateTo(Screen.CameraScanner) }
                    )
                }
            }
        }

        // 2. Pill Filter Bar (matching Screenshot 1)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EditorialFilterPill(
                    label = "Semua",
                    selected = selectedFilter == "Semua",
                    onClick = { selectedFilter = "Semua" }
                )
                EditorialFilterPill(
                    label = "Disimpan",
                    selected = selectedFilter == "Disimpan",
                    badgeCount = bookmarkedAlgos.size,
                    leadingIcon = Icons.Default.Bookmark,
                    onClick = { selectedFilter = "Disimpan" }
                )
                EditorialFilterPill(
                    label = "3x3 CFOP",
                    selected = selectedFilter == "3x3",
                    onClick = { selectedFilter = "3x3" }
                )
                EditorialFilterPill(
                    label = "2x2 Pocket",
                    selected = selectedFilter == "2x2",
                    onClick = { selectedFilter = "2x2" }
                )
                EditorialFilterPill(
                    label = "Timer",
                    selected = false,
                    leadingIcon = Icons.Default.Timer,
                    onClick = { viewModel.navigateTo(Screen.Timer) }
                )
            }
        }

        // 3. Vibrant Gradient CTA ("Random Challenge" style from Screenshots 2 & 3)
        item {
            GradientActionButton(
                text = "Tantangan Rumus Acak",
                icon = Icons.Default.Casino,
                modifier = Modifier.testTag("random_challenge_button"),
                onClick = {
                    val pool = (algos3x3 + algos2x2).ifEmpty { allFeedAlgos }
                    val pick = pool.filter { !it.isMastered }.randomOrNull() ?: pool.randomOrNull()
                    if (pick != null) {
                        viewModel.navigateTo(Screen.AlgorithmDetail(pick.id))
                    } else {
                        viewModel.navigateTo(Screen.ThreeByThree())
                    }
                }
            )
        }

        // Show Bento Grid & Featured Banner on "Semua" tab
        if (selectedFilter == "Semua") {
            // 4. 2x2 Bento Grid ("Modul Kubus" matching Screenshot 3 "Fun & Light")
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Modul Kubus",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    viewModel.setFreePlayCubeSize(3)
                                    viewModel.navigateTo(Screen.FreePlay3D)
                                }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Lab 3D",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextSecondary
                            )
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoModuleTile(
                            cubeTag = "2x2",
                            badge = "4 Metode",
                            title = "2x2 Pocket",
                            subtitle = "Ortega, CLL, EG-1",
                            accentColor = Color(0xFF3B82F6),
                            gridCount = 2,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bento_2x2"),
                            onClick = { viewModel.navigateTo(Screen.TwoByTwo()) }
                        )
                        BentoModuleTile(
                            cubeTag = "3x3",
                            badge = "Populer",
                            title = "3x3 CFOP",
                            subtitle = "119 Rumus & Roux",
                            accentColor = Color(0xFF10B981),
                            gridCount = 3,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bento_3x3"),
                            onClick = { viewModel.navigateTo(Screen.ThreeByThree()) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoModuleTile(
                            cubeTag = "4x4",
                            badge = "Roadmap",
                            title = "4x4 Revenge",
                            subtitle = "Yau & Paritas",
                            accentColor = Color(0xFFF59E0B),
                            gridCount = 4,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bento_4x4"),
                            onClick = { viewModel.navigateTo(Screen.RoadmapDetail("4x4")) }
                        )
                        BentoModuleTile(
                            cubeTag = "5x5",
                            badge = "Master",
                            title = "5x5 Professor",
                            subtitle = "Reduction & Tredges",
                            accentColor = Color(0xFFEC4899),
                            gridCount = 5,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bento_5x5"),
                            onClick = { viewModel.navigateTo(Screen.RoadmapDetail("5x5")) }
                        )
                    }
                }
            }

            // 5. Featured Purple Gradient Banner (matching Screenshot 3 "Candle Premium" card)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "AI Camera Scanner",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    FeaturedScannerBanner(
                        badgeLabel = "DETEKSI OLL 3x3",
                        title = "Kenali pola kubus lewat kamera",
                        subtitle = "Foto 6 sisi kubus Anda untuk mencocokkan rumus OLL & simulasi 3D instan.",
                        modifier = Modifier.testTag("featured_scanner_banner"),
                        onClick = { viewModel.navigateTo(Screen.CameraScanner) }
                    )
                }
            }

            // 6. Mastery Streak & Quick Timer Summary (matching Screenshot 2!)
            item {
                MasteryStreakStrip(
                    masteredCount = masteryStats.masteredAlgorithms,
                    totalCount = masteryStats.totalAlgorithms,
                    best2x2 = bestTime2x2,
                    best3x3 = bestTime3x3,
                    onClickProgress = { viewModel.navigateTo(Screen.Progress) }
                )
            }
        }

        // 7. Editorial Algorithm Feed Cards (matching Screenshot 1!)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (selectedFilter) {
                        "Disimpan" -> "Rumus Tersimpan (${displayedFeedAlgos.size})"
                        "2x2" -> "Rumus 2x2 Pilihan"
                        "3x3" -> "Rumus 3x3 CFOP"
                        else -> "Latihan Hari Ini"
                    },
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            if (selectedFilter == "2x2") {
                                viewModel.navigateTo(Screen.TwoByTwo())
                            } else {
                                viewModel.navigateTo(Screen.ThreeByThree())
                            }
                        }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Lihat semua",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        if (displayedFeedAlgos.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CardCharcoal,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Belum ada rumus disimpan",
                            fontFamily = SerifDisplayFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ketuk ikon bookmark pada kartu rumus mana saja untuk menyimpannya di sini.",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(displayedFeedAlgos, key = { it.id }) { algo ->
                AlgorithmCard(
                    algorithm = algo,
                    onClick = { viewModel.navigateTo(Screen.AlgorithmDetail(algo.id)) },
                    onToggleMastery = { viewModel.toggleMastery(algo) },
                    onToggleBookmark = { viewModel.toggleBookmark(algo) }
                )
            }
        }

        // Bottom breathing room for floating dock
        item {
            Spacer(modifier = Modifier.height(104.dp))
        }
    }
}

@Composable
private fun BentoModuleTile(
    cubeTag: String,
    badge: String,
    title: String,
    subtitle: String,
    accentColor: Color,
    gridCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileGradient = Brush.linearGradient(
        colors = listOf(
            accentColor.copy(alpha = 0.22f),
            CardCharcoal,
            Color(0xFF101012)
        )
    )

    Box(
        modifier = modifier
            .height(158.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(tileGradient)
            .border(1.dp, SubtleBorder, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        // Decorative minimalist Rubik grid drawing in background (top-right area)
        Canvas(
            modifier = Modifier
                .size(96.dp)
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 12.dp)
        ) {
            val cells = gridCount.coerceIn(2, 5)
            val gap = 3.dp.toPx()
            val cellSize = (size.width - gap * (cells - 1)) / cells
            for (r in 0 until cells) {
                for (c in 0 until cells) {
                    val alpha = if ((r + c) % 2 == 0) 0.14f else 0.06f
                    drawRoundRect(
                        color = accentColor.copy(alpha = alpha),
                        topLeft = Offset(c * (cellSize + gap), r * (cellSize + gap)),
                        size = Size(cellSize, cellSize),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Row: Pill badge + Mini Cube Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = badge,
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.2f))
                        .border(1.dp, accentColor.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cubeTag,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Bottom Title + Subtitle
            Column {
                Text(
                    text = title,
                    fontFamily = SerifDisplayFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MasteryStreakStrip(
    masteredCount: Int,
    totalCount: Int,
    best2x2: Long?,
    best3x3: Long?,
    onClickProgress: () -> Unit
) {
    val milestones = listOf(
        Pair("2x2", masteredCount >= 1),
        Pair("OLL", masteredCount >= 3),
        Pair("PLL", masteredCount >= 6),
        Pair("F2L", masteredCount >= 10),
        Pair("Roux", masteredCount >= 15),
        Pair("4x4", masteredCount >= 22),
        Pair("Pro", masteredCount >= 30)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardCharcoal)
            .border(1.dp, SubtleBorder, RoundedCornerShape(22.dp))
            .clickable(onClick = onClickProgress)
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = FlameAmber,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "$masteredCount Rumus Dikuasai!",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = "Lihat Statistik",
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 7-Circle Streak Row (matching Screenshot 2)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            milestones.forEach { (label, reached) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (reached) FontWeight.Bold else FontWeight.Medium,
                        color = if (reached) FlameAmber else TextMuted
                    )
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (reached) FlameAmber else CardCharcoalElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        if (reached) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "$label Tercapai",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = "·",
                                color = TextMuted,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val pbSummary = buildString {
                append("Total: $masteredCount/$totalCount")
                if (best3x3 != null) append("  •  PB 3x3: ${String.format("%.2fs", best3x3 / 1000f)}")
                else if (best2x2 != null) append("  •  PB 2x2: ${String.format("%.2fs", best2x2 / 1000f)}")
            }
            Text(
                text = pbSummary,
                fontSize = 12.sp,
                color = TextSecondary
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Progres",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VioletPrimaryLight
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = VioletPrimaryLight,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
