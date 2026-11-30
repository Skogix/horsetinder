package com.example.ui

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R

val RainbowSpectrumColors = listOf(
    Color(0xFFFF4D6D),
    Color(0xFFFF9E00),
    Color(0xFFFFD60A),
    Color(0xFF38D39F),
    Color(0xFF3FA9F5),
    Color(0xFF9B5DE5),
    Color(0xFFF15BB5),
    Color(0xFFFF4D6D)
)

object HorseImageMapper {

    val availableAvatarKeys = listOf(
        "chestnut" to "Chestnut",
        "palomino" to "Palomino",
        "friesian" to "Friesian",
        "appaloosa" to "Appaloosa",
        "shetland" to "Shetland",
        "andalusian" to "Andalusian",
        "mustang" to "Mustang"
    )

    @DrawableRes
    fun drawableForKey(photoKey: String): Int = when (photoKey.lowercase()) {
        "chestnut" -> R.drawable.img_horse_chestnut
        "palomino" -> R.drawable.img_horse_palomino
        "friesian" -> R.drawable.img_horse_friesian
        "appaloosa" -> R.drawable.img_horse_appaloosa
        "shetland" -> R.drawable.img_horse_shetland
        "andalusian" -> R.drawable.img_horse_andalusian
        "mustang" -> R.drawable.img_horse_mustang
        "donkey_1" -> R.drawable.img_donkey_1
        "donkey_2" -> R.drawable.img_donkey_2
        "donkey_3" -> R.drawable.img_donkey_3
        "donkey_4" -> R.drawable.img_donkey_4
        "unicorn_1" -> R.drawable.img_unicorn_1
        "unicorn_2" -> R.drawable.img_unicorn_2
        "unicorn_3" -> R.drawable.img_unicorn_3
        "unicorn_4" -> R.drawable.img_unicorn_4
        else -> R.drawable.img_horse_chestnut
    }
}

@Composable
fun HorsePortraitImage(
    photoKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    customPhotoUri: String? = null,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (!customPhotoUri.isNullOrBlank()) {
        AsyncImage(
            model = Uri.parse(customPhotoUri),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            placeholder = painterResource(id = HorseImageMapper.drawableForKey(photoKey)),
            error = painterResource(id = HorseImageMapper.drawableForKey(photoKey))
        )
    } else {
        Image(
            painter = painterResource(id = HorseImageMapper.drawableForKey(photoKey)),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

@Composable
fun HorseAvatar(
    photoKey: String,
    contentDescription: String,
    size: Dp,
    modifier: Modifier = Modifier,
    customPhotoUri: String? = null,
    ringColor: Color? = null,
    rainbowRing: Boolean = false,
    ringWidth: Dp = 2.5.dp
) {
    val ringModifier = when {
        rainbowRing -> modifier
            .size(size)
            .border(ringWidth, Brush.sweepGradient(RainbowSpectrumColors), CircleShape)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
        ringColor != null -> modifier
            .size(size)
            .border(ringWidth, ringColor, CircleShape)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
        else -> modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    }

    Box(modifier = ringModifier) {
        HorsePortraitImage(
            photoKey = photoKey,
            customPhotoUri = customPhotoUri,
            contentDescription = contentDescription,
            modifier = Modifier.fillMaxSize()
        )
    }
}
