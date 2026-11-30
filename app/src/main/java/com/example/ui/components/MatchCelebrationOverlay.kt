package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SubscriptionTier
import com.example.data.UserHorseEntity
import com.example.ui.HorseAvatar
import com.example.ui.MatchCelebration
import com.example.ui.RainbowSpectrumColors
import com.example.ui.theme.PastureSageBright
import com.example.ui.theme.SaddleTerracotta
import com.example.ui.theme.SunsetGoldBright
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MatchCelebrationOverlay(
    celebration: MatchCelebration,
    userHorse: UserHorseEntity,
    onSendWhinny: () -> Unit,
    onKeepGrazing: () -> Unit
) {
    val tier = celebration.tier
    val isVip = tier.isUnicornMode
    val isDonkey = tier.isDonkeyMode

    val popScale = remember(celebration.horse.id) { Animatable(0.75f) }
    LaunchedEffect(celebration.horse.id) {
        popScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "match_sparkles")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkle_phase"
    )

    val bgBrush = if (isVip) {
        Brush.verticalGradient(
            listOf(
                Color(0xFA260E47),
                Color(0xFA4C1457),
                Color(0xFA1B1E4B)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color(0xF522120C),
                Color(0xFA3D190E),
                Color(0xF81B100B)
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (isVip) {
                // Vivid celebratory double rainbow arcs behind unicorn match!
                val arcDiameter = size.width * 1.3f
                val baseOffset = Offset((size.width - arcDiameter) / 2f, size.height * 0.08f)
                RainbowSpectrumColors.take(6).forEachIndexed { idx, col ->
                    val inset = idx * 14f
                    drawArc(
                        color = col.copy(alpha = 0.28f),
                        startAngle = 190f,
                        sweepAngle = 160f,
                        useCenter = false,
                        topLeft = Offset(baseOffset.x + inset, baseOffset.y + inset),
                        size = Size(arcDiameter - inset * 2f, arcDiameter - inset * 2f),
                        style = Stroke(width = 14f)
                    )
                }
            }

            val colors = if (isVip) {
                RainbowSpectrumColors
            } else {
                listOf(SunsetGoldBright, SaddleTerracotta, PastureSageBright, Color(0xFFFFE5B4))
            }
            val particleCount = if (isVip) 30 else 18
            for (i in 0 until particleCount) {
                val baseX = (i * 197 % 100) / 100f * size.width
                val baseY = (i * 313 % 100) / 100f * size.height
                val dx = cos(phase + i * 0.9f) * 20f
                val dy = sin(phase + i * 1.1f) * 26f
                val radius = (5f + (i % 4) * 3.5f)
                drawCircle(
                    color = colors[i % colors.size].copy(alpha = if (isVip) 0.65f else 0.45f),
                    radius = radius,
                    center = Offset(baseX + dx, baseY + dy)
                )
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .scale(popScale.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            val pillText = when {
                isVip -> "🦄 BIG STUD SUPER-NEIGH 🌈"
                celebration.isCarrotMatch -> "🥕 CARROT SWOON"
                isDonkey -> "DONKEY HEE-HAW"
                celebration.isSuperMatch -> "SUPER NEIGH"
                else -> "MUTUAL WHINNY"
            }

            Surface(
                color = when {
                    isVip -> Color(0xFF9B5DE5)
                    celebration.isCarrotMatch -> Color(0xFFEF6C00)
                    celebration.isSuperMatch -> SunsetGoldBright
                    else -> SaddleTerracotta
                },
                shape = CircleShape
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = when {
                            isVip -> Icons.Rounded.AutoAwesome
                            celebration.isSuperMatch -> Icons.Rounded.Star
                            else -> Icons.Rounded.Favorite
                        },
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = pillText,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }

            val titleText = when {
                isVip -> stringResource(R.string.match_unicorn_title)
                celebration.isCarrotMatch -> stringResource(R.string.match_carrot_title)
                isDonkey -> stringResource(R.string.match_heehaw_title)
                celebration.isSuperMatch -> stringResource(R.string.match_super_title)
                else -> stringResource(R.string.match_title)
            }

            Text(
                text = titleText,
                style = MaterialTheme.typography.displayLarge,
                color = Color(0xFFFFF6EB),
                textAlign = TextAlign.Center
            )

            Text(
                text = when {
                    isVip -> "You and ${celebration.horse.name} collided in a dazzling prism of rainbow unicorn destiny!"
                    celebration.isCarrotMatch -> "${celebration.horse.name} couldn't resist your crunchy carrot gift!"
                    isDonkey -> "Two humble free-tier donkeys found love in the dusty paddock."
                    else -> "You and ${celebration.horse.name} trotted right into each other's pastures."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFFEBD9C8),
                textAlign = TextAlign.Center
            )

            // Overlapping Dual Portraits
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .height(148.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                HorseAvatar(
                    photoKey = userHorse.displayAvatarKey(),
                    customPhotoUri = userHorse.displayCustomPhotoUri(),
                    contentDescription = userHorse.name,
                    size = 124.dp,
                    ringColor = Color(0xFFFFF6EB),
                    rainbowRing = isVip,
                    ringWidth = 4.dp,
                    modifier = Modifier.offset(x = (-48).dp)
                )

                HorseAvatar(
                    photoKey = celebration.horse.displayPhotoKey(tier),
                    contentDescription = celebration.horse.name,
                    size = 124.dp,
                    ringColor = SunsetGoldBright,
                    rainbowRing = isVip,
                    ringWidth = 4.dp,
                    modifier = Modifier.offset(x = 48.dp)
                )

                Surface(
                    shape = CircleShape,
                    color = if (celebration.isSuperMatch || isVip) SunsetGoldBright else PastureSageBright,
                    border = BorderStroke(3.dp, Color(0xFF2B140C)),
                    modifier = Modifier
                        .size(46.dp)
                        .align(Alignment.BottomCenter)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (celebration.isSuperMatch || isVip) Icons.Rounded.Star else Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                val quote = when {
                    isDonkey -> "HEE-HAW! Maybe if one of us upgrades from Burro Basic we can afford a carrot!"
                    isVip -> "🦄🌈 ${celebration.horse.openingLine}"
                    else -> celebration.horse.openingLine
                }
                Text(
                    text = "\"$quote\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFFFEFE0),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = onSendWhinny,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isVip) Color(0xFFE040FB) else SaddleTerracotta,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("match_send_whinny_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChatBubble,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text(
                    text = stringResource(R.string.match_cta_chat),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            OutlinedButton(
                onClick = onKeepGrazing,
                shape = CircleShape,
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFFF6EB)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("match_keep_grazing_button")
            ) {
                Text(
                    text = stringResource(R.string.match_cta_keep_grazing),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
