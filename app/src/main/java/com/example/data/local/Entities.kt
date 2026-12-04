package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val heightCm: Float = 175.5f,
    val weightKg: Float = 86.0f,
    val experienceMonths: Int = 11,
    val strengths: String = "Pernas e Braços",
    val weakPoints: String = "Peito e Ombros",
    val goal: String = "Emagrecer com perda gradual de gordura e ganhar muito músculo",
    val trainingDaysCsv: String = "SEG,TER,QUI,SEX,SAB",
    val availableEquipment: String = "Academia completa",
    val onboardingCompleted: Boolean = false
)

@Entity(tableName = "gym_day_plans")
data class GymDayPlanEntity(
    @PrimaryKey val dayOfWeek: Int, // 1 = SEG ... 7 = DOM
    val dayCode: String,
    val title: String,
    val focusSummary: String,
    val isPriorityChestOrShoulders: Boolean,
    val isRestDay: Boolean = false,
    val estimatedMinutes: Int = 55
)

@Entity(tableName = "gym_exercises")
data class GymExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayOfWeek: Int,
    val orderIndex: Int,
    val name: String,
    val muscleGroup: String,
    val isPriority: Boolean,
    val sets: Int,
    val repMin: Int,
    val repMax: Int,
    val restSeconds: Int,
    val currentWeightKg: Float,
    val postureTip: String
)

@Entity(tableName = "exercise_set_logs")
data class ExerciseSetLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val exerciseId: Int,
    val exerciseName: String,
    val muscleGroup: String,
    val sessionDateEpochDay: Long,
    val setNumber: Int,
    val weightKg: Float,
    val reps: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "workout_session_logs")
data class WorkoutSessionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateEpochDay: Long,
    val type: String, // "GYM" or "HOME"
    val title: String,
    val durationMinutes: Int,
    val focusTag: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "home_max_rep_logs")
data class HomeMaxRepLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val exerciseKey: String,
    val exerciseName: String,
    val reps: Int,
    val dateEpochDay: Long,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val dueDateEpochDay: Long,
    val priority: String, // "ALTA", "MEDIA", "BAIXA"
    val category: String, // "ESTUDO", "CASA", "SAUDE", "PESSOAL"
    val recurrence: String, // "UNICA", "DIARIA", "SEMANAL"
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val isCompleted: Boolean = false,
    val lastCompletedEpochDay: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "body_measurements")
data class BodyMeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateEpochDay: Long,
    val weightKg: Float,
    val chestCm: Float,
    val shouldersCm: Float,
    val armCm: Float,
    val waistCm: Float,
    val timestamp: Long = System.currentTimeMillis()
)
