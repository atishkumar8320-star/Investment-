package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FinancialCalculators
import com.example.data.model.InvestmentTransaction
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.data.model.UiState
import com.example.ui.components.EmeraldGoldCard
import com.example.ui.components.EmptyVaultState
import com.example.ui.components.ImportantNoticeBanner
import com.example.ui.components.MetricValueText
import com.example.ui.components.StatusPill
import com.example.ui.components.formatFirestoreTimestamp
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralLoss
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.GoldSurface
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintGain
import com.example.ui.theme.SageMutedText
import com.example.ui.theme.WarmIvory

@Composable
fun TransactionsScreen(
    transactionsState: UiState<List<InvestmentTransaction>>,
    onExplorePlans: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf<TransactionType?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val allTx = (transactionsState as? UiState.Success)?.data.orEmpty()
    val filteredTx = remember(allTx, selectedFilter, searchQuery) {
        allTx.filter { tx ->
            val matchesType = selectedFilter == null || tx.typeEnum() == selectedFilter
            val matchesQuery = searchQuery.isBlank() ||
                tx.planName.contains(searchQuery, ignoreCase = true) ||
                tx.note.contains(searchQuery, ignoreCase = true)
            matchesType && matchesQuery
        }
    }

    val totalVolume = allTx.sumOf { it.amountInr }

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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Transaction History",
                        style = MaterialTheme.typography.headlineMedium,
                        color = WarmIvory
                    )
                    StatusPill(
                        text = "${allTx.size} Entries",
                        isGold = true
                    )
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search plan or note...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = LuxuryGold
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LuxuryGold,
                        unfocusedBorderColor = EmeraldBorder,
                        focusedTextColor = WarmIvory,
                        unfocusedTextColor = WarmIvory,
                        focusedPlaceholderColor = SageMutedText,
                        unfocusedPlaceholderColor = SageMutedText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tx_search_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = { selectedFilter = null },
                        label = { Text("All") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LuxuryGold,
                            selectedLabelColor = DeepForestBg,
                            containerColor = DeepForestBg,
                            labelColor = WarmIvory
                        )
                    )
                    TransactionType.entries.forEach { type ->
                        FilterChip(
                            selected = selectedFilter == type,
                            onClick = { selectedFilter = type },
                            label = { Text(type.label) },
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

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    EmeraldGoldCard(highlighted = true) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Total Demo Volume",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SageMutedText
                                )
                                MetricValueText(
                                    value = FinancialCalculators.formatInr(totalVolume),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ChampagneGold
                                )
                            }
                            Text(
                                text = "Showing ${filteredTx.size} of ${allTx.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SageMutedText
                            )
                        }
                    }
                }

                when (transactionsState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = LuxuryGold)
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            EmeraldGoldCard {
                                Text(
                                    text = transactionsState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CoralLoss
                                )
                            }
                        }
                    }
                    is UiState.Success -> {
                        if (filteredTx.isEmpty()) {
                            item {
                                EmptyVaultState(
                                    title = "No Demo Transactions Yet",
                                    subtitle = "Start an investment plan or weekly SIP to view your real-time ledger entries here.",
                                    ctaLabel = "Browse Demo Plans",
                                    onCtaClick = onExplorePlans
                                )
                            }
                        } else {
                            items(filteredTx, key = { it.id }) { tx ->
                                TransactionRowCard(tx = tx)
                            }
                        }
                    }
                }

                item { ImportantNoticeBanner() }
            }
        }
    }
}

@Composable
private fun TransactionRowCard(tx: InvestmentTransaction) {
    val txType = tx.typeEnum()
    val txStatus = tx.statusEnum()
    val isOutflow = txType == TransactionType.WITHDRAWAL
    val icon = when (txType) {
        TransactionType.PLAN_START -> Icons.Filled.ArrowUpward
        TransactionType.WEEKLY_DEPOSIT -> Icons.Filled.EventRepeat
        TransactionType.DEMO_RETURN -> Icons.Filled.TrendingUp
        TransactionType.WITHDRAWAL -> Icons.Filled.ArrowDownward
    }
    val iconBg = when (txType) {
        TransactionType.DEMO_RETURN -> MintContainer
        TransactionType.WITHDRAWAL -> CoralContainer
        else -> GoldSurface
    }
    val iconTint = when (txType) {
        TransactionType.DEMO_RETURN -> MintGain
        TransactionType.WITHDRAWAL -> CoralLoss
        else -> ChampagneGold
    }

    EmeraldGoldCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = txType.label,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${tx.planName} • ${txType.label}",
                    style = MaterialTheme.typography.titleSmall,
                    color = WarmIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (tx.note.isNotBlank()) {
                    Text(
                        text = tx.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = SageMutedText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formatFirestoreTimestamp(tx.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = SageMutedText.copy(alpha = 0.8f)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                MetricValueText(
                    value = "${if (isOutflow) "-" else "+"}${FinancialCalculators.formatInr(tx.amountInr)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isOutflow) CoralLoss else MintGain
                )
                Spacer(modifier = Modifier.height(4.dp))
                StatusPill(
                    text = txStatus.label,
                    isPositive = when (txStatus) {
                        TransactionStatus.COMPLETED -> true
                        TransactionStatus.CANCELLED -> false
                        TransactionStatus.PENDING -> null
                    }
                )
            }
        }
    }
}
