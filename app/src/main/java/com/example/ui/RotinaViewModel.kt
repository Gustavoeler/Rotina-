package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.ExerciseSetLogEntity
import com.example.data.local.GymDayPlanEntity
import com.example.data.local.GymExerciseEntity
import com.example.data.local.HomeMaxRepLogEntity
import com.example.data.local.RotinaDatabase
import com.example.data.local.TaskEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WorkoutSessionLogEntity
import com.example.data.model.HomeExercise
import com.example.data.model.HomeWorkoutCatalog
import com.example.data.model.HomeWorkoutMode
import com.example.data.repository.AiCoachRepository
import com.example.data.repository.CoachContextSnapshot
import com.example.data.repository.RotinaRepository
import com.example.notifications.ReminderScheduler
import com.example.util.DateUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "RotinaViewModel"

data class ActiveSetUi(
    val setNumber: Int,
    val weightKg: Float,
    val reps: Int,
    val isDone: Boolean = false
)

data class ActiveGymExerciseUi(
    val exercise: GymExerciseEntity,
    val sets: List<ActiveSetUi>,
    val progressionApplied: Boolean = false
) {
    val hitTopReps: Boolean
        get() = sets.any { it.isDone && it.reps >= exercise.repMax }
    val allSetsDone: Boolean
        get() = sets.all { it.isDone }
}

data class ActiveGymWorkoutState(
    val dayPlan: GymDayPlanEntity,
    val exercises: List<ActiveGymExerciseUi>,
    val startedAtMillis: Long = System.currentTimeMillis(),
    val restRemainingSeconds: Int = 0,
    val restTotalSeconds: Int = 0,
    val isRestRunning: Boolean = false,
    val restJustFinishedTick: Int = 0
)

enum class CircuitPhase {
    ACTIVE,
    REST,
    COMPLETED
}

data class ActiveHomeWorkoutState(
    val mode: HomeWorkoutMode,
    val exercises: List<HomeExercise>,
    val currentIndex: Int = 0,
    val currentRound: Int = 1,
    val totalRounds: Int = 2,
    val isCircuitMode: Boolean = true,
    val activeSecondsConfig: Int = 40,
    val restSecondsConfig: Int = 20,
    val phase: CircuitPhase = CircuitPhase.ACTIVE,
    val remainingSeconds: Int = 40,
    val isTimerRunning: Boolean = false,
    val startedAtMillis: Long = System.currentTimeMillis(),
    val phaseBellTick: Int = 0
) {
    val currentExercise: HomeExercise?
        get() = exercises.getOrNull(currentIndex)
}

data class ChatMessageUi(
    val id: Long,
    val isUser: Boolean,
    val text: String,
    val isError: Boolean = false
)

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data object Loading : AiStreamState
    data class Streaming(val partialText: String) : AiStreamState
    data class Error(val message: String) : AiStreamState
}

data class AchievementUi(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean
)

