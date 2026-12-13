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
    val GreenDark  = Color(0xFFC2410C)   // نارنجی تیره
    val Green      = Color(0xFFF05D0E)   // نارنجی اصلی برند
    val GreenText  = Color(0xFF9A3412)   // برای متن روی پس‌زمینه روشن
    val Mint       = Color(0xFFFFEDD5)   // پس‌زمینه ملایم
    val Peach      = Color(0xFFFED7AA)   // بدون تغییر
    val Border     = Color(0xFFFED7AA)   // بوردر ملایم
    val TextMuted  = Color(0xFF78716C)
    val TextBody   = Color(0xFF1C1917)
    val TextField  = Color(0xFF1C1917)
    val Error      = Color(0xFFB42318)
}

val Vazirmatn = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)

val BrandGradient = Brush.linearGradient(listOf(SofrehColors.Green, SofrehColors.GreenDark))

/** همه‌ی استایل‌های متن در یک جا، تا در کامپوننت‌ها TextStyle تکراری ننویسیم. */
object SofrehText {
    val Title           = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Bold,   fontSize = 28.sp, color = SofrehColors.GreenText)
    val SheetTitle      = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Bold,   fontSize = 20.sp, color = SofrehColors.GreenText)
    val Body            = TextStyle(fontFamily = Vazirmatn, fontSize = 14.sp, lineHeight = 24.sp, color = SofrehColors.TextBody)
    val Caption         = TextStyle(fontFamily = Vazirmatn, fontSize = 12.sp, color = SofrehColors.TextMuted)
    val Link            = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Medium, fontSize = 13.sp, color = SofrehColors.GreenText)
    val ErrorMessage    = TextStyle(fontFamily = Vazirmatn, fontSize = 13.sp, color = SofrehColors.Error)
    val FieldInput      = TextStyle(fontFamily = Vazirmatn, fontSize = 15.sp, color = SofrehColors.TextField)
    val FieldPlaceholder= TextStyle(fontFamily = Vazirmatn, fontSize = 15.sp, color = SofrehColors.TextMuted)
    val Button          = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Bold,   fontSize = 16.sp, color = Color.White)
    val Tab             = TextStyle(fontFamily = Vazirmatn, fontSize = 15.sp)
}
