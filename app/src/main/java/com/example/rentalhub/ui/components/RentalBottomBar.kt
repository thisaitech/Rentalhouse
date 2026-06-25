package com.example.rentalhub.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.rentalhub.theme.*

private data class BottomNavTab(
    val icon: ImageVector,
    val label: String,
    val color: Color
)

@Composable
fun RentalBottomBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    isAdmin: Boolean
) {
    val tabs = if (isAdmin) {
        listOf(
            BottomNavTab(Icons.Default.Dashboard, "Home", BlueLight),
            BottomNavTab(Icons.Default.HomeWork, "Property", Amber),
            BottomNavTab(Icons.Default.People, "Tenants", PurpleLight),
            BottomNavTab(Icons.Default.Receipt, "Payments", Green),
            BottomNavTab(Icons.Default.Analytics, "Reports", Pink)
        )
    } else {
        listOf(
            BottomNavTab(Icons.Default.Dashboard, "Home", BlueLight),
            BottomNavTab(Icons.Default.WaterDrop, "Utilities", TealLight),
            BottomNavTab(Icons.Default.Payment, "Pay", Green),
            BottomNavTab(Icons.Default.History, "History", Amber)
        )
    }

    NavigationBar(
        modifier = Modifier.shadow(12.dp, BottomBarShape),
        containerColor = DarkNavy,
        contentColor = TextMuted,
        tonalElevation = 0.dp
    ) {
        tabs.forEachIndexed { index, tab ->
            val selected = selectedTab == index
            val iconTint = if (selected) tab.color else tab.color.copy(alpha = 0.55f)

            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = iconTint
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip,
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                selected = selected,
                onClick = { onTabSelected(index) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = tab.color,
                    selectedTextColor = tab.color,
                    unselectedIconColor = tab.color.copy(alpha = 0.55f),
                    unselectedTextColor = TextMuted,
                    indicatorColor = tab.color.copy(alpha = 0.18f)
                )
            )
        }
    }
}
