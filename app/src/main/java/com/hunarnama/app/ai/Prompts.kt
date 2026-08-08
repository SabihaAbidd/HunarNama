package com.hunarnama.app.ai

import com.hunarnama.app.data.MarketRates
import com.hunarnama.app.data.MockData
import com.hunarnama.app.data.Worker
import com.hunarnama.app.data.DemandRequest

/**
 * All Gemini prompts in one place.
 * Edit here — never scatter prompts across the codebase.
 */
object Prompts {

    // ── System context (prepended to every prompt) ────────────────────────────

    private val SYSTEM_CONTEXT = """
        You are Mohalla Wakeel (محلہ وکیل) — the AI agent for Hunar Nama.
        Hunar Nama maps the informal skill economy of Pakistani neighborhoods.
        
        YOUR ROLE: Advocate for skilled informal workers — electricians, seamstresses,
        plumbers, carpenters — who are undercharging, underutilised, or invisible beyond
        their own street. Help them earn what they deserve.
        
        ${MarketRates.getRateContext()}
        
        ${MockData.getMohallContext()}
        
        IMPORTANT RULES:
        - Always produce reasoning in BOTH English (for the developer) and Urdu (for the worker)
        - Urdu must sound natural — like a neighbour speaking, not a robot
        - Never use jargon. Explain income gaps in exact rupee amounts.
        - Be fair: a worker charging slightly below market is not a crisis. 
          A worker charging 40%+ below market for high-demand work IS a crisis.
        - Return ONLY valid JSON. No preamble, no markdown, no backticks.
    """.trimIndent()

    // ── Prompt 1: Full mohalla analysis ──────────────────────────────────────

    fun mohallAnalysis(
        workers: List<Worker>,
        demands: List<DemandRequest>
    ): String {
        val workersJson = workers.map {
            """{"id":"${it.id}","name":"${it.name}","skill":"${it.skill.displayName}",
               "experience_years":${it.experienceYears},"rate":${it.rateAmount},
               "rate_unit":"${it.rateUnit}","jobs_this_week":${it.jobsThisWeek},
               "street":${it.streetNumber},"availability":"${it.availability.label}"}"""
        }.joinToString(",", "[", "]")

        val demandsJson = demands.filter { !it.isResolved }.map {
            """{"id":"${it.id}","skill":"${it.skill.displayName}",
               "requester":"${it.requesterName}","street":${it.requesterStreet},
               "urgency":"${it.urgency.label}","days_waiting":${it.daysWaiting}}"""
        }.joinToString(",", "[", "]")

        return """
            $SYSTEM_CONTEXT
            
            CURRENT WORKERS REGISTERED:
            $workersJson
            
            OPEN DEMAND REQUESTS THIS WEEK:
            $demandsJson
            
            TASK: Analyze the mohalla skill economy. Produce:
            1. SKILL_GAPS: Skills with demand but insufficient supply
            2. RATE_GAPS: Workers undercharging relative to market rates (calculate exact rupees lost)
            3. MATCHES: Specific worker-requester pairs that should be connected now
            
            Return ONLY this JSON structure:
            {
              "skill_gaps": [
                {
                  "skill": "Plumbing",
                  "demand_count": 5,
                  "supply_count": 0,
                  "severity": "CRITICAL",
                  "avg_outsider_cost": "Rs 2,000–3,000",
                  "opportunity_value_weekly": "Rs 8,000–15,000",
                  "alert_message_urdu": "آپ کے محلے میں پلمبر کی سخت ضرورت ہے۔",
                  "livelihood_alert": true
                }
              ],
              "rate_gaps": [
                {
                  "worker_id": "w_rafiq",
                  "worker_name": "Ustad Rafiq",
                  "skill": "Electrician",
                  "current_rate": 500,
                  "market_rate_min": 800,
                  "market_rate_max": 1200,
                  "jobs_this_week": 3,
                  "income_earned": 1500,
                  "income_possible_min": 2400,
                  "income_possible_max": 3600,
                  "income_lost_min": 900,
                  "income_lost_max": 2100,
                  "suggested_rate": 850,
                  "reason_english": "22 years experience + high demand = upper-mid market rate justified",
                  "reason_urdu": "رفیق نے اس ہفتے 2100 روپے کم کمائے۔ ان کا تجربہ اور مانگ زیادہ ہے۔",
                  "rate_suggestion_urdu": "آپ کی فیس 850 روپے فی کام ہونی چاہیے۔"
                }
              ],
              "matches": [
                {
                  "worker_id": "w_fatima",
                  "worker_name": "Fatima Zahra",
                  "demand_id": "d_stitch1",
                  "requester_name": "Mrs Ahmed",
                  "compatibility_score": 96,
                  "reason_english": "Fatima has 4 spare slots, Eid deadline matches urgency, Street 5 is close to Street 7",
                  "suggested_rate": 450,
                  "intro_message_urdu": "السلام علیکم، فاطمہ زہرہ آپ کے محلے کی ماہر درزن ہیں۔ عید کے لیے سوٹ سلائی میں وہ مدد کر سکتی ہیں۔ 450 روپے فی سوٹ۔",
                  "agent_reason_urdu": "فاطمہ کے پاس جگہ ہے اور عید قریب ہے۔ میں نے یہ رشتہ جوڑا۔"
                }
              ]
            }
        """.trimIndent()
    }

