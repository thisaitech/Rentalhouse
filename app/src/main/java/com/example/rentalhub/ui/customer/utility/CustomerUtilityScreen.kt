package com.example.rentalhub.ui.customer.utility

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.rentalhub.theme.DarkNavy
import com.example.rentalhub.ui.components.AppTopBar
import com.example.rentalhub.ui.components.EmptyStateView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerUtilityScreen(userId: Long) {
    Scaffold(
        topBar = {
            AppTopBar(title = "Utilities")
        },
        containerColor = DarkNavy
    ) { padding ->
        EmptyStateView(
            icon = Icons.Outlined.Build,
            title = "Utilities Coming Soon",
            description = "Your electricity and water utility details will appear here once configured by your owner.",
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        )
    }
}
