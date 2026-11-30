package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SubscriptionTier
import com.example.ui.HorseAvatar
import com.example.ui.RainbowSpectrumColors
import com.example.ui.theme.PastureSageBright
import com.example.ui.theme.SaddleTerracotta
import com.example.ui.theme.SunsetGoldBright
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaywallSheet(
    currentTier: SubscriptionTier,
    reasonBanner: String?,
    onSelectTier: (SubscriptionTier) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var processingTier by remember { mutableStateOf<SubscriptionTier?>(null) }

    fun triggerFakeCheckout(tier: SubscriptionTier) {
        if (processingTier != null || tier == currentTier) return
        scope.launch {
            processingTier = tier
            delay(520L)
            processingTier = null
            onSelectTier(tier)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = SunsetGoldBright.copy(alpha = 0.2f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = SunsetGoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "HAYBUCKS PASSES",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.paywall_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.paywall_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            // Contextual Upsell Reason Banner (e.g. "Donkeys can't give carrots!")
            if (!reasonBanner.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = reasonBanner,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // TIER 3 — THE BIG STUD PACKAGE (Featured at top!)
            BigStudVipCard(
                isCurrent = currentTier == SubscriptionTier.BIG_STUD_VIP,
                isProcessing = processingTier == SubscriptionTier.BIG_STUD_VIP,
                onActivate = { triggerFakeCheckout(SubscriptionTier.BIG_STUD_VIP) }
            )

            // TIER 2 — MONTHLY SUBSCRIPTION (Neigh+ Stable)
            TierPlanCard(
                title = stringResource(R.string.tier_monthly_name),
                price = stringResource(R.string.tier_monthly_price),
                badgeText = "POPULAR",
                badgeColor = PastureSageBright,
                avatarKey = "chestnut",
                accentColor = SaddleTerracotta,
                perks = listOf(
                    "Unlock all 7 real thoroughbred, palomino & friesian breeds",
                    "Give away crunchy Carrots in Pasture & Chat (instant swoon!)",
                    "Rewind accidental Whoas & 3 Super Neighs per grazing session"
                ),
                isCurrent = currentTier == SubscriptionTier.MONTHLY_STABLE,
                isProcessing = processingTier == SubscriptionTier.MONTHLY_STABLE,
                ctaText = stringResource(R.string.paywall_activate_monthly),
                testTag = "paywall_select_monthly",
                onActivate = { triggerFakeCheckout(SubscriptionTier.MONTHLY_STABLE) }
            )

            // TIER 1 — FREE STARTER (Burro Basic / Donkeys!)
            TierPlanCard(
                title = stringResource(R.string.tier_free_name),
                price = stringResource(R.string.tier_free_price),
                badgeText = "HUMBLE",
                badgeColor = Color(0xFF7D6E63),
                avatarKey = "donkey_2",
                accentColor = Color(0xFF7D6E63),
                perks = listOf(
                    "Literally everyone (including YOU) is displayed as a donkey",
                    "Standard Hee-Haw & Whoa swipes only",
                    "No carrots, no rewinds, zero unicorn sparkles"
                ),
                isCurrent = currentTier == SubscriptionTier.FREE_DONKEY,
                isProcessing = processingTier == SubscriptionTier.FREE_DONKEY,
                ctaText = stringResource(R.string.paywall_activate_free),
                testTag = "paywall_select_free",
                onActivate = { triggerFakeCheckout(SubscriptionTier.FREE_DONKEY) }
            )

            // Parody Disclaimer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.paywall_disclaimer),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun BigStudVipCard(
    isCurrent: Boolean,
    isProcessing: Boolean,
    onActivate: () -> Unit
) {
    val rainbowBrush = Brush.linearGradient(RainbowSpectrumColors)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .border(2.5.dp, rainbowBrush, RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF2B124C),
                        Color(0xFF4A154B),
                        Color(0xFF1F2251)
                    )
                )
            )
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                HorseAvatar(
                    photoKey = "unicorn_4",
                    contentDescription = "Big Stud VIP Unicorn",
                    size = 64.dp,
                    rainbowRing = true,
                    ringWidth = 3.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = CircleShape,
                        color = SunsetGoldBright
                    ) {
                        Text(
                            text = "MOST UNHINGED VALUE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFF2B1900),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.tier_vip_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = stringResource(R.string.tier_vip_price),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFFFE599)
                    )
                }
            }

            val vipPerks = listOf(
                "UNICORNS EVERYWHERE — you & every match become rainbow unicorns!",
                "Rainbows, prism auras & glittering stardust across the pasture",
                "SUPER-NEIGHS NEVER STOP — infinite rainbow Super-Neighs on every swipe!",
                "Unlimited Golden Rainbow Carrots & instant mythic matches"
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                vipPerks.forEach { perk ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = SunsetGoldBright,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(16.dp)
                        )
                        Text(
                            text = perk,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFCEEFF)
                        )
                    }
                }
            }

            Button(
                onClick = onActivate,
                enabled = !isCurrent && !isProcessing,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = Color.White.copy(alpha = 0.16f)
                ),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCurrent) {
                            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.18f)))
                        } else {
                            rainbowBrush
                        }
                    )
                    .testTag("paywall_select_vip")
            ) {
                when {
                    isProcessing -> CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                    isCurrent -> {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.paywall_current_plan),
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White
                        )
                    }
                    else -> Text(
                        text = stringResource(R.string.paywall_activate_vip),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFF1D0A2E)
                    )
                }
            }
        }
    }
}

@Composable
private fun TierPlanCard(
    title: String,
    price: String,
    badgeText: String,
    badgeColor: Color,
    avatarKey: String,
    accentColor: Color,
    perks: List<String>,
    isCurrent: Boolean,
    isProcessing: Boolean,
    ctaText: String,
    testTag: String,
    onActivate: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isCurrent) 2.dp else 1.dp,
            color = if (isCurrent) accentColor else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HorseAvatar(
                    photoKey = avatarKey,
                    contentDescription = title,
                    size = 54.dp,
                    ringColor = accentColor,
                    ringWidth = 2.5.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = CircleShape,
                            color = badgeColor.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = price,
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                perks.forEach { perk ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(15.dp)
                        )
                        Text(
                            text = perk,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (isCurrent) {
                OutlinedButton(
                    onClick = {},
                    enabled = false,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag(testTag)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.paywall_current_plan))
                }
            } else {
                Button(
                    onClick = onActivate,
                    enabled = !isProcessing,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag(testTag)
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = ctaText,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
