package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HorseProfileEntity
import com.example.data.HorseSeedData
import com.example.data.SubscriptionTier
import com.example.data.SwipeDirection
import com.example.ui.PastureUiState
import com.example.ui.RainbowSpectrumColors
import com.example.ui.components.HorseDetailSheet
import com.example.ui.components.ProgrammaticSwipe
import com.example.ui.components.RainbowPastureBackdrop
import com.example.ui.components.SwipeCardStack
import com.example.ui.theme.PastureSageBright
import com.example.ui.theme.SunsetGoldBright
import com.example.ui.theme.WhoaCrimson
import kotlin.math.roundToInt

private val CarrotOrange = Color(0xFFEF6C00)

@Composable
fun PastureScreen(
    uiState: PastureUiState,
    onSwipeHorse: (HorseProfileEntity, SwipeDirection) -> Unit,
    onRewind: () -> Unit,
    onOpenPaywall: (String?) -> Unit,
    onSelectVibe: (String) -> Unit,
    onUpdateMaxDistance: (Int) -> Unit,
    onClearFilters: () -> Unit,
    onResetPasture: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingSwipe by remember { mutableStateOf<ProgrammaticSwipe?>(null) }
    var inspectedHorse by remember { mutableStateOf<HorseProfileEntity?>(null) }
    var showFilterSheet by remember { mutableStateOf(false) }

    val tier = uiState.subscriptionTier
    val topHorse = uiState.deckHorses.firstOrNull()
    val hasActiveFilters = uiState.selectedVibe != "All Vibes" || uiState.maxDistanceMiles < 25
    val canSuperNow = when (tier) {
        SubscriptionTier.FREE_DONKEY -> false
        SubscriptionTier.MONTHLY_STABLE -> uiState.monthlySuperNeighsLeft > 0
        SubscriptionTier.BIG_STUD_VIP -> true
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Animated rainbow sky & sparkles when BIG STUD VIP is active!
        if (tier.isUnicornMode) {
            RainbowPastureBackdrop()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Editorial Brand Header + Tier Upgrade Pill
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_neigh_icon_art),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Column {
                        Text(
                            text = if (tier.isUnicornMode) "Neigh VIP" else stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (hasActiveFilters) {
                                "${uiState.selectedVibe} · ≤ ${uiState.maxDistanceMiles} mi"
                            } else {
                                when (tier) {
                                    SubscriptionTier.FREE_DONKEY -> "Burro Basic (Donkeys only)"
                                    SubscriptionTier.MONTHLY_STABLE -> "Neigh+ · Real Horses & Carrots"
                                    SubscriptionTier.BIG_STUD_VIP -> "🦄 Unicorns · ∞ Super-Neighs"
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TierPillButton(
                        tier = tier,
                        onClick = { onOpenPaywall(null) }
                    )

                    Surface(
                        shape = CircleShape,
                        color = if (hasActiveFilters) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (hasActiveFilters) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline
                            }
                        )
                    ) {
                        IconButton(
                            onClick = { showFilterSheet = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("filter_pasture_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FilterList,
                                contentDescription = stringResource(R.string.action_filter_pasture),
                                tint = if (hasActiveFilters) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
            }

            // Main Card Deck Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                when {
                    !uiState.isLoaded -> {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }

                    uiState.deckHorses.isEmpty() -> {
                        EmptyPastureCard(
                            hasHiddenByFilters = uiState.totalUnseenCount > 0,
                            onClearFilters = onClearFilters,
                            onResetPasture = onResetPasture
                        )
                    }

                    else -> {
                        SwipeCardStack(
                            horses = uiState.deckHorses,
                            subscriptionTier = tier,
                            canSuperNeighNow = canSuperNow,
                            pendingSwipe = pendingSwipe,
                            onSwipeCommitted = { horse, direction ->
                                onSwipeHorse(horse, direction)
                            },
                            onProgrammaticSwipeConsumed = { pendingSwipe = null },
                            onOpenDetails = { horse -> inspectedHorse = horse }
                        )
                    }
                }
            }

            // Tactile 5-Button Action Dock (Rewind · Whoa · Carrot · Super Neigh · Neigh)
            Row(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Rewind
                SwipeActionCircleButton(
                    icon = Icons.Rounded.Replay,
                    contentDescription = stringResource(R.string.action_rewind),
                    tint = SunsetGoldBright,
                    containerColor = MaterialTheme.colorScheme.surface,
                    borderColor = SunsetGoldBright.copy(alpha = if (uiState.canRewind || tier.isDonkeyMode) 0.55f else 0.2f),
                    size = 48.dp,
                    iconSize = 22.dp,
                    enabled = uiState.canRewind || tier.isDonkeyMode,
                    locked = !tier.canRewind,
                    testTag = "rewind_button",
                    onClick = onRewind
                )

                // 2. Whoa (Pass)
                SwipeActionCircleButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.action_pass),
                    tint = WhoaCrimson,
                    containerColor = MaterialTheme.colorScheme.surface,
                    borderColor = WhoaCrimson.copy(alpha = if (topHorse != null) 0.45f else 0.18f),
                    size = 58.dp,
                    iconSize = 28.dp,
                    enabled = topHorse != null,
                    testTag = "pass_button",
                    onClick = {
                        topHorse?.let {
                            pendingSwipe = ProgrammaticSwipe(it.id, SwipeDirection.LEFT)
                        }
                    }
                )

                // 3. Give Carrot! (Unlocked on Monthly & Big Stud VIP)
                SwipeActionCircleButton(
                    icon = Icons.Rounded.CardGiftcard,
                    contentDescription = stringResource(R.string.action_carrot),
                    tint = Color.White,
                    containerColor = if (topHorse != null && tier.canGiftCarrots) CarrotOrange else MaterialTheme.colorScheme.surfaceVariant,
                    borderColor = if (tier.canGiftCarrots) Color.Transparent else CarrotOrange.copy(alpha = 0.5f),
                    size = 52.dp,
                    iconSize = 24.dp,
                    enabled = topHorse != null || !tier.canGiftCarrots,
                    locked = !tier.canGiftCarrots,
                    badgeLabel = if (tier.canGiftCarrots) "🥕" else null,
                    testTag = "carrot_gift_button",
                    onClick = {
                        if (!tier.canGiftCarrots) {
                            onOpenPaywall("Free-tier donkeys don't get carrots! Upgrade to Neigh+ Stable to gift crunchy carrots!")
                        } else {
                            topHorse?.let {
                                pendingSwipe = ProgrammaticSwipe(it.id, SwipeDirection.CARROT)
                            }
                        }
                    }
                )

                // 4. Super Neigh (Locked in Donkey, 3/session in Monthly, ∞ Rainbow in Big Stud VIP!)
                SwipeActionCircleButton(
                    icon = Icons.Rounded.Star,
                    contentDescription = stringResource(R.string.action_super_neigh),
                    tint = Color.White,
                    containerColor = if (topHorse != null && canSuperNow) SunsetGoldBright else MaterialTheme.colorScheme.surfaceVariant,
                    borderColor = if (tier.isUnicornMode) Color.Transparent else SunsetGoldBright.copy(alpha = 0.5f),
                    rainbowBackground = tier.isUnicornMode && topHorse != null,
                    size = 54.dp,
                    iconSize = 26.dp,
                    enabled = topHorse != null || !canSuperNow,
                    locked = tier.isDonkeyMode,
                    badgeLabel = when (tier) {
                        SubscriptionTier.FREE_DONKEY -> null
                        SubscriptionTier.MONTHLY_STABLE -> "${uiState.monthlySuperNeighsLeft}"
                        SubscriptionTier.BIG_STUD_VIP -> "∞"
                    },
                    testTag = "super_neigh_button",
                    onClick = {
                        if (!canSuperNow) {
                            val msg = if (tier.isDonkeyMode) {
                                "Donkeys can't Super Neigh! Upgrade to Neigh+ Stable or unlock BIG STUD VIP!"
                            } else {
                                "You used all 3 monthly Super Neighs! Unlock THE BIG STUD PACKAGE so Super-Neighs never stop!"
                            }
                            onOpenPaywall(msg)
                        } else {
                            topHorse?.let {
                                pendingSwipe = ProgrammaticSwipe(it.id, SwipeDirection.SUPER)
                            }
                        }
                    }
                )

                // 5. Neigh / Hee-Haw (Like)
                SwipeActionCircleButton(
                    icon = Icons.Rounded.Favorite,
                    contentDescription = stringResource(R.string.action_like),
                    tint = Color.White,
                    containerColor = if (topHorse != null) PastureSageBright else MaterialTheme.colorScheme.surfaceVariant,
                    borderColor = Color.Transparent,
                    rainbowBorder = tier.isUnicornMode && topHorse != null,
                    size = 58.dp,
                    iconSize = 28.dp,
                    enabled = topHorse != null,
                    testTag = "like_button",
                    onClick = {
                        topHorse?.let {
                            pendingSwipe = ProgrammaticSwipe(it.id, SwipeDirection.RIGHT)
                        }
                    }
                )
            }
        }
    }

    inspectedHorse?.let { horse ->
        HorseDetailSheet(
            horse = horse,
            subscriptionTier = tier,
            showSwipeActions = true,
            onDismiss = { inspectedHorse = null },
            onSwipeAction = { direction ->
                if (direction == SwipeDirection.SUPER && !canSuperNow) {
                    onOpenPaywall("Upgrade to fire Super Neighs!")
                } else {
                    pendingSwipe = ProgrammaticSwipe(horse.id, direction)
                }
            }
        )
    }

    if (showFilterSheet) {
        FilterPastureSheet(
            selectedVibe = uiState.selectedVibe,
            maxDistanceMiles = uiState.maxDistanceMiles,
            onApply = { vibe, dist ->
                onSelectVibe(vibe)
                onUpdateMaxDistance(dist)
                showFilterSheet = false
            },
            onDismiss = { showFilterSheet = false }
        )
    }
}

