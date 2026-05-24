package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.api.*
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class GlowUpCandidate(
    val id: Int,
    val name: String,
    val age: Int,
    val category: String,
    val description: String,
    val confidenceVote: Int,
    val fashionVote: Int,
    val glowUpVote: Int,
    val beforeImageLabel: String,
    val afterImageLabel: String
)

class GlowUpViewModel(application: Application) : AndroidViewModel(application) {

    private val database = GlowUpDatabase.getDatabase(application)
    private val repository = GlowUpRepository(database)

    // Database flows
    val allProgress: StateFlow<List<GlowUpProgress>> = repository.allProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val streak: StateFlow<StreakTracker?> = repository.streakFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Today's date key
    private val _currentDateKey = MutableStateFlow(getTodayDateKey())
    val currentDateKey: StateFlow<String> = _currentDateKey.asStateFlow()

    // Habit status for selected date
    val currentHabits: StateFlow<DailyHabitState?> = _currentDateKey
        .flatMapLatest { date -> repository.getHabitsForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Bottom Navigation tab
    private val _activeTab = MutableStateFlow("dashboard")
    val activeTab: StateFlow<String> = _activeTab.asStateFlow()

    // Scanning states
    private val _scanningActive = MutableStateFlow(false)
    val scanningActive: StateFlow<Boolean> = _scanningActive.asStateFlow()

    private val _scanningProgress = MutableStateFlow(0f)
    val scanningProgress: StateFlow<Float> = _scanningProgress.asStateFlow()

    private val _scannedResult = MutableStateFlow<GlowUpProgress?>(null)
    val scannedResult: StateFlow<GlowUpProgress?> = _scannedResult.asStateFlow()

    private val _selectedPreset = MutableStateFlow("Unpolished Grooming Starter")
    val selectedPreset: StateFlow<String> = _selectedPreset.asStateFlow()

    val customUserDescription = MutableStateFlow("")
    val customUserPrompt = MutableStateFlow("")

    // Habits completion count
    val habitsCompletedToday: StateFlow<Int> = currentHabits.map { habits ->
        if (habits == null) 0 else {
            var count = 0
            if (habits.waterCompleted) count++
            if (habits.sleepCompleted) count++
            if (habits.gymCompleted) count++
            if (habits.skincareCompleted) count++
            if (habits.readingCompleted) count++
            if (habits.meditationCompleted) count++
            count
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Progress day tracker (Simulation slider default)
    private val _challengeDayNumber = MutableStateFlow(32)
    val challengeDayNumber: StateFlow<Int> = _challengeDayNumber.asStateFlow()

    // Premium upgrade model state
    private val _premiumUnlocked = MutableStateFlow(false)
    val premiumUnlocked: StateFlow<Boolean> = _premiumUnlocked.asStateFlow()

    private val _showPremiumDialog = MutableStateFlow(false)
    val showPremiumDialog: StateFlow<Boolean> = _showPremiumDialog.asStateFlow()

    // Before/After comparison active slider position (0f to 1f)
    var dragSplitPercentage = MutableStateFlow(0.5f)

    // 90-Day Challenge States
    private val _isChallengeActive = MutableStateFlow(false)
    val isChallengeActive: StateFlow<Boolean> = _isChallengeActive.asStateFlow()

    private val _challengeCategories = MutableStateFlow(setOf("Fitness", "Skincare", "Style", "Habits"))
    val challengeCategories: StateFlow<Set<String>> = _challengeCategories.asStateFlow()

    private val _isTodayPromptCompleted = MutableStateFlow(false)
    val isTodayPromptCompleted: StateFlow<Boolean> = _isTodayPromptCompleted.asStateFlow()

    fun start90DayChallenge(categories: Set<String>) {
        _challengeCategories.value = categories
        _isChallengeActive.value = true
        _challengeDayNumber.value = 1
        _isTodayPromptCompleted.value = false
    }

    fun completeTodayPrompt() {
        _isTodayPromptCompleted.value = !_isTodayPromptCompleted.value
    }

    fun completeChallengeImmediately() {
        _challengeDayNumber.value = 90
    }

    fun resetChallenge() {
        _isChallengeActive.value = false
        _challengeDayNumber.value = 1
        _isTodayPromptCompleted.value = false
    }

    fun getDailyPromptForDay(day: Int, categories: Set<String>): String {
        val isFitness = categories.contains("Fitness")
        val isSkincare = categories.contains("Skincare")
        val isStyle = categories.contains("Style")
        val isHabits = categories.contains("Habits")

        val basePrompt = when (day % 10) {
            0 -> "Weekly Reflection: Take a high-contrast side photograph to verify jaw-angle symmetry and cervical spine alignment changes."
            1 -> "Micro-Habit Check: Spend 10 minutes doing wall-stretches and upper trapezoid release exercises."
            2 -> "Hydration Burst: Consume 500ml of mineral water right after waking up to plump your skin barrier."
            3 -> "Circulation Focus: Perform a 5-minute cold water face plunge at sunrise to reduce eye puffiness."
            4 -> "Under-Eye Revival: Incline your head downwards and use a cold jade roller or clean spoons to drain lymphatic fluids."
            5 -> "Posture Calibration: Perform 20 chin tucks while matching your shoulder blades perfectly to a flat backplane."
            6 -> "Grooming Trim: Inspect and outline your sideburns or hairline margin to maximize cheekbone shadows."
            7 -> "Oxidative Cleanse: Drink antioxidant green tea and fast for 12 hours from refined carbohydrates."
            8 -> "Aura Command: Walk with elevated shoulder-width proud stance for all outdoors encounters today."
            else -> "Restorative Sleep: Shut down all blue-light electronics 90 minutes before sleep to peak morning melatonin."
        }

        val prefix = "Daily Blueprint Target:\n"
        val details = StringBuilder(prefix)
        details.append(basePrompt)
        
        if (isFitness && day % 3 == 0) {
            details.append("\n\n💪 Challenge Booster: Complete 30 push-ups and a 20-second chest-out wall chest opener to widen your clavicle presentation.")
        }
        if (isSkincare && day % 4 == 0) {
            details.append("\n\n🧴 Skincare Checklist: Apply a thin layer of hyaluronic acid or ceramide serum to locked damp cheeks before sleeping today.")
        }
        if (isStyle && day % 5 == 0) {
            details.append("\n\n👔 Aesthetic Outfit Check: Pick an outfit that matches high-contrast vertical chest lines (like a crewneck combined with an open shirt) to lengthen your visual stature.")
        }
        return details.toString()
    }

    fun getGoalsForCategories(categories: Set<String>): List<String> {
        return buildList {
            if (categories.contains("Fitness")) {
                add("Expand trap-shoulder index frame (+2 inches target v-taper width)")
                add("Calibrate perfect vertical cervical spine alignment with wall-stands")
            }
            if (categories.contains("Skincare")) {
                add("Sustain zero-blemish high-moisture glass skin skin-clarity")
                add("Reduce lymphatic puffiness and define jawline with morning ice-rolling")
            }
            if (categories.contains("Style")) {
                add("Optimize haircut contouring (e.g., low-drop fade or smart executive side-part)")
                add("Soothe and trim facial-hair/margin symmetry for enhanced jaw shadow contrast")
            }
            if (categories.contains("Habits")) {
                add("Maintain a spotless 6-for-6 daily aura habits check checklist")
                add("Uphold strict nasal breathing / mewing posture and use overnight mouth-tape")
            }
        }
    }

    // Rate Me Swiping profiles
    private val _candidates = MutableStateFlow(generateMockCandidates())
    val candidates: StateFlow<List<GlowUpCandidate>> = _candidates.asStateFlow()

    private val _currentCandidateIndex = MutableStateFlow(0)
    val currentCandidateIndex: StateFlow<Int> = _currentCandidateIndex.asStateFlow()

    private val _likedCandidateIds = MutableStateFlow<Set<Int>>(emptySet())
    val likedCandidateIds: StateFlow<Set<Int>> = _likedCandidateIds.asStateFlow()

    private val _votedCategories = MutableStateFlow<Map<Int, String>>(emptyMap()) // CandidateId -> Category voted ("confidence", "fashion", "glowUp")
    val votedCategories: StateFlow<Map<Int, String>> = _votedCategories.asStateFlow()

    // Future You Prediction
    val futureStylePath = MutableStateFlow("Physique") // "Physique", "Skin Boy", "Executive"
    val futureUserGoal = MutableStateFlow("")
    
    private val _futureGenerating = MutableStateFlow(false)
    val futureGenerating: StateFlow<Boolean> = _futureGenerating.asStateFlow()

    private val _futureForecastPlan = MutableStateFlow<String?>(null)
    val futureForecastPlan: StateFlow<String?> = _futureForecastPlan.asStateFlow()

    init {
        // Hydrate default data for dynamic display demo
        viewModelScope.launch {
            repository.allProgress.first().let { progressList ->
                if (progressList.isEmpty()) {
                    presetPrepopulate()
                }
            }
            
            // Set initial defaults for database streak
            val currentStreak = repository.streakFlow.first()
            if (currentStreak == null) {
                database.streakDao().insertOrUpdateStreak(
                    StreakTracker(id = 1, currentStreak = 12, bestStreak = 30, lastCompletedDate = "2026-05-23")
                )
            }
        }
    }

    private fun getTodayDateKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    private suspend fun presetPrepopulate() {
        // Entry 1: Day 1 (Baseline Starter)
        repository.insertProgress(
            GlowUpProgress(
                dateLabel = "Day 1",
                overallScore = 48,
                skinClarityScore = 45,
                symmetryScore = 55,
                postureScore = 40,
                groomingScore = 52,
                confidenceScore = 42,
                analysisText = "Baseline analysis shows significant room for general feature alignment. Posture metrics outline forward head tilt and high shoulder tensility. Skin clarity indicates dehydration and stress flare-ups. Grooming routine is unstructured.",
                recommendations = "• Implement strict double-cleansing skincare checklist.\n• Dedicate 10 minutes to spine wall-stands.\n• Choose structured neutral tone basic shirts.",
                hairIdea = "Long unkempt fringe",
                skincareRoutine = "Bar soap only (No-Regimen baseline)",
                outfitColor = "Default dark grey",
                presetType = "Unpolished Grooming Starter",
                timestamp = System.currentTimeMillis() - 25 * 24 * 60 * 60 * 1000 // 25 Days ago
            )
        )

        // Entry 2: Day 15 (Mid Arc Process)
        repository.insertProgress(
            GlowUpProgress(
                dateLabel = "Day 15",
                overallScore = 64,
                skinClarityScore = 61,
                symmetryScore = 57,
                postureScore = 60,
                groomingScore = 70,
                confidenceScore = 62,
                analysisText = "Considerable glow-up progression observed. Neck alignment is moving closer to vertical reference center. Skin sebum levels are well regulated. Tailored hair contouring structures your lower jawline definition far more effectively.",
                recommendations = "• Add salicylic acid twice weekly to refine cheeks.\n• Maintain trap/shoulder active recovery stretches.\n• Integrate clean pastel colors for a brighter look.",
                hairIdea = "Clean side part trim (In-progress)",
                skincareRoutine = "Gentle wash, standard moisturizer, SPF 30",
                outfitColor = "Slate Blue, Light Cream",
                presetType = "Unpolished Grooming Starter",
                timestamp = System.currentTimeMillis() - 10 * 24 * 60 * 60 * 1000 // 10 Days ago
            )
        )
    }

    fun setTab(tab: String) {
        _activeTab.value = tab
    }

    // Toggle daily habits
    fun toggleHabit(habitName: String) {
        viewModelScope.launch {
            _currentDateKey.value.let { date ->
                repository.updateHabitState(date) { habits ->
                    when (habitName) {
                        "water" -> habits.copy(waterCompleted = !habits.waterCompleted)
                        "sleep" -> habits.copy(sleepCompleted = !habits.sleepCompleted)
                        "gym" -> habits.copy(gymCompleted = !habits.gymCompleted)
                        "skincare" -> habits.copy(skincareCompleted = !habits.skincareCompleted)
                        "reading" -> habits.copy(readingCompleted = !habits.readingCompleted)
                        "meditation" -> habits.copy(meditationCompleted = !habits.meditationCompleted)
                        else -> habits
                    }
                }
            }
        }
    }

    fun incrementStreakManual() {
        viewModelScope.launch {
            repository.updateManualStreak(1)
        }
    }

    fun decrementStreakManual() {
        viewModelScope.launch {
            repository.updateManualStreak(-1)
        }
    }

    fun setPreset(preset: String) {
        _selectedPreset.value = preset
        when (preset) {
            "Unpolished Grooming Starter" -> {
                customUserDescription.value = "Uneven skin tone, tired look, slouched posture, messy hair style."
            }
            "Aesthetic Gym Hobbyist" -> {
                customUserDescription.value = "Athletic build, structured shoulders, minor skin dry spots, nice taper trim."
            }
            "K-Beauty Skincare Enthusiast" -> {
                customUserDescription.value = "Extremely glowing glass skin, high cheekbone symmetry, Korean wave fringe style."
            }
            "Business Executive Transformation" -> {
                customUserDescription.value = "Perfect vertical neck posture, clean modern beard trim, high-fashion corporate styling."
            }
        }
    }

    // Trigger AI Scan
    fun runSelfieScan() {
        viewModelScope.launch {
            _scanningActive.value = true
            _scannedResult.value = null
            
            // Nice progress loading bar animation
            for (i in 1..100) {
                _scanningProgress.value = i / 100f
                delay(25) // total ~2.5s scan animation
            }

            // Call Analyzer
            val progress = GlowUpAnalyzer.analyzeGlowUp(
                presetName = _selectedPreset.value,
                userDescription = customUserDescription.value,
                customPrompt = customUserPrompt.value,
                dayNumber = _challengeDayNumber.value
            )

            // Save in Database
            repository.insertProgress(progress)

            _scannedResult.value = progress
            _scanningActive.value = false
        }
    }

    fun deleteScanProgress(id: Int) {
        viewModelScope.launch {
            repository.deleteProgress(id)
        }
    }

    fun setChallengeDay(day: Int) {
        _challengeDayNumber.value = day.coerceIn(1, 90)
    }

    fun unlockPremiumToggle() {
        _premiumUnlocked.value = !_premiumUnlocked.value
    }

    fun setShowPremium(show: Boolean) {
        _showPremiumDialog.value = show
    }

    // Swiping / Rating feed triggers
    fun swipeCandidate(liked: Boolean) {
        viewModelScope.launch {
            val currentIndex = _currentCandidateIndex.value
            if (liked) {
                val list = _likedCandidateIds.value.toMutableSet()
                list.add(currentIndex)
                _likedCandidateIds.value = list
            }
            // Move to next candidate or loop back
            _currentCandidateIndex.value = (currentIndex + 1) % _candidates.value.size
        }
    }

    fun castCommunityVote(candidateId: Int, category: String) {
        val currentVotes = _votedCategories.value.toMutableMap()
        currentVotes[candidateId] = category
        _votedCategories.value = currentVotes
    }

    // AI Future Preview forecast
    fun generateFutureForecast() {
        viewModelScope.launch {
            _futureGenerating.value = true
            _futureForecastPlan.value = null
            
            delay(2000) // Simulate processing time

            val apiKey = BuildConfig.GEMINI_API_KEY
            val path = futureStylePath.value
            val goal = futureUserGoal.value.ifEmpty { "Get modern aesthetic facial clarity, clean executive dress posture, and sharp framing" }
            
            val isMockKey = apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey.contains("PLACEHOLDER")

            if (isMockKey) {
                // Get pre-cooked high-aesthetic luxury preview plan
                _futureForecastPlan.value = getMockFuturePlan(path, goal)
                _futureGenerating.value = false
                return@launch
            }

            val prompt = """
                Generate a premium 90-day "Future Self-Improvement Glow-up Forecast Plan" for the style path: "$path".
                The user's direct self-improvement aspiration goal is: "$goal".
                
                Detail their forecasted ultimate physical look, skin texture improvements, posture corrections, optimal luxury hairstyle, and essential outfit palettes in exactly 3 sections:
                1. FUTURE VISUAL PROFILE: Describe how they look in 90 days with 10/10 styling symmetry.
                2. SKICARE & PHYSICAL ACTIONS: List exact daily actions (diet, hydration, muscle posture alignment).
                3. LUXURY STYLE SELECTION: Specify the haircut, fit outline, and color palettes to lock in their elite aura.
                
                Keep the tone extremely professional, inspiring, and polished like GQ or Apple Fitness styling guides. Don't use raw code markdown formats, just clean textual segments.
            """.trimIndent()

            try {
                val request = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                    generationConfig = GenerationConfig(temperature = 0.8f),
                    systemInstruction = Content(parts = listOf(Part(
                        text = "You are a master styling forecaster, luxury fashion coach and world-class posture analyst to elite executives and high-performance individuals."
                    )))
                )
                val response = GeminiClient.service.generateContent(apiKey, request)
                val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (!text.isNullOrEmpty()) {
                    _futureForecastPlan.value = text
                } else {
                    _futureForecastPlan.value = getMockFuturePlan(path, goal)
                }
            } catch (e: Exception) {
                _futureForecastPlan.value = getMockFuturePlan(path, goal)
            }
            _futureGenerating.value = false
        }
    }

    private fun getMockFuturePlan(path: String, goal: String): String {
        return when (path) {
            "Physique" -> """
                🚀 FUTURE 90-DAY PHYSIQUE ULTRA PREVIEW (Target: $goal)
                
                ✨ 1. FUTURE VISUAL PROFILE (90 DAYS)
                Your lateral trap-shoulder index has balanced, framing a sturdy V-taper. Chin-tucks and wall posture drills have eliminated forward neck alignment. Neck and chin contours are sharp, creating immediate visual authority in screenshots.
                
                🛡️ 2. SKINCARE & ACTION ROUTINE
                - Cardio Sweat Purge: 30-min active cardio sweat to wash facial toxins, immediately followed by clean rosewater toner.
                - Hyper-Hydration: 4 Liters of mineralized cellular water daily to boost muscular and facial glycogen stores.
                - Neck Alignment: 3 sets of 15 repetitions chest-lifts and shoulder-blade retractions daily.
                
                👔 3. EXECUTIVE FITNESS STYLING
                - Optimal Haircut: High-texture crop fade with textured clay to balance neck width.
                - Vibe Aesthetics: High-quality heavyweight minimalist dark crewnecks and structured blazers.
                - Premium Palette: Obsidian black, zinc gray, slate slate, ice cream off-white.
            """.trimIndent()
            "Skin Boy" -> """
                🌟 FUTURE K-BEAUTY GLASS SKIN FORECAST (Target: $goal)
                
                ✨ 1. FUTURE VISUAL PROFILE (90 DAYS)
                Your facial moisture barrier has achieved full equilibrium. T-zone shine is eliminated, replaced by an authentic healthy glass-like dewy skin glow. Symmetry under eyes is optimized; puffiness is 100% resolved through cold facial roll routines and consistent hydration.
                
                🛡️ 2. SKINCARE & ACTION ROUTINE
                - Double Cleanse: Oil cleanser followed by low-pH tea-tree gel cleanser morning and night.
                - Glass Barrier Matrix: Snail mucin layer (96% concentration) combined with direct hyaluronic acid serum on damp skin.
                - Cold Ice Roll: 3 minutes face rolling at sunrise to reduce lymphatic congestion and define cheek outlines.
                
                💇‍♂️ 3. K-BEAUTY STYLE STRUCTURE
                - Optimal Haircut: Korean soft two-block trim or curtain middle-draped fringe.
                - Vibe Aesthetics: Relaxed-fit linen cardigans paired with mock-neck breathable knitwear.
                - Premium Palette: Matcha sage, champagne bronze, desert almond cream, slate white.
            """.trimIndent()
            else -> """
                💼 CHISELED BUSINESS EXECUTIVE OUTLINE (Target: $goal)
                
                ✨ 1. FUTURE VISUAL PROFILE (90 DAYS)
                Your frame exudes extreme confidence. Perfectly vertical and proud back curvature provides maximum posture presence. Jaw contour exhibits crisp high-contrast outlines with complete eradication of double-chin shadows through mouth tape and nose-breathing routines.
                
                🛡️ 2. SKINCARE & ACTION ROUTINE
                - Advanced Overnight Repair: 0.05% Pure Retinol paired with Ceramide cream three times a week for complete epidermal turnover.
                - Mewing & Breathing: Strict nasal breathing, correct tongue placement on roof of mouth, and mouth-taped sleep cycles.
                - Lymphatic Drainage: Gua-Sha upwards cheekbone stroking routine 4 mornings a week.
                
                👔 3. THE LUXURY UNIFORM
                - Optimal Haircut: Classic executive contour side part with zero taper block sideburns.
                - Vibe Aesthetics: High-thread-count cotton tailored dress shirts, cashmere blends, and structured premium watch faces.
                - Premium Palette: Royal midnight blue, forest pine green, deep Bordeaux, rich espresso brown.
            """.trimIndent()
        }
    }

    private fun generateMockCandidates(): List<GlowUpCandidate> {
        return listOf(
            GlowUpCandidate(
                id = 0,
                name = "Marcus",
                age = 21,
                category = "Gym Arc Transformation",
                description = "Focused heavily on posterior neck posture, shoulder expansion, and lower cheek hollows over 60 days.",
                confidenceVote = 88,
                fashionVote = 72,
                glowUpVote = 95,
                beforeImageLabel = "Weight 62kg, poor posture, default style, look tired in standard frame",
                afterImageLabel = "Weight 74kg, broad V-taper, chiseled neck structure, clean textured crop styling"
            ),
            GlowUpCandidate(
                id = 1,
                name = "Sofia",
                age = 22,
                category = "Skin & Tone Makeover",
                description = "Implemented a strict double-cleanse model, gua-sha rollers, and glass hydration cycle over 30 days.",
                confidenceVote = 74,
                fashionVote = 85,
                glowUpVote = 91,
                beforeImageLabel = "Acne breakout around jaw lines, high under-eye circles, dry facial patches",
                afterImageLabel = "Unified skin glass glow, high under-eye volume, zero blemishes, rose dewy finish"
            ),
            GlowUpCandidate(
                id = 2,
                name = "Lucas",
                age = 24,
                category = "Smart Executive Style",
                description = "Reconstructed style structure. Replaced unstyled shirts with custom structured blazers and high classic taper parting.",
                confidenceVote = 94,
                fashionVote = 98,
                glowUpVote = 87,
                beforeImageLabel = "Unstyled messy hair block, baggy gray t-shirts, hunched shoulders",
                afterImageLabel = "Proud perpendicular posture, custom-fit luxury navy blazer, clean parted hairline outline"
            )
        )
    }

    fun clearAllProgressHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            presetPrepopulate()
        }
    }
}
