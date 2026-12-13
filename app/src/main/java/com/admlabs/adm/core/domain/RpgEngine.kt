package com.admlabs.adm.core.domain

import kotlin.math.min

/**
 * Pure RPG progression math, ranks, attributes, and ADM non-repetitive personality engine.
 */
object RpgEngine {

    fun xpForLevel(level: Int): Int {
        val l = level.coerceAtLeast(1)
        return 100 + (l - 1) * 60 + (l - 1) * (l - 1) * 15
    }

    fun rankForLevel(level: Int): String = when {
        level <= 4 -> "NPC de Tutorial"
        level <= 9 -> "Aventureiro Macio"
        level <= 19 -> "Farmador de Aura"
        level <= 29 -> "Sigma das Quests"
        level <= 39 -> "Chad Lendário"
        else -> "GOAT Imortal"
    }

    fun titleForLevel(level: Int): String = when {
        level <= 4 -> "Recruta do Lobby"
        level <= 9 -> "Caçador de Dailies"
        level <= 19 -> "Mestre da Organização"
        level <= 29 -> "Destruidor de Boss"
        level <= 39 -> "Lenda Cuiúdo"
        else -> "Soberano do Tempo"
    }

    data class LevelProgress(
        val level: Int,
        val currentLevelXp: Int,
        val xpToNextLevel: Int,
        val progressFraction: Float
    )

    fun computeLevelProgress(totalXp: Int): LevelProgress {
        var lvl = 1
        var remaining = totalXp.coerceAtLeast(0)
        while (lvl < 50) {
            val needed = xpForLevel(lvl)
            if (remaining < needed) {
                return LevelProgress(lvl, remaining, needed, remaining.toFloat() / needed.toFloat())
            }
            remaining -= needed
            lvl++
        }
        val cap = xpForLevel(50)
        return LevelProgress(50, remaining.coerceAtMost(cap), cap, 1f)
    }

    fun calculateQuestReward(
        baseXp: Int,
        baseCoins: Int,
        streakDays: Int,
        xpBoostActive: Boolean,
        goldBoostActive: Boolean
    ): Pair<Int, Int> {
        val streakMult = min(1.0 + streakDays * 0.05, 1.50)
        val xpMult = if (xpBoostActive) 1.50 else 1.0
        val goldMult = if (goldBoostActive) 1.20 else 1.0
        val finalXp = (baseXp * streakMult * xpMult).toInt()
        val finalCoins = (baseCoins * goldMult).toInt()
        return finalXp to finalCoins
    }

    fun defaultsForDifficulty(difficulty: String): Pair<Int, Int> = when (difficulty.uppercase()) {
        "FÁCIL", "FACIL" -> 50 to 15
        "MÉDIA", "MEDIA" -> 100 to 35
        "DIFÍCIL", "DIFICIL" -> 200 to 75
        "ÉPICA", "EPICA" -> 400 to 160
        "BOSS" -> 800 to 350
        else -> 100 to 35
    }
}

enum class AdmDialogContext {
    WELCOME, QUEST_DONE, OVERDUE_L1, OVERDUE_L2, OVERDUE_L3, OVERDUE_L4, OVERDUE_L5,
    FOCUS_BOSS, LEVEL_UP, PROCRASTINATION,
    EQUIP_RARE, SHOP_BUY, EGG_HATCH, PET_FEED, PET_EVOLVE
}

object AdmPersonality {
    private val recentByContext = mutableMapOf<AdmDialogContext, ArrayDeque<Int>>()

