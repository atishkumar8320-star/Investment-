package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import com.example.ui.components.EmeraldGoldCard
import com.example.ui.components.ImportantNoticeBanner
import com.example.ui.components.MetricValueText
import com.example.ui.components.PrincipalVsGainBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CoralLoss
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldCard
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MintGain
import com.example.ui.theme.SageMutedText
import com.example.ui.theme.WarmIvory
import kotlin.math.roundToInt

@Composable
fun CalculatorsScreen(
    initialTab: Int = 0
) {
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    LaunchedEffect(initialTab) {
        selectedTab = initialTab
    }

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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Financial Calculators",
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
                    CalcModeTab(
                        label = "Monthly Return",
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_tab_monthly")
                    )
                    CalcModeTab(
                        label = "Profit & Loss",
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_tab_pnl")
                    )
                }
            }

            if (selectedTab == 0) {
                MonthlyReturnCalculatorView()
            } else {
                ProfitLossCalculatorView()
            }
        }
    }
}

@Composable
private fun CalcModeTab(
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
private fun MonthlyReturnCalculatorView() {
    var principalText by remember { mutableStateOf("5000") }
    var monthlyRatePct by remember { mutableDoubleStateOf(8.0) }
    var durationMonths by remember { mutableIntStateOf(12) }
    var compoundMonthly by remember { mutableStateOf(true) }

    val principal = principalText.toDoubleOrNull()?.coerceIn(100.0, 10_000_000.0) ?: 5000.0
    val result = remember(principal, monthlyRatePct, durationMonths, compoundMonthly) {
        FinancialCalculators.calculateMonthlyReturn(
            principalInr = principal,
            monthlyRatePct = monthlyRatePct,
            months = durationMonths,
            compoundMonthly = compoundMonthly
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EmeraldGoldCard(highlighted = true) {
                Text(
                    text = "Monthly Return Calculator",
                    style = MaterialTheme.typography.titleLarge,
                    color = ChampagneGold
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = principalText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() || it == '.' }) {
                            principalText = input
                        }
                    },
                    label = { Text("Principal Amount (₹)") },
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
                        .testTag("monthly_principal_input")
                )

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(500, 1000, 5000, 10000, 25000).forEach { chipAmt ->
                        FilterChip(
                            selected = principal.toInt() == chipAmt,
                            onClick = { principalText = chipAmt.toString() },
                            label = { Text(FinancialCalculators.formatInr(chipAmt.toDouble())) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LuxuryGold,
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
                    Text("Illustrative Monthly Rate", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                    Text("${String.format("%.1f", monthlyRatePct)}% / mo", style = MaterialTheme.typography.labelLarge, color = MintGain)
                }
                Slider(
                    value = monthlyRatePct.toFloat(),
                    onValueChange = { monthlyRatePct = (it * 10f).roundToInt() / 10.0 },
                    valueRange = 1.0f..20.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = LuxuryGold,
                        activeTrackColor = LuxuryGold,
                        inactiveTrackColor = EmeraldBorder
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Horizon", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                    Text("$durationMonths Months", style = MaterialTheme.typography.labelLarge, color = WarmIvory)
                }
                Slider(
                    value = durationMonths.toFloat(),
                    onValueChange = { durationMonths = it.roundToInt().coerceIn(1, 60) },
                    valueRange = 1f..60f,
                    colors = SliderDefaults.colors(
                        thumbColor = MintGain,
                        activeTrackColor = MintGain,
                        inactiveTrackColor = EmeraldBorder
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Monthly Compounding", style = MaterialTheme.typography.titleSmall, color = WarmIvory)
                        Text(
                            text = if (compoundMonthly) "Reinvests illustrative gain monthly" else "Simple flat monthly rate",
                            style = MaterialTheme.typography.bodySmall,
                            color = SageMutedText
                        )
                    }
                    Switch(
                        checked = compoundMonthly,
                        onCheckedChange = { compoundMonthly = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DeepForestBg,
                            checkedTrackColor = LuxuryGold
                        )
                    )
                }
            }
        }

        item {
            EmeraldGoldCard {
                Text(
                    text = "Illustrative Projection",
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Avg. Monthly Return", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                        MetricValueText(
                            value = FinancialCalculators.formatInr(result.illustrativeMonthlyReturnInr),
                            style = MaterialTheme.typography.titleLarge,
                            color = MintGain
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Est. Maturity Value", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                        MetricValueText(
                            value = FinancialCalculators.formatInr(result.maturityValueInr),
                            style = MaterialTheme.typography.titleLarge,
                            color = ChampagneGold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                PrincipalVsGainBar(
                    principalInr = result.principalInr,
                    gainInr = result.totalIllustrativeGainInr
                )
            }
        }

        item {
            EmeraldGoldCard {
                Text(
                    text = "Month-by-Month Schedule (Sample)",
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory
                )
                Spacer(modifier = Modifier.height(8.dp))
                val previewRows = if (result.schedule.size <= 6) {
                    result.schedule
                } else {
                    listOf(
                        result.schedule.first(),
                        result.schedule[result.schedule.size / 3],
                        result.schedule[(result.schedule.size * 2) / 3],
                        result.schedule.last()
                    ).distinctBy { it.month }
                }

                previewRows.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Month ${row.month}", style = MaterialTheme.typography.bodyMedium, color = ChampagneGold)
                        Text("+${FinancialCalculators.formatInr(row.monthlyGainInr)}", style = MaterialTheme.typography.bodySmall, color = MintGain)
                        Text(FinancialCalculators.formatInr(row.closingBalanceInr), style = MaterialTheme.typography.labelLarge, color = WarmIvory)
                    }
                }
            }
        }

        item { ImportantNoticeBanner() }
    }
}

