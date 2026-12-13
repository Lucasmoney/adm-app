package com.admlabs.adm.feature

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.admlabs.adm.core.data.*
import com.admlabs.adm.core.designsystem.*
import com.admlabs.adm.core.domain.*
import kotlinx.coroutines.delay

// =========================================================================
// A. CHARACTER STUDIO — Personalização Física, 10 Slots + Mascote & Builds
// =========================================================================
@Composable
fun CharacterStudioScreen(
    player: PlayerProfileEntity,
    appearance: CharacterAppearanceEntity,
    visualState: AvatarVisualState,
    ownedItems: List<OwnedRpgItemEntity>,
    activePet: OwnedPetEntity?,
    builds: List<CharacterBuildEntity>,
    onUpdateAppearance: (CharacterAppearanceEntity) -> Unit,
    onEquipItem: (RpgCatalogItem) -> Unit,
    onUnequipSlot: (EquipmentSlot) -> Unit,
    onSaveBuild: (String) -> Unit,
    onLoadBuild: (CharacterBuildEntity) -> Unit,
    onRenameBuild: (CharacterBuildEntity, String) -> Unit,
    onDeleteBuild: (CharacterBuildEntity) -> Unit,
    onOpenShop: () -> Unit,
    onOpenPets: () -> Unit,
    onOpenStable: () -> Unit
) {
    var activeTab by remember { mutableStateOf("Equipamentos") }
    var inspectingSlot by remember { mutableStateOf<EquipmentSlot?>(null) }
    var showSaveBuildDialog by remember { mutableStateOf(false) }
    var buildNameInput by remember { mutableStateOf("") }
    var renamingBuild by remember { mutableStateOf<CharacterBuildEntity?>(null) }
    var renameInput by remember { mutableStateOf("") }

    val ownedIds = remember(ownedItems) { ownedItems.filter { it.quantity > 0 }.map { it.itemId }.toSet() }
    val activeSpecies = activePet?.let { RpgCatalog.findSpecies(it.speciesId) }
    val levelInfo = RpgEngine.computeLevelProgress(player.totalXp)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "cs_hdr", contentType = "hdr") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Character Studio", color = AdmColors.TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    Text("${player.name} • Lv.${levelInfo.level} • ${RpgEngine.rankForLevel(levelInfo.level)}", color = AdmColors.Cyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                AdmCoinPill(coins = player.coins, onClick = onOpenShop)
            }
        }

        // Live 11-Layer RPG Avatar + Animated Pet Stage
        item(key = "cs_stage", contentType = "stage") {
            AdmCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = visualState.activeSet?.let { Color(it.auraColorHex) } ?: AdmColors.PurpleGlow,
                backgroundColor = AdmColors.SurfaceElevated
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    AdmLayeredPixelAvatar(state = visualState, size = 148.dp)
                    if (activeSpecies != null) {
                        val petEntity = activePet!!
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable(onClick = onOpenPets)
                        ) {
                            AdmPixelPetSprite(
                                species = activeSpecies,
                                stage = PetStage.forXp(petEntity.xp),
                                size = 66.dp
                            )
                            Text(petEntity.nickname, color = AdmColors.Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(PetStage.forXp(petEntity.xp).label, color = AdmColors.TextSecondary, fontSize = 9.sp)
                        }
                    }
                }
                visualState.activeSet?.let { set ->
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(set.auraColorHex).copy(alpha = 0.18f))
                            .border(1.dp, Color(set.auraColorHex), RoundedCornerShape(10.dp))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "✨ CONJUNTO COMPLETO: ${set.name} — ${set.bonusLabel}",
                            color = AdmColors.TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AdmOutlinedButton("Pets", onOpenPets, Modifier.weight(1f), borderColor = AdmColors.Cyan)
                    AdmOutlinedButton("Estábulo", onOpenStable, Modifier.weight(1f), borderColor = AdmColors.Gold)
                    AdmOutlinedButton("Loja", onOpenShop, Modifier.weight(1f), borderColor = AdmColors.PurpleGlow)
                }
            }
        }

        // 3 Studio Tabs
        item(key = "cs_tabs", contentType = "tabs") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Equipamentos", "Aparência", "Builds").forEach { tab ->
                    AdmFilterChip(tab, activeTab == tab, { activeTab = tab })
                }
            }
        }

        when (activeTab) {
            "Equipamentos" -> {
                item(key = "cs_slots", contentType = "slots") {
                    val slots = EquipmentSlot.entries
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (row in slots.chunked(2)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                row.forEach { slot ->
                                    val eq = visualState.equippedBySlot[slot]
                                    AdmCard(
                                        modifier = Modifier.weight(1f),
                                        borderColor = eq?.rarity?.color ?: AdmColors.BorderDefault,
                                        cornerRadius = 14.dp,
                                        onClick = { inspectingSlot = slot }
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (eq != null) {
                                                AdmCatalogItemSprite(eq, size = 32.dp)
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(AdmColors.BgDeep),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Rounded.Add, contentDescription = null, tint = AdmColors.TextMuted, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(slot.label, color = AdmColors.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                Text(
                                                    text = eq?.name ?: "Vazio",
                                                    color = eq?.rarity?.color ?: AdmColors.TextSecondary,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "Aparência" -> {
                item(key = "cs_appear", contentType = "appear") {
                    AdmCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Tom de Pele", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            RpgCatalog.skinTones.forEach { (_, hex) ->
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(if (appearance.skinToneHex == hex) 3.dp else 1.dp, if (appearance.skinToneHex == hex) AdmColors.Gold else AdmColors.BorderDefault, CircleShape)
                                        .clickable { onUpdateAppearance(appearance.copy(skinToneHex = hex)) }
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Estilo do Cabelo", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(RpgCatalog.hairStyles.indices.toList(), key = { it }, contentType = { "hair" }) { idx ->
                                AdmFilterChip(
                                    label = RpgCatalog.hairStyles[idx],
                                    selected = appearance.hairStyleIndex == idx,
                                    onClick = { onUpdateAppearance(appearance.copy(hairStyleIndex = idx)) }
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Cor do Cabelo", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            RpgCatalog.hairColors.forEach { (_, hex) ->
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(if (appearance.hairColorHex == hex) 3.dp else 1.dp, if (appearance.hairColorHex == hex) AdmColors.Cyan else AdmColors.BorderDefault, CircleShape)
                                        .clickable { onUpdateAppearance(appearance.copy(hairColorHex = hex)) }
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Cor dos Olhos", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            RpgCatalog.eyeColors.forEach { (_, hex) ->
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(if (appearance.eyeColorHex == hex) 3.dp else 1.dp, if (appearance.eyeColorHex == hex) AdmColors.Gold else AdmColors.BorderDefault, CircleShape)
                                        .clickable { onUpdateAppearance(appearance.copy(eyeColorHex = hex)) }
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Expressão Facial", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(RpgCatalog.expressions.indices.toList(), key = { it }, contentType = { "expr" }) { idx ->
                                AdmFilterChip(
                                    label = RpgCatalog.expressions[idx],
                                    selected = appearance.expressionIndex == idx,
                                    onClick = { onUpdateAppearance(appearance.copy(expressionIndex = idx)) }
                                )
                            }
                        }
                    }
                }
            }

            else -> { // Builds Visuais
                item(key = "cs_save_build", contentType = "btn") {
                    AdmGradientButton(
                        text = "+ Salvar Visual Atual como Nova Build",
                        onClick = { showSaveBuildDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                items(builds, key = { it.id }, contentType = { "build_row" }) { b ->
                    AdmCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(b.name, color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                val pieces = b.equipmentCsv.split(";").count { it.contains("=") }
                                Text("$pieces peças equipadas nesta build", color = AdmColors.TextSecondary, fontSize = 11.sp)
                            }
                            IconButton(onClick = { renamingBuild = b; renameInput = b.name }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Renomear", tint = AdmColors.Cyan)
                            }
                            IconButton(onClick = { onDeleteBuild(b) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Excluir", tint = AdmColors.Red)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        AdmGradientButton("Equipar Build", { onLoadBuild(b) }, Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }

    // Slot Equipment Picker Modal
    inspectingSlot?.let { slot ->
        val slotOwned = RpgCatalog.items.filter { it.slot == slot && it.id in ownedIds }
        val equipped = visualState.equippedBySlot[slot]
        AlertDialog(
            onDismissRequest = { inspectingSlot = null },
            containerColor = AdmColors.Card,
            title = { Text("Slot: ${slot.label}", color = AdmColors.Gold, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (equipped != null) {
                        AdmOutlinedButton("Remover (${equipped.name})", {
                            onUnequipSlot(slot)
                            inspectingSlot = null
                        }, Modifier.fillMaxWidth(), borderColor = AdmColors.Red, textColor = AdmColors.Red)
                    }
                    if (slotOwned.isEmpty()) {
                        Text("Nenhum item adquirido para ${slot.label}. Visite a Loja RPG!", color = AdmColors.TextSecondary, fontSize = 12.sp)
                    } else {
                        slotOwned.forEach { item ->
                            val isEq = equipped?.id == item.id
                            AdmCard(
                                modifier = Modifier.fillMaxWidth(),
                                borderColor = if (isEq) AdmColors.Green else item.rarity.color,
                                onClick = {
                                    onEquipItem(item)
                                    inspectingSlot = null
                                }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AdmCatalogItemSprite(item, size = 32.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.name, color = item.rarity.color, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("${item.rarity.label} • ${item.bonusLabel}", color = AdmColors.TextSecondary, fontSize = 11.sp)
                                    }
                                    if (isEq) Text("ATIVO", color = AdmColors.Green, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { inspectingSlot = null; onOpenShop() }) { Text("Ir à Loja", color = AdmColors.Cyan) }
            },
            dismissButton = {
                TextButton(onClick = { inspectingSlot = null }) { Text("Fechar", color = AdmColors.TextMuted) }
            }
        )
    }

    if (showSaveBuildDialog) {
        AlertDialog(
            onDismissRequest = { showSaveBuildDialog = false },
            containerColor = AdmColors.Card,
            title = { Text("Salvar Nova Build", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = buildNameInput,
                    onValueChange = { buildNameInput = it },
                    label = { Text("Nome (ex: Dragão Boss)") },
                    singleLine = true,
                    colors = admTextFieldColors()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveBuild(buildNameInput)
                    buildNameInput = ""
                    showSaveBuildDialog = false
                }) { Text("Salvar", color = AdmColors.Gold, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showSaveBuildDialog = false }) { Text("Cancelar", color = AdmColors.TextMuted) }
            }
        )
    }

    renamingBuild?.let { b ->
        AlertDialog(
            onDismissRequest = { renamingBuild = null },
            containerColor = AdmColors.Card,
            title = { Text("Renomear Build", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(value = renameInput, onValueChange = { renameInput = it }, singleLine = true, colors = admTextFieldColors())
            },
            confirmButton = {
                TextButton(onClick = { onRenameBuild(b, renameInput); renamingBuild = null }) {
                    Text("Salvar", color = AdmColors.Cyan)
                }
            },
            dismissButton = {
                TextButton(onClick = { renamingBuild = null }) { Text("Cancelar", color = AdmColors.TextMuted) }
            }
        )
    }
}

// =========================================================================
// B. PET COLLECTION — Coleção de Mascotes
// =========================================================================
@Composable
fun PetCollectionScreen(
    pets: List<OwnedPetEntity>,
    discovered: List<DiscoveredSpeciesEntity>,
    onSelectPet: (Long) -> Unit,
    onActivatePet: (Long) -> Unit,
    onOpenEggHatch: () -> Unit,
    onOpenFoodCare: () -> Unit,
    onOpenBestiary: () -> Unit
) {
    val active = pets.firstOrNull { it.isActive } ?: pets.firstOrNull()
    val activeSpecies = active?.let { RpgCatalog.findSpecies(it.speciesId) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "pc_hdr", contentType = "hdr") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Mascotes", color = AdmColors.TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                    Text("${discovered.size}/${RpgCatalog.petSpecies.size} espécies descobertas", color = AdmColors.Cyan, fontSize = 12.sp)
                }
                AdmGradientButton("Chocar Ovo", onOpenEggHatch)
            }
        }

        if (active != null && activeSpecies != null) {
            item(key = "pc_active", contentType = "active") {
                val stage = PetStage.forXp(active.xp)
                AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = AdmColors.Gold, backgroundColor = AdmColors.SurfaceElevated, onClick = { onSelectPet(active.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AdmPixelPetSprite(species = activeSpecies, stage = stage, size = 76.dp, happyPulse = true)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("MASCOTE ATIVO", color = AdmColors.Gold, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            Text(active.nickname, color = AdmColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            Text("${activeSpecies.name} • ${stage.label} (${active.xp} XP)", color = AdmColors.Cyan, fontSize = 12.sp)
                            Spacer(Modifier.height(6.dp))
                            AdmXpBar(progress = (active.xp / 320f).coerceIn(0.05f, 1f), modifier = Modifier.fillMaxWidth(), height = 7.dp)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdmOutlinedButton("Alimentar", onOpenFoodCare, Modifier.weight(1f), borderColor = AdmColors.Green)
                        AdmOutlinedButton("Bestiário", onOpenBestiary, Modifier.weight(1f), borderColor = AdmColors.PurpleGlow)
                    }
                }
            }
        }

        item(key = "pc_sub", contentType = "sub") {
            Text("Seus Mascotes (${pets.size})", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        items(pets, key = { it.id }, contentType = { "pet_row" }) { pet ->
            val sp = RpgCatalog.findSpecies(pet.speciesId) ?: RpgCatalog.petSpecies.first()
            val st = PetStage.forXp(pet.xp)
            AdmCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (pet.isActive) AdmColors.Gold else sp.rarity.color.copy(alpha = 0.7f),
                onClick = { onSelectPet(pet.id) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AdmPixelPetSprite(species = sp, stage = st, size = 54.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(pet.nickname, color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("${sp.rarity.label} • ${st.label} • ${pet.xp} XP", color = sp.rarity.color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text(sp.personality, color = AdmColors.TextSecondary, fontSize = 11.sp)
                    }
                    if (!pet.isActive) {
                        AdmOutlinedButton("Equipar", { onActivatePet(pet.id) }, borderColor = AdmColors.Cyan)
                    } else {
                        Text("ATIVO", color = AdmColors.Gold, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

// =========================================================================
// C. PET DETAILS — Detalhes, Evolução & Alimentação Rápida
// =========================================================================
@Composable
fun PetDetailScreen(
    pet: OwnedPetEntity?,
    ownedItems: List<OwnedRpgItemEntity>,
    onBack: () -> Unit,
    onActivate: (Long) -> Unit,
    onFeed: (Long, RpgCatalogItem) -> Unit,
    onOpenShop: () -> Unit
) {
    if (pet == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Mascote não encontrado.", color = AdmColors.TextSecondary)
        }
        return
    }
    val species = RpgCatalog.findSpecies(pet.speciesId) ?: RpgCatalog.petSpecies.first()
    val stage = PetStage.forXp(pet.xp)
    val favFood = RpgCatalog.findItem(species.favoriteFoodId)
    val ownedFoods = RpgCatalog.items.filter { it.category == RpgItemCategory.ALIMENTOS }
        .mapNotNull { food ->
            val q = ownedItems.firstOrNull { it.itemId == food.id }?.quantity ?: 0
            if (q > 0) food to q else null
        }

    var justFed by remember { mutableStateOf(false) }
    LaunchedEffect(justFed) {
        if (justFed) { delay(1800); justFed = false }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "pd_hdr", contentType = "hdr") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar", tint = AdmColors.TextPrimary) }
                Text(pet.nickname, color = AdmColors.TextPrimary, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        item(key = "pd_hero", contentType = "hero") {
            AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = species.rarity.color, backgroundColor = AdmColors.SurfaceElevated) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    AdmPixelPetSprite(species = species, stage = stage, size = 126.dp, happyPulse = justFed || stage == PetStage.FORMA_ESPECIAL)
                }
                Spacer(Modifier.height(8.dp))
                Text("${species.name} (${species.rarity.label})", color = species.rarity.color, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                Text("${species.family.label} • ${species.personality}", color = AdmColors.Cyan, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Text(species.description, color = AdmColors.TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Text("Estágio: ${stage.label} • ${pet.xp} / 320 XP", color = AdmColors.Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                AdmXpBar(progress = (pet.xp / 320f).coerceIn(0.05f, 1f), modifier = Modifier.fillMaxWidth(), height = 9.dp)
                Spacer(Modifier.height(8.dp))
                Text("Comida favorita (2x XP): ${favFood?.name ?: "Qualquer"}", color = AdmColors.Green, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                AdmGradientButton(
                    text = if (pet.isActive) "Mascote Ativo no Lobby" else "Definir como Mascote Ativo",
                    onClick = { onActivate(pet.id) },
                    enabled = !pet.isActive,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        item(key = "pd_feed_hdr", contentType = "fhdr") {
            Text("Alimentar Agora (sem punição se pausar)", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        if (ownedFoods.isEmpty()) {
            item(key = "pd_nofood", contentType = "nf") {
                AdmCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Sem alimentos no inventário.", color = AdmColors.TextSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    AdmGradientButton("Comprar Alimentos na Loja", onOpenShop, Modifier.fillMaxWidth())
                }
            }
        } else {
            items(ownedFoods, key = { it.first.id }, contentType = { "food" }) { (food, qty) ->
                val isFav = food.id == species.favoriteFoodId
                AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = if (isFav) AdmColors.Green else AdmColors.BorderDefault) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AdmCatalogItemSprite(food, size = 34.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${food.name} (x$qty)", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(if (isFav) "FAVORITA! +${food.effectValue * 2} XP" else "+${food.effectValue} XP", color = if (isFav) AdmColors.Green else AdmColors.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        AdmGradientButton("Alimentar", {
                            justFed = true
                            onFeed(pet.id, food)
                        })
                    }
                }
            }
        }
    }
}

// =========================================================================
// D. EGG HATCH — Incubadora Mágica com Animação & Drop Rates Transparentes
// =========================================================================
@Composable
fun EggHatchScreen(
    player: PlayerProfileEntity,
    ownedItems: List<OwnedRpgItemEntity>,
    lastHatch: HatchResult?,
    onHatchEgg: (EggDef) -> Unit,
    onBuyEgg: (EggDef) -> Unit,
    onDismissHatch: () -> Unit
) {
    val ownedQtyMap = remember(ownedItems) { ownedItems.associate { it.itemId to it.quantity } }
    var selectedEgg by remember { mutableStateOf(RpgCatalog.eggs.firstOrNull { (ownedQtyMap[it.id] ?: 0) > 0 } ?: RpgCatalog.eggs.first()) }
    var crackStage by remember { mutableIntStateOf(0) }
    var isHatching by remember { mutableStateOf(false) }

    LaunchedEffect(isHatching) {
        if (isHatching) {
            crackStage = 1; delay(320)
            crackStage = 2; delay(350)
            crackStage = 3; delay(360)
            onHatchEgg(selectedEgg)
            delay(250)
            crackStage = 0
            isHatching = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "eh_hdr", contentType = "hdr") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Incubadora de Ovos", color = AdmColors.TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                AdmCoinPill(coins = player.coins)
            }
        }

        // Interactive Hatch Stage
        item(key = "eh_stage", contentType = "stage") {
            val qty = ownedQtyMap[selectedEgg.id] ?: 0
            AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = selectedEgg.rarity.color, backgroundColor = AdmColors.SurfaceElevated) {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                    AdmPixelEggSprite(egg = selectedEgg, crackStage = crackStage, size = 108.dp)
                }
                Text("${selectedEgg.name} (x$qty no inventário)", color = selectedEgg.rarity.color, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Text(selectedEgg.description, color = AdmColors.TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Text("Probabilidades transparentes (100%):", color = AdmColors.Cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                selectedEgg.dropTable.forEach { (spId, pct) ->
                    val sp = RpgCatalog.findSpecies(spId)
                    Text("• ${sp?.name ?: spId} (${sp?.rarity?.label ?: ""}): $pct%", color = AdmColors.TextPrimary, fontSize = 11.sp)
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdmGradientButton(
                        text = if (isHatching) "Chocando..." else "CHOCAR OVO!",
                        onClick = { if (qty > 0 && !isHatching) isHatching = true },
                        enabled = qty > 0 && !isHatching,
                        modifier = Modifier.weight(1f)
                    )
                    AdmOutlinedButton(
                        text = "Comprar (${selectedEgg.priceGold}g)",
                        onClick = { onBuyEgg(selectedEgg) },
                        borderColor = AdmColors.Gold,
                        textColor = AdmColors.Gold
                    )
                }
            }
        }

        item(key = "eh_all", contentType = "sub") {
            Text("Todos os Ovos Mágicos", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        items(RpgCatalog.eggs, key = { it.id }, contentType = { "egg_row" }) { egg ->
            val q = ownedQtyMap[egg.id] ?: 0
            AdmCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (egg.id == selectedEgg.id) AdmColors.Gold else egg.rarity.color.copy(alpha = 0.6f),
                onClick = { selectedEgg = egg }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AdmPixelEggSprite(egg = egg, size = 44.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${egg.name} ${if (q > 0) "(x$q)" else ""}", color = egg.rarity.color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${egg.rarity.label} • ${egg.priceGold} Gold", color = AdmColors.TextSecondary, fontSize = 11.sp)
                    }
                    AdmOutlinedButton("Comprar", { onBuyEgg(egg) }, borderColor = AdmColors.Gold)
                }
            }
        }
    }

    // Celebration Reveal Modal
    if (lastHatch != null && lastHatch.success && lastHatch.species != null) {
        AlertDialog(
            onDismissRequest = onDismissHatch,
            containerColor = AdmColors.Card,
            title = { Text("🎉 NOVO MASCOTE CHOCADO!", color = AdmColors.Gold, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    AdmPixelPetSprite(species = lastHatch.species, stage = PetStage.FILHOTE, size = 104.dp, happyPulse = true)
                    Spacer(Modifier.height(8.dp))
                    Text(lastHatch.species.name, color = lastHatch.species.rarity.color, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Text(lastHatch.species.rarity.label, color = AdmColors.Cyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(lastHatch.admMessage, color = AdmColors.TextPrimary, fontSize = 13.sp)
                }
            },
            confirmButton = {
                AdmGradientButton("Demais!", onDismissHatch)
            }
        )
    }
}

// =========================================================================
// E. FOOD & CARE — Alimentos e Cuidados do Mascote Ativo
// =========================================================================
@Composable
fun FoodCareScreen(
    player: PlayerProfileEntity,
    activePet: OwnedPetEntity?,
    ownedItems: List<OwnedRpgItemEntity>,
    onFeed: (Long, RpgCatalogItem) -> Unit,
    onBuyFood: (RpgCatalogItem) -> Unit
) {
    val qtyMap = remember(ownedItems) { ownedItems.associate { it.itemId to it.quantity } }
    val species = activePet?.let { RpgCatalog.findSpecies(it.speciesId) }
    var happy by remember { mutableStateOf(false) }
    LaunchedEffect(happy) { if (happy) { delay(1800); happy = false } }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "fc_hdr", contentType = "hdr") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Alimentos & Cuidados", color = AdmColors.TextPrimary, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                AdmCoinPill(coins = player.coins)
            }
        }
        if (activePet != null && species != null) {
            item(key = "fc_pet", contentType = "pet") {
                val stage = PetStage.forXp(activePet.xp)
                AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = AdmColors.Green, backgroundColor = AdmColors.SurfaceElevated) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AdmPixelPetSprite(species = species, stage = stage, size = 76.dp, happyPulse = happy)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(activePet.nickname, color = AdmColors.TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                            Text("${stage.label} • ${activePet.xp}/320 XP", color = AdmColors.Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Favorita (2x XP): ${RpgCatalog.findItem(species.favoriteFoodId)?.name ?: "-"}", color = AdmColors.Green, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        items(RpgCatalog.items.filter { it.category == RpgItemCategory.ALIMENTOS }, key = { it.id }, contentType = { "food_item" }) { food ->
            val q = qtyMap[food.id] ?: 0
            val isFav = species?.favoriteFoodId == food.id
            AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = if (isFav) AdmColors.Green else AdmColors.BorderDefault) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AdmCatalogItemSprite(food, size = 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${food.name} (x$q)", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(if (isFav) "⭐ FAVORITA! +${food.effectValue * 2} XP" else "+${food.effectValue} XP • ${food.priceGold} Gold", color = if (isFav) AdmColors.Green else AdmColors.TextSecondary, fontSize = 11.sp)
                    }
                    if (q > 0 && activePet != null) {
                        AdmGradientButton("Dar", { happy = true; onFeed(activePet.id, food) })
                    } else {
                        AdmOutlinedButton("${food.priceGold}g", { onBuyFood(food) }, borderColor = AdmColors.Gold, textColor = AdmColors.Gold)
                    }
                }
            }
        }
    }
}

// =========================================================================
// H. BESTIARY & COLLECTIONS — Bestiário do Jogador & Conjuntos
// =========================================================================
@Composable
fun BestiaryScreen(
    discovered: List<DiscoveredSpeciesEntity>,
    ownedMounts: List<OwnedMountEntity>,
    equippedIds: Set<String>
) {
    val discMap = remember(discovered) { discovered.associateBy { it.speciesId } }
    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "bs_hdr", contentType = "hdr") {
            Text("Bestiário & Coleções", color = AdmColors.TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        }
        item(key = "bs_sum", contentType = "sum") {
            AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = AdmColors.Gold, backgroundColor = AdmColors.SurfaceElevated) {
                Text("Espécies Descobertas: ${discMap.size} / ${RpgCatalog.petSpecies.size}", color = AdmColors.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                Text("Montarias no Estábulo: ${ownedMounts.size} / ${RpgCatalog.mounts.size}", color = AdmColors.Cyan, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                AdmXpBar(progress = discMap.size.toFloat() / RpgCatalog.petSpecies.size.toFloat(), modifier = Modifier.fillMaxWidth(), height = 8.dp)
            }
        }
        item(key = "bs_sets_hdr", contentType = "shdr") {
            Text("Conjuntos Temáticos (${RpgCatalog.sets.size})", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        items(RpgCatalog.sets, key = { it.id }, contentType = { "set_row" }) { set ->
            val count = set.requiredItemIds.count { it in equippedIds }
            val full = count == set.requiredItemIds.size
            AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = if (full) Color(set.auraColorHex) else AdmColors.BorderDefault) {
                Text("${set.name} ($count/${set.requiredItemIds.size} equipadas)", color = Color(set.auraColorHex), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                Text(set.bonusLabel, color = if (full) AdmColors.Green else AdmColors.TextSecondary, fontSize = 11.sp)
            }
        }
        item(key = "bs_sp_hdr", contentType = "phdr") {
            Text("Enciclopédia de Criaturas", color = AdmColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        items(RpgCatalog.petSpecies, key = { it.id }, contentType = { "sp_row" }) { sp ->
            val found = discMap[sp.id]
            AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = if (found != null) sp.rarity.color else AdmColors.BorderDefault) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (found != null) {
                        AdmPixelPetSprite(species = sp, stage = PetStage.DESENVOLVIDO, size = 48.dp)
                    } else {
                        Box(
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(AdmColors.BgDeep),
                            contentAlignment = Alignment.Center
                        ) { Text("?", color = AdmColors.TextMuted, fontWeight = FontWeight.Black, fontSize = 22.sp) }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (found != null) sp.name else "Espécie Desconhecida (${sp.rarity.label})", color = if (found != null) sp.rarity.color else AdmColors.TextMuted, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(if (found != null) "${sp.family.label} • Chocado ${found.hatchCount}x" else "Choque Ovos para descobrir", color = AdmColors.TextSecondary, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

// =========================================================================
// I. MOUNT STABLE — Estábulo de Montarias
// =========================================================================
@Composable
fun MountStableScreen(
    player: PlayerProfileEntity,
    ownedMounts: List<OwnedMountEntity>,
    onBuyMount: (MountDef) -> Unit,
    onActivateMount: (String) -> Unit
) {
    val ownedMap = remember(ownedMounts) { ownedMounts.associateBy { it.mountId } }
    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "ms_hdr", contentType = "hdr") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Estábulo de Montarias", color = AdmColors.TextPrimary, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                AdmCoinPill(coins = player.coins)
            }
        }
        items(RpgCatalog.mounts, key = { it.id }, contentType = { "mount" }) { m ->
            val owned = ownedMap[m.id]
            AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = if (owned?.isActive == true) AdmColors.Gold else m.rarity.color) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AdmPixelMountSprite(mount = m, size = 68.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(m.name, color = m.rarity.color, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        Text("${m.rarity.label} • ${m.bonusLabel}", color = AdmColors.Cyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text(m.description, color = AdmColors.TextSecondary, fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (owned != null) {
                    AdmGradientButton(
                        text = if (owned.isActive) "Montaria Ativa (Guardar)" else "Montar ${m.name}",
                        onClick = { onActivateMount(m.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    AdmOutlinedButton(
                        text = "Comprar por ${m.priceGold} Gold",
                        onClick = { onBuyMount(m) },
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = AdmColors.Gold,
                        textColor = AdmColors.Gold
                    )
                }
            }
        }
    }
}
