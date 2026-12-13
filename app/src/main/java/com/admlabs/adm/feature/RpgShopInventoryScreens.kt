package com.admlabs.adm.feature

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.admlabs.adm.R
import com.admlabs.adm.core.data.*
import com.admlabs.adm.core.designsystem.*
import com.admlabs.adm.core.domain.*
import java.time.LocalDate

// =========================================================================
// F. LOJA COMPLETA — 15 Categorias + LOOT OF THE DAY + Pesquisa + Item Details
// =========================================================================
@Composable
fun AdvancedRpgShopScreen(
    player: PlayerProfileEntity,
    ownedItems: List<OwnedRpgItemEntity>,
    ownedMounts: List<OwnedMountEntity>,
    onBuyItem: (RpgCatalogItem, Int?) -> Unit,
    onBuyEgg: (EggDef) -> Unit,
    onBuyPet: (PetSpeciesDef) -> Unit,
    onBuyMount: (MountDef) -> Unit,
    onOpenRewards: () -> Unit
) {
    val allCategories = listOf("Destaques") + RpgItemCategory.entries.map { it.label }
    var selectedCat by remember { mutableStateOf("Destaques") }
    var search by remember { mutableStateOf("") }
    var detailItem by remember { mutableStateOf<Pair<RpgCatalogItem, Int?>?>(null) }

    val ownedQtyMap = remember(ownedItems) { ownedItems.associate { it.itemId to it.quantity } }
    val ownedMountIds = remember(ownedMounts) { ownedMounts.map { it.mountId }.toSet() }
    val lootOfDay = remember { RpgCatalog.lootOfTheDay(LocalDate.now().toEpochDay()) }

    val filteredItems = remember(selectedCat, search) {
        val base = when (selectedCat) {
            "Destaques" -> RpgCatalog.items.filter { it.rarity.ordinal >= ItemRarity.RARO.ordinal }.take(12)
            else -> {
                val catEnum = RpgItemCategory.entries.firstOrNull { it.label == selectedCat }
                RpgCatalog.items.filter { it.category == catEnum }
            }
        }
        if (search.isBlank()) base else RpgCatalog.items.filter { it.name.contains(search, ignoreCase = true) || it.description.contains(search, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "sh_hdr", contentType = "hdr") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Loja RPG", color = AdmColors.TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                AdmCoinPill(coins = player.coins, showPlus = true, onClick = onOpenRewards)
            }
        }

        // Featured Treasure Banner (matching REFERENCE_OFFICIAL.jpg)
        item(key = "sh_hero", contentType = "hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(138.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.5.dp, AdmColors.Gold, RoundedCornerShape(18.dp))
                    .clickable {
                        RpgCatalog.findItem("chest_mystery")?.let { detailItem = it to null }
                    }
            ) {
                Image(
                    painter = painterResource(R.drawable.adm_hero_bundle_banner),
                    contentDescription = "Baú ADM",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Column(modifier = Modifier.align(Alignment.CenterStart).padding(16.dp)) {
                    Text("LOOT OF THE DAY • 100% GOLD", color = AdmColors.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                    Text("Baú do Tesouro ADM", color = AdmColors.TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(AdmColors.GoldGradient).padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PixelIcon(PixelIconType.COIN, size = 14.dp)
                        Spacer(Modifier.width(4.dp))
                        Text("480 Gold", color = AdmColors.BgDeep, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                }
            }
        }

        // Rotating Loot of the Day (20% OFF in Gold)
        if (selectedCat == "Destaques" && search.isBlank()) {
            item(key = "sh_loot_hdr", contentType = "lhdr") {
                Text("🔥 Loot do Dia (20% OFF em Gold)", color = AdmColors.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            }
            item(key = "sh_loot_row", contentType = "lrow") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(lootOfDay, key = { it.id }, contentType = { "loot_card" }) { item ->
                        val discounted = (item.priceGold * 0.8f).toInt().coerceAtLeast(10)
                        val owned = !item.stackable && (ownedQtyMap[item.id] ?: 0) > 0
                        AdmCard(
                            modifier = Modifier.width(156.dp),
                            borderColor = item.rarity.color,
                            backgroundColor = AdmColors.SurfaceElevated,
                            onClick = { detailItem = item to discounted }
                        ) {
                            AdmCatalogItemSprite(item, size = 38.dp)
                            Spacer(Modifier.height(6.dp))
                            Text(item.name, color = item.rarity.color, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(if (owned) "Adquirido" else "$discounted Gold", color = if (owned) AdmColors.Green else AdmColors.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Search
        item(key = "sh_search", contentType = "search") {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Buscar armas, armaduras, ovos, poções...", color = AdmColors.TextMuted, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AdmColors.TextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = admTextFieldColors()
            )
        }

        // 15 Categories Chips
        item(key = "sh_cats", contentType = "cats") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allCategories, key = { it }, contentType = { "cat_chip" }) { cat ->
                    AdmFilterChip(cat, selectedCat == cat, { selectedCat = cat })
                }
            }
        }

        // Specialized Category Views for Ovos, Mascotes, Montarias
        when {
            selectedCat == RpgItemCategory.OVOS.label && search.isBlank() -> {
                items(RpgCatalog.eggs, key = { it.id }, contentType = { "shop_egg" }) { egg ->
                    val qty = ownedQtyMap[egg.id] ?: 0
                    AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = egg.rarity.color) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AdmPixelEggSprite(egg, size = 46.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${egg.name} ${if (qty > 0) "(x$qty)" else ""}", color = egg.rarity.color, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(egg.description, color = AdmColors.TextSecondary, fontSize = 11.sp)
                            }
                            AdmCoinPill(coins = egg.priceGold, onClick = { onBuyEgg(egg) })
                        }
                    }
                }
            }
            selectedCat == RpgItemCategory.MASCOTES.label && search.isBlank() -> {
                items(RpgCatalog.petSpecies.filter { it.buyPriceGold != null }, key = { it.id }, contentType = { "shop_pet" }) { sp ->
                    AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = sp.rarity.color) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AdmPixelPetSprite(sp, size = 48.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sp.name, color = sp.rarity.color, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(sp.description, color = AdmColors.TextSecondary, fontSize = 11.sp)
                            }
                            AdmCoinPill(coins = sp.buyPriceGold ?: 200, onClick = { onBuyPet(sp) })
                        }
                    }
                }
            }
            selectedCat == RpgItemCategory.MONTARIAS.label && search.isBlank() -> {
                items(RpgCatalog.mounts, key = { it.id }, contentType = { "shop_mount" }) { m ->
                    val owned = m.id in ownedMountIds
                    AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = m.rarity.color) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AdmPixelMountSprite(m, size = 56.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(m.name, color = m.rarity.color, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(m.bonusLabel, color = AdmColors.Cyan, fontSize = 11.sp)
                            }
                            if (owned) Text("NO ESTÁBULO", color = AdmColors.Green, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            else AdmCoinPill(coins = m.priceGold, onClick = { onBuyMount(m) })
                        }
                    }
                }
            }
            else -> {
                items(filteredItems, key = { it.id }, contentType = { "shop_item" }) { item ->
                    val qty = ownedQtyMap[item.id] ?: 0
                    val ownedUnique = !item.stackable && qty > 0
                    AdmCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = item.rarity.color.copy(alpha = 0.75f),
                        onClick = { detailItem = item to null }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(AdmColors.SurfaceElevated).border(1.dp, item.rarity.color, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) { AdmCatalogItemSprite(item, size = 34.dp) }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, color = item.rarity.color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${item.rarity.label} • ${item.bonusLabel.ifBlank { item.description }}", color = AdmColors.TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            if (ownedUnique) {
                                Text("POSSUI", color = AdmColors.Green, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                            } else {
                                AdmCoinPill(coins = item.priceGold, onClick = { onBuyItem(item, null) })
                            }
                        }
                    }
                }
            }
        }
    }

    // J. Item Details Modal
    detailItem?.let { (item, overridePrice) ->
        val price = overridePrice ?: item.priceGold
        val qty = ownedQtyMap[item.id] ?: 0
        val ownedUnique = !item.stackable && qty > 0
        AlertDialog(
            onDismissRequest = { detailItem = null },
            containerColor = AdmColors.Card,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AdmCatalogItemSprite(item, size = 40.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(item.name, color = item.rarity.color, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                        Text("${item.rarity.label} • ${item.category.label}", color = AdmColors.Cyan, fontSize = 11.sp)
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(item.description, color = AdmColors.TextPrimary, fontSize = 13.sp)
                    if (item.bonusLabel.isNotBlank()) Text("Efeito: ${item.bonusLabel}", color = AdmColors.Green, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    if (item.slot != null) Text("Slot: ${item.slot.label}", color = AdmColors.TextSecondary, fontSize = 12.sp)
                    if (item.setId != null) {
                        val set = RpgCatalog.sets.firstOrNull { it.id == item.setId }
                        if (set != null) Text("Conjunto: ${set.name}", color = AdmColors.Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    if (qty > 0) Text("Você já possui: x$qty", color = AdmColors.Cyan, fontSize = 12.sp)
                }
            },
            confirmButton = {
                AdmGradientButton(
                    text = if (ownedUnique) "Já Adquirido" else "Comprar ($price Gold)",
                    onClick = { onBuyItem(item, overridePrice); detailItem = null },
                    enabled = !ownedUnique
                )
            },
            dismissButton = {
                TextButton(onClick = { detailItem = null }) { Text("Fechar", color = AdmColors.TextMuted) }
            }
        )
    }
}

// =========================================================================
// G. INVENTÁRIO AVANÇADO — Todas as Categorias, Filtros, Busca & Ações Reais
// =========================================================================
@Composable
fun AdvancedInventoryScreen(
    ownedItems: List<OwnedRpgItemEntity>,
    equippedIds: Set<String>,
    activePet: OwnedPetEntity?,
    onEquip: (RpgCatalogItem) -> Unit,
    onUsePotionOrChest: (RpgCatalogItem) -> Unit,
    onFeedActivePet: (Long, RpgCatalogItem) -> Unit,
    onOpenEggHatch: () -> Unit,
    onOpenPets: () -> Unit,
    onOpenShop: () -> Unit
) {
    val tabs = listOf("Tudo", "Equipamentos", "Armas", "Armaduras", "Ovos", "Alimentos", "Poções", "Baús")
    var selectedTab by remember { mutableStateOf("Tudo") }
    var search by remember { mutableStateOf("") }

    data class InvEntry(val id: String, val name: String, val rarity: ItemRarity, val qty: Int, val catalogItem: RpgCatalogItem?, val egg: EggDef?)

    val entries = remember(ownedItems, selectedTab, search) {
        ownedItems.filter { it.quantity > 0 }.mapNotNull { own ->
            val catItem = RpgCatalog.findItem(own.itemId)
            val egg = RpgCatalog.findEgg(own.itemId)
            when {
                catItem != null -> InvEntry(catItem.id, catItem.name, catItem.rarity, own.quantity, catItem, null)
                egg != null -> InvEntry(egg.id, egg.name, egg.rarity, own.quantity, null, egg)
                else -> null
            }
        }.filter { e ->
            val matchTab = when (selectedTab) {
                "Equipamentos" -> e.catalogItem?.slot != null
                "Armas" -> e.catalogItem?.category == RpgItemCategory.ARMAS
                "Armaduras" -> e.catalogItem?.category in setOf(RpgItemCategory.ARMADURAS, RpgItemCategory.CAPACETES, RpgItemCategory.BOTAS, RpgItemCategory.ROUPAS)
                "Ovos" -> e.egg != null
                "Alimentos" -> e.catalogItem?.category == RpgItemCategory.ALIMENTOS
                "Poções" -> e.catalogItem?.category == RpgItemCategory.POCOES
                "Baús" -> e.catalogItem?.category == RpgItemCategory.BAUS
                else -> true
            }
            val matchQ = search.isBlank() || e.name.contains(search, ignoreCase = true)
            matchTab && matchQ
        }
    }

    var selectedEntry by remember(entries) { mutableStateOf(entries.firstOrNull()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Inventário RPG", color = AdmColors.TextPrimary, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AdmFilterChip("Pets", false, onOpenPets)
                AdmFilterChip("Loja", false, onOpenShop)
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Filtrar itens do inventário...", color = AdmColors.TextMuted, fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AdmColors.TextMuted) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = admTextFieldColors()
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(tabs, key = { it }, contentType = { "inv_tab" }) { t ->
                AdmFilterChip(t, selectedTab == t, { selectedTab = t })
            }
        }

        // Pixel Icon Grid (3 columns, matching REFERENCE_OFFICIAL.jpg)
        val rows = entries.chunked(3)
        if (rows.isEmpty()) {
            AdmCard(modifier = Modifier.fillMaxWidth()) {
                Text("Nenhum item nesta categoria. Visite a Loja RPG para comprar com Gold!", color = AdmColors.TextSecondary, fontSize = 12.sp)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        for (i in 0 until 3) {
                            val entry = rowItems.getOrNull(i)
                            val isSel = entry != null && entry.id == selectedEntry?.id
                            val isEq = entry != null && entry.id in equippedIds
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSel) AdmColors.SurfaceElevated else AdmColors.Card)
                                    .border(if (isSel) 2.dp else 1.dp, if (isSel) AdmColors.Cyan else entry?.rarity?.color?.copy(alpha = 0.7f) ?: AdmColors.BorderDefault, RoundedCornerShape(14.dp))
                                    .clickable(enabled = entry != null) { selectedEntry = entry }
                                    .padding(10.dp)
                            ) {
                                if (entry != null) {
                                    if (entry.catalogItem != null) {
                                        AdmCatalogItemSprite(entry.catalogItem, size = 44.dp, modifier = Modifier.align(Alignment.Center))
                                    } else if (entry.egg != null) {
                                        AdmPixelEggSprite(entry.egg, size = 46.dp, modifier = Modifier.align(Alignment.Center))
                                    }
                                    if (entry.qty > 1) {
                                        Text("${entry.qty}", color = AdmColors.TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, modifier = Modifier.align(Alignment.BottomEnd))
                                    }
                                    if (isEq) {
                                        Box(Modifier.align(Alignment.TopEnd).size(9.dp).clip(CircleShape).background(AdmColors.Green))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Inspection Card (matching Reference Screen #6)
        selectedEntry?.let { sel ->
            AdmCard(modifier = Modifier.fillMaxWidth(), borderColor = sel.rarity.color, backgroundColor = AdmColors.SurfaceElevated) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (sel.catalogItem != null) AdmCatalogItemSprite(sel.catalogItem, size = 42.dp)
                    else if (sel.egg != null) AdmPixelEggSprite(sel.egg, size = 44.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${sel.name} (x${sel.qty})", color = sel.rarity.color, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Text(sel.catalogItem?.bonusLabel ?: sel.egg?.description ?: "", color = AdmColors.Green, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(sel.catalogItem?.description ?: "Use na Incubadora para revelar uma criatura!", color = AdmColors.TextSecondary, fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                when {
                    sel.egg != null -> AdmGradientButton("Ir Chocar Ovo na Incubadora", onOpenEggHatch, Modifier.fillMaxWidth())
                    sel.catalogItem?.slot != null -> {
                        val isEq = sel.id in equippedIds
                        AdmGradientButton(if (isEq) "Remover Equipamento" else "Equipar no Personagem", { onEquip(sel.catalogItem) }, Modifier.fillMaxWidth())
                    }
                    sel.catalogItem?.category == RpgItemCategory.ALIMENTOS -> {
                        AdmGradientButton(
                            text = if (activePet != null) "Alimentar ${activePet.nickname}" else "Selecione um Mascote",
                            onClick = { activePet?.let { onFeedActivePet(it.id, sel.catalogItem) } },
                            enabled = activePet != null,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    sel.catalogItem != null -> {
                        AdmGradientButton(
                            text = if (sel.catalogItem.category == RpgItemCategory.BAUS) "Abrir Baú Agora!" else "Usar Poção",
                            onClick = { onUsePotionOrChest(sel.catalogItem) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
