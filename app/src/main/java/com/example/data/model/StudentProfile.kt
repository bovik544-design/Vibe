package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "student_profile")
data class StudentProfile(
    @PrimaryKey val id: Int = 1, // Singleton
    val name: String = "Guest Student",
    val age: Int = 20,
    val gpa: Double = 3.5, // out of 4.0
    val country: String = "Ethiopia",
    val fieldOfInterest: String = "Engineering",
    val financialNeed: Boolean = true,
    val amharicEnabled: Boolean = false
)
