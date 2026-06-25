package com.example.rentalhub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rentalhub.theme.Blue
import com.example.rentalhub.theme.ButtonShape
import com.example.rentalhub.theme.Teal
import com.example.rentalhub.ui.theme.pressScaleEffect

@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    gradientColors: List<Color> = listOf(Teal, Blue),
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val alpha = if (enabled) 1f else 0.5f

    Box(
        modifier = modifier
            .shadow(10.dp, ButtonShape, ambientColor = gradientColors.first().copy(alpha = 0.25f))
            .pressScaleEffect(interactionSource, enabled)
            .clip(ButtonShape)
            .background(Brush.horizontalGradient(gradientColors.map { it.copy(alpha = alpha) }))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(PaddingValues(vertical = 15.dp, horizontal = 24.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = alpha),
            fontWeight = FontWeight.SemiBold
        )
    }
}
