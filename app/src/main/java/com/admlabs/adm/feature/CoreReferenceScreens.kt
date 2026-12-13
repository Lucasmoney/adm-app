package com.admlabs.adm.feature

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.admlabs.adm.R
import com.admlabs.adm.core.data.InventoryItemEntity
import com.admlabs.adm.core.data.OwnedPetEntity
import com.admlabs.adm.core.data.PlayerProfileEntity
import com.admlabs.adm.core.data.QuestEntity
import com.admlabs.adm.core.designsystem.*
import com.admlabs.adm.core.domain.AdmDialogContext
import com.admlabs.adm.core.domain.AdmPersonality
import com.admlabs.adm.core.domain.MountDef
import com.admlabs.adm.core.domain.PetStage
import com.admlabs.adm.core.domain.RpgCatalog
import com.admlabs.adm.core.domain.RpgEngine
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

// =========================================================================
// TELA 01 — SPLASH SCREEN (Reference Screen #1)
// =========================================================================
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var progress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val steps = 28
        for (i in 1..steps) {
            progress = i / steps.toFloat()
            delay(45)
        }
        onFinished()
    }

    Box(modifier = Modifier.fillMaxSize().background(AdmColors.BgDeep)) {
        Image(
            painter = painterResource(R.drawable.adm_splash_bg),
            contentDescription = "ADM Fantasy World",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            AdmColors.BgDeep.copy(alpha = 0.72f),
                            Color.Transparent,
                            Color.Transparent,
                            AdmColors.BgDeep.copy(alpha = 0.92f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 44.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(12.dp))
            AdmLogo(compact = false, showSlogan = true)
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                AdmXpBar(
                    progress = progress,
                    modifier = Modifier.fillMaxWidth(0.78f),
                    height = 10.dp,
                    brush = AdmColors.PrimaryGradient
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Carregando sua jornada...",
                    color = AdmColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// =========================================================================
// TELA 02 — LOGIN & CADASTRO (Reference Screen #2)
// =========================================================================
@Composable
fun LoginScreen(
    onLoginSuccess: (name: String, email: String) -> Unit
) {
    var showEmailForm by remember { mutableStateOf(false) }
    var isSignUp by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("Aventureiro ADM") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    AdmStarryBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(14.dp))
            AdmLogo(compact = true, showSlogan = true)
            Spacer(Modifier.height(22.dp))

            Text("Bem-vindo de volta!", color = AdmColors.TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Continue sua jornada", color = AdmColors.TextSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(22.dp))

            // Pixel Hero Avatar in glowing violet ring
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, AdmColors.PurpleGlow, CircleShape)
                    .background(AdmColors.Card),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.adm_hero_avatar),
                    contentDescription = "Herói ADM",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(Modifier.height(26.dp))

            if (!showEmailForm) {
                AdmGradientButton(
                    text = "Entrar com Google",
                    onClick = { onLoginSuccess("Aventureiro ADM", "aventureiro@admlabs.app") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Text("G", color = AdmColors.Gold, fontWeight = FontWeight.Black, fontSize = 16.sp)
                    }
                )
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = AdmColors.BorderDefault)
                    Text("  ou  ", color = AdmColors.TextMuted, fontSize = 12.sp)
                    HorizontalDivider(modifier = Modifier.weight(1f), color = AdmColors.BorderDefault)
                }
                Spacer(Modifier.height(14.dp))
                AdmOutlinedButton(
                    text = "Entrar com E-mail",
                    onClick = { isSignUp = false; showEmailForm = true },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                AdmOutlinedButton(
                    text = "Criar Conta",
                    onClick = { isSignUp = true; showEmailForm = true },
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = AdmColors.SurfaceElevated
                )
            } else {
                AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = AdmColors.PurplePrimary) {
                    Text(
                        text = if (isSignUp) "Criar Conta de Aventureiro" else "Entrar com E-mail",
                        color = AdmColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    if (isSignUp) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Nome do Jogador") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = admTextFieldColors()
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("E-mail") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = admTextFieldColors()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Senha") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = admTextFieldColors()
                    )
                    Spacer(Modifier.height(14.dp))
                    AdmGradientButton(
                        text = if (isSignUp) "Iniciar Minha Quest" else "Entrar no Lobby",
                        onClick = { onLoginSuccess(name, email.ifBlank { "aventureiro@admlabs.app" }) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    TextButton(
                        onClick = { showEmailForm = false },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Voltar", color = AdmColors.TextSecondary)
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                PixelIcon(PixelIconType.STAR, size = 18.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Sua produtividade em uma aventura épica!",
                    color = AdmColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}

// =========================================================================
// TELA 03 — LOBBY / HOME (Reference Screen #3)
// =========================================================================
@Composable
fun HomeLobbyScreen(
    player: PlayerProfileEntity,
    quests: List<QuestEntity>,
    unreadNotifs: Int,
    avatarVisualState: AvatarVisualState = AvatarVisualState(),
    activePet: OwnedPetEntity? = null,
    activeMount: MountDef? = null,
    onNavigate: (String) -> Unit,
    onToggleQuest: (QuestEntity) -> Unit,
    onOpenQuestDetail: (Long) -> Unit
) {
    val levelInfo = RpgEngine.computeLevelProgress(player.totalXp)
    val completedToday = quests.count { it.isCompleted }.coerceAtMost(3)
    val greeting = remember { AdmPersonality.nextLine(AdmDialogContext.WELCOME) }
    val activePetSpecies = activePet?.let { RpgCatalog.findSpecies(it.speciesId) }

    // Subtle idle float animation deferred to Draw phase via graphicsLayer (Compose Performance Rule)
    val infinite = rememberInfiniteTransition(label = "heroFloat")
    val floatOffset by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "y"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header: Avatar + Lv.X + XP bar | Coins + Bell
        item(key = "header", contentType = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.adm_hero_avatar),
                    contentDescription = "Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(2.dp, AdmColors.Gold, CircleShape)
                        .clickable { onNavigate("profile") }
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f).clickable { onNavigate("profile") }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Lv.${levelInfo.level}",
                            color = AdmColors.TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = RpgEngine.rankForLevel(levelInfo.level),
                            color = AdmColors.Cyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    AdmXpBar(progress = levelInfo.progressFraction, modifier = Modifier.fillMaxWidth(0.85f), height = 7.dp)
                }
                AdmCoinPill(coins = player.coins, onClick = { onNavigate("shop") })
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(AdmColors.Card)
                        .border(1.dp, AdmColors.BorderDefault, CircleShape)
                        .clickable { onNavigate("notifications") },
                    contentAlignment = Alignment.Center
                ) {
                    PixelIcon(PixelIconType.BELL, size = 20.dp)
                    if (unreadNotifs > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(15.dp)
                                .clip(CircleShape)
                                .background(AdmColors.Red),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$unreadNotifs", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Welcome Greeting + Version Sync Badge (v1.0.3)
        item(key = "welcome", contentType = "welcome") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Olá, ${player.name.substringBefore(" ")}!",
                        color = AdmColors.TextPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = greeting,
                        color = AdmColors.TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(AdmColors.Green.copy(alpha = 0.16f))
                        .border(1.dp, AdmColors.Green.copy(alpha = 0.7f), RoundedCornerShape(50))
                        .clickable { onNavigate("settings") }
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "v${com.admlabs.adm.BuildConfig.VERSION_NAME} OTA",
                        color = AdmColors.Green,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Pixel Hero Stage (matching REFERENCE_OFFICIAL.jpg Screen #3) + Live 11-Layer Avatar & Animated Pet
        item(key = "hero_stage", contentType = "hero_stage") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(192.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(
                        width = 1.4.dp,
                        color = avatarVisualState.activeSet?.let { Color(it.auraColorHex) } ?: AdmColors.BorderGlow,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable { onNavigate("character_studio") }
            ) {
                Image(
                    painter = painterResource(R.drawable.adm_lobby_stage),
                    contentDescription = "Palco do Herói",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    AdmColors.BgDeep.copy(alpha = 0.25f),
                                    AdmColors.BgDeep.copy(alpha = 0.42f),
                                    AdmColors.BgDeep.copy(alpha = 0.72f)
                                )
                            )
                        )
                )
                // Live customizable RPG Hero + Active Companion Pet + Optional Mount
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp)
                        .graphicsLayer { translationY = floatOffset },
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (activeMount != null) {
                        AdmPixelMountSprite(
                            mount = activeMount,
                            size = 64.dp,
                            modifier = Modifier.clickable { onNavigate("mount_stable") }
                        )
                    }
                    AdmLayeredPixelAvatar(
                        state = avatarVisualState,
                        size = 132.dp
                    )
                    if (activePet != null && activePetSpecies != null) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onNavigate("pet_collection") }
                        ) {
                            AdmPixelPetSprite(
                                species = activePetSpecies,
                                stage = PetStage.forXp(activePet.xp),
                                size = 56.dp
                            )
                            Text(
                                text = activePet.nickname,
                                color = AdmColors.Gold,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
                // Top-left Character Studio quick badge
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(AdmColors.BgDeep.copy(alpha = 0.84f))
                        .border(1.dp, AdmColors.PurpleGlow.copy(alpha = 0.85f), RoundedCornerShape(50))
                        .clickable { onNavigate("character_studio") }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PixelIcon(PixelIconType.HELMET, size = 14.dp)
                    Spacer(Modifier.width(5.dp))
                    Text("Estúdio RPG", color = AdmColors.TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                // Quick floating ADM Robot chat trigger on bottom-right corner
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(AdmColors.BgDeep.copy(alpha = 0.88f))
                        .border(1.dp, AdmColors.Cyan.copy(alpha = 0.8f), RoundedCornerShape(50))
                        .clickable { onNavigate("assistant") }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.adm_robot_mascot),
                        contentDescription = "ADM",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(22.dp).clip(CircleShape)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Falar com ADM", color = AdmColors.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Missão de Hoje (Gold-bordered featured card)
        item(key = "daily_mission", contentType = "mission") {
            AdmCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = AdmColors.Gold,
                backgroundColor = AdmColors.SurfaceElevated,
                onClick = { onNavigate("quests") }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PixelIcon(PixelIconType.GIFT, size = 38.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Missão de Hoje", color = AdmColors.TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Text("Complete 3 tarefas!", color = AdmColors.TextSecondary, fontSize = 12.sp)
                        Spacer(Modifier.height(6.dp))
                        AdmXpBar(progress = completedToday / 3f, modifier = Modifier.fillMaxWidth(), height = 6.dp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PixelIcon(PixelIconType.COIN, size = 14.dp)
                        Spacer(Modifier.width(4.dp))
                        Text("$completedToday/3", color = AdmColors.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    }
                }
            }
        }

        // 2x2 Quick Access Grid (Minhas Quests, Calendário, Inventário, Loja)
        item(key = "quick_grid", contentType = "quick_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickTile("Minhas Quests", PixelIconType.QUEST_SHIELD, Modifier.weight(1f)) { onNavigate("quests") }
                    QuickTile("Calendário", PixelIconType.CALENDAR, Modifier.weight(1f)) { onNavigate("calendar") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickTile("Inventário", PixelIconType.BACKPACK, Modifier.weight(1f)) { onNavigate("inventory") }
                    QuickTile("Loja", PixelIconType.CHEST, Modifier.weight(1f)) { onNavigate("shop") }
                }
            }
        }

        // RPG Module Quick-Strip (Estúdio, Mascotes, Ovos, Estábulo, Bestiário)
        item(key = "rpg_strip", contentType = "rpg_strip") {
            val rpgShortcuts = listOf(
                Triple("character_studio", "Estúdio", AdmColors.PurpleGlow),
                Triple("pet_collection", "Mascotes", AdmColors.Green),
                Triple("egg_hatch", "Ovos", AdmColors.Gold),
                Triple("food_care", "Alimentos", AdmColors.Cyan),
                Triple("mount_stable", "Montarias", AdmColors.Pink),
                Triple("bestiary", "Bestiário", AdmColors.Blue)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(rpgShortcuts, key = { it.first }, contentType = { "rpg_chip" }) { (route, label, accent) ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AdmColors.SurfaceElevated)
                            .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(50))
                            .clickable { onNavigate(route) }
                            .padding(horizontal = 13.dp, vertical = 7.dp)
                    ) {
                        Text(label, color = accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Priority Quests of the day
        item(key = "today_title", contentType = "section_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Quests Prioritárias", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    text = "+ Nova Quest",
                    color = AdmColors.Cyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { onNavigate("create_quest") }
                )
            }
        }

        val priorityQuests = quests.sortedWith(
            compareBy<QuestEntity> { it.isCompleted }.thenBy { if (it.category == "DIARIA") 0 else 1 }.thenBy { it.id }
        ).take(4)
        items(priorityQuests, key = { it.id }, contentType = { "quest_row" }) { quest ->
            QuestRowCard(
                quest = quest,
                onToggle = { onToggleQuest(quest) },
                onClick = { onOpenQuestDetail(quest.id) }
            )
        }
    }
}

@Composable
private fun QuickTile(label: String, icon: PixelIconType, modifier: Modifier, onClick: () -> Unit) {
    AdmCard(
        modifier = modifier,
        backgroundColor = AdmColors.SurfaceElevated,
        borderColor = AdmColors.BorderDefault,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PixelIcon(icon, size = 34.dp)
            Spacer(Modifier.height(8.dp))
            Text(label, color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

// =========================================================================
// TELA 04 — QUEST BOARD (Reference Screen #4)
// =========================================================================
@Composable
fun QuestBoardScreen(
    quests: List<QuestEntity>,
    onToggleQuest: (QuestEntity) -> Unit,
    onOpenDetail: (Long) -> Unit,
    onCreateQuest: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenCampaigns: () -> Unit
) {
    val filters = listOf("Todas", "Diárias", "Semanais", "Épicas")
    var selectedFilter by remember { mutableStateOf("Todas") }
    var query by remember { mutableStateOf("") }

    val filtered = remember(quests, selectedFilter, query) {
        quests.filter { q ->
            val matchCat = when (selectedFilter) {
                "Diárias" -> q.category == "DIARIA"
                "Semanais" -> q.category == "SEMANAL"
                "Épicas" -> q.category == "EPICA" || q.difficulty == "BOSS"
                else -> true
            }
            val matchText = query.isBlank() || q.title.contains(query, ignoreCase = true)
            matchCat && matchText
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "q_header", contentType = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Quests", color = AdmColors.TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    AdmGradientButton(text = "+ Nova", onClick = onCreateQuest)
                    IconButton(onClick = onOpenNotifications) {
                        Icon(Icons.Rounded.Notifications, contentDescription = "Notificações", tint = AdmColors.TextPrimary)
                    }
                }
            }
        }

        item(key = "q_filters", contentType = "filters") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters, key = { it }, contentType = { "chip" }) { chip ->
                    AdmFilterChip(label = chip, selected = selectedFilter == chip, onClick = { selectedFilter = chip })
                }
            }
        }

        item(key = "q_search", contentType = "search") {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Buscar quest...", color = AdmColors.TextMuted, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AdmColors.TextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = admTextFieldColors()
            )
        }

        items(filtered, key = { it.id }, contentType = { "quest_item" }) { quest ->
            QuestRowCard(
                quest = quest,
                onToggle = { onToggleQuest(quest) },
                onClick = { onOpenDetail(quest.id) }
            )
        }

        // Special Quest Banner at bottom (matching Reference Screen #4)
        item(key = "q_special", contentType = "special") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AdmColors.SpecialBannerGradient)
                    .border(1.dp, AdmColors.Gold.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenCampaigns)
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Quest Especial", color = AdmColors.TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                        Text("Complete 7 dias seguidos!", color = AdmColors.TextSecondary, fontSize = 12.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AdmXpBar(progress = 3f / 7f, modifier = Modifier.weight(1f), height = 8.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("3/7", color = AdmColors.Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    PixelIcon(PixelIconType.CHEST, size = 50.dp)
                }
            }
        }
    }
}

