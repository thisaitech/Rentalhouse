package com.example.rentalhub.ui.admin.utility

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import com.example.rentalhub.domain.model.EbUtility
import com.example.rentalhub.domain.model.WaterUtility
import com.example.rentalhub.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtilityManagementScreen(
    onAddUtility: () -> Unit,
    viewModel: UtilityViewModel = hiltViewModel()
) {
    val ebUtilities by viewModel.ebUtilities.collectAsState()
    val waterUtilities by viewModel.waterUtilities.collectAsState()
    
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Electricity (EB)", "Water")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Utilities Management", color = TextPrimary, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddUtility, containerColor = Teal) {
                Icon(Icons.Default.Add, contentDescription = "Add Utility", tint = Color.White)
            }
        },
        containerColor = DarkNavy
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = DarkNavy,
                contentColor = Teal
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, color = if (selectedTab == index) Teal else TextMuted) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectedTab == 0) {
                    items(ebUtilities) { eb ->
                        EbUtilityCard(eb)
                    }
                } else {
                    items(waterUtilities) { water ->
                        WaterUtilityCard(water)
                    }
                }
            }
        }
    }
}

@Composable
fun EbUtilityCard(ebUtility: EbUtility) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "EB Service No: ${ebUtility.ebServiceNumber}", color = Teal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Consumer: ${ebUtility.consumerName}", color = TextPrimary, fontSize = 14.sp)
            Text(text = "Property ID: ${ebUtility.propertyIdRef}", color = TextMuted, fontSize = 12.sp)
        }
    }
}

@Composable
fun WaterUtilityCard(waterUtility: WaterUtility) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Water Conn No: ${waterUtility.waterConnectionNumber}", color = Blue, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Consumer: ${waterUtility.consumerName}", color = TextPrimary, fontSize = 14.sp)
            Text(text = "Property ID: ${waterUtility.propertyIdRef}", color = TextMuted, fontSize = 12.sp)
        }
    }
}