data class RotinaMainState(
    val isLoaded: Boolean = false,
    val profile: UserProfileEntity = UserProfileEntity(),
    val dayPlans: List<GymDayPlanEntity> = emptyList(),
    val allExercises: List<GymExerciseEntity> = emptyList(),
    val setLogs: List<ExerciseSetLogEntity> = emptyList(),
    val sessions: List<WorkoutSessionLogEntity> = emptyList(),
    val homeMaxReps: List<HomeMaxRepLogEntity> = emptyList(),
    val tasks: List<TaskEntity> = emptyList(),
    val measurements: List<BodyMeasurementEntity> = emptyList(),
    val todayDayOfWeek: Int = DateUtils.todayDayOfWeekMon1(),
    val todayEpochDay: Long = DateUtils.todayEpochDay()
) {
    val todayGymPlan: GymDayPlanEntity?
        get() = dayPlans.find { it.dayOfWeek == todayDayOfWeek }

    val todayGymDone: Boolean
        get() = sessions.any { it.dateEpochDay == todayEpochDay && it.type == "GYM" }

    val todayHomeDone: Boolean
        get() = sessions.any { it.dateEpochDay == todayEpochDay && it.type == "HOME" }

    val streakDays: Int
        get() = DateUtils.calculateStreak(sessions.map { it.dateEpochDay }.toSet())

    val weeklySessionsCount: Int
        get() {
            val start = DateUtils.startOfCurrentWeekEpochDay()
            return sessions.count { it.dateEpochDay >= start && it.type == "GYM" }
        }

    val weeklyHomeSessionsCount: Int
        get() {
            val start = DateUtils.startOfCurrentWeekEpochDay()
            return sessions.count { it.dateEpochDay >= start && it.type == "HOME" }
        }

    val todayTasks: List<TaskEntity>
        get() = tasks.filter { it.dueDateEpochDay <= todayEpochDay }

    val recommendedHomeMode: HomeWorkoutMode
        get() {
            val gymPlan = todayGymPlan
            return if (gymPlan != null && gymPlan.isPriorityChestOrShoulders) {
                HomeWorkoutMode.ABDOMEN
            } else if (gymPlan?.isRestDay == true) {
                HomeWorkoutMode.QUEIMA
            } else {
                HomeWorkoutMode.PEITO_OMBROS
            }
        }

    val daysUntilNextMeasurement: Int
        get() {
            val latest = measurements.maxByOrNull { it.dateEpochDay } ?: return 0
            val elapsed = (todayEpochDay - latest.dateEpochDay).toInt()
            return (14 - elapsed).coerceAtLeast(0)
        }

    val achievements: List<AchievementUi>
        get() {
            val gymCount = sessions.count { it.type == "GYM" }
            val homeCount = sessions.count { it.type == "HOME" }
            val comboDay = sessions.groupBy { it.dateEpochDay }.values.any { dayList ->
                dayList.any { it.type == "GYM" } && dayList.any { it.type == "HOME" }
            }
            val chestShoulderCount = sessions.count { it.focusTag == "PEITO_OMBROS" }
            val completedTasks = tasks.count { it.isCompleted || it.lastCompletedEpochDay != null }
            return listOf(
                AchievementUi("first_gym", "Primeiro Passo", "Conclua seu 1º treino de academia", gymCount >= 1),
                AchievementUi("priority_focus", "Foco Peito & Ombros", "Complete 2 sessões prioritárias", chestShoulderCount >= 2),
                AchievementUi("home_starter", "Treino em Casa", "Conclua sua 1ª sessão sem equipamento", homeCount >= 1),
                AchievementUi("combo_day", "Dia Duplo", "Faça Academia + Casa no mesmo dia", comboDay),
                AchievementUi("streak_3", "Consistência 3D", "Alcance 3 dias seguidos treinando", streakDays >= 3),
                AchievementUi("streak_7", "Semana Imparável", "Alcance 7 dias seguidos treinando", streakDays >= 7),
                AchievementUi("tasks_5", "Rotina em Dia", "Conclua 5 tarefas no Rotina+", completedTasks >= 5),
                AchievementUi("measure_2", "Evolução Medida", "Registre 2 avaliações corporais", measurements.size >= 2)
            )
        }
}

class RotinaViewModel(application: Application) : AndroidViewModel(application) {
    private val db = RotinaDatabase.getInstance(application)
    private val repository = RotinaRepository(db)
    private val aiRepository = AiCoachRepository()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private val baseDataFlow = combine(
        repository.userProfile,
        repository.gymDayPlans,
        repository.gymExercises,
        repository.setLogs
    ) { profile, plans, exercises, setLogs ->
        Quad(profile, plans, exercises, setLogs)
    }

    private val secondaryDataFlow = combine(
        repository.workoutSessions,
        repository.homeMaxRepLogs,
        repository.tasks,
        repository.measurements
    ) { sessions, homeMax, tasks, measurements ->
        Quad(sessions, homeMax, tasks, measurements)
    }

