package com.example.data

import kotlinx.coroutines.flow.Flow

class SimianRepository(private val dao: SimianDao) {
    val profileFlow: Flow<UserProfileEntity?> = dao.observeProfile()
    val ratingsFlow: Flow<List<GameRatingEntity>> = dao.observeAllRatings()
    val recentMatchesFlow: Flow<List<MatchRecordEntity>> = dao.observeRecentMatches()
    val recentActivitiesFlow: Flow<List<DailyActivityEntity>> = dao.observeRecentDailyActivities()

    fun observeTodayActivity(dayKey: String): Flow<DailyActivityEntity?> =
        dao.observeDailyActivity(dayKey)

    suspend fun getOrCreateProfile(): UserProfileEntity {
        val existing = dao.getProfile()
        if (existing != null) return existing
        val created = UserProfileEntity(id = 1)
        dao.upsertProfile(created)
        return created
    }

    suspend fun saveProfile(profile: UserProfileEntity) = dao.upsertProfile(profile)

    suspend fun getOrCreateRating(gameId: GameId): GameRatingEntity {
        val existing = dao.getRating(gameId.id)
        if (existing != null) return existing
        val created = GameRatingEntity(gameId = gameId.id, elo = EloCalculator.STARTING_ELO)
        dao.upsertRating(created)
        return created
    }

    suspend fun saveRating(rating: GameRatingEntity) = dao.upsertRating(rating)

    suspend fun insertMatch(record: MatchRecordEntity): Long = dao.insertMatch(record)

    suspend fun getOrCreateTodayActivity(dayKey: String): DailyActivityEntity {
        val existing = dao.getDailyActivity(dayKey)
        if (existing != null) return existing
        val created = DailyActivityEntity(dayKey = dayKey)
        dao.upsertDailyActivity(created)
        return created
    }

    suspend fun saveDailyActivity(activity: DailyActivityEntity) = dao.upsertDailyActivity(activity)

