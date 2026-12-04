package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)
}

@Dao
interface GymPlanDao {
    @Query("SELECT * FROM gym_day_plans ORDER BY dayOfWeek ASC")
    fun observeAllDayPlans(): Flow<List<GymDayPlanEntity>>

    @Query("SELECT COUNT(*) FROM gym_day_plans")
    suspend fun countDayPlans(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDayPlans(plans: List<GymDayPlanEntity>)

    @Query("SELECT * FROM gym_exercises ORDER BY dayOfWeek ASC, orderIndex ASC")
    fun observeAllExercises(): Flow<List<GymExerciseEntity>>

    @Query("SELECT * FROM gym_exercises WHERE dayOfWeek = :dayOfWeek ORDER BY orderIndex ASC")
    fun observeExercisesForDay(dayOfWeek: Int): Flow<List<GymExerciseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<GymExerciseEntity>)

    @Query("UPDATE gym_exercises SET currentWeightKg = :newWeight WHERE id = :exerciseId")
    suspend fun updateExerciseWeight(exerciseId: Int, newWeight: Float)
}

@Dao
interface WorkoutLogDao {
    @Query("SELECT * FROM exercise_set_logs ORDER BY timestamp DESC")
    fun observeAllSetLogs(): Flow<List<ExerciseSetLogEntity>>

    @Query("SELECT * FROM exercise_set_logs WHERE exerciseName = :exerciseName ORDER BY timestamp ASC")
    fun observeSetLogsForExercise(exerciseName: String): Flow<List<ExerciseSetLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetLogs(logs: List<ExerciseSetLogEntity>)

    @Query("SELECT * FROM workout_session_logs ORDER BY timestamp DESC")
    fun observeAllSessions(): Flow<List<WorkoutSessionLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionLogEntity)

    @Query("SELECT * FROM home_max_rep_logs ORDER BY timestamp ASC")
    fun observeAllHomeMaxReps(): Flow<List<HomeMaxRepLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomeMaxRep(log: HomeMaxRepLogEntity)
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, dueDateEpochDay ASC, createdAt DESC")
    fun observeAllTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Int)
}

@Dao
interface MeasurementDao {
    @Query("SELECT * FROM body_measurements ORDER BY dateEpochDay ASC, timestamp ASC")
    fun observeAllMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Query("SELECT COUNT(*) FROM body_measurements")
    suspend fun countMeasurements(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurement(measurement: BodyMeasurementEntity)
}
