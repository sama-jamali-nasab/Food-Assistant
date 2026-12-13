package com.example.sofrehyar.ui.recipe

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.material.icons.outlined.EggAlt
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LoadingBg = Color(0xFFFAF6F0)
private val LoadingText = Color(0xFF1C1917)
private val LoadingMuted = Color(0xFF78716C)
private val LoadingOrange = Color(0xFFEA580C)
private val LoadingAmber = Color(0xFFFBBF24)
private val SkeletonColor = Color(0xFFFEEDE0)

/** حالت «در حال تولید پیشنهاد» — طبق طرح جدید (کارت خط‌چین + اسکلت کارت‌ها + لغو) */
@Composable
fun SuggestionLoadingContent(
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "loading")
    val floatY by transition.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "float"
    )
    val tilt by transition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tilt"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulse"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LoadingBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "پیشنهاد پخت",
            color = LoadingText,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "چند لحظه صبر کن...",
            color = LoadingMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(20.dp))

        // کارت اصلی با بوردر خط‌چین
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0x33FFFBEB))
                .drawBehind {
                    drawRoundRect(
                        color = LoadingAmber.copy(alpha = 0.8f),
                        cornerRadius = CornerRadius(24.dp.toPx()),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f))
                        )
                    )
                }
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier
                    .size(96.dp)
                    .graphicsLayer { translationY = floatY.dp.toPx() }
                    .rotate(tilt),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFFFCEDED),
                shadowElevation = 1.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.EggAlt,
                        contentDescription = null,
                        tint = Color(0xFF4A3764),
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "دارم تو انبارت می‌گردم...",
                color = LoadingText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "بعدش ببینم با مواد انتخابی چی می‌شه پخت",
                color = LoadingMuted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .width(128.dp)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Color(0x99FEF3C7))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .fillMaxHeight()
                        .alpha(pulse)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(LoadingAmber, LoadingOrange)))
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // اسکلت کارت‌ها
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(3) { SkeletonCard(alpha = pulse) }
        }

        Spacer(Modifier.height(20.dp))

        TextButton(
            onClick = onCancelClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "لغو",
                color = LoadingMuted,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun SkeletonCard(alpha: Float) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0x99E7E5E4)),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .alpha(alpha)
                    .clip(RoundedCornerShape(16.dp))
                    .background(SkeletonColor)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(0.83f)
                        .height(12.dp)
                        .alpha(alpha)
                        .clip(CircleShape)
                        .background(SkeletonColor)
                )
                Box(
                    Modifier
                        .fillMaxWidth(0.6f)
                        .height(12.dp)
                        .alpha(alpha)
                        .clip(CircleShape)
                        .background(SkeletonColor)
                )
            }
        }
    }
}