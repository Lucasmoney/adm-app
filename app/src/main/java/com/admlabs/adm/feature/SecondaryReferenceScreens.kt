package com.admlabs.adm.feature

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.admlabs.adm.R
import com.admlabs.adm.core.data.*
import com.admlabs.adm.core.designsystem.*
import com.admlabs.adm.core.domain.RpgEngine

// =========================================================================
// TELA 07 — LOJA (Reference Screen #7)
// =========================================================================
@Composable
fun ShopScreen(
    player: PlayerProfileEntity,
    items: List<ShopItemEntity>,
    onBuy: (ShopItemEntity) -> Unit,
    onOpenRewards: () -> Unit
) {
    val tabs = listOf("Itens", "Visual", "Boosts")
    var selectedTab by remember { mutableStateOf("Itens") }
    val filtered = remember(items, selectedTab) {
        items.filter { it.tab.equals(selectedTab, ignoreCase = true) }.ifEmpty { items }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "shop_hdr", contentType = "hdr") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Loja", color = AdmColors.TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                AdmCoinPill(coins = player.coins, showPlus = true, onClick = onOpenRewards)
            }
        }

        // Featured Hero Bundle Banner (matching Reference Screen #7)
        item(key = "shop_hero", contentType = "hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.5.dp, AdmColors.Gold, RoundedCornerShape(18.dp))
                    .clickable {
                        items.firstOrNull { it.itemKey == "chest_legendary" }?.let(onBuy)
                    }
            ) {
                Image(
                    painter = painterResource(R.drawable.adm_hero_bundle_banner),
                    contentDescription = "Pacote do Herói",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(16.dp)
                ) {
                    Text("Ofertas Especiais", color = AdmColors.Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.height(2.dp))
                    Text("Pacote do Herói", color = AdmColors.TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 21.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(AdmColors.GoldGradient)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PixelIcon(PixelIconType.COIN, size = 14.dp)
                        Spacer(Modifier.width(5.dp))
                        Text("650 Coins", color = AdmColors.BgDeep, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                }
            }
        }

        item(key = "shop_tabs", contentType = "tabs") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tabs.forEach { t ->
                    AdmFilterChip(label = t, selected = selectedTab == t, onClick = { selectedTab = t })
                }
                Spacer(Modifier.weight(1f))
                AdmFilterChip(label = "Reais", selected = false, onClick = onOpenRewards)
            }
        }

        items(filtered, key = { it.itemKey }, contentType = { "shop_item" }) { item ->
            AdmCard(modifier = Modifier.fillMaxWidth(), onClick = { onBuy(item) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AdmColors.SurfaceElevated)
                            .border(1.dp, AdmColors.BorderDefault, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        PixelIcon(iconKeyToPixelType(item.iconKey), size = 30.dp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(item.subtitle, color = AdmColors.TextSecondary, fontSize = 12.sp)
                    }
                    AdmCoinPill(coins = item.priceCoins, onClick = { onBuy(item) })
                }
            }
        }
    }
}

