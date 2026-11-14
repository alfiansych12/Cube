package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SolveRecord
import com.example.ui.MainViewModel
import com.example.ui.TimerState
import com.example.ui.components.CircularHeaderButton
import com.example.ui.components.EditorialFilterPill
import com.example.ui.theme.BadgeRed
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
import com.example.ui.theme.VioletPrimaryLight

@Composable
fun TimerScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val timerState by viewModel.timerState.collectAsState()
    val elapsedTimeMillis by viewModel.elapsedTimeMillis.collectAsState()
    val inspectionSeconds by viewModel.inspectionSecondsLeft.collectAsState()
    val currentScramble by viewModel.currentScramble.collectAsState()
    val isInspectionEnabled by viewModel.isInspectionEnabled.collectAsState()
    val selectedTimerCube by viewModel.selectedTimerCube.collectAsState()
    val solves2x2 by viewModel.solves2x2.collectAsState()
    val solves3x3 by viewModel.solves3x3.collectAsState()
    val bestTime2x2 by viewModel.bestTime2x2.collectAsState()
    val bestTime3x3 by viewModel.bestTime3x3.collectAsState()

    val solves = if (selectedTimerCube == "3x3") solves3x3 else solves2x2
    val bestTime = if (selectedTimerCube == "3x3") bestTime3x3 else bestTime2x2

    val ao5 = remember(solves) { calculateAo(solves, 5) }
    val ao12 = remember(solves) { calculateAo(solves, 12) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OledBlack)
            .statusBarsPadding()
    ) {
        // Editorial Top Header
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
                    text = "wca timer.",
                    fontFamily = SerifDisplayFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 27.sp,
                    color = TextPrimary
                )
            }

            EditorialFilterPill(
                label = if (isInspectionEnabled) "Inspeksi 15s ON" else "Inspeksi 15s",
                selected = isInspectionEnabled,
                leadingIcon = Icons.Default.Timer,
                onClick = { viewModel.toggleInspectionMode() }
            )
        }

        // Cube Type Selector Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EditorialFilterPill(
                label = "2x2 Pocket",
                selected = selectedTimerCube == "2x2",
                onClick = { viewModel.setSelectedTimerCube("2x2") }
            )
            EditorialFilterPill(
                label = "3x3 Rubik's",
                selected = selectedTimerCube == "3x3",
                onClick = { viewModel.setSelectedTimerCube("3x3") }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Scramble Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CardCharcoal,
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SCRAMBLE $selectedTimerCube",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = VioletPrimaryLight,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = currentScramble,
                        fontFamily = MonoNotationFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                CircularHeaderButton(
                    icon = Icons.Default.Refresh,
                    contentDescription = "Scramble Baru",
                    tint = VioletPrimaryLight,
                    onClick = { viewModel.newScramble() }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Big Interactive Timer Pad
        val timerColor = when (timerState) {
            TimerState.HOLDING -> FlameAmber
            TimerState.ARMED -> EmeraldSuccess
            TimerState.INSPECTING -> BadgeRed
            TimerState.TIMING -> VioletPrimaryLight
            else -> TextPrimary
        }

        val padBg = when (timerState) {
            TimerState.ARMED -> EmeraldSuccess.copy(alpha = 0.14f)
            TimerState.HOLDING -> FlameAmber.copy(alpha = 0.14f)
            TimerState.INSPECTING -> BadgeRed.copy(alpha = 0.14f)
            else -> CardCharcoal
        }

        val padBorder = when (timerState) {
            TimerState.ARMED -> EmeraldSuccess.copy(alpha = 0.5f)
            TimerState.HOLDING -> FlameAmber.copy(alpha = 0.5f)
            TimerState.INSPECTING -> BadgeRed.copy(alpha = 0.5f)
            else -> SubtleBorder
        }

        val formattedTime = formatTimerTime(elapsedTimeMillis)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(padBg)
                .border(1.dp, padBorder, RoundedCornerShape(24.dp))
                .pointerInput(timerState) {
                    detectTapGestures(
                        onPress = {
                            viewModel.onTimerTouchDown()
                            tryAwaitRelease()
                            viewModel.onTimerTouchUp()
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (timerState == TimerState.INSPECTING) {
                    Text(
                        text = "$inspectionSeconds",
                        fontSize = 68.sp,
                        fontWeight = FontWeight.Black,
                        color = BadgeRed,
                        fontFamily = MonoNotationFamily
                    )
                    Text(
                        text = "Inspeksi (Sentuh & tahan jika siap)",
                        fontSize = 13.sp,
                        color = BadgeRed
                    )
                } else {
                    Text(
                        text = formattedTime,
                        fontSize = 58.sp,
                        fontWeight = FontWeight.Bold,
                        color = timerColor,
                        fontFamily = MonoNotationFamily,
                        letterSpacing = 1.5.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val statusText = when (timerState) {
                        TimerState.HOLDING -> "Tahan hingga hijau..."
                        TimerState.ARMED -> "SIAP! Lepas untuk mulai"
                        TimerState.TIMING -> "Sentuh layar untuk berhenti"
                        TimerState.STOPPED -> "Selesai! Tahan lagi untuk scramble baru"
                        else -> "Sentuh & tahan layar untuk memulai"
                    }

                    Text(
                        text = statusText,
                        fontSize = 13.sp,
                        color = if (timerState == TimerState.IDLE) TextSecondary else timerColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Session Stats Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatPill(label = "PB", value = formatNullableMillis(bestTime), modifier = Modifier.weight(1f))
            StatPill(label = "Ao5", value = formatNullableMillis(ao5), modifier = Modifier.weight(1f))
            StatPill(label = "Ao12", value = formatNullableMillis(ao12), modifier = Modifier.weight(1f))
            StatPill(label = "Total", value = "${solves.size}", modifier = Modifier.weight(0.8f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Riwayat Catatan Waktu (${solves.size})",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (solves.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CardCharcoal,
                        border = BorderStroke(1.dp, SubtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Belum ada catatan waktu.\nSentuh dan tahan pad di atas untuk mulai!",
                            fontSize = 13.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            }

            items(solves, key = { it.id }) { record ->
                SolveRowItem(
                    record = record,
                    onDelete = { viewModel.deleteSolve(record.id) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(104.dp))
            }
        }
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardCharcoal,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                color = VioletPrimaryLight,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = MonoNotationFamily,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun SolveRowItem(
    record: SolveRecord,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardCharcoal,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = formatTimerTime(record.timeMillis),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = MonoNotationFamily,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = record.scramble,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    fontFamily = MonoNotationFamily,
                    maxLines = 1
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Hapus",
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun formatTimerTime(millis: Long): String {
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    val hundredths = (millis % 1000) / 10

    return if (minutes > 0) {
        String.format("%02d:%02d.%02d", minutes, seconds, hundredths)
    } else {
        String.format("%02d.%02d", seconds, hundredths)
    }
}

private fun formatNullableMillis(millis: Long?): String {
    return if (millis == null) "-" else formatTimerTime(millis)
}

private fun calculateAo(solves: List<SolveRecord>, count: Int): Long? {
    if (solves.size < count) return null
    val slice = solves.take(count).map { it.timeMillis }.sorted()
    val trimmed = slice.subList(1, count - 1)
    return trimmed.average().toLong()
}
