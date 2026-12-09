package com.saku.v2.ui.previews

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.saku.v2.data.NoOpMediaManager
import com.saku.v2.data.model.Account
import com.saku.v2.data.model.AccountType
import com.saku.v2.data.model.AppPreferences
import com.saku.v2.data.model.Category
import com.saku.v2.data.model.DriveSyncMeta
import com.saku.v2.data.model.SYSTEM_CAT_SAVINGS_DEPOSIT
import com.saku.v2.data.model.SYSTEM_CAT_SAVINGS_WITHDRAW
import com.saku.v2.data.model.SakuAppState
import com.saku.v2.data.model.SavingsGoal
import com.saku.v2.data.model.ThemeMode
import com.saku.v2.data.model.Transaction
import com.saku.v2.data.model.TransactionType
import com.saku.v2.data.store.PendingQuickLog
import com.saku.v2.ui.liquidglass.AuroraBackground
import com.saku.v2.ui.liquidglass.LiquidGlassBottomBar
import com.saku.v2.ui.liquidglass.SakuBottomTabItem
import com.saku.v2.ui.screens.BerandaScreen
import com.saku.v2.ui.screens.NabungScreen
import com.saku.v2.ui.screens.OnboardingScreen
import com.saku.v2.ui.screens.PengaturanScreen
import com.saku.v2.ui.screens.TransaksiScreen
import com.saku.v2.ui.theme.SakuTheme
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

private const val DAY_MS = 86_400_000L
private const val HOUR_MS = 3_600_000L

