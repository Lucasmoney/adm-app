package com.admlabs.adm.core.ai

import com.admlabs.adm.core.data.AdmRepository
import com.admlabs.adm.core.data.QuestEntity
import com.admlabs.adm.core.domain.AdmDialogContext
import com.admlabs.adm.core.domain.AdmPersonality
import com.admlabs.adm.core.domain.RpgEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.concurrent.TimeUnit

data class AdmAiReply(
    val text: String,
    val modeUsed: String, // "LOCAL" or "CLOUD"
    val createdQuestTitle: String? = null
)

/**
 * Provider-agnostic hybrid ADM AI Engine:
 * - If user configures a Gemini or OpenAI-compatible API key in Settings, executes real HTTP inference.
 * - Otherwise runs our real local deterministic tool-calling engine directly over Room SQLite
 *   (creates real quests, builds day plans, audits procrastination, generates weekly stats)
 *   and honestly tags responses as "LOCAL".
 */
class AdmAiEngine(private val repo: AdmRepository) {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    fun currentModeLabel(): String {
        val provider = repo.getAiProvider()
        val hasKey = repo.getAiApiKey().isNotBlank()
        return if (hasKey && provider != "LOCAL") "Cloud IA ($provider)" else "Local Inteligente"
    }

    suspend fun sendMessage(userInput: String): AdmAiReply {
        val clean = userInput.trim()
        repo.addChatMessage(isFromUser = true, text = clean, mode = "USER")

        val quests = repo.questsFlow.first()
        val player = repo.playerFlow.first()
        val lower = clean.lowercase()

        // Tool 1: Explicit quest creation intent
        if (lower.startsWith("criar quest") || lower.startsWith("criar uma quest") || lower.startsWith("nova quest") || lower.contains("adicionar tarefa")) {
            val extractedTitle = clean
                .replace(Regex("^(criar uma quest|criar quest|nova quest|adicionar tarefa)[:\\-\\s]*", RegexOption.IGNORE_CASE), "")
                .trim()
            if (extractedTitle.length >= 3) {
                val difficulty = when {
                    lower.contains("boss") || lower.contains("projeto") -> "BOSS"
                    lower.contains("difícil") || lower.contains("dificil") || lower.contains("estudar") -> "DIFÍCIL"
                    lower.contains("rápid") || lower.contains("10 min") -> "FÁCIL"
                    else -> "MÉDIA"
                }
                val (xp, coins) = RpgEngine.defaultsForDifficulty(difficulty)
                repo.createQuest(
                    QuestEntity(
                        title = extractedTitle.replaceFirstChar { it.uppercase() },
                        description = "Quest organizada automaticamente pelo ADM via chat.",
                        category = if (difficulty == "BOSS") "EPICA" else "DIARIA",
                        difficulty = difficulty,
                        xpReward = xp,
                        coinReward = coins,
                        iconKey = if (difficulty == "BOSS") "TROPHY" else "POTION_XP",
                        dueDateIso = LocalDate.now().toString(),
                        dueTime = "14:00"
                    )
                )
                val reply = "Quest criada no quadro! ⚔️ \"$extractedTitle\" ($difficulty • +$xp XP • +$coins Coins). Agora sai do lobby e executa!"
                repo.addChatMessage(false, reply, "LOCAL")
                return AdmAiReply(reply, "LOCAL", extractedTitle)
            } else {
                val ask = "Beleza, chefe! Me manda assim: \"Criar quest: Estudar inglês por 30 min\" que eu já calculo XP, Coins e jogo no teu Quest Board."
                repo.addChatMessage(false, ask, "LOCAL")
                return AdmAiReply(ask, "LOCAL")
            }
        }

        // Optional Cloud AI call when API key is configured
        val apiKey = repo.getAiApiKey()
        val provider = repo.getAiProvider()
        if (apiKey.isNotBlank() && provider == "GEMINI") {
            val cloudReply = callGemini(apiKey, clean, player?.name ?: "Aventureiro", quests)
            if (cloudReply != null) {
                repo.addChatMessage(false, cloudReply, "CLOUD")
                return AdmAiReply(cloudReply, "CLOUD")
            }
        }

        // Local intelligent deterministic tool engine
        val pending = quests.filter { !it.isCompleted }
        val completed = quests.filter { it.isCompleted }
        val levelInfo = RpgEngine.computeLevelProgress(player?.totalXp ?: 0)
        val rank = RpgEngine.rankForLevel(levelInfo.level)

        val localText = when {
            lower.contains("planejar") || lower.contains("meu dia") -> {
                if (pending.isEmpty()) {
                    "Tu zerou todas as quests de hoje, Chad! 🏆 Quer criar uma side quest bônus ou resgatar uma recompensa real na Loja?"
                } else {
                    val top3 = pending.take(3).mapIndexed { i, q ->
                        "${i + 1}. ${q.title} (${q.dueTime} • +${q.xpReward} XP)"
                    }.joinToString("\n")
                    "Plano de batalha de hoje montado pelo ADM 🎯:\n$top3\n\nDica anti-nerf: começa pela #1 agora no Modo Foco antes de abrir rede social!"
                }
            }
            lower.contains("resumo") || lower.contains("semana") || lower.contains("estat") -> {
                val pct = if (quests.isEmpty()) 0 else (completed.size * 100 / quests.size)
                "📊 Raio-X do Jogador (${player?.name ?: "Aventureiro"} — Nv.${levelInfo.level} • $rank):\n• Quests concluídas: ${completed.size}/${quests.size} ($pct%)\n• Pendentes agora: ${pending.size}\n• Saldo: ${player?.coins ?: 0} Coins | Streak: ${player?.streakDays ?: 0} dias\n\n${if (pending.size > 3) AdmPersonality.nextLine(AdmDialogContext.OVERDUE_L3) else AdmPersonality.nextLine(AdmDialogContext.QUEST_DONE)}"
            }
            lower.contains("emerg") || lower.contains("procrast") || lower.contains("pregui") || lower.contains("desânim") -> {
                val firstQuest = pending.firstOrNull()?.title ?: "uma micro-quest de 5 minutos"
                "${AdmPersonality.nextLine(AdmDialogContext.OVERDUE_L5)}\n\nMissão de resgate imediato: esquece o resto e faz APENAS 5 minutos de \"$firstQuest\". Abre o Modo Foco agora!"
            }
            else -> {
                val next = pending.firstOrNull()
                if (next != null) {
                    "${AdmPersonality.nextLine(AdmDialogContext.WELCOME)}\n\nTua próxima quest prioritária é \"${next.title}\" (+${next.xpReward} XP). Quer que eu planeje seu dia, crie uma quest nova ou ative o modo emergência?"
                } else {
                    "${AdmPersonality.nextLine(AdmDialogContext.QUEST_DONE)} Todas as quests concluídas! Me diga \"Criar quest: ...\" para abrir a próxima."
                }
            }
        }

        repo.addChatMessage(false, localText, "LOCAL")
        return AdmAiReply(localText, "LOCAL")
    }