@Composable
fun QuestRowCard(
    quest: QuestEntity,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    AdmCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (quest.isCompleted) AdmColors.Green.copy(alpha = 0.45f) else AdmColors.BorderDefault,
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(AdmColors.SurfaceElevated)
                    .border(1.dp, AdmColors.BorderGlow.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                PixelIcon(iconKeyToPixelType(quest.iconKey), size = 26.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = quest.title,
                    color = if (quest.isCompleted) AdmColors.TextMuted else AdmColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    textDecoration = if (quest.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("+${quest.xpReward} XP", color = AdmColors.Cyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.width(8.dp))
                    PixelIcon(PixelIconType.COIN, size = 12.dp)
                    Spacer(Modifier.width(3.dp))
                    Text("+${quest.coinReward}", color = AdmColors.Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.width(8.dp))
                    Text("• ${quest.dueTime}", color = AdmColors.TextMuted, fontSize = 11.sp)
                }
            }
            AdmQuestCheckbox(checked = quest.isCompleted, onToggle = onToggle)
        }
    }
}

// =========================================================================
// TELA 05 — CALENDÁRIO (Reference Screen #5)
// =========================================================================
@Composable
fun CalendarScreen(
    quests: List<QuestEntity>,
    onToggleQuest: (QuestEntity) -> Unit,
    onCreateQuest: () -> Unit
) {
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    val monthTitle = currentMonth.month.getDisplayName(TextStyle.FULL, Locale("pt", "BR"))
        .replaceFirstChar { it.uppercase() } + " ${currentMonth.year}"

    val daysInMonth = currentMonth.lengthOfMonth()
    val firstDayOffset = currentMonth.atDay(1).dayOfWeek.value % 7 // Sunday = 0
    val dayQuests = quests.filter { it.dueDateIso == selectedDate.toString() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "cal_header", contentType = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Calendário", color = AdmColors.TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                IconButton(onClick = onCreateQuest) {
                    Icon(Icons.Rounded.AddCircleOutline, contentDescription = "Nova", tint = AdmColors.Cyan)
                }
            }
        }

        item(key = "cal_grid", contentType = "calendar") {
            AdmCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "Anterior", tint = AdmColors.TextPrimary)
                    }
                    Text(monthTitle, color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    IconButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "Próximo", tint = AdmColors.TextPrimary)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    listOf("D", "S", "T", "Q", "Q", "S", "S").forEach { d ->
                        Text(d, color = AdmColors.TextMuted, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                val totalCells = firstDayOffset + daysInMonth
                val rows = (totalCells + 6) / 7
                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        for (c in 0 until 7) {
                            val dayNum = r * 7 + c - firstDayOffset + 1
                            if (dayNum in 1..daysInMonth) {
                                val cellDate = currentMonth.atDay(dayNum)
                                val isSel = cellDate == selectedDate
                                val hasTasks = quests.any { it.dueDateIso == cellDate.toString() }
                                Column(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (isSel) AdmColors.Cyan else Color.Transparent)
                                        .clickable { selectedDate = cellDate },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "$dayNum",
                                        color = if (isSel) AdmColors.BgDeep else AdmColors.TextPrimary,
                                        fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.Medium,
                                        fontSize = 13.sp
                                    )
                                    if (hasTasks && !isSel) {
                                        Box(Modifier.size(4.dp).clip(CircleShape).background(AdmColors.Gold))
                                    }
                                }
                            } else {
                                Spacer(Modifier.size(36.dp))
                            }
                        }
                    }
                }
            }
        }

        // Bottom Daily Tasks Card (matching Reference Screen #5)
        item(key = "cal_day_list", contentType = "day_tasks") {
            AdmCard(modifier = Modifier.fillMaxWidth(), backgroundColor = AdmColors.SurfaceElevated) {
                val labelDay = if (selectedDate == LocalDate.now()) "Hoje" else "${selectedDate.dayOfMonth}/${selectedDate.monthValue}"
                Text(
                    text = "$labelDay • ${dayQuests.size} tarefas",
                    color = AdmColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(10.dp))
                if (dayQuests.isEmpty()) {
                    Text(
                        text = "Nenhuma quest agendada para este dia. Toque em + no topo para planejar!",
                        color = AdmColors.TextSecondary,
                        fontSize = 12.sp
                    )
                } else {
                    dayQuests.forEach { q ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AdmQuestCheckbox(checked = q.isCompleted, onToggle = { onToggleQuest(q) })
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = q.title,
                                color = if (q.isCompleted) AdmColors.TextMuted else AdmColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(q.dueTime, color = AdmColors.TextMuted, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// TELA 06 — INVENTÁRIO (Reference Screen #6)
// =========================================================================
@Composable
fun InventoryScreen(
    items: List<InventoryItemEntity>,
    onUseOrEquip: (InventoryItemEntity) -> Unit
) {
    val tabs = listOf("Itens", "Equipamentos", "Conquistas")
    var selectedTab by remember { mutableStateOf("Itens") }
    val filtered = remember(items, selectedTab) {
        val cat = when (selectedTab) {
            "Equipamentos" -> "EQUIPAMENTOS"
            "Conquistas" -> "CONQUISTAS"
            else -> "ITENS"
        }
        items.filter { it.category == cat }.ifEmpty { items }
    }
    var selectedItem by remember(filtered) { mutableStateOf(filtered.firstOrNull()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text("Inventário", color = AdmColors.TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            tabs.forEach { tab ->
                AdmFilterChip(label = tab, selected = selectedTab == tab, onClick = { selectedTab = tab })
            }
        }
        Spacer(Modifier.height(14.dp))

        // 3x3 Pixel Grid filtered by active tab (mirroring Reference Screen #6)
        val displaySlots = (0 until 9).map { idx -> filtered.getOrNull(idx) }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (row in 0 until 3) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    for (col in 0 until 3) {
                        val slot = displaySlots[row * 3 + col]
                        val isSelected = slot != null && slot.itemKey == selectedItem?.itemKey
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) AdmColors.SurfaceElevated else AdmColors.Card)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) AdmColors.Cyan else AdmColors.BorderDefault,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable(enabled = slot != null) { selectedItem = slot }
                                .padding(10.dp)
                        ) {
                            if (slot != null) {
                                PixelIcon(
                                    type = iconKeyToPixelType(slot.iconKey),
                                    size = 44.dp,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                                if (slot.quantity > 1) {
                                    Text(
                                        text = "${slot.quantity}",
                                        color = AdmColors.TextPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.align(Alignment.BottomEnd)
                                    )
                                }
                                if (slot.isEquipped) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(AdmColors.Green)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Bottom Inspection Panel matching Reference Screen #6
        selectedItem?.let { current ->
            AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = AdmColors.BorderGlow, backgroundColor = AdmColors.SurfaceElevated) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PixelIcon(iconKeyToPixelType(current.iconKey), size = 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(current.name, color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(current.effectLabel, color = AdmColors.Green, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Text(current.description, color = AdmColors.TextSecondary, fontSize = 11.sp, maxLines = 2)
                    }
                }
                Spacer(Modifier.height(12.dp))
                AdmGradientButton(
                    text = when {
                        current.category == "EQUIPAMENTOS" && current.isEquipped -> "Desequipar"
                        current.category == "EQUIPAMENTOS" -> "Equipar"
                        current.category == "CONQUISTAS" -> "Conquista Desbloqueada"
                        else -> "Usar"
                    },
                    onClick = { onUseOrEquip(current) },
                    enabled = current.category != "CONQUISTAS",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun admTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = AdmColors.Card,
    unfocusedContainerColor = AdmColors.Card,
    focusedBorderColor = AdmColors.PurpleGlow,
    unfocusedBorderColor = AdmColors.BorderDefault,
    focusedTextColor = AdmColors.TextPrimary,
    unfocusedTextColor = AdmColors.TextPrimary,
    focusedLabelColor = AdmColors.Cyan,
    unfocusedLabelColor = AdmColors.TextSecondary,
    cursorColor = AdmColors.Cyan
)
