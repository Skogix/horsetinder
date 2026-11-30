package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

enum class SwipeDirection {
    LEFT, RIGHT, SUPER, CARROT
}

data class SwipeResult(
    val horse: HorseProfileEntity,
    val direction: SwipeDirection,
    val matched: Boolean,
    val isCarrotMatch: Boolean = false
)

class HorseRepository(private val dao: HorseDao) {

    val allHorses: Flow<List<HorseProfileEntity>> = dao.observeAllHorses()

    val unseenHorses: Flow<List<HorseProfileEntity>> = dao.observeUnseenHorses()

    val userHorse: Flow<UserHorseEntity> = dao.observeUserHorse().map { existing ->
        existing ?: HorseSeedData.defaultUserHorse()
    }

    val matchThreads: Flow<List<MatchThread>> = combine(
        dao.observeMatchedHorses(),
        dao.observeAllMessages()
    ) { matchedHorses, allMessages ->
        val byHorse = allMessages.groupBy { it.horseId }
        matchedHorses.map { horse ->
            val msgs = byHorse[horse.id].orEmpty()
            MatchThread(
                horse = horse,
                lastMessage = msgs.lastOrNull(),
                messageCount = msgs.size
            )
        }.sortedByDescending { thread ->
            thread.lastMessage?.timestampMillis ?: thread.horse.matchedAtMillis
        }
    }

    val pastureStats: Flow<PastureStats> = combine(
        dao.observeAllHorses(),
        userHorse
    ) { horses, user ->
        val swiped = horses.filter { it.swipeStatus != SwipeStatus.UNSEEN }
        val likes = horses.count {
            it.swipeStatus == SwipeStatus.LIKED || it.swipeStatus == SwipeStatus.SUPER_LIKED
        }
        val supers = horses.count { it.swipeStatus == SwipeStatus.SUPER_LIKED }
        val matches = horses.count { it.isMatched }
        PastureStats(
            totalSwipes = swiped.size,
            totalLikes = likes,
            totalSuperNeighs = supers,
            totalMatches = matches,
            carrotsGifted = user.carrotsGiftedTotal
        )
    }

    fun observeHorse(horseId: String): Flow<HorseProfileEntity?> = dao.observeHorseById(horseId)

    fun observeMessages(horseId: String): Flow<List<ChatMessageEntity>> =
        dao.observeMessagesForHorse(horseId)

    suspend fun ensureSeeded() {
        if (dao.getHorseCount() == 0) {
            dao.insertHorses(HorseSeedData.initialHorses())
        }
        if (dao.getUserHorseCount() == 0) {
            dao.upsertUserHorse(HorseSeedData.defaultUserHorse())
        }
    }

    suspend fun swipeHorse(
        horse: HorseProfileEntity,
        direction: SwipeDirection,
        tier: SubscriptionTier
    ): SwipeResult {
        val now = System.currentTimeMillis()
        // In Big Stud VIP, the Super-Neighs NEVER STOP — every right swipe upgrades into a Super Neigh!
        val effectiveDirection = if (tier == SubscriptionTier.BIG_STUD_VIP && direction == SwipeDirection.RIGHT) {
            SwipeDirection.SUPER
        } else {
            direction
        }

        val status = when (effectiveDirection) {
            SwipeDirection.LEFT -> SwipeStatus.PASSED
            SwipeDirection.RIGHT -> SwipeStatus.LIKED
            SwipeDirection.SUPER, SwipeDirection.CARROT -> SwipeStatus.SUPER_LIKED
        }

        val matched = when (effectiveDirection) {
            SwipeDirection.LEFT -> false
            SwipeDirection.SUPER, SwipeDirection.CARROT -> true
            SwipeDirection.RIGHT -> when (tier) {
                SubscriptionTier.BIG_STUD_VIP -> true
                SubscriptionTier.MONTHLY_STABLE -> horse.id != "pearl" || (now % 3L != 0L)
                // Free donkey tier still gets fun matches (Hee-Haws!)
                SubscriptionTier.FREE_DONKEY -> horse.id != "obsidian" || (now % 2L == 0L)
            }
        }

        val isSuper = (effectiveDirection == SwipeDirection.SUPER || tier == SubscriptionTier.BIG_STUD_VIP) && matched
        val isCarrot = effectiveDirection == SwipeDirection.CARROT

        dao.updateSwipeOutcome(
            horseId = horse.id,
            status = status,
            isMatched = matched,
            isSuperMatch = isSuper,
            matchedAtMillis = if (matched) now else 0L,
            swipedAtMillis = now
        )

        val currentUser = userHorse.first()
        if (isCarrot) {
            dao.upsertUserHorse(
                currentUser.copy(carrotsGiftedTotal = currentUser.carrotsGiftedTotal + 1)
            )
            val giftLabel = if (tier.isUnicornMode) {
                "Sent a shimmering Rainbow Carrot! 🥕🌈"
            } else {
                "Gifted a crisp organic Carrot! 🥕"
            }
            dao.insertMessage(
                ChatMessageEntity(
                    horseId = horse.id,
                    text = giftLabel,
                    isFromUser = true,
                    isCarrotGift = true,
                    timestampMillis = now
                )
            )
            dao.insertMessage(
                ChatMessageEntity(
                    horseId = horse.id,
                    text = carrotReactionFor(horse, tier),
                    isFromUser = false,
                    timestampMillis = now + 450L
                )
            )
        } else if (effectiveDirection == SwipeDirection.SUPER && tier == SubscriptionTier.MONTHLY_STABLE) {
            dao.upsertUserHorse(
                currentUser.copy(
                    monthlySuperNeighsLeft = (currentUser.monthlySuperNeighsLeft - 1).coerceAtLeast(0)
                )
            )
        }

        val updated = horse.copy(
            swipeStatus = status,
            isMatched = matched,
            isSuperMatch = isSuper,
            matchedAtMillis = if (matched) now else 0L,
            swipedAtMillis = now
        )
        return SwipeResult(
            horse = updated,
            direction = effectiveDirection,
            matched = matched,
            isCarrotMatch = isCarrot
        )
    }

