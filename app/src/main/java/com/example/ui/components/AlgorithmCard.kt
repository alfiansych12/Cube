package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AlgorithmItem
import com.example.ui.theme.CardCharcoal
import com.example.ui.theme.CardCharcoalElevated
import com.example.ui.theme.ElectricBlueDot
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.FlameAmber
import com.example.ui.theme.MonoNotationFamily
import com.example.ui.theme.SerifDisplayFamily
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletPrimaryLight
import com.example.ui.theme.VioletSoftText

@Composable
fun AlgorithmCard(
    algorithm: AlgorithmItem,
    onClick: () -> Unit,
    onToggleMastery: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag("algorithm_card_${algorithm.id}")
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardCharcoal),
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // 1. Top Metadata Row (Group on left, Move count + indicator dot on right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = algorithm.group,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${algorithm.moveCount} Gerakan",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    // Status indicator dot (matching reference screenshot 1 blue dot)
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(if (algorithm.isMastered) EmeraldSuccess else ElectricBlueDot)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Editorial Serif Headline + Cube Preview Thumbnail
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = algorithm.name,
                        fontFamily = SerifDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        lineHeight = 26.sp,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (algorithm.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = algorithm.description,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                CubeCardPreview(
                    algorithm = algorithm
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Monospace Notation Pill
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CardCharcoalElevated,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = algorithm.notation,
                        fontFamily = MonoNotationFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = VioletSoftText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4. Bottom Action Row (Bookmark + Star toggles on left, subtle 3D pill on right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .testTag("bookmark_btn_${algorithm.id}")
                            .size(40.dp)
                    ) {
                        Icon(
                            imageVector = if (algorithm.isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (algorithm.isBookmarked) "Disimpan" else "Simpan Rumus",
                            tint = if (algorithm.isBookmarked) VioletPrimaryLight else TextSecondary,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    IconButton(
                        onClick = onToggleMastery,
                        modifier = Modifier
                            .testTag("mastery_btn_${algorithm.id}")
                            .size(40.dp)
                    ) {
                        Icon(
                            imageVector = if (algorithm.isMastered) Icons.Default.Star else Icons.Outlined.StarBorder,
                            contentDescription = if (algorithm.isMastered) "Dikuasai" else "Belum Dikuasai",
                            tint = if (algorithm.isMastered) FlameAmber else TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    if (algorithm.isMastered) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Dikuasai",
                                fontSize = 12.sp,
                                color = EmeraldSuccess,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Text(
                            text = if (algorithm.practiceCount > 0) "${algorithm.practiceCount}x latihan" else "Belum dilatih",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                }

                // Clean capsule 3D action pill
                Surface(
                    shape = CircleShape,
                    color = CardCharcoalElevated,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onClick() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ViewInAr,
                            contentDescription = null,
                            tint = VioletPrimaryLight,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Simulasi 3D",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}