private fun previewSampleState(themeMode: ThemeMode = ThemeMode.LIGHT): SakuAppState {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    val monthStart = today.withDayOfMonth(1)
    val monthStartMs = monthStart.atStartOfDay(zone).toInstant().toEpochMilli()

    fun todayAt(hour: Int, minute: Int): Long =
        today.atTime(LocalTime.of(hour, minute)).atZone(zone).toInstant().toEpochMilli()

    fun inCurrentMonth(daysAgo: Long, hour: Int = 10, minute: Int = 0): Long {
        val candidate = today.minusDays(daysAgo)
            .atTime(LocalTime.of(hour, minute))
            .atZone(zone)
            .toInstant()
            .toEpochMilli()
        return candidate.coerceAtLeast(monthStartMs + HOUR_MS)
    }

    val prevMonthMs = monthStart.minusDays(5)
        .atTime(LocalTime.of(10, 0))
        .atZone(zone)
        .toInstant()
        .toEpochMilli()

    val nowMs = todayAt(9, 40)

    // Initial balances chosen so post-ledger balances equal:
    // BCA = Rp 14.200.000 (14,2 jt), GoPay = Rp 2.850.000 (2,85 jt), Tunai = Rp 1.400.000 (1,4 jt)
    // Total Saldo = Rp 18.450.000
    val accounts = listOf(
        Account(
            id = "acc_bca",
            name = "BCA",
            type = AccountType.BANK,
            initialBalance = 22_500_000L,
            iconKey = "bank",
            colorHex = 0xFF2563EB
        ),
        Account(
            id = "acc_gopay",
            name = "GoPay",
            type = AccountType.EWALLET,
            initialBalance = 5_250_000L,
            iconKey = "ewallet",
            colorHex = 0xFF0D9488
        ),
        Account(
            id = "acc_tunai",
            name = "Tunai",
            type = AccountType.CASH,
            initialBalance = 2_500_000L,
            iconKey = "wallet",
            colorHex = 0xFF16A34A
        )
    )

    val categories = listOf(
        Category(
            id = "cat_food",
            name = "Makan & Minum",
            type = TransactionType.EXPENSE,
            iconKey = "coffee",
            colorHex = 0xFFEA580C,
            monthlyLimit = 3_000_000L
        ),
        Category(
            id = "cat_shopping",
            name = "Belanja & Rumah",
            type = TransactionType.EXPENSE,
            iconKey = "shopping_bag",
            colorHex = 0xFF7C3AED,
            monthlyLimit = 2_500_000L
        ),
        Category(
            id = "cat_transport",
            name = "Transportasi",
            type = TransactionType.EXPENSE,
            iconKey = "car",
            colorHex = 0xFF2563EB,
            monthlyLimit = 1_500_000L
        ),
        Category(
            id = "cat_bills",
            name = "Tagihan",
            type = TransactionType.EXPENSE,
            iconKey = "receipt_long",
            colorHex = 0xFFD97706,
            monthlyLimit = 1_200_000L
        ),
        Category(
            id = "cat_entertainment",
            name = "Hiburan",
            type = TransactionType.EXPENSE,
            iconKey = "movie",
            colorHex = 0xFF6366F1,
            monthlyLimit = 1_000_000L
        ),
        Category(
            id = "cat_health",
            name = "Kesehatan",
            type = TransactionType.EXPENSE,
            iconKey = "favorite",
            colorHex = 0xFFE11D48,
            monthlyLimit = 500_000L
        ),
        Category(
            id = "cat_other_expense",
            name = "Lainnya",
            type = TransactionType.EXPENSE,
            iconKey = "category",
            colorHex = 0xFF475569
        ),
        Category(
            id = "cat_salary",
            name = "Gaji",
            type = TransactionType.INCOME,
            iconKey = "work",
            colorHex = 0xFF16A34A
        ),
        Category(
            id = "cat_bonus",
            name = "Bonus",
            type = TransactionType.INCOME,
            iconKey = "card_giftcard",
            colorHex = 0xFF0D9488
        ),
        Category(
            id = "cat_invest",
            name = "Dividen & Imbal Hasil",
            type = TransactionType.INCOME,
            iconKey = "trending_up",
            colorHex = 0xFF2563EB
        ),
        Category(
            id = "cat_other_income",
            name = "Lainnya",
            type = TransactionType.INCOME,
            iconKey = "trending_up",
            colorHex = 0xFF475569
        ),
        Category(
            id = SYSTEM_CAT_SAVINGS_DEPOSIT,
            name = "Setor Tabungan",
            type = TransactionType.EXPENSE,
            iconKey = "savings",
            colorHex = 0xFF0D9488,
            isSystem = true
        ),
        Category(
            id = SYSTEM_CAT_SAVINGS_WITHDRAW,
            name = "Tarik Tabungan",
            type = TransactionType.INCOME,
            iconKey = "savings",
            colorHex = 0xFF2563EB,
            isSystem = true
        )
    )

    val savingsGoals = listOf(
        SavingsGoal(
            id = "goal_emergency",
            name = "Dana Darurat",
            targetAmount = 20_000_000L,
            coverFileName = null,
            deadlineEpochMs = nowMs + (34L * DAY_MS),
            colorHex = 0xFF0D9488,
            iconKey = "savings",
            createdAtEpochMs = nowMs - (60L * DAY_MS)
        ),
        SavingsGoal(
            id = "goal_kyoto",
            name = "Liburan Kyoto",
            targetAmount = 15_000_000L,
            coverFileName = null,
            deadlineEpochMs = nowMs + (330L * DAY_MS),
            colorHex = 0xFF2563EB,
            iconKey = "flight",
            createdAtEpochMs = nowMs - (30L * DAY_MS)
        )
    )

    // Current month: Masuk = Rp 12,5 jt, Keluar (non-savings) = Rp 7,3 jt, Selisih = +Rp 5,2 jt
    // Budget = Rp 8,5 jt (86%)
    // Dana Darurat saved = 11 jt (prev month) + 1,5 jt (today) = 12,5 jt / 20 jt (63%)
    // Liburan Kyoto saved = 4,5 jt (prev month) / 15 jt (30%)
    val transactions = listOf(
        Transaction(
            id = "tx_p1",
            type = TransactionType.EXPENSE,
            amount = 42_000L,
            accountId = "acc_gopay",
            categoryId = "cat_food",
            note = "Kopi Kenangan",
            timestampEpochMs = todayAt(9, 15)
        ),
        Transaction(
            id = "tx_p2",
            type = TransactionType.EXPENSE,
            amount = 1_500_000L,
            accountId = "acc_bca",
            categoryId = SYSTEM_CAT_SAVINGS_DEPOSIT,
            savingsGoalId = "goal_emergency",
            note = "Setor Dana Darurat",
            timestampEpochMs = todayAt(8, 0)
        ),
        Transaction(
            id = "tx_p3",
            type = TransactionType.INCOME,
            amount = 12_500_000L,
            accountId = "acc_bca",
            categoryId = "cat_salary",
            note = "Gaji Bulanan",
            timestampEpochMs = inCurrentMonth(daysAgo = 2, hour = 7, minute = 30)
        ),
        Transaction(
            id = "tx_p4",
            type = TransactionType.EXPENSE,
            amount = 1_900_000L,
            accountId = "acc_bca",
            categoryId = "cat_shopping",
            note = "Belanja Bulanan",
            timestampEpochMs = inCurrentMonth(daysAgo = 4, hour = 14, minute = 20)
        ),
        Transaction(
            id = "tx_p5",
            type = TransactionType.EXPENSE,
            amount = 2_358_000L,
            accountId = "acc_gopay",
            categoryId = "cat_food",
            note = "Makan & Kopi Bulan Ini",
            timestampEpochMs = inCurrentMonth(daysAgo = 5, hour = 12, minute = 45)
        ),
        Transaction(
            id = "tx_p6",
            type = TransactionType.EXPENSE,
            amount = 1_100_000L,
            accountId = "acc_tunai",
            categoryId = "cat_transport",
            note = "Transportasi & Tol",
            timestampEpochMs = inCurrentMonth(daysAgo = 6, hour = 18, minute = 10)
        ),
        Transaction(
            id = "tx_p7",
            type = TransactionType.EXPENSE,
            amount = 1_000_000L,
            accountId = "acc_bca",
            categoryId = "cat_bills",
            note = "Listrik & Internet",
            timestampEpochMs = inCurrentMonth(daysAgo = 7, hour = 9, minute = 0)
        ),
        Transaction(
            id = "tx_p8",
            type = TransactionType.EXPENSE,
            amount = 900_000L,
            accountId = "acc_bca",
            categoryId = "cat_entertainment",
            note = "Hiburan & Langganan",
            timestampEpochMs = inCurrentMonth(daysAgo = 8, hour = 20, minute = 0)
        ),
        Transaction(
            id = "tx_p9",
            type = TransactionType.EXPENSE,
            amount = 11_000_000L,
            accountId = "acc_bca",
            categoryId = SYSTEM_CAT_SAVINGS_DEPOSIT,
            savingsGoalId = "goal_emergency",
            note = "Alokasi Awal Dana Darurat",
            timestampEpochMs = prevMonthMs
        ),
        Transaction(
            id = "tx_p10",
            type = TransactionType.EXPENSE,
            amount = 4_500_000L,
            accountId = "acc_bca",
            categoryId = SYSTEM_CAT_SAVINGS_DEPOSIT,
            savingsGoalId = "goal_kyoto",
            note = "Tabungan Tiket Kyoto",
            timestampEpochMs = prevMonthMs - DAY_MS
        )
    )

    return SakuAppState(
        schemaVersion = 1,
        updatedAtEpochMs = nowMs,
        accounts = accounts,
        categories = categories,
        transactions = transactions,
        savingsGoals = savingsGoals,
        preferences = AppPreferences(
            themeMode = themeMode,
            privacyBlur = false,
            monthlyBudget = 8_500_000L,
            eWalletListenerEnabled = true
        ),
        driveSyncMeta = DriveSyncMeta(
            connectedEmail = "zenc.saku@gmail.com",
            lastSyncedEpochMs = nowMs - (15L * 60_000L),
            autoSyncEnabled = true
        )
    )
}