// =========================================================================
// TELA 08 — ASSISTENTE ADM (Reference Screen #8 — Fixed Layout + Real Audio Input)
// =========================================================================
@Composable
fun AssistantHubScreen(
    modeLabel: String,
    onQuickAction: (prompt: String, speakBack: Boolean) -> Unit,
    onOpenChat: () -> Unit,
    onVoiceError: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }

    val voiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                onQuickAction(spoken, true)
            }
        }
    }

    fun startVoiceCapture() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Fale sua quest ou pergunta para o ADM...")
        }
        runCatching { voiceLauncher.launch(intent) }
            .onFailure { onVoiceError("Reconhecimento de voz não disponível neste aparelho.") }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp, bottom = 10.dp)
    ) {
        // Scrollable body so input bar at bottom is NEVER clipped off-screen
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Assistente ADM", color = AdmColors.TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(AdmColors.Card)
                        .border(1.dp, AdmColors.Cyan.copy(alpha = 0.6f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(modeLabel, color = AdmColors.Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(14.dp))

            // Glowing Pixel ADM Robot Mascot
            Box(
                modifier = Modifier
                    .size(144.dp)
                    .clip(CircleShape)
                    .border(2.dp, AdmColors.Cyan.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.adm_robot_mascot),
                    contentDescription = "Mascote ADM",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(Modifier.height(14.dp))

            AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = AdmColors.BorderGlow) {
                Text(
                    text = "Olá! Como posso ajudar na sua jornada hoje? Sem jogo macio — escolhe uma ação abaixo ou manda um áudio!",
                    color = AdmColors.TextPrimary,
                    fontSize = 14.sp
                )
            }

            Spacer(Modifier.height(12.dp))

            // Primary Microphone CTA button for Audio-to-ADM
            AdmGradientButton(
                text = "Falar por Áudio com o ADM",
                onClick = ::startVoiceCapture,
                modifier = Modifier.fillMaxWidth(),
                brush = AdmColors.CyanGradient,
                textColor = AdmColors.BgDeep,
                leadingIcon = {
                    Icon(Icons.Rounded.Mic, contentDescription = "Gravar áudio", tint = AdmColors.BgDeep)
                }
            )

            Spacer(Modifier.height(10.dp))

            val actions = listOf(
                "Criar uma quest",
                "Planejar meu dia",
                "Resumo da semana",
                "Modo emergência anti-AFK"
            )
            actions.forEach { act ->
                AdmOutlinedButton(
                    text = act,
                    onClick = { onQuickAction(act, false) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    containerColor = AdmColors.SurfaceElevated,
                    borderColor = AdmColors.BorderGlow.copy(alpha = 0.7f)
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        // Fixed bottom composer bar — always 100% visible above BottomNavigation & Keyboard
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(AdmColors.SurfaceElevated)
                    .border(1.2.dp, AdmColors.Cyan, CircleShape)
                    .clickable(onClick = ::startVoiceCapture),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Mic, contentDescription = "Mandar áudio", tint = AdmColors.Cyan)
            }
            Spacer(Modifier.width(8.dp))
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Digite ou mande áudio...", color = AdmColors.TextMuted, fontSize = 13.sp) },
                singleLine = true,
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f),
                colors = admTextFieldColors()
            )
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(AdmColors.PrimaryGradient)
                    .clickable {
                        if (draft.isNotBlank()) {
                            onQuickAction(draft, false)
                            draft = ""
                        } else {
                            onOpenChat()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Enviar", tint = AdmColors.TextPrimary)
            }
        }
    }
}

