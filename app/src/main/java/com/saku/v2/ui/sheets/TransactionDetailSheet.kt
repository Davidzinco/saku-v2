package com.saku.v2.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.saku.v2.data.MediaManagerContract
import com.saku.v2.data.model.SakuAppState
import com.saku.v2.data.model.SakuStateCalculator
import com.saku.v2.data.model.Transaction
import com.saku.v2.data.model.TransactionType
import com.saku.v2.ui.components.formatIndonesianDateTime
import com.saku.v2.ui.components.transactionTypeLabel
import com.saku.v2.ui.theme.SakuTheme
import com.saku.v2.ui.theme.tabularNums

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailSheet(
    transaction: Transaction,
    state: SakuAppState,
    mediaManager: MediaManagerContract,
    onEdit: (Transaction) -> Unit,
    onDelete: (Transaction) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = SakuTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var revealAmount by remember(transaction.id, state.preferences.privacyBlur) {
        mutableStateOf(!state.preferences.privacyBlur)
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showFullscreenReceipt by remember { mutableStateOf(false) }

    val sourceAccount = remember(state.accounts, transaction.accountId) {
        state.accounts.firstOrNull { it.id == transaction.accountId }
    }
    val destAccount = remember(state.accounts, transaction.toAccountId) {
        transaction.toAccountId?.let { id -> state.accounts.firstOrNull { it.id == id } }
    }
    val category = remember(state.categories, transaction.categoryId) {
        transaction.categoryId?.let { id -> state.categories.firstOrNull { it.id == id } }
    }
    val linkedGoal = remember(state.savingsGoals, transaction.savingsGoalId) {
        transaction.savingsGoalId?.let { id -> state.savingsGoals.firstOrNull { it.id == id } }
    }

    val (semanticTint, prefix) = when (transaction.type) {
        TransactionType.EXPENSE -> colors.expense to "-"
        TransactionType.INCOME -> colors.income to "+"
        TransactionType.TRANSFER -> colors.primary to ""
    }

    val transactionTitle = remember(transaction.note, category?.name, transaction.type) {
        transaction.note.ifBlank { category?.name ?: transactionTypeLabel(transaction.type) }
    }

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
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top row: plain bold semantic text (no capsule pill) + 34dp circular close button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = transactionTypeLabel(transaction.type),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = semanticTint
                )

                SakuCircularCloseButton(onDismiss = onDismiss)
            }

            // Amount + transaction title directly underneath (eye reveal toggle only when privacyBlur is active)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = if (state.preferences.privacyBlur) 12.dp else 0.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    val formattedAmount = SakuStateCalculator.formatRupiah(
                        amount = transaction.amount,
                        masked = !revealAmount
                    )
                    Text(
                        text = if (revealAmount) "$prefix$formattedAmount" else formattedAmount,
                        style = MaterialTheme.typography.displayMedium.tabularNums.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (revealAmount) semanticTint else colors.textPrimary
                    )
                    Text(
                        text = transactionTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (state.preferences.privacyBlur) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(colors.secondarySurface)
                            .clickable { revealAmount = !revealAmount },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (revealAmount) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = "Tampilkan atau sembunyikan nominal",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Linked savings goal banner: neutral secondarySurface bordered card
            if (linkedGoal != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.secondarySurface)
                        .border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Savings,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Terhubung ke target tabungan \u2022 ${linkedGoal.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }

            // Clean border-first metadata card — NO colored dots
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.sheetSurface)
                    .border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (transaction.type == TransactionType.TRANSFER) {
                    DetailCleanRow(
                        label = "Alur Transfer",
                        value = "${sourceAccount?.name ?: "Akun Asal"} \u2192 ${destAccount?.name ?: "Akun Tujuan"}"
                    )
                } else {
                    DetailCleanRow(
                        label = "Akun",
                        value = sourceAccount?.name ?: "Akun"
                    )
                    HorizontalDivider(color = colors.cardBorderSubtle)
                    DetailCleanRow(
                        label = "Kategori",
                        value = category?.name ?: "Tanpa Kategori"
                    )
                }

                HorizontalDivider(color = colors.cardBorderSubtle)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Waktu",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    Text(
                        text = formatIndonesianDateTime(transaction.timestampEpochMs),
                        style = MaterialTheme.typography.titleSmall.tabularNums.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                }

                if (transaction.note.isNotBlank()) {
                    HorizontalDivider(color = colors.cardBorderSubtle)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Catatan",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                        Text(
                            text = transaction.note,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textPrimary
                        )
                    }
                }
            }

            // Receipt image preview if attached
            if (!transaction.receiptFileName.isNullOrBlank()) {
                val context = LocalContext.current
                val receiptFile = remember(transaction.receiptFileName) {
                    mediaManager.resolveMediaFile(transaction.receiptFileName)
                }
                val receiptPreviewRequest = remember(receiptFile, context) {
                    ImageRequest.Builder(context)
                        .data(receiptFile)
                        .size(1024)
                        .build()
                }
                val receiptSizeLabel = remember(receiptFile) {
                    val bytes = runCatching {
                        if (receiptFile.exists()) receiptFile.length() else 0L
                    }.getOrDefault(0L)
                    if (bytes > 0L) {
                        val sizeKb = ((bytes + 1023L) / 1024L).coerceAtLeast(1L)
                        "WebP \u2022 $sizeKb KB"
                    } else {
                        "WebP"
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Foto Struk",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary
                        )
                        Text(
                            text = receiptSizeLabel,
                            style = MaterialTheme.typography.labelMedium.tabularNums,
                            color = colors.textMuted
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.secondarySurface)
                            .border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(16.dp))
                            .clickable { showFullscreenReceipt = true }
                    ) {
                        AsyncImage(
                            model = receiptPreviewRequest,
                            contentDescription = "Foto struk transaksi",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Top-right 36dp Soft Cobalt square expand button
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.primaryContainer)
                                .border(1.dp, colors.primaryBorder, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInFull,
                                contentDescription = "Perbesar foto struk",
                                tint = colors.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Bottom action buttons: Soft Rose Hapus + Royal Cobalt Edit Transaksi
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.expenseContainer,
                        contentColor = colors.expense
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = colors.expense.copy(alpha = 0.28f)
                    )
                ) {
                    Text(
                        text = "Hapus",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                Button(
                    onClick = { onEdit(transaction) },
                    modifier = Modifier
                        .weight(1.45f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    )
                ) {
                    Text(
                        text = "Edit Transaksi",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = colors.sheetSurface,
            title = {
                Text(
                    text = "Hapus transaksi ini?",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Saldo akun${if (linkedGoal != null) " dan progres target tabungan" else ""} akan otomatis disesuaikan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(transaction)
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

    if (showFullscreenReceipt && !transaction.receiptFileName.isNullOrBlank()) {
        val context = LocalContext.current
        val receiptFile = remember(transaction.receiptFileName) {
            mediaManager.resolveMediaFile(transaction.receiptFileName)
        }
        val fullscreenRequest = remember(receiptFile, context) {
            ImageRequest.Builder(context)
                .data(receiptFile)
                .size(1600)
                .build()
        }
        Dialog(
            onDismissRequest = { showFullscreenReceipt = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.92f))
                    .clickable { showFullscreenReceipt = false }
                    .padding(16.dp)
            ) {
                AsyncImage(
                    model = fullscreenRequest,
                    contentDescription = "Foto struk ukuran penuh",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.Center)
                )
                IconButton(
                    onClick = { showFullscreenReceipt = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 16.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup pratinjau",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailCleanRow(
    label: String,
    value: String
) {
    val colors = SakuTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
