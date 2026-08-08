package com.hunarnama.app.data

/**
 * All mock data for the demo.
 * This is G-10/3, Islamabad — a real neighborhood used as the demo mohalla.
 * Workers and demands are pre-seeded. Voice registration adds to this list.
 *
 * DEMO STORY:
 *   - Rafiq: electrician, undercharging by 40%, 3 jobs this week
 *   - Fatima: seamstress, 30% capacity, Eid demand spiking
 *   - Plumbing gap: 5 requests, 0 workers — critical structural gap
 *   - Bilal: unemployed, gets the livelihood opportunity alert
 */
object MockData {

    // ── Workers ───────────────────────────────────────────────────────────────

    val workers = mutableListOf(
        Worker(
            id = "w_rafiq",
            name = "Ustad Rafiq",
            nameUrdu = "استاد رفیق",
            skill = SkillCategory.ELECTRICIAN,
            experienceYears = 22,
            rateAmount = 500,
            rateUnit = "per job",
            availability = Availability.MORNING,
            streetNumber = 4,
            jobsThisWeek = 3,
            earningsThisWeek = 1500,
            marketRateMin = 800,
            marketRateMax = 1200,
            incomeLostThisWeek = 2100,
            suggestedRate = 850,
            rateGapSeverity = GapSeverity.HIGH
        ),
        Worker(
            id = "w_fatima",
            name = "Fatima Zahra",
            nameUrdu = "فاطمہ زہرا",
            skill = SkillCategory.SEAMSTRESS,
            experienceYears = 8,
            rateAmount = 200,
            rateUnit = "per suit",
            availability = Availability.AFTERNOON,
            streetNumber = 7,
            jobsThisWeek = 1,
            earningsThisWeek = 200,
            capacityPerWeek = 5,
            marketRateMin = 400,
            marketRateMax = 600,
            incomeLostThisWeek = 800,
            suggestedRate = 450,
            rateGapSeverity = GapSeverity.HIGH
        ),
        Worker(
            id = "w_asad",
            name = "Asad Khan",
            nameUrdu = "اسد خان",
            skill = SkillCategory.MOBILE_REPAIR,
            experienceYears = 4,
            rateAmount = 700,
            rateUnit = "per device",
            availability = Availability.BOTH,
            streetNumber = 6,
            jobsThisWeek = 5,
            earningsThisWeek = 3500,
            marketRateMin = 500,
            marketRateMax = 1500,
            rateGapSeverity = GapSeverity.NONE   // fairly priced
        ),
        Worker(
            id = "w_hajra",
            name = "Hajra Bibi",
            nameUrdu = "حاجرہ بی بی",
            skill = SkillCategory.COOK,
            experienceYears = 15,
            rateAmount = 12000,
            rateUnit = "per month",
            availability = Availability.MORNING,
            streetNumber = 5,
            jobsThisWeek = 0,
            earningsThisWeek = 0,
            marketRateMin = 15000,
            marketRateMax = 25000,
            incomeLostThisWeek = 0,
            suggestedRate = 15000,
            rateGapSeverity = GapSeverity.MODERATE
        )
    )

    // ── Demand requests ───────────────────────────────────────────────────────

    val demands = mutableListOf(
        // 5 plumbing requests — the critical gap
        DemandRequest(
            id = "d_plumb1",
            skill = SkillCategory.PLUMBER,
            requesterName = "House 23",
            requesterStreet = 5,
            urgency = Urgency.TODAY,
            description = "Water leaking under sink",
            daysWaiting = 3
        ),
        DemandRequest(
            id = "d_plumb2",
            skill = SkillCategory.PLUMBER,
            requesterName = "House 8",
            requesterStreet = 7,
            urgency = Urgency.THIS_WEEK,
            description = "Bathroom pipe replacement",
            daysWaiting = 1
        ),
        DemandRequest(
            id = "d_plumb3",
            skill = SkillCategory.PLUMBER,
            requesterName = "House 41",
            requesterStreet = 4,
            urgency = Urgency.TODAY,
            description = "Water pressure issue",
            daysWaiting = 2
        ),
        DemandRequest(
            id = "d_plumb4",
            skill = SkillCategory.PLUMBER,
            requesterName = "House 15",
            requesterStreet = 6,
            urgency = Urgency.FLEXIBLE,
            description = "General plumbing check",
            daysWaiting = 0
        ),
        DemandRequest(
            id = "d_plumb5",
            skill = SkillCategory.PLUMBER,
            requesterName = "House 33",
            requesterStreet = 8,
            urgency = Urgency.THIS_WEEK,
            description = "Toilet flush repair",
            daysWaiting = 1
        ),
        // 3 stitching requests — Fatima's opportunity
        DemandRequest(
            id = "d_stitch1",
            skill = SkillCategory.SEAMSTRESS,
            requesterName = "Mrs Ahmed",
            requesterStreet = 5,
            urgency = Urgency.THIS_WEEK,
            description = "3 suits for Eid, need by next week",
            daysWaiting = 0
        ),
        DemandRequest(
            id = "d_stitch2",
            skill = SkillCategory.SEAMSTRESS,
            requesterName = "Mrs Malik",
            requesterStreet = 7,
            urgency = Urgency.THIS_WEEK,
            description = "2 suits, Eid deadline",
            daysWaiting = 0
        ),
        DemandRequest(
            id = "d_stitch3",
            skill = SkillCategory.SEAMSTRESS,
            requesterName = "Mrs Siddiqui",
            requesterStreet = 4,
            urgency = Urgency.THIS_WEEK,
            description = "Alterations on 3 suits",
            daysWaiting = 0
        ),
        // 2 electrician requests — Rafiq's new matches
        DemandRequest(
            id = "d_elec1",
            skill = SkillCategory.ELECTRICIAN,
            requesterName = "House 19",
            requesterStreet = 6,
            urgency = Urgency.TODAY,
            description = "Short circuit in kitchen",
            daysWaiting = 0
        ),
        DemandRequest(
            id = "d_elec2",
            skill = SkillCategory.ELECTRICIAN,
            requesterName = "House 7",
            requesterStreet = 8,
            urgency = Urgency.THIS_WEEK,
            description = "Fan installation and wiring",
            daysWaiting = 0
        )
    )