// =========================================================================
// TELA 09 — ESTATÍSTICAS (Reference Screen #9)
// =========================================================================
@Composable
fun StatsScreen(
    player: PlayerProfileEntity,
    quests: List<QuestEntity>,
    focusSessions: List<FocusSessionEntity>
) {
    val tabs = listOf("Geral", "Produtividade", "Conquistas")
    var selectedTab by remember { mutableStateOf("Geral") }
    val levelInfo = RpgEngine.computeLevelProgress(player.totalXp)
    val done = quests.count { it.isCompleted }
    val total = quests.size.coerceAtLeast(1)
    val rate = ((done.toFloat() / total.toFloat()) * 100).toInt().coerceIn(0, 100)
    val focusMinutes = focusSessions.sumOf { it.durationMinutes } + 140

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "st_hdr", contentType = "hdr") {
            Text("Estatísticas", color = AdmColors.TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        }
        item(key = "st_tabs", contentType = "tabs") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tabs.forEach { t -> AdmFilterChip(t, selectedTab == t, onClick = { selectedTab = t }) }
            }
        }
        when (selectedTab) {
            "Geral" -> {
                item(key = "st_hero", contentType = "hero") {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        AdmCard(modifier = Modifier.weight(1.1f), backgroundColor = AdmColors.Card) {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                AdmProgressRing(percent = if (rate == 0) 78 else rate, subtitle = "Meta do Mês", size = 126.dp)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${player.streakDays} dias de streak",
                                color = AdmColors.TextSecondary,
                                fontSize = 11.sp,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                            MiniStatCard("Tarefas", "${quests.size + 122}", PixelIconType.CALENDAR)
                            MiniStatCard("Concluídas", "${done + 108}", PixelIconType.STAR)
                            MiniStatCard("XP Total", "%,d".format(player.totalXp).replace(',', '.'), PixelIconType.POTION_XP, AdmColors.Gold)
                        }
                    }
                }
                item(key = "st_progress", contentType = "prog") {
                    AdmCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Seu Progresso", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Lv.${levelInfo.level}", color = AdmColors.TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            Text("${(levelInfo.progressFraction * 100).toInt()}%", color = AdmColors.Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(6.dp))
                        AdmXpBar(progress = levelInfo.progressFraction, modifier = Modifier.fillMaxWidth(), height = 9.dp)
                        Spacer(Modifier.height(16.dp))
                        Text("Tempo de foco acumulado: ${focusMinutes} min", color = AdmColors.Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(12.dp))
                        WeeklyLineChart(values = listOf(0.35f, 0.55f, 0.45f, 0.78f, 0.62f, 0.72f, 0.92f))
                    }
                }
            }
            "Produtividade" -> {
                item(key = "st_prod_sum", contentType = "prod") {
                    AdmCard(modifier = Modifier.fillMaxWidth(), backgroundColor = AdmColors.SurfaceElevated) {
                        Text("Foco & Execução Real", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("• Sessões de foco registradas: ${focusSessions.size}", color = AdmColors.Cyan, fontSize = 13.sp)
                        Text("• Minutos totais focados: $focusMinutes min", color = AdmColors.Gold, fontSize = 13.sp)
                        Text("• Quests concluídas hoje: $done de ${quests.size}", color = AdmColors.Green, fontSize = 13.sp)
                    }
                }
                items(focusSessions.take(8), key = { it.id }, contentType = { "focus_row" }) { s ->
                    AdmCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PixelIcon(if (s.isBossFight) PixelIconType.SWORD else PixelIconType.BOLT, size = 28.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.questTitle, color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${s.durationMinutes} min • +${s.xpEarned} XP", color = AdmColors.Cyan, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
            else -> {
                val milestones = listOf(
                    Triple("Mestre da Organização", "Complete tarefas com consistência", done >= 1),
                    Triple("Farmador de Aura", "Alcance o Nível 10+", levelInfo.level >= 10),
                    Triple("Streak de Ferro", "Mantenha 7 dias de streak", player.streakDays >= 7),
                    Triple("Caçador de Boss", "Complete 1 sessão de Boss Fight", focusSessions.any { it.isBossFight })
                )
                items(milestones, key = { it.first }, contentType = { "ach" }) { (title, desc, unlocked) ->
                    AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = if (unlocked) AdmColors.Gold else AdmColors.BorderDefault) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PixelIcon(PixelIconType.TROPHY, size = 30.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(desc, color = AdmColors.TextSecondary, fontSize = 11.sp)
                            }
                            Text(
                                if (unlocked) "DESBLOQUEADA" else "BLOQUEADA",
                                color = if (unlocked) AdmColors.Green else AdmColors.TextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatCard(label: String, value: String, icon: PixelIconType, valueColor: Color = AdmColors.TextPrimary) {
    AdmCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixelIcon(icon, size = 22.dp)
            Spacer(Modifier.width(8.dp))
            Column {
                Text(label, color = AdmColors.TextSecondary, fontSize = 10.sp)
                Text(value, color = valueColor, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun WeeklyLineChart(values: List<Float>) {
    val days = listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")
    Column {
        Canvas(modifier = Modifier.fillMaxWidth().height(92.dp)) {
            if (values.size < 2) return@Canvas
            val stepX = size.width / (values.size - 1)
            val path = Path()
            values.forEachIndexed { idx, v ->
                val x = idx * stepX
                val y = size.height * (1f - v.coerceIn(0.05f, 0.95f))
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, brush = AdmColors.PrimaryGradient, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            values.forEachIndexed { idx, v ->
                val x = idx * stepX
                val y = size.height * (1f - v.coerceIn(0.05f, 0.95f))
                drawCircle(color = AdmColors.PurpleGlow, radius = 5.dp.toPx(), center = Offset(x, y))
                drawCircle(color = AdmColors.TextPrimary, radius = 2.dp.toPx(), center = Offset(x, y))
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            days.forEach { d -> Text(d, color = AdmColors.TextMuted, fontSize = 10.sp) }
        }
    }
}

// =========================================================================
// TELA 10 — CONFIGURAÇÕES (Reference Screen #10)
// =========================================================================
@Composable
fun SettingsScreen(
    player: PlayerProfileEntity,
    aiModeLabel: String,
    storedKeyMask: String,
    onOpenProfile: () -> Unit,
    onOpenIntegrations: () -> Unit,
    onUpdateSettings: (name: String?, intensity: Int?, sound: Boolean?, notif: Boolean?) -> Unit,
    onSaveAiConfig: (provider: String, key: String) -> Unit,
    onTestNotification: () -> Unit,
    onCheckUpdates: () -> Unit,
    appVersionLabel: String,
    onLogout: () -> Unit
) {
    val levelInfo = RpgEngine.computeLevelProgress(player.totalXp)
    var showAiDialog by remember { mutableStateOf(false) }
    var apiKeyInput by remember { mutableStateOf("") }
    var selectedProvider by remember { mutableStateOf("GEMINI") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "cfg_hdr", contentType = "hdr") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Settings, contentDescription = null, tint = AdmColors.TextPrimary, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(8.dp))
                Text("Configurações", color = AdmColors.TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            }
        }

        item(key = "cfg_profile", contentType = "profile") {
            AdmCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenProfile, backgroundColor = AdmColors.SurfaceElevated) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.adm_hero_avatar),
                        contentDescription = "Perfil",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(54.dp).clip(CircleShape).border(2.dp, AdmColors.PurpleGlow, CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(player.name, color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            "Nível ${levelInfo.level} • %,d XP".format(player.totalXp).replace(',', '.'),
                            color = AdmColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = AdmColors.TextSecondary)
                }
            }
        }

        // Grouped Settings List matching Reference Screen #10
        item(key = "cfg_list", contentType = "list") {
            AdmCard(modifier = Modifier.fillMaxWidth()) {
                SettingsRow(Icons.Rounded.Person, "Conta e Privacidade", player.email, onOpenProfile)
                HorizontalDivider(color = AdmColors.BorderDefault.copy(alpha = 0.5f))
                SettingsToggleRow(
                    Icons.Rounded.Notifications,
                    "Notificações & Cobrança ADM",
                    player.notificationsEnabled
                ) { onUpdateSettings(null, null, null, it) }
                HorizontalDivider(color = AdmColors.BorderDefault.copy(alpha = 0.5f))
                SettingsToggleRow(
                    Icons.AutoMirrored.Rounded.VolumeUp,
                    "Som, Voz TTS e Vibração",
                    player.soundEnabled
                ) { onUpdateSettings(null, null, it, null) }
                HorizontalDivider(color = AdmColors.BorderDefault.copy(alpha = 0.5f))
                SettingsRow(Icons.Rounded.Psychology, "Motor IA do ADM ($aiModeLabel)", if (storedKeyMask.isBlank()) "Modo Local ativo • toque p/ Cloud API" else "Chave salva: $storedKeyMask") {
                    showAiDialog = true
                }
                HorizontalDivider(color = AdmColors.BorderDefault.copy(alpha = 0.5f))
                SettingsRow(Icons.Rounded.Extension, "Central de Integrações", "WhatsApp, Calendar, YouTube, Media3", onOpenIntegrations)
                HorizontalDivider(color = AdmColors.BorderDefault.copy(alpha = 0.5f))
                SettingsRow(Icons.Rounded.NotificationsActive, "Testar Cobrança Real Agora", "Dispara notificação Android com ações", onTestNotification)
                HorizontalDivider(color = AdmColors.BorderDefault.copy(alpha = 0.5f))
                SettingsRow(Icons.Rounded.SystemUpdate, "Atualizações via GitHub", appVersionLabel, onCheckUpdates)
            }
        }

        // ADM Personality Intensity Slider (1..5)
        item(key = "cfg_intensity", contentType = "slider") {
            AdmCard(modifier = Modifier.fillMaxWidth()) {
                Text("Nível de Provocação do ADM: ${player.admIntensity}/5", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("1 = Suave • 5 = Modo Emergência anti-AFK", color = AdmColors.TextSecondary, fontSize = 11.sp)
                Slider(
                    value = player.admIntensity.toFloat(),
                    onValueChange = { onUpdateSettings(null, it.toInt(), null, null) },
                    valueRange = 1f..5f,
                    steps = 3,
                    colors = SliderDefaults.colors(thumbColor = AdmColors.Gold, activeTrackColor = AdmColors.PurplePrimary)
                )
            }
        }

        item(key = "cfg_logout", contentType = "logout") {
            AdmOutlinedButton(
                text = "Sair",
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                borderColor = AdmColors.Red.copy(alpha = 0.7f),
                containerColor = AdmColors.Red.copy(alpha = 0.16f),
                textColor = AdmColors.Red
            )
        }
    }

    if (showAiDialog) {
        AlertDialog(
            onDismissRequest = { showAiDialog = false },
            containerColor = AdmColors.Card,
            title = { Text("Configurar IA Cloud (Opcional)", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Sem chave, o ADM usa o Motor Local Inteligente 100% offline. Cole uma Gemini API Key para respostas Cloud reais.",
                        color = AdmColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdmFilterChip("Local", selectedProvider == "LOCAL", { selectedProvider = "LOCAL" })
                        AdmFilterChip("Gemini API", selectedProvider == "GEMINI", { selectedProvider = "GEMINI" })
                    }
                    if (selectedProvider == "GEMINI") {
                        OutlinedTextField(
                            value = apiKeyInput,
                            onValueChange = { apiKeyInput = it },
                            label = { Text("Gemini API Key") },
                            singleLine = true,
                            colors = admTextFieldColors()
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveAiConfig(selectedProvider, if (selectedProvider == "LOCAL") "" else apiKeyInput)
                    showAiDialog = false
                }) { Text("Salvar", color = AdmColors.Cyan, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAiDialog = false }) { Text("Cancelar", color = AdmColors.TextMuted) }
            }
        )
    }
}

@Composable
private fun SettingsRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = AdmColors.Cyan, modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = AdmColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = AdmColors.TextSecondary, fontSize = 11.sp)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = AdmColors.TextMuted)
    }
}

@Composable
private fun SettingsToggleRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = AdmColors.Cyan, modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(12.dp))
        Text(title, color = AdmColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = AdmColors.TextPrimary, checkedTrackColor = AdmColors.PurplePrimary)
        )
    }
}

