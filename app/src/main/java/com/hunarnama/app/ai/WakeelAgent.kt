package com.hunarnama.app.ai

import android.util.Log
import com.hunarnama.app.data.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private const val TAG = "WakeelAgent"

/**
 * Mohalla Wakeel — the AI agent.
 *
 * Runs a decision loop every time new data arrives.
 * Selects one of four tools autonomously.
 * Logs every action with an Urdu explanation.
 * Never asks the user what to do — it decides and acts.
 */
class WakeelAgent(
    private val geminiService: GeminiService,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) {

    // Observable log of all agent actions — UI collects this
    private val _actionLog = MutableStateFlow<List<AgentAction>>(MockData.preloadedAgentActions)
    val actionLog: StateFlow<List<AgentAction>> = _actionLog

    private val _isThinking = MutableStateFlow(false)
    val isThinking: StateFlow<Boolean> = _isThinking

    // ── Trigger the agent ─────────────────────────────────────────────────────

    fun onNewWorkerRegistered(worker: Worker) {
        trigger("New worker registered: ${worker.name}, ${worker.skill.displayName}, Street ${worker.streetNumber}")
    }

    fun onNewDemandPosted(demand: DemandRequest) {
        trigger("New demand posted: ${demand.skill.displayName}, Street ${demand.requesterStreet}, urgency: ${demand.urgency.label}")
    }

    fun runFullAnalysis() {
        trigger("Manual full mohalla analysis requested")
    }

    private fun trigger(event: String) {
        scope.launch {
            _isThinking.value = true
            Log.d(TAG, "Trigger: $event")

            try {
                val decision = geminiService.runWakeelAgent(
                    trigger = event,
                    workers = MockData.workers,
                    demands = MockData.demands
                )

                if (decision != null && decision.tool_name != null && decision.tool_name != "null") {
                    val action = executeTool(decision)
                    if (action != null) {
                        addToLog(action)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Agent trigger failed", e)
            } finally {
                _isThinking.value = false
            }
        }
    }

    // ── Tool execution ────────────────────────────────────────────────────────

    private suspend fun executeTool(decision: AgentDecision): AgentAction? {
        return when (decision.tool_name) {
            "send_match_introduction" -> executeMatchIntroduction(decision)
            "send_rate_alert"         -> executeRateAlert(decision)
            "raise_gap_alert"         -> executeGapAlert(decision)
            "flag_seasonal_opportunity" -> executeSeasonalOpportunity(decision)
            else -> null
        }
    }

    private suspend fun executeMatchIntroduction(decision: AgentDecision): AgentAction {
        val workerId = decision.parameters["worker_id"]?.toString() ?: ""
        val worker = MockData.getWorkerById(workerId)
        val requesterName = decision.parameters["requester_name"]?.toString() ?: "resident"
        val suggestedRate = (decision.parameters["suggested_rate"] as? Double)?.toInt() ?: 0
        val introUrdu = decision.parameters["intro_message_urdu"]?.toString()
            ?: "السلام علیکم، ہم نے آپ کے لیے ایک ماہر کاریگر تلاش کر لیا ہے۔"

        Log.d(TAG, "Executing send_match_introduction for worker: ${worker?.name}")

        return AgentAction(
            toolName = "send_match_introduction",
            reasonUrdu = decision.reason_urdu,
            reasonEnglish = decision.reason_english,
            targetWorkerName = worker?.name,
            targetRequesterName = requesterName,
            suggestedRate = suggestedRate,
            introMessageUrdu = introUrdu
        )
    }

    private suspend fun executeRateAlert(decision: AgentDecision): AgentAction {
        val workerId = decision.parameters["worker_id"]?.toString() ?: ""
        val worker = MockData.getWorkerById(workerId)
        val suggestedRate = (decision.parameters["suggested_rate"] as? Double)?.toInt() ?: 0
        val incomeGap = (decision.parameters["income_gap_rupees"] as? Double)?.toInt() ?: 0

        Log.d(TAG, "Executing send_rate_alert for worker: ${worker?.name}, gap: Rs $incomeGap")

        return AgentAction(
            toolName = "send_rate_alert",
            reasonUrdu = decision.reason_urdu,
            reasonEnglish = decision.reason_english,
            targetWorkerName = worker?.name,
            suggestedRate = suggestedRate,
            incomeGapRupees = incomeGap
        )
    }

    private suspend fun executeGapAlert(decision: AgentDecision): AgentAction {
        val skill = decision.parameters["skill"]?.toString() ?: ""
        val demandCount = (decision.parameters["demand_count"] as? Double)?.toInt() ?: 0
        val alertUrdu = decision.parameters["alert_message_urdu"]?.toString() ?: ""

        Log.d(TAG, "Executing raise_gap_alert for skill: $skill, demand: $demandCount")

        // Generate livelihood messages for unemployed residents
        val opportunityMessages = MockData.unemployedResidents.map { resident ->
            val msg = geminiService.generateLivelihoodMessage(
                skillName = skill,
                demandCount = demandCount,
                opportunityValue = decision.parameters["opportunity_value"]?.toString() ?: "Rs 8,000–15,000/week",
                recipientName = resident["nameUrdu"] as? String ?: resident["name"] as? String ?: "bhai"
            )
            msg ?: alertUrdu
        }

        return AgentAction(
            toolName = "raise_gap_alert",
            reasonUrdu = decision.reason_urdu,
            reasonEnglish = decision.reason_english,
            opportunityMessageUrdu = opportunityMessages.firstOrNull() ?: alertUrdu
        )
    }

    private suspend fun executeSeasonalOpportunity(decision: AgentDecision): AgentAction {
        val workerId = decision.parameters["worker_id"]?.toString() ?: ""
        val worker = MockData.getWorkerById(workerId)
        val suggestedRate = (decision.parameters["suggested_rate_adjustment"] as? Double)?.toInt() ?: 0
        val messageUrdu = decision.parameters["message_urdu"]?.toString() ?: ""

        Log.d(TAG, "Executing flag_seasonal_opportunity for worker: ${worker?.name}")

        return AgentAction(
            toolName = "flag_seasonal_opportunity",
            reasonUrdu = decision.reason_urdu,
            reasonEnglish = decision.reason_english,
            targetWorkerName = worker?.name,
            suggestedRate = suggestedRate,
            introMessageUrdu = messageUrdu
        )
    }

    // ── Log management ────────────────────────────────────────────────────────

    private fun addToLog(action: AgentAction) {
        val current = _actionLog.value.toMutableList()
        current.add(0, action)  // newest first
        _actionLog.value = current
    }

    fun markActionRead(actionId: String) {
        val updated = _actionLog.value.map {
            if (it.id == actionId) it.copy(isRead = true) else it
        }
        _actionLog.value = updated
    }

    val unreadCount: Int get() = _actionLog.value.count { !it.isRead }
}
