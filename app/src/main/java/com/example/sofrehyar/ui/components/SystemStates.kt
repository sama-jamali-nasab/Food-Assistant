package com.example.sofrehyar.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

/** 1. Loading State Component */
@Composable
fun SystemLoadingState(
    message: String = "سفره‌یار داره خوشمزه‌ترین ایده‌ها رو برات می‌چینه...",
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = SofrehColors.Paper,
        border = BorderStroke(1.dp, SofrehColors.Hairline),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SofrehColors.Canvas),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.65f)
                    .height(16.dp)
                    .clip(CircleShape)
                    .background(SofrehColors.RoseSoft),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.4f)
                    .height(12.dp)
                    .clip(CircleShape)
                    .background(SofrehColors.Canvas),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 4.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = SofrehColors.Rose,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = message,
                    style = SofrehText.Caption.copy(fontSize = 12.sp, color = SofrehColors.Muted),
                )
            }
        }
    }
}

/** 2. Empty State Component */
@Composable
fun SystemEmptyState(
    title: String = "آشپزخونه‌ات هنوز منتظر اولین موادتِ!",
    description: String = "چند تا از مواد توی یخچال رو اضافه کن تا باهاشون ایده‌های خوشمزه بسازم.",
    buttonText: String = "افزودن اولین ماده",
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = SofrehColors.RoseSoft,
        border = BorderStroke(1.dp, SofrehColors.Rose.copy(alpha = 0.3f)),
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(SofrehColors.Paper, CircleShape)
                    .shadow(2.dp, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Kitchen,
                    contentDescription = null,
                    tint = SofrehColors.Ink,
                    modifier = Modifier.size(32.dp),
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = title,
                    style = SofrehText.Title.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = description,
                    style = SofrehText.Body.copy(fontSize = 13.sp, color = SofrehColors.Muted),
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.height(4.dp))

            Surface(
                onClick = onActionClick,
                shape = RoundedCornerShape(50),
                color = SofrehColors.Rose,
                modifier = Modifier.shadow(4.dp, RoundedCornerShape(50)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Default.Add, null, tint = SofrehColors.Ink, modifier = Modifier.size(18.dp))
                    Text(
                        text = buttonText,
                        style = SofrehText.Button.copy(fontSize = 14.sp),
                    )
                }
            }
        }
    }
}

/** 3. Friendly Error State Component */
@Composable
fun SystemErrorState(
    title: String = "اینترنت یه لحظه قهر کرده!",
    message: String = "نگران نباش، دستورهای ذخیره‌شده‌ات هنوز سر جاشون هستن. یه بار دیگه امتحان کنیم؟",
    buttonText: String = "تلاش مجدد",
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = SofrehColors.Peach.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, SofrehColors.Peach),
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(SofrehColors.Paper, CircleShape)
                    .shadow(2.dp, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.WifiOff,
                    contentDescription = null,
                    tint = SofrehColors.Ink,
                    modifier = Modifier.size(28.dp),
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = title,
                    style = SofrehText.Title.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = message,
                    style = SofrehText.Body.copy(fontSize = 13.sp, color = SofrehColors.Muted),
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.height(4.dp))

            Surface(
                onClick = onRetryClick,
                shape = RoundedCornerShape(50),
                color = SofrehColors.Paper,
                border = BorderStroke(1.dp, SofrehColors.Hairline),
                modifier = Modifier.shadow(2.dp, RoundedCornerShape(50)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Default.Refresh, null, tint = SofrehColors.Ink, modifier = Modifier.size(18.dp))
                    Text(
                        text = buttonText,
                        style = SofrehText.Button.copy(fontSize = 14.sp, color = SofrehColors.Ink),
                    )
                }
            }
        }
    }
}

/** 4. Success State Component */
@Composable
fun SystemSuccessState(
    title: String = "نوش جونت خوشگلم! 💗",
    message: String = "مواد مصرف‌شده از آشپزخانه کم شدند و این وعده به برنامه امروزت اضافه شد.",
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = SofrehColors.SageSoft,
        border = BorderStroke(1.dp, SofrehColors.Sage.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(SofrehColors.Paper, CircleShape)
                    .shadow(2.dp, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF1E7E4A),
                    modifier = Modifier.size(26.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = SofrehText.Title.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                )
                Text(
                    text = message,
                    style = SofrehText.Body.copy(fontSize = 12.sp, color = SofrehColors.Muted),
                )
            }
        }
    }
}