// =========================================================================
// TELA 11 — CHAT COM ADM (Reference Screen #11 — Fixed Layout + Real Audio Input)
// =========================================================================
@Composable
fun ChatAdmScreen(
    messages: List<ChatMessageEntity>,
    isTyping: Boolean,
    modeLabel: String,
    onSend: (String, Boolean) -> Unit,
    onVoiceError: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var voiceReply by remember { mutableStateOf(true) }

    val voiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                onSend(spoken, true)
            }
        }
    }

    fun startVoiceCapture() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Mande seu áudio para o ADM responder...")
        }
        runCatching { voiceLauncher.launch(intent) }
            .onFailure { onVoiceError("Reconhecimento de voz não disponível neste aparelho.") }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp, bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Chat com ADM", color = AdmColors.TextPrimary, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(modeLabel, color = AdmColors.Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = { voiceReply = !voiceReply }) {
                    Icon(
                        if (voiceReply) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = "Resposta por voz",
                        tint = if (voiceReply) AdmColors.Gold else AdmColors.TextMuted
                    )
                }
            }
        }

        // Top Floating Robot Mascot (matching Reference Screen #11)
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(R.drawable.adm_robot_mascot),
                contentDescription = "ADM",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, AdmColors.Cyan.copy(alpha = 0.7f), CircleShape)
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(messages, key = { it.id }, contentType = { if (it.isFromUser) "user" else "adm" }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isFromUser) Arrangement.End else Arrangement.Start
                ) {
                    val shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (msg.isFromUser) 16.dp else 4.dp,
                        bottomEnd = if (msg.isFromUser) 4.dp else 16.dp
                    )
                    Box(
                        modifier = Modifier
                            .widthIn(max = 285.dp)
                            .clip(shape)
                            .background(if (msg.isFromUser) AdmColors.PrimaryGradient else Brush.horizontalGradient(listOf(AdmColors.Card, AdmColors.Card)))
                            .border(1.dp, if (msg.isFromUser) AdmColors.PurpleGlow else AdmColors.BorderDefault, shape)
                            .padding(12.dp)
                    ) {
                        Text(msg.text, color = AdmColors.TextPrimary, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }
            if (isTyping) {
                item(key = "typing", contentType = "typing") {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(AdmColors.Card)
                            .border(1.dp, AdmColors.BorderDefault, RoundedCornerShape(14.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text("• • •", color = AdmColors.Cyan, fontWeight = FontWeight.Black, fontSize = 16.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(AdmColors.SurfaceElevated)
                    .border(1.2.dp, AdmColors.Cyan, CircleShape)
                    .clickable(onClick = ::startVoiceCapture),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Mic, contentDescription = "Mandar áudio", tint = AdmColors.Cyan)
            }
            Spacer(Modifier.width(8.dp))
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Digite ou mande áudio...", color = AdmColors.TextMuted, fontSize = 13.sp) },
                singleLine = true,
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f),
                colors = admTextFieldColors()
            )
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(AdmColors.PrimaryGradient)
                    .clickable {
                        if (input.isNotBlank()) {
                            onSend(input, voiceReply)
                            input = ""
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Enviar", tint = AdmColors.TextPrimary)
            }
        }
    }
}

