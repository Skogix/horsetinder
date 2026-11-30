package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwipeRight
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HorseSeedData
import com.example.data.PastureStats
import com.example.data.SubscriptionTier
import com.example.data.UserHorseEntity
import com.example.ui.HorseAvatar
import com.example.ui.HorseImageMapper
import com.example.ui.RainbowSpectrumColors
import com.example.ui.theme.PastureSageBright
import com.example.ui.theme.SunsetGoldBright
import kotlin.math.roundToInt

private val CarrotOrange = Color(0xFFEF6C00)

@Composable
fun ProfileScreen(
    userHorse: UserHorseEntity,
    stats: PastureStats,
    onOpenPaywall: () -> Unit,
    onSaveProfile: (UserHorseEntity) -> Unit,
    onUpdateMaxDistance: (Int) -> Unit,
    onResetPasture: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditSheet by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    val tier = userHorse.subscriptionTier

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.profile_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                OutlinedButton(
                    onClick = { showEditSheet = true },
                    shape = CircleShape,
                    modifier = Modifier.testTag("edit_profile_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.profile_edit))
                }
            }

            // User Horse Hero Card (Literally a Donkey on Free, Real Horse on Monthly, Rainbow Unicorn on BIG STUD VIP!)
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = if (tier.isUnicornMode) {
                    BorderStroke(2.5.dp, Brush.linearGradient(RainbowSpectrumColors))
                } else {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                },
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorseAvatar(
                        photoKey = userHorse.displayAvatarKey(),
                        customPhotoUri = userHorse.displayCustomPhotoUri(),
                        contentDescription = userHorse.name,
                        size = 112.dp,
                        ringColor = MaterialTheme.colorScheme.primary,
                        rainbowRing = tier.isUnicornMode,
                        ringWidth = 4.dp
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${userHorse.name}, ${userHorse.ageYears}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${userHorse.displayBreed()} · ${userHorse.heightHands}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (tier.isDonkeyMode) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "You're currently displayed as a humble Donkey on Burro Basic. Upgrade to reveal your glorious purebred or go full Rainbow Unicorn!",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }

                    Text(
                        text = userHorse.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfilePill(
                            icon = Icons.Rounded.Cookie,
                            label = userHorse.favoriteTreat,
                            modifier = Modifier.weight(1f)
                        )
                        ProfilePill(
                            icon = Icons.Rounded.Favorite,
                            label = userHorse.lookingFor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Membership / Fake Monetization Card
            MembershipBannerCard(
                tier = tier,
                onManageTier = onOpenPaywall
            )

            // Pasture Telemetry Stats
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.profile_stats_title).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TelemetryTile(
                        icon = Icons.Rounded.SwipeRight,
                        label = stringResource(R.string.profile_stat_swipes),
                        value = "${stats.totalSwipes}",
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryTile(
                        icon = Icons.Rounded.Favorite,
                        label = stringResource(R.string.profile_stat_matches),
                        value = "${stats.totalMatches}",
                        accent = PastureSageBright,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TelemetryTile(
                        icon = Icons.Rounded.TrendingUp,
                        label = stringResource(R.string.profile_stat_rate),
                        value = "${stats.matchRatePercent}%",
                        accent = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryTile(
                        icon = Icons.Rounded.Star,
                        label = stringResource(R.string.profile_stat_supers),
                        value = if (tier.isUnicornMode) "∞" else "${stats.totalSuperNeighs}",
                        accent = SunsetGoldBright,
                        modifier = Modifier.weight(1f)
                    )
                }

                TelemetryTile(
                    icon = Icons.Rounded.CardGiftcard,
                    label = stringResource(R.string.profile_stat_carrots),
                    value = "${stats.carrotsGifted} 🥕",
                    accent = CarrotOrange,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Pasture Range Slider Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pasture Discovery Radius",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "${userHorse.maxDistanceMiles} miles",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = userHorse.maxDistanceMiles.toFloat(),
                        onValueChange = { onUpdateMaxDistance(it.roundToInt()) },
                        valueRange = 2f..30f,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            // Reset Swipes & Matches
            OutlinedButton(
                onClick = { showResetDialog = true },
                shape = CircleShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("profile_reset_all_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.profile_reset_all),
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showEditSheet) {
        EditUserHorseSheet(
            userHorse = userHorse,
            onSave = { updated ->
                onSaveProfile(updated)
                showEditSheet = false
            },
            onDismiss = { showEditSheet = false }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(stringResource(R.string.profile_reset_dialog_title)) },
            text = { Text(stringResource(R.string.profile_reset_dialog_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetPasture()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.profile_confirm_reset),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.profile_cancel))
                }
            }
        )
    }
}

@Composable
private fun MembershipBannerCard(
    tier: SubscriptionTier,
    onManageTier: () -> Unit
) {
    val isVip = tier.isUnicornMode
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(
                width = if (isVip) 2.dp else 1.dp,
                brush = if (isVip) Brush.linearGradient(RainbowSpectrumColors) else Brush.linearGradient(
                    listOf(SunsetGoldBright, SunsetGoldBright)
                ),
                shape = shape
            )
            .background(
                if (isVip) {
                    Brush.linearGradient(listOf(Color(0xFF2B124C), Color(0xFF4A154B)))
                } else {
                    Brush.linearGradient(listOf(Color(0xFF362016), Color(0xFF4B291B)))
                }
            )
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isVip) Icons.Rounded.AutoAwesome else Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = SunsetGoldBright,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "PASTURE PASS · ${tier.badgeLabel.uppercase()}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color(0xFFFFE599)
                )
            }

            Text(
                text = when (tier) {
                    SubscriptionTier.FREE_DONKEY -> "Sick of looking like a donkey? Unlock real horses, carrots, or THE BIG STUD UNICORN PACKAGE!"
                    SubscriptionTier.MONTHLY_STABLE -> "Real breeds & crunchy Carrots unlocked! Ready for unicorns, rainbows & endless Super-Neighs?"
                    SubscriptionTier.BIG_STUD_VIP -> "Unicorns everywhere, rainbows shining & Super-Neighs never stop! (Switch tiers anytime to compare.)"
                },
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFFFEFE0)
            )

            Button(
                onClick = onManageTier,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SunsetGoldBright,
                    contentColor = Color(0xFF261500)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("profile_manage_tier_button")
            ) {
                Text(
                    text = if (tier.isUnicornMode) "Switch Fake Pasture Tier" else "Upgrade with Fake Haybucks",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun ProfilePill(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TelemetryTile(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EditUserHorseSheet(
    userHorse: UserHorseEntity,
    onSave: (UserHorseEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf(userHorse.name) }
    var ageText by remember { mutableStateOf(userHorse.ageYears.toString()) }
    var breed by remember { mutableStateOf(userHorse.breed) }
    var heightHands by remember { mutableStateOf(userHorse.heightHands) }
    var bio by remember { mutableStateOf(userHorse.bio) }
    var favoriteTreat by remember { mutableStateOf(userHorse.favoriteTreat) }
    var lookingFor by remember { mutableStateOf(userHorse.lookingFor) }
    var avatarKey by remember { mutableStateOf(userHorse.avatarKey) }
    var customPhotoUri by remember { mutableStateOf(userHorse.customPhotoUri) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }
            customPhotoUri = uri.toString()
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
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Customize Your Steed",
                style = MaterialTheme.typography.headlineMedium
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                HorseAvatar(
                    photoKey = avatarKey,
                    customPhotoUri = customPhotoUri,
                    contentDescription = name,
                    size = 76.dp,
                    ringColor = MaterialTheme.colorScheme.primary
                )

                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = CircleShape,
                    modifier = Modifier.testTag("pick_horse_photo_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.profile_change_photo))
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "OR CHOOSE A STABLE PORTRAIT",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(HorseImageMapper.availableAvatarKeys, key = { it.first }) { (key, label) ->
                        val selected = customPhotoUri == null && avatarKey == key
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    avatarKey = key
                                    customPhotoUri = null
                                }
                                .padding(4.dp)
                        ) {
                            HorseAvatar(
                                photoKey = key,
                                contentDescription = label,
                                size = 50.dp,
                                ringColor = if (selected) MaterialTheme.colorScheme.primary else null,
                                ringWidth = 3.dp
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Horse Name") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.5f)
                        .testTag("edit_name_input")
                )
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { input -> ageText = input.filter { it.isDigit() }.take(2) },
                    label = { Text("Age") },
                    singleLine = true,
                    modifier = Modifier.weight(0.8f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = breed,
                    onValueChange = { breed = it },
                    label = { Text("Breed") },
                    singleLine = true,
                    modifier = Modifier.weight(1.4f)
                )
                OutlinedTextField(
                    value = heightHands,
                    onValueChange = { heightHands = it },
                    label = { Text("Height") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Height, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = favoriteTreat,
                onValueChange = { favoriteTreat = it },
                label = { Text("Favorite Treat") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Pasture Bio") },
                minLines = 3,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "LOOKING FOR",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorseSeedData.lookingForOptions.forEach { option ->
                        FilterChip(
                            selected = lookingFor == option,
                            onClick = { lookingFor = option },
                            label = { Text(option) }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val safeName = name.trim().ifEmpty { userHorse.name }
                    val safeAge = ageText.toIntOrNull()?.coerceIn(1, 35) ?: userHorse.ageYears
                    onSave(
                        userHorse.copy(
                            name = safeName,
                            ageYears = safeAge,
                            breed = breed.trim().ifEmpty { userHorse.breed },
                            heightHands = heightHands.trim().ifEmpty { userHorse.heightHands },
                            bio = bio.trim().ifEmpty { userHorse.bio },
                            favoriteTreat = favoriteTreat.trim().ifEmpty { userHorse.favoriteTreat },
                            lookingFor = lookingFor,
                            avatarKey = avatarKey,
                            customPhotoUri = customPhotoUri
                        )
                    )
                },
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_profile_button")
            ) {
                Text(
                    text = stringResource(R.string.profile_save),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
