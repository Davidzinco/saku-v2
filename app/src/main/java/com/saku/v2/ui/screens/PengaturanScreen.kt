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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.saku.v2.data.model.SakuAppState
import com.saku.v2.data.model.SakuStateCalculator
import com.saku.v2.data.model.ThemeMode
import com.saku.v2.ui.components.IndonesianLocale
import com.saku.v2.ui.liquidglass.LiquidGlassButton
import com.saku.v2.ui.liquidglass.LiquidGlassCard
import com.saku.v2.ui.liquidglass.LiquidGlassToggle
import com.saku.v2.ui.theme.SakuAccentPalette
import com.saku.v2.ui.theme.SakuTheme
import com.saku.v2.ui.theme.tabularNums
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val SyncTimestampFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM, HH:mm", IndonesianLocale)

private val ThemeModeOptions: List<Pair<ThemeMode, String>> = listOf(
    ThemeMode.LIGHT to "Terang",
    ThemeMode.DARK to "Gelap",
    ThemeMode.SYSTEM to "Sistem"
)

private val TileSlate = Color(0xFF475569)
private val TileCobalt = Color(0xFF2563EB)
private val TilePurple = Color(0xFF7C3AED)
private val TileAmber = Color(0xFFD97706)
private val TileTeal = Color(0xFF0D9488)

