package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SimianDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfile(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM game_ratings")
    fun observeAllRatings(): Flow<List<GameRatingEntity>>

    @Query("SELECT * FROM game_ratings WHERE gameId = :gameId")
    suspend fun getRating(gameId: String): GameRatingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRating(rating: GameRatingEntity)

    @Query("SELECT * FROM match_records ORDER BY timestampMs DESC LIMIT 50")
    fun observeRecentMatches(): Flow<List<MatchRecordEntity>>

    @Query("SELECT * FROM match_records WHERE dayKey >= :fromDayKey ORDER BY timestampMs ASC")
    fun observeMatchesSince(fromDayKey: String): Flow<List<MatchRecordEntity>>

    @Insert
    suspend fun insertMatch(match: MatchRecordEntity): Long

    @Query("SELECT * FROM daily_activity WHERE dayKey = :dayKey")
    fun observeDailyActivity(dayKey: String): Flow<DailyActivityEntity?>

    @Query("SELECT * FROM daily_activity WHERE dayKey = :dayKey")
    suspend fun getDailyActivity(dayKey: String): DailyActivityEntity?

    @Query("SELECT * FROM daily_activity ORDER BY dayKey DESC LIMIT 14")
    fun observeRecentDailyActivities(): Flow<List<DailyActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyActivity(activity: DailyActivityEntity)

    @Query("DELETE FROM match_records")
    suspend fun clearMatches()

    @Query("DELETE FROM game_ratings")
    suspend fun clearRatings()

    @Query("DELETE FROM daily_activity")
    suspend fun clearDailyActivities()
}
