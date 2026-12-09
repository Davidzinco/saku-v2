package com.saku.v2.data.model

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth
import java.time.ZoneId

class SakuStateCalculatorTest {

    private val zone = ZoneId.of("Asia/Jakarta")

    @Test
    fun accountBalance_and_totalBalance_invariantUnderTransfer() {
        val accA = Account("a", "BCA", AccountType.BANK, 2_000_000L, "bank", 0xFF1E4D45)
        val accB = Account("b", "GoPay", AccountType.EWALLET, 500_000L, "ewallet", 0xFF2A6B57)
        val stateBefore = SakuAppState(
            accounts = listOf(accA, accB),
            categories = emptyList(),
            transactions = listOf(
                Transaction("t1", TransactionType.INCOME, 1_000_000L, "a", timestampEpochMs = 1_700_000_000_000L),
                Transaction("t2", TransactionType.EXPENSE, 250_000L, "b", timestampEpochMs = 1_700_000_100_000L)
            ),
            savingsGoals = emptyList()
        )
        val totalBefore = SakuStateCalculator.totalBalance(stateBefore)
        assertEquals(3_250_000L, totalBefore)

        val transfer = Transaction(
            id = "t3",
            type = TransactionType.TRANSFER,
            amount = 750_000L,
            accountId = "a",
            toAccountId = "b",
            timestampEpochMs = 1_700_000_200_000L
        )
        val stateAfter = stateBefore.copy(transactions = stateBefore.transactions + transfer)

        assertEquals(2_250_000L, SakuStateCalculator.accountBalance(stateAfter, "a"))
        assertEquals(1_000_000L, SakuStateCalculator.accountBalance(stateAfter, "b"))
        assertEquals(totalBefore, SakuStateCalculator.totalBalance(stateAfter))
    }

    @Test
    fun monthlyIncome_expense_and_categorySpending_excludeSystemSavingsTransfers() {
        val now = 1_763_942_400_000L // 2025-11-24 UTC
        val ym = YearMonth.from(java.time.Instant.ofEpochMilli(now).atZone(zone))
        val state = SakuAppState(
            accounts = listOf(Account("a", "BCA", AccountType.BANK, 5_000_000L, "bank", 0xFF1E4D45)),
            categories = emptyList(),
            transactions = listOf(
                Transaction("t1", TransactionType.INCOME, 4_000_000L, "a", categoryId = "cat_salary", timestampEpochMs = now),
                Transaction("t2", TransactionType.EXPENSE, 150_000L, "a", categoryId = "cat_food", timestampEpochMs = now),
                Transaction("t3", TransactionType.EXPENSE, 50_000L, "a", categoryId = "cat_food", timestampEpochMs = now),
                Transaction("t4", TransactionType.EXPENSE, 1_000_000L, "a", categoryId = SYSTEM_CAT_SAVINGS_DEPOSIT, savingsGoalId = "g1", timestampEpochMs = now),
                Transaction("t5", TransactionType.INCOME, 200_000L, "a", categoryId = SYSTEM_CAT_SAVINGS_WITHDRAW, savingsGoalId = "g1", timestampEpochMs = now)
            ),
            savingsGoals = listOf(SavingsGoal("g1", "Darurat", 10_000_000L, null, null, 0xFF1E4D45, "shield", now))
        )

        assertEquals(4_000_000L, SakuStateCalculator.monthlyIncome(state, ym, zone))
        assertEquals(200_000L, SakuStateCalculator.monthlyExpense(state, ym, zone))
        assertEquals(mapOf("cat_food" to 200_000L), SakuStateCalculator.categorySpending(state, ym, zone))
        assertEquals(800_000L, SakuStateCalculator.savingsGoalSavedAmount(state, "g1"))
        assertEquals(800_000L, SakuStateCalculator.totalSavingsAmount(state))
    }

    @Test
    fun formatRupiah_formatsStandardCompactAndMasked() {
        assertEquals("Rp 12.450.000", SakuStateCalculator.formatRupiah(12_450_000L))
        assertEquals("-Rp 50.000", SakuStateCalculator.formatRupiah(-50_000L))
        assertEquals("Rp 12,4 jt", SakuStateCalculator.formatRupiah(12_400_000L, compact = true))
        assertEquals("Rp 5 jt", SakuStateCalculator.formatRupiah(5_000_000L, compact = true))
        assertEquals("Rp 150 rb", SakuStateCalculator.formatRupiah(150_000L, compact = true))
        assertEquals("Rp \u2022\u2022\u2022\u2022\u2022\u2022", SakuStateCalculator.formatRupiah(12_450_000L, masked = true))
    }

