package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val nickname: String = "Player",
    val age: Int = 12,
    val grade: Int = 7,
    val avatarIndex: Int = 0,
    val focusTrack: String = FocusTrack.SURPRISE.id,
    val reelsSelfReport: String = "",
    val dailyGoalMinutes: Int = 10,
    val dailyLimitMinutes: Int = 15,
    val puzzleCapPerDay: Int = 10,
    val onboardingComplete: Boolean = false,
    val streakDays: Int = 0,
    val longestStreak: Int = 0,
    val freezeAvailable: Boolean = true,
    val lastActiveDay: String = "",
    val lastFreezeUsedDay: String = "",
    val soundEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val darkTheme: Boolean = false,
    val parentPinHash: String = "",
    val parentPinSalt: String = "",
    val dailyPuzzleCompletedDay: String = "",
    val weeklyChallengeId: String = "",
    val weeklyChallengeScore: Int = 0,
    val lastBrainTitle: String = "Curious Thinker",
    val lastBrainSpeed: String = "Warming up",
    val lastBrainAccuracy: Int = 0,
    val lastBrainAvgMs: Long = 0L,
    val preferredBotDifficulty: String = BotDifficulty.ADAPTIVE.id
)

@Entity(tableName = "game_ratings")
data class GameRatingEntity(
    @PrimaryKey val gameId: String,
    val elo: Int = EloCalculator.STARTING_ELO,
    val played: Int = 0,
    val botWins: Int = 0,
    val botLosses: Int = 0,
    val botDraws: Int = 0,
    val bestScore: Int = 0,
    val totalCorrect: Int = 0,
    val totalQuestions: Int = 0,
    val avgSpeedMs: Long = 0L
)

@Entity(tableName = "match_records")
data class MatchRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val gameId: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val dayKey: String,
    val weekKey: String,
    val score: Int,
    val accuracy: Int,
    val avgSpeedMs: Long,
    val isBotDuel: Boolean,
    val botDifficulty: String = "",
    val botScore: Int = 0,
    val outcome: String = "solo",
    val eloDelta: Int = 0,
    val eloAfter: Int = EloCalculator.STARTING_ELO,
    val weakTopicsCsv: String = "",
    val durationSeconds: Int = 0,
    val countsAsPuzzle: Boolean = false
)

@Entity(tableName = "daily_activity")
data class DailyActivityEntity(
    @PrimaryKey val dayKey: String,
    val secondsPlayed: Int = 0,
    val puzzlesPlayed: Int = 0,
    val matchesPlayed: Int = 0,
    val duelsWon: Int = 0,
    val mathCorrect: Int = 0,
    val streakCredited: Boolean = false
)
