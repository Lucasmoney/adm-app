package com.admlabs.adm.core.data

import android.content.Context
import com.admlabs.adm.core.domain.AdmDialogContext
import com.admlabs.adm.core.domain.AdmPersonality
import com.admlabs.adm.core.domain.RpgEngine
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Local-first single-source-of-truth repository coordinating Room SQLite, RPG progression,
 * shop/inventory economy, and secure local key storage for optional Cloud AI providers.
 */
class AdmRepository(
    private val dao: AdmDao,
    context: Context
) {
    private val securePrefs = context.getSharedPreferences("adm_secure_vault", Context.MODE_PRIVATE)

    val playerFlow: Flow<PlayerProfileEntity?> = dao.observePlayer()
    val questsFlow: Flow<List<QuestEntity>> = dao.observeQuests()
    val inventoryFlow: Flow<List<InventoryItemEntity>> = dao.observeInventory()
    val shopFlow: Flow<List<ShopItemEntity>> = dao.observeShop()
    val campaignsFlow: Flow<List<CampaignEntity>> = dao.observeCampaigns()
    val rewardsFlow: Flow<List<RealRewardEntity>> = dao.observeRealRewards()
    val chatFlow: Flow<List<ChatMessageEntity>> = dao.observeChat()
    val notificationsFlow: Flow<List<AdmNotificationEntity>> = dao.observeNotifications()
    val focusSessionsFlow: Flow<List<FocusSessionEntity>> = dao.observeFocusSessions()
    val integrationsFlow: Flow<List<IntegrationEntity>> = dao.observeIntegrations()

    fun getAiApiKey(): String = securePrefs.getString("ai_api_key", "") ?: ""
    fun getAiProvider(): String = securePrefs.getString("ai_provider", "LOCAL") ?: "LOCAL"
    fun getAiEndpoint(): String = securePrefs.getString("ai_endpoint", "") ?: ""

    fun saveAiConfig(provider: String, apiKey: String, endpoint: String) {
        securePrefs.edit()
            .putString("ai_provider", provider)
            .putString("ai_api_key", apiKey.trim())
            .putString("ai_endpoint", endpoint.trim())
            .apply()
    }

    suspend fun ensureSeeded() {
        if (dao.getPlayer() != null) return
        val today = LocalDate.now().toString()
        dao.upsertPlayer(PlayerProfileEntity())

        // Initial Quests mirroring REFERENCE_OFFICIAL.jpg (Estudar Kotlin, Ler um livro, Meditar, Exercício físico)
        listOf(
            QuestEntity(
                title = "Estudar Kotlin",
                description = "Revisar Jetpack Compose, State Hoisting e Coroutines por 45 minutos.",
                category = "DIARIA",
                priority = "ALTA",
                difficulty = "MÉDIA",
                xpReward = 100,
                coinReward = 50,
                iconKey = "POTION_XP",
                dueDateIso = today,
                dueTime = "09:00",
                durationMinutes = 45,
                subtasksCsv = "Ler documentação oficial;Implementar tela Compose;Rodar testes unitários"
            ),
            QuestEntity(
                title = "Ler um livro",
                description = "Leitura focada de 25 páginas sem distrações no celular.",
                category = "DIARIA",
                priority = "MÉDIA",
                difficulty = "MÉDIA",
                xpReward = 150,
                coinReward = 75,
                iconKey = "BOOK",
                dueDateIso = today,
                dueTime = "13:30",
                durationMinutes = 30,
                subtasksCsv = "Separar capítulo;Anotar 3 insights no caderno"
            ),
            QuestEntity(
                title = "Meditar por 10 min",
                description = "Respiração guiada para zerar ansiedade e recuperar energia.",
                category = "DIARIA",
                priority = "MÉDIA",
                difficulty = "FÁCIL",
                xpReward = 50,
                coinReward = 25,
                iconKey = "BOLT",
                dueDateIso = today,
                dueTime = "18:00",
                durationMinutes = 10
            ),
            QuestEntity(
                title = "Exercício físico",
                description = "Treino de força ou corrida de 40 minutos para buffar Energia.",
                category = "DIARIA",
                priority = "ALTA",
                difficulty = "MÉDIA",
                xpReward = 100,
                coinReward = 50,
                iconKey = "FLAME",
                dueDateIso = today,
                dueTime = "19:30",
                durationMinutes = 40
            ),
            QuestEntity(
                title = "Responder e-mails importantes",
                description = "Zerar caixa de entrada pendente antes do fim da tarde.",
                category = "SEMANAL",
                priority = "MÉDIA",
                difficulty = "FÁCIL",
                xpReward = 60,
                coinReward = 20,
                iconKey = "CALENDAR",
                dueDateIso = today,
                dueTime = "11:00",
                durationMinutes = 20,
                isCompleted = true,
                completedAtMs = System.currentTimeMillis() - 3_600_000L
            ),
            QuestEntity(
                title = "Derrotar o Boss: Entrega da Semana",
                description = "Finalizar o projeto principal sem procrastinar no modo foco.",
                category = "EPICA",
                priority = "ALTA",
                difficulty = "BOSS",
                xpReward = 800,
                coinReward = 350,
                iconKey = "TROPHY",
                dueDateIso = LocalDate.now().plusDays(2).toString(),
                dueTime = "16:00",
                durationMinutes = 90
            )
        ).forEach { dao.insertQuest(it) }

        // Inventory 9 slots mirroring REFERENCE_OFFICIAL.jpg (grid 3x3)
        listOf(
            InventoryItemEntity("potion_xp", "Poção de XP", "ITENS", "RARO", "Aumenta todo ganho de XP por 1 hora.", "+50% de XP por 1 hora", "POTION_XP", 23),
            InventoryItemEntity("bolt_energy", "Raio de Foco", "ITENS", "RARO", "Elimina penalidade de fadiga em sessões longas.", "+20% Energia em Foco", "BOLT", 12),
            InventoryItemEntity("star_streak", "Estrela de Streak", "ITENS", "EPICO", "Protege sua sequência contra 1 dia perdido.", "Salva Streak 1x", "STAR", 7),
            InventoryItemEntity("crown_aura", "Coroa de Aura", "EQUIPAMENTOS", "LENDARIO", "Símbolo de liderança dos Farmadores de Aura.", "+10% Carisma/Aura", "CROWN", 1, true),
            InventoryItemEntity("crystal_energy", "Cristal de Energia", "ITENS", "RARO", "Recarrega disposição para quests noturnas.", "+10% Energia", "DIAMOND", 3),
            InventoryItemEntity("book_wisdom", "Livro da Sabedoria", "EQUIPAMENTOS", "EPICO", "Tomos antigos que turbinam quests de estudo.", "+15% XP em Estudos", "BOOK", 1),
            InventoryItemEntity("sword_focus", "Espada de Foco", "EQUIPAMENTOS", "EPICO", "Lâmina forjada em sessões de Deep Work.", "+10% Atributo Foco", "SWORD", 1, true),
            InventoryItemEntity("shield_anti_proc", "Escudo Anti-AFK", "EQUIPAMENTOS", "RARO", "Bloqueia distrações e reduz nervosismo.", "Defesa contra Procrastinação", "SHIELD", 23),
            InventoryItemEntity("ring_clutch", "Anel do Clutch", "EQUIPAMENTOS", "LENDARIO", "Concede moedas extras em entregas no limite.", "+25% Coins em Clutch", "RING", 1),
            InventoryItemEntity("ach_org", "Mestre da Organização", "CONQUISTAS", "LENDARIO", "Concluiu 100+ quests mantendo consistência.", "Troféu Desbloqueado", "TROPHY", 1)
        ).forEach { dao.upsertInventoryItem(it) }

        // Shop Items mirroring REFERENCE_OFFICIAL.jpg + Game Systems catalog
        dao.insertShopItems(
            listOf(
                ShopItemEntity("potion_xp", "Poção de XP", "ITENS", "+50% por 1h", 100, "POTION_XP", "RARO"),
                ShopItemEntity("gold_bonus", "Bônus de Ouro", "BOOSTS", "+20% por 1h", 150, "STAR", "RARO"),
                ShopItemEntity("skin_adventurer", "Skin do Aventureiro", "VISUAL", "Visual exclusivo", 300, "HELMET", "EPICO"),
                ShopItemEntity("armor_violet", "Armadura Violeta", "VISUAL", "+5% XP Difícil", 450, "SHIELD", "EPICO"),
                ShopItemEntity("sword_focus", "Espada de Foco", "ITENS", "+10% Foco", 400, "SWORD", "EPICO"),
                ShopItemEntity("chest_legendary", "Baú Lendário", "BOOSTS", "Drop raro + 250 Coins", 650, "CHEST", "LENDARIO")
            )
        )

        // Campaigns
        dao.insertCampaigns(
            listOf(
                CampaignEntity(title = "Despertar do Lobby", description = "Domine sua rotina matinal e elimine o modo AFK.", bossName = "Rei do AFK", completedQuests = 4, totalQuests = 7, rewardXp = 600, rewardCoins = 250),
                CampaignEntity(title = "Forja da Disciplina", description = "Complete 7 dias seguidos sem quebrar o streak.", bossName = "Titã do Snooze", completedQuests = 3, totalQuests = 7, rewardXp = 1000, rewardCoins = 400),
                CampaignEntity(title = "Ascensão Cuiúdo", description = "Finalize um grande projeto com sessões de Boss Fight.", bossName = "Sombra da Distração", completedQuests = 2, totalQuests = 5, rewardXp = 1500, rewardCoins = 600)
            )
        )

        // Real-world Rewards
        listOf(
            RealRewardEntity(title = "Café Especial ou Snack", description = "Pausa merecida depois de farmar suas dailies.", costCoins = 150, iconKey = "GIFT"),
            RealRewardEntity(title = "1h de Jogo / Série sem Culpa", description = "Tempo livre desbloqueado com disciplina.", costCoins = 300, iconKey = "STAR"),
            RealRewardEntity(title = "Folga de Side Quest", description = "Pular 1 tarefa menor não-crítica hoje.", costCoins = 500, iconKey = "SHIELD"),
            RealRewardEntity(title = "Jantar / Treat Lendário", description = "Celebração especial de grande conquista.", costCoins = 1200, iconKey = "TROPHY")
        ).forEach { dao.upsertRealReward(it) }

        // Initial ADM Chat Messages mirroring REFERENCE_OFFICIAL.jpg
        dao.insertChatMessage(
            ChatMessageEntity(
                isFromUser = false,
                text = "Você está indo muito bem! Continue assim! 🚀 Se quiser, posso criar uma quest, planejar seu dia ou dar aquele choque de realidade anti-AFK.",
                aiMode = "LOCAL"
            )
        )
        dao.insertChatMessage(
            ChatMessageEntity(isFromUser = true, text = "Obrigado! 😊", aiMode = "LOCAL")
        )

        // Initial Notifications mirroring REFERENCE_OFFICIAL.jpg
        listOf(
            AdmNotificationEntity(title = "Nova conquista!", subtitle = "Mestre da Organização", timeAgo = "há 2 min", iconKey = "TROPHY"),
            AdmNotificationEntity(title = "Quest diária disponível!", subtitle = "Complete suas tarefas", timeAgo = "há 10 min", iconKey = "STAR"),
            AdmNotificationEntity(title = "Evento especial!", subtitle = "Semana da Produtividade", timeAgo = "há 1 h", iconKey = "GIFT")
        ).forEach { dao.insertNotification(it) }

        // Integrations Hub
        listOf(
            IntegrationEntity("android_notif", "Notificações Android & Cobrança", "Lembretes com botões Concluir / Adiar 15 min", "ATIVO", true),
            IntegrationEntity("voice_native", "Voz do ADM (STT / TTS Nativo)", "Reconhecimento de voz e fala em PT-BR no aparelho", "ATIVO", true),
            IntegrationEntity("local_audio", "Player Musical Local (Media3)", "Áudio ambiente de foco sem depender de streaming", "ATIVO", true),
            IntegrationEntity("youtube_links", "YouTube (Abertura Oficial)", "Abrir playlists de foco direto no app YouTube", "ATIVO", true),
            IntegrationEntity("ai_cloud", "Provedor IA Cloud (Gemini / OpenAI)", "Opcional — configure sua chave nas Configurações", "CONFIGURAR", false),
            IntegrationEntity("whatsapp_cloud", "WhatsApp Cloud API Oficial", "Cobrança proativa via Meta Business (requer token)", "CONFIGURAR", false),
            IntegrationEntity("google_calendar", "Google Calendar", "Sincronização bidirecional de agenda", "CONFIGURAR", false),
            IntegrationEntity("google_maps", "Google Maps (Expansão Futura)", "Quests por localização", "FUTURO", false),
            IntegrationEntity("smartwatch", "Smartwatch / Wear OS (Futuro)", "Alertas rápidos no pulso", "FUTURO", false)
        ).forEach { dao.upsertIntegration(it) }
    }

    suspend fun login(name: String, email: String) {
        val current = dao.getPlayer() ?: PlayerProfileEntity()
        dao.upsertPlayer(
            current.copy(
                name = name.ifBlank { current.name },
                email = email.ifBlank { current.email },
                isLoggedIn = true
            )
        )
    }

    suspend fun logout() {
        val current = dao.getPlayer() ?: return
        dao.upsertPlayer(current.copy(isLoggedIn = false))
    }

    suspend fun toggleQuestCompletion(quest: QuestEntity): String {
        val player = dao.getPlayer() ?: PlayerProfileEntity()
        val now = System.currentTimeMillis()
        val newCompleted = !quest.isCompleted
        dao.updateQuest(quest.copy(isCompleted = newCompleted, completedAtMs = if (newCompleted) now else null))

        return if (newCompleted) {
            val prevLevel = RpgEngine.computeLevelProgress(player.totalXp).level
            val (xpGain, coinGain) = RpgEngine.calculateQuestReward(
                baseXp = quest.xpReward,
                baseCoins = quest.coinReward,
                streakDays = player.streakDays,
                xpBoostActive = player.xpBoostUntilMs > now,
                goldBoostActive = player.goldBoostUntilMs > now
            )
            val newTotalXp = player.totalXp + xpGain
            val newLevel = RpgEngine.computeLevelProgress(newTotalXp).level
            dao.upsertPlayer(
                player.copy(
                    totalXp = newTotalXp,
                    coins = player.coins + coinGain,
                    attrDiscipline = player.attrDiscipline + 1,
                    attrAura = player.attrAura + if (quest.difficulty == "BOSS") 3 else 1
                )
            )
            if (newLevel > prevLevel) {
                val lvlMsg = AdmPersonality.nextLine(AdmDialogContext.LEVEL_UP)
                dao.insertNotification(
                    AdmNotificationEntity(
                        title = "Level Up! Nível $newLevel",
                        subtitle = lvlMsg,
                        timeAgo = "agora",
                        iconKey = "CROWN"
                    )
                )
                "Level Up Nv.$newLevel! +$xpGain XP • +$coinGain Coins — $lvlMsg"
            } else {
                val msg = AdmPersonality.nextLine(AdmDialogContext.QUEST_DONE)
                "+$xpGain XP • +$coinGain Coins! $msg"
            }
        } else {
            val reducedXp = (player.totalXp - quest.xpReward).coerceAtLeast(0)
            val reducedCoins = (player.coins - quest.coinReward).coerceAtLeast(0)
            dao.upsertPlayer(player.copy(totalXp = reducedXp, coins = reducedCoins))
            "Quest reaberta."
        }
    }

    suspend fun createQuest(quest: QuestEntity): Long {
        val id = dao.insertQuest(quest)
        dao.insertNotification(
            AdmNotificationEntity(
                title = "Nova Quest no Quadro!",
                subtitle = "${quest.title} (+${quest.xpReward} XP)",
                timeAgo = "agora",
                iconKey = quest.iconKey
            )
        )
        return id
    }

    suspend fun deleteQuest(quest: QuestEntity) = dao.deleteQuest(quest)

    suspend fun useOrEquipItem(item: InventoryItemEntity): String {
        val player = dao.getPlayer() ?: return "Perfil não encontrado."
        val now = System.currentTimeMillis()
        return when {
            item.category == "EQUIPAMENTOS" -> {
                val nextEquipped = !item.isEquipped
                dao.upsertInventoryItem(item.copy(isEquipped = nextEquipped))
                val updatedPlayer = when (item.iconKey) {
                    "SWORD" -> player.copy(equippedWeapon = if (nextEquipped) item.name else "Nenhuma")
                    "CROWN", "RING" -> player.copy(equippedAccessory = if (nextEquipped) item.name else "Nenhum")
                    else -> player.copy(equippedArmor = if (nextEquipped) item.name else "Túnica Básica")
                }
                dao.upsertPlayer(updatedPlayer)
                if (nextEquipped) "${item.name} equipado! Buff ativo." else "${item.name} desequipado."
            }
            item.quantity > 0 -> {
                dao.upsertInventoryItem(item.copy(quantity = (item.quantity - 1).coerceAtLeast(0)))
                if (item.itemKey == "potion_xp") {
                    dao.upsertPlayer(player.copy(xpBoostUntilMs = now + 3_600_000L))
                    "Poção de XP ativada! +50% XP por 1 hora!"
                } else {
                    dao.upsertPlayer(player.copy(attrEnergy = player.attrEnergy + 1))
                    "${item.name} usado com sucesso!"
                }
            }
            else -> "Você não possui unidades de ${item.name}."
        }
    }

    suspend fun buyShopItem(item: ShopItemEntity): String {
        val player = dao.getPlayer() ?: return "Erro ao carregar perfil."
        if (player.coins < item.priceCoins) {
            return "Moedas insuficientes! Faltam ${item.priceCoins - player.coins} Coins. Vai farmar quest!"
        }
        val newCoins = player.coins - item.priceCoins
        val updatedPlayer = if (item.itemKey == "gold_bonus") {
            player.copy(coins = newCoins, goldBoostUntilMs = System.currentTimeMillis() + 3_600_000L)
        } else {
            player.copy(coins = newCoins)
        }
        dao.upsertPlayer(updatedPlayer)
        val existing = dao.getInventoryItem(item.itemKey)
        if (existing != null) {
            dao.upsertInventoryItem(existing.copy(quantity = existing.quantity + 1))
        } else {
            dao.upsertInventoryItem(
                InventoryItemEntity(
                    itemKey = item.itemKey,
                    name = item.name,
                    category = if (item.tab == "VISUAL") "EQUIPAMENTOS" else "ITENS",
                    rarity = item.rarity,
                    description = "Comprado na Loja ADM.",
                    effectLabel = item.subtitle,
                    iconKey = item.iconKey,
                    quantity = 1
                )
            )
        }
        return "Compra concluída: ${item.name} enviado ao Inventário!"
    }

    suspend fun redeemRealReward(reward: RealRewardEntity): String {
        val player = dao.getPlayer() ?: return "Perfil não encontrado."
        if (player.coins < reward.costCoins) {
            return "Faltam ${reward.costCoins - player.coins} Coins para resgatar ${reward.title}."
        }
        dao.upsertPlayer(player.copy(coins = player.coins - reward.costCoins))
        dao.upsertRealReward(reward.copy(redeemedCount = reward.redeemedCount + 1))
        dao.insertNotification(
            AdmNotificationEntity(
                title = "Recompensa Resgatada!",
                subtitle = "${reward.title} (-${reward.costCoins} Coins)",
                timeAgo = "agora",
                iconKey = reward.iconKey
            )
        )
        return "Recompensa '${reward.title}' resgatada! Aproveite, você mereceu."
    }

    suspend fun recordFocusSession(questTitle: String, minutes: Int, isBoss: Boolean): String {
        val player = dao.getPlayer() ?: PlayerProfileEntity()
        val xp = if (isBoss) minutes * 8 else minutes * 4
        val coins = if (isBoss) minutes * 3 else minutes
        dao.insertFocusSession(
            FocusSessionEntity(questTitle = questTitle, durationMinutes = minutes, isBossFight = isBoss, xpEarned = xp)
        )
        dao.upsertPlayer(
            player.copy(
                totalXp = player.totalXp + xp,
                coins = player.coins + coins,
                attrFocus = player.attrFocus + if (isBoss) 3 else 1
            )
        )
        return "Sessão finalizada! +$xp XP • +$coins Coins. ${AdmPersonality.nextLine(AdmDialogContext.QUEST_DONE)}"
    }

    suspend fun addChatMessage(isFromUser: Boolean, text: String, mode: String) {
        dao.insertChatMessage(ChatMessageEntity(isFromUser = isFromUser, text = text, aiMode = mode))
    }

    suspend fun clearNotifications() = dao.clearNotifications()
    suspend fun markAllNotificationsRead() = dao.markAllNotificationsRead()

    suspend fun updatePlayerSettings(
        name: String? = null,
        admIntensity: Int? = null,
        soundEnabled: Boolean? = null,
        notificationsEnabled: Boolean? = null
    ) {
        val p = dao.getPlayer() ?: return
        dao.upsertPlayer(
            p.copy(
                name = name ?: p.name,
                admIntensity = admIntensity ?: p.admIntensity,
                soundEnabled = soundEnabled ?: p.soundEnabled,
                notificationsEnabled = notificationsEnabled ?: p.notificationsEnabled
            )
        )
    }

    suspend fun toggleIntegration(item: IntegrationEntity) {
        if (item.status == "FUTURO") return
        val next = !item.enabled
        dao.upsertIntegration(
            item.copy(enabled = next, status = if (next) "ATIVO" else "CONFIGURAR")
        )
    }
}
