package com.example.sofrehyar.ui.recipe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val StateBackground = Color(0xFFFAF7F1)
private val StateBorder = Color(0xFFEFEAE3)
private val StateTileBackground = Color(0xFFFFEBDD)
private val StateTitle = Color(0xFF1C1917)
private val StateMessage = Color(0xFF57534E)

/** خطا / نتیجه‌ی ناموفق: «این بار نشد» */
@Composable
fun SuggestionErrorContent(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    message: String = "کمی طول کشید و جواب نگرفتم. اینترنتت رو چک کن و دوباره امتحان کن."
) {
    StateMessageCard(
        emoji = "🫤",
        title = "این بار نشد",
        message = message,
        buttonText = "دوباره امتحان کن",
        onButtonClick = onRetry,
        modifier = modifier
    )
}

/** انبار خالی: «انبارت خالیه» */
@Composable
fun SuggestionEmptyPantryContent(
    onGoToPantry: () -> Unit,
    modifier: Modifier = Modifier
) {
    StateMessageCard(
        emoji = "🧺",
        title = "انبارت خالیه",
        message = "اول چند تا ماده اضافه کن تا بتونم برات غذا پیشنهاد بدم.",
        buttonText = "رفتن به انبار",
        onButtonClick = onGoToPantry,
        modifier = modifier
    )
}

@Composable
private fun StateMessageCard(
    emoji: String,
    title: String,
    message: String,
    buttonText: String,
    onButtonClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StateBackground)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(36.dp),
            color = Color.White,
            border = BorderStroke(1.dp, StateBorder),
            shadowElevation = 1.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 340.dp)
                    .padding(horizontal = 28.dp, vertical = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(StateTileBackground),
                    contentAlignment = Alignment.Center
                ) {
                    CenteredEmoji(emoji = emoji, size = 42.sp)
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    text = title,
                    color = StateTitle,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = message,
                    color = StateMessage,
                    fontSize = 14.sp,
                    lineHeight = 26.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(28.dp))

                Button(
                    onClick = onButtonClick,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryOrange,   // نارنجی تم (RecipeSelectionScreen.kt)
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = buttonText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

/**
 * ایموجی دقیقاً وسط کادر؛ Text معمولی به‌خاطر پدینگ بالا/پایین فونت کمی پایین‌تر می‌افتد،
 * پس ارتفاع خط را برابر اندازه‌ی فونت می‌گیریم و پدینگ اضافه را حذف می‌کنیم.
 */
@Composable
internal fun CenteredEmoji(emoji: String, size: TextUnit) {
    Text(
        text = emoji,
        fontSize = size,
        textAlign = TextAlign.Center,
        style = TextStyle(
            lineHeight = size,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.Both
            )
        )
    )
}