    val mainState: StateFlow<RotinaMainState> = combine(
        baseDataFlow,
        secondaryDataFlow
    ) { base, sec ->
        val (profile, plans, exercises, setLogs) = base
        val (sessions, homeMax, tasks, measurements) = sec
        RotinaMainState(
            isLoaded = profile != null && plans.isNotEmpty(),
            profile = profile ?: UserProfileEntity(),
            dayPlans = plans,
            allExercises = exercises,
            setLogs = setLogs,
            sessions = sessions,
            homeMaxReps = homeMax,
            tasks = tasks,
            measurements = measurements
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RotinaMainState()
    )

    private val _activeGymWorkout = MutableStateFlow<ActiveGymWorkoutState?>(null)
    val activeGymWorkout: StateFlow<ActiveGymWorkoutState?> = _activeGymWorkout.asStateFlow()

    private val _activeHomeWorkout = MutableStateFlow<ActiveHomeWorkoutState?>(null)
    val activeHomeWorkout: StateFlow<ActiveHomeWorkoutState?> = _activeHomeWorkout.asStateFlow()

    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessageUi(
                id = 1L,
                isUser = false,
                text = "Fala! Sou seu Coach do Rotina+. Já tenho seu perfil (175,5 cm, 86 kg, foco em Peito e Ombros). Quer adaptar o treino de hoje, tirar dúvida de postura ou ajustar o treino em casa?"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessageUi>> = _chatMessages.asStateFlow()

    private val _aiStreamState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val aiStreamState: StateFlow<AiStreamState> = _aiStreamState.asStateFlow()

    private var restTimerJob: Job? = null
    private var homeTimerJob: Job? = null

    fun completeOnboarding(weightKg: Float, trainingDaysCsv: String, availableEquipment: String) {
        viewModelScope.launch {
            repository.completeOnboarding(weightKg, trainingDaysCsv, availableEquipment)
        }
    }

    fun updateProfile(profile: UserProfileEntity) {
        viewModelScope.launch {
            repository.updateProfile(profile)
        }
    }

    // --- ACTIVE GYM WORKOUT ---
    fun startGymWorkout(dayPlan: GymDayPlanEntity) {
        val exercises = mainState.value.allExercises
            .filter { it.dayOfWeek == dayPlan.dayOfWeek }
            .sortedBy { it.orderIndex }

        if (exercises.isEmpty()) return

        val activeExercises = exercises.map { ex ->
            val setList = (1..ex.sets).map { setNum ->
                ActiveSetUi(
                    setNumber = setNum,
                    weightKg = ex.currentWeightKg,
                    reps = ex.repMin,
                    isDone = false
                )
            }
            ActiveGymExerciseUi(exercise = ex, sets = setList)
        }

        _activeGymWorkout.value = ActiveGymWorkoutState(
            dayPlan = dayPlan,
            exercises = activeExercises
        )
    }

    fun dismissActiveGymWorkout() {
        restTimerJob?.cancel()
        _activeGymWorkout.value = null
    }

    fun adjustSetWeight(exerciseId: Int, setNumber: Int, deltaKg: Float) {
        _activeGymWorkout.update { current ->
            current ?: return@update null
            current.copy(
                exercises = current.exercises.map { exUi ->
                    if (exUi.exercise.id != exerciseId) exUi
                    else exUi.copy(
                        sets = exUi.sets.map { s ->
                            if (s.setNumber == setNumber) {
                                s.copy(weightKg = (s.weightKg + deltaKg).coerceAtLeast(0f))
                            } else s
                        }
                    )
                }
            )
        }
    }

    fun adjustSetReps(exerciseId: Int, setNumber: Int, deltaReps: Int) {
        _activeGymWorkout.update { current ->
            current ?: return@update null
            current.copy(
                exercises = current.exercises.map { exUi ->
                    if (exUi.exercise.id != exerciseId) exUi
                    else exUi.copy(
                        sets = exUi.sets.map { s ->
                            if (s.setNumber == setNumber) {
                                s.copy(reps = (s.reps + deltaReps).coerceIn(1, 50))
                            } else s
                        }
                    )
                }
            )
        }
    }

    fun toggleSetDone(exerciseId: Int, setNumber: Int) {
        var shouldStartRestSeconds: Int? = null
        _activeGymWorkout.update { current ->
            current ?: return@update null
            current.copy(
                exercises = current.exercises.map { exUi ->
                    if (exUi.exercise.id != exerciseId) exUi
                    else {
                        val updatedSets = exUi.sets.map { s ->
                            if (s.setNumber == setNumber) {
                                val nextDone = !s.isDone
                                if (nextDone) {
                                    shouldStartRestSeconds = exUi.exercise.restSeconds
                                }
                                s.copy(isDone = nextDone)
                            } else s
                        }
                        exUi.copy(sets = updatedSets)
                    }
                }
            )
        }
        shouldStartRestSeconds?.let { startRestTimer(it) }
    }

    fun applyProgressionIncrease(exerciseId: Int, incrementKg: Float = 2.5f) {
        val currentEx = _activeGymWorkout.value?.exercises?.find { it.exercise.id == exerciseId } ?: return
        val newWeight = currentEx.exercise.currentWeightKg + incrementKg
        viewModelScope.launch {
            repository.updateExerciseWeight(exerciseId, newWeight)
        }
        _activeGymWorkout.update { state ->
            state ?: return@update null
            state.copy(
                exercises = state.exercises.map { exUi ->
                    if (exUi.exercise.id != exerciseId) exUi
                    else exUi.copy(
                        exercise = exUi.exercise.copy(currentWeightKg = newWeight),
                        progressionApplied = true,
                        sets = exUi.sets.map { s ->
                            if (!s.isDone) s.copy(weightKg = newWeight) else s
                        }
                    )
                }
            )
        }
    }

    fun startRestTimer(seconds: Int) {
        restTimerJob?.cancel()
        _activeGymWorkout.update { state ->
            state?.copy(
                restRemainingSeconds = seconds,
                restTotalSeconds = seconds,
                isRestRunning = true
            )
        }
        restTimerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val curr = _activeGymWorkout.value ?: break
                if (!curr.isRestRunning) break
                val next = curr.restRemainingSeconds - 1
                if (next <= 0) {
                    _activeGymWorkout.update {
                        it?.copy(
                            restRemainingSeconds = 0,
                            isRestRunning = false,
                            restJustFinishedTick = it.restJustFinishedTick + 1
                        )
                    }
                    break
                } else {
                    _activeGymWorkout.update { it?.copy(restRemainingSeconds = next) }
                }
            }
        }
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        _activeGymWorkout.update { state ->
            state ?: return@update null
            val next = (state.restRemainingSeconds + deltaSeconds).coerceAtLeast(0)
            if (next == 0) {
                restTimerJob?.cancel()
                state.copy(restRemainingSeconds = 0, isRestRunning = false)
            } else {
                state.copy(
                    restRemainingSeconds = next,
                    restTotalSeconds = maxOf(state.restTotalSeconds, next)
                )
            }
        }
    }

