package com.example.sofrehyar.ui.shopping

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.ui.theme.VazirmatnFontFamily

private val SheetOrange = Color(0xFFF05D0E)
private val SheetText = Color(0xFF2B1A10)
private val SheetMuted = Color(0xFF968A7F)
private val SheetBorder = Color(0xFFE9E4DC)

private val baseUnits = listOf("عدد", "گرم", "کیلوگرم", "لیتر", "بسته", "پیمانه")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddShoppingItemSheet(
    onDismiss: () -> Unit,
    onAdd: (ShoppingItem) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf(baseUnits.first()) }
    var unitMenuOpen by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            containerColor = Color.White,
            contentColor = SheetText,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp, bottom = 4.dp)
                        .width(58.dp)
                        .height(6.dp)
                        .background(
                            color = Color(0xFFE5E0D7),
                            shape = RoundedCornerShape(50)
                        )
                )
            },
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            scrimColor = Color.Black.copy(alpha = 0.28f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 22.dp)
            ) {
                Text(
                    text = "افزودن به لیست خرید",
                    modifier = Modifier.fillMaxWidth(),
                    fontFamily = VazirmatnFontFamily,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = SheetText
                )

                Spacer(Modifier.height(30.dp))

                FieldLabel("نام ماده")

                Spacer(Modifier.height(8.dp))

                ShoppingInput(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "مثلاً گوجه‌فرنگی",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        FieldLabel("واحد")
                        Spacer(Modifier.height(8.dp))
                        ExposedDropdownMenuBox(
                            expanded = unitMenuOpen,
                            onExpandedChange = { unitMenuOpen = it }
                        ) {
                            OutlinedTextField(
                                value = unit,
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                                    .fillMaxWidth()
                                    .height(64.dp),
                                singleLine = true,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.KeyboardArrowDown,
                                        contentDescription = "انتخاب واحد",
                                        tint = SheetMuted
                                    )
                                },
                                textStyle = TextStyle(
                                    fontFamily = VazirmatnFontFamily,
                                    fontSize = 18.sp,
                                    color = SheetText
                                ),
                                shape = RoundedCornerShape(22.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SheetBorder,
                                    unfocusedBorderColor = SheetBorder,
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    cursorColor = SheetOrange
                                )
                            )

                            ExposedDropdownMenu(
                                expanded = unitMenuOpen,
                                onDismissRequest = { unitMenuOpen = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                baseUnits.forEach { u ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = u,
                                                fontFamily = VazirmatnFontFamily,
                                                fontSize = 16.sp,
                                                color = SheetText
                                            )
                                        },
                                        onClick = {
                                            unit = u
                                            unitMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        FieldLabel("مقدار")
                        Spacer(Modifier.height(8.dp))
                        ShoppingInput(
                            value = amount,
                            onValueChange = { amount = it },
                            placeholder = "مثلاً ۵۰۰",
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(Modifier.height(28.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Button(
                        onClick = {
                            val cleanName = name.trim()
                            if (cleanName.isNotEmpty()) {
                                onAdd(
                                    ShoppingItem(
                                        id = System.currentTimeMillis().toString(),
                                        name = cleanName,
                                        amount = listOf(amount.trim(), unit.trim())
                                            .filter { it.isNotEmpty() }
                                            .joinToString(" ")
                                    )
                                )
                                onDismiss()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp),
                        shape = RoundedCornerShape(30.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SheetOrange
                        )
                    ) {
                        Text(
                            "افزودن",
                            fontFamily = VazirmatnFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp),
                        shape = RoundedCornerShape(30.dp),
                        border = BorderStroke(
                            width = 1.5.dp,
                            color = SheetOrange
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = SheetOrange
                        )
                    ) {
                        Text(
                            "لغو",
                            fontFamily = VazirmatnFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        fontFamily = VazirmatnFontFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        color = SheetMuted
    )
}

@Composable
private fun ShoppingInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.height(64.dp),
            singleLine = true,
            placeholder = {
                Text(
                    placeholder,
                    fontFamily = VazirmatnFontFamily,
                    color = SheetMuted
                )
            },
            textStyle = TextStyle(
                fontFamily = VazirmatnFontFamily,
                fontSize = 18.sp,
                color = SheetText
            ),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(22.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SheetBorder,
                unfocusedBorderColor = SheetBorder,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                cursorColor = SheetOrange
            )
        )
    }
}
