package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.RiskProfile
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.EmeraldGoldCard
import com.example.ui.components.ImportantNoticeBanner
import com.example.ui.components.StatusPill
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CoralLoss
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldCardElevated
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.SageMutedText
import com.example.ui.theme.WarmIvory

@Composable
fun ProfileScreen(
    profileState: UiState<UserProfile?>,
    fallbackName: String,
    fallbackEmail: String,
    fallbackPhotoUrl: String?,
    isAdmin: Boolean,
    isMutating: Boolean,
    onSaveProfile: (
        displayName: String,
        riskProfile: RiskProfile,
        weeklyTargetInr: Long,
        weeklyReminderEnabled: Boolean
    ) -> Unit,
    onOpenReports: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data
    var displayName by remember { mutableStateOf(fallbackName) }
    var riskProfile by remember { mutableStateOf(RiskProfile.BALANCED) }
    var weeklyTargetText by remember { mutableStateOf("1000") }
    var weeklyReminder by remember { mutableStateOf(true) }

    LaunchedEffect(profile) {
        if (profile != null) {
            displayName = profile.displayName.ifBlank { fallbackName }
            riskProfile = profile.riskEnum()
            weeklyTargetText = profile.weeklyTargetInr.toString()
            weeklyReminder = profile.weeklyReminderEnabled
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepForestBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Investor Profile",
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmIvory
                )
            }

            // Account Header Card
            item {
                EmeraldGoldCard(highlighted = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val photo = profile?.photoUrl ?: fallbackPhotoUrl
                        if (!photo.isNullOrBlank()) {
                            AsyncImage(
                                model = photo,
                                contentDescription = "Profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, LuxuryGold, CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldCardElevated)
                                    .border(1.5.dp, LuxuryGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = "Profile",
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayName.ifBlank { "Investor" },
                                style = MaterialTheme.typography.titleLarge,
                                color = WarmIvory
                            )
                            Text(
                                text = profile?.email?.ifBlank { fallbackEmail } ?: fallbackEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = SageMutedText
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            StatusPill(
                                text = if (isAdmin) "VERIFIED ADMIN" else "DEMO MEMBER",
                                isGold = isAdmin,
                                isPositive = if (!isAdmin) true else null
                            )
                        }
                    }
                }
            }

            // Reports & Admin Navigation Cards
            item {
                EmeraldGoldCard(
                    onClick = onOpenReports,
                    modifier = Modifier.testTag("profile_open_reports")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Assessment,
                                contentDescription = null,
                                tint = LuxuryGold,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Investment Reports & Analytics",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = WarmIvory
                                )
                                Text(
                                    text = "Allocation charts, 6-month outlook & shareable summary",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SageMutedText
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open Reports",
                            tint = ChampagneGold
                        )
                    }
                }
            }

            if (isAdmin) {
                item {
                    EmeraldGoldCard(
                        highlighted = true,
                        onClick = onOpenAdmin,
                        modifier = Modifier.testTag("profile_open_admin")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Admin Dashboard",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ChampagneGold
                                    )
                                    Text(
                                        text = "Manage demo plans, users, and transaction ledger",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SageMutedText
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Open Admin Dashboard",
                                tint = ChampagneGold
                            )
                        }
                    }
                }
            }

            // Preferences Form
            item {
                EmeraldGoldCard {
                    Text(
                        text = "Planning Preferences",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmIvory
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { if (it.length <= 60) displayName = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LuxuryGold,
                            unfocusedBorderColor = EmeraldBorder,
                            focusedTextColor = WarmIvory,
                            unfocusedTextColor = WarmIvory,
                            focusedLabelColor = ChampagneGold,
                            unfocusedLabelColor = SageMutedText
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = weeklyTargetText,
                        onValueChange = { if (it.all { c -> c.isDigit() }) weeklyTargetText = it },
                        label = { Text("Weekly Savings Target (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LuxuryGold,
                            unfocusedBorderColor = EmeraldBorder,
                            focusedTextColor = WarmIvory,
                            unfocusedTextColor = WarmIvory,
                            focusedLabelColor = ChampagneGold,
                            unfocusedLabelColor = SageMutedText
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_weekly_target_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Illustrative Risk Appetite", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RiskProfile.entries.forEach { rp ->
                            FilterChip(
                                selected = riskProfile == rp,
                                onClick = { riskProfile = rp },
                                label = { Text(rp.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = LuxuryGold,
                                    selectedLabelColor = DeepForestBg,
                                    containerColor = DeepForestBg,
                                    labelColor = WarmIvory
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Weekly SIP Tracker Reminders", style = MaterialTheme.typography.titleSmall, color = WarmIvory)
                            Text("Track weekly habit milestones in your dashboard", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                        }
                        Switch(
                            checked = weeklyReminder,
                            onCheckedChange = { weeklyReminder = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = DeepForestBg,
                                checkedTrackColor = LuxuryGold
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            val target = weeklyTargetText.toLongOrNull()?.coerceIn(0L, 10_000_000L) ?: 1000L
                            onSaveProfile(displayName, riskProfile, target, weeklyReminder)
                        },
                        enabled = !isMutating && displayName.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LuxuryGold,
                            contentColor = DeepForestBg
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_profile_button")
                    ) {
                        Text(
                            text = if (isMutating) "Saving..." else "Save Preferences",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Sign Out
            item {
                OutlinedButton(
                    onClick = onSignOut,
                    border = BorderStroke(1.dp, CoralLoss.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = null,
                        tint = CoralLoss
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sign Out",
                        style = MaterialTheme.typography.labelLarge,
                        color = CoralLoss,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item { ImportantNoticeBanner() }
        }
    }
}
