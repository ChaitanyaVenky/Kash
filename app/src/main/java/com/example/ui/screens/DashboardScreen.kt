package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CommitmentKind
import com.example.data.LinkedSourceType
import com.example.data.PendingSuggestion
import com.example.data.SuggestionType
import com.example.data.TransactionCategory
import com.example.data.TransactionRecord
import com.example.data.TransactionType
import com.example.ui.CategorySpendSummary
import com.example.ui.CommitmentUiItem
import com.example.ui.DailySpendPoint
import com.example.ui.MainUiState
import com.example.ui.SourceFilter
import com.example.ui.TransactionTypeFilter
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.VaultBrandMark
import com.example.ui.components.VaultCard
import com.example.ui.components.VaultIconBadge
import com.example.ui.components.VaultOutlineButton
import com.example.ui.components.VaultPillChip
import com.example.ui.components.VaultPrimaryButton
import com.example.ui.components.VaultProgressBar
import com.example.ui.components.VaultSquareIconButton
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryContainerColor
import com.example.ui.components.vaultHardShadow
import com.example.ui.components.vaultTextFieldColors
import com.example.ui.theme.MonoMicroLabelStyle
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.VaultTheme
import com.example.util.Formatters

private enum class AnalyticsTab(val label: String) {
    CATEGORIES("Categories"),
    TREND("14d Trend")
}

