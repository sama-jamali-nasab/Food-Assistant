package com.example.sofrehyar.ui.pantry

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.NoPhotography
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

@Composable
fun CameraPermissionDeniedScreen(
    onBackClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onGalleryPick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(SofrehColors.Canvas)
                .systemBarsPadding()
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 430.dp)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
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

                    Text(
                        text = "دسترسی دوربین",
                        style = SofrehText.Title.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                    )

                    Spacer(modifier = Modifier.size(36.dp))
                }

                // Main Permission Denied Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(SofrehColors.RoseSoft, RoundedCornerShape(24.dp))
                            .border(1.dp, SofrehColors.Hairline, RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NoPhotography,
                            contentDescription = null,
                            tint = SofrehColors.Ink,
                            modifier = Modifier.size(38.dp),
                        )
                    }

                    Column(
                        modifier = Modifier.widthIn(max = 300.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "دوربین دسترسی ندارد",
                            style = SofrehText.Title.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "برای اسکن خودکار تاریخ انقضا و بارکد محصولات، باید از تنظیمات گوشی اجازه دسترسی به دوربین را فعال کنی. همچنین می‌توانی عکس برچسب را از گالری انتخاب کنی.",
                            style = SofrehText.Body.copy(fontSize = 13.sp, lineHeight = 24.sp, color = SofrehColors.Muted),
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                // Actions Footer
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        onClick = {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", context.packageName, null)
                            }
                            context.startActivity(intent)
                            onOpenSettings()
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = SofrehColors.Rose,
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(16.dp), spotColor = SofrehColors.Rose.copy(alpha = 0.55f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = null,
                                tint = SofrehColors.Ink,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "باز کردن تنظیمات گوشی",
                                style = SofrehText.Button,
                            )
                        }
                    }

                    Surface(
                        onClick = onGalleryPick,
                        shape = RoundedCornerShape(16.dp),
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoLibrary,
                                contentDescription = null,
                                tint = SofrehColors.Ink,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "انتخاب عکس از گالری",
                                style = SofrehText.Button.copy(color = SofrehColors.Ink),
                            )
                        }
                    }
                }
            }
        }
    }
}