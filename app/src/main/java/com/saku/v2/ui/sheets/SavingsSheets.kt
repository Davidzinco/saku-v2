package com.saku.v2.ui.sheets

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.saku.v2.data.MediaManagerContract
import com.saku.v2.data.model.SakuAppState
import com.saku.v2.data.model.SakuStateCalculator
import com.saku.v2.data.model.SavingsGoal
import com.saku.v2.ui.components.SakuTintedIconBadge
import com.saku.v2.ui.components.accountTypeLabel
import com.saku.v2.ui.components.sakuIconForKey
import com.saku.v2.ui.theme.SakuTheme
import com.saku.v2.ui.theme.tabularNums
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

// Saku V2.2 vibrant palette swatches
internal val SAKU_MINERAL_SWATCHES: List<Long> = listOf(
    0xFF2563EBL, // Royal Cobalt
    0xFF475569L, // Slate Steel
    0xFF16A34AL, // Emerald Green
    0xFFDC2626L, // Crimson Red
    0xFFD97706L, // Warm Amber
    0xFF6B7280L, // Cool Grey
    0xFF7C3AEDL, // Vivid Violet
    0xFF0D9488L  // Deep Teal
)

internal val SAKU_GOAL_ICONS: List<String> = listOf(
    "savings",
    "shield",
    "flight",
    "home",
    "favorite",
    "card_giftcard",
    "shopping_bag",
    "commute",
    "trending_up"
)

internal val SAKU_EMOJI_KEYS: List<String> = listOf(
    "emoji:\u2615",
    "emoji:\uD83D\uDECD\uFE0F",
    "emoji:\uD83D\uDE97",
    "emoji:\u2708\uFE0F",
    "emoji:\u2764\uFE0F",
    "emoji:\uD83D\uDCB0",
    "emoji:\uD83C\uDFE0",
    "emoji:\uD83C\uDFAC",
    "emoji:\uD83D\uDC8A",
    "emoji:\uD83C\uDF81"
)

private val GOAL_TARGET_PRESETS: List<Pair<String, Long>> = listOf(
    "2,5 jt" to 2_500_000L,
    "5 jt" to 5_000_000L,
    "10 jt" to 10_000_000L,
    "25 jt" to 25_000_000L
)

private val DEPOSIT_QUICK_CHIPS: List<Pair<String, Long>> = listOf(
    "100rb" to 100_000L,
    "250rb" to 250_000L,
    "500rb" to 500_000L,
    "1 jt" to 1_000_000L
)