@Composable
fun DashboardScreen(
    state: MainUiState,
    onSearchQueryChange: (String) -> Unit,
    onTypeFilterChange: (TransactionTypeFilter) -> Unit,
    onSourceFilterChange: (SourceFilter) -> Unit,
    onCategoryFilterChange: (TransactionCategory?) -> Unit,
    onConfirmSalary: (Long) -> Unit,
    onConfirmRecurring: (Long, CommitmentKind) -> Unit,
    onDismissSuggestion: (Long) -> Unit,
    onSyncLocalSms: () -> Unit,
    onDismissSmsSyncMessage: () -> Unit,
    onAddTransactionClick: () -> Unit,
    onTransactionClick: (TransactionRecord) -> Unit,
    onQuickCategorize: (TransactionRecord, TransactionCategory) -> Unit = { _, _ -> },
    onNavigateToAccounts: () -> Unit,
    onNavigateToCommitments: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.canvas,
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            VaultFab(
                icon = Icons.Filled.Add,
                contentDescription = "Add Entry",
                onClick = onAddTransactionClick,
                modifier = Modifier.testTag("add_transaction_fab")
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Brand Header — Kash (Stitch Obsidian Mint)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            VaultBrandMark(size = 36.dp)
                            Text(
                                text = "Kash",
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.ink
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(colors.brandSoft)
                                    .border(BorderStroke(1.dp, colors.brand.copy(alpha = 0.3f)), RoundedCornerShape(50))
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = "Offline Safe",
                                    tint = colors.brand,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "OFFLINE SAFE",
                                    style = MonoMicroLabelStyle.copy(fontSize = 9.sp),
                                    color = colors.brand
                                )
                            }

                            if (state.hasSmsPermission) {
                                if (state.isSyncingSms) {
                                    Box(
                                        modifier = Modifier.size(38.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = colors.brand
                                        )
                                    }
                                } else {
                                    VaultSquareIconButton(
                                        icon = Icons.Filled.Sync,
                                        contentDescription = "Refresh Ledger",
                                        onClick = onSyncLocalSms,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .testTag("sync_local_sms_button")
                                    )
                                }
                            }
                        }
                    }
                }

                // 1. Hero Net Worth Card (Stitch Obsidian Mint with ambient glow)
                item {
                    HeroLedgerCard(
                        netBankBalance = state.totalNetBankBalance,
                        payCycleLabel = state.payCycleLabel,
                        monthlyIncome = state.monthlyIncome,
                        monthlySpend = state.monthlySpend,
                        availableCreditLimit = state.totalAvailableCreditLimit,
                        actualCreditLimit = state.totalActualCreditLimit,
                        cardsCount = state.creditCards.size,
                        nextDue = state.upcomingDues.firstOrNull(),
                        upcomingDuesCount = state.upcomingDues.size,
                        upcomingDuesTotal = state.upcomingDues.sumOf { it.commitment.amount },
                        onAccountsClick = onNavigateToAccounts,
                        onCommitmentsClick = onNavigateToCommitments
                    )
                }

                // Subtle dismissible sync status feedback (only shown when new items arrive or manual sync)
                if (!state.smsSyncMessage.isNullOrBlank()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.brandSoft)
                                .border(BorderStroke(1.25.dp, colors.brand.copy(alpha = 0.6f)), RoundedCornerShape(10.dp))
                                .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = state.smsSyncMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.brandInk,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onDismissSmsSyncMessage,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Dismiss",
                                    tint = colors.brandInk,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // 2. Spend Analytics Graph Card (Category Bars + 14-Day Trend Line Chart)
                item {
                    SpendAnalyticsCard(
                        payCycleLabel = state.payCycleLabel,
                        categoryBreakdown = state.categoryBreakdown,
                        dailySpendPoints = state.dailySpendPoints,
                        selectedCategory = state.categoryFilter,
                        onSelectCategory = onCategoryFilterChange
                    )
                }

                // 3. Paycheck Cycle Cashflow Card
                item {
                    MonthlyCashflowCard(
                        payCycleLabel = state.payCycleLabel,
                        salaryCycleDay = state.salaryCycleDay,
                        monthlyIncome = state.monthlyIncome,
                        monthlySpend = state.monthlySpend,
                        availableCredit = state.totalAvailableCreditLimit,
                        actualCredit = state.totalActualCreditLimit
                    )
                }

                // 4. Pending Suggestions
                items(state.pendingSuggestions, key = { "suggestion_${it.id}" }) { suggestion ->
                    PendingSuggestionBanner(
                        suggestion = suggestion,
                        onConfirmSalary = { onConfirmSalary(suggestion.id) },
                        onConfirmRecurring = { kind -> onConfirmRecurring(suggestion.id, kind) },
                        onDismiss = { onDismissSuggestion(suggestion.id) }
                    )
                }

                // 4b. Quick-Categorize Prompt for Uncategorized Auto-Captured Transactions
                if (state.uncategorizedTransactions.isNotEmpty()) {
                    item {
                        UncategorizedPromptCard(
                            transactions = state.uncategorizedTransactions,
                            onCategorize = onQuickCategorize,
                            onOpenEditor = onTransactionClick
                        )
                    }
                }

                // 5. Upcoming EMIs & Subscriptions (within 7 days)
                if (state.upcomingDues.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(
                                title = "Upcoming Dues",
                                subtitle = "DUE WITHIN 7 DAYS",
                                trailing = {
                                    TextButton(onClick = onNavigateToCommitments) {
                                        Text(
                                            text = "ALL",
                                            style = MonoMicroLabelStyle,
                                            color = colors.brand
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            tint = colors.brand,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            )
                            state.upcomingDues.forEach { item ->
                                UpcomingDueBannerCard(item = item)
                            }
                        }
                    }
                }

                // 6. Transaction History Feed + Search + Type/Category/Account Filters
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "Transactions",
                            subtitle = "${state.filteredTransactions.size} OF ${state.allTransactions.size} ENTRIES · TAP TO RE-CATEGORIZE"
                        )

                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = {
                                Text(
                                    "Search subscription, merchant, category...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkMuted
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "Search transactions",
                                    tint = colors.inkMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                if (state.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchQueryChange("") }) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Clear search",
                                            tint = colors.inkMuted
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = vaultTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("transaction_search_input")
                        )

                        // Type + Active Category Filters
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TransactionTypeFilter.entries.forEach { filter ->
                                VaultPillChip(
                                    label = filter.label,
                                    selected = state.typeFilter == filter,
                                    onClick = { onTypeFilterChange(filter) },
                                    modifier = Modifier.testTag("filter_type_${filter.name.lowercase()}")
                                )
                            }
                            if (state.categoryFilter != null) {
                                VaultPillChip(
                                    label = "${state.categoryFilter.shortLabel} ✕",
                                    selected = true,
                                    onClick = { onCategoryFilterChange(null) }
                                )
                            }
                        }

                        // Category Filter Strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                TransactionCategory.FOOD,
                                TransactionCategory.ENTERTAINMENT,
                                TransactionCategory.SUBSCRIPTION,
                                TransactionCategory.EMI,
                                TransactionCategory.TRAVEL,
                                TransactionCategory.SHOPPING,
                                TransactionCategory.BILLS,
                                TransactionCategory.HEALTH,
                                TransactionCategory.INVESTMENT,
                                TransactionCategory.SALARY
                            ).forEach { cat ->
                                VaultPillChip(
                                    label = cat.shortLabel,
                                    selected = state.categoryFilter == cat,
                                    onClick = { onCategoryFilterChange(cat) }
                                )
                            }
                        }

                        // Source Account / Card Filters
                        if (state.bankAccounts.isNotEmpty() || state.creditCards.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                VaultPillChip(
                                    label = "All accounts",
                                    selected = state.sourceFilter is SourceFilter.All,
                                    onClick = { onSourceFilterChange(SourceFilter.All) }
                                )
                                state.bankAccounts.forEach { bank ->
                                    val selected = (state.sourceFilter as? SourceFilter.Bank)?.accountId == bank.id
                                    VaultPillChip(
                                        label = "${bank.nickname} · ••${bank.last4Digits}",
                                        selected = selected,
                                        leadingIcon = Icons.Filled.AccountBalance,
                                        onClick = {
                                            onSourceFilterChange(
                                                SourceFilter.Bank(bank.id, bank.bankName)
                                            )
                                        }
                                    )
                                }
                                state.creditCards.forEach { card ->
                                    val selected = (state.sourceFilter as? SourceFilter.Card)?.cardId == card.id
                                    VaultPillChip(
                                        label = "${card.cardName} · ••${card.last4Digits}",
                                        selected = selected,
                                        leadingIcon = Icons.Filled.CreditCard,
                                        onClick = {
                                            onSourceFilterChange(
                                                SourceFilter.Card(card.id, card.cardName)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Transaction History List or Clean Empty State
                if (state.filteredTransactions.isEmpty()) {
                    item {
                        EmptyTransactionsCard(
                            hasAnyAccounts = state.bankAccounts.isNotEmpty() || state.creditCards.isNotEmpty(),
                            hasActiveFilters = state.searchQuery.isNotBlank() ||
                                state.typeFilter != TransactionTypeFilter.ALL ||
                                state.sourceFilter !is SourceFilter.All ||
                                state.categoryFilter != null,
                            onAddAccount = onNavigateToAccounts,
                            onAddManual = onAddTransactionClick
                        )
                    }
                } else {
                    items(state.filteredTransactions, key = { "tx_${it.id}" }) { tx ->
                        TransactionItemCard(
                            transaction = tx,
                            onClick = { onTransactionClick(tx) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpendAnalyticsCard(
    payCycleLabel: String,
    categoryBreakdown: List<CategorySpendSummary>,
    dailySpendPoints: List<DailySpendPoint>,
    selectedCategory: TransactionCategory?,
    onSelectCategory: (TransactionCategory?) -> Unit
) {
    val colors = VaultTheme.colors
    var activeTab by remember { mutableStateOf(AnalyticsTab.CATEGORIES) }

    VaultCard(
        modifier = Modifier.fillMaxWidth(),
        shadowOffset = 2.5.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Spending overview",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                if (payCycleLabel.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = payCycleLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.brand
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AnalyticsTab.entries.forEach { tab ->
                    VaultPillChip(
                        label = tab.label,
                        selected = activeTab == tab,
                        onClick = { activeTab = tab }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (activeTab == AnalyticsTab.CATEGORIES) {
            if (categoryBreakdown.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.well)
                        .border(BorderStroke(1.dp, colors.hairline), RoundedCornerShape(10.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No expenses in this cycle yet. Spending by Food, Travel, EMI & Subscriptions will graph here automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkMuted
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    categoryBreakdown.take(6).forEach { item ->
                        val accent = categoryAccentColor(item.category)
                        val isSelected = selectedCategory == item.category
                        val pctInt = (item.percentage * 100).toInt().coerceIn(1, 100)

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) colors.brandSoft else Color.Transparent)
                                .clickable { onSelectCategory(item.category) }
                                .padding(vertical = 4.dp, horizontal = if (isSelected) 6.dp else 0.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(accent)
                                    )
                                    Text(
                                        text = item.category.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.ink
                                    )
                                    Text(
                                        text = "$pctInt%",
                                        style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                                        color = colors.inkMuted
                                    )
                                }
                                Text(
                                    text = Formatters.formatInr(item.totalAmount, showDecimals = false),
                                    style = MonoTabularStyle.copy(fontSize = 14.sp),
                                    color = colors.ink
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(colors.well)
                                    .border(BorderStroke(1.dp, colors.border.copy(alpha = 0.7f)), RoundedCornerShape(5.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(item.percentage.coerceAtLeast(0.03f))
                                        .fillMaxHeight()
                                        .background(accent)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // 14-Day Daily Spend Line & Area Chart (Droplert Screen 3 inspired)
            val maxAmount = dailySpendPoints.maxOfOrNull { it.amount } ?: 0.0
            val avgAmount = if (dailySpendPoints.isNotEmpty()) {
                dailySpendPoints.sumOf { it.amount } / dailySpendPoints.size
            } else 0.0

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.well)
                    .border(BorderStroke(1.25.dp, colors.border), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                if (maxAmount <= 0.0 || dailySpendPoints.size < 2) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "14-day daily spend curve will appear as transactions are logged.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkMuted
                        )
                    }
                } else {
                    val lineColor = colors.brand
                    val fillColor = colors.brand.copy(alpha = 0.22f)
                    val avgLineColor = colors.positive
                    val dotColor = colors.positive

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val stepX = w / (dailySpendPoints.size - 1).coerceAtLeast(1)
                        val maxVal = maxAmount.toFloat()

                        // Dashed average spend line
                        val avgY = h - ((avgAmount.toFloat() / maxVal) * h * 0.85f) - h * 0.06f
                        drawLine(
                            color = avgLineColor.copy(alpha = 0.75f),
                            start = Offset(0f, avgY),
                            end = Offset(w, avgY),
                            strokeWidth = 2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                        )

                        val points = dailySpendPoints.mapIndexed { idx, pt ->
                            val x = idx * stepX
                            val y = h - ((pt.amount.toFloat() / maxVal) * h * 0.85f) - h * 0.06f
                            Offset(x, y)
                        }

                        val linePath = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            for (i in 1 until points.size) {
                                val prev = points[i - 1]
                                val curr = points[i]
                                val midX = (prev.x + curr.x) / 2f
                                cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                            }
                        }

                        val fillPath = Path().apply {
                            addPath(linePath)
                            lineTo(points.last().x, h)
                            lineTo(points.first().x, h)
                            close()
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(fillColor, Color.Transparent)
                            )
                        )

                        drawPath(
                            path = linePath,
                            color = lineColor,
                            style = Stroke(
                                width = 4.5f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )

                        points.forEach { pt ->
                            if (pt.y < h - h * 0.08f) {
                                drawCircle(
                                    color = dotColor,
                                    radius = 5.5f,
                                    center = pt
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "AVG / DAY · ${Formatters.formatCompactInr(avgAmount)}",
                    style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                    color = colors.positive
                )
                Text(
                    text = "PEAK · ${Formatters.formatCompactInr(maxAmount)}",
                    style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                    color = colors.inkMuted
                )
            }
        }
    }
}

@Composable
fun VaultFab(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    Box(
        modifier = modifier
            .size(56.dp)
            .shadow(
                elevation = if (colors.isDark) 4.dp else 10.dp,
                shape = CircleShape,
                ambientColor = colors.brand.copy(alpha = 0.28f),
                spotColor = colors.brand.copy(alpha = 0.32f)
            )
            .clip(CircleShape)
            .background(colors.pillActiveBg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = colors.pillActiveText,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun HeroLedgerCard(
    netBankBalance: Double,
    payCycleLabel: String,
    monthlyIncome: Double,
    monthlySpend: Double,
    availableCreditLimit: Double,
    actualCreditLimit: Double,
    cardsCount: Int,
    nextDue: CommitmentUiItem?,
    upcomingDuesCount: Int,
    upcomingDuesTotal: Double,
    onAccountsClick: () -> Unit,
    onCommitmentsClick: () -> Unit
) {
    val colors = VaultTheme.colors
    val savingsProgress = if (monthlyIncome > 0.0) {
        ((monthlyIncome - monthlySpend) / monthlyIncome).toFloat().coerceIn(0f, 1f)
    } else 0f
    val savedPct = (savingsProgress * 100).toInt()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        VaultCard(
            modifier = Modifier.fillMaxWidth(),
            heroGlow = true,
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total balance",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = colors.inkMuted
                )
                if (payCycleLabel.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colors.well.copy(alpha = 0.85f))
                            .border(BorderStroke(1.dp, colors.border.copy(alpha = 0.6f)), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = payCycleLabel,
                            style = MonoMicroLabelStyle.copy(fontSize = 9.5.sp),
                            color = colors.inkMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = Formatters.formatInr(netBankBalance, showDecimals = false),
                style = MonoTabularStyle.copy(
                    fontSize = 34.sp,
                    lineHeight = 40.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-1.0).sp
                ),
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("dashboard_net_bank_balance")
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroMetricTile(
                    label = "Inflow",
                    value = "+${Formatters.formatCompactInr(monthlyIncome)}",
                    containerColor = colors.positiveSoft,
                    accentColor = colors.positive,
                    modifier = Modifier.weight(1f),
                    valueTestTag = "dashboard_monthly_income"
                )
                HeroMetricTile(
                    label = "Spent",
                    value = "-${Formatters.formatCompactInr(monthlySpend)}",
                    containerColor = colors.negativeSoft,
                    accentColor = colors.negative,
                    modifier = Modifier.weight(1f),
                    valueTestTag = "dashboard_monthly_spend"
                )
            }

            if (monthlyIncome > 0.0) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Monthly Savings",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkMuted
                    )
                    Text(
                        text = "$savedPct% saved",
                        style = MonoMicroLabelStyle.copy(fontSize = 10.5.sp),
                        color = colors.brand
                    )
                }
                Spacer(modifier = Modifier.height(7.dp))
                VaultProgressBar(
                    progress = savingsProgress,
                    fillColor = colors.brand,
                    height = 6.dp
                )
            }
        }

        // Quick Glance 2-Column Strip (Upcoming Due + Credit Available)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VaultCard(
                modifier = Modifier.weight(1f),
                cornerRadius = 18.dp,
                onClick = onCommitmentsClick,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Upcoming Due",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.warning
                    )
                    VaultIconBadge(
                        icon = Icons.Filled.Schedule,
                        contentDescription = "Upcoming Due",
                        containerColor = colors.warningSoft,
                        iconTint = colors.warning,
                        size = 28.dp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = nextDue?.commitment?.name ?: if (upcomingDuesCount > 0) "$upcomingDuesCount Dues" else "All Clear",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (nextDue != null) {
                        "${Formatters.formatCompactInr(nextDue.commitment.amount)} · ${Formatters.formatDueLabel(nextDue.daysUntilDue)}"
                    } else if (upcomingDuesCount > 0) {
                        Formatters.formatCompactInr(upcomingDuesTotal)
                    } else {
                        "No dues in 7d"
                    },
                    style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                    color = colors.warning,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            VaultCard(
                modifier = Modifier.weight(1f),
                cornerRadius = 18.dp,
                onClick = onAccountsClick,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Credit Avail.",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.sky
                    )
                    VaultIconBadge(
                        icon = Icons.Filled.CreditCard,
                        contentDescription = "Credit Available",
                        containerColor = colors.skySoft,
                        iconTint = colors.sky,
                        size = 28.dp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = Formatters.formatCompactInr(availableCreditLimit),
                    style = MonoTabularStyle.copy(fontSize = 16.sp, fontWeight = FontWeight.ExtraBold),
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("dashboard_available_credit")
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (cardsCount > 0) "Across $cardsCount card${if (cardsCount == 1) "" else "s"}" else if (actualCreditLimit > 0.0) "Limit tracked" else "Tap to manage",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HeroMetricTile(
    label: String,
    value: String,
    containerColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
    valueTestTag: String? = null
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .border(BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MonoMicroLabelStyle.copy(fontSize = 9.5.sp),
            color = accentColor.copy(alpha = 0.85f),
            maxLines = 1
        )
        Text(
            text = value,
            style = MonoTabularStyle.copy(fontSize = 13.5.sp, fontWeight = FontWeight.Bold),
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = if (valueTestTag != null) Modifier.testTag(valueTestTag) else Modifier
        )
    }
}

@Composable
private fun MonthlyCashflowCard(
    payCycleLabel: String,
    salaryCycleDay: Int?,
    monthlyIncome: Double,
    monthlySpend: Double,
    availableCredit: Double,
    actualCredit: Double
) {
    val colors = VaultTheme.colors
    val ratio = if (monthlyIncome > 0.0) {
        (monthlySpend / monthlyIncome).toFloat().coerceIn(0f, 1f)
    } else if (monthlySpend > 0.0) {
        1f
    } else {
        0f
    }
    val netSavings = monthlyIncome - monthlySpend
    val isOver = netSavings < 0.0
    val creditUsed = (actualCredit - availableCredit).coerceAtLeast(0.0)

    VaultCard(
        modifier = Modifier.fillMaxWidth(),
        shadowOffset = 2.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (salaryCycleDay != null) "SALARY CYCLE" else "MONTHLY CYCLE",
                    style = MonoMicroLabelStyle,
                    color = colors.inkMuted
                )
                if (payCycleLabel.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = payCycleLabel,
                        style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                        color = colors.brand
                    )
                }
            }
            StatusBadge(
                text = if (!isOver) {
                    "+${Formatters.formatCompactInr(netSavings)} LEFT"
                } else {
                    "${Formatters.formatCompactInr(netSavings)} OVER"
                },
                containerColor = if (!isOver) colors.positiveSoft else colors.negativeSoft,
                contentColor = if (!isOver) colors.positive else colors.negative
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        VaultProgressBar(
            progress = ratio,
            fillColor = if (isOver) colors.negative else colors.positive,
            height = 10.dp
        )

        Spacer(modifier = Modifier.height(12.dp))

        CashflowStatRow(
            label = "CYCLE INCOME",
            value = Formatters.formatInr(monthlyIncome, showDecimals = false),
            valueColor = colors.positive
        )
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            thickness = 1.dp,
            color = colors.hairline
        )
        CashflowStatRow(
            label = "CYCLE SPEND",
            value = Formatters.formatInr(monthlySpend, showDecimals = false),
            valueColor = colors.negative
        )
        if (actualCredit > 0.0) {
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                thickness = 1.dp,
                color = colors.hairline
            )
            val pct = ((creditUsed / actualCredit) * 100).toInt().coerceIn(0, 100)
            CashflowStatRow(
                label = "CREDIT UTILIZED ($pct%)",
                value = "${Formatters.formatCompactInr(creditUsed)} / ${Formatters.formatCompactInr(actualCredit)}",
                valueColor = colors.ink
            )
        }
    }
}

@Composable
private fun CashflowStatRow(
    label: String,
    value: String,
    valueColor: Color
) {
    val colors = VaultTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
            color = colors.inkMuted
        )
        Text(
            text = value,
            style = MonoTabularStyle.copy(fontSize = 14.sp),
            color = valueColor
        )
    }
}

@Composable
private fun UncategorizedPromptCard(
    transactions: List<TransactionRecord>,
    onCategorize: (TransactionRecord, TransactionCategory) -> Unit,
    onOpenEditor: (TransactionRecord) -> Unit
) {
    val colors = VaultTheme.colors
    val target = transactions.firstOrNull() ?: return
    val quickCategories = remember {
        listOf(
            TransactionCategory.FOOD,
            TransactionCategory.ENTERTAINMENT,
            TransactionCategory.SUBSCRIPTION,
            TransactionCategory.EMI,
            TransactionCategory.TRAVEL,
            TransactionCategory.SHOPPING,
            TransactionCategory.BILLS,
            TransactionCategory.HEALTH,
            TransactionCategory.INVESTMENT,
            TransactionCategory.TRANSFER
        )
    }

    VaultCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("uncategorized_prompt_card"),
        borderColor = colors.warning.copy(alpha = 0.45f),
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusBadge(
                        text = "NEEDS TYPE (${transactions.size})",
                        containerColor = colors.warningSoft,
                        contentColor = colors.warning
                    )
                    Text(
                        text = "What was this spend?",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.ink
                    )
                }
                TextButton(
                    onClick = { onOpenEditor(target) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = "EDIT",
                        style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                        color = colors.brand
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.well)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = target.merchantOrPayee,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = Formatters.formatDateTime(target.timestamp).uppercase(),
                        style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                        color = colors.inkMuted
                    )
                }
                Text(
                    text = Formatters.formatInr(target.amount),
                    style = MonoTabularStyle.copy(fontSize = 15.sp),
                    color = if (target.type == TransactionType.CREDIT) colors.positive else colors.negative
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickCategories.forEach { cat ->
                    VaultPillChip(
                        label = cat.displayName,
                        selected = false,
                        onClick = { onCategorize(target, cat) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PendingSuggestionBanner(
    suggestion: PendingSuggestion,
    onConfirmSalary: () -> Unit,
    onConfirmRecurring: (CommitmentKind) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = VaultTheme.colors
    val isSalary = suggestion.suggestionType == SuggestionType.SALARY_CONFIRMATION

    VaultCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pending_suggestion_banner_${suggestion.id}"),
        containerColor = if (isSalary) colors.positiveSoft else colors.brandSoft,
        shadowOffset = 2.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VaultIconBadge(
                    icon = if (isSalary) Icons.Filled.Payments else Icons.Filled.EventRepeat,
                    contentDescription = if (isSalary) "Salary Verification" else "Recurring Payment Detected",
                    containerColor = colors.card,
                    iconTint = if (isSalary) colors.positive else colors.brand,
                    size = 38.dp
                )
                Text(
                    text = if (isSalary) {
                        "${Formatters.formatInr(suggestion.amount)} credited to ${suggestion.labelOrMerchant} (XX${suggestion.accountLast4 ?: "----"}). Set as salary cycle start?"
                    } else {
                        "Recurring debit of ${Formatters.formatInr(suggestion.amount)} to ${suggestion.labelOrMerchant}. Track as EMI or Subscription?"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.ink
                )
            }

            if (isSalary) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VaultPrimaryButton(
                        text = "Confirm Salary",
                        onClick = onConfirmSalary,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("confirm_salary_button")
                    )
                    VaultOutlineButton(
                        text = "Ignore",
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ignore_salary_button")
                    )
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VaultPrimaryButton(
                        text = "EMI",
                        onClick = { onConfirmRecurring(CommitmentKind.EMI) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("track_as_emi_button")
                    )
                    VaultOutlineButton(
                        text = "Sub",
                        onClick = { onConfirmRecurring(CommitmentKind.SUBSCRIPTION) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("track_as_sub_button")
                    )
                    VaultOutlineButton(
                        text = "Ignore",
                        onClick = onDismiss,
                        modifier = Modifier.weight(0.9f)
                    )
                }
            }
        }
    }
}

@Composable
private fun UpcomingDueBannerCard(item: CommitmentUiItem) {
    val colors = VaultTheme.colors
    val badgeColors = when {
        item.isLowBalance -> colors.negativeSoft to colors.negative
        item.isDueSoon -> colors.warningSoft to colors.warning
        else -> colors.well to colors.inkMuted
    }
    val badgeText = when {
        item.isLowBalance -> "LOW BALANCE"
        else -> Formatters.formatDueLabel(item.daysUntilDue)
    }

    VaultCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (item.isLowBalance) colors.negative else colors.border,
        shadowOffset = 1.5.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VaultIconBadge(
                icon = if (item.isLowBalance || item.isDueSoon) Icons.Filled.Warning else Icons.Filled.EventRepeat,
                contentDescription = badgeText,
                containerColor = badgeColors.first,
                iconTint = badgeColors.second,
                size = 40.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.commitment.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${item.linkedLabel.uppercase()} · ${Formatters.formatShortDate(item.commitment.nextDueDateEpochMs).uppercase()}",
                    style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                    color = colors.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                AnimatedVisibility(visible = item.isLowBalance && item.linkedBalance != null) {
                    Text(
                        text = "Shortfall: balance ${Formatters.formatInr(item.linkedBalance ?: 0.0, false)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.negative
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = Formatters.formatInr(item.commitment.amount, showDecimals = false),
                    style = MonoTabularStyle.copy(fontSize = 15.sp),
                    color = colors.ink
                )
                Spacer(modifier = Modifier.height(4.dp))
                StatusBadge(
                    text = badgeText,
                    containerColor = badgeColors.first,
                    contentColor = badgeColors.second
                )
            }
        }
    }
}

@Composable
private fun TransactionItemCard(
    transaction: TransactionRecord,
    onClick: () -> Unit
) {
    val colors = VaultTheme.colors
    val isCredit = transaction.type == TransactionType.CREDIT
    val catAccent = categoryAccentColor(transaction.category)
    val catBg = categoryContainerColor(transaction.category)

    VaultCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("transaction_card_${transaction.id}"),
        shadowOffset = 1.5.dp,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VaultIconBadge(
                icon = if (isCredit) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                contentDescription = transaction.type.displayName,
                containerColor = if (isCredit) colors.positiveSoft else colors.negativeSoft,
                iconTint = if (isCredit) colors.positive else colors.negative,
                size = 40.dp
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = transaction.merchantOrPayee,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    StatusBadge(
                        text = transaction.category.shortLabel,
                        containerColor = catBg,
                        contentColor = catAccent
                    )
                }
                val sourceBadge = when {
                    transaction.linkedSourceType == LinkedSourceType.CARD ->
                        "CARD XX${transaction.accountOrCardLast4 ?: "----"}"
                    transaction.linkedSourceType == LinkedSourceType.BANK ->
                        "A/C XX${transaction.accountOrCardLast4 ?: "----"}"
                    !transaction.accountOrCardLast4.isNullOrBlank() ->
                        "XX${transaction.accountOrCardLast4}"
                    transaction.isManual -> "MANUAL"
                    else -> "SMS"
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "$sourceBadge · ${Formatters.formatDateTime(transaction.timestamp).uppercase()}",
                    style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                    color = colors.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = (if (isCredit) "+" else "-") + Formatters.formatInr(transaction.amount),
                style = MonoTabularStyle.copy(fontSize = 15.sp),
                color = if (isCredit) colors.positive else colors.negative
            )
        }
    }
}

@Composable
private fun EmptyTransactionsCard(
    hasAnyAccounts: Boolean,
    hasActiveFilters: Boolean,
    onAddAccount: () -> Unit,
    onAddManual: () -> Unit
) {
    val colors = VaultTheme.colors

    VaultCard(
        modifier = Modifier.fillMaxWidth(),
        shadowOffset = 2.dp,
        contentPadding = PaddingValues(22.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            VaultIconBadge(
                icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                contentDescription = "No transactions yet",
                containerColor = colors.brandSoft,
                iconTint = colors.brand,
                size = 46.dp
            )
            Text(
                text = if (hasActiveFilters) "No Matching Entries" else "Clean Offline Ledger",
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink
            )
            Text(
                text = if (hasActiveFilters) {
                    "Clear your search or category filters to view all transactions."
                } else {
                    "Transactions from your local bank SMS appear here automatically, or add a manual entry anytime."
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkMuted
            )
            if (!hasActiveFilters) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!hasAnyAccounts) {
                        VaultPrimaryButton(
                            text = "Add Bank",
                            onClick = onAddAccount,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    VaultOutlineButton(
                        text = "Add Entry",
                        onClick = onAddManual,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
