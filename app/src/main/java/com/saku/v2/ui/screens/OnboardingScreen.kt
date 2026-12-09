package com.saku.v2.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saku.v2.ui.liquidglass.LiquidGlassButton
import com.saku.v2.ui.liquidglass.LiquidGlassCard
import com.saku.v2.ui.theme.SakuTheme
import com.saku.v2.ui.theme.tabularNums
import kotlinx.coroutines.launch

private val OnboardingTileCobalt = Color(0xFF2563EB)
private val OnboardingTileTeal = Color(0xFF0D9488)
private val OnboardingTileAmber = Color(0xFFD97706)
private val OnboardingTileSlate = Color(0xFF475569)
private val OnboardingTileEmerald = Color(0xFF059669)
private val OnboardingActionShape = RoundedCornerShape(14.dp)

@Immutable
private data class OnboardingPageSpec(
    val eyebrow: String,
    val title: String,
    val description: String
)

private val OnboardingPages: List<OnboardingPageSpec> = listOf(
    OnboardingPageSpec(
        eyebrow = "RINGKAS & CEPAT",
        title = "Catat keuangan dalam hitungan detik",
        description = "Pantau saldo seluruh rekening dan e-wallet sekaligus, lalu catat pengeluaran, pemasukan, atau pindah dana langsung dari Beranda."
    ),
    OnboardingPageSpec(
        eyebrow = "LIQUID GLASS DOCK",
        title = "Navigasi tahan & geser yang mulus",
        description = "Tahan dan geser jarimu di bilah kaca bawah dengan refraksi Liquid Glass dan getaran haptik halus untuk berpindah tab seketika."
    ),
    OnboardingPageSpec(
        eyebrow = "NABUNG & ANGGARAN",
        title = "Target tabungan dan budget terkendali",
        description = "Buat target tabungan dengan setor & tarik yang tercatat otomatis, sambil memantau batas anggaran bulanan secara real-time."
    ),
    OnboardingPageSpec(
        eyebrow = "PRIVAT & OTOMATIS",
        title = "Privasi terjaga, data selalu aman",
        description = "Aktifkan Mode Privasi, Quick-Log notifikasi e-wallet, serta cadangan lokal (.zip) atau sinkronisasi Google Drive kapan saja."
    )
)

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = SakuTheme.colors
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { OnboardingPages.size })
    val coroutineScope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage
    val isLastPage = currentPage == OnboardingPages.lastIndex

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvasGradientStart)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header: Brand badge + Step indicator + Skip button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(colors.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = null,
                        tint = colors.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "Saku V2",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Langkah ${currentPage + 1} dari ${OnboardingPages.size}",
                        style = MaterialTheme.typography.labelSmall.tabularNums,
                        color = colors.textMuted
                    )
                }
            }

            AnimatedVisibility(
                visible = !isLastPage,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                TextButton(
                    onClick = onFinish,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Lewati",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textSecondary
                    )
                }
            }
        }

        // Slide Content Pager
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 0,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            val spec = OnboardingPages[page]
            OnboardingSlideContent(
                pageIndex = page,
                spec = spec
            )
        }

        // Bottom Controls: Animated dots + Back / Primary CTA
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(OnboardingPages.size) { index ->
                    val selected = index == currentPage
                    val pillWidth by animateDpAsState(
                        targetValue = if (selected) 26.dp else 7.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "onboardingDotWidth"
                    )
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) colors.primary else colors.cardBorderSubtle,
                        label = "onboardingDotColor"
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.5.dp)
                            .height(7.dp)
                            .width(pillWidth)
                            .clip(CircleShape)
                            .background(pillColor)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentPage > 0) {
                    LiquidGlassButton(
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage((currentPage - 1).coerceAtLeast(0))
                            }
                        },
                        isPrimary = false,
                        shape = OnboardingActionShape,
                        modifier = Modifier
                            .width(52.dp)
                            .height(52.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Sebelumnya",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                LiquidGlassButton(
                    onClick = {
                        if (isLastPage) {
                            onFinish()
                        } else {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(currentPage + 1)
                            }
                        }
                    },
                    isPrimary = true,
                    shape = OnboardingActionShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isLastPage) "Mulai Pakai Saku" else "Lanjut",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.onPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = if (isLastPage) {
                                Icons.Rounded.Check
                            } else {
                                Icons.AutoMirrored.Rounded.ArrowForward
                            },
                            contentDescription = null,
                            tint = colors.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingSlideContent(
    pageIndex: Int,
    spec: OnboardingPageSpec
) {
    val colors = SakuTheme.colors
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Center
    ) {
        when (pageIndex) {
            0 -> HeroBalancePreviewCard()
            1 -> LiquidDockPreviewCard()
            2 -> SavingsBudgetPreviewCard()
            else -> PrivacyAutomationPreviewCard()
        }

        Spacer(modifier = Modifier.height(26.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(colors.primaryContainer)
                .border(0.75.dp, colors.primaryBorder, RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = spec.eyebrow,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                ),
                color = colors.primary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = spec.title,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                lineHeight = 31.sp
            ),
            color = colors.textPrimary
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = spec.description,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
            color = colors.textSecondary
        )
    }
}

