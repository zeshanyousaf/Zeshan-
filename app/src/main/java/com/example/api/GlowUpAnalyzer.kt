package com.example.api

import android.util.Log
import com.example.BuildConfig
import com.example.data.GlowUpProgress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

object GlowUpAnalyzer {
    private const val TAG = "GlowUpAnalyzer"

    suspend fun analyzeGlowUp(
        presetName: String,
        userDescription: String,
        customPrompt: String,
        dayNumber: Int
    ): GlowUpProgress = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val isMockKey = apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey.contains("PLACEHOLDER")

        if (isMockKey) {
            Log.d(TAG, "Using high-fidelity simulated backup analysis (API Key not configured)")
            return@withContext generateSimulatedProgress(presetName, userDescription, customPrompt, dayNumber)
        }

        val prompt = """
            Perform a professional high-fidelity "Glow-up self-improvement analysis" of a user based on these properties:
            Preset Category: $presetName
            Base Characteristics: $userDescription
            Custom User Notes: $customPrompt
            Current Challenge Progress: Day $dayNumber
            
            Evaluate and rate their transformation overall score (0-100) and these sub-categories (0-100):
            1. Skin Clarity
            2. Symmetry (alignment/visual structure)
            3. Posture
            4. Grooming (hair, neatness)
            5. Smile / Confidence (expression rating)
            
            You MUST return a JSON object with this exact structure:
            {
              "overallScore": 75,
              "skinClarity": 72,
              "symmetry": 68,
              "posture": 80,
              "grooming": 74,
              "confidence": 76,
              "analysisText": "A professional paragraph summarizing their current styling state, posture improvements, skin metrics, and highlight areas.",
              "recommendations": "• First recommendation\n• Second recommendation\n• Third recommendation",
              "recommendedHair": "Name of best hairstyle (e.g. Textured fringe crop, side-part classic pompadour)",
              "skincareRoutine": "Brief step-by-step skincare routine (cleanser, acid, hydration, SPF)",
              "outfitColors": "A few color names matching their vibe"
            }
            Do not include any Markdown wrap like ```json or prefix text. Just return raw JSON.
        """.trimIndent()

        try {
            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                generationConfig = GenerationConfig(
                    responseMimeType = "application/json",
                    temperature = 0.7f
                ),
                systemInstruction = Content(parts = listOf(Part(
                    text = "You are an elite, premium AI Grooming, posture, skincare and styling analyst. You provide detailed, actionable, highly realistic feedback for self-improvement."
                )))
            )

            val response = GeminiClient.service.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            
            if (!jsonText.isNullOrEmpty()) {
                val json = JSONObject(jsonText)
                return@withContext GlowUpProgress(
                    dateLabel = "Day $dayNumber",
                    overallScore = json.optInt("overallScore", 70),
                    skinClarityScore = json.optInt("skinClarity", 70),
                    symmetryScore = json.optInt("symmetry", 70),
                    postureScore = json.optInt("posture", 70),
                    groomingScore = json.optInt("grooming", 70),
                    confidenceScore = json.optInt("confidence", 70),
                    analysisText = json.optString("analysisText", "Great base style and symmetry. Grooming is on track with some minor skincare tweaks required."),
                    recommendations = json.optString("recommendations", "• Keep hydration levels high\n• Restructure facial posture"),
                    hairIdea = json.optString("recommendedHair", "Modern Textured Fringe"),
                    skincareRoutine = json.optString("skincareRoutine", "Hydrating cleanser, Moisturizer, SPF 50+"),
                    outfitColor = json.optString("outfitColors", "Neutrals (Slate grey, off-white, olive)"),
                    presetType = presetName
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in live Gemini API analysis, running simulation instead", e)
        }

        return@withContext generateSimulatedProgress(presetName, userDescription, customPrompt, dayNumber)
    }

