package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scholarships")
data class Scholarship(
    @PrimaryKey val id: String,
    val name: String,
    val country: String,
    val studyLevel: String, // "High School", "Undergraduate", "Masters", "PhD"
    val fieldOfStudy: String,
    val fundingType: String, // "Full Funding", "Partial Funding"
    val deadline: String, // YYYY-MM-DD
    val benefits: String,
    val requirements: String,
    val eligibility: String,
    val applicationLink: String,
    val isSaved: Boolean = false,
    val applicationStatus: String? = null, // "Applied", "Saved", "In Progress", "Rejected", "Accepted"
    val applicationDate: Long? = null,
    val popularity: Int = 0, // popularity index (0-100)
    val matchScore: Int = 0 // dynamically filled using user profile comparison
)
