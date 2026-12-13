package com.admlabs.adm.feature

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.admlabs.adm.R
import com.admlabs.adm.core.data.*
import com.admlabs.adm.core.designsystem.*
import com.admlabs.adm.core.domain.AdmDialogContext
import com.admlabs.adm.core.domain.AdmPersonality
import com.admlabs.adm.core.domain.EquipmentSlot
import com.admlabs.adm.core.domain.PetStage
import com.admlabs.adm.core.domain.RpgCatalog
import com.admlabs.adm.core.domain.RpgEngine
import kotlinx.coroutines.delay
import java.time.LocalDate

// =========================================================================
// MENU "MAIS" — Hub Completo das 20 Telas (preserving 4-tab Bottom Nav)
// =========================================================================
@Composable
fun MoreHubScreen(
    player: PlayerProfileEntity,
    onNavigate: (String) -> Unit
) {
    val destinations = listOf(
        Triple("character_studio", "Character Studio (Avatar & Builds)", PixelIconType.HELMET),
        Triple("pet_collection", "Mascotes & Evolução", PixelIconType.STAR),
        Triple("egg_hatch", "Incubadora de Ovos Mágicos", PixelIconType.DIAMOND),
        Triple("food_care", "Alimentos & Cuidados", PixelIconType.POTION_XP),
        Triple("mount_stable", "Estábulo de Montarias", PixelIconType.SWORD),
        Triple("bestiary", "Bestiário & Coleções", PixelIconType.BOOK),
        Triple("shop", "Loja RPG (15 Categorias)", PixelIconType.CHEST),
        Triple("inventory", "Inventário RPG", PixelIconType.BACKPACK),
        Triple("assistant", "Assistente ADM (Voz & IA)", PixelIconType.CROWN),
        Triple("chat", "Chat com ADM", PixelIconType.BOLT),
        Triple("profile", "Perfil & Atributos", PixelIconType.SHIELD),
        Triple("focus", "Modo Foco / Boss Fight", PixelIconType.SWORD),
        Triple("stats", "Estatísticas", PixelIconType.TROPHY),
        Triple("campaigns", "Campanhas & Bosses", PixelIconType.QUEST_SHIELD),
        Triple("rewards", "Recompensas Reais", PixelIconType.GIFT),
        Triple("seasons", "Temporadas & Battle Pass", PixelIconType.CROWN),
        Triple("integrations", "Central de Integrações", PixelIconType.DIAMOND),
        Triple("notifications", "Notificações", PixelIconType.BELL),
        Triple("settings", "Configurações & Atualizações", PixelIconType.SHIELD)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "more_hdr", contentType = "hdr") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Central ADM", color = AdmColors.TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                AdmCoinPill(coins = player.coins, onClick = { onNavigate("shop") })
            }
        }
        items(destinations, key = { it.first }, contentType = { "menu_row" }) { (route, title, icon) ->
            AdmCard(modifier = Modifier.fillMaxWidth(), onClick = { onNavigate(route) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PixelIcon(icon, size = 28.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(title, color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = AdmColors.TextMuted)
                }
            }
        }
    }
}