    private fun generateSimulatedProgress(
        presetName: String,
        userDescription: String,
        customPrompt: String,
        dayNumber: Int
    ): GlowUpProgress {
        val baseScore: Int
        val skin: Int
        val symmetry: Int
        val posture: Int
        val grooming: Int
        val confidence: Int
        val analysis: String
        val recs: String
        val hair: String
        val skinRoutine: String
        val colors: String

        // Adapt scores nicely based on the day number (glow-up improves as challenge goes on!)
        val progressBonus = (dayNumber / 5).coerceAtMost(15)

        when (presetName) {
            "Unpolished Grooming Starter" -> {
                baseScore = (52 + progressBonus).coerceAtMost(70)
                skin = (50 + progressBonus).coerceAtMost(68)
                symmetry = (58 + progressBonus / 2).coerceAtMost(72)
                posture = (48 + progressBonus).coerceAtMost(75)
                grooming = (45 + progressBonus).coerceAtMost(70)
                confidence = (42 + progressBonus).coerceAtMost(72)
                analysis = "Evaluation indicates high potential for facial-feature optimization. Elevated levels of skin congestion present around T-zone with slight forward-head posture. Dress styling remains basic; grooming routine exhibits high variance."
                recs = "• Implement a double-cleansing skincare routine morning and night.\n• Focus on daily wall chin-tucks and lateral neck strengthening exercises.\n• Restructure outfit wardrobe with tailored basic essentials to highlight shoulder frame.\n• Maintain robust sleep schedules (7.5+ hours) to clear under-eye dark circles."
                hair = "Textured Fringe Crop with mid skin fade to construct facial verticality"
                skinRoutine = "Salicylic Acid Cleanser, Niacinamide serum (5%), Oil-free gel moisturizer, Matte finish SPF 50"
                colors = "Charcoal Grey, Navy Blue, Clean White"
            }
            "Aesthetic Gym Hobbyist" -> {
                baseScore = (72 + progressBonus).coerceAtMost(86)
                skin = (70 + progressBonus).coerceAtMost(85)
                symmetry = (74 + progressBonus / 2).coerceAtMost(82)
                posture = (78 + progressBonus / 2).coerceAtMost(88)
                grooming = (68 + progressBonus).coerceAtMost(85)
                confidence = (72 + progressBonus).coerceAtMost(88)
                analysis = "Strong physique foundations are highly visible with excellent neck and trap developmental symmetry. Haircut is clean but could better accentuate jaw angles. Slight skin dehydration visible from high-activity perspirational cycles."
                recs = "• Add a dedicated hyaluronic hydration serum under moisturizer.\n• Structure collarbones using open-chest posture workouts during heavy press days.\n• Grow out facial stubble to map a sharper lower jawline contrast.\n• Transition to wearing warm, high-contrast colors to enhance athletic vascularity."
                hair = "Tapered Buzz Cut or Low Taper Fade with textured volume on top"
                skinRoutine = "Gentle Hydrating Cleanser, Hyaluronic Acid, Ceramide cream, Hydrating sunscreen"
                colors = "Slate Black, Off-White, Sage Green, Olive"
            }
            "K-Beauty Skincare Enthusiast" -> {
                baseScore = (82 + progressBonus).coerceAtMost(94)
                skin = (85 + progressBonus).coerceAtMost(98)
                symmetry = (80 + progressBonus / 2).coerceAtMost(90)
                posture = (75 + progressBonus / 2).coerceAtMost(92)
                grooming = (84 + progressBonus).coerceAtMost(96)
                confidence = (78 + progressBonus).coerceAtMost(95)
                analysis = "Superior skin glassiness and hydration index are observed. Hairstyle is highly optimized and works beautifully to frame facial symmetry. Style reflects modern clean boy accents. Focus can be directed to core breathing and neck alignment."
                recs = "• Integrate mild chemical exfoliants (AHA/BHA) twice weekly to maximize skin glass effect.\n• Incorporate daily gua-sha jawline lymphatic drains to eliminate minor lymphatic swelling.\n• Refine outfit colors to soft pastels and earthy tones to maximize visual aura."
                hair = "Korean Two-Block cut or relaxed middle-part curtain styling"
                skinRoutine = "Centella Asiatica gentle wash, Snail Mucin essence, Centella moisturizer, Centella physical SPF"
                colors = "Cream, Oatmeal, Soft Khaki, Sage, Ice Blue"
            }
            "Business Executive Transformation" -> {
                baseScore = (86 + progressBonus).coerceAtMost(98)
                skin = (82 + progressBonus).coerceAtMost(96)
                symmetry = (88 + progressBonus / 2).coerceAtMost(96)
                posture = (90 + progressBonus / 2).coerceAtMost(98)
                grooming = (92 + progressBonus).coerceAtMost(98)
                confidence = (94 + progressBonus).coerceAtMost(99)
                analysis = "Outstanding executive styling, sharp grooming lines, and professional posture alignment. Self-confidence index is exceptionally high. Skin metrics indicate a well-maintained regimen but would benefit from advanced overnight cell defense."
                recs = "• Introduce 0.05% Retinol to night skincare for advanced cellular repair.\n• Pair linen/wool blazers with structured crewnecks for high-level high-casual versatility.\n• Maintain strict barber beard trims every 5 days to secure jaw contours."
                hair = "Sharp classic side-part contour with low temple fade"
                skinRoutine = "Gentle Enzyme wash, Retinol nights (2x/week), Advanced Peptide luxury moisturizer, Zinc Physical SPF"
                colors = "Burgundy Red, Midnight Blue, Desert Beige, Charcoal Black"
            }
            else -> { // Custom
                baseScore = (65 + progressBonus).coerceAtMost(85)
                skin = (62 + progressBonus).coerceAtMost(82)
                symmetry = (66 + progressBonus).coerceAtMost(84)
                posture = (68 + progressBonus).coerceAtMost(85)
                grooming = (60 + progressBonus).coerceAtMost(82)
                confidence = (64 + progressBonus).coerceAtMost(84)
                analysis = "Your self-reported properties indicates a strong starting platform. Overall skin rating is moderate; style exhibits classic modern tones. Attention to hair styling symmetry and lateral posture exercises will unleash significant upside."
                recs = "• Apply a tailored skincare checklist centering active serum repair.\n• Stretch pectorals daily to pull shoulder blades back into healthy natural alignment.\n• Experience with modern texturizing clays to frame facial length nicely."
                hair = "Modern textured crop with matte styling clay"
                skinRoutine = "Gentle cleanser, Niacinamide serum, Daily hyaluronic lotion, Broad spectrum SPF 30"
                colors = "Slate grey, Soft brown, Crisp white"
            }
        }

        return GlowUpProgress(
            dateLabel = "Day $dayNumber",
            overallScore = baseScore,
            skinClarityScore = skin,
            symmetryScore = symmetry,
            postureScore = posture,
            groomingScore = grooming,
            confidenceScore = confidence,
            analysisText = if (customPrompt.isNotEmpty()) "$analysis [Analyzing Note: \"$customPrompt\"]" else analysis,
            recommendations = recs,
            hairIdea = hair,
            skincareRoutine = skinRoutine,
            outfitColor = colors,
            presetType = presetName
        )
    }
}
