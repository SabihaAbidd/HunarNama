package com.hunarnama.app.data

/**
 * First-run seed content for the marketplace, wallet and messages.
 * Used only when [LocalStore] has nothing saved yet — every screen reads and
 * writes through LocalStore afterwards, so real user actions persist across
 * restarts instead of resetting to this seed every time.
 */
object MarketplaceSeed {

    val opportunities = listOf(
        Opportunity(
            title = "Plumbing Work",
            category = OpportunityCategory.SERVICES,
            skill = SkillCategory.PLUMBER,
            location = "Gulshan-e-Iqbal, Block 7",
            price = 2500,
            paymentTerm = PaymentTerm.FIX_PAYMENT,
            description = "Ghar mein bathroom ke pipe leak ho rahe hain. Pipe fitting aur leakage repair ke liye experienced plumber chahiye. Jaldi se visit karke issue theek karein.",
            tags = listOf("Plumbing", "Pipe Fitting", "Leakage Repair", "Bathroom", "Home Service"),
            estimatedTime = "2-3 Hours",
            postedByName = "Ahmad Raza",
            postedByLocation = "Gulshan-e-Iqbal, Block 7",
            postedByRating = 4.8,
            postedByCompletedJobs = 22,
            viewCount = 128,
            isFeatured = true
        ),
        Opportunity(
            title = "Shop Helper",
            category = OpportunityCategory.DUKAAN,
            skill = SkillCategory.GENERAL_LABOUR,
            location = "Nazimabad, Karachi",
            price = 800,
            paymentTerm = PaymentTerm.DAILY_PAYMENT,
            description = "Dukaan par kaam ke liye helper ki zaroorat hai.",
            tags = listOf("Helper", "Part Time"),
            postedByName = "Store owner",
            postedByLocation = "Nazimabad, Karachi",
            isNew = true
        ),
        Opportunity(
            title = "AC Technician",
            category = OpportunityCategory.SERVICES,
            skill = SkillCategory.AC_TECHNICIAN,
            location = "Shahra-e-Faisal, Block 2",
            price = 3000,
            paymentTerm = PaymentTerm.WEEKLY_PAYMENT,
            description = "AC installation aur service ke liye technician chahiye.",
            tags = listOf("AC Repair", "Weekly"),
            postedByName = "Household",
            postedByLocation = "Shahra-e-Faisal, Block 2"
        ),
        Opportunity(
            title = "Painter",
            category = OpportunityCategory.KAAM,
            skill = SkillCategory.PAINTER,
            location = "Bahria Town, Karachi",
            price = 1800,
            paymentTerm = PaymentTerm.FIX_PAYMENT,
            description = "Ghar ki painting ke liye mali ki zaroorat hai.",
            tags = listOf("Painting", "3 Din"),
            postedByName = "Household",
            postedByLocation = "Bahria Town, Karachi"
        )
    )

    val conversations = listOf(
        Conversation(
            title = "System Notifications",
            subtitle = "Aapka plumbing ka mauqa approve kar diya gaya hai.",
            category = ConversationCategory.SYSTEM,
            unreadCount = 3,
            isVerifiedOfficial = true,
            timestamp = System.currentTimeMillis() - 3 * 60 * 60 * 1000
        ),
        Conversation(
            title = "Mauqay Alerts",
            subtitle = "Naya mauqa: Electrician ki zaroorat, Gulshan-e-Iqbal, Block 13",
            category = ConversationCategory.MAUQAY,
            unreadCount = 1,
            timestamp = System.currentTimeMillis() - 4 * 60 * 60 * 1000
        ),
        Conversation(
            title = "Wallet & Payments",
            subtitle = "Aapke wallet mein Rs. 1,000 add kiye gaye hain.",
            category = ConversationCategory.PAYMENTS,
            timestamp = System.currentTimeMillis() - 24 * 60 * 60 * 1000
        ),
        Conversation(
            title = "Support Team",
            subtitle = "Aapka support ticket #HN-4587 resolve kar diya gaya hai.",
            category = ConversationCategory.SUPPORT,
            unreadCount = 2,
            timestamp = System.currentTimeMillis() - 25 * 60 * 60 * 1000
        ),
        Conversation(
            title = "Ahmad Raza",
            subtitle = "Assalam o Alaikum, kya aap kal available hain?",
            category = ConversationCategory.PERSON,
            timestamp = System.currentTimeMillis() - 30 * 60 * 60 * 1000
        ),
        Conversation(
            title = "Community Updates",
            subtitle = "HunarNama community webinar 12 May ko hoga.",
            category = ConversationCategory.COMMUNITY,
            timestamp = System.currentTimeMillis() - 48 * 60 * 60 * 1000
        ),
        Conversation(
            title = "Promotion Updates",
            subtitle = "Aapki profile ko top search mein show kiya ja raha hai.",
            category = ConversationCategory.PROMOTION,
            timestamp = System.currentTimeMillis() - 50 * 60 * 60 * 1000
        )
    )

