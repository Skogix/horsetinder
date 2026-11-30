package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object SwipeStatus {
    const val UNSEEN = "UNSEEN"
    const val LIKED = "LIKED"
    const val PASSED = "PASSED"
    const val SUPER_LIKED = "SUPER_LIKED"
}

enum class SubscriptionTier(val storageKey: String, val badgeLabel: String) {
    FREE_DONKEY("FREE_DONKEY", "Burro Basic"),
    MONTHLY_STABLE("MONTHLY_STABLE", "Neigh+ Stable"),
    BIG_STUD_VIP("BIG_STUD_VIP", "BIG STUD VIP");

    val isDonkeyMode: Boolean get() = this == FREE_DONKEY
    val canGiftCarrots: Boolean get() = this != FREE_DONKEY
    val canRewind: Boolean get() = this != FREE_DONKEY
    val isUnicornMode: Boolean get() = this == BIG_STUD_VIP
    val hasUnlimitedSuperNeighs: Boolean get() = this == BIG_STUD_VIP

    companion object {
        fun fromKey(key: String?): SubscriptionTier =
            entries.firstOrNull { it.storageKey == key } ?: FREE_DONKEY
    }
}

@Entity(tableName = "horse_profiles")
data class HorseProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val ageYears: Int,
    val breed: String,
    val vibeCategory: String,
    val heightHands: String,
    val distanceMiles: Int,
    val stableLocation: String,
    val tagline: String,
    val bio: String,
    val promptOneQuestion: String,
    val promptOneAnswer: String,
    val promptTwoQuestion: String,
    val promptTwoAnswer: String,
    val favoriteTreat: String,
    val traitsCsv: String,
    val topSpeedMph: Int,
    val jumpRating: Int,       // 1..100
    val maneRating: Int,       // 1..100
    val snackRating: Int,      // 1..100
    val zodiacSign: String,
    val photoKey: String,
    val verified: Boolean,
    val lookingFor: String,
    val openingLine: String,
    val swipeStatus: String = SwipeStatus.UNSEEN,
    val isMatched: Boolean = false,
    val isSuperMatch: Boolean = false,
    val matchedAtMillis: Long = 0L,
    val swipeOrder: Int = 0,
    val swipedAtMillis: Long = 0L
) {
    val traits: List<String>
        get() = traitsCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }

    fun displayBreed(tier: SubscriptionTier): String = when (tier) {
        SubscriptionTier.FREE_DONKEY -> when (id) {
            "barnaby" -> "Discount Fence Donkey"
            "clementine" -> "Dusty Meadow Burro"
            "obsidian" -> "Brooding Miniature Ass"
            "pippin" -> "Spotty Chaos Donkey"
            "biscuit" -> "Pocket-Sized Hee-Haw"
            "pearl" -> "Slightly Shaggy Burro"
            else -> "Stubborn Canyon Mule"
        }
        SubscriptionTier.MONTHLY_STABLE -> breed
        SubscriptionTier.BIG_STUD_VIP -> when (id) {
            "barnaby" -> "Solar Prism Unicorn"
            "clementine" -> "Cotton-Candy Rainbowcorn"
            "obsidian" -> "Celestial Shadowcorn"
            "pippin" -> "Starlight Sparklecorn"
            "biscuit" -> "Pocket Chaos Unicorn"
            "pearl" -> "Imperial Pearl Unicorn"
            else -> "Double-Rainbow Skycorn"
        }
    }

    fun displayPhotoKey(tier: SubscriptionTier): String = when (tier) {
        SubscriptionTier.FREE_DONKEY -> when (id) {
            "barnaby", "pearl" -> "donkey_1"
            "pippin", "biscuit" -> "donkey_2"
            "obsidian" -> "donkey_3"
            else -> "donkey_4"
        }
        SubscriptionTier.MONTHLY_STABLE -> photoKey
        SubscriptionTier.BIG_STUD_VIP -> when (id) {
            "pearl", "pippin" -> "unicorn_1"
            "clementine", "biscuit" -> "unicorn_2"
            "obsidian" -> "unicorn_3"
            else -> "unicorn_4"
        }
    }

    fun displayTagline(tier: SubscriptionTier): String = when (tier) {
        SubscriptionTier.FREE_DONKEY -> "Hee-haw… (Upgrade from Burro Basic to unlock full Thoroughbred glamour!)"
        SubscriptionTier.MONTHLY_STABLE -> tagline
        SubscriptionTier.BIG_STUD_VIP -> "✨ $tagline"
    }
}

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val horseId: String,
    val text: String,
    val isFromUser: Boolean,
    val isCarrotGift: Boolean = false,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_horse")
data class UserHorseEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val ageYears: Int,
    val breed: String,
    val heightHands: String,
    val bio: String,
    val favoriteTreat: String,
    val lookingFor: String,
    val maxDistanceMiles: Int = 25,
    val avatarKey: String = "chestnut",
    val customPhotoUri: String? = null,
    val subscriptionTierKey: String = SubscriptionTier.FREE_DONKEY.storageKey,
    val monthlySuperNeighsLeft: Int = 3,
    val carrotsGiftedTotal: Int = 0
) {
    val subscriptionTier: SubscriptionTier
        get() = SubscriptionTier.fromKey(subscriptionTierKey)

    fun displayAvatarKey(): String = when (subscriptionTier) {
        SubscriptionTier.FREE_DONKEY -> "donkey_2"
        SubscriptionTier.MONTHLY_STABLE -> avatarKey
        SubscriptionTier.BIG_STUD_VIP -> "unicorn_4"
    }

    fun displayCustomPhotoUri(): String? = when (subscriptionTier) {
        SubscriptionTier.FREE_DONKEY -> null // Literally turns YOU into a donkey!
        SubscriptionTier.MONTHLY_STABLE -> customPhotoUri
        SubscriptionTier.BIG_STUD_VIP -> null // Literally turns YOU into a rainbow unicorn!
    }

    fun displayBreed(): String = when (subscriptionTier) {
        SubscriptionTier.FREE_DONKEY -> "Free-Tier Pasture Donkey"
        SubscriptionTier.MONTHLY_STABLE -> breed
        SubscriptionTier.BIG_STUD_VIP -> "Mythic Rainbow Unicorn"
    }
}

data class MatchThread(
    val horse: HorseProfileEntity,
    val lastMessage: ChatMessageEntity?,
    val messageCount: Int
)

data class PastureStats(
    val totalSwipes: Int = 0,
    val totalLikes: Int = 0,
    val totalSuperNeighs: Int = 0,
    val totalMatches: Int = 0,
    val carrotsGifted: Int = 0
) {
    val matchRatePercent: Int
        get() = if (totalLikes == 0) 0 else ((totalMatches.toFloat() / totalLikes.toFloat()) * 100f).toInt().coerceIn(0, 100)
}
