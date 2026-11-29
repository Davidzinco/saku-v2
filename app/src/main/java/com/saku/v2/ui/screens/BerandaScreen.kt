package com.saku.v2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saku.v2.data.MediaManagerContract
import com.saku.v2.data.model.Account
import com.saku.v2.data.model.SakuAppState
import com.saku.v2.data.model.SakuStateCalculator
import com.saku.v2.data.model.Transaction
import com.saku.v2.data.model.TransactionType
import com.saku.v2.data.store.PendingQuickLog
import com.saku.v2.ui.components.SakuEmptyState
import com.saku.v2.ui.components.SakuTintedIconBadge
import com.saku.v2.ui.components.formatIndonesianHeaderDate
import com.saku.v2.ui.components.formatIndonesianShortDate
import com.saku.v2.ui.components.formatIndonesianTime
import com.saku.v2.ui.components.resolveTxDisplayMeta
import com.saku.v2.ui.liquidglass.LiquidGlassButton
import com.saku.v2.ui.liquidglass.LiquidGlassCard
import com.saku.v2.ui.theme.SakuTheme
import com.saku.v2.ui.theme.tabularNums
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import kotlin.math.roundToInt

@Composable
fun BerandaScreen(
    state: SakuAppState,
    pendingQuickLog: PendingQuickLog?,
    mediaManager: MediaManagerContract,
    onTogglePrivacyBlur: () -> Unit,
    onOpenNewTransaction: (TransactionType) -> Unit,
    onOpenQuickLogForm: (PendingQuickLog) -> Unit,
    onDismissQuickLog: () -> Unit,
    onOpenTransactionDetail: (Transaction) -> Unit,
    onNavigateToTransaksi: () -> Unit,
    onNavigateToNabung: () -> Unit,
    onNavigateToPengaturan: () -> Unit,
    modifier: Modifier = Modifier
) {
    @Suppress("UNUSED_VARIABLE")
    val unusedMedia = mediaManager

    val colors = SakuTheme.colors
    val privacyBlur = state.preferences.privacyBlur
    val zoneId = remember { ZoneId.systemDefault() }
    val currentMonth = remember(zoneId) { YearMonth.now(zoneId) }
    val today = remember(zoneId) { LocalDate.now(zoneId) }
    val currentDateText = remember(zoneId) { formatIndonesianHeaderDate(zoneId = zoneId) }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    val activeAccounts = remember(state.accounts) {
        state.accounts.filter { !it.isArchived }
    }
    val accountBalances = remember(state) { SakuStateCalculator.accountBalancesMap(state) }
    val totalBalance = remember(activeAccounts, accountBalances) {
        activeAccounts.sumOf { accountBalances[it.id] ?: 0L }
    }

    val monthlySummary = remember(state, currentMonth, zoneId) {
        SakuStateCalculator.computeMonthlySummary(state, currentMonth, zoneId)
    }
    val monthIncome = monthlySummary.income
    val monthExpense = monthlySummary.expense
    val netCashflow = monthIncome - monthExpense

    val savingsGoalSaved = remember(state) { SakuStateCalculator.savingsGoalSavedMap(state) }
    val totalSavings = remember(savingsGoalSaved) { savingsGoalSaved.values.sum() }
    val activeGoalsCount = remember(state.savingsGoals, savingsGoalSaved) {
        state.savingsGoals.count { goal ->
            val saved = savingsGoalSaved[goal.id] ?: 0L
            goal.targetAmount <= 0L || saved < goal.targetAmount
        }
    }

    val accountsById = remember(state.accounts) { state.accounts.associateBy { it.id } }
    val categoriesById = remember(state.categories) { state.categories.associateBy { it.id } }
    val goalsById = remember(state.savingsGoals) { state.savingsGoals.associateBy { it.id } }

    val recentTransactions = remember(state.transactions) {
        state.transactions
            .sortedByDescending { it.timestampEpochMs }
            .take(5)
    }
    val recentTxItems = remember(recentTransactions, accountsById, categoriesById, goalsById, colors, today, zoneId) {
        recentTransactions.map { tx ->
            val meta = resolveTxDisplayMeta(
                tx = tx,
                accountsById = accountsById,
                categoriesById = categoriesById,
                goalsById = goalsById,
                colors = colors
            )
            val txDate = Instant.ofEpochMilli(tx.timestampEpochMs).atZone(zoneId).toLocalDate()
            val timeText = if (txDate == today) {
                "Hari Ini \u2022 ${formatIndonesianTime(tx.timestampEpochMs, zoneId)}"
            } else {
                formatIndonesianShortDate(tx.timestampEpochMs, zoneId)
            }
            Triple(tx, meta, timeText)
        }
    }

    val featuredGoal = remember(state.savingsGoals, savingsGoalSaved) {
        val withSaved = state.savingsGoals.map { goal ->
            goal to (savingsGoalSaved[goal.id] ?: 0L)
        }
        withSaved.firstOrNull { (goal, saved) -> saved < goal.targetAmount }
            ?: withSaved.firstOrNull()
    }

    val heroActionShape = remember { RoundedCornerShape(12.dp) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = statusBarTop + 14.dp,
            bottom = 124.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Editorial Neo-Bank Header
        item(key = "header", contentType = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Halo, Zenc",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.textPrimary
                    )
                    Text(
                        text = currentDateText,
                        style = MaterialTheme.typography.bodySmall.tabularNums,
                        color = colors.textSecondary
                    )
                }

                val isDriveConnected = !state.driveSyncMeta.connectedEmail.isNullOrBlank()
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.sheetSurface)
                        .border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(999.dp))
                        .clickable(onClick = onNavigateToPengaturan)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isDriveConnected) Icons.Rounded.CloudQueue else Icons.Rounded.CloudOff,
                        contentDescription = "Status Google Drive",
                        tint = if (isDriveConnected) colors.textPrimary else colors.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isDriveConnected) "Tersinkron" else "Drive",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = if (isDriveConnected) colors.textPrimary else colors.textSecondary
                    )
                }
            }
        }

        // Hero Liquid Glass Balance Card with Merged Quick Actions
        item(key = "hero_balance", contentType = "hero_balance") {
            LiquidGlassCard(
                shape = RoundedCornerShape(24.dp),
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TOTAL SALDO",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.8.sp),
                            color = colors.textSecondary
                        )
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onTogglePrivacyBlur),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (privacyBlur) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Privacy Mode",
                                tint = if (privacyBlur) colors.primary else colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    val isPositiveNet = netCashflow >= 0L
                    val deltaTint = if (isPositiveNet) colors.income else colors.expense
                    val deltaPrefix = if (netCashflow > 0L) "+" else ""
                    val deltaText = if (privacyBlur) {
                        "Rp \u2022\u2022\u2022\u2022"
                    } else {
                        "$deltaPrefix${SakuStateCalculator.formatRupiah(netCashflow, compact = true)} bulan ini"
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.secondarySurface)
                            .border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = deltaText,
                            style = MaterialTheme.typography.labelSmall.tabularNums.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = if (privacyBlur) colors.textSecondary else deltaTint,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val isNegativeBalance = !privacyBlur && totalBalance < 0L
                val rawAmountText = SakuStateCalculator.formatRupiahAmountOnly(
                    amount = totalBalance,
                    masked = privacyBlur
                )
                val displayAmountText = if (isNegativeBalance) {
                    rawAmountText.removePrefix("-")
                } else {
                    rawAmountText
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isNegativeBalance) "-Rp" else "Rp",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colors.textSecondary,
                        modifier = Modifier.alignByBaseline()
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = displayAmountText,
                        style = MaterialTheme.typography.displayLarge.tabularNums.copy(
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.alignByBaseline()
                    )
                }

                if (activeAccounts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))

                    if (activeAccounts.size <= 3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            activeAccounts.forEach { account ->
                                CompactAccountTile(
                                    account = account,
                                    balance = accountBalances[account.id] ?: account.initialBalance,
                                    privacyBlur = privacyBlur,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(
                                items = activeAccounts,
                                key = { it.id },
                                contentType = { "account_chip" }
                            ) { account ->
                                CompactAccountTile(
                                    account = account,
                                    balance = accountBalances[account.id] ?: account.initialBalance,
                                    privacyBlur = privacyBlur,
                                    modifier = Modifier.widthIn(min = 104.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = colors.cardBorderSubtle)
                Spacer(modifier = Modifier.height(14.dp))

                // 3 Merged Action Buttons inside Hero Card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassButton(
                        onClick = { onOpenNewTransaction(TransactionType.EXPENSE) },
                        isPrimary = true,
                        shape = heroActionShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NorthEast,
                            contentDescription = null,
                            tint = colors.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Keluar",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colors.onPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    LiquidGlassButton(
                        onClick = { onOpenNewTransaction(TransactionType.INCOME) },
                        isPrimary = false,
                        tint = Color.Unspecified,
                        shape = heroActionShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SouthWest,
                            contentDescription = null,
                            tint = colors.income,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Masuk",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    LiquidGlassButton(
                        onClick = { onOpenNewTransaction(TransactionType.TRANSFER) },
                        isPrimary = false,
                        tint = Color.Unspecified,
                        shape = heroActionShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Pindah",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // Contextual Quick-Log Banner (Clean Neutral Card)
        if (pendingQuickLog != null) {
            item(key = "quick_log_banner", contentType = "quick_log_banner") {
                LiquidGlassCard(
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Quick-Log \u2022 ${pendingQuickLog.sourceApp}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = colors.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val quickAmount = SakuStateCalculator.formatRupiah(
                                amount = pendingQuickLog.amount,
                                masked = privacyBlur
                            )
                            val quickNote = pendingQuickLog.suggestedNote.ifBlank { "Transaksi e-wallet terdeteksi" }
                            Text(
                                text = "$quickAmount \u2014 $quickNote",
                                style = MaterialTheme.typography.bodyMedium.tabularNums,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LiquidGlassButton(
                                onClick = { onOpenQuickLogForm(pendingQuickLog) },
                                isPrimary = true,
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text(
                                    text = "Catat",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = colors.onPrimary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            IconButton(
                                onClick = onDismissQuickLog,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Tutup Quick-Log",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2-Column Bento Row (fixed uniform height eliminates IntrinsicSize double-measure)
        item(key = "bento_row", contentType = "bento_row") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left Bento: Cashflow & Budget
                val budget = state.preferences.monthlyBudget
                val budgetRatio = if (budget > 0L) (monthExpense.toFloat() / budget.toFloat()) else 0f
                val clampedRatio = budgetRatio.coerceIn(0f, 1f)
                val budgetPct = if (budget > 0L) (budgetRatio * 100f).roundToInt() else 0
                val barTint = when {
                    budgetRatio >= 0.9f -> colors.expense
                    budgetRatio >= 0.7f -> colors.warning
                    else -> colors.primary
                }

                LiquidGlassCard(
                    shape = RoundedCornerShape(22.dp),
                    contentPadding = PaddingValues(16.dp),
                    onClick = onNavigateToTransaksi,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Text(
                        text = "Cashflow & Budget",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = SakuStateCalculator.formatRupiah(
                            amount = monthExpense,
                            compact = true,
                            masked = privacyBlur
                        ),
                        style = MaterialTheme.typography.titleLarge.tabularNums.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.textPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = if (budget > 0L) {
                            "dari ${
                                SakuStateCalculator.formatRupiah(
                                    amount = budget,
                                    compact = true,
                                    masked = privacyBlur
                                )
                            } ($budgetPct%)"
                        } else {
                            "Budget belum diatur"
                        },
                        style = MaterialTheme.typography.labelSmall.tabularNums,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.secondarySurface)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(if (budget > 0L) clampedRatio else 0f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(barTint)
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val incomeCompact = if (privacyBlur) {
                            "+\u2022\u2022\u2022\u2022"
                        } else {
                            "+${SakuStateCalculator.formatRupiah(monthIncome, compact = true).removePrefix("Rp ")}"
                        }
                        val expenseCompact = if (privacyBlur) {
                            "-\u2022\u2022\u2022\u2022"
                        } else {
                            "-${SakuStateCalculator.formatRupiah(monthExpense, compact = true).removePrefix("Rp ")}"
                        }
                        Text(
                            text = incomeCompact,
                            style = MaterialTheme.typography.labelSmall.tabularNums.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colors.income,
                            maxLines = 1
                        )
                        Text(
                            text = expenseCompact,
                            style = MaterialTheme.typography.labelSmall.tabularNums.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colors.expense,
                            maxLines = 1
                        )
                    }
                }

                // Right Bento: Progres Nabung
                LiquidGlassCard(
                    shape = RoundedCornerShape(22.dp),
                    contentPadding = PaddingValues(16.dp),
                    onClick = onNavigateToNabung,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Text(
                        text = "Progres Nabung",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = SakuStateCalculator.formatRupiah(
                            amount = totalSavings,
                            compact = true,
                            masked = privacyBlur
                        ),
                        style = MaterialTheme.typography.titleLarge.tabularNums.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.textPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = "$activeGoalsCount target aktif",
                        style = MaterialTheme.typography.labelSmall.tabularNums,
                        color = colors.textSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val goalRatio = featuredGoal?.let { (goal, saved) ->
                        if (goal.targetAmount > 0L) {
                            (saved.toFloat() / goal.targetAmount.toFloat()).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                    } ?: 0f

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.secondarySurface)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(goalRatio)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(colors.primary)
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.height(10.dp))

                    if (featuredGoal != null) {
                        val (goal, _) = featuredGoal
                        val pct = (goalRatio * 100f).roundToInt()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = goal.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 6.dp)
                            )
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelSmall.tabularNums.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = colors.textPrimary
                            )
                        }
                    } else {
                        Text(
                            text = "Belum ada target",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Transaksi Terbaru Glass Card
        item(key = "recent_transactions", contentType = "recent_transactions") {
            LiquidGlassCard(
                shape = RoundedCornerShape(24.dp),
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Transaksi Terbaru",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Semua >",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onNavigateToTransaksi)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (recentTxItems.isEmpty()) {
                    SakuEmptyState(
                        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                        title = "Belum ada transaksi",
                        subtitle = "Catat pemasukan, pengeluaran, atau transfer pertamamu lewat tombol di atas."
                    )
                } else {
                    recentTxItems.forEachIndexed { index, (tx, meta, timeText) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenTransactionDetail(tx) }
                                .padding(vertical = 10.dp, horizontal = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SakuTintedIconBadge(
                                iconKey = meta.iconKey,
                                tint = meta.tint,
                                containerColor = meta.containerColor,
                                size = 40.dp,
                                filled = true
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = meta.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (!tx.receiptFileName.isNullOrBlank()) {
                                        Icon(
                                            imageVector = Icons.Rounded.Image,
                                            contentDescription = "Memiliki foto struk",
                                            tint = colors.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = meta.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                val formatted = SakuStateCalculator.formatRupiah(
                                    amount = tx.amount,
                                    masked = privacyBlur
                                )
                                Text(
                                    text = if (privacyBlur) formatted else "${meta.amountPrefix}$formatted",
                                    style = MaterialTheme.typography.titleSmall.tabularNums.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = if (privacyBlur) colors.textPrimary else meta.amountColor
                                )
                                Text(
                                    text = timeText,
                                    style = MaterialTheme.typography.labelSmall.tabularNums,
                                    color = colors.textMuted
                                )
                            }
                        }

                        if (index < recentTxItems.lastIndex) {
                            HorizontalDivider(color = colors.cardBorderSubtle)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactAccountTile(
    account: Account,
    balance: Long,
    privacyBlur: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = SakuTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.secondarySurface)
            .border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = account.name,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = SakuStateCalculator.formatRupiah(
                amount = balance,
                compact = true,
                masked = privacyBlur
            ),
            style = MaterialTheme.typography.labelLarge.tabularNums.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
