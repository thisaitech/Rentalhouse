package com.example.rentalhub.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.rentalhub.theme.DarkSlate
import com.example.rentalhub.theme.SlateLight
import com.example.rentalhub.theme.Teal
import com.example.rentalhub.ui.theme.UiDimens

val AppTextFieldShape = RoundedCornerShape(UiDimens.buttonRadius)

@Composable
fun appTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    disabledTextColor = Color.White.copy(alpha = 0.5f),
    focusedBorderColor = Teal,
    unfocusedBorderColor = SlateLight.copy(alpha = 0.55f),
    disabledBorderColor = DarkSlate,
    focusedLabelColor = Teal,
    unfocusedLabelColor = Color.White.copy(alpha = 0.65f),
    cursorColor = Teal,
    focusedContainerColor = DarkSlate.copy(alpha = 0.35f),
    unfocusedContainerColor = DarkSlate.copy(alpha = 0.2f)
)
