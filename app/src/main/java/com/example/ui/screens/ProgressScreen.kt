package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.Screen
import com.example.ui.components.CircularHeaderButton
import com.example.ui.components.GradientActionButton
import com.example.ui.theme.CardCharcoal
import com.example.ui.theme.CardCharcoalElevated
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.FlameAmber
import com.example.ui.theme.MonoNotationFamily
import com.example.ui.theme.OledBlack
import com.example.ui.theme.SerifDisplayFamily
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryLight

@Composable
fun ProgressScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val stats by viewModel.masteryStats.collectAsState()
    val bestTime2x2 by viewModel.bestTime2x2.collectAsState()
    val bestTime3x3 by viewModel.bestTime3x3.collectAsState()
    val solves2x2 by viewModel.solves2x2.collectAsState()
    val solves3x3 by viewModel.solves3x3.collectAsState()

    val totalPercentage = if (stats.totalAlgorithms > 0) {
        (stats.masteredAlgorithms.toFloat() / stats.totalAlgorithms.toFloat())
    } else 0f

    val rankTitle = when {
        stats.masteredAlgorithms >= 20 -> "Elite Speedcuber"
        stats.masteredAlgorithms >= 10 -> "Advanced Cuber"
        stats.masteredAlgorithms >= 4 -> "Intermediate Cuber"
        else -> "Beginner Cuber"
    }

    val milestones = listOf(
        Pair("2x2", stats.masteredAlgorithms >= 1),
        Pair("OLL", stats.masteredAlgorithms >= 3),
        Pair("PLL", stats.masteredAlgorithms >= 6),
        Pair("F2L", stats.masteredAlgorithms >= 10),
        Pair("Roux", stats.masteredAlgorithms >= 15),
        Pair("4x4", stats.masteredAlgorithms >= 22),
        Pair("Pro", stats.masteredAlgorithms >= 30)
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(OledBlack)
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Editorial Header (matching Screenshot 2)
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularHeaderButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        onClick = { viewModel.navigateBack() }
                    )
                    Text(
                        text = "progres.",
                        fontFamily = SerifDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = TextPrimary
                    )
                }

                CircularHeaderButton(
                    icon = Icons.Default.Timer,
                    contentDescription = "Buka Timer",
                    onClick = { viewModel.navigateTo(Screen.Timer) }
                )
            }
        }

        // 2. Centered Rank & Avatar Hero (matching Screenshot 2 center identity & badge)
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF4C1D95), VioletPrimary, Color(0xFFC026D3))
                            )
                        )
                        .border(2.dp, Color.White.copy(alpha = 0.16f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(42.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = CircleShape,
                    color = CardCharcoal,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Text(
                        text = rankTitle,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "${stats.masteredAlgorithms} dari ${stats.totalAlgorithms} Rumus Dikuasai (${(totalPercentage * 100).toInt()}%)",
                    fontSize = 13.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Vibrant Full-Width Purple CTA (matching "View Responses" in Screenshot 2)
                GradientActionButton(
                    text = "Lanjutkan Latihan 3x3",
                    icon = Icons.Default.ViewInAr,
                    onClick = { viewModel.navigateTo(Screen.ThreeByThree()) }
                )
            }
        }

        // 3. Streak & Milestones Row (matching Screenshot 2's "1 Day Streak!" section)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                            text = "${stats.masteredAlgorithms} Rumus Streak!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    milestones.forEach { (label, active) ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) FlameAmber else TextMuted
                            )
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (active) FlameAmber else CardCharcoalElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                if (active) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Text(
                                        text = "×",
                                        color = TextMuted,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Achievements & Stats Row (matching Screenshot 2's Achievements badges + quick metrics)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = FlameAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Pencapaian & Rekor",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AchievementMetricTile(
                        icon = Icons.Default.Star,
                        iconColor = FlameAmber,
                        value = "${stats.masteredAlgorithms}",
                        label = "Dikuasai",
                        unlocked = stats.masteredAlgorithms > 0,
                        modifier = Modifier.weight(1f)
                    )
                    AchievementMetricTile(
                        icon = Icons.Default.Timer,
                        iconColor = EmeraldSuccess,
                        value = if (bestTime2x2 != null) String.format("%.2fs", bestTime2x2!! / 1000f) else "-",
                        label = "PB 2x2",
                        unlocked = bestTime2x2 != null,
                        modifier = Modifier.weight(1f)
                    )
                    AchievementMetricTile(
                        icon = Icons.Default.Timer,
                        iconColor = VioletPrimaryLight,
                        value = if (bestTime3x3 != null) String.format("%.2fs", bestTime3x3!! / 1000f) else "-",
                        label = "PB 3x3",
                        unlocked = bestTime3x3 != null,
                        modifier = Modifier.weight(1f)
                    )
                    AchievementMetricTile(
                        icon = Icons.Default.EmojiEvents,
                        iconColor = Color(0xFF3B82F6),
                        value = "${solves2x2.size + solves3x3.size}",
                        label = "Solves",
                        unlocked = (solves2x2.size + solves3x3.size) > 0,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 5. Method Breakdown Section 2x2
        item {
            val breakdown = stats.methodBreakdown
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Progres 2x2 Pocket Cube",
                    fontFamily = SerifDisplayFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                MethodProgressCard(
                    name = "Metode Ortega (OLL & PBL)",
                    mastered = breakdown["ortega"]?.first ?: 0,
                    total = breakdown["ortega"]?.second ?: 0,
                    accentColor = Color(0xFF3B82F6)
                )
                MethodProgressCard(
                    name = "Metode CLL (Corners of Last Layer)",
                    mastered = breakdown["cll"]?.first ?: 0,
                    total = breakdown["cll"]?.second ?: 0,
                    accentColor = VioletPrimaryLight
                )
                MethodProgressCard(
                    name = "Metode EG-1 (1-Look Solve)",
                    mastered = breakdown["eg1"]?.first ?: 0,
                    total = breakdown["eg1"]?.second ?: 0,
                    accentColor = Color(0xFFEC4899)
                )
                MethodProgressCard(
                    name = "Metode LBL 2x2 (Pemula)",
                    mastered = breakdown["lbl"]?.first ?: 0,
                    total = breakdown["lbl"]?.second ?: 0,
                    accentColor = EmeraldSuccess
                )
            }
        }

        // 6. Method Breakdown Section 3x3
        item {
            val breakdown = stats.methodBreakdown
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Progres 3x3 Rubik's Cube",
                    fontFamily = SerifDisplayFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                MethodProgressCard(
                    name = "Metode CFOP (F2L, OLL, PLL)",
                    mastered = breakdown["cfop"]?.first ?: 0,
                    total = breakdown["cfop"]?.second ?: 0,
                    accentColor = VioletPrimaryLight
                )
                MethodProgressCard(
                    name = "Metode Pemula 3x3 (LBL)",
                    mastered = breakdown["lbl_3x3"]?.first ?: 0,
                    total = breakdown["lbl_3x3"]?.second ?: 0,
                    accentColor = EmeraldSuccess
                )
                MethodProgressCard(
                    name = "Metode Roux (Block & M-Slice)",
                    mastered = breakdown["roux"]?.first ?: 0,
                    total = breakdown["roux"]?.second ?: 0,
                    accentColor = FlameAmber
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(104.dp))
        }
    }
}

@Composable
private fun AchievementMetricTile(
    icon: ImageVector,
    iconColor: Color,
    value: String,
    label: String,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardCharcoal,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        if (unlocked) iconColor.copy(alpha = 0.16f) else CardCharcoalElevated
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (unlocked) iconColor else TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontFamily = MonoNotationFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = label,
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun MethodProgressCard(
    name: String,
    mastered: Int,
    total: Int,
    accentColor: Color
) {
    val fraction = if (total > 0) mastered.toFloat() / total.toFloat() else 0f
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardCharcoal,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$mastered / $total",
                    fontFamily = MonoNotationFamily,
                    fontSize = 13.sp,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = accentColor,
                trackColor = CardCharcoalElevated
            )
        }
    }
}
