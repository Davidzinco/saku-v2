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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.saku.v2.data.MediaManagerContract
import com.saku.v2.data.model.SakuAppState
import com.saku.v2.data.model.SakuStateCalculator
import com.saku.v2.data.model.SavingsGoal
import com.saku.v2.ui.components.IndonesianLocale
import com.saku.v2.ui.components.SakuEmptyState
import com.saku.v2.ui.components.SakuTintedIconBadge
import com.saku.v2.ui.components.sakuIconForKey
import com.saku.v2.ui.liquidglass.LiquidGlassButton
import com.saku.v2.ui.liquidglass.LiquidGlassCard
import com.saku.v2.ui.sheets.resolveMineralAccent
import com.saku.v2.ui.theme.SakuTheme
import com.saku.v2.ui.theme.tabularNums
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

private val GoalDeadlineFullFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy", IndonesianLocale)

private val GoalDeadlineMonthFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("MMM yyyy", IndonesianLocale)

@Composable
fun NabungScreen(
    state: SakuAppState,
    mediaManager: MediaManagerContract,
    onOpenCreateGoal: () -> Unit,
    onOpenEditGoal: (SavingsGoal) -> Unit,
    onOpenDeposit: (SavingsGoal) -> Unit,
    onOpenWithdraw: (SavingsGoal) -> Unit,
    onDeleteGoal: (SavingsGoal) -> Unit = {},
    modifier: Modifier = Modifier
) {
    @Suppress("UNUSED_VARIABLE")
    val unusedDelete = onDeleteGoal

    val colors = SakuTheme.colors
    val privacyBlur = state.preferences.privacyBlur
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val savedByGoalId = remember(state) { SakuStateCalculator.savingsGoalSavedMap(state) }

    val goalSnapshots = remember(state.savingsGoals, savedByGoalId) {
        state.savingsGoals.map { goal ->
            val saved = savedByGoalId[goal.id] ?: 0L
            val reached = goal.targetAmount > 0L && saved >= goal.targetAmount
            GoalSnapshot(goal = goal, saved = saved, isReached = reached)
        }.sortedWith(
            compareBy<GoalSnapshot> { it.isReached }
                .thenBy { it.goal.deadlineEpochMs ?: Long.MAX_VALUE }
                .thenByDescending { it.goal.createdAtEpochMs }
        )
    }

    val priorityGoalId = remember(goalSnapshots) {
        goalSnapshots.firstOrNull { !it.isReached }?.goal?.id
    }
    val totalSaved = remember(savedByGoalId) { savedByGoalId.values.sum() }
    val totalTarget = remember(state.savingsGoals) {
        state.savingsGoals.sumOf { it.targetAmount.coerceAtLeast(0L) }
    }
    val reachedCount = remember(goalSnapshots) { goalSnapshots.count { it.isReached } }
    val activeCount = goalSnapshots.size - reachedCount

    val displayedGoals = remember(goalSnapshots, selectedTab) {
        if (selectedTab == 0) {
            goalSnapshots.filter { !it.isReached }
        } else {
            goalSnapshots.filter { it.isReached }
        }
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Nabung",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Target tabungan & alokasi impian",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                LiquidGlassButton(
                    onClick = onOpenCreateGoal,
                    isPrimary = true,
                    modifier = Modifier.height(42.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = colors.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Target Baru",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        item(key = "hero_summary", contentType = "hero_summary") {
            SavingsHeroCard(
                totalSaved = totalSaved,
                totalTarget = totalTarget,
                activeCount = activeCount,
                reachedCount = reachedCount,
                selectedTab = selectedTab,
                onSelectTab = { selectedTab = it },
                privacyBlur = privacyBlur
            )
        }

        if (goalSnapshots.isEmpty()) {
            item(key = "empty_goals", contentType = "empty_goals") {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    SakuEmptyState(
                        icon = Icons.Rounded.Savings,
                        title = "Belum ada target tabungan",
                        subtitle = "Buat target pertama untuk dana darurat, perjalanan, atau kebutuhan khusus."
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    LiquidGlassButton(
                        onClick = onOpenCreateGoal,
                        isPrimary = true,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = colors.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Buat Target Baru",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onPrimary
                        )
                    }
                }
            }
        } else if (displayedGoals.isEmpty()) {
            item(key = "empty_tab_goals", contentType = "empty_goals") {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    SakuEmptyState(
                        icon = Icons.Rounded.Savings,
                        title = if (selectedTab == 0) "Semua target telah tercapai" else "Belum ada target tercapai",
                        subtitle = if (selectedTab == 0) {
                            "Hebat! Buat target baru untuk melanjutkan rencana tabunganmu."
                        } else {
                            "Terus setor ke target aktif hingga 100% tercapai."
                        }
                    )
                }
            }
        } else {
            items(
                items = displayedGoals,
                key = { it.goal.id },
                contentType = { "savings_goal" }
            ) { snapshot ->
                SavingsGoalCard(
                    snapshot = snapshot,
                    isPriority = !snapshot.isReached && snapshot.goal.id == priorityGoalId,
                    privacyBlur = privacyBlur,
                    mediaManager = mediaManager,
                    onClickCard = { onOpenEditGoal(snapshot.goal) },
                    onDeposit = { onOpenDeposit(snapshot.goal) },
                    onWithdraw = { onOpenWithdraw(snapshot.goal) }
                )
            }
        }

        item(key = "transaction_link_footnote", contentType = "footnote") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = "Setiap setor & tarik tercatat otomatis di transaksi.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private data class GoalSnapshot(
    val goal: SavingsGoal,
    val saved: Long,
    val isReached: Boolean
)

