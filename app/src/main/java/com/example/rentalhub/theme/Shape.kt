package com.example.rentalhub.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val Shapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

// Named shape constants for semantic usage
val CardShape = RoundedCornerShape(16.dp)
val ButtonShape = RoundedCornerShape(12.dp)
val BottomSheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
val CircularShape = CircleShape
val SearchBarShape = RoundedCornerShape(24.dp)
val BadgeShape = RoundedCornerShape(50)
val SmallCardShape = RoundedCornerShape(12.dp)
val BottomBarShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
