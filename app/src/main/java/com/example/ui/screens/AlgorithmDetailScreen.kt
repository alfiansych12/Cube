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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.components.CircularHeaderButton
import com.example.ui.components.CubeControlBar
import com.example.ui.components.MoveSequenceBar
import com.example.ui.components.Rubik3DCanvas
import com.example.ui.theme.CardCharcoal
import com.example.ui.theme.CardCharcoalElevated
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.FlameAmber
import com.example.ui.theme.MonoNotationFamily
import com.example.ui.theme.OledBlack
import com.example.ui.theme.SerifDisplayFamily
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletContainer
import com.example.ui.theme.VioletPrimaryLight
import com.example.ui.theme.VioletSoftText

@Composable
fun AlgorithmDetailScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val algorithm by viewModel.selectedAlgorithm.collectAsState()
    val playbackState by viewModel.playbackEngine.state.collectAsState()

    if (algorithm == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(OledBlack),
            contentAlignment = Alignment.Center
        ) {
            Text("Algoritma tidak ditemukan", color = TextSecondary)
        }
        return
    }

    val algo = algorithm!!

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OledBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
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
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                CircularHeaderButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    onClick = { viewModel.navigateBack() }
                )
                Column {
                    Text(
                        text = algo.name,
                        fontFamily = SerifDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = TextPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = "${algo.group} • ${algo.moveCount} Gerakan",
                        fontSize = 12.sp,
                        color = VioletPrimaryLight,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircularHeaderButton(
                    icon = if (algo.isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (algo.isBookmarked) "Disimpan" else "Simpan Rumus",
                    tint = if (algo.isBookmarked) VioletPrimaryLight else TextPrimary,
                    onClick = { viewModel.toggleBookmark(algo) }
                )
                CircularHeaderButton(
                    icon = if (algo.isMastered) Icons.Default.Star else Icons.Outlined.StarBorder,
                    contentDescription = if (algo.isMastered) "Sudah Dikuasai" else "Belum Dikuasai",
                    tint = if (algo.isMastered) FlameAmber else TextPrimary,
                    onClick = { viewModel.toggleMastery(algo) }
                )
            }
        }

        // 3D Canvas Box framed in sleek rounded charcoal container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(265.dp)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0A0A0D))
                .border(1.dp, SubtleBorder, RoundedCornerShape(24.dp))
        ) {
            Rubik3DCanvas(
                cubies = playbackState.cubies,
                activeTurn = playbackState.activeTurn,
                turnProgress = playbackState.turnProgress,
                allowDragRotation = true,
                scaleFactor = if (playbackState.cubeSize == 3) 0.72f else 1.05f,
                modifier = Modifier.fillMaxSize()
            )

            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = "Geser layar untuk rotasi 3D",
                    color = TextPrimary.copy(alpha = 0.9f),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            if (playbackState.isSolved) {
                Surface(
                    shape = CircleShape,
                    color = EmeraldSuccess.copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "SOLVED",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        MoveSequenceBar(
            moves = playbackState.moves,
            currentStepIndex = playbackState.currentStepIndex,
            onMoveClick = { targetIndex ->
                val current = playbackState.currentStepIndex
                if (targetIndex > current) {
                    for (i in (current + 1)..targetIndex) {
                        viewModel.playbackEngine.stepForward()
                    }
                } else if (targetIndex < current) {
                    for (i in current downTo (targetIndex + 1)) {
                        viewModel.playbackEngine.stepBackward()
                    }
                }
            }
        )

        CubeControlBar(
            isPlaying = playbackState.isPlaying,
            speedMultiplier = playbackState.speedMultiplier,
            canStepBack = playbackState.currentStepIndex >= 0,
            canStepForward = playbackState.currentStepIndex < playbackState.moves.size - 1,
            onTogglePlay = { viewModel.playbackEngine.togglePlayPause() },
            onStepBack = { viewModel.playbackEngine.stepBackward() },
            onStepForward = { viewModel.playbackEngine.stepForward() },
            onResetToStart = { viewModel.playbackEngine.resetToStart() },
            onSpeedChange = { viewModel.playbackEngine.setSpeedMultiplier(it) }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Step Explanation & Finger Trick Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardCharcoal,
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(VioletContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (playbackState.currentMoveName.isNotEmpty()) playbackState.currentMoveName else "▶",
                                fontFamily = MonoNotationFamily,
                                fontWeight = FontWeight.Bold,
                                color = VioletSoftText,
                                fontSize = 14.sp
                            )
                        }
                        Text(
                            text = "Langkah ${if (playbackState.currentStepIndex >= 0) "${playbackState.currentStepIndex + 1}/${playbackState.moves.size}" else "Awal"}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = if (playbackState.isSolved) EmeraldSuccess.copy(alpha = 0.16f) else CardCharcoalElevated
                    ) {
                        Text(
                            text = if (playbackState.isSolved) "Solved" else "Aktif",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (playbackState.isSolved) EmeraldSuccess else TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (playbackState.currentExplanation.isNotEmpty()) playbackState.currentExplanation else "Tekan Mainkan atau Langkah Maju untuk mulai menggerakkan kubus 3D.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = TextPrimary
                )

                if (playbackState.currentFingerTrick.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PanTool,
                            contentDescription = null,
                            tint = FlameAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Finger Trick: ${playbackState.currentFingerTrick}",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Full Formula Notation & Recognition Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardCharcoal,
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = FlameAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Rumus Penuh & Ciri Pola",
                        fontFamily = SerifDisplayFamily,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardCharcoalElevated,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = algo.notation,
                        fontFamily = MonoNotationFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = VioletSoftText,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Cara Mengenali Pola:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = algo.description,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = TextSecondary
                )

                if (algo.fingerTricks.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Tips Eksekusi Cepat:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = algo.fingerTricks,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}
