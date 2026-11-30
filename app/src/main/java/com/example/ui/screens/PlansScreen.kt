package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import com.example.data.model.InvestmentFrequency
import com.example.data.model.InvestmentPlan
import com.example.data.model.PlanType
import com.example.data.model.UiState
import com.example.data.model.defaultDemoPlans
import com.example.ui.components.EmeraldGoldCard
import com.example.ui.components.ImportantNoticeBanner
import com.example.ui.components.MetricValueText
import com.example.ui.components.PrincipalVsGainBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldCard
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldSurface
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MintGain
import com.example.ui.theme.SageMutedText
import com.example.ui.theme.WarmIvory
import kotlin.math.roundToInt

@Composable
fun PlansScreen(
    plansState: UiState<List<InvestmentPlan>>,
    initialTab: Int = 0,
    isMutating: Boolean,
    onStartPlan: (
        plan: InvestmentPlan,
        principalInr: Double,
        weeklyContributionInr: Double,
        durationMonths: Long,
        frequency: InvestmentFrequency
    ) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    LaunchedEffect(initialTab) {
        selectedTab = initialTab
    }

    val plans = (plansState as? UiState.Success)?.data?.takeIf { it.isNotEmpty() } ?: defaultDemoPlans()
    var planToEnroll by remember { mutableStateOf<InvestmentPlan?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepForestBg),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
        ) {
            // Header + Segmented Switcher
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Investment Plans & Weekly SIP",
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmIvory
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(EmeraldCard)
                        .border(1.dp, EmeraldBorder, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlanTabChip(
                        label = "Investment Plans",
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("plans_tab_catalog")
                    )
                    PlanTabChip(
                        label = "Weekly Options",
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("plans_tab_weekly")
                    )
                }
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(plans, key = { it.id.ifBlank { it.name } }) { plan ->
                        DemoPlanCard(
                            plan = plan,
                            isBusy = isMutating,
                            onSelectPlan = { planToEnroll = plan }
                        )
                    }
                    item { ImportantNoticeBanner() }
                }
            } else {
                WeeklyOptionsView(
                    weeklyTemplatePlan = plans.firstOrNull { it.typeEnum() == PlanType.WEEKLY }
                        ?: plans.first(),
                    isBusy = isMutating,
                    onActivateWeekly = { plan, weeklyAmount, weeks ->
                        val months = (weeks / 4L).coerceAtLeast(1L)
                        onStartPlan(
                            plan,
                            weeklyAmount,
                            weeklyAmount,
                            months,
                            InvestmentFrequency.WEEKLY
                        )
                    }
                )
            }
        }
    }

    planToEnroll?.let { plan ->
        PlanEnrollmentDialog(
            plan = plan,
            onDismiss = { planToEnroll = null },
            onConfirm = { principal, weeklyAmount, months, freq ->
                onStartPlan(plan, principal, weeklyAmount, months, freq)
                planToEnroll = null
            }
        )
    }
}

