package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        GymDayPlanEntity::class,
        GymExerciseEntity::class,
        ExerciseSetLogEntity::class,
        WorkoutSessionLogEntity::class,
        HomeMaxRepLogEntity::class,
        TaskEntity::class,
        BodyMeasurementEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RotinaDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun gymPlanDao(): GymPlanDao
    abstract fun workoutLogDao(): WorkoutLogDao
    abstract fun taskDao(): TaskDao
    abstract fun measurementDao(): MeasurementDao

    companion object {
        @Volatile
        private var INSTANCE: RotinaDatabase? = null

        fun getInstance(context: Context): RotinaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RotinaDatabase::class.java,
                    "rotina_plus.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