    private val lines: Map<AdmDialogContext, List<String>> = mapOf(
        AdmDialogContext.WELCOME to listOf(
            "Bom dia, NPC. A quest já está disponível — sai do lobby e vem farmar XP.",
            "Nova daily na tela, zero jogo macio hoje. Bora subir essa aura!",
            "ADM online: hora de transformar side quest em build lendária."
        ),
        AdmDialogContext.QUEST_DONE to listOf(
            "AÍ SIM, CHAD! Aura subindo e build ficando Cuiúdo.",
            "Clutch absurdo! Você moggou a lista inteira sem dar desculpa.",
            "Buff de disciplina ativo — continua o farm que o level up vem!",
            "Mais uma vitória limpa. Oficialmente saindo do modo NPC."
        ),
        AdmDialogContext.OVERDUE_L1 to listOf(
            "Ei, essa quest tá te esperando sair do AFK.",
            "Lembrete leve do ADM: não deixa a daily esfriar no lobby."
        ),
        AdmDialogContext.OVERDUE_L2 to listOf(
            "Tu tá farmando desculpa ou vai fechar essa quest?",
            "Tarefa atrasada? Pequeno skill issue, mas dá pra resolver agora."
        ),
        AdmDialogContext.OVERDUE_L3 to listOf(
            "Cuidado: procrastinar aplica nerf direto no teu streak.",
            "Papinho de betinha não fecha quest. Ativa o modo Sigma e resolve!"
        ),
        AdmDialogContext.OVERDUE_L4 to listOf(
            "Boss acumulado na fila! Precisamos de um clutch agora mesmo.",
            "Tua aura tá caindo porque essa side quest travou o progresso."
        ),
        AdmDialogContext.OVERDUE_L5 to listOf(
            "MODO EMERGÊNCIA: meu querido, o jogador entrou em modo AFK! Volta pro jogo e vira Chad!",
            "Último aviso do ADM: vai moggar o dia ou ficar preso no tutorial?"
        ),
        AdmDialogContext.FOCUS_BOSS to listOf(
            "Modo Boss ligado: foco total, celular virado e zero desculpa.",
            "Espada na mão! Derruba esse boss antes do cronômetro zerar.",
            "Timer rodando. Agora é gameplay de GOAT."
        ),
        AdmDialogContext.LEVEL_UP to listOf(
            "LEVEL UP! ADM detectou um buff lendário na tua aura, Cuiúdo!",
            "Evolução garantida! Stats buffados e novas recompensas liberadas.",
            "Subiu de nível! Ninguém segura esse Chad farmando vida real."
        ),
        AdmDialogContext.PROCRASTINATION to listOf(
            "20 min travado no lobby? Quebra a quest em 1 passo de 5 minutos e vai!",
            "Scroll infinito é nerf voluntário. Volta pro farm que o XP não cai do céu."
        ),
        AdmDialogContext.EQUIP_RARE to listOf(
            "MEU DEUS, JOGADOR! Equipou essa relíquia e a aura foi de NPC pra Boss de raid!",
            "Build atualizada! O boneco finalmente saiu do tutorial KKKKK.",
            "Drop absurdo no inventário! Só não vale ficar AFK admirando a armadura."
        ),
        AdmDialogContext.SHOP_BUY to listOf(
            "Gold bem gasto, zero arrependimento! Inventário ficando puro meta.",
            "Passou o ouro sem dó! Investimento pesado na tua gameplay."
        ),
        AdmDialogContext.EGG_HATCH to listOf(
            "Casca rachou! Novo squad member desbloqueado — RNG sorriu hoje!",
            "Olha quem saiu do ovo! Trata direito que esse pet vai carregar teu farm.",
            "Hatch abençoado pelo ADM! Saiu pronto pra moggar as dailies."
        ),
        AdmDialogContext.PET_FEED to listOf(
            "Olha o cria sendo alimentado. Esse pet tá recebendo tratamento melhor que o jogador KKKKK.",
            "Lanche tático entregue! Buchin cheio e barra de XP do pet subindo no talo."
        ),
        AdmDialogContext.PET_EVOLVE to listOf(
            "EVOLUIU! Teu mascote deu diff em metade do servidor. Respeita o hype!",
            "Forma nova liberada! Do ovo humilde pra lenda — pura disciplina."
        )
    )

    fun nextLine(context: AdmDialogContext): String {
        val pool = lines[context].orEmpty()
        if (pool.isEmpty()) return "ADM online. Bora farmar XP!"
        val recent = recentByContext.getOrPut(context) { ArrayDeque() }
        val candidates = pool.indices.filterNot { it in recent }.ifEmpty {
            recent.clear()
            pool.indices.toList()
        }
        val chosen = candidates.random()
        recent.addLast(chosen)
        while (recent.size > (pool.size - 1).coerceAtLeast(1).coerceAtMost(5)) {
            recent.removeFirst()
        }
        return pool[chosen]
    }

    fun overdueContextForAttempts(attempts: Int): AdmDialogContext = when (attempts.coerceIn(1, 5)) {
        1 -> AdmDialogContext.OVERDUE_L1
        2 -> AdmDialogContext.OVERDUE_L2
        3 -> AdmDialogContext.OVERDUE_L3
        4 -> AdmDialogContext.OVERDUE_L4
        else -> AdmDialogContext.OVERDUE_L5
    }
}
