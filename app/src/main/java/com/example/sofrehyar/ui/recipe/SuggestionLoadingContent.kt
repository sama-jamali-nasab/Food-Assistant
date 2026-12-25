package com.example.sofrehyar.ui.recipe

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

@Composable
fun SuggestionLoadingContent(
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "loading")
    val pulse by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
        label = "pulse",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SofrehColors.Canvas)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "پیشنهاد پخت",
            style = SofrehText.Title.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "چند لحظه صبر کن...",
            style = SofrehText.Caption.copy(color = SofrehColors.Muted),
        )

        Spacer(Modifier.height(20.dp))

        // Main Dashed Loading Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(24.dp), spotColor = Color(0x143E2E28))
                .clip(RoundedCornerShape(24.dp))
                .background(SofrehColors.Paper)
                .drawBehind {
                    drawRoundRect(
                        color = SofrehColors.Rose.copy(alpha = 0.6f),
                        cornerRadius = CornerRadius(24.dp.toPx()),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f)),
                        ),
                    )
                }
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(SofrehColors.RoseSoft, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = SofrehColors.Rose,
                    modifier = Modifier.size(32.dp),
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = "دارم تو انبارت می‌گردم...",
                style = SofrehText.Title.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "بعدش ببینیم با مواد انتخابی چی می‌شه پخت",
                style = SofrehText.Body.copy(color = SofrehColors.Muted, fontSize = 12.sp),
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .width(140.dp)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(SofrehColors.Hairline),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .fillMaxHeight()
                        .alpha(pulse)
                        .clip(CircleShape)
                        .background(SofrehColors.Rose),
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Skeleton Preview Rows
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(3) { SkeletonCard(alpha = pulse) }
        }

        Spacer(Modifier.height(20.dp))

        TextButton(
            onClick = onCancelClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(
                text = "لغو",
                style = SofrehText.Caption.copy(color = SofrehColors.Muted, fontWeight = FontWeight.Medium),
            )
        }
    }
}

@Composable
private fun SkeletonCard(alpha: Float) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SofrehColors.Paper,
        border = BorderStroke(1.dp, SofrehColors.Hairline),
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(0.7f)
                        .height(12.dp)
                        .alpha(alpha)
                        .clip(CircleShape)
                        .background(SofrehColors.RoseSoft),
                )
                Box(
                    Modifier
                        .fillMaxWidth(0.45f)
                        .height(10.dp)
                        .alpha(alpha)
                        .clip(CircleShape)
                        .background(SofrehColors.Canvas),
                )
            }
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .alpha(alpha)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SofrehColors.RoseSoft),
            )
        }
    }
}