    @Test
    fun seedData_roundTripsSerializationAndHasConsistentBalances() {
        val seed = SakuSeedData.createDefaultState(nowEpochMs = 1_763_942_400_000L)
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        val encoded = json.encodeToString(SakuAppState.serializer(), seed)
        val decoded = json.decodeFromString(SakuAppState.serializer(), encoded)

        assertEquals(seed, decoded)
        assertTrue(seed.accounts.size >= 5)
        assertTrue(seed.savingsGoals.size == 2)
        assertTrue(seed.transactions.size >= 6)
        assertTrue(SakuStateCalculator.totalBalance(seed) > 0L)
        assertTrue(SakuStateCalculator.totalSavingsAmount(seed) > 0L)
    }

    @Test
    fun accountBalancesMap_singlePassMatchesAccountBalanceAndExcludesArchivedFromTotal() {
        val accA = Account("a", "BCA", AccountType.BANK, 2_000_000L, "bank", 0xFF1E4D45)
        val accB = Account("b", "GoPay", AccountType.EWALLET, 500_000L, "ewallet", 0xFF2A6B57)
        val accArchived = Account("c", "Old Bank", AccountType.BANK, 1_000_000L, "bank", 0xFF3D5473, isArchived = true)
        val state = SakuAppState(
            accounts = listOf(accA, accB, accArchived),
            transactions = listOf(
                Transaction("t1", TransactionType.INCOME, 1_500_000L, "a", timestampEpochMs = 1_700_000_000_000L),
                Transaction("t2", TransactionType.EXPENSE, 200_000L, "b", timestampEpochMs = 1_700_000_100_000L),
                Transaction("t3", TransactionType.TRANSFER, 600_000L, "a", toAccountId = "b", timestampEpochMs = 1_700_000_200_000L),
                Transaction("t4", TransactionType.TRANSFER, 100_000L, "a", toAccountId = "a", timestampEpochMs = 1_700_000_300_000L),
                Transaction("t5", TransactionType.EXPENSE, 250_000L, "c", timestampEpochMs = 1_700_000_400_000L),
                Transaction("t6", TransactionType.INCOME, 999_000L, "unknown", timestampEpochMs = 1_700_000_500_000L)
            )
        )

        val map = SakuStateCalculator.accountBalancesMap(state)
        assertEquals(3, map.size)
        assertEquals(2_900_000L, map["a"])
        assertEquals(900_000L, map["b"])
        assertEquals(750_000L, map["c"])
        for (acc in state.accounts) {
            assertEquals(SakuStateCalculator.accountBalance(state, acc.id), map[acc.id])
        }
        assertEquals(3_800_000L, SakuStateCalculator.totalBalance(state))
    }

    @Test
    fun savingsGoalSavedMap_clampsNegativeAtZeroAndMatchesSingleGoalCalculator() {
        val now = 1_763_942_400_000L
        val g1 = SavingsGoal("g1", "Dana Darurat", 10_000_000L, null, null, 0xFF1E4D45, "shield", now)
        val g2 = SavingsGoal("g2", "Liburan", 5_000_000L, null, null, 0xFF3D5473, "flight", now)
        val g3 = SavingsGoal("g3", "Kosong", 2_000_000L, null, null, 0xFF2A6B57, "savings", now)
        val state = SakuAppState(
            accounts = listOf(Account("a", "BCA", AccountType.BANK, 5_000_000L, "bank", 0xFF1E4D45)),
            savingsGoals = listOf(g1, g2, g3),
            transactions = listOf(
                // Withdrawal listed before deposit to verify end-of-pass clamping
                Transaction("t1", TransactionType.INCOME, 300_000L, "a", categoryId = SYSTEM_CAT_SAVINGS_WITHDRAW, savingsGoalId = "g1", timestampEpochMs = now),
                Transaction("t2", TransactionType.EXPENSE, 1_500_000L, "a", categoryId = SYSTEM_CAT_SAVINGS_DEPOSIT, savingsGoalId = "g1", timestampEpochMs = now),
                Transaction("t3", TransactionType.TRANSFER, 400_000L, "a", toAccountId = "a", savingsGoalId = "g1", timestampEpochMs = now),
                Transaction("t4", TransactionType.EXPENSE, 200_000L, "a", categoryId = SYSTEM_CAT_SAVINGS_DEPOSIT, savingsGoalId = "g2", timestampEpochMs = now),
                Transaction("t5", TransactionType.INCOME, 500_000L, "a", categoryId = SYSTEM_CAT_SAVINGS_WITHDRAW, savingsGoalId = "g2", timestampEpochMs = now)
            )
        )

        val savedMap = SakuStateCalculator.savingsGoalSavedMap(state)
        assertEquals(mapOf("g1" to 1_200_000L, "g2" to 0L, "g3" to 0L), savedMap)
        for (goal in state.savingsGoals) {
            assertEquals(SakuStateCalculator.savingsGoalSavedAmount(state, goal.id), savedMap[goal.id])
        }
        assertEquals(1_200_000L, SakuStateCalculator.totalSavingsAmount(state))
    }

