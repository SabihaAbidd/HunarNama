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
    private val localStore = LocalStore(application)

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

    // ── Onboarding ────────────────────────────────────────────────────────────

    private val _onboardingComplete = MutableStateFlow(localStore.onboardingComplete)
    val onboardingComplete: StateFlow<Boolean> = _onboardingComplete

    private val _selectedLanguage = MutableStateFlow(localStore.selectedLanguage)
    val selectedLanguage: StateFlow<AppLanguage> = _selectedLanguage

    private val _registrationMethod = MutableStateFlow(localStore.registrationMethod)
    val registrationMethod: StateFlow<RegistrationMethod?> = _registrationMethod

    private val _onboardingPermissions = MutableStateFlow(localStore.onboardingPermissions)
    val onboardingPermissions: StateFlow<OnboardingPermissions> = _onboardingPermissions

    private val _selectedPaymentMethod = MutableStateFlow(localStore.selectedPaymentMethod)
    val selectedPaymentMethod: StateFlow<PaymentMethodType> = _selectedPaymentMethod

    fun setLanguage(language: AppLanguage) {
        _selectedLanguage.value = language
        localStore.selectedLanguage = language
    }

    fun setRegistrationMethod(method: RegistrationMethod) {
        _registrationMethod.value = method
        localStore.registrationMethod = method
    }

    fun updatePermissions(update: (OnboardingPermissions) -> OnboardingPermissions) {
        val updated = update(_onboardingPermissions.value)
        _onboardingPermissions.value = updated
        localStore.onboardingPermissions = updated
    }

    fun setPaymentMethod(method: PaymentMethodType) {
        _selectedPaymentMethod.value = method
        localStore.selectedPaymentMethod = method
    }

    fun completeOnboarding() {
        _onboardingComplete.value = true
        localStore.onboardingComplete = true
    }

    // ── Profile ───────────────────────────────────────────────────────────────

    private val _userProfile = MutableStateFlow(
        localStore.userProfile.takeIf { it.isComplete } ?: MarketplaceSeed.defaultProfile
    )
    val userProfile: StateFlow<UserProfile> = _userProfile

    fun updateProfile(profile: UserProfile) {
        _userProfile.value = profile
        localStore.userProfile = profile
    }

    // ── Wallet ────────────────────────────────────────────────────────────────

    private val _walletTransactions = MutableStateFlow(
        localStore.loadTransactions().ifEmpty { MarketplaceSeed.walletTransactions }
    )
    val walletTransactions: StateFlow<List<WalletTransaction>> = _walletTransactions

    val walletBalance: Int
        get() = _walletTransactions.value
            .filter { it.status == TransactionStatus.COMPLETE }
            .sumOf { tx ->
                when (tx.type) {
                    TransactionType.ADD, TransactionType.EARNING -> tx.amount
                    TransactionType.PAYMENT, TransactionType.WITHDRAWAL -> -tx.amount
                }
            }

    fun addTransaction(transaction: WalletTransaction) {
        val updated = listOf(transaction) + _walletTransactions.value
        _walletTransactions.value = updated
        localStore.saveTransactions(updated)
    }

    // ── Marketplace ("Mauqay") ───────────────────────────────────────────────

    private val _opportunities = MutableStateFlow(
        localStore.loadOpportunities().ifEmpty { MarketplaceSeed.opportunities }
    )
    val opportunities: StateFlow<List<Opportunity>> = _opportunities

    fun getOpportunityById(id: String): Opportunity? = _opportunities.value.find { it.id == id }

    fun addOpportunity(opportunity: Opportunity) {
        val updated = listOf(opportunity) + _opportunities.value
        _opportunities.value = updated
        localStore.saveOpportunities(updated)
    }

    // ── Messages ──────────────────────────────────────────────────────────────

    private val _conversations = MutableStateFlow(
        localStore.loadConversations().ifEmpty { MarketplaceSeed.conversations }
    )
    val conversations: StateFlow<List<Conversation>> = _conversations

    private val _messages = MutableStateFlow(
        localStore.loadMessages().ifEmpty {
            _conversations.value.firstOrNull { it.category == ConversationCategory.SYSTEM }
                ?.let { MarketplaceSeed.messagesFor(it.id) }
                ?: emptyList()
        }
    )
    val messages: StateFlow<List<ChatMessage>> = _messages

    fun messagesFor(conversationId: String): List<ChatMessage> =
        _messages.value.filter { it.conversationId == conversationId }

    fun getConversationById(id: String): Conversation? = _conversations.value.find { it.id == id }

    fun sendMessage(conversationId: String, text: String) {
        if (text.isBlank()) return
        val userMessage = ChatMessage(conversationId = conversationId, text = text, isFromUser = true)
        val updated = _messages.value + userMessage
        _messages.value = updated
        localStore.saveMessages(updated)

        val updatedConversations = _conversations.value.map {
            if (it.id == conversationId) it.copy(subtitle = text, timestamp = System.currentTimeMillis())
            else it
        }
        _conversations.value = updatedConversations
        localStore.saveConversations(updatedConversations)
    }

    fun markConversationRead(conversationId: String) {
        val updated = _conversations.value.map {
            if (it.id == conversationId) it.copy(unreadCount = 0) else it
        }
        _conversations.value = updated
        localStore.saveConversations(updated)
    }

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