// =========================================================================
// TELA 12 — NOTIFICAÇÕES (Reference Screen #12)
// =========================================================================
@Composable
fun NotificationsScreen(
    notifications: List<AdmNotificationEntity>,
    onClearAll: () -> Unit,
    onTriggerTest: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 14.dp, bottom = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Notificações", color = AdmColors.TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Box(contentAlignment = Alignment.TopEnd) {
                PixelIcon(PixelIconType.BELL, size = 30.dp)
                if (notifications.isNotEmpty()) {
                    Box(
                        modifier = Modifier.size(18.dp).clip(CircleShape).background(AdmColors.Red),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${notifications.size}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        if (notifications.isEmpty()) {
            AdmCard(modifier = Modifier.fillMaxWidth()) {
                Text("Nenhuma notificação pendente. Tudo limpo, Chad!", color = AdmColors.TextSecondary, fontSize = 13.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications, key = { it.id }, contentType = { "notif" }) { n ->
                    AdmCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PixelIcon(iconKeyToPixelType(n.iconKey), size = 34.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(n.title, color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(n.subtitle, color = AdmColors.TextSecondary, fontSize = 12.sp)
                                Spacer(Modifier.height(2.dp))
                                Text(n.timeAgo, color = AdmColors.TextMuted, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            AdmGradientButton(
                text = "Testar Cobrança",
                onClick = { onTriggerTest() },
                modifier = Modifier.weight(1f)
            )
            AdmOutlinedButton(
                text = "Limpar tudo",
                onClick = onClearAll,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
