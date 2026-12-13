package com.example.sofrehyar.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// رنگ‌های سفارشی سفره‌یار — نارنجی برند
private val BrandOrange      = Color(0xFFF05D0E)
private val BrandOrangeDark  = Color(0xFFC2410C)
private val BrandOrangeSoft  = Color(0xFFFFEDD5)

private val DarkColorScheme = darkColorScheme(
    primary          = BrandOrange,
    onPrimary        = Color.White,
    primaryContainer = BrandOrangeDark,
    secondary        = BrandOrangeSoft,
    tertiary         = Color(0xFFF0C090),
    background       = Color(0xFF1A1209),
    surface          = Color(0xFF261A0E)
)

private val LightColorScheme = lightColorScheme(
    primary            = BrandOrange,
    onPrimary          = Color.White,
    primaryContainer   = Color(0xFFFAE5CE),
    onPrimaryContainer = Color(0xFF7A3D08),
    secondary          = BrandOrangeDark,
    onSecondary        = Color.White,
    tertiary           = Color(0xFFF0C090),
    background         = Color(0xFFFBFBF7),
    surface            = Color.White,
    outline            = Color(0xFFD4B896)
)

@Composable
fun SofrehyarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // غیرفعال کردن رنگ داینامیک برای حفظ رنگ‌های برندی سفره‌یار
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        content     = content
    )
}
