package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HorseProfileEntity
import com.example.data.SubscriptionTier
import com.example.data.SwipeDirection
import com.example.ui.HorseAvatar
import com.example.ui.HorsePortraitImage
import com.example.ui.RainbowSpectrumColors
import com.example.ui.theme.PastureSageBright
import com.example.ui.theme.SunsetGoldBright
import com.example.ui.theme.WhoaCrimson
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

data class ProgrammaticSwipe(
    val horseId: String,
    val direction: SwipeDirection,
    val nonce: Long = System.nanoTime()
)

@Composable
fun SwipeCardStack(
    horses: List<HorseProfileEntity>,
    subscriptionTier: SubscriptionTier,
    canSuperNeighNow: Boolean,
    pendingSwipe: ProgrammaticSwipe?,
    onSwipeCommitted: (HorseProfileEntity, SwipeDirection) -> Unit,
    onProgrammaticSwipeConsumed: () -> Unit,
    onOpenDetails: (HorseProfileEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleStack = horses.take(2)

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val density = LocalDensity.current
        val cardWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(300f)
        val swipeThresholdPx = cardWidthPx * 0.30f
        val superThresholdPx = cardWidthPx * 0.28f

        val topHorse = visibleStack.firstOrNull()
        val backHorse = visibleStack.getOrNull(1)

        val topOffsetX = remember(topHorse?.id) { Animatable(0f) }
        val topOffsetY = remember(topHorse?.id) { Animatable(0f) }

        val dragProgress = (maxOf(
            abs(topOffsetX.value) / swipeThresholdPx,
            (-topOffsetY.value).coerceAtLeast(0f) / superThresholdPx
        )).coerceIn(0f, 1f)

        // Background (next) card peeking underneath with smooth scale-up
        if (backHorse != null) {
            val backScale = 0.94f + (0.06f * dragProgress)
            val backTranslateY = 14.dp * (1f - dragProgress)
            key(backHorse.id) {
                HorseProfileCard(
                    horse = backHorse,
                    subscriptionTier = subscriptionTier,
                    slideIndex = 0,
                    onTapSlideDelta = {},
                    onOpenDetails = {},
                    likeStampAlpha = 0f,
                    passStampAlpha = 0f,
                    superStampAlpha = 0f,
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(y = backTranslateY)
                        .scale(backScale)
                        .alpha(0.88f + 0.12f * dragProgress)
                )
            }
        }

        // Interactive Top Card
        if (topHorse != null) {
            key(topHorse.id) {
                val scope = rememberCoroutineScope()
                var currentSlide by remember(topHorse.id) { mutableIntStateOf(0) }
                var isDismissing by remember(topHorse.id) { mutableIntStateOf(0) }

                suspend fun snapBack() {
                    coroutineScope {
                        launch {
                            topOffsetX.animateTo(
                                0f,
                                spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                        }
                        launch {
                            topOffsetY.animateTo(
                                0f,
                                spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                        }
                    }
                }

                suspend fun flyOutAndCommit(direction: SwipeDirection) {
                    if (isDismissing == 1) return
                    if (direction == SwipeDirection.SUPER && !canSuperNeighNow) {
                        snapBack()
                        onSwipeCommitted(topHorse, direction)
                        return
                    }
                    isDismissing = 1
                    coroutineScope {
                        when (direction) {
                            SwipeDirection.RIGHT -> {
                                launch {
                                    topOffsetX.animateTo(
                                        targetValue = cardWidthPx * 1.65f,
                                        animationSpec = tween(durationMillis = 240)
                                    )
                                }
                                launch {
                                    topOffsetY.animateTo(
                                        targetValue = topOffsetY.value + 90f,
                                        animationSpec = tween(durationMillis = 240)
                                    )
                                }
                            }
                            SwipeDirection.LEFT -> {
                                launch {
                                    topOffsetX.animateTo(
                                        targetValue = -cardWidthPx * 1.65f,
                                        animationSpec = tween(durationMillis = 240)
                                    )
                                }
                                launch {
                                    topOffsetY.animateTo(
                                        targetValue = topOffsetY.value + 90f,
                                        animationSpec = tween(durationMillis = 240)
                                    )
                                }
                            }
                            SwipeDirection.SUPER -> {
                                launch {
                                    topOffsetY.animateTo(
                                        targetValue = -cardWidthPx * 1.8f,
                                        animationSpec = tween(durationMillis = 260)
                                    )
                                }
                            }
                            SwipeDirection.CARROT -> {
                                launch {
                                    topOffsetX.animateTo(
                                        targetValue = cardWidthPx * 1.1f,
                                        animationSpec = tween(durationMillis = 260)
                                    )
                                }
                                launch {
                                    topOffsetY.animateTo(
                                        targetValue = -cardWidthPx * 1.4f,
                                        animationSpec = tween(durationMillis = 260)
                                    )
                                }
                            }
                        }
                    }
                    onSwipeCommitted(topHorse, direction)
                }

                LaunchedEffect(pendingSwipe?.nonce) {
                    if (pendingSwipe != null && pendingSwipe.horseId == topHorse.id) {
                        onProgrammaticSwipeConsumed()
                        flyOutAndCommit(pendingSwipe.direction)
                    }
                }

                val likeAlpha = ((topOffsetX.value - 24f) / (swipeThresholdPx * 0.85f)).coerceIn(0f, 1f)
                val passAlpha = ((-topOffsetX.value - 24f) / (swipeThresholdPx * 0.85f)).coerceIn(0f, 1f)
                val superAlpha = if (abs(topOffsetX.value) < swipeThresholdPx * 0.65f) {
                    ((-topOffsetY.value - 30f) / (superThresholdPx * 0.85f)).coerceIn(0f, 1f)
                } else {
                    0f
                }

                val rotationDegrees = (topOffsetX.value / cardWidthPx) * 14f

                HorseProfileCard(
                    horse = topHorse,
                    subscriptionTier = subscriptionTier,
                    slideIndex = currentSlide,
                    onTapSlideDelta = { delta ->
                        currentSlide = (currentSlide + delta).coerceIn(0, 2)
                    },
                    onOpenDetails = { onOpenDetails(topHorse) },
                    likeStampAlpha = likeAlpha,
                    passStampAlpha = passAlpha,
                    superStampAlpha = superAlpha,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("top_horse_card_${topHorse.id}")
                        .offset {
                            IntOffset(
                                x = topOffsetX.value.roundToInt(),
                                y = topOffsetY.value.roundToInt()
                            )
                        }
                        .graphicsLayer {
                            rotationZ = rotationDegrees
                        }
                        .pointerInput(topHorse.id, canSuperNeighNow) {
                            detectDragGestures(
                                onDragCancel = {
                                    scope.launch { snapBack() }
                                },
                                onDragEnd = {
                                    scope.launch {
                                        val x = topOffsetX.value
                                        val y = topOffsetY.value
                                        when {
                                            x > swipeThresholdPx -> flyOutAndCommit(SwipeDirection.RIGHT)
                                            x < -swipeThresholdPx -> flyOutAndCommit(SwipeDirection.LEFT)
                                            y < -superThresholdPx && abs(x) < swipeThresholdPx * 0.75f ->
                                                flyOutAndCommit(SwipeDirection.SUPER)
                                            else -> snapBack()
                                        }
                                    }
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    if (isDismissing == 0) {
                                        scope.launch {
                                            topOffsetX.snapTo(topOffsetX.value + dragAmount.x)
                                            topOffsetY.snapTo(topOffsetY.value + dragAmount.y)
                                        }
                                    }
                                }
                            )
                        }
                )
            }
        }
    }
}

@Composable
private fun HorseProfileCard(
    horse: HorseProfileEntity,
    subscriptionTier: SubscriptionTier,
    slideIndex: Int,
    onTapSlideDelta: (Int) -> Unit,
    onOpenDetails: () -> Unit,
    likeStampAlpha: Float,
    passStampAlpha: Float,
    superStampAlpha: Float,
    modifier: Modifier = Modifier
) {
    val vipBorderModifier = if (subscriptionTier.isUnicornMode) {
        Modifier.border(
            width = 3.dp,
            brush = Brush.linearGradient(RainbowSpectrumColors),
            shape = RoundedCornerShape(28.dp)
        )
    } else {
        Modifier
    }

    Card(
        modifier = modifier.then(vipBorderModifier),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(horse.id, slideIndex) {
                    detectTapGestures { offset ->
                        val width = size.width.toFloat()
                        if (offset.x < width * 0.35f) {
                            onTapSlideDelta(-1)
                        } else {
                            onTapSlideDelta(1)
                        }
                    }
                }
        ) {
            when (slideIndex) {
                0 -> PortraitSlide(
                    horse = horse,
                    subscriptionTier = subscriptionTier,
                    onOpenDetails = onOpenDetails
                )
                1 -> PromptsSlide(
                    horse = horse,
                    subscriptionTier = subscriptionTier,
                    onOpenDetails = onOpenDetails
                )
                else -> StatsSlide(
                    horse = horse,
                    subscriptionTier = subscriptionTier,
                    onOpenDetails = onOpenDetails
                )
            }

            // Segmented Story Progress Bars at Top
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(3) { index ->
                    val isActive = index == slideIndex
                    val barColor = if (slideIndex == 0) {
                        if (isActive) Color.White else Color.White.copy(alpha = 0.38f)
                    } else {
                        if (isActive) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(barColor)
                    )
                }
            }

            // Swipe Stamps
            if (likeStampAlpha > 0.02f) {
                val stampText = when (subscriptionTier) {
                    SubscriptionTier.FREE_DONKEY -> stringResource(R.string.stamp_heehaw)
                    SubscriptionTier.MONTHLY_STABLE -> stringResource(R.string.stamp_neigh)
                    SubscriptionTier.BIG_STUD_VIP -> stringResource(R.string.stamp_rainbow_neigh)
                }
                SwipeStampBadge(
                    label = stampText,
                    color = if (subscriptionTier.isUnicornMode) Color(0xFFFFD60A) else PastureSageBright,
                    rainbowBorder = subscriptionTier.isUnicornMode,
                    rotation = -14f,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 48.dp, start = 24.dp)
                        .alpha(likeStampAlpha)
                )
            }

            if (passStampAlpha > 0.02f) {
                SwipeStampBadge(
                    label = stringResource(R.string.stamp_whoa),
                    color = WhoaCrimson,
                    rainbowBorder = false,
                    rotation = 14f,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 48.dp, end = 24.dp)
                        .alpha(passStampAlpha)
                )
            }

            if (superStampAlpha > 0.02f) {
                SwipeStampBadge(
                    label = if (subscriptionTier.isUnicornMode) {
                        stringResource(R.string.stamp_rainbow_neigh)
                    } else {
                        stringResource(R.string.stamp_super_neigh)
                    },
                    color = SunsetGoldBright,
                    rainbowBorder = subscriptionTier.isUnicornMode,
                    rotation = -4f,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 140.dp)
                        .alpha(superStampAlpha)
                )
            }
        }
    }
}

