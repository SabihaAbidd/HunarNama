package com.hunarnama.app.data

import java.util.UUID

// ── Skill categories ──────────────────────────────────────────────────────────

enum class SkillCategory(
    val displayName: String,
    val displayUrdu: String,
    val icon: String
) {
    ELECTRICIAN("Electrician", "بجلی کا کام", "⚡"),
    PLUMBER("Plumber", "نلکے کا کام", "🔧"),
    CARPENTER("Carpenter", "بڑھئی", "🪚"),
    SEAMSTRESS("Seamstress / Tailor", "درزی", "🧵"),
    PAINTER("Painter", "پینٹر", "🖌️"),
    TUTOR("Tutor", "اُستاد", "📚"),
    COOK("Cook", "باورچی", "🍳"),
    DRIVER("Driver", "ڈرائیور", "🚗"),
    AC_TECHNICIAN("AC Technician", "اے سی مکینک", "❄️"),
    MOBILE_REPAIR("Mobile Repair", "موبائل مرمت", "📱"),
    COMPUTER_REPAIR("Computer Repair", "کمپیوٹر مرمت", "💻"),
    GENERAL_LABOUR("General Labour", "عام مزدوری", "👷")
}

// ── Worker ────────────────────────────────────────────────────────────────────

data class Worker(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val nameUrdu: String = "",
    val skill: SkillCategory,
    val experienceYears: Int,
    val rateAmount: Int,           // what they currently charge
    val rateUnit: String,          // "per job", "per month", "per day"
    val availability: Availability,
    val streetNumber: Int,
    val jobsThisWeek: Int = 0,
    val earningsThisWeek: Int = 0,
    val capacityPerWeek: Int? = null,
    val isAvailable: Boolean = true,
    // Filled by Gemini analysis
    val marketRateMin: Int? = null,
    val marketRateMax: Int? = null,
    val incomeLostThisWeek: Int? = null,
    val suggestedRate: Int? = null,
    val rateGapSeverity: GapSeverity = GapSeverity.NONE
)

enum class Availability(val label: String, val labelUrdu: String) {
    MORNING("Mornings", "صبح"),
    AFTERNOON("Afternoons", "دوپہر"),
    BOTH("All day", "دن بھر")
}

// ── Demand request ────────────────────────────────────────────────────────────

data class DemandRequest(
    val id: String = UUID.randomUUID().toString(),
    val skill: SkillCategory,
    val requesterName: String,
    val requesterStreet: Int,
    val urgency: Urgency,
    val description: String = "",
    val daysWaiting: Int = 0,
    val isResolved: Boolean = false,
    val resolvedByWorkerId: String? = null
)

enum class Urgency(val label: String, val labelUrdu: String) {
    TODAY("Today", "آج"),
    THIS_WEEK("This week", "اس ہفتے"),
    FLEXIBLE("Flexible", "جب بھی ہو")
}

// ── Skill gap analysis ────────────────────────────────────────────────────────

data class SkillGap(
    val skill: SkillCategory,
    val demandThisWeek: Int,
    val supplyCount: Int,
    val severity: GapSeverity,
    val avgOutsiderCost: String,
    val mohallOpportunityValue: String,
    val livelihoodAlert: Boolean = false,
    val alertMessageUrdu: String = ""
)

enum class GapSeverity(val label: String, val color: String) {
    NONE("No gap", "green"),
    LOW("Low gap", "yellow"),
    MODERATE("Moderate", "orange"),
    HIGH("High gap", "red"),
    CRITICAL("Critical", "darkred")
}

// ── Agent action ──────────────────────────────────────────────────────────────

data class AgentAction(
    val id: String = UUID.randomUUID().toString(),
    val toolName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val reasonUrdu: String,
    val reasonEnglish: String,
    val targetWorkerName: String? = null,
    val targetRequesterName: String? = null,
    val suggestedRate: Int? = null,
    val incomeGapRupees: Int? = null,
    val introMessageUrdu: String? = null,
    val opportunityMessageUrdu: String? = null,
    val isRead: Boolean = false
)

// ── Voice extraction result ───────────────────────────────────────────────────

data class VoiceExtractionResult(
    val name: String? = null,
    val skill: String? = null,
    val experienceYears: Int? = null,
    val rate: Int? = null,
    val rateUnit: String? = null,
    val availability: String? = null,
    val streetNumber: Int? = null,
    val isUnderpriced: Boolean = false,
    val marketRateMin: Int? = null,
    val marketRateMax: Int? = null,
    val missingFields: List<String> = emptyList(),
    val followUpQuestionUrdu: String? = null
)

// ── Match result ──────────────────────────────────────────────────────────────

data class MatchResult(
    val worker: Worker,
    val demand: DemandRequest,
    val compatibilityScore: Int,         // 0–100
    val reasonEnglish: String,
    val suggestedRate: Int,
    val introMessageUrdu: String,
    val agentReasonUrdu: String
)

// ── Week context ──────────────────────────────────────────────────────────────

data class WeekContext(
    val date: String,
    val daysToEid: Int,
    val season: String,
    val events: List<String>,
    val daysToPayday: Int
)