    // ── Unemployed residents (livelihood opportunity targets) ─────────────────

    val unemployedResidents = listOf(
        mapOf(
            "name" to "Bilal Hussain",
            "nameUrdu" to "بلال حسین",
            "street" to 6,
            "age" to 24,
            "note" to "Odd jobs, currently unemployed, has basic repair knowledge"
        ),
        mapOf(
            "name" to "Tariq Mehmood",
            "nameUrdu" to "طارق محمود",
            "street" to 4,
            "age" to 31,
            "note" to "Recently laid off from construction, physically strong"
        )
    )

    // ── Week context ──────────────────────────────────────────────────────────

    val weekContext = WeekContext(
        date = "Wednesday, 8 August 2026",
        daysToEid = 14,
        season = "School term just started, monsoon active",
        events = listOf(
            "School term beginning — families buying uniforms, stationery",
            "Pre-Eid preparations starting — stitching demand rising",
            "Monsoon week — electrical and plumbing issues spike"
        ),
        daysToPayday = 7   // govt payday is 15th
    )

    // ── Pre-computed Wakeel log (shown on dashboard immediately) ─────────────

    val preloadedAgentActions = mutableListOf(
        AgentAction(
            toolName = "send_rate_alert",
            reasonUrdu = "رفیق کو اس ہفتے تین جگہ سے کام آیا۔ بازار میں بجلی کی فیس 850 سے 1200 روپے ہے، مگر وہ 500 لے رہے ہیں۔ انہوں نے اس ہفتے 2100 روپے کم کمائے۔",
            reasonEnglish = "Rafiq had 3 jobs this week at Rs 500 each. Market rate is Rs 850–1200. He left Rs 2,100 on the table.",
            targetWorkerName = "Ustad Rafiq",
            suggestedRate = 850,
            incomeGapRupees = 2100,
            timestamp = System.currentTimeMillis() - (2 * 60 * 60 * 1000)  // 2 hours ago
        ),
        AgentAction(
            toolName = "flag_seasonal_opportunity",
            reasonUrdu = "عید میں 14 دن ہیں۔ سلائی کی مانگ ہر سال اس وقت تین گنا بڑھ جاتی ہے۔ فاطمہ ابھی 30 فیصد ظرفیت پر ہیں اور تین آرڈر آ چکے ہیں۔",
            reasonEnglish = "Eid is 14 days away. Stitching demand typically triples. Fatima is at 30% capacity with 3 waiting orders.",
            targetWorkerName = "Fatima Zahra",
            suggestedRate = 450,
            timestamp = System.currentTimeMillis() - (1 * 60 * 60 * 1000)  // 1 hour ago
        ),
        AgentAction(
            toolName = "raise_gap_alert",
            reasonUrdu = "G-10/3 میں گزشتہ ہفتے 5 گھرانوں کو نلکے کے کام کے لیے باہر سے مہنگا کاریگر بلانا پڑا۔ یہاں کوئی مقامی پلمبر نہیں ہے۔ یہ روزگار کا موقع ہے۔",
            reasonEnglish = "5 plumbing requests this week, zero local workers. Families paying Rs 2000+ for outside contractors.",
            opportunityMessageUrdu = "بلال اور طارق کو روزگار کا موقع بتایا گیا۔",
            timestamp = System.currentTimeMillis() - (30 * 60 * 1000)   // 30 min ago
        )
    )

    // ── Helper functions ──────────────────────────────────────────────────────

    fun getWorkerById(id: String): Worker? = workers.find { it.id == id }

    fun getDemandsBySkill(skill: SkillCategory): List<DemandRequest> =
        demands.filter { it.skill == skill && !it.isResolved }

    fun getSkillGapSummary(): Map<SkillCategory, Pair<Int, Int>> {
        // Returns Map<skill, Pair<demand_count, supply_count>>
        val result = mutableMapOf<SkillCategory, Pair<Int, Int>>()
        SkillCategory.values().forEach { skill ->
            val demand = demands.count { it.skill == skill && !it.isResolved }
            val supply = workers.count { it.skill == skill && it.isAvailable }
            if (demand > 0 || supply > 0) {
                result[skill] = Pair(demand, supply)
            }
        }
        return result
    }

    fun getMohallContext(): String = """
        MOHALLA: G-10/3, Islamabad
        HOUSEHOLDS: ~340 (mostly government servants and middle-income families)
        WEEK CONTEXT: ${weekContext.date}
        DAYS TO EID: ${weekContext.daysToEid}
        SEASON: ${weekContext.season}
        UPCOMING EVENTS: ${weekContext.events.joinToString(", ")}
        DAYS TO PAYDAY: ${weekContext.daysToPayday}
        
        HISTORICAL PATTERNS:
        - Payday (1st and 15th): demand spikes 35–45% on Rs 30,000–60,000 income households
        - Pre-Eid (14 days before): stitching demand triples, cooking demand doubles
        - Monsoon (Jul–Sep): electrical faults spike 60%, plumbing issues double
        - School term start (Aug, Jan): tutor demand spikes 80%
    """.trimIndent()
}