@Composable
fun PengaturanScreen(
    state: SakuAppState,
    syncInProgress: Boolean,
    isNotificationListenerEnabled: Boolean,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onTogglePrivacyBlur: () -> Unit,
    onOpenAccountsManagement: () -> Unit,
    onOpenCategoriesManagement: () -> Unit,
    onOpenBudgetSettings: () -> Unit,
    onOpenEWalletSettings: () -> Unit,
    onOpenNotificationAccessSettings: () -> Unit,
    onTriggerDemoQuickLog: () -> Unit,
    onExportZip: () -> Unit,
    onImportZip: () -> Unit,
    onConnectOrUploadDrive: () -> Unit,
    onDownloadDrive: () -> Unit = {},
    onDisconnectDrive: () -> Unit = {},
    onOpenDriveGuide: () -> Unit,
    onToggleEWalletEnabled: (Boolean) -> Unit = {},
    onSelectAccentColor: (Long) -> Unit = {},
    onReplayOnboarding: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    @Suppress("UNUSED_VARIABLE")
    val unusedDownload = onDownloadDrive
    @Suppress("UNUSED_VARIABLE")
    val unusedDisconnect = onDisconnectDrive

    val colors = SakuTheme.colors
    val prefs = state.preferences
    val driveMeta = state.driveSyncMeta

    val activeAccounts = remember(state.accounts) { state.accounts.filter { !it.isArchived } }
    val activeAccountCount = activeAccounts.size
    val activeAccountNamesPreview = remember(activeAccounts) {
        activeAccounts.take(3).joinToString(", ") { it.name }
    }
    val nonSystemCategoryCount = remember(state.categories) {
        state.categories.count { !it.isSystem }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "status_spacer", contentType = "status_spacer") {
            Spacer(modifier = Modifier.statusBarsPadding())
        }

        item(key = "header", contentType = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Pengaturan",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.textPrimary
                )
                Text(
                    text = "Tampilan, deteksi Quick-Log, dan pencadangan data",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
        }

        // Section 1: Tampilan & Privasi
        item(key = "appearance_privacy", contentType = "appearance_privacy") {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                SectionEyebrow(title = "TAMPILAN & PRIVASI")
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Tema Tampilan",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                ThemeModeSegmentedControl(
                    selectedMode = prefs.themeMode,
                    onSelectMode = onSelectThemeMode
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Palet Warna (6 Swatches)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Palet Warna",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SakuAccentPalette.forEach { colorHex ->
                            val isSelected = prefs.accentColorHex == colorHex
                            val swatchColor = Color(colorHex)
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .then(
                                        if (isSelected) {
                                            Modifier
                                                .border(2.dp, swatchColor, CircleShape)
                                                .padding(3.dp)
                                        } else {
                                            Modifier.padding(1.dp)
                                        }
                                    )
                                    .clickable { onSelectAccentColor(colorHex) }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = colors.cardBorderSubtle, thickness = 0.8.dp)
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onTogglePrivacyBlur),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsSolidIconTile(
                            icon = Icons.Rounded.VisibilityOff,
                            backgroundColor = TileSlate
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Privacy Mode",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Samarkan nominal saldo di beranda",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    LiquidGlassToggle(
                        checked = prefs.privacyBlur,
                        onCheckedChange = { onTogglePrivacyBlur() }
                    )
                }
            }
        }

        // Section 2: Keuangan
        item(key = "finance_settings", contentType = "finance_settings") {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                SectionEyebrow(title = "KEUANGAN")
                Spacer(modifier = Modifier.height(8.dp))

                SettingsNavigationRow(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    tileColor = TileCobalt,
                    title = "Dompet & Sumber Dana",
                    subtitle = if (activeAccountNamesPreview.isNotEmpty()) {
                        "$activeAccountCount akun aktif \u2022 $activeAccountNamesPreview"
                    } else {
                        "$activeAccountCount akun aktif"
                    },
                    onClick = onOpenAccountsManagement
                )

                HorizontalDivider(
                    color = colors.cardBorderSubtle,
                    thickness = 0.8.dp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                SettingsNavigationRow(
                    icon = Icons.Rounded.LocalOffer,
                    tileColor = TilePurple,
                    title = "Kelola Kategori",
                    subtitle = "$nonSystemCategoryCount kategori pengeluaran & masuk",
                    onClick = onOpenCategoriesManagement
                )

                HorizontalDivider(
                    color = colors.cardBorderSubtle,
                    thickness = 0.8.dp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                SettingsNavigationRow(
                    icon = Icons.Rounded.PieChart,
                    tileColor = TileAmber,
                    title = "Budget Bulanan",
                    subtitle = "${
                        SakuStateCalculator.formatRupiah(
                            amount = prefs.monthlyBudget,
                            masked = prefs.privacyBlur
                        )
                    } / bulan",
                    onClick = onOpenBudgetSettings
                )
            }
        }

        // Section 3: Notifikasi E-Wallet
        item(key = "ewallet_quicklog", contentType = "ewallet_quicklog") {
            val isFullyActive = isNotificationListenerEnabled && prefs.eWalletListenerEnabled
            val statusLabel = when {
                isFullyActive -> "Aktif"
                !isNotificationListenerEnabled -> "Perlu Izin"
                else -> "Nonaktif"
            }
            val statusTint = when {
                isFullyActive -> colors.income
                !isNotificationListenerEnabled -> colors.warning
                else -> colors.textSecondary
            }

            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionEyebrow(title = "NOTIFIKASI E-WALLET")
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = statusTint
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsSolidIconTile(
                            icon = if (isFullyActive) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                            backgroundColor = TileTeal
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Quick-Log E-Wallet & Bank",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${prefs.enabledEWalletPackages.size} aplikasi dipantau otomatis",
                                style = MaterialTheme.typography.bodySmall.tabularNums,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    LiquidGlassToggle(
                        checked = prefs.eWalletListenerEnabled,
                        onCheckedChange = onToggleEWalletEnabled
                    )
                }

                if (!isNotificationListenerEnabled) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.warningContainer)
                            .border(0.75.dp, colors.warning.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenNotificationAccessSettings)
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = colors.warning,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Izin akses notifikasi belum aktif",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Beri Izin",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.warning
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassButton(
                        onClick = onOpenEWalletSettings,
                        isPrimary = false,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Text(
                            text = "Atur E-Wallet",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textPrimary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    LiquidGlassButton(
                        onClick = onTriggerDemoQuickLog,
                        isPrimary = false,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Text(
                            text = "Uji Simulasi",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textPrimary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Section 4: Backup & Google Drive Sync
        item(key = "backup_and_drive", contentType = "backup_and_drive") {
            val connectedEmail = driveMeta.connectedEmail
            val isDriveConnected = !connectedEmail.isNullOrBlank()

            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionEyebrow(title = "BACKUP & GOOGLE DRIVE SYNC")
                    if (syncInProgress) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = colors.primary
                            )
                            Text(
                                text = "Sinkron...",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primary
                            )
                        }
                    } else {
                        Text(
                            text = if (isDriveConnected) "Tersinkron" else "Drive",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isDriveConnected) colors.income else colors.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isDriveConnected) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.secondarySurface)
                            .border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenDriveGuide)
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsSolidIconTile(
                            icon = Icons.Rounded.CloudQueue,
                            backgroundColor = TileCobalt
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = connectedEmail,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = driveMeta.lastSyncedEpochMs?.let {
                                    "Terakhir sinkron: ${formatSyncTimestamp(it)}"
                                } ?: "Terhubung \u2022 Ketuk untuk kelola",
                                style = MaterialTheme.typography.bodySmall.tabularNums,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        LiquidGlassButton(
                            onClick = onConnectOrUploadDrive,
                            isPrimary = true,
                            enabled = !syncInProgress,
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(
                                text = "Upload",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.onPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.secondarySurface)
                            .border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Sinkronkan arsip ZIP ke folder aplikasi pribadi di Google Drive Anda.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LiquidGlassButton(
                                onClick = onConnectOrUploadDrive,
                                isPrimary = true,
                                enabled = !syncInProgress,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                            ) {
                                Text(
                                    text = "Hubungkan Akun Google",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.onPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            TextButton(
                                onClick = onOpenDriveGuide,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Panduan OAuth",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassButton(
                        onClick = onExportZip,
                        isPrimary = false,
                        enabled = !syncInProgress,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Text(
                            text = "Export Backup (.zip)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    LiquidGlassButton(
                        onClick = onImportZip,
                        isPrimary = false,
                        enabled = !syncInProgress,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Text(
                            text = "Restore (.zip)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        item(key = "guide", contentType = "card") {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(18.dp)
            ) {
                SectionEyebrow("PANDUAN & PENGENALAN")
                Spacer(modifier = Modifier.height(6.dp))
                SettingsNavigationRow(
                    icon = Icons.Rounded.AutoAwesome,
                    tileColor = TileCobalt,
                    title = "Pengenalan Fitur Saku V2",
                    subtitle = "Lihat ulang panduan singkat fitur utama",
                    onClick = onReplayOnboarding
                )
            }
        }

        item(key = "footer", contentType = "footer") {
            Text(
                text = "Saku V2 \u2022 Pengelola Keuangan Pribadi",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun SectionEyebrow(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = SakuTheme.colors.textSecondary,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun ThemeModeSegmentedControl(
    selectedMode: ThemeMode,
    onSelectMode: (ThemeMode) -> Unit
) {
    val colors = SakuTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.secondarySurface)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ThemeModeOptions.forEach { (mode, label) ->
            val selected = mode == selectedMode
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) colors.sheetSurface else Color.Transparent)
                    .then(
                        if (selected) {
                            Modifier.border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(10.dp))
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onSelectMode(mode) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) colors.primary else colors.textSecondary,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun SettingsSolidIconTile(
    icon: ImageVector,
    backgroundColor: Color
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsNavigationRow(
    icon: ImageVector,
    tileColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = SakuTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsSolidIconTile(
                icon = icon,
                backgroundColor = tileColor
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.tabularNums,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = colors.textMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

private fun formatSyncTimestamp(epochMs: Long): String {
    val zoned = Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault())
    return zoned.format(SyncTimestampFormatter)
}
