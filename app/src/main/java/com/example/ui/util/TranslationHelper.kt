package com.example.ui.util

object TranslationHelper {

    fun t(en: String, am: String, amharicEnabled: Boolean): String {
        return if (amharicEnabled) am else en
    }

    // Static translations for general UI labels
    fun getSearchPlaceholder(amharicEnabled: Boolean): String = t("Search Scholarships...", "የነፃ ትምህርት ዕድሎችን ፈልግ...", amharicEnabled)
    fun getDashboardTitle(amharicEnabled: Boolean): String = t("Scholarships", "የነፃ ትምህርት ዕድሎች", amharicEnabled)
    fun getTrackerTitle(amharicEnabled: Boolean): String = t("Application Tracker", "የማመልከቻ ደረጃዎች", amharicEnabled)
    fun getMatchingTitle(amharicEnabled: Boolean): String = t("AI Smart Matching", "የ AI ብቃት ማዛመጃ", amharicEnabled)
    fun getAssistantTitle(amharicEnabled: Boolean): String = t("AI Study Counselor", "የ AI መማክርት ረዳት", amharicEnabled)
    fun getProfileTitle(amharicEnabled: Boolean): String = t("Student Profile", "የተማሪ መግለጫ", amharicEnabled)

    fun getDeadlineLabel(amharicEnabled: Boolean): String = t("DEADLINE", "የማብቂያ ቀን", amharicEnabled)
    fun getBenefitsLabel(amharicEnabled: Boolean): String = t("BENEFITS", "ጥቅማ ጥቅሞች", amharicEnabled)
    fun getEligibilityLabel(amharicEnabled: Boolean): String = t("ELIGIBILITY", "ሁኔታዎች/ብቃት", amharicEnabled)
    fun getRequirementsLabel(amharicEnabled: Boolean): String = t("REQUIREMENTS", "የሚያስፈልጉ መስፈርቶች", amharicEnabled)
}
