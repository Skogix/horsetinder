package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HorseDao {

    @Query("SELECT * FROM horse_profiles ORDER BY swipeOrder ASC")
    fun observeAllHorses(): Flow<List<HorseProfileEntity>>

    @Query("SELECT * FROM horse_profiles WHERE swipeStatus = 'UNSEEN' ORDER BY swipeOrder ASC")
    fun observeUnseenHorses(): Flow<List<HorseProfileEntity>>

    @Query("SELECT * FROM horse_profiles WHERE isMatched = 1 ORDER BY matchedAtMillis DESC")
    fun observeMatchedHorses(): Flow<List<HorseProfileEntity>>

    @Query("SELECT * FROM horse_profiles WHERE id = :horseId LIMIT 1")
    fun observeHorseById(horseId: String): Flow<HorseProfileEntity?>

    @Query("SELECT * FROM horse_profiles WHERE id = :horseId LIMIT 1")
    suspend fun getHorseById(horseId: String): HorseProfileEntity?

    @Query("SELECT * FROM horse_profiles WHERE swipeStatus != 'UNSEEN' ORDER BY swipedAtMillis DESC LIMIT 1")
    suspend fun getLastSwipedHorse(): HorseProfileEntity?

    @Query("SELECT COUNT(*) FROM horse_profiles")
    suspend fun getHorseCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHorses(horses: List<HorseProfileEntity>)

    @Query(
        """
        UPDATE horse_profiles
        SET swipeStatus = :status,
            isMatched = :isMatched,
            isSuperMatch = :isSuperMatch,
            matchedAtMillis = :matchedAtMillis,
            swipedAtMillis = :swipedAtMillis
        WHERE id = :horseId
        """
    )
    suspend fun updateSwipeOutcome(
        horseId: String,
        status: String,
        isMatched: Boolean,
        isSuperMatch: Boolean,
        matchedAtMillis: Long,
        swipedAtMillis: Long
    )

    @Query(
        """
        UPDATE horse_profiles
        SET swipeStatus = 'UNSEEN',
            isMatched = 0,
            isSuperMatch = 0,
            matchedAtMillis = 0,
            swipedAtMillis = 0
        WHERE id = :horseId
        """
    )
    suspend fun rewindHorse(horseId: String)

    @Query(
        """
        UPDATE horse_profiles
        SET isMatched = 0,
            isSuperMatch = 0,
            matchedAtMillis = 0
        WHERE id = :horseId
        """
    )
    suspend fun unmatchHorse(horseId: String)

    @Query(
        """
        UPDATE horse_profiles
        SET swipeStatus = 'UNSEEN',
            isMatched = 0,
            isSuperMatch = 0,
            matchedAtMillis = 0,
            swipedAtMillis = 0
        """
    )
    suspend fun resetAllSwipes()

    // Chat Messages
    @Query("SELECT * FROM chat_messages ORDER BY timestampMillis ASC")
    fun observeAllMessages(): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages WHERE horseId = :horseId ORDER BY timestampMillis ASC")
    fun observeMessagesForHorse(horseId: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages WHERE horseId = :horseId")
    suspend fun deleteMessagesForHorse(horseId: String)

    @Query("DELETE FROM chat_messages")
    suspend fun deleteAllMessages()

    // User Horse Profile
    @Query("SELECT * FROM user_horse WHERE id = 1 LIMIT 1")
    fun observeUserHorse(): Flow<UserHorseEntity?>

    @Query("SELECT COUNT(*) FROM user_horse")
    suspend fun getUserHorseCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserHorse(userHorse: UserHorseEntity)
}