    fun skipRestTimer() {
        restTimerJob?.cancel()
        _activeGymWorkout.update {
            it?.copy(restRemainingSeconds = 0, isRestRunning = false)
        }
    }

    fun finishGymWorkout() {
        val active = _activeGymWorkout.value ?: return
        restTimerJob?.cancel()
        val today = DateUtils.todayEpochDay()
        val durationMin = (((System.currentTimeMillis() - active.startedAtMillis) / 60_000L).toInt())
            .coerceIn(10, 180)
        val logs = active.exercises.flatMap { exUi ->
            exUi.sets.filter { it.isDone }.map { setUi ->
                ExerciseSetLogEntity(
                    exerciseId = exUi.exercise.id,
                    exerciseName = exUi.exercise.name,
                    muscleGroup = exUi.exercise.muscleGroup,
                    sessionDateEpochDay = today,
                    setNumber = setUi.setNumber,
                    weightKg = setUi.weightKg,
                    reps = setUi.reps
                )
            }
        }
        viewModelScope.launch {
            repository.saveCompletedGymWorkout(active.dayPlan, durationMin, logs)
            _activeGymWorkout.value = null
        }
    }

    // --- HOME WORKOUT (CASA) ---
    fun startHomeWorkout(mode: HomeWorkoutMode, isCircuitMode: Boolean = true) {
        homeTimerJob?.cancel()
        val exercises = HomeWorkoutCatalog.exercisesForMode(mode)
        val initialActive = if (isCircuitMode) 40 else (exercises.firstOrNull()?.defaultSeconds ?: 40)
        _activeHomeWorkout.value = ActiveHomeWorkoutState(
            mode = mode,
            exercises = exercises,
            currentIndex = 0,
            currentRound = 1,
            totalRounds = if (isCircuitMode) 2 else 3,
            isCircuitMode = isCircuitMode,
            activeSecondsConfig = 40,
            restSecondsConfig = 20,
            phase = CircuitPhase.ACTIVE,
            remainingSeconds = initialActive,
            isTimerRunning = false
        )
    }

