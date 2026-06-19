package com.example.rentalhub.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.example.rentalhub.theme.DarkNavy
import com.example.rentalhub.theme.Teal

@Composable
fun RentalBottomBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    isAdmin: Boolean
) {
    NavigationBar(
        containerColor = DarkNavy,
        contentColor = Teal
    ) {
        if (isAdmin) {
            NavigationBarItem(
                icon = { Icon(Icons.Default.Dashboard, contentDescription = "Home") },
                label = { Text("Home") },
                selected = selectedTab == 0,
                onClick = { onTabSelected(0) }
            )
            NavigationBarItem(
                icon = { Icon(Icons.Default.HomeWork, contentDescription = "Properties") },
                label = { Text("Properties") },
                selected = selectedTab == 1,
                onClick = { onTabSelected(1) }
            )
            NavigationBarItem(
                icon = { Icon(Icons.Default.People, contentDescription = "Tenants") },
                label = { Text("Tenants") },
                selected = selectedTab == 2,
                onClick = { onTabSelected(2) }
            )
            NavigationBarItem(
                icon = { Icon(Icons.Default.Receipt, contentDescription = "Payments") },
                label = { Text("Payments") },
                selected = selectedTab == 3,
                onClick = { onTabSelected(3) }
            )
            NavigationBarItem(
                icon = { Icon(Icons.Default.Analytics, contentDescription = "Reports") },
                label = { Text("Reports") },
                selected = selectedTab == 4,
                onClick = { onTabSelected(4) }
            )
        } else {
            NavigationBarItem(
                icon = { Icon(Icons.Default.Dashboard, contentDescription = "Home") },
                label = { Text("Home") },
                selected = selectedTab == 0,
                onClick = { onTabSelected(0) }
            )
            NavigationBarItem(
                icon = { Icon(Icons.Default.WaterDrop, contentDescription = "Utilities") },
                label = { Text("Utilities") },
                selected = selectedTab == 1,
                onClick = { onTabSelected(1) }
            )
            NavigationBarItem(
                icon = { Icon(Icons.Default.Payment, contentDescription = "Pay") },
                label = { Text("Pay") },
                selected = selectedTab == 2,
                onClick = { onTabSelected(2) }
            )
            NavigationBarItem(
                icon = { Icon(Icons.Default.History, contentDescription = "History") },
                label = { Text("History") },
                selected = selectedTab == 3,
                onClick = { onTabSelected(3) }
            )
        }
    }
}
