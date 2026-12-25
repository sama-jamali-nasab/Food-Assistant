package com.example.sofrehyar.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.R

object SofrehColors {
    // پالت رنگی طراحی جدید سفره‌یار (از Tailwind UI)
    val Canvas      = Color(0xFFFAF4EE) // پس‌زمینه عمومی
    val Paper       = Color(0xFFFFFFFF) // پس‌زمینه کارت‌ها
    val Ink         = Color(0xFF3E2E28) // متن اصلی و آیکون‌ها
    val Muted       = Color(0xFF63534C) // متن فرعی
    val Rose        = Color(0xFFD98291) // دکمه و اکسنت اصلی
    val RoseSoft    = Color(0xFFFCECEE) // پس‌زمینه ملایم آیکون برند
    val Sage        = Color(0xFF9FB89B)
    val SageSoft    = Color(0xFFE7F1E5)
    val Peach       = Color(0xFFF4C5AC)
    val Amber       = Color(0xFFE9AD50)
    val Coral       = Color(0xFFD96F78) // خطا و هشدار
    val Lavender    = Color(0xFFDFD7F2)
    val LavenderSoft= Color(0xFFF3EFFB)
    val Hairline    = Color(0xFFEDE2D8) // خطوط و حاشیه‌ها

    // سازگاری با سایر بخش‌های برنامه
    val GreenDark   = Color(0xFFC2410C)
    val Green       = Color(0xFFF05D0E)
    val GreenText   = Ink
    val Mint        = SageSoft
    val Border      = Hairline
    val TextMuted   = Muted
    val TextBody    = Ink
    val TextField   = Ink
    val Error       = Coral
}

val Vazirmatn = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)

val BrandGradient = Brush.linearGradient(listOf(SofrehColors.Rose, SofrehColors.Coral))

/** استایل‌های متنی هماهنگ با طراحی Tailwind سفره‌یار */
object SofrehText {
    val Title           = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Bold,   fontSize = 20.sp, color = SofrehColors.Ink)
    val SheetTitle      = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Bold,   fontSize = 18.sp, color = SofrehColors.Ink)
    val Body            = TextStyle(fontFamily = Vazirmatn, fontSize = 12.sp, lineHeight = 22.sp, color = SofrehColors.Muted)
    val Caption         = TextStyle(fontFamily = Vazirmatn, fontSize = 12.sp, color = SofrehColors.Muted)
    val Link            = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Bold,   fontSize = 12.sp, color = SofrehColors.Ink)
    val ErrorMessage    = TextStyle(fontFamily = Vazirmatn, fontSize = 12.sp, color = SofrehColors.Coral)
    val FieldLabel      = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Bold,   fontSize = 12.sp, color = SofrehColors.Ink)
    val FieldInput      = TextStyle(fontFamily = Vazirmatn, fontSize = 14.sp, color = SofrehColors.Ink)
    val FieldPlaceholder= TextStyle(fontFamily = Vazirmatn, fontSize = 14.sp, color = SofrehColors.Muted)
    val Button          = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Bold,   fontSize = 14.sp, color = SofrehColors.Ink)
    val Tab             = TextStyle(fontFamily = Vazirmatn, fontSize = 14.sp)
}
