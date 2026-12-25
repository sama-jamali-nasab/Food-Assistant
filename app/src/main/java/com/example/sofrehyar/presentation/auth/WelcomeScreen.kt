package com.example.sofrehyar.presentation.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.presentation.auth.components.GradientButton
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

@Composable
fun WelcomeScreen(
    onStart: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Top Header (Logo + Skip)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(SofrehColors.RoseSoft, CircleShape)
                                .border(1.dp, SofrehColors.Hairline, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Restaurant,
                                contentDescription = "سفره‌یار",
                                tint = SofrehColors.Ink,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Text(
                            text = "سفره‌یار",
                            style = SofrehText.Title.copy(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }

                    Text(
                        text = "رد کردن",
                        style = SofrehText.Caption.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = SofrehColors.Muted,
                        ),
                        modifier = Modifier.clickable { onSkip() },
                    )
                }

                // Main Illustration & Step Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    // Illustration Card Box
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 300.dp)
                            .height(200.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(20.dp),
                                spotColor = Color(0x1F59463F),
                            ),
                        shape = RoundedCornerShape(20.dp),
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(SofrehColors.RoseSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Restaurant,
                                    contentDescription = null,
                                    tint = SofrehColors.Rose,
                                    modifier = Modifier.size(72.dp),
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "آشپزخانه دنج و گرم سفره‌یار",
                                    style = SofrehText.Caption.copy(
                                        color = SofrehColors.Muted,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                )
                            }
                        }
                    }

                    // Badge + Title + Description
                    Column(
                        modifier = Modifier.widthIn(max = 340.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .background(SofrehColors.SageSoft, RoundedCornerShape(50))
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = SofrehColors.Ink,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "دستیار هوشمند آشپزخانه",
                                style = SofrehText.Caption.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SofrehColors.Ink,
                                ),
                            )
                        }

                        Text(
                            text = "از مواد داخل آشپزخانه تا یک سفره خوشمزه",
                            style = SofrehText.Title.copy(
                                fontSize = 22.sp,
                                lineHeight = 32.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            textAlign = TextAlign.Center,
                        )

                        Text(
                            text = "سفره‌یار؛ از مواد داخل آشپزخانه تا یک سفره خوشمزه، هوشمند و سالم. موجودی یخچالت رو منظم کن، جلوی اسراف رو بگیر و هر روز ایده جدید بگیر.",
                            style = SofrehText.Body.copy(
                                fontSize = 13.sp,
                                lineHeight = 22.sp,
                            ),
                            textAlign = TextAlign.Center,
                        )
                    }

                    // 3 Mini Value Highlights
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ValueHighlightCard(
                            icon = Icons.Outlined.Kitchen,
                            text = "انبار هوشمند",
                            bgColor = SofrehColors.RoseSoft,
                            modifier = Modifier.weight(1f),
                        )
                        ValueHighlightCard(
                            icon = Icons.Outlined.Eco,
                            text = "کاهش اسراف",
                            bgColor = SofrehColors.SageSoft,
                            modifier = Modifier.weight(1f),
                        )
                        ValueHighlightCard(
                            icon = Icons.Outlined.RestaurantMenu,
                            text = "پیشنهاد غذا",
                            bgColor = SofrehColors.LavenderSoft,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Footer CTA & Step Dots
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Dots Progress
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 24.dp, height = 8.dp)
                                .background(SofrehColors.Rose, RoundedCornerShape(4.dp)),
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(SofrehColors.Hairline, CircleShape),
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(SofrehColors.Hairline, CircleShape),
                        )
                    }

                    // Primary CTA
                    GradientButton(
                        text = "شروع کنیم",
                        icon = Icons.AutoMirrored.Outlined.ArrowBack,
                        onClick = onStart,
                    )
                }
            }
        }
    }
}

@Composable
private fun ValueHighlightCard(
    icon: ImageVector,
    text: String,
    bgColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(16.dp))
            .padding(vertical = 14.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SofrehColors.Ink,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = text,
                style = SofrehText.Caption.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SofrehColors.Ink,
                ),
                textAlign = TextAlign.Center,
            )
        }
    }
}

/* ───────── Previews ───────── */

@Preview(showBackground = true, heightDp = 860, widthDp = 390, locale = "fa")
@Composable
private fun WelcomeScreenPreview() = WelcomeScreen(onStart = {}, onSkip = {})