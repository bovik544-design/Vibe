package com.example.data.local

import androidx.room.*
import com.example.data.model.ChatMessage
import com.example.data.model.Scholarship
import com.example.data.model.StudentProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface ScholarshipDao {

    // --- Scholarships ---
    @Query("SELECT * FROM scholarships ORDER BY name ASC")
    fun getAllScholarships(): Flow<List<Scholarship>>

    @Query("SELECT * FROM scholarships WHERE id = :id LIMIT 1")
    suspend fun getScholarshipById(id: String): Scholarship?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertScholarships(scholarships: List<Scholarship>)

    @Update
    suspend fun updateScholarship(scholarship: Scholarship)

    @Query("UPDATE scholarships SET isSaved = :isSaved WHERE id = :id")
    suspend fun updateSavedStatus(id: String, isSaved: Boolean)

    @Query("UPDATE scholarships SET applicationStatus = :status, applicationDate = :date WHERE id = :id")
    suspend fun updateApplicationStatus(id: String, status: String?, date: Long?)

    @Query("SELECT * FROM scholarships WHERE isSaved = 1 OR applicationStatus IS NOT NULL")
    fun getTrackedScholarships(): Flow<List<Scholarship>>

    // --- Student Profile ---
    @Query("SELECT * FROM student_profile WHERE id = 1 LIMIT 1")
    fun getStudentProfileFlow(): Flow<StudentProfile?>

    @Query("SELECT * FROM student_profile WHERE id = 1 LIMIT 1")
    suspend fun getStudentProfileDirect(): StudentProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: StudentProfile)

    // --- Chat Messages ---
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllChatMessagesFlow(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessage)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatHistory()
}
