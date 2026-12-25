package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.NotoNaskhFontFamily
import com.example.ui.theme.QuranTheme
import com.example.util.toUrduDigits

/**
 * Classic Islamic eight-point star (Rub el Hizb) medallion showing the Para number.
 */
@Composable
fun EightPointStarBadge(
    number: Int,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
) {
    val palette = QuranTheme.palette
    val fillColor = if (isHighlighted) palette.primary else palette.primaryContainer.copy(alpha = 0.7f)
    val strokeColor = if (isHighlighted) palette.secondary else palette.primary.copy(alpha = 0.65f)
    val textColor = if (isHighlighted) palette.onPrimary else palette.onPrimaryContainer

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val side = this.size.minDimension * 0.70f
            val left = (this.size.width - side) / 2f
            val top = (this.size.height - side) / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            // First square
            drawRect(
                color = fillColor,
                topLeft = Offset(left, top),
                size = androidx.compose.ui.geometry.Size(side, side),
            )
            // Rotated second square
            rotate(degrees = 45f, pivot = center) {
                drawRect(
                    color = fillColor,
                    topLeft = Offset(left, top),
                    size = androidx.compose.ui.geometry.Size(side, side),
                )
            }
            // Outlines
            drawRect(
                color = strokeColor,
                topLeft = Offset(left, top),
                size = androidx.compose.ui.geometry.Size(side, side),
                style = Stroke(width = 1.6.dp.toPx()),
            )
            rotate(degrees = 45f, pivot = center) {
                drawRect(
                    color = strokeColor,
                    topLeft = Offset(left, top),
                    size = androidx.compose.ui.geometry.Size(side, side),
                    style = Stroke(width = 1.6.dp.toPx()),
                )
            }
        }

        Text(
            text = number.toUrduDigits(),
            fontFamily = NotoNaskhFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = textColor,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Subtle gold ornamental divider rule with a centered diamond motif.
 */
@Composable
fun OrnamentalDivider(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp),
    ) {
        val midY = size.height / 2f
        val centerX = size.width / 2f
        val gap = 14.dp.toPx()

        drawLine(
            color = color.copy(alpha = 0.6f),
            start = Offset(0f, midY),
            end = Offset(centerX - gap, midY),
            strokeWidth = 1.2.dp.toPx(),
        )
        drawLine(
            color = color.copy(alpha = 0.6f),
            start = Offset(centerX + gap, midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.2.dp.toPx(),
        )

        val d = 5.dp.toPx()
        val diamond = Path().apply {
            moveTo(centerX, midY - d)
            lineTo(centerX + d, midY)
            lineTo(centerX, midY + d)
            lineTo(centerX - d, midY)
            close()
        }
        drawPath(diamond, color = color)

        drawCircle(
            color = color,
            radius = 2.dp.toPx(),
            center = Offset(centerX - gap + 4.dp.toPx(), midY),
        )
        drawCircle(
            color = color,
            radius = 2.dp.toPx(),
            center = Offset(centerX + gap - 4.dp.toPx(), midY),
        )
    }
}

/**
 * Ornamental Surah title banner displayed inside the Mushaf reader page.
 */
@Composable
fun SurahHeaderRibbon(
    surahNameArabic: String,
    revelationType: String,
    showBismillah: Boolean,
    bismillahText: String,
    modifier: Modifier = Modifier,
) {
    val palette = QuranTheme.palette
    val revelationLabel = if (revelationType.equals("Medinan", ignoreCase = true)) "مدنی" else "مکی"

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = palette.primaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                )
                .border(
                    width = 1.5.dp,
                    color = palette.pageBorderInner,
                    shape = RoundedCornerShape(12.dp),
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(palette.secondary, shape = RoundedCornerShape(2.dp)),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = surahNameArabic,
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        color = palette.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = revelationLabel,
                        fontFamily = NotoNaskhFontFamily,
                        fontSize = 11.sp,
                        color = palette.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(palette.secondary, shape = RoundedCornerShape(2.dp)),
                )
            }
        }

        if (showBismillah) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = bismillahText,
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 36.sp,
                color = palette.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