@Composable
private fun SavingsHeroCard(
    totalSaved: Long,
    totalTarget: Long,
    activeCount: Int,
    reachedCount: Int,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    privacyBlur: Boolean
) {
    val colors = SakuTheme.colors
    val progress = if (totalTarget > 0L) {
        (totalSaved.toFloat() / totalTarget.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val percent = if (totalTarget > 0L) {
        ((totalSaved.toDouble() / totalTarget.toDouble()) * 100.0).roundToInt().coerceIn(0, 999)
    } else {
        0
    }

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TOTAL TABUNGAN",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(colors.secondarySurface)
                    .border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "$percent% tercapai",
                    style = MaterialTheme.typography.labelMedium.tabularNums,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = SakuStateCalculator.formatRupiah(totalSaved, masked = privacyBlur),
            style = MaterialTheme.typography.displayMedium.tabularNums.copy(
                fontWeight = FontWeight.ExtraBold
            ),
            color = colors.textPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (totalTarget > 0L) {
                "dari total target ${SakuStateCalculator.formatRupiah(totalTarget, masked = privacyBlur)}"
            } else {
                "Tambahkan target untuk memantau progres"
            },
            style = MaterialTheme.typography.bodySmall.tabularNums,
            color = colors.textSecondary
        )

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(colors.secondarySurface)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.primary)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Interactive 2-Tab Segmented Switcher (Aktif / Tercapai)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(colors.secondarySurface)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SavingsFilterTab(
                label = "Aktif ($activeCount)",
                selected = selectedTab == 0,
                onClick = { onSelectTab(0) },
                modifier = Modifier.weight(1f)
            )
            SavingsFilterTab(
                label = "Tercapai ($reachedCount)",
                selected = selectedTab == 1,
                onClick = { onSelectTab(1) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SavingsFilterTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = SakuTheme.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) colors.sheetSurface else Color.Transparent)
            .then(
                if (selected) {
                    Modifier.border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(10.dp))
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.tabularNums,
            color = if (selected) colors.primary else colors.textSecondary,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun SavingsGoalCard(
    snapshot: GoalSnapshot,
    isPriority: Boolean,
    privacyBlur: Boolean,
    mediaManager: MediaManagerContract,
    onClickCard: () -> Unit,
    onDeposit: () -> Unit,
    onWithdraw: () -> Unit
) {
    val colors = SakuTheme.colors
    val goal = snapshot.goal
    val saved = snapshot.saved
    val rawAccentColor = remember(goal.colorHex, colors.primary) {
        if (goal.colorHex != 0L) Color(goal.colorHex) else colors.primary
    }
    val accentColor = remember(goal.colorHex, colors.isDark, colors.primary) {
        resolveMineralAccent(goal.colorHex, colors.isDark, colors.primary)
    }
    val progress = if (goal.targetAmount > 0L) {
        (saved.toFloat() / goal.targetAmount.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val percent = if (goal.targetAmount > 0L) {
        ((saved.toDouble() / goal.targetAmount.toDouble()) * 100.0).roundToInt().coerceIn(0, 999)
    } else {
        0
    }

    val context = LocalContext.current
    val coverFile = remember(goal.coverFileName) {
        goal.coverFileName?.takeIf { it.isNotBlank() }?.let { mediaManager.resolveMediaFile(it) }
    }
    val hasCover = coverFile != null && coverFile.exists()
    val coverRequest = remember(coverFile, context) {
        coverFile?.let { file ->
            ImageRequest.Builder(context)
                .data(file)
                .size(800, 320)
                .build()
        }
    }

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(0.dp),
        onClick = onClickCard
    ) {
        if (hasCover) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
            ) {
                AsyncImage(
                    model = coverRequest,
                    contentDescription = goal.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.22f),
                                    Color.Black.copy(alpha = 0.45f),
                                    Color.Black.copy(alpha = 0.72f)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.18f))
                            .border(0.75.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (goal.iconKey.startsWith("emoji:")) {
                            Text(
                                text = goal.iconKey.removePrefix("emoji:"),
                                style = MaterialTheme.typography.titleMedium
                            )
                        } else {
                            Icon(
                                imageVector = sakuIconForKey(goal.iconKey),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = goal.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val coverSubtitle = when {
                            snapshot.isReached -> "Target tercapai \u2022 Foto Sampul"
                            goal.deadlineEpochMs != null -> "${formatCoverDeadline(goal.deadlineEpochMs)} \u2022 Foto Sampul"
                            else -> "Foto Sampul"
                        }
                        Text(
                            text = coverSubtitle,
                            style = MaterialTheme.typography.labelSmall.tabularNums,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.20f))
                            .border(0.75.dp, Color.White.copy(alpha = 0.42f), RoundedCornerShape(50))
                            .padding(horizontal = 11.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "$percent%",
                            style = MaterialTheme.typography.labelMedium.tabularNums,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.secondarySurface.copy(alpha = if (colors.isDark) 0.55f else 0.50f))
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SakuTintedIconBadge(
                        iconKey = goal.iconKey,
                        tint = rawAccentColor,
                        containerColor = rawAccentColor.copy(alpha = if (colors.isDark) 0.22f else 0.12f),
                        size = 42.dp,
                        filled = false
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = goal.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (snapshot.isReached) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = colors.income,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Target tercapai",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.income
                                )
                            }
                        } else if (goal.deadlineEpochMs != null) {
                            DeadlineBadge(deadlineEpochMs = goal.deadlineEpochMs)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colors.sheetSurface)
                            .border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(50))
                            .padding(horizontal = 11.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "$percent%",
                            style = MaterialTheme.typography.labelMedium.tabularNums,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = SakuStateCalculator.formatRupiah(saved, masked = privacyBlur),
                    style = MaterialTheme.typography.titleLarge.tabularNums.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    modifier = Modifier.alignByBaseline()
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "/ ${SakuStateCalculator.formatRupiah(goal.targetAmount, masked = privacyBlur)}",
                    style = MaterialTheme.typography.bodySmall.tabularNums,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.alignByBaseline()
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.secondarySurface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (snapshot.isReached) colors.income else accentColor)
                )
            }

            if (!snapshot.isReached || isPriority) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!snapshot.isReached && !privacyBlur) {
                        val remaining = (goal.targetAmount - saved).coerceAtLeast(0L)
                        Text(
                            text = "Kurang ${SakuStateCalculator.formatRupiah(remaining)}",
                            style = MaterialTheme.typography.labelMedium.tabularNums,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    if (isPriority) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(colors.secondarySurface)
                                .border(0.75.dp, colors.cardBorderSubtle, RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Prioritas",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlassButton(
                    onClick = onDeposit,
                    isPrimary = true,
                    tint = colors.primary,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowDownward,
                        contentDescription = null,
                        tint = colors.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Setor",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onPrimary,
                        maxLines = 1
                    )
                }

                LiquidGlassButton(
                    onClick = onWithdraw,
                    isPrimary = false,
                    enabled = saved > 0L,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = null,
                        tint = if (saved > 0L) colors.textPrimary else colors.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Tarik",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (saved > 0L) colors.textPrimary else colors.textMuted,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun DeadlineBadge(deadlineEpochMs: Long) {
    val colors = SakuTheme.colors
    val zone = remember { ZoneId.systemDefault() }
    val deadlineText = remember(deadlineEpochMs) {
        val date = Instant.ofEpochMilli(deadlineEpochMs).atZone(zone).toLocalDate()
        val today = LocalDate.now(zone)
        val daysLeft = ChronoUnit.DAYS.between(today, date)
        val formattedDate = date.format(GoalDeadlineFullFormatter)
        when {
            daysLeft < 0 -> "Lewat tenggat \u2022 $formattedDate"
            daysLeft == 0L -> "Jatuh tempo hari ini"
            daysLeft <= 60L -> "$daysLeft hari lagi \u2022 $formattedDate"
            else -> "Target $formattedDate"
        }
    }

    Text(
        text = deadlineText,
        style = MaterialTheme.typography.labelSmall.tabularNums,
        color = colors.textSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

private fun formatCoverDeadline(deadlineEpochMs: Long): String {
    val date = Instant.ofEpochMilli(deadlineEpochMs).atZone(ZoneId.systemDefault()).toLocalDate()
    return "Target ${date.format(GoalDeadlineMonthFormatter)}"
}
