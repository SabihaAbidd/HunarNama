# CLAUDE.md — HunarNama Project Guidelines

## Project Overview
- **App Name:** HunarNama (ہنر نامہ)
- **Tagline:** Har hunar ki qadr (ہر ہنر کی قدر)
- **Agent Name:** Mohalla Wakeel (محلہ وکیل)
- **Tech Stack:** Native Android (Kotlin), Jetpack Compose, Gemini 1.5 Flash API, Kotlin Coroutines, Material 3.

## Package Architecture (`com.hunarnama.app`)
- `data/`: Data models (`Models.kt`), mock data (`MockData.kt`), market pricing (`MarketRates.kt`).
- `ai/`: Gemini API integration (`GeminiService.kt`), function calling agent (`WakeelAgent.kt`), prompts (`Prompts.kt`), voice TTS/STT (`WakeelVoice.kt`).
- `ui/`: Compose screens (`Screens.kt`), main entry points (`MainActivity.kt`, `MainViewModel.kt`).
- `ui/theme/`: Palette and styling (`Colors.kt`, `Theme.kt`).

## Design Tokens & Brand Rules
- **Haldi Gold / Deep Saffron:** `#D4600A` (Primary CTA & Brand Accent)
- **Jungle Ink / Charcoal:** `#2C2C2A` (Background & Text)
- **Kitab Cream / Artisan Background:** `#FAF7F2` (Card Panels)
- **Livelihood Green:** `#1A5C2A` (Success & Income Gains)
- **Alert Red:** `#C0392B` (Skill Gap Warnings)

## Developer Commands & Environment
- **Build App:** `./gradlew assembleDebug`
- **Install & Run:** `./gradlew installDebug`
- **Clean Project:** `./gradlew clean`
- **API Key Configuration:** Read `GEMINI_API_KEY` from `local.properties` or `BuildConfig`.

## Core AI Features
1. **Mohalla Skill Gap Analysis:** Fuses local requests with supply to produce structured intelligence.
2. **Mohalla Wakeel Agent Loop:** Autonomous tool execution (`send_match_introduction`, `send_rate_alert`, `raise_gap_alert`, `flag_seasonal_opportunity`).
3. **Multimodal Urdu Voice Engine:** Speech-to-text processing for low-literacy trade workers.