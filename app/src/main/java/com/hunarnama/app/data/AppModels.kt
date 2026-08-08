package com.hunarnama.app.data

import java.util.UUID

// ── Onboarding ────────────────────────────────────────────────────────────────

enum class AppLanguage(val label: String, val labelNative: String) {
    URDU("Urdu", "اردو"),
    ENGLISH("English", "English")
}

enum class RegistrationMethod { VOICE, TYPE }

data class OnboardingPermissions(
    val locationGranted: Boolean = false,
    val notificationsGranted: Boolean = false,
    val mediaGranted: Boolean = false,
    val contactsGranted: Boolean = false
)

// ── Payments / wallet ───────────────────────────────────────────────────────
// Real money movement is out of scope for this build (no payment gateway is
// integrated) — transactions are simulated and stored locally, matching the
// project's documented "actually working vs simulated" boundary.

enum class PaymentMethodType(val label: String, val subtitle: String) {
    CARD("Debit / Credit Card", "Visa, Mastercard, UnionPay"),
    EASYPAISA("Easypaisa", "Apne Easypaisa account se tez aur aasan payment karein."),
    JAZZCASH("JazzCash", "Apne JazzCash account se payment karein."),
    BANK_TRANSFER("Bank Transfer", "Apne bank account se direct transfer karein."),
    WALLET("HunarNama Wallet", "Apne wallet balance se payment karein.")
}

enum class TransactionType { ADD, EARNING, PAYMENT, WITHDRAWAL }
enum class TransactionStatus { COMPLETE, PENDING, FAILED }

data class WalletTransaction(
    val id: String = UUID.randomUUID().toString(),
    val type: TransactionType,
    val title: String,
    val subtitle: String,
    val amount: Int, // always positive; direction comes from `type`
    val status: TransactionStatus = TransactionStatus.COMPLETE,
    val timestamp: Long = System.currentTimeMillis()
)

// ── Marketplace ("Mauqay" = opportunities) ──────────────────────────────────

enum class OpportunityCategory(val label: String) {
    SERVICES("Services"),
    DUKAAN("Dukaan"),
    KAAM("Kaam"),
    OTHERS("Others")
}

enum class PaymentTerm(val label: String) {
    FIX_PAYMENT("Fix Payment"),
    DAILY_PAYMENT("Daily Payment"),
    WEEKLY_PAYMENT("Weekly Payment")
}

data class Opportunity(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: OpportunityCategory,
    val skill: SkillCategory,
    val location: String,
    val price: Int,
    val paymentTerm: PaymentTerm,
    val description: String = "",
    val tags: List<String> = emptyList(),
    val estimatedTime: String = "",
    val postedByName: String,
    val postedByLocation: String = "",
    val postedByRating: Double = 0.0,
    val postedByCompletedJobs: Int = 0,
    val postedAt: Long = System.currentTimeMillis(),
    val viewCount: Int = 0,
    val isFeatured: Boolean = false,
    val isNew: Boolean = false
)

// ── Messages ────────────────────────────────────────────────────────────────

enum class ConversationCategory { SYSTEM, MAUQAY, PAYMENTS, SUPPORT, PERSON, COMMUNITY, PROMOTION }

data class Conversation(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val subtitle: String,
    val category: ConversationCategory,
    val timestamp: Long = System.currentTimeMillis(),
    val unreadCount: Int = 0,
    val isVerifiedOfficial: Boolean = false
)

enum class MessageDeliveryStatus { SENT, DELIVERED, READ }

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val conversationId: String,
    val text: String,
    val isFromUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val status: MessageDeliveryStatus = MessageDeliveryStatus.SENT
)

// ── User profile ─────────────────────────────────────────────────────────────

data class UserProfile(
    val fullName: String = "",
    val cnic: String = "",
    val phone: String = "",
    val email: String = "",
    val dateOfBirth: String = "",
    val gender: String = "",
    val houseStreet: String = "",
    val areaBlock: String = "",
    val city: String = "",
    val province: String = "",
    val postalCode: String = "",
    val skills: List<String> = emptyList(),
    val aboutMe: String = "",
    val avatarUri: String? = null,
    val rating: Double = 0.0,
    val completedJobs: Int = 0,
    val mauqayPosted: Int = 0,
    val isVerified: Boolean = false,
    val language: AppLanguage = AppLanguage.URDU
) {
    val isComplete: Boolean get() = fullName.isNotBlank() && phone.isNotBlank()
}