@Composable
private fun HeroBalancePreviewCard() {
    val colors = SakuTheme.colors

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TOTAL SALDO",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.7.sp
                ),
                color = colors.textMuted
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.secondarySurface)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "3 Rekening Aktif",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Rp 18.450.000",
            style = MaterialTheme.typography.headlineMedium.tabularNums.copy(
                fontWeight = FontWeight.Bold
            ),
            color = colors.textPrimary
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MiniWalletChip(
                name = "BCA",
                amount = "15,2 jt",
                dotColor = OnboardingTileCobalt,
                modifier = Modifier.weight(1f)
            )
            MiniWalletChip(
                name = "GoPay",
                amount = "2,1 jt",
                dotColor = OnboardingTileTeal,
                modifier = Modifier.weight(1f)
            )
            MiniWalletChip(
                name = "Tunai",
                amount = "1,1 jt",
                dotColor = OnboardingTileEmerald,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = colors.cardBorderSubtle, thickness = 0.75.dp)
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MiniActionPill(
                label = "Keluar",
                icon = Icons.Rounded.ArrowUpward,
                tint = colors.expense,
                background = colors.expenseContainer,
                modifier = Modifier.weight(1f)
            )
            MiniActionPill(
                label = "Masuk",
                icon = Icons.Rounded.ArrowDownward,
                tint = colors.income,
                background = colors.secondarySurface,
                modifier = Modifier.weight(1f)
            )
            MiniActionPill(
                label = "Pindah",
                icon = Icons.Rounded.SwapHoriz,
                tint = colors.primary,
                background = colors.primaryContainer,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MiniWalletChip(
    name: String,
    amount: String,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = SakuTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colors.secondarySurface)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = amount,
            style = MaterialTheme.typography.labelMedium.tabularNums.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun MiniActionPill(
    label: String,
    icon: ImageVector,
    tint: Color,
    background: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .padding(vertical = 9.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = tint,
            maxLines = 1
        )
    }
}

@Composable
private fun LiquidDockPreviewCard() {
    val colors = SakuTheme.colors

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        // Subtle backdrop strip simulating scrollable content behind the floating glass dock
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.secondarySurface)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = colors.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Tahan & Geser Dock",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Beranda \u2192 Transaksi \u2192 Nabung \u2192 Pengaturan",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Floating Glass Dock Mock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(colors.glassSurfaceFallback)
                    .border(1.dp, colors.cardBorderSubtle, CircleShape)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockMockTab(
                    icon = Icons.Rounded.Home,
                    label = "Beranda",
                    selected = false,
                    modifier = Modifier.weight(1f)
                )
                DockMockTab(
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    label = "Transaksi",
                    selected = true,
                    modifier = Modifier.weight(1f)
                )
                DockMockTab(
                    icon = Icons.Rounded.Savings,
                    label = "Nabung",
                    selected = false,
                    modifier = Modifier.weight(1f)
                )
                DockMockTab(
                    icon = Icons.Rounded.Settings,
                    label = "Atur",
                    selected = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FeatureMicroBadge(
                text = "Refraksi Live",
                modifier = Modifier.weight(1f)
            )
            FeatureMicroBadge(
                text = "Haptik Tiap Tab",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DockMockTab(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = SakuTheme.colors
    Column(
        modifier = modifier
            .clip(CircleShape)
            .background(if (selected) colors.primaryContainer else Color.Transparent)
            .then(
                if (selected) {
                    Modifier.border(0.75.dp, colors.primaryBorder, CircleShape)
                } else {
                    Modifier
                }
            )
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) colors.primary else colors.textMuted,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) colors.primary else colors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FeatureMicroBadge(
    text: String,
    modifier: Modifier = Modifier
) {
    val colors = SakuTheme.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(colors.secondarySurface)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SavingsBudgetPreviewCard() {
    val colors = SakuTheme.colors

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        // Goal card row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(OnboardingTileTeal),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Savings,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Dana Darurat",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Rp 12,5 jt dari Rp 20 jt",
                        style = MaterialTheme.typography.labelSmall.tabularNums,
                        color = colors.textSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.primaryContainer)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "63%",
                    style = MaterialTheme.typography.labelMedium.tabularNums.copy(fontWeight = FontWeight.Bold),
                    color = colors.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(colors.secondarySurface)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.63f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(OnboardingTileTeal)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = colors.cardBorderSubtle, thickness = 0.75.dp)
        Spacer(modifier = Modifier.height(14.dp))

        // Monthly budget row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Anggaran Bulan Ini",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary
            )
            Text(
                text = "Rp 3,2 jt / Rp 5,0 jt",
                style = MaterialTheme.typography.labelSmall.tabularNums,
                color = colors.textSecondary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(colors.secondarySurface)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.64f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(colors.primary)
            )
        }
    }
}

@Composable
private fun PrivacyAutomationPreviewCard() {
    val colors = SakuTheme.colors

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        OnboardingCapabilityRow(
            icon = Icons.Rounded.VisibilityOff,
            tileColor = OnboardingTileSlate,
            title = "Mode Privasi Sekali Ketuk",
            subtitle = "Sembunyikan seluruh nominal saldo saat di tempat umum"
        )
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            color = colors.cardBorderSubtle,
            thickness = 0.75.dp
        )
        OnboardingCapabilityRow(
            icon = Icons.Rounded.NotificationsActive,
            tileColor = OnboardingTileAmber,
            title = "Quick-Log Notifikasi E-Wallet",
            subtitle = "Saran pencatatan otomatis dari transaksi GoPay, OVO & lainnya"
        )
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            color = colors.cardBorderSubtle,
            thickness = 0.75.dp
        )
        OnboardingCapabilityRow(
            icon = Icons.Rounded.CloudQueue,
            tileColor = OnboardingTileTeal,
            title = "Backup .zip & Google Drive",
            subtitle = "Ekspor & pulihkan data lengkap beserta foto struk kapan saja"
        )
    }
}

@Composable
private fun OnboardingCapabilityRow(
    icon: ImageVector,
    tileColor: Color,
    title: String,
    subtitle: String
) {
    val colors = SakuTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(tileColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
