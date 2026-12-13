package com.example.sofrehyar.ui.recipe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.OutdoorGrill
import androidx.compose.material.icons.outlined.SoupKitchen
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.core.util.toFa

private val RecipePageBackground = Color(0xFFFAF7F1)
private val RecipeCardBackground = Color.White
private val RecipeOrange = Color(0xFFB85A24)
private val RecipeText = Color(0xFF28231F)
private val RecipeMutedText = Color(0xFF655B54)

private data class RecipeStep(
    val number: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val numberColor: Color,
    val iconColor: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    recipe: SuggestedRecipe,
    onBackClick: () -> Unit,
    onShareClick: () -> Unit = {},
    onDownloadPdf: () -> Unit = {}
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val steps = recipeStepsFor(recipe)

        Scaffold(
            containerColor = RecipePageBackground,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "دستور پخت کامل",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            color = RecipeText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "بازگشت",
                                tint = RecipeText
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onShareClick) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "اشتراک‌گذاری",
                                tint = RecipeText
                            )
                        }
                        IconButton(onClick = onDownloadPdf) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = "دریافت PDF",
                                tint = RecipeText
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = RecipePageBackground
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFFFE9DD)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.OutdoorGrill,
                                contentDescription = null,
                                tint = RecipeOrange,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(22.dp)
                            )
                        }
                        Text(
                            text = "مراحل پخت پیوسته",
                            color = RecipeText,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFF0EEE7)
                    ) {
                        Text(
                            text = "${steps.size.toFa()} مرحله",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            color = RecipeMutedText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                steps.forEach { step ->
                    RecipeStepCard(step = step)
                }
            }
        }
    }
}

@Composable
private fun RecipeStepCard(step: RecipeStep) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = RecipeCardBackground),
        border = BorderStroke(1.dp, Color(0xFFF0EBE4)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = CircleShape,
                    color = step.numberColor
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = step.number,
                            color = RecipeText,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = step.title,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Start,
                    color = RecipeText,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Icon(
                    imageVector = step.icon,
                    contentDescription = null,
                    tint = step.iconColor,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = step.description,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start,
                color = RecipeMutedText,
                fontSize = 17.sp,
                lineHeight = 30.sp
            )
        }
    }
}

private fun recipeStepsFor(recipe: SuggestedRecipe): List<RecipeStep> {
    val rawSteps = recipe.steps.ifEmpty {
        listOf(
            "مواد لازم برای تهیه «${recipe.title}» را آماده و به اندازه‌های مناسب خرد کنید.",
            "مواد را طبق ترتیب پخت به قابلمه یا تابه اضافه کنید و با حرارت مناسب بپزید.",
            "پس از پخت کامل، غذا را در ظرف مناسب بکشید و گرم سرو کنید."
        )
    }

    return rawSteps.mapIndexed { index, stepText ->
        val isLast = index == rawSteps.lastIndex
        val icon = when {
            index == 0 -> Icons.Outlined.SoupKitchen
            isLast -> Icons.Outlined.CheckCircle
            else -> Icons.Outlined.LocalFireDepartment
        }
        RecipeStep(
            number = (index + 1).toFa(),
            title = "مرحله ${(index + 1).toFa()}",
            description = stepText,
            icon = icon,
            numberColor = if (isLast) Color(0xFF9AF28F) else Color(0xFFFFDED2),
            iconColor = if (isLast) Color(0xFF287A45) else RecipeOrange
        )
    }
}
