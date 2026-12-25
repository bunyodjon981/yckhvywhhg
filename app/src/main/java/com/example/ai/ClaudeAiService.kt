package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.MessageDoc
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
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

private const val TAG = "AlderAiService"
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

class ClaudeAiService {
    private val titleModel by lazy {
        Firebase.ai.generativeModel(
            modelName = AlderModelOption.SPARK.backendModelId,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
                maxOutputTokens = 64
            },
            systemInstruction = content {
                text("Foydalanuvchi xabari uchun 2–5 so'zli qisqa, aniq suhbat sarlavhasini xuddi shu tilda qaytaring. Qo'shtirnoq, nuqta yoki qo'shimcha izoh yozmang.")
            }
        )
    }

    private fun buildSystemPrompt(
        modelOption: AlderModelOption,
        style: ResponseStyleOption,
        extendedThinking: Boolean,
        customInstructions: String,
        projectInstructions: String
    ): String = buildString {
        appendLine(modelOption.specializedInstruction)
        appendLine("Sizning nomingiz: ${modelOption.displayName} (Alder agent oilasi).")
        appendLine("Foydalanuvchi qaysi tilda yozsa, o'sha tilda (asosan o'zbek tilida) tabiiy va ravon javob bering.")
        appendLine("Javoblaringizda aniq Markdown tuzilmasidan foydalaning: sarlavhalar, ro'yxatlar, muhim joylarda qalin shrift va kodlar uchun til ko'rsatilgan kod bloklari (```kotlin, ```python, ```html va h.k.).")
        appendLine("Uslub ko'rsatmasi: ${style.instruction}")
        if (extendedThinking || modelOption == AlderModelOption.PRIME) {
            appendLine()
            appendLine("Fikrlash rejimi yoqilgan:")
            appendLine("Javobni boshlashdan oldin <thinking> va </thinking> teglari ichida muammoni bosqichma-bosqich qisqa va mantiqiy tahlil qiling. So'ngra </thinking> dan keyin foydalanuvchiga yakuniy, aniq javobni yozing.")
        }
        if (projectInstructions.isNotBlank()) {
            appendLine()
            appendLine("Loyiha bo'yicha maxsus ko'rsatma:")
            appendLine(projectInstructions.trim())
        }
        if (customInstructions.isNotBlank()) {
            appendLine()
            appendLine("Foydalanuvchining shaxsiy ko'rsatmalari:")
            appendLine(customInstructions.trim())
        }
    }

    private fun createModel(
        backendModelName: String,
        level: ThinkingLevel,
        systemPrompt: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = backendModelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content {
            text(systemPrompt)
        }
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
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
        fallback: GenerativeModel?,
        block: suspend (GenerativeModel) -> T
    ): T {
        if (fallback == null) {
            return withTimeout(FALLBACK_TIMEOUT_MS) { block(primary) }
        }
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamReply(
        modelOption: AlderModelOption,
        historyMessages: List<MessageDoc>,
        userPrompt: String,
        attachedBitmap: Bitmap?,
        style: ResponseStyleOption,
        extendedThinking: Boolean,
        customInstructions: String,
        projectInstructions: String,
        onChunk: (accumulatedText: String) -> Unit
    ): String {
        val systemPrompt = buildSystemPrompt(
            modelOption = modelOption,
            style = style,
            extendedThinking = extendedThinking,
            customInstructions = customInstructions,
            projectInstructions = projectInstructions
        )
        val primaryModel = createModel(
            backendModelName = modelOption.backendModelId,
            level = modelOption.thinkingLevel,
            systemPrompt = systemPrompt
        )
        val fallbackModel = if (modelOption.needsFallback) {
            createModel(
                backendModelName = AlderModelOption.SPARK.backendModelId,
                level = ThinkingLevel.MINIMAL,
                systemPrompt = systemPrompt
            )
        } else {
            null
        }

        val chatHistory: List<Content> = historyMessages
            .filter { !it.errorFlag && it.content.isNotBlank() }
            .takeLast(24)
            .map { msg ->
                content(role = if (msg.role == "user") "user" else "model") {
                    text(msg.content)
                }
            }

        val userContent = content("user") {
            if (attachedBitmap != null) {
                image(attachedBitmap)
            }
            text(userPrompt.ifBlank { "Ushbu rasmni tahlil qilib, batafsil tushuntirib ber." })
        }

        return runWithFallback(primaryModel, fallbackModel) { model ->
            val chat = model.startChat(history = chatHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun generateTitle(firstUserMessage: String): String? {
        return try {
            withTimeout(10_000L) {
                val response = titleModel.generateContent(firstUserMessage.take(300))
                response.text
                    ?.replace("\"", "")
                    ?.replace("*", "")
                    ?.trim()
                    ?.take(48)
                    ?.takeIf { it.isNotBlank() }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Auto-title generation failed", e)
            null
        }
    }
}
