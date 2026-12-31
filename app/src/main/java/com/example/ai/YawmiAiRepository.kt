package com.example.ai

import kotlinx.coroutines.delay

data class AiChatMessage(
    val id: Long,
    val isUser: Boolean,
    val text: String,
    val isPlaceholder: Boolean = false
)

data class AiReply(
    val text: String,
    val isPlaceholder: Boolean
)

/**
 * Abstraction for Yawmi AI Q&A assistant.
 * Connect a Firebase AI Logic (Gemini) implementation here once Firebase is enabled.
 */
interface YawmiAiRepository {
    val isLiveModelConnected: Boolean
    suspend fun ask(question: String, languageCode: String, dailyContextSummary: String): AiReply
}

/**
 * Clearly labeled placeholder implementation used while Firebase AI Logic is not yet enabled.
 * Never embeds API keys or makes direct REST calls.
 */
class PlaceholderYawmiAiRepository : YawmiAiRepository {
    override val isLiveModelConnected: Boolean = false

    override suspend fun ask(
        question: String,
        languageCode: String,
        dailyContextSummary: String
    ): AiReply {
        delay(450)
        val trimmed = question.trim()
        val reply = when (languageCode.lowercase()) {
            "fr" -> "[Réponse de démonstration — Firebase AI Logic requis]\n\n" +
                "Question reçue : « $trimmed »\n\n" +
                "Astuce de démonstration : découpez votre objectif en une petite tâche réalisable en 15 minutes aujourd'hui. " +
                "Contexte local : $dailyContextSummary\n\n" +
                "Activez Firebase AI Logic pour recevoir de vraies réponses intelligentes Gemini en temps réel."
            "en" -> "[Sample response — Firebase AI Logic required]\n\n" +
                "Received question: \"$trimmed\"\n\n" +
                "Sample tip: break your goal into one focused 15-minute step you can finish today. " +
                "Local context: $dailyContextSummary\n\n" +
                "Enable Firebase AI Logic to connect Yawmi AI to live Gemini answers."
            "es" -> "[Respuesta de muestra — se requiere Firebase AI Logic]\n\n" +
                "Pregunta recibida: «$trimmed»\n\n" +
                "Consejo de muestra: divide tu meta en un paso concreto de 15 minutos para hoy. " +
                "Contexto local: $dailyContextSummary\n\n" +
                "Activa Firebase AI Logic para recibir respuestas reales de Gemini."
            else -> "[رد تجريبي توضيحي — يتطلب تفعيل Firebase AI Logic]\n\n" +
                "سؤالك: «$trimmed»\n\n" +
                "نصيحة تجريبية: قسّم هدفك إلى خطوة بسيطة مدتها 15 دقيقة يمكنك إنجازها اليوم بهدوء. " +
                "ملخصك المحلي: $dailyContextSummary\n\n" +
                "لتفعيل الإجابات الذكية الحقيقية عبر Gemini، يمكنك تفعيل Firebase AI Logic."
        }
        return AiReply(text = reply, isPlaceholder = true)
    }
}
