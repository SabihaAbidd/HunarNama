package com.hunarnama.app.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

private const val PREFS_NAME = "hunarnama_store"

/**
 * Local persistence for everything that must survive app restart:
 * onboarding progress, profile, wallet ledger, marketplace listings and chats.
 * Backed by SharedPreferences + Gson — no server exists for this build, so
 * "persistence" means the device keeps its own state, not that it's synced.
 */
class LocalStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    // ── Onboarding ──────────────────────────────────────────────────────────

    var onboardingComplete: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
        set(value) { prefs.edit().putBoolean(KEY_ONBOARDING_DONE, value).apply() }

    var selectedLanguage: AppLanguage
        get() = runCatching {
            AppLanguage.valueOf(prefs.getString(KEY_LANGUAGE, AppLanguage.URDU.name) ?: AppLanguage.URDU.name)
        }.getOrDefault(AppLanguage.URDU)
        set(value) { prefs.edit().putString(KEY_LANGUAGE, value.name).apply() }

    var registrationMethod: RegistrationMethod?
        get() = prefs.getString(KEY_REGISTRATION_METHOD, null)?.let {
            runCatching { RegistrationMethod.valueOf(it) }.getOrNull()
        }
        set(value) { prefs.edit().putString(KEY_REGISTRATION_METHOD, value?.name).apply() }

    var onboardingPermissions: OnboardingPermissions
        get() = readJson(KEY_PERMISSIONS, OnboardingPermissions::class.java) ?: OnboardingPermissions()
        set(value) { writeJson(KEY_PERMISSIONS, value) }

    var selectedPaymentMethod: PaymentMethodType
        get() = runCatching {
            PaymentMethodType.valueOf(prefs.getString(KEY_PAYMENT_METHOD, PaymentMethodType.CARD.name)!!)
        }.getOrDefault(PaymentMethodType.CARD)
        set(value) { prefs.edit().putString(KEY_PAYMENT_METHOD, value.name).apply() }

    // ── Profile ─────────────────────────────────────────────────────────────

    var userProfile: UserProfile
        get() = readJson(KEY_PROFILE, UserProfile::class.java) ?: UserProfile()
        set(value) { writeJson(KEY_PROFILE, value) }

    // ── Wallet ──────────────────────────────────────────────────────────────

    fun loadTransactions(): List<WalletTransaction> =
        readJsonList(KEY_TRANSACTIONS, object : TypeToken<List<WalletTransaction>>() {}.type)

    fun saveTransactions(list: List<WalletTransaction>) = writeJson(KEY_TRANSACTIONS, list)

    // ── Marketplace ─────────────────────────────────────────────────────────

    fun loadOpportunities(): List<Opportunity> =
        readJsonList(KEY_OPPORTUNITIES, object : TypeToken<List<Opportunity>>() {}.type)

    fun saveOpportunities(list: List<Opportunity>) = writeJson(KEY_OPPORTUNITIES, list)

    // ── Messages ────────────────────────────────────────────────────────────

    fun loadConversations(): List<Conversation> =
        readJsonList(KEY_CONVERSATIONS, object : TypeToken<List<Conversation>>() {}.type)

    fun saveConversations(list: List<Conversation>) = writeJson(KEY_CONVERSATIONS, list)

    fun loadMessages(): List<ChatMessage> =
        readJsonList(KEY_MESSAGES, object : TypeToken<List<ChatMessage>>() {}.type)

    fun saveMessages(list: List<ChatMessage>) = writeJson(KEY_MESSAGES, list)

    // ── Helpers ─────────────────────────────────────────────────────────────

    private fun <T> readJson(key: String, clazz: Class<T>): T? {
        val json = prefs.getString(key, null) ?: return null
        return runCatching { gson.fromJson(json, clazz) }.getOrNull()
    }

    private fun <T> readJsonList(key: String, type: java.lang.reflect.Type): List<T> {
        val json = prefs.getString(key, null) ?: return emptyList()
        return runCatching { gson.fromJson<List<T>>(json, type) }.getOrNull() ?: emptyList()
    }

    private fun writeJson(key: String, value: Any) {
        prefs.edit().putString(key, gson.toJson(value)).apply()
    }

    companion object {
        private const val KEY_ONBOARDING_DONE = "onboarding_complete"
        private const val KEY_LANGUAGE = "selected_language"
        private const val KEY_REGISTRATION_METHOD = "registration_method"
        private const val KEY_PERMISSIONS = "onboarding_permissions"
        private const val KEY_PAYMENT_METHOD = "selected_payment_method"
        private const val KEY_PROFILE = "user_profile"
        private const val KEY_TRANSACTIONS = "wallet_transactions"
        private const val KEY_OPPORTUNITIES = "opportunities"
        private const val KEY_CONVERSATIONS = "conversations"
        private const val KEY_MESSAGES = "chat_messages"
    }
}