@Composable
private fun ProfitLossCalculatorView() {
    var buyPriceText by remember { mutableStateOf("5000") }
    var sellPriceText by remember { mutableStateOf("6250") }
    var unitsText by remember { mutableStateOf("1") }
    var holdingMonths by remember { mutableIntStateOf(6) }
    var feePct by remember { mutableDoubleStateOf(0.5) }

    val buyPrice = buyPriceText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val sellPrice = sellPriceText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val units = unitsText.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 1.0

    val pnl = remember(buyPrice, sellPrice, units, holdingMonths, feePct) {
        FinancialCalculators.calculateProfitLoss(
            buyPriceInr = buyPrice,
            sellPriceInr = sellPrice,
            units = units,
            holdingMonths = holdingMonths,
            feePct = feePct
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EmeraldGoldCard(highlighted = true) {
                Text(
                    text = "Profit & Loss Calculator",
                    style = MaterialTheme.typography.titleLarge,
                    color = ChampagneGold
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = buyPriceText,
                        onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) buyPriceText = it },
                        label = { Text("Buy / Entry (₹)") },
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
                            .weight(1f)
                            .testTag("pnl_buy_input")
                    )
                    OutlinedTextField(
                        value = sellPriceText,
                        onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) sellPriceText = it },
                        label = { Text("Sell / Exit (₹)") },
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
                            .weight(1f)
                            .testTag("pnl_sell_input")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = unitsText,
                    onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) unitsText = it },
                    label = { Text("Units / Lots") },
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

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Holding Period", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                    Text("$holdingMonths Months", style = MaterialTheme.typography.labelLarge, color = WarmIvory)
                }
                Slider(
                    value = holdingMonths.toFloat(),
                    onValueChange = { holdingMonths = it.roundToInt().coerceIn(1, 60) },
                    valueRange = 1f..60f,
                    colors = SliderDefaults.colors(
                        thumbColor = LuxuryGold,
                        activeTrackColor = LuxuryGold,
                        inactiveTrackColor = EmeraldBorder
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Illustrative Fee / Slippage", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                    Text("${String.format("%.1f", feePct)}%", style = MaterialTheme.typography.labelLarge, color = SageMutedText)
                }
                Slider(
                    value = feePct.toFloat(),
                    onValueChange = { feePct = (it * 10f).roundToInt() / 10.0 },
                    valueRange = 0f..5.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = ChampagneGold,
                        activeTrackColor = ChampagneGold,
                        inactiveTrackColor = EmeraldBorder
                    )
                )
            }
        }

        item {
            EmeraldGoldCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Net P&L Summary", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                    StatusPill(
                        text = if (pnl.profitState) "NET PROFIT" else "NET LOSS",
                        isPositive = pnl.profitState
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                MetricValueText(
                    value = "${if (pnl.netProfitLossInr >= 0) "+" else "-"}${FinancialCalculators.formatInr(kotlin.math.abs(pnl.netProfitLossInr), includeDecimals = true)}",
                    style = MaterialTheme.typography.displayMedium,
                    color = if (pnl.profitState) MintGain else CoralLoss
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Cost Basis", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                        MetricValueText(
                            value = FinancialCalculators.formatInr(pnl.totalCostBasisInr),
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Net ROI", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                        MetricValueText(
                            value = "${String.format("%.1f", pnl.roiPct)}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (pnl.profitState) MintGain else CoralLoss
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Break-Even", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                        MetricValueText(
                            value = FinancialCalculators.formatInr(pnl.breakEvenValueInr),
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmIvory
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                PrincipalVsGainBar(
                    principalInr = pnl.totalCostBasisInr,
                    gainInr = pnl.netProfitLossInr,
                    isLoss = !pnl.profitState
                )
            }
        }

        item { ImportantNoticeBanner() }
    }
}