@Composable
private fun TierPillButton(
    tier: SubscriptionTier,
    onClick: () -> Unit
) {
    val label = when (tier) {
        SubscriptionTier.FREE_DONKEY -> "Upgrade"
        SubscriptionTier.MONTHLY_STABLE -> "Neigh+"
        SubscriptionTier.BIG_STUD_VIP -> "BIG STUD"
    }

    val modifier = if (tier.isUnicornMode) {
        Modifier
            .clip(CircleShape)
            .background(Brush.linearGradient(RainbowSpectrumColors))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("tier_upgrade_pill")
    } else {
        Modifier
            .clip(CircleShape)
            .background(
                if (tier.isDonkeyMode) SunsetGoldBright else MaterialTheme.colorScheme.primaryContainer
            )
            .border(
                1.dp,
                if (tier.isDonkeyMode) Color(0xFFB57200) else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("tier_upgrade_pill")
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = if (tier.isUnicornMode) Icons.Rounded.AutoAwesome else Icons.Rounded.WorkspacePremium,
            contentDescription = "Subscription tier",
            tint = if (tier.isDonkeyMode || tier.isUnicornMode) Color(0xFF231300) else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = if (tier.isDonkeyMode || tier.isUnicornMode) Color(0xFF231300) else MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun SwipeActionCircleButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    containerColor: Color,
    borderColor: Color,
    size: Dp,
    iconSize: Dp,
    enabled: Boolean,
    testTag: String,
    locked: Boolean = false,
    badgeLabel: String? = null,
    rainbowBackground: Boolean = false,
    rainbowBorder: Boolean = false,
    onClick: () -> Unit
) {
    Box(contentAlignment = Alignment.TopEnd) {
        val bgModifier = when {
            rainbowBackground -> Modifier.background(Brush.linearGradient(RainbowSpectrumColors), CircleShape)
            else -> Modifier
        }
        val borderStroke = when {
            rainbowBorder -> BorderStroke(2.5.dp, Brush.linearGradient(RainbowSpectrumColors))
            borderColor != Color.Transparent -> BorderStroke(1.5.dp, borderColor)
            else -> null
        }

        Surface(
            onClick = onClick,
            enabled = enabled,
            shape = CircleShape,
            color = if (rainbowBackground) Color.Transparent else containerColor,
            shadowElevation = if (enabled) 6.dp else 0.dp,
            border = borderStroke,
            modifier = Modifier
                .size(size)
                .then(bgModifier)
                .testTag(testTag)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = if (enabled && !locked) tint else tint.copy(alpha = 0.5f),
                    modifier = Modifier.size(iconSize)
                )
            }
        }

        if (locked) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .offset(x = 2.dp, y = (-2).dp)
                    .size(20.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Locked",
                        tint = MaterialTheme.colorScheme.background,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        } else if (badgeLabel != null) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.offset(x = 3.dp, y = (-3).dp)
            ) {
                Text(
                    text = badgeLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyPastureCard(
    hasHiddenByFilters: Boolean,
    onClearFilters: () -> Unit,
    onResetPasture: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Text(
                text = if (hasHiddenByFilters) {
                    "No equines match your filter"
                } else {
                    stringResource(R.string.empty_pasture_title)
                },
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (hasHiddenByFilters) {
                    "Try widening your paddock range or clearing your vibe filter to see more stablemates."
                } else {
                    stringResource(R.string.empty_pasture_subtitle)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = if (hasHiddenByFilters) onClearFilters else onResetPasture,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .height(50.dp)
                    .testTag(if (hasHiddenByFilters) "clear_filters_button" else "reset_pasture_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = if (hasHiddenByFilters) {
                        stringResource(R.string.action_clear_filters)
                    } else {
                        stringResource(R.string.action_reset_pasture)
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FilterPastureSheet(
    selectedVibe: String,
    maxDistanceMiles: Int,
    onApply: (String, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draftVibe by remember(selectedVibe) { mutableStateOf(selectedVibe) }
    var draftDistance by remember(maxDistanceMiles) { mutableFloatStateOf(maxDistanceMiles.toFloat()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = stringResource(R.string.filter_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "EQUESTRIAN VIBE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorseSeedData.vibeCategories.forEach { vibe ->
                        FilterChip(
                            selected = draftVibe == vibe,
                            onClick = { draftVibe = vibe },
                            label = { Text(vibe) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.filter_max_distance).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${draftDistance.roundToInt()} miles",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = draftDistance,
                    onValueChange = { draftDistance = it },
                    valueRange = 2f..30f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            Button(
                onClick = { onApply(draftVibe, draftDistance.roundToInt()) },
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("apply_filters_button")
            ) {
                Text(
                    text = stringResource(R.string.filter_apply),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
