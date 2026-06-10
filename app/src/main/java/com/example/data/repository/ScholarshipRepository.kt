package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.local.ScholarshipDao
import com.example.data.mock.MockScholarships
import com.example.data.model.ChatMessage
import com.example.data.model.Scholarship
import com.example.data.model.StudentProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ScholarshipRepository(private val dao: ScholarshipDao) {

    // --- Student Profile ---
    val studentProfile: Flow<StudentProfile?> = dao.getStudentProfileFlow()
        .flowOn(Dispatchers.IO)

    suspend fun getProfileDirect(): StudentProfile {
        return withContext(Dispatchers.IO) {
            dao.getStudentProfileDirect() ?: StudentProfile().also {
                dao.insertOrUpdateProfile(it)
            }
        }
    }

    suspend fun updateProfile(profile: StudentProfile) {
        withContext(Dispatchers.IO) {
            dao.insertOrUpdateProfile(profile)
            // Re-trigger/update match scores after profile change!
            recalculateMatchScores(profile)
        }
    }

    // --- Scholarships with Live Match Calculations ---
    val allScholarships: Flow<List<Scholarship>> = dao.getAllScholarships()
        .flowOn(Dispatchers.IO)

    val trackedScholarships: Flow<List<Scholarship>> = dao.getTrackedScholarships()
        .flowOn(Dispatchers.IO)

    suspend fun preloadDataIfEmpty() {
        withContext(Dispatchers.IO) {
            val prof = dao.getStudentProfileDirect()
            if (prof == null) {
                // Initialize default profile
                dao.insertOrUpdateProfile(StudentProfile())
            }
            
            // Check if scholarships are empty
            val currentList = dao.getStudentProfileDirect() // raw check
            // We can just try to insert mock database entries
            val mocks = MockScholarships.getPreloadedScholarships()
            dao.insertScholarships(mocks)
            
            // Trigger recalculation on first load
            val currentProfile = getProfileDirect()
            recalculateMatchScores(currentProfile)
        }
    }

    suspend fun toggleSavedStatus(id: String, isSaved: Boolean) {
        withContext(Dispatchers.IO) {
            dao.updateSavedStatus(id, isSaved)
            // Sync with tracker status if saved
            val schol = dao.getScholarshipById(id)
            if (schol != null) {
                if (isSaved && schol.applicationStatus == null) {
                    dao.updateApplicationStatus(id, "Saved", System.currentTimeMillis())
                } else if (!isSaved && schol.applicationStatus == "Saved") {
                    dao.updateApplicationStatus(id, null, null)
                }
            }
        }
    }

    suspend fun updateApplicationStatus(id: String, status: String?) {
        withContext(Dispatchers.IO) {
            val date = if (status != null) System.currentTimeMillis() else null
            dao.updateApplicationStatus(id, status, date)
            // Make sure if status is NOT null, we save it as well
            if (status == "Saved" || status == "In Progress" || status == "Applied" || status == "Accepted" || status == "Rejected") {
                dao.updateSavedStatus(id, true)
            } else if (status == null) {
                dao.updateSavedStatus(id, false)
            }
        }
    }

    // --- Chat messages ---
    val allChatMessages: Flow<List<ChatMessage>> = dao.getAllChatMessagesFlow()
        .flowOn(Dispatchers.IO)

    suspend fun saveChatMessage(message: ChatMessage) {
        withContext(Dispatchers.IO) {
            dao.insertChatMessage(message)
        }
    }

    suspend fun clearChatHistory() {
        withContext(Dispatchers.IO) {
            dao.clearChatHistory()
        }
    }

    // --- AI Match Score Local Algorithm ---
    // Calculates percentage match based on Study level, Country, GPA/requirements, fieldOfInterest, financialNeed
    private suspend fun recalculateMatchScores(profile: StudentProfile) {
        val mocks = MockScholarships.getPreloadedScholarships()
        for (item in mocks) {
            val currentInDb = dao.getScholarshipById(item.id) ?: item
            
            var score = 50 // Base match score
            
            // 1. Study Level Match (30 pts)
            if (item.studyLevel.equals(profile.fieldOfInterest, ignoreCase = true) || 
                item.studyLevel.contains(profile.fieldOfInterest, ignoreCase = true)) {
                score += 20
            } else if (item.studyLevel.equals("All Fields", ignoreCase = true) || item.studyLevel.equals("Multidisciplinary", ignoreCase = true)) {
                score += 15
            } else {
                score += 10
            }

            // 2. Discipline / Area Match (25 pts)
            val fieldCleaned = item.fieldOfStudy.lowercase()
            val interestCleaned = profile.fieldOfInterest.lowercase()
            if (fieldCleaned.contains("all fields") || fieldCleaned.contains("multidisciplinary") || fieldCleaned.contains("liberal arts")) {
                score += 20
            } else if (fieldCleaned.contains(interestCleaned) || interestCleaned.contains(fieldCleaned)) {
                score += 25
            } else {
                score -= 10 // major mismatch
            }

            // 3. GPA & Academic Match (20 pts)
            // Deduct slightly for very high-requirement programs if student GPA is lower
            val reqsLower = item.requirements.lowercase()
            if (reqsLower.contains("gpa") || reqsLower.contains("academic record") || reqsLower.contains("stellar")) {
                if (profile.gpa >= 3.8) {
                    score += 20
                } else if (profile.gpa >= 3.5) {
                    score += 15
                } else if (profile.gpa >= 3.0) {
                    score += 10
                } else {
                    score += 2 // lower, but still eligible
                }
            } else {
                score += 15
            }

            // 4. Country eligibility weighting (15 pts)
            val countryLower = item.country.lowercase()
            val userCountryLower = profile.country.lowercase()
            if (countryLower.contains(userCountryLower) || item.eligibility.lowercase().contains(userCountryLower) || item.eligibility.lowercase().contains("all countries") || item.eligibility.lowercase().contains("international")) {
                score += 15
            } else if (countryLower.contains("global") || item.eligibility.lowercase().contains("developing")) {
                score += 12
            } else {
                score += 5
            }

            // 5. Financial Need / Benefits compatibility (10 pts)
            if (profile.financialNeed && item.fundingType.contains("Full", ignoreCase = true)) {
                score += 10
            } else if (!profile.financialNeed) {
                score += 8
            } else {
                score += 5
            }

            // Clamping score between 40 and 100 for visual sanity
            val finalScore = score.coerceIn(45, 99)
            
            // Save recalculated score back to database
            val updatedSchol = currentInDb.copy(matchScore = finalScore)
            dao.updateScholarship(updatedSchol)
        }
        Log.d("ScholarshipRepository", "Match scores successfully updated for profile: $profile")
    }
}
