package com.example.sofrehyar.ui.profile

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

@Composable
fun NotificationPermissionScreen(
    onBackClick: () -> Unit = {},
    onAllowClick: () -> Unit = {},
    onSkipClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Toast.makeText(context, "اعلان‌ها با موفقیت فعال شدند", Toast.LENGTH_SHORT).show()
        }
        onAllowClick()
    }

    val handleAllowClick = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            Toast.makeText(context, "اعلان‌ها فعال هستند", Toast.LENGTH_SHORT).show()
            onAllowClick()
        }
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SofrehColors.Canvas)
                .systemBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = onBackClick,
                        shape = CircleShape,
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                        modifier = Modifier
                            .size(36.dp)
                            .shadow(2.dp, CircleShape),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = "بازگشت",
                                tint = SofrehColors.Ink,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                // Main Content
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.padding(vertical = 24.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(SofrehColors.RoseSoft, RoundedCornerShape(24.dp))
                            .border(1.dp, SofrehColors.Hairline, RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsActive,
                            contentDescription = null,
                            tint = SofrehColors.Ink,
                            modifier = Modifier.size(38.dp),
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.widthIn(max = 310.dp),
                    ) {
                        Text(
                            text = "قبل از فاسد شدن مواد خبرت کنیم؟",
                            style = SofrehText.Title.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "با فعال کردن اعلان‌ها، سفره‌یار پیش از رسیدن تاریخ انقضای مواد داخل یخچال بهت یادآوری می‌کنه تا هم جلوی اسراف رو بگیری و هم ایده‌ی پخت سریع بگیری.",
                            style = SofrehText.Body.copy(fontSize = 13.sp, color = SofrehColors.Muted, lineHeight = 24.sp),
                            textAlign = TextAlign.Center,
                        )
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(SofrehColors.SageSoft, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Outlined.Schedule, null, tint = SofrehColors.Ink, modifier = Modifier.size(16.dp))
                                }
                                Text("فقط در ساعت دلخواه خودت ارسال می‌شود", style = SofrehText.Caption.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium, color = SofrehColors.Ink))
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(SofrehColors.RoseSoft, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Outlined.Tune, null, tint = SofrehColors.Ink, modifier = Modifier.size(16.dp))
                                }
                                Text("هر زمان بخواهی از تنظیمات پروفایل قابل خاموش کردن است", style = SofrehText.Caption.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium, color = SofrehColors.Ink))
                            }
                        }
                    }
                }

                // Actions
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        onClick = handleAllowClick,
                        shape = RoundedCornerShape(16.dp),
                        color = SofrehColors.Rose,
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(6.dp, RoundedCornerShape(16.dp), spotColor = SofrehColors.Rose.copy(alpha = 0.55f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(Icons.Outlined.Notifications, null, tint = SofrehColors.Ink, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("اجازه دادن و فعال‌سازی", style = SofrehText.Button.copy(fontSize = 14.sp))
                        }
                    }

                    Surface(
                        onClick = onSkipClick,
                        shape = RoundedCornerShape(16.dp),
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                            Text("فعلاً نیازی نیست", style = SofrehText.Caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                        }
                    }
                }
            }
        }
    }
}