private fun previewQuickLog(): PendingQuickLog {
    val zone = ZoneId.systemDefault()
    val ts = LocalDate.now(zone).atTime(LocalTime.of(9, 25)).atZone(zone).toInstant().toEpochMilli()
    return PendingQuickLog(
        id = "ql_preview_gopay",
        sourceApp = "GoPay",
        suggestedAccountName = "GoPay",
        amount = 45_000L,
        type = TransactionType.EXPENSE,
        suggestedNote = "Pembayaran QRIS Kopi Kenangan",
        timestampEpochMs = ts
    )
}

@Composable
private fun SakuPreviewShell(
    themeMode: ThemeMode,
    selectedTabIndex: Int,
    content: @Composable () -> Unit
) {
    SakuTheme(themeMode = themeMode) {
        val canvasBackdrop = rememberLayerBackdrop()
        val shellBackdrop = rememberLayerBackdrop()
        val pagerState = rememberPagerState(initialPage = selectedTabIndex, pageCount = { 4 })
        val tabs = remember {
            listOf(
                SakuBottomTabItem("Beranda", Icons.Rounded.Home),
                SakuBottomTabItem("Transaksi", Icons.AutoMirrored.Rounded.ReceiptLong),
                SakuBottomTabItem("Nabung", Icons.Rounded.Savings),
                SakuBottomTabItem("Pengaturan", Icons.Rounded.Settings)
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(shellBackdrop)
            ) {
                AuroraBackground(backdrop = canvasBackdrop) {
                    content()
                }
            }

            LiquidGlassBottomBar(
                pagerState = pagerState,
                tabs = tabs,
                backdrop = shellBackdrop,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun BerandaLightPreview() {
    val state = remember { previewSampleState(ThemeMode.LIGHT) }
    val quickLog = remember { previewQuickLog() }
    SakuPreviewShell(themeMode = ThemeMode.LIGHT, selectedTabIndex = 0) {
        BerandaScreen(
            state = state,
            pendingQuickLog = quickLog,
            mediaManager = NoOpMediaManager,
            onTogglePrivacyBlur = {},
            onOpenNewTransaction = {},
            onOpenQuickLogForm = {},
            onDismissQuickLog = {},
            onOpenTransactionDetail = {},
            onNavigateToTransaksi = {},
            onNavigateToNabung = {},
            onNavigateToPengaturan = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun BerandaDarkPreview() {
    val state = remember { previewSampleState(ThemeMode.DARK) }
    val quickLog = remember { previewQuickLog() }
    SakuPreviewShell(themeMode = ThemeMode.DARK, selectedTabIndex = 0) {
        BerandaScreen(
            state = state,
            pendingQuickLog = quickLog,
            mediaManager = NoOpMediaManager,
            onTogglePrivacyBlur = {},
            onOpenNewTransaction = {},
            onOpenQuickLogForm = {},
            onDismissQuickLog = {},
            onOpenTransactionDetail = {},
            onNavigateToTransaksi = {},
            onNavigateToNabung = {},
            onNavigateToPengaturan = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun TransaksiLightPreview() {
    val state = remember { previewSampleState(ThemeMode.LIGHT) }
    SakuPreviewShell(themeMode = ThemeMode.LIGHT, selectedTabIndex = 1) {
        TransaksiScreen(
            state = state,
            mediaManager = NoOpMediaManager,
            onOpenNewTransaction = {},
            onOpenTransactionDetail = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun NabungLightPreview() {
    val state = remember { previewSampleState(ThemeMode.LIGHT) }
    SakuPreviewShell(themeMode = ThemeMode.LIGHT, selectedTabIndex = 2) {
        NabungScreen(
            state = state,
            mediaManager = NoOpMediaManager,
            onOpenCreateGoal = {},
            onOpenEditGoal = {},
            onOpenDeposit = {},
            onOpenWithdraw = {},
            onDeleteGoal = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun PengaturanLightPreview() {
    val state = remember { previewSampleState(ThemeMode.LIGHT) }
    SakuPreviewShell(themeMode = ThemeMode.LIGHT, selectedTabIndex = 3) {
        PengaturanScreen(
            state = state,
            syncInProgress = false,
            isNotificationListenerEnabled = true,
            onSelectThemeMode = {},
            onTogglePrivacyBlur = {},
            onOpenAccountsManagement = {},
            onOpenCategoriesManagement = {},
            onOpenBudgetSettings = {},
            onOpenEWalletSettings = {},
            onOpenNotificationAccessSettings = {},
            onTriggerDemoQuickLog = {},
            onExportZip = {},
            onImportZip = {},
            onConnectOrUploadDrive = {},
            onDownloadDrive = {},
            onDisconnectDrive = {},
            onOpenDriveGuide = {},
            onToggleEWalletEnabled = {},
            onSelectAccentColor = {},
            onReplayOnboarding = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun OnboardingLightPreview() {
    SakuTheme(themeMode = ThemeMode.LIGHT) {
        OnboardingScreen(onFinish = {})
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun OnboardingDarkPreview() {
    SakuTheme(themeMode = ThemeMode.DARK) {
        OnboardingScreen(onFinish = {})
    }
}
