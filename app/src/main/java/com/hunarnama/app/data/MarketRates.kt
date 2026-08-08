package com.hunarnama.app.data

/**
 * Islamabad market rates for informal skilled workers — 2024/2025.
 * These are baked into every Gemini prompt as context so the AI
 * can reason about whether a worker is underpriced relative to local norms.
 */
object MarketRates {

    data class RateRange(
        val min: Int,
        val max: Int,
        val unit: String,
        val notes: String = ""
    )

    val rates: Map<SkillCategory, RateRange> = mapOf(
        SkillCategory.ELECTRICIAN to RateRange(
            min = 800, max = 1200, unit = "per job",
            notes = "Higher for complex work like DB installation (Rs 2000+)"
        ),
        SkillCategory.PLUMBER to RateRange(
            min = 800, max = 1500, unit = "per job",
            notes = "Pipe replacement commands premium"
        ),
        SkillCategory.CARPENTER to RateRange(
            min = 1000, max = 2000, unit = "per job",
            notes = "Custom furniture: Rs 500–800 per day"
        ),
        SkillCategory.SEAMSTRESS to RateRange(
            min = 400, max = 600, unit = "per suit",
            notes = "Eid season: Rs 600–900. Alterations: Rs 150–300"
        ),
        SkillCategory.PAINTER to RateRange(
            min = 800, max = 1500, unit = "per day",
            notes = "Full room: Rs 3000–5000"
        ),
        SkillCategory.TUTOR to RateRange(
            min = 3000, max = 8000, unit = "per month",
            notes = "Per subject. Matric: Rs 3000, A-levels: Rs 6000–8000"
        ),
        SkillCategory.COOK to RateRange(
            min = 15000, max = 25000, unit = "per month",
            notes = "Live-in: Rs 20000–30000 including accommodation"
        ),
        SkillCategory.DRIVER to RateRange(
            min = 800, max = 1200, unit = "per day",
            notes = "Monthly arrangement: Rs 20000–30000"
        ),
        SkillCategory.AC_TECHNICIAN to RateRange(
            min = 1500, max = 3000, unit = "per job",
            notes = "Gas refill: Rs 3000–5000 extra"
        ),
        SkillCategory.MOBILE_REPAIR to RateRange(
            min = 500, max = 1500, unit = "per device",
            notes = "Screen replacement: Rs 2000–5000 depending on model"
        ),
        SkillCategory.COMPUTER_REPAIR to RateRange(
            min = 1000, max = 2000, unit = "per job",
            notes = "OS installation: Rs 800–1200"
        ),
        SkillCategory.GENERAL_LABOUR to RateRange(
            min = 800, max = 1200, unit = "per day",
            notes = "Heavy work commands Rs 1000–1500"
        )
    )

    fun getRateContext(): String {
        val sb = StringBuilder("ISLAMABAD MARKET RATES FOR INFORMAL SKILLED WORKERS (2025):\n")
        rates.forEach { (skill, rate) ->
            sb.appendLine("- ${skill.displayName}: Rs ${rate.min}–${rate.max} ${rate.unit}. ${rate.notes}")
        }
        return sb.toString()
    }

    fun isUnderpriced(skill: SkillCategory, workerRate: Int): Boolean {
        val rate = rates[skill] ?: return false
        return workerRate < rate.min
    }

    fun calculateWeeklyIncomeLost(
        skill: SkillCategory,
        workerRate: Int,
        jobsThisWeek: Int
    ): Pair<Int, Int> {
        // Returns Pair(income_lost_min, income_lost_max)
        val rate = rates[skill] ?: return Pair(0, 0)
        if (workerRate >= rate.min) return Pair(0, 0)
        val lostMin = (rate.min - workerRate) * jobsThisWeek
        val lostMax = (rate.max - workerRate) * jobsThisWeek
        return Pair(lostMin, lostMax)
    }
}
