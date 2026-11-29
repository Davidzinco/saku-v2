package com.saku.v2.data.model

import androidx.compose.runtime.Immutable
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.YearMonth
import java.time.ZoneId
import java.util.Locale
import kotlin.math.abs

@Immutable
data class MonthlyCashflowSummary(
    val income: Long,
    val expense: Long,
    val categorySpending: Map<String, Long>
)

object SakuStateCalculator {

    private val idSymbols = DecimalFormatSymbols(Locale.forLanguageTag("id-ID")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    private val compactDecimalFormat: ThreadLocal<DecimalFormat> =
        object : ThreadLocal<DecimalFormat>() {
            override fun initialValue(): DecimalFormat = DecimalFormat("0.#", idSymbols)
        }

    /**
     * Single-pass O(A + T) computation of current balances for every account in [state].
     */
    fun accountBalancesMap(state: SakuAppState): Map<String, Long> {
        val balances = LinkedHashMap<String, Long>(state.accounts.size.coerceAtLeast(4) * 2)
        for (account in state.accounts) {
            balances[account.id] = account.initialBalance
        }
        for (tx in state.transactions) {
            when (tx.type) {
                TransactionType.INCOME -> {
                    val current = balances[tx.accountId]
                    if (current != null) {
                        balances[tx.accountId] = current + tx.amount
                    }
                }
                TransactionType.EXPENSE -> {
                    val current = balances[tx.accountId]
                    if (current != null) {
                        balances[tx.accountId] = current - tx.amount
                    }
                }
                TransactionType.TRANSFER -> {
                    val fromCurrent = balances[tx.accountId]
                    if (fromCurrent != null) {
                        balances[tx.accountId] = fromCurrent - tx.amount
                    }
                    val toId = tx.toAccountId
                    if (toId != null) {
                        val toCurrent = balances[toId]
                        if (toCurrent != null) {
                            balances[toId] = toCurrent + tx.amount
                        }
                    }
                }
            }
        }
        return balances
    }

    /**
     * Calculates the current balance of [accountId] from its initial balance and all ledger entries.
     */
    fun accountBalance(state: SakuAppState, accountId: String): Long {
        val account = state.accounts.firstOrNull { it.id == accountId } ?: return 0L
        var balance = account.initialBalance
        for (tx in state.transactions) {
            when (tx.type) {
                TransactionType.INCOME -> {
                    if (tx.accountId == accountId) balance += tx.amount
                }
                TransactionType.EXPENSE -> {
                    if (tx.accountId == accountId) balance -= tx.amount
                }
                TransactionType.TRANSFER -> {
                    if (tx.accountId == accountId) balance -= tx.amount
                    if (tx.toAccountId == accountId) balance += tx.amount
                }
            }
        }
        return balance
    }

    /**
     * Sum of balances across all non-archived accounts in a single O(A + T) pass.
     * Invariant under transfers between active accounts because outgoing (-amount)
     * and incoming (+amount) cancel out cleanly.
     */
    fun totalBalance(state: SakuAppState): Long {
        val balances = accountBalancesMap(state)
        var total = 0L
        for (account in state.accounts) {
            if (!account.isArchived) {
                total += balances[account.id] ?: 0L
            }
        }
        return total
    }

    /**
     * Single-pass O(T) monthly income, consumption expense, and per-category spending summary.
     */
    fun computeMonthlySummary(
        state: SakuAppState,
        yearMonth: YearMonth,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): MonthlyCashflowSummary {
        val startMs = monthStartEpochMs(yearMonth, zoneId)
        val endMs = monthStartEpochMs(yearMonth.plusMonths(1), zoneId)
        var income = 0L
        var expense = 0L
        val spending = linkedMapOf<String, Long>()
        for (tx in state.transactions) {
            val ts = tx.timestampEpochMs
            if (ts < startMs || ts >= endMs) continue
            when (tx.type) {
                TransactionType.INCOME -> {
                    if (tx.categoryId != SYSTEM_CAT_SAVINGS_WITHDRAW) {
                        income += tx.amount
                    }
                }
                TransactionType.EXPENSE -> {
                    if (tx.categoryId != SYSTEM_CAT_SAVINGS_DEPOSIT) {
                        expense += tx.amount
                        val catId = tx.categoryId
                        if (catId != null) {
                            spending[catId] = (spending[catId] ?: 0L) + tx.amount
                        }
                    }
                }
                TransactionType.TRANSFER -> Unit
            }
        }
        return MonthlyCashflowSummary(
            income = income,
            expense = expense,
            categorySpending = spending
        )
    }

    /**
     * Total non-savings income recorded during [yearMonth].
     */
    fun monthlyIncome(
        state: SakuAppState,
        yearMonth: YearMonth,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val startMs = monthStartEpochMs(yearMonth, zoneId)
        val endMs = monthStartEpochMs(yearMonth.plusMonths(1), zoneId)
        var total = 0L
        for (tx in state.transactions) {
            if (tx.type == TransactionType.INCOME &&
                tx.categoryId != SYSTEM_CAT_SAVINGS_WITHDRAW &&
                tx.timestampEpochMs >= startMs &&
                tx.timestampEpochMs < endMs
            ) {
                total += tx.amount
            }
        }
        return total
    }

    /**
     * Total consumption expense recorded during [yearMonth] (excludes savings deposits).
     */
    fun monthlyExpense(
        state: SakuAppState,
        yearMonth: YearMonth,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val startMs = monthStartEpochMs(yearMonth, zoneId)
        val endMs = monthStartEpochMs(yearMonth.plusMonths(1), zoneId)
        var total = 0L
        for (tx in state.transactions) {
            if (tx.type == TransactionType.EXPENSE &&
                tx.categoryId != SYSTEM_CAT_SAVINGS_DEPOSIT &&
                tx.timestampEpochMs >= startMs &&
                tx.timestampEpochMs < endMs
            ) {
                total += tx.amount
            }
        }
        return total
    }

    /**
     * Per-category expense totals for [yearMonth] (excludes system savings transfers).
     */
    fun categorySpending(
        state: SakuAppState,
        yearMonth: YearMonth,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Map<String, Long> {
        val startMs = monthStartEpochMs(yearMonth, zoneId)
        val endMs = monthStartEpochMs(yearMonth.plusMonths(1), zoneId)
        val result = linkedMapOf<String, Long>()
        for (tx in state.transactions) {
            val catId = tx.categoryId
            if (tx.type == TransactionType.EXPENSE &&
                catId != null &&
                catId != SYSTEM_CAT_SAVINGS_DEPOSIT &&
                tx.timestampEpochMs >= startMs &&
                tx.timestampEpochMs < endMs
            ) {
                result[catId] = (result[catId] ?: 0L) + tx.amount
            }
        }
        return result
    }

    /**
     * Single-pass O(G + T) saved balances for all savings goals in [state] (each clamped >= 0L).
     */
    fun savingsGoalSavedMap(state: SakuAppState): Map<String, Long> {
        val savedByGoal = LinkedHashMap<String, Long>(state.savingsGoals.size.coerceAtLeast(4) * 2)
        for (goal in state.savingsGoals) {
            savedByGoal[goal.id] = 0L
        }
        for (tx in state.transactions) {
            val goalId = tx.savingsGoalId ?: continue
            val current = savedByGoal[goalId] ?: continue
            when (tx.type) {
                TransactionType.EXPENSE -> savedByGoal[goalId] = current + tx.amount
                TransactionType.INCOME -> savedByGoal[goalId] = current - tx.amount
                TransactionType.TRANSFER -> Unit
            }
        }
        for (entry in savedByGoal.entries) {
            if (entry.value < 0L) {
                entry.setValue(0L)
            }
        }
        return savedByGoal
    }

    /**
     * Current saved balance for [goalId], computed as linked deposits minus withdrawals (>= 0).
     */
    fun savingsGoalSavedAmount(state: SakuAppState, goalId: String): Long {
        var deposits = 0L
        var withdrawals = 0L
        for (tx in state.transactions) {
            if (tx.savingsGoalId == goalId) {
                when (tx.type) {
                    TransactionType.EXPENSE -> deposits += tx.amount
                    TransactionType.INCOME -> withdrawals += tx.amount
                    TransactionType.TRANSFER -> Unit
                }
            }
        }
        return (deposits - withdrawals).coerceAtLeast(0L)
    }

    /**
     * Aggregate saved amount across all savings goals in a single O(G + T) pass.
     */
    fun totalSavingsAmount(state: SakuAppState): Long {
        val savedMap = savingsGoalSavedMap(state)
        var total = 0L
        for (goal in state.savingsGoals) {
            total += savedMap[goal.id] ?: 0L
        }
        return total
    }

    /**
     * Formats an IDR integer [amount] using Indonesian thousands dots (e.g. `Rp 12.450.000`),
     * compact notation (`Rp 12,4 jt`), or privacy mask (`Rp ••••••`).
     */
    fun formatRupiah(
        amount: Long,
        compact: Boolean = false,
        masked: Boolean = false
    ): String {
        if (masked) return "Rp \u2022\u2022\u2022\u2022\u2022\u2022"

        val prefix = if (amount < 0L) "-Rp " else "Rp "
        if (amount == Long.MIN_VALUE) {
            return if (compact) "-Rp 9.223.372.036,9 M" else "-Rp 9.223.372.036.854.775.808"
        }
        val absAmount = abs(amount)

        if (!compact) {
            return formatGroupedDots(absAmount, prefix)
        }

        return when {
            absAmount >= 1_000_000_000L -> {
                "$prefix${formatCompactDecimal(absAmount / 1_000_000_000.0)} M"
            }
            absAmount >= 1_000_000L -> {
                "$prefix${formatCompactDecimal(absAmount / 1_000_000.0)} jt"
            }
            absAmount >= 1_000L -> {
                "$prefix${formatCompactDecimal(absAmount / 1_000.0)} rb"
            }
            else -> "$prefix$absAmount"
        }
    }

    /**
     * Formats an IDR integer [amount] without the `Rp` prefix (e.g. `"18.450.000"`, `"-50.000"`,
     * or `"\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022"` when [masked]).
     */
    fun formatRupiahAmountOnly(
        amount: Long,
        masked: Boolean = false
    ): String {
        if (masked) return "\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022"
        if (amount == Long.MIN_VALUE) return "-9.223.372.036.854.775.808"
        val prefix = if (amount < 0L) "-" else ""
        return formatGroupedDots(abs(amount), prefix)
    }

    private fun formatGroupedDots(absAmount: Long, prefix: String): String {
        if (absAmount < 1_000L) {
            return if (prefix.isEmpty()) absAmount.toString() else "$prefix$absAmount"
        }
        val buf = CharArray(prefix.length + 26)
        var pos = buf.size
        var remaining = absAmount
        var digitCount = 0
        while (remaining > 0L) {
            if (digitCount > 0 && digitCount % 3 == 0) {
                buf[--pos] = '.'
            }
            buf[--pos] = ('0'.code + (remaining % 10L).toInt()).toChar()
            remaining /= 10L
            digitCount++
        }
        for (i in prefix.length - 1 downTo 0) {
            buf[--pos] = prefix[i]
        }
        return String(buf, pos, buf.size - pos)
    }

    private fun formatCompactDecimal(value: Double): String {
        return compactDecimalFormat.get()!!.format(value)
    }

    private fun monthStartEpochMs(yearMonth: YearMonth, zoneId: ZoneId): Long {
        return yearMonth.atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
    }
}
