package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.FinancialCalculators
import com.example.data.model.InvestmentPosition
import com.example.data.model.InvestmentTransaction
import com.example.data.model.PlanType
import com.example.data.model.UiState
import com.example.ui.components.AllocationDonutChart
import com.example.ui.components.AllocationSlice
import com.example.ui.components.EmeraldGoldCard
import com.example.ui.components.EmptyVaultState
import com.example.ui.components.ImportantNoticeBanner
import com.example.ui.components.MetricValueText
import com.example.ui.components.PortfolioGrowthLineChart
import com.example.ui.components.StatusPill
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MintGain
import com.example.ui.theme.SageMutedText
import com.example.ui.theme.WarmIvory
import kotlin.math.pow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    investmentsState: UiState<List<InvestmentPosition>>,
    transactionsState: UiState<List<InvestmentTransaction>>,
    onBack: () -> Unit,
    onExplorePlans: () -> Unit
) {
    val context = LocalContext.current
    val investments = (investmentsState as? UiState.Success)?.data.orEmpty()
    val transactions = (transactionsState as? UiState.Success)?.data.orEmpty()

    val totalPrincipal = investments.sumOf { it.principalInr }
    val totalValue = investments.sumOf { it.illustrativeCurrentValueInr }
    val netGain = totalValue - totalPrincipal
    val roiPct = if (totalPrincipal > 0.0) (netGain / totalPrincipal) * 100.0 else 0.0

    val sliceColors = mapOf(
        PlanType.STARTER to MintGain,
        PlanType.WEEKLY to LuxuryGold,
        PlanType.GROWTH to EmeraldBright,
        PlanType.PREMIUM to ChampagneGold,
        PlanType.CUSTOM to BurnishedGold
    )
    val slices = investments
        .groupBy { it.typeEnum() }
        .map { (type, list) ->
            AllocationSlice(
                label = type.label,
                amountInr = list.sumOf { it.illustrativeCurrentValueInr },
                color = sliceColors[type] ?: LuxuryGold
            )
        }
        .sortedByDescending { it.amountInr }

    val avgRate = if (investments.isNotEmpty()) {
        investments.map { it.illustrativeMonthlyRatePct }.average() / 100.0
    } else 0.08
    val baseVal = totalValue.coerceAtLeast(1000.0)
    val sixMonthCurve = List(6) { idx -> baseVal * (1.0 + avgRate).pow(idx.toDouble()) }

    Scaffold(
        containerColor = DeepForestBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Investment Reports",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmIvory
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("reports_back_button")) {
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
                item {
                    EmeraldGoldCard(highlighted = true) {
                        Text(
                            text = "PORTFOLIO SUMMARY",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Invested", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                                MetricValueText(
                                    value = FinancialCalculators.formatInr(totalPrincipal),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ChampagneGold
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Demo Value", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                                MetricValueText(
                                    value = FinancialCalculators.formatInr(totalValue),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = WarmIvory
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Net Gain", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                                MetricValueText(
                                    value = "${String.format("%.1f", roiPct)}%",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MintGain
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "${investments.size} positions • ${transactions.size} ledger transactions",
                            style = MaterialTheme.typography.bodySmall,
                            color = SageMutedText
                        )
                    }
                }

                item {
                    EmeraldGoldCard {
                        Text(
                            text = "Plan Tier Allocation",
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmIvory
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        AllocationDonutChart(
                            slices = slices,
                            centerTitle = FinancialCalculators.formatInrCompact(totalValue),
                            centerSubtitle = "Demo Total"
                        )
                    }
                }

                item {
                    EmeraldGoldCard {
                        Text(
                            text = "6-Month Illustrative Outlook",
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmIvory
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        PortfolioGrowthLineChart(
                            points = sixMonthCurve,
                            labels = listOf("Now", "M1", "M2", "M3", "M4", "M5")
                        )
                    }
                }

                if (investments.isEmpty()) {
                    item {
                        EmptyVaultState(
                            title = "No Report Data Yet",
                            subtitle = "Add a demo investment plan to populate your plan-by-plan performance breakdown.",
                            ctaLabel = "Start a Demo Plan",
                            onCtaClick = onExplorePlans
                        )
                    }
                } else {
                    item {
                        Text(
                            text = "Position Performance Breakdown",
                            style = MaterialTheme.typography.titleLarge,
                            color = WarmIvory
                        )
                    }
                    items(investments, key = { it.id }) { pos ->
                        EmeraldGoldCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pos.planName, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                                    Text(
                                        text = "Principal ${FinancialCalculators.formatInr(pos.principalInr)} • ${pos.cyclesCompleted} cycles",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SageMutedText
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    MetricValueText(
                                        value = FinancialCalculators.formatInr(pos.illustrativeCurrentValueInr),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ChampagneGold
                                    )
                                    StatusPill(
                                        text = "+${String.format("%.1f", pos.illustrativeProfitPct)}%",
                                        isPositive = true
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            val summary = buildString {
                                appendLine("Invest Money — Illustrative Portfolio Report")
                                appendLine("------------------------------------------")
                                appendLine("Total Demo Principal: ${FinancialCalculators.formatInr(totalPrincipal)}")
                                appendLine("Illustrative Current Value: ${FinancialCalculators.formatInr(totalValue)}")
                                appendLine("Illustrative Net Gain: ${FinancialCalculators.formatInr(netGain)} (${String.format("%.1f", roiPct)}%)")
                                appendLine("Positions: ${investments.size} | Transactions: ${transactions.size}")
                                appendLine()
                                investments.forEach { p ->
                                    appendLine("- ${p.planName} (${p.statusEnum().label}): ${FinancialCalculators.formatInr(p.illustrativeCurrentValueInr)}")
                                }
                                appendLine()
                                appendLine("Important Notice: All investment figures and returns are illustrative examples only. No guaranteed returns or actual investment services are offered by this demo application.")
                            }
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Invest Money Demo Report")
                                putExtra(Intent.EXTRA_TEXT, summary)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Demo Report"))
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LuxuryGold,
                            contentColor = DeepForestBg
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("share_report_button")
                    ) {
                        Icon(imageVector = Icons.Filled.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Share Summary Report",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                item { ImportantNoticeBanner() }
            }
        }
    }
}