    suspend fun setSubscriptionTier(tier: SubscriptionTier) {
        val current = userHorse.first()
        val refreshedSupers = when (tier) {
            SubscriptionTier.FREE_DONKEY -> 0
            SubscriptionTier.MONTHLY_STABLE -> 3
            SubscriptionTier.BIG_STUD_VIP -> 999
        }
        dao.upsertUserHorse(
            current.copy(
                subscriptionTierKey = tier.storageKey,
                monthlySuperNeighsLeft = refreshedSupers
            )
        )
    }

    suspend fun rewindLastSwipe(): HorseProfileEntity? {
        val last = dao.getLastSwipedHorse() ?: return null
        dao.rewindHorse(last.id)
        dao.deleteMessagesForHorse(last.id)
        return last
    }

    suspend fun sendUserMessage(horseId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        dao.insertMessage(
            ChatMessageEntity(
                horseId = horseId,
                text = trimmed,
                isFromUser = true,
                isCarrotGift = false,
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun sendCarrotGiftInChat(horse: HorseProfileEntity, tier: SubscriptionTier) {
        val now = System.currentTimeMillis()
        val current = userHorse.first()
        dao.upsertUserHorse(
            current.copy(carrotsGiftedTotal = current.carrotsGiftedTotal + 1)
        )
        val giftText = if (tier.isUnicornMode) {
            "Gifted a Golden Rainbow Carrot! 🥕🌈✨"
        } else {
            "Gifted a crunchy farm-fresh Carrot! 🥕"
        }
        dao.insertMessage(
            ChatMessageEntity(
                horseId = horse.id,
                text = giftText,
                isFromUser = true,
                isCarrotGift = true,
                timestampMillis = now
            )
        )
    }

    suspend fun sendCarrotReply(horse: HorseProfileEntity, tier: SubscriptionTier) {
        dao.insertMessage(
            ChatMessageEntity(
                horseId = horse.id,
                text = carrotReactionFor(horse, tier),
                isFromUser = false,
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun sendHorseReply(
        horse: HorseProfileEntity,
        userMessage: String,
        turnCount: Int,
        tier: SubscriptionTier
    ) {
        val baseReply = HorseSeedData.generateHorseReply(horse, userMessage, turnCount)
        val reply = when (tier) {
            SubscriptionTier.FREE_DONKEY -> "HEE-HAW! $baseReply (sent from a humble donkey stall)"
            SubscriptionTier.MONTHLY_STABLE -> baseReply
            SubscriptionTier.BIG_STUD_VIP -> "✨🌈 $baseReply *sparkles dramatically with rainbow horn*"
        }
        dao.insertMessage(
            ChatMessageEntity(
                horseId = horse.id,
                text = reply,
                isFromUser = false,
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun ensureOpeningMessage(horse: HorseProfileEntity, existingCount: Int, tier: SubscriptionTier) {
        if (existingCount == 0) {
            val opening = when (tier) {
                SubscriptionTier.FREE_DONKEY -> "HEE-HAW! We're both free-tier donkeys right now, wanna share some dry hay?"
                SubscriptionTier.MONTHLY_STABLE -> horse.openingLine
                SubscriptionTier.BIG_STUD_VIP -> "🦄🌈 ${horse.openingLine} Our horns literally aligned under a double rainbow!"
            }
            dao.insertMessage(
                ChatMessageEntity(
                    horseId = horse.id,
                    text = opening,
                    isFromUser = false,
                    timestampMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun unmatchHorse(horseId: String) {
        dao.unmatchHorse(horseId)
        dao.deleteMessagesForHorse(horseId)
    }

    suspend fun updateUserHorse(userHorse: UserHorseEntity) {
        dao.upsertUserHorse(userHorse)
    }

    suspend fun resetPastureKeepMatches() {
        val all = dao.getHorseCount()
        if (all == 0) {
            dao.insertHorses(HorseSeedData.initialHorses())
            return
        }
        dao.resetAllSwipes()
        dao.deleteAllMessages()
        val current = userHorse.first()
        if (current.subscriptionTier == SubscriptionTier.MONTHLY_STABLE) {
            dao.upsertUserHorse(current.copy(monthlySuperNeighsLeft = 3))
        }
    }

    private fun carrotReactionFor(horse: HorseProfileEntity, tier: SubscriptionTier): String {
        if (tier.isUnicornMode) {
            return "A GOLDEN RAINBOW CARROT?! 🌈🥕 *horn glows blindingly bright* Consider my celestial heart officially stolen forever!"
        }
        return when (horse.id) {
            "pippin" -> "*CRUNCH CRUNCH CRUNCH* BEST. CARROT. EVER!! You just shot straight to #1 in my pasture!"
            "biscuit" -> "A fresh carrot?! Alright, you officially get VIP access to my secret oat stash."
            "obsidian" -> "*accepts carrot with solemn velvet grace* …okay fine, I'm obsessed. More please."
            "pearl" -> "Farm-fresh and crisp? Darling, you certainly know the proper way to court royalty."
            else -> "*delighted ear wiggle & happy crunch* A carrot gift?! Now THAT is how you start a romance!"
        }
    }
}
