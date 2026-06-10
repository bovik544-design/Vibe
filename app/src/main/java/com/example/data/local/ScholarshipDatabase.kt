package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ChatMessage
import com.example.data.model.Scholarship
import com.example.data.model.StudentProfile

@Database(
    entities = [Scholarship::class, StudentProfile::class, ChatMessage::class],
    version = 1,
    exportSchema = false
)
abstract class ScholarshipDatabase : RoomDatabase() {

    abstract fun scholarshipDao(): ScholarshipDao

    companion object {
        @Volatile
        private var INSTANCE: ScholarshipDatabase? = null

        fun getDatabase(context: Context): ScholarshipDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ScholarshipDatabase::class.java,
                    "scholarship_navigator_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
