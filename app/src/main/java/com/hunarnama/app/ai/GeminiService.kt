package com.hunarnama.app.ai

import android.util.Base64
import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.hunarnama.app.BuildConfig
import com.hunarnama.app.data.*
import java.io.File

private const val TAG = "GeminiService"
private const val MODEL = "gemini-1.5-flash"

class GeminiService {

    private val gson = Gson()

    // Text-only model — for analysis and agent decisions
    private val textModel = GenerativeModel(
        modelName = MODEL,
        apiKey = BuildConfig.GEMINI_API_KEY,
        generationConfig = generationConfig {
            temperature = 0.2f        // Low = consistent, deterministic outputs
            maxOutputTokens = 2048
        }
    )

    // Multimodal model — for voice (audio) input
    private val multimodalModel = GenerativeModel(
        modelName = MODEL,
        apiKey = BuildConfig.GEMINI_API_KEY,
        generationConfig = generationConfig {
            temperature = 0.1f        // Very low for extraction — we want facts not creativity
            maxOutputTokens = 1024
        }
    )

    // ── Mohalla analysis ──────────────────────────────────────────────────────

    suspend fun analyzeMohalla(
        workers: List<Worker>,
        demands: List<DemandRequest>
    ): MohallAnalysisResult? {
        return try {
            val prompt = Prompts.mohallAnalysis(workers, demands)
            val response = textModel.generateContent(prompt)
            val text = response.text?.cleanJson() ?: return null
            Log.d(TAG, "Mohalla analysis: $text")
            gson.fromJson(text, MohallAnalysisResult::class.java)
        } catch (e: Exception) {
            Log.e(TAG, "analyzeMohalla failed", e)
            null
        }
    }

    // ── Voice registration ────────────────────────────────────────────────────

    suspend fun extractFromVoice(audioFile: File): VoiceExtractionResult? {
        return try {
            val audioBytes = audioFile.readBytes()
            val base64Audio = Base64.encodeToString(audioBytes, Base64.NO_WRAP)

            val response = multimodalModel.generateContent(
                content {
                    // Audio part — Gemini handles Urdu natively
                    blob(mimeType = "audio/mp4", blob = audioBytes)
                    // Instruction part
                    text(Prompts.VOICE_REGISTRATION)
                }
            )

            val text = response.text?.cleanJson() ?: return null
            Log.d(TAG, "Voice extraction: $text")
            gson.fromJson(text, VoiceExtractionResult::class.java)
        } catch (e: Exception) {
            Log.e(TAG, "extractFromVoice failed", e)
            null
        }
    }

    // ── Voice demand request ──────────────────────────────────────────────────

    suspend fun extractDemandFromVoice(audioFile: File): DemandExtractionResult? {
        return try {
            val audioBytes = audioFile.readBytes()
            val response = multimodalModel.generateContent(
                content {
                    blob(mimeType = "audio/mp4", blob = audioBytes)
                    text(Prompts.VOICE_DEMAND)
                }
            )
            val text = response.text?.cleanJson() ?: return null
            gson.fromJson(text, DemandExtractionResult::class.java)
        } catch (e: Exception) {
            Log.e(TAG, "extractDemandFromVoice failed", e)
            null
        }
    }

    // ── Wakeel agent decision ─────────────────────────────────────────────────

    suspend fun runWakeelAgent(
        trigger: String,
        workers: List<Worker>,
        demands: List<DemandRequest>
    ): AgentDecision? {
        return try {
            val stateJson = buildStateJson(workers, demands)
            val prompt = Prompts.wakeelAgentPrompt(trigger, stateJson)
            val response = textModel.generateContent(prompt)
            val text = response.text?.cleanJson() ?: return null
            Log.d(TAG, "Agent decision: $text")
            gson.fromJson(text, AgentDecision::class.java)
        } catch (e: Exception) {
            Log.e(TAG, "runWakeelAgent failed", e)
            null
        }
    }

    // ── Livelihood opportunity message ────────────────────────────────────────

    suspend fun generateLivelihoodMessage(
        skillName: String,
        demandCount: Int,
        opportunityValue: String,
        recipientName: String
    ): String? {
        return try {
            val prompt = Prompts.liveliHoodOpportunity(
                skillName, demandCount, opportunityValue, recipientName
            )
            val response = textModel.generateContent(prompt)
            response.text?.trim()
        } catch (e: Exception) {
            Log.e(TAG, "generateLivelihoodMessage failed", e)
            null
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun buildStateJson(workers: List<Worker>, demands: List<DemandRequest>): String {
        val workersList = workers.map {
            mapOf(
                "id" to it.id,
                "name" to it.name,
                "skill" to it.skill.displayName,
                "rate" to it.rateAmount,
                "experience_years" to it.experienceYears,
                "jobs_this_week" to it.jobsThisWeek,
                "street" to it.streetNumber,
                "availability" to it.availability.label
            )
        }
        val demandsList = demands.filter { !it.isResolved }.map {
            mapOf(
                "id" to it.id,
                "skill" to it.skill.displayName,
                "urgency" to it.urgency.label,
                "street" to it.requesterStreet,
                "days_waiting" to it.daysWaiting
            )
        }
        return gson.toJson(mapOf("workers" to workersList, "demands" to demandsList))
    }

    // Strip markdown code fences that Gemini sometimes adds despite instructions
    private fun String.cleanJson(): String =
        this.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
}

// ── Response data classes (Gson deserializes into these) ─────────────────────

data class MohallAnalysisResult(
    val skill_gaps: List<SkillGapResult> = emptyList(),
    val rate_gaps: List<RateGapResult> = emptyList(),
    val matches: List<MatchResultRaw> = emptyList()
)

data class SkillGapResult(
    val skill: String = "",
    val demand_count: Int = 0,
    val supply_count: Int = 0,
    val severity: String = "NONE",
    val avg_outsider_cost: String = "",
    val opportunity_value_weekly: String = "",
    val alert_message_urdu: String = "",
    val livelihood_alert: Boolean = false
)

data class RateGapResult(
    val worker_id: String = "",
    val worker_name: String = "",
    val skill: String = "",
    val current_rate: Int = 0,
    val market_rate_min: Int = 0,
    val market_rate_max: Int = 0,
    val jobs_this_week: Int = 0,
    val income_earned: Int = 0,
    val income_lost_min: Int = 0,
    val income_lost_max: Int = 0,
    val suggested_rate: Int = 0,
    val reason_english: String = "",
    val reason_urdu: String = "",
    val rate_suggestion_urdu: String = ""
)

data class MatchResultRaw(
    val worker_id: String = "",
    val worker_name: String = "",
    val demand_id: String = "",
    val requester_name: String = "",
    val compatibility_score: Int = 0,
    val reason_english: String = "",
    val suggested_rate: Int = 0,
    val intro_message_urdu: String = "",
    val agent_reason_urdu: String = ""
)

data class DemandExtractionResult(
    val requester_name: String? = null,
    val skill: String? = null,
    val urgency: String? = null,
    val street_number: Int? = null,
    val description: String? = null,
    val missing_fields: List<String> = emptyList(),
    val follow_up_question_urdu: String? = null
)

data class AgentDecision(
    val tool_name: String? = null,
    val confidence: Float = 0f,
    val parameters: Map<String, Any> = emptyMap(),
    val reason_english: String = "",
    val reason_urdu: String = ""
)
