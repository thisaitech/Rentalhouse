package com.example.rentalhub.ui.customer.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.rentalhub.theme.*
import com.example.rentalhub.ui.components.AppBackTopBar
import com.example.rentalhub.ui.components.AppTextFieldShape
import com.example.rentalhub.ui.components.GradientButton
import com.example.rentalhub.ui.components.LogoutButton
import com.example.rentalhub.ui.components.appTextFieldColors
import com.example.rentalhub.ui.theme.SlideUpFadeIn
import com.example.rentalhub.ui.theme.UiDimens
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerProfileScreen(
    customerId: Long,
    onBack: () -> Unit,
    onLogout: () -> Unit = {},
    viewModel: CustomerProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    LaunchedEffect(customerId) {
        viewModel.load(customerId)
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.onProfileImageSelected(uri)
    }

    val textFieldColors = appTextFieldColors()

    Scaffold(
        topBar = {
            AppBackTopBar(title = "My Profile", onBack = onBack)
        },
        containerColor = DarkNavy
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Teal)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = UiDimens.screenHorizontal, vertical = UiDimens.screenVertical)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SlideUpFadeIn(index = 0) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clickable {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(DarkSlate)
                            .border(2.dp, Teal, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState.profileImagePath != null) {
                            AsyncImage(
                                model = File(uiState.profileImagePath!!),
                                contentDescription = "Profile photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(56.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Teal)
                            .border(2.dp, DarkNavy, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add photo",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = "Tap photo to add or change",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 8.dp, bottom = 20.dp)
                )
            }

            SlideUpFadeIn(index = 1) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    shape = CardShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(UiDimens.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(UiDimens.itemSpacing)
                    ) {
                        Text(
                            "Account Details",
                            style = MaterialTheme.typography.titleSmall,
                            color = Teal,
                            fontWeight = FontWeight.SemiBold
                        )

                        ProfileInfoRow("Username", uiState.user?.username.orEmpty())
                        ProfileInfoRow("Role", "Tenant")
                        uiState.user?.createdAt?.let { createdAt ->
                            ProfileInfoRow("Member Since", dateFormat.format(Date(createdAt)))
                        }

                        HorizontalDivider(color = SurfaceBorder)

                        Text(
                            "Personal Details",
                            style = MaterialTheme.typography.titleSmall,
                            color = Teal,
                            fontWeight = FontWeight.SemiBold
                        )

                        OutlinedTextField(
                            value = uiState.displayName,
                            onValueChange = viewModel::onDisplayNameChange,
                            label = { Text("Full Name") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = textFieldColors,
                            shape = AppTextFieldShape,
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = uiState.email,
                            onValueChange = viewModel::onEmailChange,
                            label = { Text("Email") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = textFieldColors,
                            shape = AppTextFieldShape,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )
                        OutlinedTextField(
                            value = uiState.phone,
                            onValueChange = viewModel::onPhoneChange,
                            label = { Text("Mobile Number") },
                            placeholder = { Text("10-digit mobile number") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = textFieldColors,
                            shape = AppTextFieldShape,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            isError = uiState.phoneError != null,
                            supportingText = uiState.phoneError?.let { error ->
                                { Text(error, color = Red) }
                            }
                        )

                        uiState.customer?.address?.takeIf { it.isNotBlank() }?.let { address ->
                            ProfileInfoRow("Address", address)
                        }
                        uiState.customer?.occupation?.takeIf { it.isNotBlank() }?.let { occupation ->
                            ProfileInfoRow("Occupation", occupation)
                        }
                        uiState.customer?.emergencyContact?.takeIf { it.isNotBlank() }?.let { contact ->
                            ProfileInfoRow("Emergency Contact", contact)
                        }
                    }
                }
            }

            uiState.property?.let { property ->
                Spacer(modifier = Modifier.height(UiDimens.itemSpacing))
                SlideUpFadeIn(index = 2) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        shape = CardShape,
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(UiDimens.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(UiDimens.itemSpacing)
                        ) {
                            Text(
                                "Rental Details",
                                style = MaterialTheme.typography.titleSmall,
                                color = Teal,
                                fontWeight = FontWeight.SemiBold
                            )
                            ProfileInfoRow("Property", property.name)
                            ProfileInfoRow("Address", property.address)
                            uiState.rentalMapping?.let { rental ->
                                ProfileInfoRow("Monthly Rent", "₹${rental.monthlyRent}")
                                ProfileInfoRow(
                                    "Due Day",
                                    if (rental.dueDay >= 28) "End of each month"
                                    else "${rental.dueDay} of each month"
                                )
                                ProfileInfoRow("Lease Start", dateFormat.format(Date(rental.rentStartDate)))
                                rental.leaseEndDate?.let { endDate ->
                                    ProfileInfoRow("Lease End", dateFormat.format(Date(endDate)))
                                }
                            }
                        }
                    }
                }
            }

            if (uiState.saveMessage != null) {
                Text(
                    text = uiState.saveMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = Teal,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            Spacer(modifier = Modifier.height(UiDimens.itemSpacing))

            GradientButton(
                text = if (uiState.isSaving) "Saving..." else "Save Profile",
                onClick = viewModel::saveProfile,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isSaving
            )

            Spacer(modifier = Modifier.height(UiDimens.sectionSpacing))

            LogoutButton(onLogout = onLogout)

            Spacer(modifier = Modifier.height(UiDimens.screenVertical))
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f).padding(start = 16.dp)
        )
    }
}