    suspend fun recordMatchAndUpdateStats(
        gameId: GameId,
        score: Int,
        correctCount: Int,
        totalQuestions: Int,
        avgSpeedMs: Long,
        durationSeconds: Int,
        isBotDuel: Boolean,
        botDifficulty: BotDifficulty?,
        botScore: Int,
        weakTopics: List<String>,
        isDailyPuzzle: Boolean = false
    ): MatchRecordEntity {
        val today = DateKeys.todayKey()
        val week = DateKeys.weekKey()
        val accuracy = if (totalQuestions > 0) ((correctCount * 100f) / totalQuestions).toInt() else 0

        val currentProfile = getOrCreateProfile()
        val currentRating = getOrCreateRating(gameId)
        val activity = getOrCreateTodayActivity(today)

        val outcome = when {
            !isBotDuel -> "solo"
            score > botScore -> "win"
            score < botScore -> "loss"
            else -> "draw"
        }

        // Elo K=32 strictly for bot duels only
        val eloDelta = if (isBotDuel && botDifficulty != null) {
            val botElo = if (botDifficulty == BotDifficulty.ADAPTIVE) {
                currentRating.elo
            } else {
                botDifficulty.targetElo
            }
            val scoreFactor = when (outcome) {
                "win" -> 1.0
                "draw" -> 0.5
                else -> 0.0
            }
            EloCalculator.calculateDelta(currentRating.elo, botElo, scoreFactor)
        } else {
            0
        }

        val newElo = (currentRating.elo + eloDelta).coerceAtLeast(400)
        val newTotalQ = currentRating.totalQuestions + totalQuestions
        val newAvgSpeed = if (avgSpeedMs > 0L) {
            if (currentRating.avgSpeedMs <= 0L) avgSpeedMs
            else ((currentRating.avgSpeedMs * 0.65) + (avgSpeedMs * 0.35)).toLong()
        } else {
            currentRating.avgSpeedMs
        }

        val updatedRating = currentRating.copy(
            elo = newElo,
            played = currentRating.played + 1,
            botWins = currentRating.botWins + if (outcome == "win") 1 else 0,
            botLosses = currentRating.botLosses + if (outcome == "loss") 1 else 0,
            botDraws = currentRating.botDraws + if (outcome == "draw") 1 else 0,
            bestScore = maxOf(currentRating.bestScore, score),
            totalCorrect = currentRating.totalCorrect + correctCount,
            totalQuestions = newTotalQ,
            avgSpeedMs = newAvgSpeed
        )
        saveRating(updatedRating)

        val updatedActivity = activity.copy(
            secondsPlayed = activity.secondsPlayed + durationSeconds.coerceAtLeast(1),
            puzzlesPlayed = activity.puzzlesPlayed + if (gameId.countsAsPuzzle) 1 else 0,
            matchesPlayed = activity.matchesPlayed + 1,
            duelsWon = activity.duelsWon + if (outcome == "win") 1 else 0,
            mathCorrect = activity.mathCorrect + if (gameId.category == GameCategory.MATH) correctCount else 0,
            streakCredited = true
        )
        saveDailyActivity(updatedActivity)

        // Update streak with 1 freeze and zero guilt messaging
        val yesterday = DateKeys.yesterdayKey()
        val twoDaysAgo = DateKeys.twoDaysAgoKey()
        var newStreak = currentProfile.streakDays
        var freezeAvail = currentProfile.freezeAvailable
        var lastFreezeUsed = currentProfile.lastFreezeUsedDay

        if (currentProfile.lastActiveDay != today) {
            when (currentProfile.lastActiveDay) {
                "" -> newStreak = 1
                yesterday -> newStreak = currentProfile.streakDays + 1
                twoDaysAgo -> {
                    if (freezeAvail) {
                        freezeAvail = false
                        lastFreezeUsed = today
                        newStreak = currentProfile.streakDays + 1
                    } else {
                        newStreak = 1
                    }
                }
                else -> {
                    newStreak = 1
                    freezeAvail = true
                }
            }
        }

        // Refresh freeze weekly
        if (currentProfile.weeklyChallengeId != week) {
            freezeAvail = true
        }

        val brainCard = BrainCardGenerator.create(
            accuracy = accuracy,
            avgSpeedMs = avgSpeedMs,
            focus = FocusTrack.fromId(currentProfile.focusTrack)
        )

        val weeklyScore = if (currentProfile.weeklyChallengeId == week) {
            currentProfile.weeklyChallengeScore + score
        } else {
            score
        }

        saveProfile(
            currentProfile.copy(
                streakDays = newStreak,
                longestStreak = maxOf(currentProfile.longestStreak, newStreak),
                freezeAvailable = freezeAvail,
                lastActiveDay = today,
                lastFreezeUsedDay = lastFreezeUsed,
                dailyPuzzleCompletedDay = if (isDailyPuzzle) today else currentProfile.dailyPuzzleCompletedDay,
                weeklyChallengeId = week,
                weeklyChallengeScore = weeklyScore,
                lastBrainTitle = brainCard.title,
                lastBrainSpeed = brainCard.speedLabel,
                lastBrainAccuracy = brainCard.accuracyPercent,
                lastBrainAvgMs = brainCard.avgMs
            )
        )

        val record = MatchRecordEntity(
            gameId = gameId.id,
            dayKey = today,
            weekKey = week,
            score = score,
            accuracy = accuracy,
            avgSpeedMs = avgSpeedMs,
            isBotDuel = isBotDuel,
            botDifficulty = botDifficulty?.id.orEmpty(),
            botScore = botScore,
            outcome = outcome,
            eloDelta = eloDelta,
            eloAfter = newElo,
            weakTopicsCsv = weakTopics.distinct().take(3).joinToString(","),
            durationSeconds = durationSeconds.coerceAtLeast(1),
            countsAsPuzzle = gameId.countsAsPuzzle
        )
        val insertedId = insertMatch(record)
        return record.copy(id = insertedId)
    }

    suspend fun addActiveSeconds(seconds: Int) {
        if (seconds <= 0) return
        val today = DateKeys.todayKey()
        val act = getOrCreateTodayActivity(today)
        saveDailyActivity(act.copy(secondsPlayed = act.secondsPlayed + seconds))
    }

    suspend fun resetAllStats() {
        dao.clearMatches()
        dao.clearRatings()
        dao.clearDailyActivities()
        val profile = getOrCreateProfile()
        saveProfile(
            profile.copy(
                streakDays = 0,
                longestStreak = 0,
                freezeAvailable = true,
                lastActiveDay = "",
                lastFreezeUsedDay = "",
                dailyPuzzleCompletedDay = "",
                weeklyChallengeScore = 0,
                lastBrainTitle = "Curious Challenger",
                lastBrainSpeed = "Warming up",
                lastBrainAccuracy = 0,
                lastBrainAvgMs = 0L
            )
        )
    }
}
