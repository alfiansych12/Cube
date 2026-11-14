package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.outlined.BookmarkBorder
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.Screen
import com.example.ui.components.AlgorithmCard
import com.example.ui.components.CircularHeaderButton
import com.example.ui.components.EditorialFilterPill
import com.example.ui.components.FeaturedScannerBanner
import com.example.ui.theme.CardCharcoal
import com.example.ui.theme.OledBlack
import com.example.ui.theme.RoseTicket
import com.example.ui.theme.SerifDisplayFamily
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletContainer
import com.example.ui.theme.VioletPrimaryLight
import com.example.ui.theme.VioletSoftText

@Composable
fun ThreeByThreeScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val selectedMethodId by viewModel.selectedMethodId3x3.collectAsState()
    val selectedGroupFilter by viewModel.selectedGroupFilter3x3.collectAsState()
    val algorithms by viewModel.currentAlgorithms3x3.collectAsState()

    var showOnlyBookmarked by remember { mutableStateOf(false) }

    val currentMethod = viewModel.methods3x3.find { it.id == selectedMethodId }
    val availableGroups = remember(algorithms) {
        algorithms.map { it.group }.distinct()
    }
    val bookmarkedCount = remember(algorithms) {
        algorithms.count { it.isBookmarked }
    }

    val filteredAlgorithms = remember(algorithms, selectedGroupFilter, showOnlyBookmarked) {
        var list = algorithms
        if (showOnlyBookmarked) {
            list = list.filter { it.isBookmarked }
        }
        if (!selectedGroupFilter.isNullOrBlank()) {
            list = list.filter { it.group == selectedGroupFilter }
        }
        list
    }

    val methodTabs = listOf(
        Pair("cfop", "CFOP Speed"),
        Pair("lbl_3x3", "Pemula LBL"),
        Pair("roux", "Roux")
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OledBlack)
            .statusBarsPadding()
    ) {
        // Editorial Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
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
                Column {
                    Text(
                        text = "3x3 cube.",
                        fontFamily = SerifDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "${algorithms.size} Rumus Terstruktur",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircularHeaderButton(
                    icon = if (showOnlyBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Rumus Disimpan",
                    tint = if (showOnlyBookmarked) VioletPrimaryLight else TextPrimary,
                    onClick = { showOnlyBookmarked = !showOnlyBookmarked }
                )
                CircularHeaderButton(
                    icon = Icons.Default.PhotoCamera,
                    contentDescription = "AI Camera Scanner",
                    tint = RoseTicket,
                    onClick = { viewModel.navigateTo(Screen.CameraScanner) }
                )
                CircularHeaderButton(
                    icon = Icons.Default.ViewInAr,
                    contentDescription = "3D Lab",
                    tint = VioletPrimaryLight,
                    onClick = {
                        viewModel.setFreePlayCubeSize(3)
                        viewModel.navigateTo(Screen.FreePlay3D)
                    }
                )
            }
        }

        // Method Selector Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            methodTabs.forEach { (id, label) ->
                EditorialFilterPill(
                    label = label,
                    selected = selectedMethodId == id,
                    onClick = { viewModel.setSelectedMethod3x3(id) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (currentMethod != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = CardCharcoal,
                        border = BorderStroke(1.dp, SubtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = currentMethod.name,
                                    fontFamily = SerifDisplayFamily,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = VioletContainer
                                ) {
                                    Text(
                                        text = currentMethod.difficulty,
                                        fontSize = 11.sp,
                                        color = VioletSoftText,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = currentMethod.description,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = TextSecondary
                            )

                            if (currentMethod.steps.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                currentMethod.steps.forEach { step ->
                                    Row(
                                        modifier = Modifier.padding(vertical = 3.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null,
                                            tint = VioletPrimaryLight,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = step,
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // AI Camera Scanner Gradient Card
            item {
                FeaturedScannerBanner(
                    badgeLabel = "OLL SCANNER",
                    title = "Pindai Kubus via Kamera",
                    subtitle = "Deteksi otomatis pola OLL 3x3 dari 6 sisi kubus Anda.",
                    onClick = { viewModel.navigateTo(Screen.CameraScanner) }
                )
            }

            if (availableGroups.size > 1 || bookmarkedCount > 0) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EditorialFilterPill(
                            label = "Semua (${algorithms.size})",
                            selected = selectedGroupFilter == null && !showOnlyBookmarked,
                            onClick = {
                                showOnlyBookmarked = false
                                viewModel.setSelectedGroupFilter3x3(null)
                            }
                        )

                        EditorialFilterPill(
                            label = "Disimpan",
                            selected = showOnlyBookmarked,
                            badgeCount = bookmarkedCount,
                            leadingIcon = Icons.Default.Bookmark,
                            onClick = { showOnlyBookmarked = !showOnlyBookmarked }
                        )

                        availableGroups.forEach { group ->
                            val count = algorithms.count { it.group == group }
                            EditorialFilterPill(
                                label = "$group ($count)",
                                selected = selectedGroupFilter == group && !showOnlyBookmarked,
                                onClick = {
                                    showOnlyBookmarked = false
                                    viewModel.setSelectedGroupFilter3x3(group)
                                }
                            )
                        }
                    }
                }
            }

            items(filteredAlgorithms, key = { it.id }) { algo ->
                AlgorithmCard(
                    algorithm = algo,
                    onClick = { viewModel.navigateTo(Screen.AlgorithmDetail(algo.id)) },
                    onToggleMastery = { viewModel.toggleMastery(algo) },
                    onToggleBookmark = { viewModel.toggleBookmark(algo) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}
