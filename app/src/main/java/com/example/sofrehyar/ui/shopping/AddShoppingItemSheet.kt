package com.example.sofrehyar.ui.shopping

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.presentation.auth.components.GradientButton
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

private val baseUnits = listOf("عدد", "گرم", "کیلوگرم", "لیتر", "بسته", "پیمانه")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddShoppingItemSheet(
    onDismiss: () -> Unit,
    onAdd: (ShoppingItem) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf(baseUnits.first()) }
    var unitMenuOpen by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            containerColor = SofrehColors.Canvas,
            contentColor = SofrehColors.Ink,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp, bottom = 4.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .background(
                            color = SofrehColors.Hairline,
                            shape = CircleShape,
                        ),
                )
            },
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            scrimColor = Color.Black.copy(alpha = 0.3f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = "افزودن به لیست خرید",
                    style = SofrehText.SheetTitle.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                )

                Spacer(Modifier.height(4.dp))

                // Name Field
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "نام ماده", style = SofrehText.FieldLabel)
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("مثلاً گوجه‌فرنگی", style = SofrehText.FieldPlaceholder) },
                        textStyle = SofrehText.FieldInput,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SofrehColors.Rose,
                            unfocusedBorderColor = SofrehColors.Hairline,
                            focusedContainerColor = SofrehColors.Paper,
                            unfocusedContainerColor = SofrehColors.Paper,
                            cursorColor = SofrehColors.Ink,
                        ),
                    )
                }

                // Amount & Unit Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(text = "واحد", style = SofrehText.FieldLabel)
                        ExposedDropdownMenuBox(
                            expanded = unitMenuOpen,
                            onExpandedChange = { unitMenuOpen = it },
                        ) {
                            OutlinedTextField(
                                value = unit,
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                                    .fillMaxWidth(),
                                singleLine = true,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.KeyboardArrowDown,
                                        contentDescription = "انتخاب واحد",
                                        tint = SofrehColors.Muted,
                                    )
                                },
                                textStyle = SofrehText.FieldInput,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SofrehColors.Rose,
                                    unfocusedBorderColor = SofrehColors.Hairline,
                                    focusedContainerColor = SofrehColors.Paper,
                                    unfocusedContainerColor = SofrehColors.Paper,
                                    cursorColor = SofrehColors.Ink,
                                ),
                            )

                            ExposedDropdownMenu(
                                expanded = unitMenuOpen,
                                onDismissRequest = { unitMenuOpen = false },
                                modifier = Modifier.background(SofrehColors.Paper),
                            ) {
                                baseUnits.forEach { u ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = u,
                                                style = SofrehText.FieldInput,
                                            )
                                        },
                                        onClick = {
                                            unit = u
                                            unitMenuOpen = false
                                        },
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(text = "مقدار", style = SofrehText.FieldLabel)
                        OutlinedTextField(
                            value = amount,
                            onValueChange = { amount = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("مثلاً ۵۰۰", style = SofrehText.FieldPlaceholder) },
                            textStyle = SofrehText.FieldInput,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SofrehColors.Rose,
                                unfocusedBorderColor = SofrehColors.Hairline,
                                focusedContainerColor = SofrehColors.Paper,
                                unfocusedContainerColor = SofrehColors.Paper,
                                cursorColor = SofrehColors.Ink,
                            ),
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Actions Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GradientButton(
                        text = "افزودن",
                        icon = Icons.Default.Add,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val cleanName = name.trim()
                            if (cleanName.isNotEmpty()) {
                                onAdd(
                                    ShoppingItem(
                                        id = System.currentTimeMillis().toString(),
                                        name = cleanName,
                                        amount = listOf(amount.trim(), unit.trim())
                                            .filter { it.isNotEmpty() }
                                            .joinToString(" "),
                                    ),
                                )
                                onDismiss()
                            }
                        },
                    )

                    Surface(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "لغو",
                                style = SofrehText.Button.copy(color = SofrehColors.Ink),
                            )
                        }
                    }
                }
            }
        }
    }
}