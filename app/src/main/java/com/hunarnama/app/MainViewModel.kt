package com.hunarnama.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hunarnama.app.ai.GeminiService
import com.hunarnama.app.ai.MohallAnalysisResult
import com.hunarnama.app.ai.WakeelAgent
import com.hunarnama.app.ai.WakeelVoice
import com.hunarnama.app.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val geminiService = GeminiService()
    val wakeelAgent  = WakeelAgent(geminiService, viewModelScope)
    val wakeelVoice  = WakeelVoice(application)

    // ── Workers and demands (mutable, can add via voice) ─────────────────────

    private val _workers = MutableStateFlow(MockData.workers.toList())
    val workers: StateFlow<List<Worker>> = _workers

    private val _demands = MutableStateFlow(MockData.demands.toList())
    val demands: StateFlow<List<DemandRequest>> = _demands

    // ── Analysis result from Gemini ───────────────────────────────────────────

    private val _analysisResult = MutableStateFlow<MohallAnalysisResult?>(null)
    val analysisResult: StateFlow<MohallAnalysisResult?> = _analysisResult

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing

    // ── Latest match (shown on MatchScreen) ───────────────────────────────────

    private val _latestMatch = MutableStateFlow<MatchResultRaw?>(null)
    val latestMatch: StateFlow<MatchResultRaw?> = _latestMatch

    // ── UI state ──────────────────────────────────────────────────────────────

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage

    // ── Actions ───────────────────────────────────────────────────────────────

    fun runMohallAnalysis() {
        viewModelScope.launch {
            _isAnalyzing.value = true
            try {
                val result = geminiService.analyzeMohalla(
                    workers = _workers.value,
                    demands = _demands.value
                )
                _analysisResult.value = result

                // Surface first match to the match screen
                result?.matches?.firstOrNull()?.let {
                    _latestMatch.value = it
                }

                // Speak the summary if results exist
                val gapCount = result?.skill_gaps?.size ?: 0
                val matchCount = result?.matches?.size ?: 0
                if (gapCount > 0 || matchCount > 0) {
                    wakeelVoice.speak(
                        "تجزیہ مکمل ہوا۔ $gapCount خلا ملے اور $matchCount رشتے ممکن ہیں۔"
                    )
                }

            } catch (e: Exception) {
                _snackbarMessage.value = "Analysis failed — check your API key"
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    fun addWorker(worker: Worker) {
        val updated = _workers.value.toMutableList().also { it.add(worker) }
        _workers.value = updated
        MockData.workers.add(worker)
        wakeelAgent.onNewWorkerRegistered(worker)

        // Speak confirmation
        wakeelVoice.speak("${worker.nameUrdu.ifEmpty { worker.name }}، آپ کا اندراج ہو گیا۔ شکریہ۔")
    }

    fun addDemand(demand: DemandRequest) {
        val updated = _demands.value.toMutableList().also { it.add(demand) }
        _demands.value = updated
        MockData.demands.add(demand)
        wakeelAgent.onNewDemandPosted(demand)
    }

    fun resolveDemand(demandId: String, workerId: String) {
        val updated = _demands.value.map {
            if (it.id == demandId) it.copy(isResolved = true, resolvedByWorkerId = workerId)
            else it
        }
        _demands.value = updated
    }

    fun clearSnackbar() { _snackbarMessage.value = null }

    override fun onCleared() {
        super.onCleared()
        wakeelVoice.cleanup()
    }
}

// Alias so screens don't need to import from ai package
typealias MatchResultRaw = com.hunarnama.app.ai.MatchResultRaw
