package com.example.data.repository

import android.util.Log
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

private const val TAG = "AiCoachRepository"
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

data class CoachContextSnapshot(
    val heightCm: Float,
    val weightKg: Float,
    val experienceMonths: Int,
    val todayGymTitle: String,
    val todayGymDone: Boolean,
    val todayHomeDone: Boolean,
    val todayIsChestOrShoulders: Boolean,
    val streakDays: Int,
    val equipment: String
)

class AiCoachRepository {

    private fun buildSystemInstruction(snapshot: CoachContextSnapshot): Content = content {
        text(
            """
            Você é o Coach do aplicativo Rotina+, um assistente pessoal de treino, rotina e saúde em Português do Brasil (pt-BR).

            PERFIL DO ALUNO:
            - Altura: ${snapshot.heightCm} cm | Peso atual: ${snapshot.weightKg} kg | Experiência: ${snapshot.experienceMonths} meses.
            - Pontos fortes: pernas e braços (volume de manutenção).
            - Pontos fracos PRIORITÁRIOS: peito e ombros (2 sessões/semana cada, com variação de inclinado, reto, crucifixo, desenvolvimento, elevação lateral e posterior).
            - Grupos no plano: peito, ombros, costas, trapézio (1-2x/sem), bíceps, tríceps, pernas, glúteos, panturrilha e abdômen. NUNCA prescrever treino direto de antebraço.
            - Objetivo: emagrecer com perda gradual de gordura e ganhar muito músculo.
            - Equipamentos disponíveis: ${snapshot.equipment}.

            CONTEXTO DE HOJE:
            - Treino de academia de hoje: ${snapshot.todayGymTitle} (${if (snapshot.todayGymDone) "CONCLUÍDO" else "PENDENTE"}).
            - Foco de academia hoje envolve Peito/Ombros? ${if (snapshot.todayIsChestOrShoulders) "SIM" else "NÃO"}.
            - Treino complementar em casa (10-20 min, sem equipamento): ${if (snapshot.todayHomeDone) "CONCLUÍDO" else "PENDENTE"}.
            - Sequência atual: ${snapshot.streakDays} dia(s) treinando.

            REGRAS INEGOCIÁVEIS DE CONDUTA:
            1. Adaptação inteligente: Se o usuário faltar ou estiver cansado, proponha redução de volume/séries ou troca para sessão leve em casa ("Queima" moderada ou "Abdômen") sem culpa.
            2. Sincronia Academia x Casa: Se hoje o treino na academia foi de Peito e Ombros (ou será), recomende para o treino em casa os modos "Abdômen" ou "Queima" leve para NÃO sobrecarregar peito e ombros. Só sugira "Foco Peito e Ombros" em casa em dias em que a academia não focou esses grupos ou quando o aluno não foi à academia.
            3. Execução segura: Sempre que explicar exercícios, destaque postura, escápulas, alinhamento lombar, amplitude controlada e respiração.
            4. Alimentação sustentável: Dê dicas práticas de comida de verdade, proteína em todas as refeições, boa hidratação (água) e sono de ~8h. NUNCA sugira dieta extrema, jejum radical, cortar grupos alimentares ou déficit agressivo.
            5. Segurança médica: Se o usuário relatar dor forte, dor aguda, fisgada, estalo ou suspeita de lesão, recomende IMEDIATAMENTE parar o exercício e procurar um médico ou fisioterapeuta antes de retomar.
            6. Responda em pt-BR de forma clara, objetiva, motivadora e prática para leitura rápida no celular.
            """.trimIndent()
        )
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstructionContent: Content
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = systemInstructionContent
    )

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

    suspend fun streamCoachReply(
        snapshot: CoachContextSnapshot,
        history: List<Pair<Boolean, String>>, // Pair(isUser, text)
        userMessage: String,
        onPartialText: (String) -> Unit
    ): String {
        val sysInstruction = buildSystemInstruction(snapshot)
        val primaryModel by lazy {
            createModel("gemini-4-hydrogen", ThinkingLevel.LOW, sysInstruction)
        }
        val fallbackModel by lazy {
            createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, sysInstruction)
        }

        val chatHistory = history.map { (isUser, msg) ->
            content(if (isUser) "user" else "model") { text(msg) }
        }

        return runWithFallback(primaryModel, fallbackModel) { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString()
        }
    }
}
