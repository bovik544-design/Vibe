package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    
    // Using recommended gemini-3.5-flash for basic text tasks
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val mediaTypeJson = "application/json; charset=utf-8".toMediaType()

    suspend fun generateScholarshipResponse(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API Key is missing or placeholder! Using rule-based local expert system.")
            return@withContext getRuleBasedFallback(prompt)
        }

        try {
            // Build the JSON payload using standard org.json.JSONObject
            val part = JSONObject().put("text", prompt)
            val partsArray = org.json.JSONArray().put(part)
            val content = JSONObject().put("parts", partsArray)
            val contentsArray = org.json.JSONArray().put(content)
            val requestBodyJson = JSONObject().put("contents", contentsArray)

            val requestBody = requestBodyJson.toString().toRequestBody(mediaTypeJson)
            val request = Request.Builder()
                .url("$ENDPOINT?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string() ?: ""
                    Log.e(TAG, "Unsuccessful API Response: Code ${response.code}, Body: $errorBody")
                    return@withContext "I'm sorry, I encountered an issue contacting the AI server (${response.code}). Here is some helpful local advice:\n\n${getRuleBasedFallback(prompt)}"
                }

                val responseBodyStr = response.body?.string()
                if (responseBodyStr.isNullOrEmpty()) {
                    return@withContext "Received an empty response from the scholarship adviser AI."
                }

                val responseJson = JSONObject(responseBodyStr)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val candidateContent = firstCandidate.optJSONObject("content")
                    val parts = candidateContent?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        val text = parts.getJSONObject(0).optString("text")
                        if (text.isNotEmpty()) {
                            return@withContext text
                        }
                    }
                }
                return@withContext "The AI counselor did not return any readable advice. Please refine your query."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Gemini API exception", e)
            return@withContext "I encountered a connection error. Please verify your internet connection. In the meantime, here is some advisory guidance:\n\n${getRuleBasedFallback(prompt)}"
        }
    }

    private fun getRuleBasedFallback(query: String): String {
        val lowercaseQuery = query.lowercase()
        return when {
            lowercaseQuery.contains("gpa") && (lowercaseQuery.contains("low") || lowercaseQuery.contains("poor")) -> {
                "🎓 **Applying with a Low GPA (Under 3.0):**\n\n" +
                "1. **Highlight Work & Leadership Experience:** Scholarships like *Chevening* and *Sweden Institute (SISGP)* place heavy emphasis on professional leadership and community service rather than pure academic scores.\n" +
                "2. **Draft a Compelling Statement of Purpose:** Address your academic setbacks honestly. Focus on what you learned, how you've matured, and your technical readiness.\n" +
                "3. **Target Partial or Niche Funding:** Some regional and university specific scholarships look at portfolio creations or design tests (e.g., University of Bristol Think Big).\n" +
                "4. **Nail your Reference Letters:** Secure outstanding recommendations from professors or employers who can vouch for your raw talent and research capabilities!"
            }
            lowercaseQuery.contains("motivation") || lowercaseQuery.contains("letter") || lowercaseQuery.contains("sop") -> {
                "✏️ **How to Write a Winning Motivation Letter (SOP):**\n\n" +
                "1. **Hook the Reader:** Start with a specific personal anecdote or vision. Avoid generic openings like *'My name is... and I am applying for...'*.\n" +
                "2. **The 'Why Me' Section:** Map your academic and work milestones directly onto the curriculum goals of the target scholarship. Show you did your research.\n" +
                "3. **The 'Why Them' Section:** Clearly outline how studying at this international destination fits your long-term developmental blueprint to uplift your home nation.\n" +
                "4. **Keep it Concise:** Maintain a structured, professional format of **500 - 800 words (approx. 1 to 1.5 pages)**. Triple check for grammar errors."
            }
            lowercaseQuery.contains("ethiopia") || lowercaseQuery.contains("amharic") -> {
                "🌍 **Best Opportunities for Ethiopian Students:**\n\n" +
                "1. **MasterCard Foundation Scholars Program:** Outstanding fully funded opportunities at McGill, Toronto, & ASU for gifted young Africans showing high leadership commitment.\n" +
                "2. **African Union Commission Scholarships:** Hosted in Addis Ababa, offering fully paid tuition/stipend for continental integration master studies.\n" +
                "3. **Erasmus Mundus Joint Masters:** Incredibly open to Ethiopian scholars. Covers multiple terms at 2-3 different European Union universities with full travel + living allowances.\n" +
                "4. **Addis Ababa University Graduate Fellowships & Local Stipends:** Excellent for research programs centered locally with full tuition waivers."
            }
            lowercaseQuery.contains("high school") -> {
                "🏫 **High School and Secondary Scholarships:**\n\n" +
                "1. **United World Colleges (UWC):** High-potential high schoolers aged 16-19 can apply for a fully covered, eye-opening 2-year International Baccalaureate program abroad.\n" +
                "2. **AFS Intercultural Programs:** Fantastic exchange opportunities focused on living with host families and cultural immersion."
            }
            else -> {
                "🌟 **Universal Scholarship Advice:**\n\n" +
                "- **Start Early:** Gather standard documents (academic transcripts, passports, TOEFL/IELTS, recommendation letters) 6-12 months before submission clocks.\n" +
                "- **Organize a Tracker Board:** Keep close tabs on deadlines. Even a 30-minute delay can lead to immediate disqualification.\n" +
                "- **Apply Broadly:** Do not put all eggs in one high-prestige basket like Fulbright. Balance with university-specific entrance scholarships."
            }
        }
    }
}
