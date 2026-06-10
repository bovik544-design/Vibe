package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiService
import com.example.data.local.ScholarshipDatabase
import com.example.data.model.ChatMessage
import com.example.data.model.Scholarship
import com.example.data.model.StudentProfile
import com.example.data.repository.ScholarshipRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppScreen {
    DASHBOARD,
    MATCHING,
    TRACKER,
    AI_ASSISTANT,
    PROFILE
}

// Simple representation of an App Alert Notification
data class AppNotification(
    val id: String,
    val title: String,
    val titleAm: String, // Amharic translation
    val description: String,
    val descriptionAm: String, // Amharic translation
    val type: NotificationType, // INFO, WARNING, URGENT
    val timestamp: Long = System.currentTimeMillis()
)

enum class NotificationType {
    INFO,
    WARNING,
    URGENT
}

class ScholarshipViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ScholarshipRepository
    
    // UI states
    var currentScreen by mutableStateOf(AppScreen.DASHBOARD)
        private set

    // Search and Filters state
    private val _searchQuery = MutableStateFlow("")
    var searchQuery: String
        get() = _searchQuery.value
        set(value) { _searchQuery.value = value }

    private val _filterCountry = MutableStateFlow("All")
    var filterCountry: String
        get() = _filterCountry.value
        set(value) { _filterCountry.value = value }

    private val _filterStudyLevel = MutableStateFlow("All")
    var filterStudyLevel: String
        get() = _filterStudyLevel.value
        set(value) { _filterStudyLevel.value = value }

    private val _filterFundingType = MutableStateFlow("All")
    var filterFundingType: String
        get() = _filterFundingType.value
        set(value) { _filterFundingType.value = value }

    private val _sortBy = MutableStateFlow("Match Score")
    var sortBy: String
        get() = _sortBy.value
        set(value) { _sortBy.value = value }

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    // Dynamic notification/alerts checklist
    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    // Preloaded prompt helper for chat transitions
    var chatPreloadPrompt by mutableStateOf<String?>(null)

    init {
        val database = ScholarshipDatabase.getDatabase(application)
        repository = ScholarshipRepository(database.scholarshipDao())
        
        viewModelScope.launch {
            repository.preloadDataIfEmpty()
            generateDynamicAlerts()
        }
    }

    // Expose DB flows
    val studentProfile: StateFlow<StudentProfile> = repository.studentProfile
        .map { it ?: StudentProfile() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudentProfile())

    val allScholarships: StateFlow<List<Scholarship>> = repository.allScholarships
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trackedScholarships: StateFlow<List<Scholarship>> = repository.trackedScholarships
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessage>> = repository.allChatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered/Sorted Flow of Scholarships
    val filteredScholarships: StateFlow<List<Scholarship>> = combine(
        repository.allScholarships,
        _searchQuery,
        _filterCountry,
        _filterStudyLevel,
        _filterFundingType,
        _sortBy
    ) { flows ->
        val list = flows[0] as List<Scholarship>
        val query = flows[1] as String
        val country = flows[2] as String
        val level = flows[3] as String
        val funding = flows[4] as String
        val sort = flows[5] as String
        
        var result = list

        // Text search Filter
        if (query.isNotEmpty()) {
            val q = query.lowercase().trim()
            result = result.filter { 
                it.name.lowercase().contains(q) || 
                it.country.lowercase().contains(q) || 
                it.fieldOfStudy.lowercase().contains(q) ||
                it.eligibility.lowercase().contains(q)
            }
        }

        // Country Filter
        if (country != "All") {
            result = result.filter { 
                it.country.equals(country, ignoreCase = true) || 
                (country == "Europe" && (it.country.equals("Europe", ignoreCase = true) || it.country.equals("Sweden", ignoreCase = true) || it.country.equals("Germany", ignoreCase = true) || it.country.equals("France", ignoreCase = true) || it.country.equals("Italy", ignoreCase = true) || it.country.equals("Belgium", ignoreCase = true) || it.country.equals("Hungary", ignoreCase = true) || it.country.equals("Netherlands", ignoreCase = true) || it.country.equals("Finland", ignoreCase = true))) ||
                (country == "Global" && (it.country.equals("Global", ignoreCase = true) || it.country.equals("Europe", ignoreCase = true)))
            }
        }

        // Study Level Filter
        if (level != "All") {
            result = result.filter { it.studyLevel.equals(level, ignoreCase = true) }
        }

        // Funding Type Filter
        if (funding != "All") {
            result = result.filter { it.fundingType.equals(funding, ignoreCase = true) }
        }

        // Sorting
        result = when (sort) {
            "Match Score" -> result.sortedByDescending { it.matchScore }
            "Deadline" -> result.sortedBy { it.deadline }
            "Popularity" -> result.sortedByDescending { it.popularity }
            else -> result
        }

        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Navigation trigger
    fun navigateTo(screen: AppScreen) {
        currentScreen = screen
        // If transitioning to assistant and we have a preloaded prompt, send it automatically if the history is empty
        if (screen == AppScreen.AI_ASSISTANT && chatPreloadPrompt != null) {
            val prompt = chatPreloadPrompt!!
            chatPreloadPrompt = null // Clear preload
            viewModelScope.launch {
                sendChatMessage(prompt)
            }
        }
    }

    // Toggle save / bookmark
    fun toggleSavedScholarship(scholarship: Scholarship) {
        viewModelScope.launch {
            repository.toggleSavedStatus(scholarship.id, !scholarship.isSaved)
            generateDynamicAlerts() // refresh alerts
        }
    }

    // Update Application Tracker Stage
    fun updateApplicationStatus(id: String, status: String?) {
        viewModelScope.launch {
            repository.updateApplicationStatus(id, status)
            generateDynamicAlerts() // refresh alerts
        }
    }

    // Update Profile permanently
    fun updateProfile(profile: StudentProfile) {
        viewModelScope.launch {
            repository.updateProfile(profile)
            generateDynamicAlerts() // refresh alerts
        }
    }

    // Reset Chat messages
    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearChatHistory()
            repository.saveChatMessage(
                ChatMessage(sender = "ai", message = "Hello! I am your Scholarship Navigator Guide. How can I assist you with your academic goals today? Let me know if you need guidelines on motivation letters, low GPAs, or studying abroad!")
            )
        }
    }

    // Send chat system message
    fun sendChatMessage(userText: String) {
        if (userText.trim().isEmpty()) return
        
        viewModelScope.launch {
            // Save user message
            val userMsg = ChatMessage(sender = "user", message = userText)
            repository.saveChatMessage(userMsg)
            
            _isChatLoading.value = true
            
            // Build Context Prompt including Student Profile parameter to make the response extremely accurate!
            val profile = studentProfile.value
            val contextPrompt = "You are an expert scholarship guidance counselor app called 'Scholarship Navigator AI'. \n" +
                    "Context of the asking student: \n" +
                    "- Name: ${profile.name}\n" +
                    "- Age: ${profile.age}\n" +
                    "- GPA: ${profile.gpa}/4.0\n" +
                    "- Country of Residence: ${profile.country}\n" +
                    "- Field of Interest: ${profile.fieldOfInterest}\n" +
                    "- Financial Need: ${if (profile.financialNeed) "Significant" else "Moderate"}\n" +
                    (if (profile.amharicEnabled) "- Preference: Provide advice bilingual with simple explanations or summaries in Amharic where relevant! (since student enabled Amharic)\n" else "") +
                    "\n" +
                    "User Question: \"$userText\"\n\n" +
                    "Please answer clearly, providing formatting, bullet points, using markdown styles. Be realistic, encouraging, and highly detailed."

            val aiResponse = GeminiService.generateScholarshipResponse(contextPrompt)
            
            val aiMsg = ChatMessage(sender = "ai", message = aiResponse)
            repository.saveChatMessage(aiMsg)
            _isChatLoading.value = false
        }
    }

    // Helper to request more info on a specific scholarship and auto-nav to chat counselor
    fun requestScholarshipAIAssistance(scholarshipName: String) {
        val templatePrompt = "Can you give me detailed advice, requirements, and strategy to apply for: $scholarshipName?"
        chatPreloadPrompt = templatePrompt
        navigateTo(AppScreen.AI_ASSISTANT)
    }

    // Dynamic Alert Generator based on DB Scanning
    private suspend fun generateDynamicAlerts() {
        val list = repository.getProfileDirect() // sync check
        val profile = studentProfile.value
        val scholarships = repository.allScholarships.first()
        
        val alerts = mutableListOf<AppNotification>()
        
        // 1. Check GPA Alert
        if (profile.gpa < 3.0) {
            alerts.add(
                AppNotification(
                    id = "gpa_alert",
                    title = "GPA Advice & Guide Active",
                    titleAm = "የ GPA ጥቆማና መመሪያ ንቁ ነው",
                    description = "We noticed your GPA is ${profile.gpa}. Don't worry! Open the AI Chat Companion to get low-GPA scholarship matching programs.",
                    descriptionAm = "የእርስዎ GPA ${profile.gpa} መሆኑን አስተውለናል። አይጨነቁ! ዝቅተኛ GPA ላላቸው የሚስማሙ የነፃ ትምህርት እድሎችን ለማግኘት AI ረዳቱን ያማክሩ።",
                    type = NotificationType.WARNING
                )
            )
        } else {
            alerts.add(
                AppNotification(
                    id = "gpa_success",
                    title = "Academic Fit: Normal-to-High",
                    titleAm = "አካዳሚያዊ ብቃት፡ መካከለኛ ወደ ከፍተኛ",
                    description = "Awesome! Your GPA of ${profile.gpa} meets the requirements of 90%+ premium scholarship programs.",
                    descriptionAm = "ድንቅ ነው! የእርስዎ GPA ${profile.gpa} ከ90% በላይ ዋና ዋና የትምህርት ዕድሎች መስፈርቶችን ያሟላል።",
                    type = NotificationType.INFO
                )
            )
        }

        // 2. Urgent Deadlines Tracker (MEXT, Turkiye Burslari, DAAD, Government of Ireland postgraduate, etc. expiring soon or within June 2026)
        val urgentScholarships = scholarships.filter {
            it.deadline.contains("2026-06") || it.deadline.contains("2026-07")
        }
        if (urgentScholarships.isNotEmpty()) {
            val names = urgentScholarships.take(2).joinToString(", ") { it.name }
            alerts.add(
                AppNotification(
                    id = "upcoming_deadline",
                    title = "🔥 Urgent Deadlines!",
                    titleAm = "🔥 አስቸኳይ የጊዜ ገደቦች!",
                    description = "Deadlines closing soon for: $names. Check details and start applying before it's too late!",
                    descriptionAm = "የነፃ ትምህርት ዕድል ማመልከቻ ጊዜዎች ሊያበቁ ነው፡- $names። በጣም ሳይረፍድ ዝርዝሩን ይመልከቱ!",
                    type = NotificationType.URGENT
                )
            )
        }

        // 3. User saved tracking alert
        val savedSchols = scholarships.filter { it.isSaved && it.applicationStatus == "Saved" }
        if (savedSchols.isNotEmpty()) {
            alerts.add(
                AppNotification(
                    id = "saved_tracker",
                    title = "Application Stage Reminders",
                    titleAm = "የማመልከቻ ደረጃ ማሳሰቢያ",
                    description = "You have ${savedSchols.size} scholarships saved. Move them from 'Saved' to 'In Progress' when you begin your letter of intent.",
                    descriptionAm = "ያቀመጧቸው ${savedSchols.size} እድሎች አሉ። የዓላማ መግለጫ ደብዳቤዎን ሲጀምሩ ሁኔታቸውን ወደ 'በሂደት ላይ' ይለውጡ።",
                    type = NotificationType.INFO
                )
            )
        }

        // 4. Default Greeting / New additions
        alerts.add(
            AppNotification(
                id = "welcome_alert",
                title = "Database Sync Successful",
                titleAm = "የመረጃ ቋት በተሳካ ሁኔታ ተመሳስሏል",
                description = "Successfully cached 52 worldwide elite scholarships offline.",
                descriptionAm = "52 በዓለም አቀፍ ደረጃ ታዋቂ የሆኑ የነፃ ትምህርት ዕድሎች ከመስመር ውጭ በተሳካ ሁኔታ ተቀምጠዋል።",
                type = NotificationType.INFO
            )
        )

        _notifications.value = alerts
    }
}
