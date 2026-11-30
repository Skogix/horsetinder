package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChatMessageEntity
import com.example.data.HorseProfileEntity
import com.example.data.HorseRepository
import com.example.data.HorseSeedData
import com.example.data.MatchThread
import com.example.data.NeighDatabase
import com.example.data.PastureStats
import com.example.data.SubscriptionTier
import com.example.data.SwipeDirection
import com.example.data.UserHorseEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MatchCelebration(
    val horse: HorseProfileEntity,
    val isSuperMatch: Boolean,
    val isCarrotMatch: Boolean,
    val tier: SubscriptionTier
)

data class PastureUiState(
    val deckHorses: List<HorseProfileEntity> = emptyList(),
    val totalUnseenCount: Int = 0,
    val selectedVibe: String = "All Vibes",
    val maxDistanceMiles: Int = 25,
    val canRewind: Boolean = false,
    val subscriptionTier: SubscriptionTier = SubscriptionTier.FREE_DONKEY,
    val monthlySuperNeighsLeft: Int = 0,
    val isLoaded: Boolean = false
)

class NeighViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HorseRepository = HorseRepository(
        NeighDatabase.getInstance(application).horseDao()
    )

    private val _selectedVibe = MutableStateFlow("All Vibes")
    private val _matchCelebration = MutableStateFlow<MatchCelebration?>(null)
    val matchCelebration: StateFlow<MatchCelebration?> = _matchCelebration.asStateFlow()

    private val _typingHorseIds = MutableStateFlow<Set<String>>(emptySet())
    val typingHorseIds: StateFlow<Set<String>> = _typingHorseIds.asStateFlow()

    private val _toastEvent = MutableStateFlow<String?>(null)
    val toastEvent: StateFlow<String?> = _toastEvent.asStateFlow()

    private val _showPaywall = MutableStateFlow(false)
    val showPaywall: StateFlow<Boolean> = _showPaywall.asStateFlow()

    private val _paywallReason = MutableStateFlow<String?>(null)
    val paywallReason: StateFlow<String?> = _paywallReason.asStateFlow()

    private val _isSeeded = MutableStateFlow(false)

    val userHorse: StateFlow<UserHorseEntity> = repository.userHorse.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HorseSeedData.defaultUserHorse()
    )

    val pastureStats: StateFlow<PastureStats> = repository.pastureStats.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PastureStats()
    )

    val matchThreads: StateFlow<List<MatchThread>> = repository.matchThreads.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val pastureUiState: StateFlow<PastureUiState> = combine(
        repository.unseenHorses,
        repository.pastureStats,
        _selectedVibe,
        userHorse,
        _isSeeded
    ) { unseen, stats, vibe, user, seeded ->
        val filtered = unseen.filter { horse ->
            val vibeMatches = vibe == "All Vibes" || horse.vibeCategory == vibe
            val distMatches = horse.distanceMiles <= user.maxDistanceMiles
            vibeMatches && distMatches
        }
        PastureUiState(
            deckHorses = filtered,
            totalUnseenCount = unseen.size,
            selectedVibe = vibe,
            maxDistanceMiles = user.maxDistanceMiles,
            canRewind = stats.totalSwipes > 0,
            subscriptionTier = user.subscriptionTier,
            monthlySuperNeighsLeft = user.monthlySuperNeighsLeft,
            isLoaded = seeded
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PastureUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isSeeded.value = true
        }
    }

    fun observeHorse(horseId: String): Flow<HorseProfileEntity?> = repository.observeHorse(horseId)

    fun observeMessages(horseId: String): Flow<List<ChatMessageEntity>> =
        repository.observeMessages(horseId)

    fun openPaywall(reason: String? = null) {
        _paywallReason.value = reason
        _showPaywall.value = true
    }

    fun dismissPaywall() {
        _showPaywall.value = false
        _paywallReason.value = null
    }

    fun activateTier(tier: SubscriptionTier) {
        viewModelScope.launch {
            repository.setSubscriptionTier(tier)
            _showPaywall.value = false
            _paywallReason.value = null
            _toastEvent.value = when (tier) {
                SubscriptionTier.FREE_DONKEY -> "Back to Burro Basic — Hee-Haw! Everyone's a donkey again."
                SubscriptionTier.MONTHLY_STABLE -> "Neigh+ Stable unlocked! Real purebreds & crunchy Carrots are live! 🥕"
                SubscriptionTier.BIG_STUD_VIP -> "BIG STUD VIP UNLEASHED! Unicorns, rainbows & endless Super-Neighs! 🦄🌈"
            }
        }
    }

    fun canUseSuperNeighNow(): Boolean {
        val user = userHorse.value
        return when (user.subscriptionTier) {
            SubscriptionTier.FREE_DONKEY -> false
            SubscriptionTier.MONTHLY_STABLE -> user.monthlySuperNeighsLeft > 0
            SubscriptionTier.BIG_STUD_VIP -> true
        }
    }

    fun onHorseSwiped(horse: HorseProfileEntity, direction: SwipeDirection) {
        val currentUser = userHorse.value
        val tier = currentUser.subscriptionTier

        // Guard locked actions if triggered via gesture (e.g., swipe-up Super Neigh)
        if (direction == SwipeDirection.SUPER && !canUseSuperNeighNow()) {
            val reason = if (tier.isDonkeyMode) {
                "Donkeys can't Super Neigh! Upgrade to Neigh+ Stable or unleash BIG STUD VIP for endless Super-Neighs!"
            } else {
                "Out of monthly Super Neighs! Unlock THE BIG STUD PACKAGE so Super-Neighs never stop!"
            }
            openPaywall(reason)
            return
        }

        if (direction == SwipeDirection.CARROT && !tier.canGiftCarrots) {
            openPaywall("Free-tier donkeys don't get carrots! Upgrade to Neigh+ Stable to gift crunchy carrots!")
            return
        }

        viewModelScope.launch {
            val result = repository.swipeHorse(horse, direction, tier)
            if (result.matched) {
                _matchCelebration.value = MatchCelebration(
                    horse = result.horse,
                    isSuperMatch = result.horse.isSuperMatch,
                    isCarrotMatch = result.isCarrotMatch,
                    tier = tier
                )
            }
        }
    }

    fun rewindLastSwipe() {
        val tier = userHorse.value.subscriptionTier
        if (!tier.canRewind) {
            openPaywall("Rewind is locked in Donkey Mode! Upgrade to Neigh+ Stable to undo accidental Whoas.")
            return
        }
        viewModelScope.launch {
            val restored = repository.rewindLastSwipe()
            if (restored != null) {
                _toastEvent.value = "${restored.name} trotted back into your pasture!"
            } else {
                _toastEvent.value = "Nothing to rewind yet."
            }
        }
    }

    fun dismissMatchCelebration() {
        _matchCelebration.value = null
    }

    fun selectVibe(vibe: String) {
        _selectedVibe.value = vibe
    }

    fun updateMaxDistance(miles: Int) {
        viewModelScope.launch {
            val current = userHorse.value
            repository.updateUserHorse(current.copy(maxDistanceMiles = miles.coerceIn(2, 50)))
        }
    }

    fun clearFilters() {
        _selectedVibe.value = "All Vibes"
        updateMaxDistance(25)
    }

    fun ensureChatStarted(horse: HorseProfileEntity) {
        viewModelScope.launch {
            val existing = repository.observeMessages(horse.id).first()
            repository.ensureOpeningMessage(horse, existing.size, userHorse.value.subscriptionTier)
        }
    }

    fun sendChatMessage(horse: HorseProfileEntity, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return

        viewModelScope.launch {
            val tier = userHorse.value.subscriptionTier
            repository.sendUserMessage(horse.id, clean)
            _typingHorseIds.update { it + horse.id }
            delay(800L)
            val messages = repository.observeMessages(horse.id).first()
            val horseRepliesCount = messages.count { !it.isFromUser }
            repository.sendHorseReply(horse, clean, horseRepliesCount, tier)
            _typingHorseIds.update { it - horse.id }
        }
    }

    fun giftCarrotInChat(horse: HorseProfileEntity) {
        val tier = userHorse.value.subscriptionTier
        if (!tier.canGiftCarrots) {
            openPaywall("Want to woo ${horse.name} with crunchy carrots? Upgrade to Neigh+ Stable!")
            return
        }
        viewModelScope.launch {
            repository.sendCarrotGiftInChat(horse, tier)
            _typingHorseIds.update { it + horse.id }
            delay(750L)
            repository.sendCarrotReply(horse, tier)
            _typingHorseIds.update { it - horse.id }
        }
    }

    fun unmatchHorse(horseId: String) {
        viewModelScope.launch {
            repository.unmatchHorse(horseId)
            _toastEvent.value = "Unmatched. Back to greener pastures!"
        }
    }

    fun updateUserHorse(updated: UserHorseEntity) {
        viewModelScope.launch {
            repository.updateUserHorse(updated)
            _toastEvent.value = "Your stall profile has been updated!"
        }
    }

    fun resetPasture() {
        viewModelScope.launch {
            _selectedVibe.value = "All Vibes"
            repository.resetPastureKeepMatches()
            _toastEvent.value = "Fresh grazing season! Herd reset."
        }
    }

    fun consumeToast() {
        _toastEvent.value = null
    }
}