@Composable
private fun PlanTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) LuxuryGold else EmeraldCard
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) DeepForestBg else SageMutedText,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun DemoPlanCard(
    plan: InvestmentPlan,
    isBusy: Boolean,
    onSelectPlan: () -> Unit
) {
    val isHighlighted = plan.typeEnum() == PlanType.PREMIUM || plan.typeEnum() == PlanType.GROWTH
    val illustrative12Mo = FinancialCalculators.calculateMonthlyReturn(
        principalInr = plan.minAmountInr.toDouble(),
        monthlyRatePct = plan.illustrativeMonthlyRatePct,
        months = plan.durationMonths.toInt(),
        compoundMonthly = true
    )

    EmeraldGoldCard(highlighted = isHighlighted) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isHighlighted) Icons.Filled.WorkspacePremium else Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = if (isHighlighted) ChampagneGold else MintGain,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = plan.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmIvory
                )
            }
            StatusPill(text = plan.tierBadge, isGold = isHighlighted, isPositive = if (!isHighlighted) true else null)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = plan.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = SageMutedText
        )

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Plan Entry", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                MetricValueText(
                    value = FinancialCalculators.formatInr(plan.minAmountInr.toDouble()),
                    style = MaterialTheme.typography.titleLarge,
                    color = ChampagneGold
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Example Rate", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                MetricValueText(
                    value = "${plan.illustrativeMonthlyRatePct}%/mo",
                    style = MaterialTheme.typography.titleMedium,
                    color = MintGain
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${plan.durationMonths}m Est. Value", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                MetricValueText(
                    value = FinancialCalculators.formatInr(illustrative12Mo.maturityValueInr),
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = onSelectPlan,
            enabled = !isBusy,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isHighlighted) LuxuryGold else EmeraldCard,
                contentColor = if (isHighlighted) DeepForestBg else ChampagneGold
            ),
            border = if (!isHighlighted) BorderStroke(1.dp, GoldBorder) else null,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("start_plan_${plan.id}")
        ) {
            Text(
                text = "Start ${plan.name} Demo",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun WeeklyOptionsView(
    weeklyTemplatePlan: InvestmentPlan,
    isBusy: Boolean,
    onActivateWeekly: (InvestmentPlan, Double, Long) -> Unit
) {
    var weeklyAmount by remember { mutableDoubleStateOf(1000.0) }
    var weeksCount by remember { mutableIntStateOf(12) }
    var weeklyRate by remember { mutableDoubleStateOf(weeklyTemplatePlan.illustrativeWeeklyRatePct) }

    val presets = listOf(250.0, 500.0, 1000.0, 2500.0, 5000.0)
    val weekOptions = listOf(4, 8, 12, 26, 52)
    val result = remember(weeklyAmount, weeklyRate, weeksCount) {
        FinancialCalculators.calculateWeeklyPlan(weeklyAmount, weeklyRate, weeksCount)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EmeraldGoldCard(highlighted = true) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.EventRepeat,
                        contentDescription = null,
                        tint = LuxuryGold
                    )
                    Text(
                        text = "Weekly Investment SIP Planner",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmIvory
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Simulate consistent weekly deposits and track illustrative compounding across weeks.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SageMutedText
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text("Weekly Contribution", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { preset ->
                        val selected = weeklyAmount == preset
                        FilterChip(
                            selected = selected,
                            onClick = { weeklyAmount = preset },
                            label = {
                                Text(FinancialCalculators.formatInr(preset))
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LuxuryGold,
                                selectedLabelColor = DeepForestBg,
                                containerColor = DeepForestBg,
                                labelColor = WarmIvory
                            )
                        )
                    }
                }

                Slider(
                    value = weeklyAmount.toFloat(),
                    onValueChange = { weeklyAmount = ((it / 50f).roundToInt() * 50).toDouble() },
                    valueRange = 250f..10000f,
                    colors = SliderDefaults.colors(
                        thumbColor = LuxuryGold,
                        activeTrackColor = LuxuryGold,
                        inactiveTrackColor = EmeraldBorder
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text("Duration (Weeks)", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    weekOptions.forEach { w ->
                        FilterChip(
                            selected = weeksCount == w,
                            onClick = { weeksCount = w },
                            label = { Text("$w Wks") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MintGain,
                                selectedLabelColor = DeepForestBg,
                                containerColor = DeepForestBg,
                                labelColor = WarmIvory
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Illustrative Weekly Rate", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                    Text("${String.format("%.1f", weeklyRate)}% / wk", style = MaterialTheme.typography.labelLarge, color = MintGain)
                }
                Slider(
                    value = weeklyRate.toFloat(),
                    onValueChange = { weeklyRate = (it * 10f).roundToInt() / 10.0 },
                    valueRange = 0.5f..5.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = MintGain,
                        activeTrackColor = MintGain,
                        inactiveTrackColor = EmeraldBorder
                    )
                )
            }
        }

        item {
            EmeraldGoldCard {
                Text(
                    text = "Illustrative $weeksCount-Week Outcome",
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Total Contributed", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                        MetricValueText(
                            value = FinancialCalculators.formatInr(result.totalContributedInr),
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Est. Gain", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                        MetricValueText(
                            value = "+${FinancialCalculators.formatInr(result.estimatedGainInr)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MintGain
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Est. Maturity", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                        MetricValueText(
                            value = FinancialCalculators.formatInr(result.estimatedMaturityInr),
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmIvory
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                PrincipalVsGainBar(
                    principalInr = result.totalContributedInr,
                    gainInr = result.estimatedGainInr
                )

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        onActivateWeekly(
                            weeklyTemplatePlan.copy(
                                illustrativeMonthlyRatePct = FinancialCalculators.roundTwoDecimals(weeklyRate * 4.33)
                            ),
                            weeklyAmount,
                            weeksCount.toLong()
                        )
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LuxuryGold,
                        contentColor = DeepForestBg
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("activate_weekly_plan_button")
                ) {
                    Text(
                        text = "Activate ${FinancialCalculators.formatInr(weeklyAmount)}/wk Demo Plan",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Milestone breakdown preview
        item {
            EmeraldGoldCard {
                Text(
                    text = "Weekly Checkpoint Breakdown",
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory
                )
                Spacer(modifier = Modifier.height(10.dp))
                val checkpoints = result.schedule.filter {
                    it.week == 1 || it.week == weeksCount / 2 || it.week % 4 == 0 || it.week == weeksCount
                }.distinctBy { it.week }

                checkpoints.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Week ${row.week}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ChampagneGold
                        )
                        Text(
                            text = "In: ${FinancialCalculators.formatInr(row.totalContributedInr)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SageMutedText
                        )
                        Text(
                            text = FinancialCalculators.formatInr(row.illustrativeValueInr),
                            style = MaterialTheme.typography.labelLarge,
                            color = MintGain
                        )
                    }
                }
            }
        }

        item { ImportantNoticeBanner() }
    }
}

@Composable
private fun PlanEnrollmentDialog(
    plan: InvestmentPlan,
    onDismiss: () -> Unit,
    onConfirm: (principal: Double, weeklyAmount: Double, months: Long, frequency: InvestmentFrequency) -> Unit
) {
    var amountText by remember { mutableStateOf(plan.minAmountInr.toString()) }
    var selectedFreq by remember {
        mutableStateOf(
            if (plan.typeEnum() == PlanType.WEEKLY) InvestmentFrequency.WEEKLY else InvestmentFrequency.ONE_TIME
        )
    }
    var months by remember { mutableIntStateOf(plan.durationMonths.toInt()) }

    val parsedAmount = amountText.toDoubleOrNull()?.coerceAtLeast(100.0) ?: plan.minAmountInr.toDouble()
    val preview = FinancialCalculators.calculateMonthlyReturn(
        principalInr = parsedAmount,
        monthlyRatePct = plan.illustrativeMonthlyRatePct,
        months = months,
        compoundMonthly = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EmeraldCard,
        titleContentColor = WarmIvory,
        textContentColor = WarmIvory,
        title = {
            Text(
                text = "Start ${plan.name}",
                style = MaterialTheme.typography.headlineMedium,
                color = ChampagneGold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Configure your illustrative demo amount and cadence.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SageMutedText
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() || it == '.' }) {
                            amountText = input
                        }
                    },
                    label = { Text("Demo Principal (₹)") },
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
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Contribution Cadence", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    InvestmentFrequency.entries.forEach { freq ->
                        FilterChip(
                            selected = selectedFreq == freq,
                            onClick = { selectedFreq = freq },
                            label = { Text(freq.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LuxuryGold,
                                selectedLabelColor = DeepForestBg,
                                containerColor = DeepForestBg,
                                labelColor = WarmIvory
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Illustrative Est. (${months}m)", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                    Text(
                        text = FinancialCalculators.formatInr(preview.maturityValueInr),
                        style = MaterialTheme.typography.titleMedium,
                        color = MintGain,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    color = GoldSurface.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, GoldBorder)
                ) {
                    Text(
                        text = "Demo simulation only — no real funds or guaranteed returns.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ChampagneGold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val weeklyContrib = if (selectedFreq == InvestmentFrequency.WEEKLY) parsedAmount else 0.0
                    onConfirm(parsedAmount, weeklyContrib, months.toLong(), selectedFreq)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = LuxuryGold,
                    contentColor = DeepForestBg
                ),
                modifier = Modifier.testTag("confirm_plan_enrollment_button")
            ) {
                Text("Start Demo", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SageMutedText)
            }
        }
    )
}
