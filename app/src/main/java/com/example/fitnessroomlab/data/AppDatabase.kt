package com.example.fitnessroomlab.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.fitnessroomlab.data.converter.DateConverter
import com.example.fitnessroomlab.data.dao.TrainerDao
import com.example.fitnessroomlab.data.dao.WorkoutDao
import com.example.fitnessroomlab.data.entity.Trainer
import com.example.fitnessroomlab.data.entity.Workout

@Database(
    entities = [Trainer::class, Workout::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(DateConverter::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun trainerDao(): TrainerDao
    abstract fun workoutDao(): WorkoutDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fitness.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}