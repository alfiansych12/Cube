package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.components.CircularHeaderButton
import com.example.ui.components.EditorialFilterPill
import com.example.ui.components.GradientActionButton
import com.example.ui.components.Rubik3DCanvas
import com.example.ui.theme.CardCharcoal
import com.example.ui.theme.CardCharcoalElevated
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MagentaAccent
import com.example.ui.theme.MonoNotationFamily
import com.example.ui.theme.OledBlack
import com.example.ui.theme.SerifDisplayFamily
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryLight

@Composable
fun FreePlayScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val freePlayState by viewModel.freePlayEngine.state.collectAsState()
    var customNotation by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OledBlack)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        // Editorial Header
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
                Text(
                    text = "3d engine lab.",
                    fontFamily = SerifDisplayFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = TextPrimary
                )
            }

            CircularHeaderButton(
                icon = Icons.Default.RestartAlt,
                contentDescription = "Reset Solved",
                tint = VioletPrimaryLight,
                onClick = { viewModel.freePlayEngine.resetToSolved() }
            )
        }

        // Cube Size Pill Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(2, 3, 4, 5).forEach { size ->
                EditorialFilterPill(
                    label = "${size}x${size}",
                    selected = freePlayState.cubeSize == size,
                    onClick = { viewModel.setFreePlayCubeSize(size) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3D Canvas Box framed in sleek dark container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(275.dp)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0A0A0D))
                .border(1.dp, SubtleBorder, RoundedCornerShape(24.dp))
        ) {
            Rubik3DCanvas(
                cubies = freePlayState.cubies,
                activeTurn = freePlayState.activeTurn,
                turnProgress = freePlayState.turnProgress,
                allowDragRotation = true,
                scaleFactor = when (freePlayState.cubeSize) {
                    5 -> 0.44f
                    4 -> 0.55f
                    3 -> 0.72f
                    else -> 1.05f
                },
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
                    text = "Geser 360° (${freePlayState.cubeSize}x${freePlayState.cubeSize})",
                    color = TextPrimary.copy(alpha = 0.9f),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            if (freePlayState.isSolved) {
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

        Spacer(modifier = Modifier.height(14.dp))

        // Action Quick Buttons: Gradient Scramble + Charcoal Reset
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val scrambleGradient = Brush.horizontalGradient(
                listOf(Color(0xFF7E22CE), VioletPrimary, MagentaAccent)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(scrambleGradient)
                    .clickable { viewModel.freePlayEngine.scrambleCube() },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Acak (Scramble)",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardCharcoal,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { viewModel.freePlayEngine.resetToSolved() }
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Pecahkan",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Interactive Face Turn Controller
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardCharcoal,
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Kontrol Gerakan Manual (${freePlayState.cubeSize}x${freePlayState.cubeSize})",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))

                TurnRow(moves = listOf("R", "R'", "R2"), onMove = { viewModel.freePlayEngine.performFreeMove(it) })
                Spacer(modifier = Modifier.height(8.dp))
                TurnRow(moves = listOf("L", "L'", "L2"), onMove = { viewModel.freePlayEngine.performFreeMove(it) })
                Spacer(modifier = Modifier.height(8.dp))
                TurnRow(moves = listOf("U", "U'", "U2"), onMove = { viewModel.freePlayEngine.performFreeMove(it) })
                Spacer(modifier = Modifier.height(8.dp))
                TurnRow(moves = listOf("D", "D'", "D2"), onMove = { viewModel.freePlayEngine.performFreeMove(it) })
                Spacer(modifier = Modifier.height(8.dp))
                TurnRow(moves = listOf("F", "F'", "F2"), onMove = { viewModel.freePlayEngine.performFreeMove(it) })
                Spacer(modifier = Modifier.height(8.dp))
                TurnRow(moves = listOf("B", "B'", "B2"), onMove = { viewModel.freePlayEngine.performFreeMove(it) })

                if (freePlayState.cubeSize == 3) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TurnRow(moves = listOf("M", "M'", "Rw"), onMove = { viewModel.freePlayEngine.performFreeMove(it) })
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Custom Algorithm Runner Box
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardCharcoal,
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Uji Coba Rumus Bebas",
                    fontFamily = SerifDisplayFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Masukkan notasi rumus (contoh: R U R' U') untuk disimulasikan oleh mesin 3D:",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = customNotation,
                    onValueChange = { customNotation = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("misal: R U R' U'", color = TextSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VioletPrimaryLight,
                        unfocusedBorderColor = SubtleBorder,
                        focusedContainerColor = CardCharcoalElevated,
                        unfocusedContainerColor = CardCharcoalElevated,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                GradientActionButton(
                    text = "Jalankan pada Kubus 3D",
                    icon = Icons.Default.PlayArrow,
                    onClick = {
                        if (customNotation.isNotBlank()) {
                            viewModel.freePlayEngine.scrambleCube(customNotation)
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(104.dp))
    }
}

@Composable
private fun TurnRow(
    moves: List<String>,
    onMove: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        moves.forEach { move ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CardCharcoalElevated,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onMove(move) }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = move,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        fontFamily = MonoNotationFamily,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}