// =========================================================================
// TELA 14 — DETALHES DA QUEST (with START QUEST)
// =========================================================================
@Composable
fun QuestDetailScreen(
    quest: QuestEntity?,
    onBack: () -> Unit,
    onStartFocus: (QuestEntity) -> Unit,
    onToggleComplete: (QuestEntity) -> Unit,
    onDelete: (QuestEntity) -> Unit
) {
    if (quest == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Quest não encontrada.", color = AdmColors.TextSecondary)
        }
        return
    }
    val subtasks = quest.subtasksCsv.split(";").map { it.trim() }.filter { it.isNotEmpty() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .padding(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar", tint = AdmColors.TextPrimary)
            }
            Text("Detalhes da Quest", color = AdmColors.TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        }

        AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = AdmColors.Gold, backgroundColor = AdmColors.SurfaceElevated) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PixelIcon(iconKeyToPixelType(quest.iconKey), size = 44.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(quest.title, color = AdmColors.TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                    Text("${quest.category} • Prioridade ${quest.priority} • ${quest.difficulty}", color = AdmColors.Cyan, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(quest.description.ifBlank { "Sem descrição adicional." }, color = AdmColors.TextSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("+${quest.xpReward} XP", color = AdmColors.Cyan, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                Text("+${quest.coinReward} Coins", color = AdmColors.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                Text("${quest.durationMinutes} min • ${quest.dueTime}", color = AdmColors.TextSecondary, fontSize = 13.sp)
            }
        }

        if (subtasks.isNotEmpty()) {
            AdmCard(modifier = Modifier.fillMaxWidth()) {
                Text("Subtarefas", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(8.dp))
                subtasks.forEach { st ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                        Icon(Icons.Rounded.CheckCircleOutline, contentDescription = null, tint = AdmColors.PurpleGlow, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(st, color = AdmColors.TextPrimary, fontSize = 13.sp)
                    }
                }
            }
        }

        AdmGradientButton(
            text = "START QUEST (MODO FOCO)",
            onClick = { onStartFocus(quest) },
            modifier = Modifier.fillMaxWidth()
        )
        AdmOutlinedButton(
            text = if (quest.isCompleted) "Reabrir Quest" else "Marcar como Concluída",
            onClick = { onToggleComplete(quest) },
            modifier = Modifier.fillMaxWidth(),
            borderColor = AdmColors.Green
        )
        AdmOutlinedButton(
            text = "Excluir Quest",
            onClick = { onDelete(quest) },
            modifier = Modifier.fillMaxWidth(),
            borderColor = AdmColors.Red.copy(alpha = 0.6f),
            textColor = AdmColors.Red
        )
    }
}

// =========================================================================
// TELA 15 — CRIAR NOVA QUEST ("Deixar o ADM organizar")
// =========================================================================
@Composable
fun CreateQuestScreen(
    onAutoOrganize: (String) -> QuestEntity,
    onCreate: (QuestEntity) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("DIARIA") }
    var difficulty by remember { mutableStateOf("MÉDIA") }
    var dueTime by remember { mutableStateOf("10:00") }
    var duration by remember { mutableStateOf("30") }
    var iconKey by remember { mutableStateOf("POTION_XP") }

    val (xp, coins) = RpgEngine.defaultsForDifficulty(difficulty)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .padding(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar", tint = AdmColors.TextPrimary)
            }
            Text("Criar Nova Quest", color = AdmColors.TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        }

        // Magic ADM Auto-Organize button
        AdmOutlinedButton(
            text = "✨ Deixar o ADM organizar automaticamente",
            onClick = {
                val organized = onAutoOrganize(title.ifBlank { description.ifBlank { "Estudar Kotlin 45 min" } })
                title = organized.title
                description = organized.description
                category = organized.category
                difficulty = organized.difficulty
                dueTime = organized.dueTime
                duration = organized.durationMinutes.toString()
                iconKey = organized.iconKey
            },
            modifier = Modifier.fillMaxWidth(),
            borderColor = AdmColors.Cyan,
            containerColor = AdmColors.SurfaceElevated,
            textColor = AdmColors.Cyan
        )

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Título da Quest") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = admTextFieldColors()
        )
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Descrição / Notas") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
            colors = admTextFieldColors()
        )

        Text("Categoria", color = AdmColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("DIARIA", "SEMANAL", "PRINCIPAL", "EPICA").forEach { c ->
                AdmFilterChip(c, category == c, { category = c })
            }
        }

        Text("Dificuldade (+$xp XP • +$coins Coins)", color = AdmColors.Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("FÁCIL", "MÉDIA", "DIFÍCIL", "BOSS").forEach { d ->
                AdmFilterChip(d, difficulty == d, { difficulty = d })
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = dueTime,
                onValueChange = { dueTime = it },
                label = { Text("Horário") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = admTextFieldColors()
            )
            OutlinedTextField(
                value = duration,
                onValueChange = { duration = it.filter { ch -> ch.isDigit() } },
                label = { Text("Minutos") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = admTextFieldColors()
            )
        }

        AdmGradientButton(
            text = "Salvar Quest (+$xp XP • +$coins Coins)",
            onClick = {
                if (title.isNotBlank()) {
                    onCreate(
                        QuestEntity(
                            title = title.trim(),
                            description = description.trim(),
                            category = category,
                            difficulty = difficulty,
                            xpReward = xp,
                            coinReward = coins,
                            iconKey = iconKey,
                            dueDateIso = LocalDate.now().toString(),
                            dueTime = dueTime.ifBlank { "10:00" },
                            durationMinutes = duration.toIntOrNull() ?: 30
                        )
                    )
                }
            },
            enabled = title.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// =========================================================================
// TELA 16 — MODO FOCO / BOSS FIGHT
// =========================================================================
@Composable
fun FocusBossScreen(
    questTitle: String,
    initialMinutes: Int,
    onFinishSession: (String, Int, Boolean) -> Unit
) {
    var isBossMode by remember { mutableStateOf(true) }
    val totalSeconds = (initialMinutes.coerceAtLeast(1)) * 60
    var remainingSeconds by remember(initialMinutes) { mutableIntStateOf(totalSeconds) }
    var running by remember { mutableStateOf(false) }
    val admLine = remember { AdmPersonality.nextLine(AdmDialogContext.FOCUS_BOSS) }

    LaunchedEffect(running, remainingSeconds) {
        if (running && remainingSeconds > 0) {
            delay(1000)
            remainingSeconds--
        } else if (running && remainingSeconds == 0) {
            running = false
            onFinishSession(questTitle, initialMinutes, isBossMode)
        }
    }

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val pct = ((totalSeconds - remainingSeconds).toFloat() / totalSeconds.toFloat() * 100f).toInt()
    val bossHp = (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .padding(bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(if (isBossMode) "Boss Fight" else "Modo Foco", color = AdmColors.TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            AdmFilterChip(if (isBossMode) "Boss Ativo" else "Normal", isBossMode, { isBossMode = !isBossMode })
        }

        Image(
            painter = painterResource(if (isBossMode) R.drawable.adm_boss_shadow else R.drawable.adm_hero_avatar),
            contentDescription = "Boss",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(136.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(2.dp, if (isBossMode) AdmColors.Red else AdmColors.Cyan, RoundedCornerShape(20.dp))
        )

        if (isBossMode) {
            Text("BOSS: Sombra da Procrastinação", color = AdmColors.Red, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            AdmXpBar(
                progress = bossHp,
                modifier = Modifier.fillMaxWidth(0.85f),
                height = 10.dp,
                brush = androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(AdmColors.Red, AdmColors.Pink))
            )
        }

        Text(questTitle, color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text("%02d:%02d".format(mins, secs), color = AdmColors.Cyan, fontWeight = FontWeight.Black, fontSize = 44.sp)
        AdmProgressRing(percent = pct, subtitle = "Foco", size = 104.dp)

        AdmCard(modifier = Modifier.fillMaxWidth()) {
            Text("ADM: \"$admLine\"", color = AdmColors.TextSecondary, fontSize = 12.sp)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            AdmGradientButton(
                text = if (running) "Pausar" else "Iniciar Foco",
                onClick = { running = !running },
                modifier = Modifier.weight(1f)
            )
            AdmOutlinedButton(
                text = "Finalizar & XP",
                onClick = {
                    running = false
                    val elapsedMin = ((totalSeconds - remainingSeconds) / 60).coerceAtLeast(1)
                    onFinishSession(questTitle, elapsedMin, isBossMode)
                },
                modifier = Modifier.weight(1f),
                borderColor = AdmColors.Gold,
                textColor = AdmColors.Gold
            )
        }
    }
}

// =========================================================================
// TELA 06B — PERSONAGEM / PERFIL
// =========================================================================
@Composable
fun CharacterProfileScreen(
    player: PlayerProfileEntity,
    avatarVisualState: AvatarVisualState = AvatarVisualState(),
    activePet: OwnedPetEntity? = null,
    onOpenStudio: () -> Unit,
    onOpenInventory: () -> Unit,
    onOpenShop: () -> Unit
) {
    val levelInfo = RpgEngine.computeLevelProgress(player.totalXp)
    val activePetSpecies = activePet?.let { RpgCatalog.findSpecies(it.speciesId) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "prof_top", contentType = "top") {
            Text("Personagem", color = AdmColors.TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        }
        item(key = "prof_card", contentType = "card") {
            AdmCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = avatarVisualState.activeSet?.let { Color(it.auraColorHex) } ?: AdmColors.Gold,
                backgroundColor = AdmColors.SurfaceElevated
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(AdmColors.BgDeep)
                            .border(2.dp, AdmColors.Gold, RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenStudio),
                        contentAlignment = Alignment.Center
                    ) {
                        AdmLayeredPixelAvatar(state = avatarVisualState, size = 90.dp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(player.name, color = AdmColors.TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text(RpgEngine.rankForLevel(levelInfo.level), color = AdmColors.Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Título: ${RpgEngine.titleForLevel(levelInfo.level)}", color = AdmColors.Cyan, fontSize = 12.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("Lv.${levelInfo.level} • ${player.totalXp} XP • ${player.crystals} Cristais", color = AdmColors.TextSecondary, fontSize = 11.sp)
                    }
                    if (activePet != null && activePetSpecies != null) {
                        AdmPixelPetSprite(
                            species = activePetSpecies,
                            stage = PetStage.forXp(activePet.xp),
                            size = 52.dp
                        )
                    }
                }
                avatarVisualState.activeSet?.let { set ->
                    Spacer(Modifier.height(8.dp))
                    Text("✨ Conjunto Ativo: ${set.name} (${set.bonusLabel})", color = Color(set.auraColorHex), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                AdmXpBar(progress = levelInfo.progressFraction, modifier = Modifier.fillMaxWidth(), height = 8.dp)
            }
        }
        item(key = "prof_equip", contentType = "equip") {
            AdmCard(modifier = Modifier.fillMaxWidth()) {
                Text("Equipamento Atual (${avatarVisualState.equippedBySlot.size}/${EquipmentSlot.entries.size} slots)", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(8.dp))
                EquipmentSlot.entries.forEach { slot ->
                    val equipped = avatarVisualState.equippedBySlot[slot]
                    Text(
                        text = "• ${slot.label}: ${equipped?.name ?: "Vazio"}",
                        color = equipped?.rarity?.color ?: AdmColors.TextMuted,
                        fontSize = 12.sp,
                        fontWeight = if (equipped != null) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
                Spacer(Modifier.height(12.dp))
                AdmGradientButton("Abrir Character Studio", onOpenStudio, Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdmOutlinedButton("Inventário RPG", onOpenInventory, Modifier.weight(1f))
                    AdmOutlinedButton("Loja RPG", onOpenShop, Modifier.weight(1f), borderColor = AdmColors.Gold, textColor = AdmColors.Gold)
                }
            }
        }
        item(key = "prof_attrs", contentType = "attrs") {
            AdmCard(modifier = Modifier.fillMaxWidth()) {
                Text("Atributos RPG", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(10.dp))
                AttrBar("Foco", player.attrFocus, AdmColors.Cyan)
                AttrBar("Disciplina", player.attrDiscipline, AdmColors.PurpleGlow)
                AttrBar("Energia", player.attrEnergy, AdmColors.Green)
                AttrBar("Sabedoria", player.attrWisdom, AdmColors.Blue)
                AttrBar("Carisma / Aura", player.attrAura, AdmColors.Gold)
            }
        }
    }
}

@Composable
private fun AttrBar(label: String, value: Int, color: Color) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = AdmColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text("$value", color = color, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(3.dp))
        AdmXpBar(
            progress = (value / 50f).coerceIn(0.1f, 1f),
            modifier = Modifier.fillMaxWidth(),
            height = 6.dp,
            brush = androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(color, color.copy(alpha = 0.7f)))
        )
    }
}

// =========================================================================
// TELA 17 — CAMPANHAS
// =========================================================================
@Composable
fun CampaignsScreen(campaigns: List<CampaignEntity>, onStartBoss: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "camp_hdr", contentType = "hdr") {
            Text("Campanhas", color = AdmColors.TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        }
        items(campaigns, key = { it.id }, contentType = { "camp" }) { c ->
            AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = AdmColors.BorderGlow, backgroundColor = AdmColors.SurfaceElevated) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PixelIcon(PixelIconType.QUEST_SHIELD, size = 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(c.title, color = AdmColors.TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                        Text("Boss Final: ${c.bossName}", color = AdmColors.Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Text("${c.completedQuests}/${c.totalQuests}", color = AdmColors.Gold, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.height(8.dp))
                Text(c.description, color = AdmColors.TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                AdmXpBar(progress = c.completedQuests.toFloat() / c.totalQuests.coerceAtLeast(1), modifier = Modifier.fillMaxWidth(), height = 8.dp)
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("+${c.rewardXp} XP • +${c.rewardCoins} Coins", color = AdmColors.Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    AdmGradientButton("Enfrentar Boss", { onStartBoss("Boss: ${c.bossName}") })
                }
            }
        }
    }
}

// =========================================================================
// TELA 18 — RECOMPENSAS REAIS
// =========================================================================
@Composable
fun RealRewardsScreen(player: PlayerProfileEntity, rewards: List<RealRewardEntity>, onRedeem: (RealRewardEntity) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "rew_hdr", contentType = "hdr") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Recompensas", color = AdmColors.TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                AdmCoinPill(coins = player.coins)
            }
        }
        items(rewards, key = { it.id }, contentType = { "rew" }) { r ->
            AdmCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PixelIcon(iconKeyToPixelType(r.iconKey), size = 36.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(r.title, color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(r.description, color = AdmColors.TextSecondary, fontSize = 12.sp)
                        if (r.redeemedCount > 0) {
                            Text("Resgatada ${r.redeemedCount}x", color = AdmColors.Green, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    AdmGradientButton(
                        text = "${r.costCoins}",
                        onClick = { onRedeem(r) },
                        brush = AdmColors.GoldGradient,
                        textColor = AdmColors.BgDeep
                    )
                }
            }
        }
    }
}

// =========================================================================
// TELA 19 — TEMPORADAS & BATTLE PASS
// =========================================================================
@Composable
fun SeasonsBattlePassScreen(player: PlayerProfileEntity) {
    val tier = ((player.totalXp / 500) % 30).coerceIn(1, 30)
    val rewards = listOf(
        Triple(1, "Poção de XP", PixelIconType.POTION_XP),
        Triple(5, "250 Coins", PixelIconType.COIN),
        Triple(10, "Escudo Anti-AFK", PixelIconType.SHIELD),
        Triple(15, "Capa Violeta", PixelIconType.HELMET),
        Triple(20, "Espada de Foco", PixelIconType.SWORD),
        Triple(25, "Anel do Clutch", PixelIconType.RING),
        Triple(30, "Baú Lendário da Temporada", PixelIconType.CHEST)
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "bp_hdr", contentType = "hdr") {
            Text("Temporada 1", color = AdmColors.TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        }
        item(key = "bp_hero", contentType = "hero") {
            AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = AdmColors.Gold, backgroundColor = AdmColors.SurfaceElevated) {
                Text("ERA DO FARM — BATTLE PASS", color = AdmColors.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Text("Tier $tier / 30 • 18 dias restantes", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(8.dp))
                AdmXpBar(progress = tier / 30f, modifier = Modifier.fillMaxWidth(), height = 9.dp)
            }
        }
        items(rewards, key = { it.first }, contentType = { "tier" }) { (reqTier, label, icon) ->
            val unlocked = tier >= reqTier
            AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = if (unlocked) AdmColors.Green else AdmColors.BorderDefault) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PixelIcon(icon, size = 32.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tier $reqTier • $label", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(if (unlocked) "Desbloqueado" else "Continue farmando XP", color = if (unlocked) AdmColors.Green else AdmColors.TextMuted, fontSize = 11.sp)
                    }
                    if (unlocked) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = AdmColors.Green)
                }
            }
        }
    }
}

// =========================================================================
// TELA 20 — CENTRAL DE INTEGRAÇÕES
// =========================================================================
@Composable
fun IntegrationsHubScreen(
    integrations: List<IntegrationEntity>,
    onToggle: (IntegrationEntity) -> Unit
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "int_hdr", contentType = "hdr") {
            Text("Integrações", color = AdmColors.TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        }
        items(integrations, key = { it.key }, contentType = { "int_row" }) { item ->
            val badgeColor = when (item.status) {
                "ATIVO" -> AdmColors.Green
                "CONFIGURAR" -> AdmColors.Gold
                else -> AdmColors.TextMuted
            }
            AdmCard(modifier = Modifier.fillMaxWidth(), onClick = {
                if (item.key == "youtube_links") {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=lofi+rpg+focus+music")))
                    }
                } else {
                    onToggle(item)
                }
            }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(item.subtitle, color = AdmColors.TextSecondary, fontSize = 11.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(badgeColor.copy(alpha = 0.18f))
                            .border(1.dp, badgeColor, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(item.status, color = badgeColor, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}