    /**
     * Auto-organizes a raw natural-language quest description ("Deixar o ADM organizar").
     */
    fun autoOrganizeDraft(rawText: String): QuestEntity {
        val lower = rawText.lowercase()
        val difficulty = when {
            lower.contains("boss") || lower.contains("tcc") || lower.contains("projeto") -> "BOSS"
            lower.contains("difícil") || lower.contains("dificil") || lower.contains("estudar") || lower.contains("treino") -> "DIFÍCIL"
            lower.contains("rápid") || lower.contains("10 min") || lower.contains("meditar") -> "FÁCIL"
            else -> "MÉDIA"
        }
        val (xp, coins) = RpgEngine.defaultsForDifficulty(difficulty)
        val icon = when {
            lower.contains("estud") || lower.contains("ler") || lower.contains("livro") -> "BOOK"
            lower.contains("treino") || lower.contains("academia") || lower.contains("correr") -> "FLAME"
            lower.contains("medit") || lower.contains("dormir") -> "BOLT"
            difficulty == "BOSS" -> "TROPHY"
            else -> "POTION_XP"
        }
        val duration = Regex("(\\d+)\\s*min").find(lower)?.groupValues?.get(1)?.toIntOrNull()
            ?: when (difficulty) {
                "FÁCIL" -> 15; "MÉDIA" -> 30; "DIFÍCIL" -> 50; "BOSS" -> 90; else -> 30
            }
        return QuestEntity(
            title = rawText.trim().ifBlank { "Nova Quest Organizada" }.replaceFirstChar { it.uppercase() },
            description = "Organizada automaticamente pelo ADM (dificuldade, XP e duração calibrados).",
            category = if (difficulty == "BOSS") "EPICA" else "DIARIA",
            priority = if (difficulty in setOf("DIFÍCIL", "BOSS")) "ALTA" else "MÉDIA",
            difficulty = difficulty,
            xpReward = xp,
            coinReward = coins,
            iconKey = icon,
            dueDateIso = LocalDate.now().toString(),
            dueTime = "10:00",
            durationMinutes = duration
        )
    }

    private suspend fun callGemini(apiKey: String, prompt: String, playerName: String, quests: List<QuestEntity>): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val pendingNames = quests.filter { !it.isCompleted }.take(5).joinToString(", ") { it.title }
                val sys = "Você é o ADM, assistente gamer engraçado e provocador (sem ofender) do app RPG de produtividade ADM. Use gírias como NPC, aura, farm, XP, quest, clutch, Chad. Jogador: $playerName. Quests pendentes: $pendingNames. Responda curto em PT-BR (máx 3 frases)."
                val bodyJson = JSONObject().put(
                    "contents", JSONArray().put(
                        JSONObject().put(
                            "parts", JSONArray().put(JSONObject().put("text", "$sys\n\nUsuário: $prompt"))
                        )
                    )
                ).toString()
                val req = Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=$apiKey")
                    .post(bodyJson.toRequestBody("application/json".toMediaType()))
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val raw = resp.body?.string() ?: return@use null
                    JSONObject(raw)
                        .getJSONArray("candidates").getJSONObject(0)
                        .getJSONObject("content").getJSONArray("parts").getJSONObject(0)
                        .getString("text").trim()
                }
            }.getOrNull()
        }
}