    fun toggleHomeCircuitMode(isCircuit: Boolean) {
        homeTimerJob?.cancel()
        _activeHomeWorkout.update { state ->
            state ?: return@update null
            state.copy(
                isCircuitMode = isCircuit,
                isTimerRunning = false,
                phase = CircuitPhase.ACTIVE,
                remainingSeconds = if (isCircuit) state.activeSecondsConfig else (state.currentExercise?.defaultSeconds ?: 40)
            )
        }
    }

    fun toggleHomeTimerRunning() {
        val curr = _activeHomeWorkout.value ?: return
        if (curr.phase == CircuitPhase.COMPLETED) return
        if (curr.isTimerRunning) {
            homeTimerJob?.cancel()
            _activeHomeWorkout.update { it?.copy(isTimerRunning = false) }
        } else {
            _activeHomeWorkout.update { it?.copy(isTimerRunning = true) }
            startHomeCountdownLoop()
        }
    }

    private fun startHomeCountdownLoop() {
        homeTimerJob?.cancel()
        homeTimerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val curr = _activeHomeWorkout.value ?: break
                if (!curr.isTimerRunning || curr.phase == CircuitPhase.COMPLETED) break
                val nextSec = curr.remainingSeconds - 1
                if (nextSec > 0) {
                    _activeHomeWorkout.update { it?.copy(remainingSeconds = nextSec) }
                } else {
                    advanceHomeStepInternal()
                }
            }
        }
    }

    fun skipHomeStep() {
        advanceHomeStepInternal()
    }

    private fun advanceHomeStepInternal() {
        _activeHomeWorkout.update { curr ->
            curr ?: return@update null
            when (curr.phase) {
                CircuitPhase.ACTIVE -> {
                    val isLastExercise = curr.currentIndex >= curr.exercises.lastIndex
                    val isLastRound = curr.currentRound >= curr.totalRounds
                    if (isLastExercise && isLastRound) {
                        homeTimerJob?.cancel()
                        curr.copy(
                            phase = CircuitPhase.COMPLETED,
                            remainingSeconds = 0,
                            isTimerRunning = false,
                            phaseBellTick = curr.phaseBellTick + 1
                        )
                    } else {
                        curr.copy(
                            phase = CircuitPhase.REST,
                            remainingSeconds = curr.restSecondsConfig,
                            phaseBellTick = curr.phaseBellTick + 1
                        )
                    }
                }
                CircuitPhase.REST -> {
                    val isLastExercise = curr.currentIndex >= curr.exercises.lastIndex
                    val nextIndex = if (isLastExercise) 0 else curr.currentIndex + 1
                    val nextRound = if (isLastExercise) curr.currentRound + 1 else curr.currentRound
                    val nextDuration = if (curr.isCircuitMode) {
                        curr.activeSecondsConfig
                    } else {
                        curr.exercises.getOrNull(nextIndex)?.defaultSeconds ?: 40
                    }
                    curr.copy(
                        currentIndex = nextIndex,
                        currentRound = nextRound,
                        phase = CircuitPhase.ACTIVE,
                        remainingSeconds = nextDuration,
                        phaseBellTick = curr.phaseBellTick + 1
                    )
                }
                CircuitPhase.COMPLETED -> curr
            }
        }
    }

    fun dismissActiveHomeWorkout() {
        homeTimerJob?.cancel()
        _activeHomeWorkout.value = null
    }

    fun finishActiveHomeWorkout() {
        val active = _activeHomeWorkout.value ?: return
        homeTimerJob?.cancel()
        val durationMin = (((System.currentTimeMillis() - active.startedAtMillis) / 60_000L).toInt())
            .coerceIn(10, 45)
        viewModelScope.launch {
            repository.saveCompletedHomeWorkout(
                modeTitle = active.mode.title,
                durationMinutes = durationMin,
                focusTag = active.mode.id
            )
            _activeHomeWorkout.value = null
        }
    }

    fun quickToggleTodayHomeDone(mode: HomeWorkoutMode) {
        viewModelScope.launch {
            if (!mainState.value.todayHomeDone) {
                repository.saveCompletedHomeWorkout(
                    modeTitle = mode.title,
                    durationMinutes = 15,
                    focusTag = mode.id
                )
            }
        }
    }

    fun logHomeMaxRep(exercise: HomeExercise, reps: Int) {
        if (reps <= 0) return
        viewModelScope.launch {
            repository.logHomeMaxRep(exercise.key, exercise.name, reps)
        }
    }

    // --- TASKS ---
    fun createTask(
        title: String,
        dueDateEpochDay: Long,
        priority: String,
        category: String,
        recurrence: String,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val saved = repository.createTask(
                title = title,
                dueDateEpochDay = dueDateEpochDay,
                priority = priority,
                category = category,
                recurrence = recurrence,
                reminderEnabled = reminderEnabled,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute
            )
            if (saved.reminderEnabled) {
                ReminderScheduler.scheduleTaskReminder(getApplication(), saved)
            }
        }
    }

    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.toggleTaskCompletion(task)
        }
    }

    fun deleteTask(taskId: Int) {
        viewModelScope.launch {
            ReminderScheduler.cancelTaskReminder(getApplication(), taskId)
            repository.deleteTask(taskId)
        }
    }

    // --- MEASUREMENTS ---
    fun addMeasurement(
        weightKg: Float,
        chestCm: Float,
        shouldersCm: Float,
        armCm: Float,
        waistCm: Float
    ) {
        viewModelScope.launch {
            repository.addMeasurement(weightKg, chestCm, shouldersCm, armCm, waistCm)
        }
    }

    // --- AI COACH CHAT ---
    fun sendAiMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _aiStreamState.value is AiStreamState.Loading || _aiStreamState.value is AiStreamState.Streaming) {
            return
        }

        val stateSnapshot = mainState.value
        val coachContext = CoachContextSnapshot(
            heightCm = stateSnapshot.profile.heightCm,
            weightKg = stateSnapshot.profile.weightKg,
            experienceMonths = stateSnapshot.profile.experienceMonths,
            todayGymTitle = stateSnapshot.todayGymPlan?.title ?: "Dia livre",
            todayGymDone = stateSnapshot.todayGymDone,
            todayHomeDone = stateSnapshot.todayHomeDone,
            todayIsChestOrShoulders = stateSnapshot.todayGymPlan?.isPriorityChestOrShoulders == true,
            streakDays = stateSnapshot.streakDays,
            equipment = stateSnapshot.profile.availableEquipment
        )

        val historyBefore = _chatMessages.value
            .filter { !it.isError }
            .takeLast(12)
            .map { it.isUser to it.text }

        val userMsgId = System.currentTimeMillis()
        _chatMessages.update {
            it + ChatMessageUi(id = userMsgId, isUser = true, text = trimmed)
        }
        _aiStreamState.value = AiStreamState.Loading

        viewModelScope.launch {
            try {
                val reply = aiRepository.streamCoachReply(
                    snapshot = coachContext,
                    history = historyBefore,
                    userMessage = trimmed,
                    onPartialText = { partial ->
                        _aiStreamState.value = AiStreamState.Streaming(partial)
                    }
                )
                if (reply.isNotBlank()) {
                    _chatMessages.update {
                        it + ChatMessageUi(
                            id = System.currentTimeMillis(),
                            isUser = false,
                            text = reply
                        )
                    }
                    _aiStreamState.value = AiStreamState.Idle
                } else {
                    _aiStreamState.value = AiStreamState.Error("O assistente não retornou texto. Tente novamente.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Coach timed out", e)
                _aiStreamState.value = AiStreamState.Error("Tempo limite excedido na resposta da IA. Verifique a conexão e tente novamente.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Coach request failed", e)
                _aiStreamState.value = AiStreamState.Error(
                    e.localizedMessage ?: "Não foi possível conectar ao assistente de IA."
                )
            }
        }
    }

    fun clearAiError() {
        _aiStreamState.value = AiStreamState.Idle
    }
}

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