    fun messagesFor(systemConversationId: String): List<ChatMessage> = listOf(
        ChatMessage(
            conversationId = systemConversationId,
            text = "Aapka plumbing ka mauqa approve kar diya gaya hai.\nAap ab apne mauqa ki detail dekh sakte hain aur applicant se contact kar sakte hain.\nShukriya,\nHunarNama System",
            isFromUser = false,
            timestamp = System.currentTimeMillis() - 3 * 60 * 60 * 1000,
            status = MessageDeliveryStatus.READ
        ),
        ChatMessage(
            conversationId = systemConversationId,
            text = "Shukriya! Main detail check kar leta hun.",
            isFromUser = true,
            timestamp = System.currentTimeMillis() - 2 * 60 * 60 * 1000,
            status = MessageDeliveryStatus.READ
        ),
        ChatMessage(
            conversationId = systemConversationId,
            text = "Agar aapko kisi bhi madad ki zaroorat ho to batayein. Hum hamesha yahan hain.",
            isFromUser = false,
            timestamp = System.currentTimeMillis() - 1 * 60 * 60 * 1000,
            status = MessageDeliveryStatus.READ
        )
    )

    val walletTransactions = listOf(
        WalletTransaction(
            type = TransactionType.ADD,
            title = "Paise Add",
            subtitle = "JazzCash - 03XX-XXXXXXX",
            amount = 2000,
            status = TransactionStatus.COMPLETE,
            timestamp = System.currentTimeMillis() - 3L * 24 * 60 * 60 * 1000
        ),
        WalletTransaction(
            type = TransactionType.PAYMENT,
            title = "Package Payment",
            subtitle = "Stage 1 Package - 30 Days",
            amount = 1000,
            status = TransactionStatus.COMPLETE,
            timestamp = System.currentTimeMillis() - 2L * 24 * 60 * 60 * 1000
        ),
        WalletTransaction(
            type = TransactionType.EARNING,
            title = "Banner Task Earning",
            subtitle = "Daily Reward",
            amount = 100,
            status = TransactionStatus.COMPLETE,
            timestamp = System.currentTimeMillis() - 2L * 24 * 60 * 60 * 1000
        ),
        WalletTransaction(
            type = TransactionType.ADD,
            title = "Paise Add",
            subtitle = "Bank Transfer - HBL",
            amount = 1000,
            status = TransactionStatus.COMPLETE,
            timestamp = System.currentTimeMillis() - 1L * 24 * 60 * 60 * 1000
        ),
        WalletTransaction(
            type = TransactionType.WITHDRAWAL,
            title = "Withdrawal Request",
            subtitle = "JazzCash - 03XX-XXXXXXX",
            amount = 500,
            status = TransactionStatus.PENDING,
            timestamp = System.currentTimeMillis() - 12L * 60 * 60 * 1000
        )
    )

    val defaultProfile = UserProfile(
        fullName = "Ahmad Raza",
        cnic = "42301-1234567-1",
        phone = "+92 300 1234567",
        email = "ahmad.raza@example.com",
        dateOfBirth = "15 March 1995",
        gender = "Male",
        houseStreet = "House 23, Street 12",
        areaBlock = "Gulshan-e-Iqbal, Block 7",
        city = "Karachi",
        province = "Sindh",
        postalCode = "75300",
        skills = listOf("Plumbing", "Pipe Fitting", "Leakage Repair", "Bathroom Work"),
        aboutMe = "I am an experienced plumber with 5+ years of experience in pipe fitting, leakage repair and bathroom installations.",
        rating = 4.8,
        completedJobs = 12,
        mauqayPosted = 18,
        isVerified = true
    )
}