    @Test
    fun computeMonthlySummary_singlePassMatchesIndividualCalculatorsAndMonthBoundaries() {
        val ym = YearMonth.of(2025, 11)
        val startMs = ym.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val endMs = ym.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val state = SakuAppState(
            accounts = listOf(Account("a", "BCA", AccountType.BANK, 5_000_000L, "bank", 0xFF1E4D45)),
            transactions = listOf(
                // Outside before start
                Transaction("prev", TransactionType.INCOME, 9_000_000L, "a", categoryId = "cat_salary", timestampEpochMs = startMs - 1L),
                // Exact start included
                Transaction("t1", TransactionType.INCOME, 8_000_000L, "a", categoryId = "cat_salary", timestampEpochMs = startMs),
                Transaction("t2", TransactionType.EXPENSE, 120_000L, "a", categoryId = "cat_food", timestampEpochMs = startMs + 3_600_000L),
                Transaction("t3", TransactionType.EXPENSE, 80_000L, "a", categoryId = "cat_food", timestampEpochMs = endMs - 1L),
                Transaction("t4", TransactionType.EXPENSE, 50_000L, "a", categoryId = "cat_transport", timestampEpochMs = startMs + 7_200_000L),
                Transaction("t5", TransactionType.EXPENSE, 25_000L, "a", categoryId = null, timestampEpochMs = startMs + 8_000_000L),
                // System savings and transfers excluded
                Transaction("t6", TransactionType.EXPENSE, 1_000_000L, "a", categoryId = SYSTEM_CAT_SAVINGS_DEPOSIT, savingsGoalId = "g1", timestampEpochMs = startMs + 9_000_000L),
                Transaction("t7", TransactionType.INCOME, 300_000L, "a", categoryId = SYSTEM_CAT_SAVINGS_WITHDRAW, savingsGoalId = "g1", timestampEpochMs = startMs + 10_000_000L),
                Transaction("t8", TransactionType.TRANSFER, 500_000L, "a", toAccountId = "a", timestampEpochMs = startMs + 11_000_000L),
                // Exact next-month start excluded
                Transaction("next", TransactionType.EXPENSE, 700_000L, "a", categoryId = "cat_food", timestampEpochMs = endMs)
            )
        )

        val summary = SakuStateCalculator.computeMonthlySummary(state, ym, zone)
        assertEquals(8_000_000L, summary.income)
        assertEquals(275_000L, summary.expense)
        assertEquals(mapOf("cat_food" to 200_000L, "cat_transport" to 50_000L), summary.categorySpending)
        assertEquals(SakuStateCalculator.monthlyIncome(state, ym, zone), summary.income)
        assertEquals(SakuStateCalculator.monthlyExpense(state, ym, zone), summary.expense)
        assertEquals(SakuStateCalculator.categorySpending(state, ym, zone), summary.categorySpending)
    }

    @Test
    fun formatRupiahAmountOnly_and_formatRupiahEdgeCases() {
        assertEquals("18.450.000", SakuStateCalculator.formatRupiahAmountOnly(18_450_000L))
        assertEquals("-50.000", SakuStateCalculator.formatRupiahAmountOnly(-50_000L))
        assertEquals("0", SakuStateCalculator.formatRupiahAmountOnly(0L))
        assertEquals("999", SakuStateCalculator.formatRupiahAmountOnly(999L))
        assertEquals("1.000", SakuStateCalculator.formatRupiahAmountOnly(1_000L))
        assertEquals(
            "\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022",
            SakuStateCalculator.formatRupiahAmountOnly(18_450_000L, masked = true)
        )

        assertEquals("Rp 0", SakuStateCalculator.formatRupiah(0L))
        assertEquals("Rp 999", SakuStateCalculator.formatRupiah(999L))
        assertEquals("Rp 1.000", SakuStateCalculator.formatRupiah(1_000L))
        assertEquals("Rp 2,5 M", SakuStateCalculator.formatRupiah(2_500_000_000L, compact = true))
        assertEquals("-Rp 1,5 jt", SakuStateCalculator.formatRupiah(-1_500_000L, compact = true))
        assertEquals("Rp 500", SakuStateCalculator.formatRupiah(500L, compact = true))
    }

    @Test
    fun appPreferences_legacyJsonWithoutAccentColor_defaultsToRoyalCobalt() {
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        val legacy = """{"themeMode":"DARK","privacyBlur":true,"monthlyBudget":6000000}"""
        val decoded = json.decodeFromString(AppPreferences.serializer(), legacy)
        assertEquals(ThemeMode.DARK, decoded.themeMode)
        assertEquals(0xFF2563EBL, decoded.accentColorHex)
        assertTrue(decoded.privacyBlur)
        assertEquals(6_000_000L, decoded.monthlyBudget)
        assertEquals(false, decoded.hasCompletedOnboarding)

        val completedJson = json.encodeToString(
            AppPreferences.serializer(),
            decoded.copy(hasCompletedOnboarding = true)
        )
        val roundTripped = json.decodeFromString(AppPreferences.serializer(), completedJson)
        assertTrue(roundTripped.hasCompletedOnboarding)
    }
}
