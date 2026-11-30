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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.FinancialCalculators
import com.example.data.model.InvestmentPlan
import com.example.data.model.InvestmentPosition
import com.example.data.model.InvestmentStatus
import com.example.data.model.InvestmentTransaction
import com.example.data.model.PlanType
import com.example.data.model.TransactionStatus
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.defaultDemoPlans
import com.example.ui.components.EmeraldGoldCard
import com.example.ui.components.ImportantNoticeBanner
import com.example.ui.components.MetricValueText
import com.example.ui.components.StatusPill
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldCard
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MintGain
import com.example.ui.theme.SageMutedText
import com.example.ui.theme.WarmIvory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    allUsersState: UiState<List<UserProfile>>,
    allInvestmentsState: UiState<List<InvestmentPosition>>,
    allTransactionsState: UiState<List<InvestmentTransaction>>,
    plansState: UiState<List<InvestmentPlan>>,
    isBusy: Boolean,
    onSeedDefaultPlans: () -> Unit,
    onUpsertPlan: (
        planId: String?,
        name: String,
        subtitle: String,
        minAmountInr: Long,
        monthlyRatePct: Double,
        weeklyRatePct: Double,
        durationMonths: Long,
        planType: PlanType,
        tierBadge: String,
        weeklyOptionSupported: Boolean,
        active: Boolean
    ) -> Unit,
    onUpdateTxStatus: (txId: String, status: TransactionStatus, note: String) -> Unit,
    onBack: () -> Unit
) {
    val users = (allUsersState as? UiState.Success)?.data.orEmpty()
    val investments = (allInvestmentsState as? UiState.Success)?.data.orEmpty()
    val transactions = (allTransactionsState as? UiState.Success)?.data.orEmpty()
    val plans = (plansState as? UiState.Success)?.data?.takeIf { it.isNotEmpty() } ?: defaultDemoPlans()

    var selectedSection by remember { mutableIntStateOf(0) }
    var showPlanEditor by remember { mutableStateOf(false) }

    val totalDemoAum = investments.sumOf { it.illustrativeCurrentValueInr }
    val activePositionsCount = investments.count { it.statusEnum() == InvestmentStatus.ACTIVE }

    Scaffold(
        containerColor = DeepForestBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Admin Dashboard",
                        style = MaterialTheme.typography.titleLarge,
                        color = ChampagneGold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ChampagneGold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepForestBg)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DeepForestBg),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // KPI Grid
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        EmeraldGoldCard(highlighted = true, modifier = Modifier.weight(1f)) {
                            Text("Demo AUM", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                            MetricValueText(
                                value = FinancialCalculators.formatInrCompact(totalDemoAum),
                                style = MaterialTheme.typography.headlineMedium,
                                color = ChampagneGold
                            )
                            Text("$activePositionsCount active plans", style = MaterialTheme.typography.labelSmall, color = MintGain)
                        }
                        EmeraldGoldCard(modifier = Modifier.weight(1f)) {
                            Text("Registered Users", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                            MetricValueText(
                                value = users.size.toString(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = WarmIvory
                            )
                            Text("${transactions.size} ledger tx", style = MaterialTheme.typography.labelSmall, color = SageMutedText)
                        }
                    }
                }

                // Section Switcher
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(EmeraldCard)
                            .border(1.dp, EmeraldBorder, RoundedCornerShape(14.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Plans", "Transactions", "Users").forEachIndexed { idx, label ->
                            Surface(
                                onClick = { selectedSection = idx },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("admin_tab_${label.lowercase()}"),
                                shape = RoundedCornerShape(10.dp),
                                color = if (selectedSection == idx) LuxuryGold else EmeraldCard
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selectedSection == idx) DeepForestBg else SageMutedText,
                                        fontWeight = if (selectedSection == idx) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                when (selectedSection) {
                    0 -> {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onSeedDefaultPlans,
                                    enabled = !isBusy,
                                    border = BorderStroke(1.dp, GoldBorder),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("admin_seed_plans_button")
                                ) {
                                    Icon(Icons.Filled.CloudSync, contentDescription = null, tint = ChampagneGold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Sync 4 Defaults", color = ChampagneGold)
                                }
                                Button(
                                    onClick = { showPlanEditor = true },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LuxuryGold,
                                        contentColor = DeepForestBg
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("admin_add_plan_button")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("New Plan", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        items(plans, key = { it.id.ifBlank { it.name } }) { plan ->
                            EmeraldGoldCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(plan.name, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                                        Text(
                                            text = "Entry ${FinancialCalculators.formatInr(plan.minAmountInr.toDouble())} • ${plan.illustrativeMonthlyRatePct}%/mo • ${plan.durationMonths}m",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SageMutedText
                                        )
                                    }
                                    StatusPill(text = plan.tierBadge, isGold = true)
                                }
                            }
                        }
                    }

                    1 -> {
                        if (transactions.isEmpty()) {
                            item {
                                EmeraldGoldCard {
                                    Text("No platform transactions recorded yet.", color = SageMutedText)
                                }
                            }
                        } else {
                            items(transactions, key = { it.id }) { tx ->
                                EmeraldGoldCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${tx.planName} (${tx.typeEnum().label})", style = MaterialTheme.typography.titleSmall, color = WarmIvory)
                                            Text("User: ${tx.userId.take(10)}…", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                                        }
                                        MetricValueText(
                                            value = FinancialCalculators.formatInr(tx.amountInr),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ChampagneGold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TransactionStatus.entries.forEach { st ->
                                            FilterChip(
                                                selected = tx.statusEnum() == st,
                                                onClick = {
                                                    if (tx.statusEnum() != st) {
                                                        onUpdateTxStatus(tx.id, st, tx.note.ifBlank { "Moderated by Admin" })
                                                    }
                                                },
                                                label = { Text(st.label, style = MaterialTheme.typography.labelSmall) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = LuxuryGold,
                                                    selectedLabelColor = DeepForestBg,
                                                    containerColor = DeepForestBg,
                                                    labelColor = WarmIvory
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        if (users.isEmpty()) {
                            item {
                                EmeraldGoldCard {
                                    Text("No registered user profiles yet.", color = SageMutedText)
                                }
                            }
                        } else {
                            items(users, key = { it.userId }) { user ->
                                EmeraldGoldCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(user.displayName, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                                            Text(user.email, style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                                            Text(
                                                text = "Risk: ${user.riskEnum().label} • Weekly Target: ${FinancialCalculators.formatInr(user.weeklyTargetInr.toDouble())}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MintGain
                                            )
                                        }
                                        StatusPill(text = user.role, isGold = user.role == "ADMIN")
                                    }
                                }
                            }
                        }
                    }
                }

                item { ImportantNoticeBanner() }
            }
        }
    }

    if (showPlanEditor) {
        CreateDemoPlanDialog(
            onDismiss = { showPlanEditor = false },
            onSave = { name, subtitle, minAmt, monthlyRate, months ->
                onUpsertPlan(
                    null,
                    name,
                    subtitle,
                    minAmt,
                    monthlyRate,
                    FinancialCalculators.roundTwoDecimals(monthlyRate / 4.33),
                    months,
                    PlanType.CUSTOM,
                    "Custom • ${FinancialCalculators.formatInr(minAmt.toDouble())}",
                    true,
                    true
                )
                showPlanEditor = false
            }
        )
    }
}

@Composable
private fun CreateDemoPlanDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, subtitle: String, minAmountInr: Long, monthlyRatePct: Double, months: Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("Custom illustrative demo wealth tier.") }
    var minAmtText by remember { mutableStateOf("2500") }
    var rateText by remember { mutableStateOf("9.0") }
    var monthsText by remember { mutableStateOf("6") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EmeraldCard,
        title = { Text("Create Demo Plan", color = ChampagneGold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 60) name = it },
                    label = { Text("Plan Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LuxuryGold,
                        unfocusedBorderColor = EmeraldBorder,
                        focusedTextColor = WarmIvory,
                        unfocusedTextColor = WarmIvory
                    )
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { if (it.length <= 160) subtitle = it },
                    label = { Text("Description") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LuxuryGold,
                        unfocusedBorderColor = EmeraldBorder,
                        focusedTextColor = WarmIvory,
                        unfocusedTextColor = WarmIvory
                    )
                )
                OutlinedTextField(
                    value = minAmtText,
                    onValueChange = { if (it.all { c -> c.isDigit() }) minAmtText = it },
                    label = { Text("Min Entry (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LuxuryGold,
                        unfocusedBorderColor = EmeraldBorder,
                        focusedTextColor = WarmIvory,
                        unfocusedTextColor = WarmIvory
                    )
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = rateText,
                        onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) rateText = it },
                        label = { Text("Rate %/mo") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LuxuryGold,
                            unfocusedBorderColor = EmeraldBorder,
                            focusedTextColor = WarmIvory,
                            unfocusedTextColor = WarmIvory
                        )
                    )
                    OutlinedTextField(
                        value = monthsText,
                        onValueChange = { if (it.all { c -> c.isDigit() }) monthsText = it },
                        label = { Text("Months") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LuxuryGold,
                            unfocusedBorderColor = EmeraldBorder,
                            focusedTextColor = WarmIvory,
                            unfocusedTextColor = WarmIvory
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name.trim(),
                        subtitle.trim(),
                        minAmtText.toLongOrNull()?.coerceIn(100L, 10_000_000L) ?: 1000L,
                        rateText.toDoubleOrNull()?.coerceIn(0.5, 50.0) ?: 8.0,
                        monthsText.toLongOrNull()?.coerceIn(1L, 120L) ?: 6L
                    )
                },
                enabled = name.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = DeepForestBg)
            ) {
                Text("Save Plan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SageMutedText)
            }
        }
    )
}