private val IndonesianGoalDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsGoalFormSheet(
    initialGoal: SavingsGoal?,
    mediaManager: MediaManagerContract,
    onSave: (
        name: String,
        targetAmount: Long,
        coverFileName: String?,
        deadlineEpochMs: Long?,
        colorHex: Long,
        iconKey: String,
        existingGoal: SavingsGoal?
    ) -> Unit,
    onDelete: ((SavingsGoal) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val colors = SakuTheme.colors
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember(initialGoal?.id) { mutableStateOf(initialGoal?.name ?: "") }
    var targetAmountText by remember(initialGoal?.id) {
        mutableStateOf(initialGoal?.targetAmount?.toString() ?: "")
    }
    var coverFileName by remember(initialGoal?.id) { mutableStateOf(initialGoal?.coverFileName) }
    var deadlineEpochMs by remember(initialGoal?.id) { mutableStateOf(initialGoal?.deadlineEpochMs) }
    var colorHex by remember(initialGoal?.id) {
        mutableLongStateOf(initialGoal?.colorHex ?: SAKU_MINERAL_SWATCHES.first())
    }
    var iconKey by remember(initialGoal?.id) { mutableStateOf(initialGoal?.iconKey ?: "savings") }

    var isImportingCover by remember { mutableStateOf(false) }
    var coverError by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isImportingCover = true
                coverError = null
                mediaManager.importCoverWebp(uri).fold(
                    onSuccess = { importedFileName -> coverFileName = importedFileName },
                    onFailure = { coverError = "Gagal mengimpor foto sampul" }
                )
                isImportingCover = false
            }
        }
    }

    val parsedTarget = targetAmountText.filter(Char::isDigit).toLongOrNull() ?: 0L
    val canSave = name.isNotBlank() && parsedTarget > 0L && !isImportingCover

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.sheetSurface,
        contentColor = colors.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SakuSheetHeader(
                title = if (initialGoal == null) "Target Tabungan Baru" else "Edit Target Tabungan",
                subtitle = "Atur nominal, foto sampul WebP, dan tenggat waktu",
                onDismiss = onDismiss
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Target") },
                placeholder = { Text("Contoh: Dana Darurat, Liburan Kyoto") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = RoundedCornerShape(14.dp),
                colors = sakuOutlinedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            SakuNominalTextField(
                value = targetAmountText,
                onValueChange = { targetAmountText = it.filter(Char::isDigit).take(13) },
                label = "Nominal Target",
                placeholder = "10.000.000"
            )

            // Quick presets for target amount
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GOAL_TARGET_PRESETS.forEach { (label, amount) ->
                    val isSelected = parsedTarget == amount
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) colors.primaryContainer else colors.secondarySurface
                            )
                            .border(
                                width = if (isSelected) 1.dp else 0.75.dp,
                                color = if (isSelected) colors.primaryBorder else colors.cardBorderSubtle,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { targetAmountText = amount.toString() }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.tabularNums.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = if (isSelected) colors.primary else colors.textPrimary
                        )
                    }
                }
            }

            // Cover Photo (WebP) Section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Foto Sampul (Opsional)",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary
                )

                val resolvedFile = remember(coverFileName) {
                    coverFileName?.takeIf { it.isNotBlank() }?.let { mediaManager.resolveMediaFile(it) }
                }

                if (resolvedFile != null && resolvedFile.exists()) {
                    val context = LocalContext.current
                    val coverRequest = remember(resolvedFile, context) {
                        ImageRequest.Builder(context)
                            .data(resolvedFile)
                            .size(1024)
                            .build()
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(16.dp))
                    ) {
                        AsyncImage(
                            model = coverRequest,
                            contentDescription = "Pratinjau sampul target",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.Black.copy(alpha = 0.72f))
                                    .clickable {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Ganti",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(colors.expense.copy(alpha = 0.92f))
                                    .clickable { coverFileName = null }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Hapus",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.secondarySurface)
                            .border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(14.dp))
                            .clickable(enabled = !isImportingCover) {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.primaryContainer)
                                .border(1.dp, colors.primaryBorder, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isImportingCover) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = colors.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isImportingCover) "Mengompresi gambar ke WebP..." else "Pilih Foto Sampul dari Galeri",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Otomatis dikonversi ke WebP hemat ruang",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }

                coverError?.let { errorMsg ->
                    Text(
                        text = errorMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.expense
                    )
                }
            }

            // Optional Deadline Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Tenggat Waktu (Opsional)",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.secondarySurface)
                        .border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(14.dp))
                        .clickable { showDatePicker = true }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = deadlineEpochMs?.let { formatIndonesianDate(it) }
                                ?: "Tanpa tenggat waktu",
                            style = MaterialTheme.typography.bodyMedium.tabularNums,
                            color = if (deadlineEpochMs != null) colors.textPrimary else colors.textSecondary
                        )
                    }
                    if (deadlineEpochMs != null) {
                        IconButton(
                            onClick = { deadlineEpochMs = null },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus tenggat",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // V2.2 Palette Swatches
            SakuMineralColorPicker(
                selectedColorHex = colorHex,
                onSelectColor = { colorHex = it }
            )

            // Icon & Emoji Picker
            SakuIconKeyPicker(
                iconKeys = SAKU_GOAL_ICONS,
                selectedIconKey = iconKey,
                accentColor = Color(colorHex),
                allowEmoji = true,
                onSelectIcon = { iconKey = it }
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    onSave(
                        name.trim(),
                        parsedTarget,
                        coverFileName,
                        deadlineEpochMs,
                        colorHex,
                        iconKey,
                        initialGoal
                    )
                    onDismiss()
                },
                enabled = canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                    disabledContainerColor = colors.primary.copy(alpha = 0.35f),
                    disabledContentColor = colors.onPrimary.copy(alpha = 0.7f)
                )
            ) {
                Text(
                    text = if (initialGoal == null) "Simpan Target" else "Perbarui Target",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
            }

            if (initialGoal != null && onDelete != null) {
                TextButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = colors.expense,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Hapus Target Ini",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.expense
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = deadlineEpochMs ?: (System.currentTimeMillis() + 30L * 86_400_000L)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        deadlineEpochMs = datePickerState.selectedDateMillis
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih", color = colors.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal", color = colors.textSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showDeleteConfirm && initialGoal != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = colors.sheetSurface,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text("Hapus Target Tabungan?") },
            text = {
                Text("Target \"${initialGoal.name}\" akan dihapus, namun transaksi riwayat setoran dan penarikan tetap tersimpan.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(initialGoal)
                        onDismiss()
                    }
                ) {
                    Text("Hapus", color = colors.expense)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Batal", color = colors.textSecondary)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsTransferSheet(
    goal: SavingsGoal,
    isDeposit: Boolean,
    state: SakuAppState,
    onConfirm: (goalId: String, amount: Long, accountId: String, note: String, isDeposit: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = SakuTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val privacyBlur = state.preferences.privacyBlur

    var isDepositMode by remember(goal.id, isDeposit) { mutableStateOf(isDeposit) }

    val savedAmount = remember(state, goal.id) {
        SakuStateCalculator.savingsGoalSavedMap(state)[goal.id] ?: 0L
    }
    val balancesByAccountId = remember(state) {
        SakuStateCalculator.accountBalancesMap(state)
    }
    val activeAccounts = remember(state.accounts) {
        state.accounts.filter { !it.isArchived }
    }

    var amountText by remember(goal.id, isDeposit) { mutableStateOf("") }
    var selectedAccountId by remember(goal.id, activeAccounts) {
        mutableStateOf(activeAccounts.firstOrNull()?.id ?: "")
    }
    var note by remember(goal.id, isDeposit) { mutableStateOf("") }

    val parsedAmount = amountText.filter(Char::isDigit).toLongOrNull() ?: 0L
    val exceedsSaved = !isDepositMode && parsedAmount > savedAmount
    val selectedAccountBalance = balancesByAccountId[selectedAccountId] ?: 0L
    val lowAccountBalanceWarning = isDepositMode &&
        selectedAccountId.isNotBlank() &&
        parsedAmount > 0L &&
        parsedAmount > selectedAccountBalance

    val canConfirm = parsedAmount > 0L &&
        selectedAccountId.isNotBlank() &&
        !exceedsSaved

    val safeTarget = goal.targetAmount.coerceAtLeast(1L)
    val currentFraction = (savedAmount.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)
    val currentPct = ((savedAmount.toDouble() / safeTarget.toDouble()) * 100.0).roundToInt().coerceIn(0, 999)
    val projectedSaved = if (isDepositMode) {
        savedAmount + parsedAmount
    } else {
        (savedAmount - parsedAmount).coerceAtLeast(0L)
    }
    val projectedFraction = (projectedSaved.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)
    val projectedPct = ((projectedSaved.toDouble() / safeTarget.toDouble()) * 100.0).roundToInt().coerceIn(0, 999)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.sheetSurface,
        contentColor = colors.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SakuSheetHeader(
                title = if (isDepositMode) "Setor Tabungan" else "Tarik Tabungan",
                subtitle = "${goal.name} \u2022 Terkumpul ${SakuStateCalculator.formatRupiah(savedAmount, masked = privacyBlur)}",
                onDismiss = onDismiss
            )

            // V2.2 2-way segmented toggle: secondarySurface track + sheetSurface active pill with Cobalt text
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.secondarySurface)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isDepositMode) colors.sheetSurface else Color.Transparent)
                        .then(
                            if (isDepositMode) {
                                Modifier.border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(10.dp))
                            } else {
                                Modifier
                            }
                        )
                        .clickable { isDepositMode = true }
                        .padding(vertical = 10.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SouthWest,
                        contentDescription = null,
                        tint = if (isDepositMode) colors.primary else colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Setor Tabungan",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isDepositMode) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (isDepositMode) colors.primary else colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (!isDepositMode) colors.sheetSurface else Color.Transparent)
                        .then(
                            if (!isDepositMode) {
                                Modifier.border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(10.dp))
                            } else {
                                Modifier
                            }
                        )
                        .clickable { isDepositMode = false }
                        .padding(vertical = 10.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NorthEast,
                        contentDescription = null,
                        tint = if (!isDepositMode) colors.primary else colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Tarik Tabungan",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (!isDepositMode) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (!isDepositMode) colors.primary else colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Live Progress Preview Card: Royal Cobalt base + Green projected delta segment
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.secondarySurface)
                    .border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Progres ${goal.name}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                    Text(
                        text = if (parsedAmount > 0L) "$currentPct% \u2192 $projectedPct%" else "$currentPct%",
                        style = MaterialTheme.typography.labelLarge.tabularNums.copy(fontWeight = FontWeight.Bold),
                        color = if (isDepositMode) colors.income else colors.expense
                    )
                }

                // Dual-tone 7dp capsule bar: Royal Cobalt base + Emerald projected delta
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.cardBorderSubtle)
                ) {
                    if (isDepositMode) {
                        if (projectedFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(projectedFraction)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .background(colors.income.copy(alpha = 0.65f))
                            )
                        }
                        if (currentFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(currentFraction)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .background(colors.primary)
                            )
                        }
                    } else {
                        if (currentFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(currentFraction)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .background(colors.expense.copy(alpha = 0.45f))
                            )
                        }
                        if (projectedFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(projectedFraction)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .background(colors.primary)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Setelah ${if (isDepositMode) "setor" else "tarik"}: ${
                            SakuStateCalculator.formatRupiah(projectedSaved, masked = privacyBlur)
                        }",
                        style = MaterialTheme.typography.bodySmall.tabularNums,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Target ${SakuStateCalculator.formatRupiah(goal.targetAmount, masked = privacyBlur)}",
                        style = MaterialTheme.typography.bodySmall.tabularNums,
                        color = colors.textMuted,
                        maxLines = 1
                    )
                }
            }

            // Neutral secondarySurface ledger sync info banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.secondarySurface)
                    .border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isDepositMode) {
                        "Setoran otomatis dicatat sebagai Pengeluaran (Tabungan) di Ledger."
                    } else {
                        "Penarikan otomatis dicatat sebagai Pemasukan (Tabungan) di Ledger."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }

            // Cobalt-bordered Nominal field + 4 equal-width chips
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isDepositMode) "Nominal Setoran" else "Nominal Penarikan",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter(Char::isDigit).take(13) },
                    modifier = Modifier.fillMaxWidth(),
                    prefix = {
                        Text(
                            text = "Rp ",
                            style = MaterialTheme.typography.headlineMedium.tabularNums,
                            color = colors.textMuted
                        )
                    },
                    placeholder = {
                        Text(
                            text = "250.000",
                            style = MaterialTheme.typography.headlineMedium.tabularNums,
                            color = colors.textMuted
                        )
                    },
                    textStyle = MaterialTheme.typography.headlineMedium.tabularNums.copy(
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    ),
                    singleLine = true,
                    isError = exceedsSaved,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    visualTransformation = RupiahGroupingVisualTransformation,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.primary,
                        focusedContainerColor = colors.sheetSurface,
                        unfocusedContainerColor = colors.sheetSurface,
                        errorBorderColor = colors.expense,
                        cursorColor = colors.primary
                    )
                )

                if (exceedsSaved) {
                    Text(
                        text = "Melebihi dana tabungan tersimpan (${SakuStateCalculator.formatRupiah(savedAmount, masked = privacyBlur)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.expense
                    )
                } else if (lowAccountBalanceWarning) {
                    val accName = activeAccounts.firstOrNull { it.id == selectedAccountId }?.name ?: "akun"
                    Text(
                        text = "Catatan: saldo $accName saat ini ${SakuStateCalculator.formatRupiah(selectedAccountBalance, masked = privacyBlur)}.",
                        style = MaterialTheme.typography.bodySmall.tabularNums,
                        color = colors.warning
                    )
                }

                // 4 equal-width quick nominal chips
                val chips = remember(isDepositMode, savedAmount) {
                    if (!isDepositMode && savedAmount > 0L) {
                        listOf(
                            "100rb" to 100_000L,
                            "250rb" to 250_000L,
                            "500rb" to 500_000L,
                            "Semua" to savedAmount
                        )
                    } else {
                        DEPOSIT_QUICK_CHIPS
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chips.forEach { (label, value) ->
                        val isSelected = parsedAmount == value && value > 0L
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) colors.primaryContainer else colors.secondarySurface
                                )
                                .border(
                                    width = if (isSelected) 1.dp else 0.75.dp,
                                    color = if (isSelected) colors.primaryBorder else colors.cardBorderSubtle,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { amountText = value.toString() }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.tabularNums.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (isSelected) colors.primary else colors.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Account Selector: Soft Cobalt selected card + Cobalt donut radio vs neutral secondarySurface unselected
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isDepositMode) "Pilih Sumber Dana" else "Pilih Akun Tujuan",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary
                )

                if (activeAccounts.isEmpty()) {
                    Text(
                        text = "Tidak ada akun aktif. Aktifkan akun di Pengaturan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.expense
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        activeAccounts.forEach { account ->
                            val isSelected = account.id == selectedAccountId
                            val balance = balancesByAccountId[account.id] ?: 0L

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isSelected) colors.primaryContainer else colors.secondarySurface
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 0.75.dp,
                                        color = if (isSelected) colors.primary else colors.cardBorderSubtle,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { selectedAccountId = account.id }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    SakuTintedIconBadge(
                                        iconKey = account.iconKey,
                                        tint = if (isSelected) colors.primary else colors.textSecondary,
                                        containerColor = if (isSelected) colors.primaryContainer else colors.sheetSurface,
                                        size = 38.dp,
                                        filled = isSelected
                                    )
                                    Column {
                                        Text(
                                            text = account.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isSelected) colors.primary else colors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${accountTypeLabel(account.type)} \u2022 Saldo ${
                                                SakuStateCalculator.formatRupiah(balance, masked = privacyBlur)
                                            }",
                                            style = MaterialTheme.typography.bodySmall.tabularNums,
                                            color = colors.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                // Cobalt donut radio when selected, grey 1.5dp ring when unselected
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(colors.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(Color.White)
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .border(1.5.dp, colors.textMuted.copy(alpha = 0.45f), CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                placeholder = {
                    Text(
                        text = if (isDepositMode) "Sisihan tabungan ${goal.name}" else "Pencairan ${goal.name}",
                        color = colors.textMuted
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.cardBorderSubtle,
                    focusedContainerColor = colors.secondarySurface,
                    unfocusedContainerColor = colors.secondarySurface,
                    cursorColor = colors.primary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            val actionVerb = if (isDepositMode) "Setor" else "Tarik"
            val confirmLabel = if (parsedAmount > 0L) {
                "Konfirmasi $actionVerb ${SakuStateCalculator.formatRupiah(parsedAmount)}"
            } else {
                "Konfirmasi $actionVerb"
            }

            // Full-width Royal Cobalt CTA button
            Button(
                onClick = {
                    onConfirm(goal.id, parsedAmount, selectedAccountId, note.trim(), isDepositMode)
                    onDismiss()
                },
                enabled = canConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                    disabledContainerColor = colors.primary.copy(alpha = 0.35f),
                    disabledContentColor = colors.onPrimary.copy(alpha = 0.7f)
                )
            ) {
                Text(
                    text = confirmLabel,
                    style = MaterialTheme.typography.titleSmall.tabularNums.copy(fontWeight = FontWeight.SemiBold)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
internal fun SakuCircularCloseButton(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = SakuTheme.colors
    Box(
        modifier = modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(colors.secondarySurface)
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Tutup",
            tint = colors.textSecondary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
internal fun SakuSheetHeader(
    title: String,
    subtitle: String? = null,
    subtitleColor: Color = SakuTheme.colors.textSecondary,
    onDismiss: () -> Unit
) {
    val colors = SakuTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.tabularNums,
                    color = subtitleColor
                )
            }
        }
        SakuCircularCloseButton(onDismiss = onDismiss)
    }
}

@Composable
internal fun SakuNominalTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    isError: Boolean = false,
    supportingError: String? = null
) {
    val colors = SakuTheme.colors
    val numeric = value.filter(Char::isDigit).toLongOrNull() ?: 0L

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            prefix = {
                Text(
                    text = "Rp ",
                    style = MaterialTheme.typography.titleMedium.tabularNums,
                    color = colors.textSecondary
                )
            },
            textStyle = MaterialTheme.typography.titleMedium.tabularNums.copy(fontWeight = FontWeight.Bold),
            singleLine = true,
            isError = isError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            visualTransformation = RupiahGroupingVisualTransformation,
            shape = RoundedCornerShape(14.dp),
            colors = sakuOutlinedFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        if (supportingError != null) {
            Text(
                text = supportingError,
                style = MaterialTheme.typography.bodySmall,
                color = colors.expense
            )
        } else if (numeric > 0L) {
            Text(
                text = "= ${SakuStateCalculator.formatRupiah(numeric)}",
                style = MaterialTheme.typography.labelMedium.tabularNums,
                color = colors.primary
            )
        }
    }
}

@Composable
internal fun SakuQuickChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = SakuTheme.colors
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) colors.primaryContainer else colors.secondarySurface)
            .border(
                width = if (isSelected) 1.dp else 0.75.dp,
                color = if (isSelected) colors.primaryBorder else colors.cardBorderSubtle,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.tabularNums,
            color = if (isSelected) colors.primary else colors.textPrimary,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
internal fun SakuMineralColorPicker(
    selectedColorHex: Long,
    onSelectColor: (Long) -> Unit
) {
    val colors = SakuTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Palet Warna",
            style = MaterialTheme.typography.labelLarge,
            color = colors.textSecondary
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(SAKU_MINERAL_SWATCHES) { hex ->
                val isSelected = hex == selectedColorHex
                val swatchColor = Color(hex)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .then(
                            if (isSelected) {
                                Modifier.border(2.5.dp, colors.textPrimary, CircleShape)
                            } else {
                                Modifier.border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                            }
                        )
                        .clickable { onSelectColor(hex) },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SakuIconKeyPicker(
    iconKeys: List<String>,
    selectedIconKey: String,
    accentColor: Color,
    onSelectIcon: (String) -> Unit,
    allowEmoji: Boolean = true
) {
    val colors = SakuTheme.colors
    val displayAccent = remember(accentColor, colors.isDark) {
        accentColor.liftForDarkSurface(colors.isDark)
    }
    var isEmojiMode by remember { mutableStateOf(allowEmoji && selectedIconKey.startsWith("emoji:")) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (allowEmoji) "Ikon & Emoji" else "Ikon",
                style = MaterialTheme.typography.labelLarge,
                color = colors.textSecondary
            )
            if (allowEmoji) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.secondarySurface)
                        .border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(10.dp))
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (!isEmojiMode) colors.primaryContainer else Color.Transparent)
                            .then(
                                if (!isEmojiMode) {
                                    Modifier.border(0.75.dp, colors.primaryBorder, RoundedCornerShape(8.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { isEmojiMode = false }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Ikon",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (!isEmojiMode) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = if (!isEmojiMode) colors.primary else colors.textSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isEmojiMode) colors.primaryContainer else Color.Transparent)
                            .then(
                                if (isEmojiMode) {
                                    Modifier.border(0.75.dp, colors.primaryBorder, RoundedCornerShape(8.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { isEmojiMode = true }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Emoji",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isEmojiMode) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = if (isEmojiMode) colors.primary else colors.textSecondary
                        )
                    }
                }
            }
        }

        if (isEmojiMode && allowEmoji) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(SAKU_EMOJI_KEYS) { emojiKey ->
                    val isSelected = emojiKey == selectedIconKey
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) colors.primaryContainer else colors.secondarySurface
                            )
                            .border(
                                width = if (isSelected) 1.5.dp else 0.75.dp,
                                color = if (isSelected) colors.primary else colors.cardBorderSubtle,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectIcon(emojiKey) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = emojiKey.removePrefix("emoji:"),
                            fontSize = 20.sp
                        )
                    }
                }
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(iconKeys) { key ->
                    val isSelected = key == selectedIconKey
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) colors.primaryContainer else colors.secondarySurface
                            )
                            .border(
                                width = if (isSelected) 1.5.dp else 0.75.dp,
                                color = if (isSelected) colors.primary else colors.cardBorderSubtle,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectIcon(key) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = sakuIconForKey(key),
                            contentDescription = key,
                            tint = if (isSelected) displayAccent else colors.textSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

internal fun Color.liftForDarkSurface(isDark: Boolean): Color {
    if (!isDark || luminance() >= 0.26f) return this
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(toArgb(), hsv)
    hsv[1] = hsv[1].coerceAtMost(0.56f)
    hsv[2] = hsv[2].coerceAtLeast(0.78f)
    return Color(android.graphics.Color.HSVToColor(hsv))
}

internal fun resolveMineralAccent(colorHex: Long, isDark: Boolean, fallback: Color): Color {
    if (colorHex == 0L) return fallback
    return Color(colorHex).liftForDarkSurface(isDark)
}

@Composable
internal fun sakuOutlinedFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = SakuTheme.colors.primary,
    unfocusedBorderColor = SakuTheme.colors.cardBorderSubtle,
    focusedLabelColor = SakuTheme.colors.primary,
    unfocusedLabelColor = SakuTheme.colors.textSecondary,
    focusedTextColor = SakuTheme.colors.textPrimary,
    unfocusedTextColor = SakuTheme.colors.textPrimary,
    focusedContainerColor = SakuTheme.colors.sheetSurface,
    unfocusedContainerColor = SakuTheme.colors.secondarySurface,
    cursorColor = SakuTheme.colors.primary,
    errorBorderColor = SakuTheme.colors.expense,
    errorLabelColor = SakuTheme.colors.expense,
    errorTextColor = SakuTheme.colors.textPrimary
)

internal fun formatIndonesianDate(epochMs: Long): String {
    val zone = ZoneId.systemDefault()
    val date = Instant.ofEpochMilli(epochMs).atZone(zone).toLocalDate()
    return date.format(IndonesianGoalDateFormatter)
}
