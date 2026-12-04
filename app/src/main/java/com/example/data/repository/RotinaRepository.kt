package com.example.data.repository

import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.ExerciseSetLogEntity
import com.example.data.local.GymDayPlanEntity
import com.example.data.local.GymExerciseEntity
import com.example.data.local.HomeMaxRepLogEntity
import com.example.data.local.RotinaDatabase
import com.example.data.local.TaskEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WorkoutSessionLogEntity
import com.example.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class RotinaRepository(private val db: RotinaDatabase) {
    private val seedMutex = Mutex()

    val userProfile: Flow<UserProfileEntity?> = db.userProfileDao().observeProfile()
    val gymDayPlans: Flow<List<GymDayPlanEntity>> = db.gymPlanDao().observeAllDayPlans()
    val gymExercises: Flow<List<GymExerciseEntity>> = db.gymPlanDao().observeAllExercises()
    val setLogs: Flow<List<ExerciseSetLogEntity>> = db.workoutLogDao().observeAllSetLogs()
    val workoutSessions: Flow<List<WorkoutSessionLogEntity>> = db.workoutLogDao().observeAllSessions()
    val homeMaxRepLogs: Flow<List<HomeMaxRepLogEntity>> = db.workoutLogDao().observeAllHomeMaxReps()
    val tasks: Flow<List<TaskEntity>> = db.taskDao().observeAllTasks()
    val measurements: Flow<List<BodyMeasurementEntity>> = db.measurementDao().observeAllMeasurements()

    suspend fun ensureSeeded() {
        seedMutex.withLock {
            if (db.userProfileDao().getProfileOnce() == null) {
                db.userProfileDao().upsertProfile(UserProfileEntity())
            }
            if (db.gymPlanDao().countDayPlans() == 0) {
                db.gymPlanDao().insertDayPlans(defaultDayPlans())
                db.gymPlanDao().insertExercises(defaultExercises())
            }
            if (db.measurementDao().countMeasurements() == 0) {
                db.measurementDao().insertMeasurement(
                    BodyMeasurementEntity(
                        dateEpochDay = DateUtils.todayEpochDay(),
                        weightKg = 86.0f,
                        chestCm = 102.0f,
                        shouldersCm = 118.0f,
                        armCm = 38.0f,
                        waistCm = 90.0f
                    )
                )
            }
        }
    }

    suspend fun completeOnboarding(
        weightKg: Float,
        trainingDaysCsv: String,
        availableEquipment: String
    ) {
        val current = db.userProfileDao().getProfileOnce() ?: UserProfileEntity()
        db.userProfileDao().upsertProfile(
            current.copy(
                weightKg = weightKg,
                trainingDaysCsv = trainingDaysCsv,
                availableEquipment = availableEquipment,
                onboardingCompleted = true
            )
        )
    }

    suspend fun updateProfile(profile: UserProfileEntity) {
        db.userProfileDao().upsertProfile(profile)
    }

    suspend fun updateExerciseWeight(exerciseId: Int, newWeightKg: Float) {
        db.gymPlanDao().updateExerciseWeight(exerciseId, newWeightKg.coerceAtLeast(0f))
    }

    suspend fun saveCompletedGymWorkout(
        dayPlan: GymDayPlanEntity,
        durationMinutes: Int,
        setLogsToSave: List<ExerciseSetLogEntity>
    ) {
        if (setLogsToSave.isNotEmpty()) {
            db.workoutLogDao().insertSetLogs(setLogsToSave)
        }
        db.workoutLogDao().insertSession(
            WorkoutSessionLogEntity(
                dateEpochDay = DateUtils.todayEpochDay(),
                type = "GYM",
                title = dayPlan.title,
                durationMinutes = durationMinutes.coerceAtLeast(1),
                focusTag = if (dayPlan.isPriorityChestOrShoulders) "PEITO_OMBROS" else "MANUTENCAO"
            )
        )
    }

    suspend fun saveCompletedHomeWorkout(
        modeTitle: String,
        durationMinutes: Int,
        focusTag: String
    ) {
        db.workoutLogDao().insertSession(
            WorkoutSessionLogEntity(
                dateEpochDay = DateUtils.todayEpochDay(),
                type = "HOME",
                title = "Casa: $modeTitle",
                durationMinutes = durationMinutes.coerceAtLeast(1),
                focusTag = focusTag
            )
        )
    }

    suspend fun logHomeMaxRep(exerciseKey: String, exerciseName: String, reps: Int) {
        db.workoutLogDao().insertHomeMaxRep(
            HomeMaxRepLogEntity(
                exerciseKey = exerciseKey,
                exerciseName = exerciseName,
                reps = reps,
                dateEpochDay = DateUtils.todayEpochDay()
            )
        )
    }

    suspend fun createTask(
        title: String,
        dueDateEpochDay: Long,
        priority: String,
        category: String,
        recurrence: String,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ): TaskEntity {
        val entity = TaskEntity(
            title = title.trim(),
            dueDateEpochDay = dueDateEpochDay,
            priority = priority,
            category = category,
            recurrence = recurrence,
            reminderEnabled = reminderEnabled,
            reminderHour = reminderHour,
            reminderMinute = reminderMinute
        )
        val id = db.taskDao().insertTask(entity).toInt()
        return entity.copy(id = id)
    }

    suspend fun toggleTaskCompletion(task: TaskEntity) {
        val today = DateUtils.todayEpochDay()
        if (!task.isCompleted) {
            when (task.recurrence) {
                "DIARIA" -> {
                    // Advances recurring daily task to tomorrow while marking lastCompletedEpochDay
                    db.taskDao().updateTask(
                        task.copy(
                            dueDateEpochDay = maxOf(today + 1, task.dueDateEpochDay + 1),
                            lastCompletedEpochDay = today,
                            isCompleted = false
                        )
                    )
                }
                "SEMANAL" -> {
                    db.taskDao().updateTask(
                        task.copy(
                            dueDateEpochDay = maxOf(today + 7, task.dueDateEpochDay + 7),
                            lastCompletedEpochDay = today,
                            isCompleted = false
                        )
                    )
                }
                else -> {
                    db.taskDao().updateTask(
                        task.copy(
                            isCompleted = true,
                            lastCompletedEpochDay = today
                        )
                    )
                }
            }
        } else {
            db.taskDao().updateTask(task.copy(isCompleted = false))
        }
    }

    suspend fun deleteTask(taskId: Int) {
        db.taskDao().deleteTaskById(taskId)
    }

    suspend fun addMeasurement(
        weightKg: Float,
        chestCm: Float,
        shouldersCm: Float,
        armCm: Float,
        waistCm: Float
    ) {
        db.measurementDao().insertMeasurement(
            BodyMeasurementEntity(
                dateEpochDay = DateUtils.todayEpochDay(),
                weightKg = weightKg,
                chestCm = chestCm,
                shouldersCm = shouldersCm,
                armCm = armCm,
                waistCm = waistCm
            )
        )
        val profile = db.userProfileDao().getProfileOnce()
        if (profile != null) {
            db.userProfileDao().upsertProfile(profile.copy(weightKg = weightKg))
        }
    }

    private fun defaultDayPlans(): List<GymDayPlanEntity> = listOf(
        GymDayPlanEntity(
            dayOfWeek = 1,
            dayCode = "SEG",
            title = "Peito & Ombros A",
            focusSummary = "Ênfase Peito Superior + Desenvolvimento e Lateral",
            isPriorityChestOrShoulders = true,
            isRestDay = false,
            estimatedMinutes = 55
        ),
        GymDayPlanEntity(
            dayOfWeek = 2,
            dayCode = "TER",
            title = "Costas, Trapézio & Bíceps",
            focusSummary = "Manutenção de costas e bíceps + foco em postura e trapézio",
            isPriorityChestOrShoulders = false,
            isRestDay = false,
            estimatedMinutes = 50
        ),
        GymDayPlanEntity(
            dayOfWeek = 3,
            dayCode = "QUA",
            title = "Recuperação Ativa",
            focusSummary = "Caminhada leve, mobilidade de ombros e sono de 8h",
            isPriorityChestOrShoulders = false,
            isRestDay = true,
            estimatedMinutes = 20
        ),
        GymDayPlanEntity(
            dayOfWeek = 4,
            dayCode = "QUI",
            title = "Pernas, Glúteos & Panturrilha",
            focusSummary = "Manutenção de força inferior com controle de carga",
            isPriorityChestOrShoulders = false,
            isRestDay = false,
            estimatedMinutes = 55
        ),
        GymDayPlanEntity(
            dayOfWeek = 5,
            dayCode = "SEX",
            title = "Peito & Ombros B",
            focusSummary = "Ênfase Peito Reto, Crucifixo, Elevação Lateral e Posterior",
            isPriorityChestOrShoulders = true,
            isRestDay = false,
            estimatedMinutes = 60
        ),
        GymDayPlanEntity(
            dayOfWeek = 6,
            dayCode = "SAB",
            title = "Braços, Trapézio & Abdômen",
            focusSummary = "Manutenção de bíceps e tríceps + trapézio e core",
            isPriorityChestOrShoulders = false,
            isRestDay = false,
            estimatedMinutes = 45
        ),
        GymDayPlanEntity(
            dayOfWeek = 7,
            dayCode = "DOM",
            title = "Descanso Total",
            focusSummary = "Hidratação, comida de verdade e preparo da semana",
            isPriorityChestOrShoulders = false,
            isRestDay = true,
            estimatedMinutes = 0
        )
    )

    private fun defaultExercises(): List<GymExerciseEntity> = listOf(
        // DIA 1 - SEG: Peito & Ombros A (Prioridade)
        GymExerciseEntity(
            dayOfWeek = 1, orderIndex = 1,
            name = "Supino Inclinado com Halteres",
            muscleGroup = "Peito", isPriority = true,
            sets = 4, repMin = 8, repMax = 10, restSeconds = 90, currentWeightKg = 24f,
            postureTip = "Banco a 30°, escápulas retraídas, desça os halteres na linha do peito superior sem abrir demais os cotovelos."
        ),
        GymExerciseEntity(
            dayOfWeek = 1, orderIndex = 2,
            name = "Supino Reto com Barra",
            muscleGroup = "Peito", isPriority = true,
            sets = 3, repMin = 8, repMax = 10, restSeconds = 90, currentWeightKg = 60f,
            postureTip = "Pés firmes no chão, leve arco torácico natural e barra tocando suavemente o meio do peito."
        ),
        GymExerciseEntity(
            dayOfWeek = 1, orderIndex = 3,
            name = "Crucifixo Inclinado na Polia",
            muscleGroup = "Peito", isPriority = true,
            sets = 3, repMin = 12, repMax = 15, restSeconds = 60, currentWeightKg = 15f,
            postureTip = "Cotovelos levemente flexionados e fixos, feche os braços contraindo o peito por 1 segundo."
        ),
        GymExerciseEntity(
            dayOfWeek = 1, orderIndex = 4,
            name = "Desenvolvimento com Halteres",
            muscleGroup = "Ombros", isPriority = true,
            sets = 4, repMin = 8, repMax = 10, restSeconds = 90, currentWeightKg = 18f,
            postureTip = "Banco quase reto (80°), abdômen travado para não hiperextender a lombar, cotovelos levemente à frente do tronco."
        ),
        GymExerciseEntity(
            dayOfWeek = 1, orderIndex = 5,
            name = "Elevação Lateral com Halteres",
            muscleGroup = "Ombros", isPriority = true,
            sets = 4, repMin = 12, repMax = 15, restSeconds = 60, currentWeightKg = 10f,
            postureTip = "Eleve no plano escapular até a altura dos ombros evitando encolher o trapézio; controle a descida em 2s."
        ),
        GymExerciseEntity(
            dayOfWeek = 1, orderIndex = 6,
            name = "Abdominal Infra na Paralela",
            muscleGroup = "Abdômen", isPriority = false,
            sets = 3, repMin = 12, repMax = 15, restSeconds = 45, currentWeightKg = 0f,
            postureTip = "Eleve os joelhos ou pernas girando levemente o quadril para cima sem balançar o corpo."
        ),

        // DIA 2 - TER: Costas, Trapézio & Bíceps
        GymExerciseEntity(
            dayOfWeek = 2, orderIndex = 1,
            name = "Puxada Frente Aberta",
            muscleGroup = "Costas", isPriority = false,
            sets = 3, repMin = 10, repMax = 12, restSeconds = 75, currentWeightKg = 55f,
            postureTip = "Peito aberto, puxe levando os cotovelos em direção ao quadril e controle o retorno."
        ),
        GymExerciseEntity(
            dayOfWeek = 2, orderIndex = 2,
            name = "Remada Baixa Triângulo",
            muscleGroup = "Costas", isPriority = false,
            sets = 3, repMin = 10, repMax = 12, restSeconds = 75, currentWeightKg = 50f,
            postureTip = "Coluna neutra sem balançar o tronco; aperte as escápulas no final do movimento."
        ),
        GymExerciseEntity(
            dayOfWeek = 2, orderIndex = 3,
            name = "Elevação Posterior na Polia",
            muscleGroup = "Ombros", isPriority = true,
            sets = 3, repMin = 12, repMax = 15, restSeconds = 60, currentWeightKg = 10f,
            postureTip = "Puxe em diagonal para trás focando no deltoide posterior sem dobrar excessivamente os punhos."
        ),
        GymExerciseEntity(
            dayOfWeek = 2, orderIndex = 4,
            name = "Encolhimento com Halteres",
            muscleGroup = "Trapézio", isPriority = false,
            sets = 3, repMin = 12, repMax = 15, restSeconds = 60, currentWeightKg = 24f,
            postureTip = "Eleve os ombros em linha vertical em direção às orelhas, segure 1s no topo e não gire os ombros."
        ),
        GymExerciseEntity(
            dayOfWeek = 2, orderIndex = 5,
            name = "Rosca Direta Barra W",
            muscleGroup = "Bíceps", isPriority = false,
            sets = 3, repMin = 10, repMax = 12, restSeconds = 60, currentWeightKg = 26f,
            postureTip = "Cotovelos fixos ao lado do tronco, sem usar impulso da lombar."
        ),

        // DIA 4 - QUI: Pernas, Glúteos & Panturrilha
        GymExerciseEntity(
            dayOfWeek = 4, orderIndex = 1,
            name = "Agachamento Livre",
            muscleGroup = "Pernas", isPriority = false,
            sets = 3, repMin = 8, repMax = 10, restSeconds = 90, currentWeightKg = 70f,
            postureTip = "Pés firmes, joelhos acompanhando a ponta dos pés e core estabilizado."
        ),
        GymExerciseEntity(
            dayOfWeek = 4, orderIndex = 2,
            name = "Leg Press 45°",
            muscleGroup = "Pernas", isPriority = false,
            sets = 3, repMin = 10, repMax = 12, restSeconds = 90, currentWeightKg = 140f,
            postureTip = "Não tire a lombar do encosto no fundo do movimento; mantenha controle total."
        ),
        GymExerciseEntity(
            dayOfWeek = 4, orderIndex = 3,
            name = "Mesa Flexora",
            muscleGroup = "Pernas", isPriority = false,
            sets = 3, repMin = 10, repMax = 12, restSeconds = 60, currentWeightKg = 40f,
            postureTip = "Quadril colado no banco durante toda a flexão de joelhos."
        ),
        GymExerciseEntity(
            dayOfWeek = 4, orderIndex = 4,
            name = "Elevação Pélvica na Máquina",
            muscleGroup = "Glúteos", isPriority = false,
            sets = 3, repMin = 10, repMax = 12, restSeconds = 60, currentWeightKg = 60f,
            postureTip = "Queixo levemente recolhido, contraia forte os glúteos no topo sem forçar a lombar."
        ),
        GymExerciseEntity(
            dayOfWeek = 4, orderIndex = 5,
            name = "Panturrilha em Pé",
            muscleGroup = "Panturrilha", isPriority = false,
            sets = 4, repMin = 15, repMax = 20, restSeconds = 45, currentWeightKg = 45f,
            postureTip = "Amplitude máxima: alongue bem embaixo por 1s e suba forte até a ponta dos pés."
        ),

        // DIA 5 - SEX: Peito & Ombros B (Prioridade)
        GymExerciseEntity(
            dayOfWeek = 5, orderIndex = 1,
            name = "Supino Reto com Halteres",
            muscleGroup = "Peito", isPriority = true,
            sets = 4, repMin = 8, repMax = 10, restSeconds = 90, currentWeightKg = 26f,
            postureTip = "Desça os halteres ao lado do peito com punhos neutros/firmes e empurre de forma controlada."
        ),
        GymExerciseEntity(
            dayOfWeek = 5, orderIndex = 2,
            name = "Supino Inclinado Máquina",
            muscleGroup = "Peito", isPriority = true,
            sets = 3, repMin = 10, repMax = 12, restSeconds = 75, currentWeightKg = 45f,
            postureTip = "Ajuste o banco para que a pegada alinhe com o peito superior; ombros sempre baixos."
        ),
        GymExerciseEntity(
            dayOfWeek = 5, orderIndex = 3,
            name = "Crucifixo Reto (Peck Deck)",
            muscleGroup = "Peito", isPriority = true,
            sets = 3, repMin = 12, repMax = 15, restSeconds = 60, currentWeightKg = 40f,
            postureTip = "Mantenha ombros encaixados atrás e foco em aproximar os cotovelos, não só as mãos."
        ),
        GymExerciseEntity(
            dayOfWeek = 5, orderIndex = 4,
            name = "Desenvolvimento Máquina",
            muscleGroup = "Ombros", isPriority = true,
            sets = 4, repMin = 10, repMax = 12, restSeconds = 75, currentWeightKg = 35f,
            postureTip = "Evite travar os cotovelos no topo e mantenha as costas bem apoiadas no encosto."
        ),
        GymExerciseEntity(
            dayOfWeek = 5, orderIndex = 5,
            name = "Elevação Lateral na Polia",
            muscleGroup = "Ombros", isPriority = true,
            sets = 4, repMin = 12, repMax = 15, restSeconds = 60, currentWeightKg = 7.5f,
            postureTip = "Polia na altura do punho; tensão contínua do início ao fim sem balançar o corpo."
        ),
        GymExerciseEntity(
            dayOfWeek = 5, orderIndex = 6,
            name = "Elevação Posterior (Crucifixo Invertido)",
            muscleGroup = "Ombros", isPriority = true,
            sets = 4, repMin = 12, repMax = 15, restSeconds = 60, currentWeightKg = 30f,
            postureTip = "Peito apoiado no banco, abra os braços lateralmente mantendo ombros longe das orelhas."
        ),
        GymExerciseEntity(
            dayOfWeek = 5, orderIndex = 7,
            name = "Abdominal Crunch na Polia",
            muscleGroup = "Abdômen", isPriority = false,
            sets = 3, repMin = 15, repMax = 15, restSeconds = 45, currentWeightKg = 25f,
            postureTip = "Flexione a coluna enrolando o tronco em direção ao quadril, mantendo o quadril parado."
        ),

        // DIA 6 - SAB: Braços, Trapézio & Abdômen (Manutenção + Trapézio)
        GymExerciseEntity(
            dayOfWeek = 6, orderIndex = 1,
            name = "Tríceps Pulley Corda",
            muscleGroup = "Tríceps", isPriority = false,
            sets = 3, repMin = 10, repMax = 12, restSeconds = 60, currentWeightKg = 25f,
            postureTip = "Cotovelos colados às costelas; abra a corda no final para máxima contração."
        ),
        GymExerciseEntity(
            dayOfWeek = 6, orderIndex = 2,
            name = "Tríceps Francês com Halter",
            muscleGroup = "Tríceps", isPriority = false,
            sets = 3, repMin = 10, repMax = 12, restSeconds = 60, currentWeightKg = 18f,
            postureTip = "Mantenha os cotovelos apontados para cima e controle o alongamento atrás da cabeça."
        ),
        GymExerciseEntity(
            dayOfWeek = 6, orderIndex = 3,
            name = "Rosca Alternada com Halteres",
            muscleGroup = "Bíceps", isPriority = false,
            sets = 3, repMin = 10, repMax = 12, restSeconds = 60, currentWeightKg = 14f,
            postureTip = "Suba controlando a supinação sem projetar o ombro para frente."
        ),
        GymExerciseEntity(
            dayOfWeek = 6, orderIndex = 4,
            name = "Encolhimento na Barra Guiada",
            muscleGroup = "Trapézio", isPriority = false,
            sets = 3, repMin = 12, repMax = 15, restSeconds = 60, currentWeightKg = 50f,
            postureTip = "Braços estendidos como ganchos; suba o trapézio verticalmente e segure 1s."
        ),
        GymExerciseEntity(
            dayOfWeek = 6, orderIndex = 5,
            name = "Panturrilha Sentado",
            muscleGroup = "Panturrilha", isPriority = false,
            sets = 3, repMin = 15, repMax = 20, restSeconds = 45, currentWeightKg = 35f,
            postureTip = "Movimento completo e lento sem quicar no fundo."
        ),
        GymExerciseEntity(
            dayOfWeek = 6, orderIndex = 6,
            name = "Abdominal Supra + Prancha",
            muscleGroup = "Abdômen", isPriority = false,
            sets = 3, repMin = 15, repMax = 20, restSeconds = 45, currentWeightKg = 0f,
            postureTip = "Respire soltando o ar na contração e mantenha a lombar protegida."
        )
    )
}