@Composable
private fun PortraitSlide(
    horse: HorseProfileEntity,
    subscriptionTier: SubscriptionTier,
    onOpenDetails: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        HorsePortraitImage(
            photoKey = horse.displayPhotoKey(subscriptionTier),
            contentDescription = "${horse.name}, ${horse.displayBreed(subscriptionTier)}",
            modifier = Modifier.fillMaxSize()
        )

        // Warm Editorial Bottom Gradient Scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.25f),
                        0.32f to Color.Transparent,
                        0.56f to Color(0x661C110B),
                        1.0f to Color(0xEB1A0F0A)
                    )
                )
        )

        // Top Left Status Pill (Donkey Tier / Vibe / Big Stud Unicorn)
        val pillLabel = when (subscriptionTier) {
            SubscriptionTier.FREE_DONKEY -> "DONKEY TIER · ${horse.vibeCategory}"
            SubscriptionTier.MONTHLY_STABLE -> horse.vibeCategory
            SubscriptionTier.BIG_STUD_VIP -> "🦄 BIG STUD UNICORN"
        }
        Surface(
            color = if (subscriptionTier.isUnicornMode) Color(0xCC3B135C) else Color.Black.copy(alpha = 0.46f),
            shape = CircleShape,
            border = if (subscriptionTier.isUnicornMode) {
                BorderStroke(1.5.dp, Brush.linearGradient(RainbowSpectrumColors))
            } else {
                BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
            },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 32.dp, start = 16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = SunsetGoldBright,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = pillLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White
                )
            }
        }

        // Bottom Identity & Bio Overlay
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${horse.name}, ${horse.ageYears}",
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 31.sp),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (horse.verified && !subscriptionTier.isDonkeyMode) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = stringResource(R.string.verified_thoroughbred),
                                tint = SunsetGoldBright,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Pets,
                                contentDescription = null,
                                tint = Color(0xFFFFD6BA),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = horse.displayBreed(subscriptionTier),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFFFEDE1),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Height,
                                contentDescription = null,
                                tint = Color(0xFFFFD6BA),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = horse.heightHands,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFFFEDE1)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onOpenDetails,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("horse_info_button_${horse.id}")
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = stringResource(R.string.action_horse_details),
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFFFFC599),
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "${horse.stableLocation} · ${horse.distanceMiles} mi away",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = horse.displayTagline(subscriptionTier),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.95f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Tap right for prompts & stable stats →",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.65f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PromptsSlide(
    horse: HorseProfileEntity,
    subscriptionTier: SubscriptionTier,
    onOpenDetails: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    )
                )
            )
            .padding(top = 34.dp, start = 20.dp, end = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            HorseAvatar(
                photoKey = horse.displayPhotoKey(subscriptionTier),
                contentDescription = horse.name,
                size = 46.dp,
                ringColor = MaterialTheme.colorScheme.primary,
                rainbowRing = subscriptionTier.isUnicornMode
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.slide_prompts_header),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${horse.name}'s Pasture Notes",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = onOpenDetails,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = stringResource(R.string.action_horse_details),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        PromptCard(
            question = horse.promptOneQuestion,
            answer = horse.promptOneAnswer
        )

        PromptCard(
            question = horse.promptTwoQuestion,
            answer = horse.promptTwoAnswer
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "PASTURE VIBES",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                horse.traits.forEach { trait ->
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        shape = CircleShape
                    ) {
                        Text(
                            text = trait,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Looking for: ${horse.lookingFor}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun PromptCard(
    question: String,
    answer: String
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = question.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = answer,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun StatsSlide(
    horse: HorseProfileEntity,
    subscriptionTier: SubscriptionTier,
    onOpenDetails: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .padding(top = 34.dp, start = 20.dp, end = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            HorseAvatar(
                photoKey = horse.displayPhotoKey(subscriptionTier),
                contentDescription = horse.name,
                size = 46.dp,
                ringColor = MaterialTheme.colorScheme.tertiary,
                rainbowRing = subscriptionTier.isUnicornMode
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.slide_stats_header),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = "${horse.name}'s Pedigree Card",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = onOpenDetails,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = stringResource(R.string.action_horse_details),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatBadgeBox(
                icon = Icons.Rounded.Speed,
                label = if (subscriptionTier.isUnicornMode) "Rainbow Flight" else "Top Gallop",
                value = if (subscriptionTier.isUnicornMode) "∞ mph" else "${horse.topSpeedMph} mph",
                modifier = Modifier.weight(1f)
            )
            StatBadgeBox(
                icon = Icons.Rounded.Star,
                label = "Zodiac",
                value = horse.zodiacSign,
                modifier = Modifier.weight(1f)
            )
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                HorseStatBar(
                    label = if (subscriptionTier.isUnicornMode) "Horn Sparkle & Prism" else "Mane Gloss & Volume",
                    percent = if (subscriptionTier.isUnicornMode) 100 else horse.maneRating,
                    accentColor = MaterialTheme.colorScheme.primary
                )
                HorseStatBar(
                    label = "Fence Jumping Form",
                    percent = if (subscriptionTier.isUnicornMode) 100 else horse.jumpRating,
                    accentColor = MaterialTheme.colorScheme.secondary
                )
                HorseStatBar(
                    label = "Carrot & Apple Enthusiasm",
                    percent = horse.snackRating,
                    accentColor = MaterialTheme.colorScheme.tertiary
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Cookie,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(28.dp)
                )
                Column {
                    Text(
                        text = "FAVORITE PASTURE TREAT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                    )
                    Text(
                        text = horse.favoriteTreat,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = when (subscriptionTier) {
                    SubscriptionTier.FREE_DONKEY -> "Swipe right to Hee-Haw · Upgrade for Carrots & Unicorns!"
                    SubscriptionTier.MONTHLY_STABLE -> "Swipe right to Neigh · Gift a Carrot for instant match!"
                    SubscriptionTier.BIG_STUD_VIP -> "BIG STUD VIP · Every swipe fires a Rainbow Super-Neigh!"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StatBadgeBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun HorseStatBar(
    label: String,
    percent: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (percent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 500),
        label = "stat_bar_$label"
    )
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.labelMedium,
                color = accentColor
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
        }
    }
}

@Composable
private fun SwipeStampBadge(
    label: String,
    color: Color,
    rainbowBorder: Boolean,
    rotation: Float,
    modifier: Modifier = Modifier
) {
    val borderMod = if (rainbowBorder) {
        Modifier.border(
            width = 3.5.dp,
            brush = Brush.linearGradient(RainbowSpectrumColors),
            shape = RoundedCornerShape(12.dp)
        )
    } else {
        Modifier.border(3.5.dp, color, RoundedCornerShape(12.dp))
    }

    Box(
        modifier = modifier
            .rotate(rotation)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.36f))
            .then(borderMod)
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            ),
            color = color
        )
    }
}
