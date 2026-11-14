package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardCharcoal
import com.example.ui.theme.MonoNotationFamily
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletContainer
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryLight
import com.example.ui.theme.VioletSoftText

@Composable
fun MoveSequenceBar(
    moves: List<String>,
    currentStepIndex: Int,
    onMoveClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    LaunchedEffect(currentStepIndex) {
        if (currentStepIndex in moves.indices) {
            scrollState.animateScrollTo(currentStepIndex * 140)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        moves.forEachIndexed { index, move ->
            val isCurrent = index == currentStepIndex
            val isPassed = index < currentStepIndex

            val bgColor = when {
                isCurrent -> VioletPrimary
                isPassed -> VioletContainer
                else -> CardCharcoal
            }

            val textColor = when {
                isCurrent -> Color.White
                isPassed -> VioletSoftText
                else -> TextSecondary
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgColor)
                    .border(
                        width = if (isCurrent) 1.5.dp else 1.dp,
                        color = if (isCurrent) VioletPrimaryLight else SubtleBorder,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { onMoveClick(index) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = move,
                    color = if (isCurrent) TextPrimary else textColor,
                    fontSize = 16.sp,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                    fontFamily = MonoNotationFamily
                )
            }
        }
    }
}
