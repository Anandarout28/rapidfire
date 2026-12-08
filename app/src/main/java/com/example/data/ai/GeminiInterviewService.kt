package com.example.data.ai

import android.util.Log
import com.example.data.model.AppLanguage
import com.example.data.model.Category
import com.example.data.model.QuestionDifficulty
import com.example.data.model.QuestionItem
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "GeminiInterviewService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class GeminiInterviewService {

    private val questionListSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "categoryId" to Schema.string(description = "Exact category id from the provided list"),
                        "categoryName" to Schema.string(description = "Display name of the category"),
                        "questionText" to Schema.string(description = "Natural, conversational, open-ended podcast question with no multiple choice"),
                        "difficulty" to Schema.enumeration(
                            values = listOf("QUICK_FIRE", "DEEP_DIVE"),
                            description = "QUICK_FIRE for crisp spontaneous prompts, DEEP_DIVE for thoughtful reflections"
                        )
                    )
                ),
                description = "List of unique, non-repetitive rapid-fire interview questions"
            )
        )
    )

    private val followUpSchema = Schema.obj(
        properties = mapOf(
            "followUpQuestion" to Schema.string(
                description = "One natural, optional, non-judgmental podcast host follow-up question tailored to the guest's answer"
            )
        )
    )

    private val hostSystemInstruction = content {
        text(
            """
            You are the charismatic, curious host of RapidFire, a late-night podcast studio interview show.
            Core rules:
            1. There are NO right or wrong answers, and NO trivia/knowledge quiz questions.
            2. NEVER output multiple-choice options or suggest answers inside the question.
            3. Ask personal, opinion-based, comparison, unusual/unexpected, or thought-provoking questions.
            4. Political questions must remain strictly neutral and open to diverse perspectives.
            5. Keep phrasing conversational, natural, and vivid—like a real podcast interview.
            6. Strictly follow the requested language:
               - English: crisp, modern conversational English.
               - Hindi: natural conversational Hindi in Devanagari script.
               - Odia: natural conversational Odia in Odia script.
               - Hinglish: natural Indian Hinglish in Latin script (e.g. "Agar aapko ek din ke liye...", "Dhoni ya Kohli — kisko pick karoge?").
            """.trimIndent()
        )
    }

    private fun createQuestionModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = questionListSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = hostSystemInstruction
        )

    private fun createFollowUpModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = followUpSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = hostSystemInstruction
        )

    private val primaryQuestionModel by lazy {
        createQuestionModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackQuestionModel by lazy {
        createQuestionModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val primaryFollowUpModel by lazy {
        createFollowUpModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackFollowUpModel by lazy {
        createFollowUpModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateQuestions(
        categories: List<Category>,
        count: Int,
        difficulty: QuestionDifficulty,
        language: AppLanguage,
        avoidQuestions: List<String>
    ): List<QuestionItem> {
        val catDescriptions = categories.joinToString("\n") {
            "- id=\"${it.id}\", name=\"${it.name}\" (${it.subtitle})"
        }
        val diffPrompt = when (difficulty) {
            QuestionDifficulty.QUICK_FIRE -> "All questions must be QUICK_FIRE: punchy, spontaneous, 1-sentence prompts."
            QuestionDifficulty.DEEP_DIVE -> "All questions must be DEEP_DIVE: open-ended, reflective, thought-provoking prompts."
            QuestionDifficulty.MIXED -> "Mix QUICK_FIRE and DEEP_DIVE questions roughly evenly."
        }
        val avoidList = if (avoidQuestions.isEmpty()) {
            "None"
        } else {
            avoidQuestions.takeLast(20).joinToString(" | ")
        }

        val prompt = """
            Generate exactly $count fresh, entertaining RapidFire interview questions.
            Language: ${language.displayName}
            Difficulty requirement: $diffPrompt
            
            Allowed Categories (distribute questions across these):
            $catDescriptions
            
            Include a creative mix of:
            - Personal preference questions
            - Comparison / "This or That & why" questions
            - Honest opinion questions
            - Unusual, surprising, or unexpected questions
            - Thought-provoking questions
            
            Do NOT repeat or closely paraphrase any of these already-used questions:
            $avoidList
        """.trimIndent()

        val jsonString = runWithFallback(primaryQuestionModel, fallbackQuestionModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Gemini returned an empty response.")
        }

        val root = JSONObject(jsonString)
        val array = root.getJSONArray("questions")
        val validCategoryMap = categories.associateBy { it.id }

        val parsed = mutableListOf<QuestionItem>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val rawCatId = obj.optString("categoryId")
            val matchedCategory = validCategoryMap[rawCatId] ?: categories.first()
            val text = obj.optString("questionText").trim()
            if (text.isBlank()) continue
            val diff = when (obj.optString("difficulty")) {
                "DEEP_DIVE" -> QuestionDifficulty.DEEP_DIVE
                else -> QuestionDifficulty.QUICK_FIRE
            }
            parsed.add(
                QuestionItem(
                    id = "ai_${UUID.randomUUID()}",
                    categoryId = matchedCategory.id,
                    categoryName = matchedCategory.name,
                    text = text,
                    difficulty = diff,
                    isAiGenerated = true,
                    language = language
                )
            )
        }
        if (parsed.isEmpty()) {
            throw IllegalStateException("No questions could be parsed from AI response.")
        }
        return parsed
    }

    suspend fun generateFollowUp(
        questionText: String,
        userAnswer: String,
        categoryName: String,
        language: AppLanguage
    ): String {
        val prompt = """
            Category: $categoryName
            Language: ${language.displayName}
            Original Interview Question: "$questionText"
            Guest's Answer: "$userAnswer"
            
            Generate ONE warm, intriguing, non-judgmental follow-up question in ${language.displayName} that digs deeper into why they feel that way without forcing any specific opinion or scoring their answer.
        """.trimIndent()

        val jsonString = runWithFallback(primaryFollowUpModel, fallbackFollowUpModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Gemini returned an empty follow-up response.")
        }

        val root = JSONObject(jsonString)
        val followUp = root.optString("followUpQuestion").trim()
        if (followUp.isBlank()) {
            throw IllegalStateException("Empty follow-up question received.")
        }
        return followUp
    }
}