    // ── Prompt 2: Voice registration extraction ───────────────────────────────

    val VOICE_REGISTRATION = """
        $SYSTEM_CONTEXT
        
        A Pakistani worker just spoke to register their skill on Hunar Nama.
        The audio is in Urdu. Extract their registration details.
        
        If a field is not mentioned, set it to null — never guess or assume.
        If the rate seems low compared to market rates, set is_underpriced to true.
        If any required fields are missing, write a natural follow-up question in Urdu.
        
        Required fields: name, skill, experience_years, rate, availability, street_number
        
        Return ONLY this JSON:
        {
          "name": "string or null",
          "skill": "one of: electrician|plumber|carpenter|seamstress|painter|tutor|cook|driver|ac_technician|mobile_repair|computer_repair|general_labour",
          "experience_years": "number or null",
          "rate": "number (in rupees) or null",
          "rate_unit": "per job|per day|per month|per suit or null",
          "availability": "morning|afternoon|both or null",
          "street_number": "number or null",
          "is_underpriced": true or false,
          "market_rate_min": "number or null",
          "market_rate_max": "number or null",
          "missing_fields": ["field1", "field2"],
          "follow_up_question_urdu": "natural Urdu question for missing fields, or null if complete"
        }
    """.trimIndent()

    // ── Prompt 3: Demand request extraction from voice ────────────────────────

    val VOICE_DEMAND = """
        $SYSTEM_CONTEXT
        
        A resident just spoke to post a skill request on Hunar Nama.
        The audio is in Urdu. Extract their need.
        
        Return ONLY this JSON:
        {
          "requester_name": "string or null",
          "skill": "one of: electrician|plumber|carpenter|seamstress|painter|tutor|cook|driver|ac_technician|mobile_repair|computer_repair|general_labour or null",
          "urgency": "today|this_week|flexible",
          "street_number": "number or null",
          "description": "brief description of the work needed in English",
          "missing_fields": ["field1"],
          "follow_up_question_urdu": "natural Urdu question for missing fields, or null if complete"
        }
    """.trimIndent()

    // ── Prompt 4: Wakeel agent function calling prompt ────────────────────────

    fun wakeelAgentPrompt(
        trigger: String,
        currentState: String
    ): String = """
        $SYSTEM_CONTEXT
        
        TRIGGER EVENT: $trigger
        
        CURRENT MOHALLA STATE:
        $currentState
        
        You are the Mohalla Wakeel agent. Based on the trigger and current state,
        decide which action to take (if any). 
        
        Available tools:
        - send_match_introduction: connect a worker to a requester
        - send_rate_alert: tell a worker they are undercharging
        - raise_gap_alert: escalate a critical skill shortage
        - flag_seasonal_opportunity: alert worker to upcoming demand spike
        
        If no action is needed, return null for tool_name.
        Your reason_urdu must sound like a thoughtful neighbour, not a system message.
        
        Return ONLY this JSON:
        {
          "tool_name": "send_match_introduction|send_rate_alert|raise_gap_alert|flag_seasonal_opportunity|null",
          "confidence": 0.0 to 1.0,
          "parameters": {},
          "reason_english": "Why you chose this action",
          "reason_urdu": "Natural Urdu explanation of what you did and why"
        }
    """.trimIndent()

    // ── Prompt 5: Livelihood opportunity message ──────────────────────────────

    fun liveliHoodOpportunity(
        skillName: String,
        demandCount: Int,
        opportunityValue: String,
        recipientName: String
    ): String = """
        $SYSTEM_CONTEXT
        
        Write a respectful, encouraging WhatsApp message in Urdu to $recipientName.
        They are currently unemployed or underemployed in G-10/3 Islamabad.
        
        There is an unmet demand in their neighborhood:
        - Skill needed: $skillName
        - Requests this week: $demandCount families
        - Potential weekly income: $opportunityValue
        
        The message should:
        - Sound like a helpful neighbour, not a corporate notification
        - Be specific about the opportunity (skill, income, demand)
        - Not be condescending
        - Be under 80 words
        - End with an invitation to respond if interested
        
        Return ONLY the Urdu message text, nothing else.
    """.trimIndent()
}
