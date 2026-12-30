package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BotDifficulty
import com.example.data.BrainCardGenerator
import com.example.data.DailyActivityEntity
import com.example.data.DailyQuestItem
import com.example.data.DateKeys
import com.example.data.EloCalculator
import com.example.data.FocusTrack
import com.example.data.GameId
import com.example.data.GameRatingEntity
import com.example.data.MatchRecordEntity
import com.example.data.PinHasher
import com.example.data.SimianDatabase
import com.example.data.SimianRepository
import com.example.data.TipGenerator
import com.example.data.UserProfileEntity
import com.example.util.SoundEffects
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab(val label: String) {
    HOME("Home"),
    PLAY("Play"),
    LEADERBOARD("Ranks"),
    PROFILE("Profile")
}

sealed interface AppRoute {
    data object Loading : AppRoute
    data object Onboarding : AppRoute
    data object Main : AppRoute
    data class ActiveGame(
        val gameId: GameId,
        val isBotDuel: Boolean,
        val botDifficulty: BotDifficulty,
        val isDailyPuzzle: Boolean = false
    ) : AppRoute
    data class Result(
        val record: MatchRecordEntity,
        val gameId: GameId,
        val correctCount: Int,
        val totalQuestions: Int,
        val weakTopics: List<String>,
        val tip: String,
        val isDailyPuzzle: Boolean = false
    ) : AppRoute
    data object ParentTeacher : AppRoute
}

data class SimianUiState(
    val isLoaded: Boolean = false,
    val profile: UserProfileEntity = UserProfileEntity(),
    val ratings: Map<String, GameRatingEntity> = emptyMap(),
    val recentMatches: List<MatchRecordEntity> = emptyList(),
    val recentActivities: List<DailyActivityEntity> = emptyList(),
    val todayActivity: DailyActivityEntity = DailyActivityEntity(dayKey = DateKeys.todayKey()),
    val dailyQuests: List<DailyQuestItem> = emptyList(),
    val overallElo: Int = EloCalculator.STARTING_ELO,
    val showTimeLimitDialog: Boolean = false,
    val showPuzzleCapDialog: Boolean = false,
    val parentPinUnlocked: Boolean = false,
    val pendingPinError: String = ""
) {
    val dailyLimitReached: Boolean
        get() = todayActivity.secondsPlayed >= profile.dailyLimitMinutes * 60

    val puzzleCapReached: Boolean
        get() = todayActivity.puzzlesPlayed >= profile.puzzleCapPerDay

    val isDailyPuzzleDone: Boolean
        get() = profile.dailyPuzzleCompletedDay == DateKeys.todayKey()

    val usedFreezeToday: Boolean
        get() = profile.lastFreezeUsedDay == DateKeys.todayKey()
}

class SimianViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SimianRepository

    init {
        val db = SimianDatabase.getInstance(application)
        repository = SimianRepository(db.simianDao())
        viewModelScope.launch {
            repository.getOrCreateProfile()
            repository.getOrCreateTodayActivity(DateKeys.todayKey())
        }
    }

    private val _currentTab = MutableStateFlow(MainTab.HOME)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _route = MutableStateFlow<AppRoute>(AppRoute.Loading)
    val route: StateFlow<AppRoute> = _route.asStateFlow()

    private val _showTimeLimitDialog = MutableStateFlow(false)
    private val _showPuzzleCapDialog = MutableStateFlow(false)
    private val _parentUnlocked = MutableStateFlow(false)
    private val _pinError = MutableStateFlow("")
    private var lastBypassDay = ""

    private val todayKey = DateKeys.todayKey()

    val uiState: StateFlow<SimianUiState> = combine(
        repository.profileFlow,
        repository.ratingsFlow,
        repository.recentMatchesFlow,
        repository.recentActivitiesFlow,
        repository.observeTodayActivity(todayKey)
    ) { profile, ratings, matches, activities, todayAct ->
        val safeProfile = profile ?: UserProfileEntity()
        val ratingMap = ratings.associateBy { it.gameId }
        val overallElo = if (ratings.isEmpty()) {
            EloCalculator.STARTING_ELO
        } else {
            ratings.map { it.elo }.average().toInt()
        }
        val safeToday = todayAct ?: DailyActivityEntity(dayKey = todayKey)
        val quests = listOf(
            DailyQuestItem(
                id = 1,
                title = "Warm up with 2 rounds",
                subtitle = "Play any two games today",
                current = safeToday.matchesPlayed.coerceAtMost(2),
                target = 2,
                rewardXp = 40
            ),
            DailyQuestItem(
                id = 2,
                title = "Solve 10 math questions",
                subtitle = "Sprint, Mixed, Fastest, or Flash",
                current = safeToday.mathCorrect.coerceAtMost(10),
                target = 10,
                rewardXp = 50
            ),
            DailyQuestItem(
                id = 3,
                title = "Beat a Bot once",
                subtitle = "Any bot duel counts toward Elo",
                current = safeToday.duelsWon.coerceAtMost(1),
                target = 1,
                rewardXp = 60
            )
        )
        SimianUiState(
            isLoaded = profile != null,
            profile = safeProfile,
            ratings = ratingMap,
            recentMatches = matches,
            recentActivities = activities,
            todayActivity = safeToday,
            dailyQuests = quests,
            overallElo = overallElo
        )
    }.combine(
        combine(_showTimeLimitDialog, _showPuzzleCapDialog, _parentUnlocked, _pinError) { t, p, u, e ->
            listOf(t, p, u, e)
        }
    ) { base, flags ->
        val state = base.copy(
            showTimeLimitDialog = flags[0] as Boolean,
            showPuzzleCapDialog = flags[1] as Boolean,
            parentPinUnlocked = flags[2] as Boolean,
            pendingPinError = flags[3] as String
        )
        if (_route.value is AppRoute.Loading && state.isLoaded) {
            _route.value = if (state.profile.onboardingComplete) AppRoute.Main else AppRoute.Onboarding
        }
        state
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SimianUiState()
    )

    fun selectTab(tab: MainTab) {
        _currentTab.value = tab
        if (_route.value !is AppRoute.Main) {
            _route.value = AppRoute.Main
        }
    }

    fun navigateHome() {
        _currentTab.value = MainTab.HOME
        _parentUnlocked.value = false
        _pinError.value = ""
        _route.value = AppRoute.Main
    }

    fun navigateBackToMain() {
        _parentUnlocked.value = false
        _pinError.value = ""
        _route.value = AppRoute.Main
    }

    fun dismissDialogs() {
        _showTimeLimitDialog.value = false
        _showPuzzleCapDialog.value = false
    }

    fun launchGame(
        gameId: GameId,
        isBotDuel: Boolean = gameId.supportsBotDuel,
        botDifficulty: BotDifficulty = BotDifficulty.fromId(uiState.value.profile.preferredBotDifficulty),
        isDailyPuzzle: Boolean = false
    ) {
        val state = uiState.value
        val today = DateKeys.todayKey()
        if (state.dailyLimitReached && lastBypassDay != today) {
            _showTimeLimitDialog.value = true
            return
        }
        if (gameId.countsAsPuzzle && state.puzzleCapReached && !isDailyPuzzle) {
            _showPuzzleCapDialog.value = true
            return
        }
        _route.value = AppRoute.ActiveGame(
            gameId = gameId,
            isBotDuel = isBotDuel && gameId.supportsBotDuel,
            botDifficulty = botDifficulty,
            isDailyPuzzle = isDailyPuzzle
        )
    }

    fun openDailyPuzzle() {
        val puzzleGames = listOf(GameId.MINI_SUDOKU, GameId.CROSS_MATH, GameId.CAGE_ARITHMETIC, GameId.NUMBER_MAZE)
        val dayHash = kotlin.math.abs(DateKeys.todayKey().hashCode())
        val game = puzzleGames[dayHash % puzzleGames.size]
        launchGame(gameId = game, isBotDuel = false, isDailyPuzzle = true)
    }

    fun completeOnboarding(
        reelsReport: String,
        nickname: String,
        age: Int,
        grade: Int,
        avatarIndex: Int,
        focusTrack: FocusTrack,
        dailyGoalMinutes: Int,
        brainAccuracy: Int,
        brainAvgMs: Long
    ) {
        viewModelScope.launch {
            val existing = repository.getOrCreateProfile()
            val safeName = nickname.trim().ifEmpty { "Explorer" }.take(18)
            val card = BrainCardGenerator.create(brainAccuracy, brainAvgMs, focusTrack)
            repository.saveProfile(
                existing.copy(
                    reelsSelfReport = reelsReport,
                    nickname = safeName,
                    age = age.coerceIn(9, 18),
                    grade = grade.coerceIn(4, 12),
                    avatarIndex = avatarIndex,
                    focusTrack = focusTrack.id,
                    dailyGoalMinutes = dailyGoalMinutes.coerceIn(5, 30),
                    onboardingComplete = true,
                    lastBrainTitle = card.title,
                    lastBrainSpeed = card.speedLabel,
                    lastBrainAccuracy = card.accuracyPercent,
                    lastBrainAvgMs = card.avgMs
                )
            )
            _route.value = AppRoute.Main
            _currentTab.value = MainTab.HOME
        }
    }

    fun skipOnboarding() {
        viewModelScope.launch {
            val existing = repository.getOrCreateProfile()
            repository.saveProfile(
                existing.copy(
                    nickname = existing.nickname.ifBlank { "Explorer" },
                    onboardingComplete = true
                )
            )
            _route.value = AppRoute.Main
            _currentTab.value = MainTab.HOME
        }
    }

    fun finishMatch(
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
    ) {
        viewModelScope.launch {
            val record = repository.recordMatchAndUpdateStats(
                gameId = gameId,
                score = score,
                correctCount = correctCount,
                totalQuestions = totalQuestions,
                avgSpeedMs = avgSpeedMs,
                durationSeconds = durationSeconds,
                isBotDuel = isBotDuel,
                botDifficulty = botDifficulty,
                botScore = botScore,
                weakTopics = weakTopics,
                isDailyPuzzle = isDailyPuzzle
            )
            val tip = TipGenerator.tipFor(weakTopics, record.accuracy, avgSpeedMs)
            _route.value = AppRoute.Result(
                record = record,
                gameId = gameId,
                correctCount = correctCount,
                totalQuestions = totalQuestions,
                weakTopics = weakTopics.distinct().take(3),
                tip = tip,
                isDailyPuzzle = isDailyPuzzle
            )
        }
    }

    fun updateProfileDetails(nickname: String, grade: Int, avatarIndex: Int) {
        viewModelScope.launch {
            val current = repository.getOrCreateProfile()
            repository.saveProfile(
                current.copy(
                    nickname = nickname.trim().ifEmpty { current.nickname }.take(18),
                    grade = grade.coerceIn(4, 12),
                    avatarIndex = avatarIndex
                )
            )
        }
    }

    fun updatePreferences(
        soundEnabled: Boolean? = null,
        reducedMotion: Boolean? = null,
        darkTheme: Boolean? = null,
        dailyGoalMinutes: Int? = null,
        preferredBot: BotDifficulty? = null
    ) {
        viewModelScope.launch {
            val current = repository.getOrCreateProfile()
            repository.saveProfile(
                current.copy(
                    soundEnabled = soundEnabled ?: current.soundEnabled,
                    reducedMotion = reducedMotion ?: current.reducedMotion,
                    darkTheme = darkTheme ?: current.darkTheme,
                    dailyGoalMinutes = dailyGoalMinutes ?: current.dailyGoalMinutes,
                    preferredBotDifficulty = preferredBot?.id ?: current.preferredBotDifficulty
                )
            )
        }
    }

    fun openParentTeacherView() {
        _pinError.value = ""
        _parentUnlocked.value = false
        _route.value = AppRoute.ParentTeacher
    }

    fun setOrVerifyParentPin(pin: String) {
        if (pin.length != 4 || !pin.all { it.isDigit() }) {
            _pinError.value = "Enter a 4-digit PIN."
            return
        }
        viewModelScope.launch {
            val current = repository.getOrCreateProfile()
            if (current.parentPinHash.isEmpty()) {
                val salt = PinHasher.generateSalt()
                val hash = PinHasher.hashPin(pin, salt)
                repository.saveProfile(current.copy(parentPinHash = hash, parentPinSalt = salt))
                _parentUnlocked.value = true
                _pinError.value = ""
            } else if (PinHasher.verify(pin, current.parentPinSalt, current.parentPinHash)) {
                _parentUnlocked.value = true
                _pinError.value = ""
            } else {
                _pinError.value = "Wrong PIN — try again."
            }
        }
    }

    fun updateParentLimits(dailyLimitMinutes: Int, puzzleCapPerDay: Int) {
        viewModelScope.launch {
            val current = repository.getOrCreateProfile()
            repository.saveProfile(
                current.copy(
                    dailyLimitMinutes = dailyLimitMinutes.coerceIn(5, 60),
                    puzzleCapPerDay = puzzleCapPerDay.coerceIn(3, 25)
                )
            )
        }
    }

    fun grantExtraSessionToday() {
        lastBypassDay = DateKeys.todayKey()
        _showTimeLimitDialog.value = false
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllStats()
        }
    }

    fun getLast7DaysMinutes(): List<Pair<String, Int>> {
        val byDay = uiState.value.recentActivities.associateBy { it.dayKey }
        return DateKeys.last7DayKeys().map { (key, label) ->
            val secs = byDay[key]?.secondsPlayed ?: 0
            label to (secs / 60)
        }
    }

    fun getLast7DaysScoreTrend(): List<Pair<String, Int>> {
        val matches = uiState.value.recentMatches.groupBy { it.dayKey }
        return DateKeys.last7DayKeys().map { (key, label) ->
            val avg = matches[key]?.map { it.score }?.average()?.toInt() ?: 0
            label to avg
        }
    }

    override fun onCleared() {
        super.onCleared()
        SoundEffects.release()
    }
}
