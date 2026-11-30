package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.FinancialCalculators
import com.example.data.model.InvestmentFrequency
import com.example.data.model.InvestmentPosition
import com.example.data.model.InvestmentStatus
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.EmeraldGoldCard
import com.example.ui.components.EmptyVaultState
import com.example.ui.components.ImportantNoticeBanner
import com.example.ui.components.MetricValueText
import com.example.ui.components.PortfolioGrowthLineChart
import com.example.ui.components.StatusPill
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CoralLoss
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldCard
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldSurface
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MintGain
import com.example.ui.theme.SageMutedText
import com.example.ui.theme.WarmIvory

@Composable
fun DashboardScreen(
    profileState: UiState<UserProfile?>,
    investmentsState: UiState<List<InvestmentPosition>>,
    isAdmin: Boolean,
    isMutating: Boolean,
    onNavigatePlans: () -> Unit,
    onNavigateWeeklyOptions: () -> Unit,
    onNavigateMonthlyCalc: () -> Unit,
    onNavigatePnlCalc: () -> Unit,
    onNavigateReports: () -> Unit,
    onNavigateAdmin: () -> Unit,
    onRecordWeeklyDeposit: (InvestmentPosition) -> Unit,
    onSimulateCycle: (InvestmentPosition) -> Unit,
    onClosePosition: (InvestmentPosition) -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data
    val displayName = profile?.displayName?.takeIf { it.isNotBlank() } ?: "Investor"
    val investments = (investmentsState as? UiState.Success)?.data.orEmpty()
    val activeInvestments = investments.filter { it.statusEnum() == InvestmentStatus.ACTIVE }

    val totalPrincipal = investments.sumOf { it.principalInr }
    val totalCurrentValue = investments.sumOf { it.illustrativeCurrentValueInr }
    val netGain = totalCurrentValue - totalPrincipal
    val netGainPct = if (totalPrincipal > 0.0) (netGain / totalPrincipal) * 100.0 else 0.0

    val projectionPoints = if (totalCurrentValue > 0.0) {
        val avgRate = if (activeInvestments.isNotEmpty()) {
            activeInvestments.map { it.illustrativeMonthlyRatePct }.average() / 100.0
        } else 0.08
        List(6) { idx ->
            totalCurrentValue * Math.pow(1.0 + avgRate, idx.toDouble())
        }
    } else {
        listOf(1000.0, 1080.0, 1170.0, 1265.0, 1370.0, 1485.0)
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Greeting Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Good day, $displayName",
                            style = MaterialTheme.typography.headlineMedium,
                            color = WarmIvory,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Illustrative Wealth Planner",
                            style = MaterialTheme.typography.bodySmall,
                            color = SageMutedText
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isAdmin) {
                            Surface(
                                onClick = onNavigateAdmin,
                                shape = RoundedCornerShape(50),
                                color = GoldSurface,
                                border = BorderStroke(1.dp, GoldBorder),
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("dashboard_admin_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AdminPanelSettings,
                                        contentDescription = "Admin",
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Admin",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChampagneGold
                                    )
                                }
                            }
                        }
                        Surface(
                            onClick = onNavigateReports,
                            shape = CircleShape,
                            color = EmeraldCard,
                            border = BorderStroke(1.dp, EmeraldBorder),
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("dashboard_reports_icon_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Assessment,
                                    contentDescription = "Investment Reports",
                                    tint = LuxuryGold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Hero Portfolio Summary Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, GoldBorder, RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_wealth_hero),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(0.32f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        EmeraldCard.copy(alpha = 0.92f),
                                        DeepForestBg.copy(alpha = 0.95f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ILLUSTRATIVE PORTFOLIO VALUE",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold
                            )
                            StatusPill(
                                text = "${activeInvestments.size} Active Plans",
                                isGold = true
                            )
                        }

                        MetricValueText(
                            value = FinancialCalculators.formatInr(totalCurrentValue),
                            style = MaterialTheme.typography.displayLarge,
                            color = WarmIvory
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Demo Principal",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SageMutedText
                                )
                                MetricValueText(
                                    value = FinancialCalculators.formatInr(totalPrincipal),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneGold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Illustrative Gain",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SageMutedText
                                )
                                MetricValueText(
                                    value = "${if (netGain >= 0) "+" else ""}${FinancialCalculators.formatInr(netGain)} (${String.format("%.1f", netGainPct)}%)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (netGain >= 0) MintGain else CoralLoss
                                )
                            }
                        }
                    }
                }
            }

            // Quick Actions Grid (2 rows x 2 or 3 columns)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Quick Actions",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmIvory
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionButton(
                            icon = Icons.Filled.TrendingUp,
                            title = "Demo Plans",
                            subtitle = "From ₹500",
                            onClick = onNavigatePlans,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("qa_plans")
                        )
                        QuickActionButton(
                            icon = Icons.Filled.EventRepeat,
                            title = "Weekly SIP",
                            subtitle = "Auto Planner",
                            onClick = onNavigateWeeklyOptions,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("qa_weekly")
                        )
                        QuickActionButton(
                            icon = Icons.Filled.CalendarMonth,
                            title = "Monthly Calc",
                            subtitle = "Returns",
                            onClick = onNavigateMonthlyCalc,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("qa_monthly_calc")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionButton(
                            icon = Icons.Filled.CompareArrows,
                            title = "P&L Calc",
                            subtitle = "ROI & Break-even",
                            onClick = onNavigatePnlCalc,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("qa_pnl_calc")
                        )
                        QuickActionButton(
                            icon = Icons.Filled.Assessment,
                            title = "Reports",
                            subtitle = "Charts & Share",
                            onClick = onNavigateReports,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("qa_reports")
                        )
                        if (isAdmin) {
                            QuickActionButton(
                                icon = Icons.Filled.AdminPanelSettings,
                                title = "Admin",
                                subtitle = "Oversight",
                                onClick = onNavigateAdmin,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("qa_admin")
                            )
                        }
                    }
                }
            }

            // Illustrative Trajectory Chart
            item {
                EmeraldGoldCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "6-Month Illustrative Trajectory",
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmIvory
                            )
                            Text(
                                text = if (totalCurrentValue > 0.0) {
                                    "Projected from your active portfolio mix"
                                } else {
                                    "Example growth curve on a ₹1,000 demo plan"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = SageMutedText
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.AutoGraph,
                            contentDescription = null,
                            tint = LuxuryGold
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    PortfolioGrowthLineChart(
                        points = projectionPoints,
                        labels = listOf("Now", "M1", "M2", "M3", "M4", "M5")
                    )
                }
            }

            // Active Positions Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your Demo Positions",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmIvory
                    )
                    if (isMutating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = LuxuryGold,
                            strokeWidth = 2.dp
                        )
                    }
                }
            }

            when (investmentsState) {
                is UiState.Loading -> {
                    item {
                        EmeraldGoldCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = LuxuryGold,
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = "Syncing your illustrative portfolio...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SageMutedText
                                )
                            }
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        EmeraldGoldCard {
                            Text(
                                text = investmentsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CoralLoss
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    if (investments.isEmpty()) {
                        item {
                            EmptyVaultState(
                                title = "Start Your First Demo Plan",
                                subtitle = "Pick from Starter (₹500), Weekly (₹1,000), Growth (₹5,000), or Premium (₹10,000) to track illustrative scenarios.",
                                ctaLabel = "Explore Investment Plans",
                                onCtaClick = onNavigatePlans
                            )
                        }
                    } else {
                        items(investments, key = { it.id }) { pos ->
                            PositionCard(
                                position = pos,
                                isBusy = isMutating,
                                onWeeklyDeposit = { onRecordWeeklyDeposit(pos) },
                                onSimulateCycle = { onSimulateCycle(pos) },
                                onClose = { onClosePosition(pos) }
                            )
                        }
                    }
                }
            }

            item {
                ImportantNoticeBanner()
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    EmeraldGoldCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = LuxuryGold,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = WarmIvory,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = SageMutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PositionCard(
    position: InvestmentPosition,
    isBusy: Boolean,
    onWeeklyDeposit: () -> Unit,
    onSimulateCycle: () -> Unit,
    onClose: () -> Unit
) {
    val isActive = position.statusEnum() == InvestmentStatus.ACTIVE
    val isWeekly = position.frequencyEnum() == InvestmentFrequency.WEEKLY
    val profit = position.illustrativeProfitInr

    EmeraldGoldCard(highlighted = isActive) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = position.planName,
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory
                )
                Text(
                    text = "${position.frequencyEnum().label} • ${position.illustrativeMonthlyRatePct}%/mo example • ${position.cyclesCompleted} cycles",
                    style = MaterialTheme.typography.bodySmall,
                    color = SageMutedText
                )
            }
            StatusPill(
                text = position.statusEnum().label,
                isPositive = if (isActive) true else null
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Invested", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                MetricValueText(
                    value = FinancialCalculators.formatInr(position.principalInr),
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Demo Value", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                MetricValueText(
                    value = FinancialCalculators.formatInr(position.illustrativeCurrentValueInr),
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Est. Gain", style = MaterialTheme.typography.bodySmall, color = SageMutedText)
                MetricValueText(
                    value = "+${FinancialCalculators.formatInr(profit.coerceAtLeast(0.0))}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MintGain
                )
            }
        }

        if (isActive) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isWeekly && position.weeklyContributionInr > 0.0) {
                    Button(
                        onClick = onWeeklyDeposit,
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LuxuryGold,
                            contentColor = DeepForestBg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("weekly_deposit_${position.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddCircleOutline,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "+${FinancialCalculators.formatInr(position.weeklyContributionInr)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                } else {
                    Button(
                        onClick = onSimulateCycle,
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LuxuryGold,
                            contentColor = DeepForestBg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("simulate_cycle_${position.id}")
                    ) {
                        Text(
                            text = "Simulate Cycle",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                OutlinedButton(
                    onClick = onClose,
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, EmeraldBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("close_position_${position.id}")
                ) {
                    Text(
                        text = "Close",
                        style = MaterialTheme.typography.labelMedium,
                        color = SageMutedText
                    )
                }
            }
        }
    }
}
