package com.admlabs.adm.core.domain

import androidx.compose.ui.graphics.Color

enum class ItemRarity(
    val label: String,
    val color: Color,
    val glowColor: Color,
    val priceMultiplier: Float
) {
    COMUM("Comum", Color(0xFFB5AECF), Color(0xFF4A426E), 1.0f),
    INCOMUM("Incomum", Color(0xFF36D99A), Color(0xFF1F7A58), 1.4f),
    RARO("Raro", Color(0xFF287DFA), Color(0xFF1E4C9A), 2.1f),
    EPICO("Épico", Color(0xFFA84AFF), Color(0xFF6B25B8), 3.2f),
    LENDARIO("Lendário", Color(0xFFFFC447), Color(0xFFB37914), 5.0f),
    MITICO("Mítico", Color(0xFFFF4D94), Color(0xFF9E1F59), 7.5f)
}

enum class EquipmentSlot(val label: String) {
    HEAD("Cabeça"),
    BODY("Corpo"),
    LEGS("Pernas"),
    FEET("Pés"),
    HANDS("Mãos"),
    MAIN_WEAPON("Arma Principal"),
    OFF_HAND("Arma Secundária"),
    BACK("Costas"),
    NECK("Pescoço"),
    ACCESSORY("Acessório")
}

enum class RpgItemCategory(val label: String) {
    ARMAS("Armas"),
    ARMADURAS("Armaduras"),
    ROUPAS("Roupas"),
    CAPACETES("Capacetes"),
    BOTAS("Botas"),
    ACESSORIOS("Acessórios"),
    MASCOTES("Mascotes"),
    OVOS("Ovos"),
    ALIMENTOS("Alimentos"),
    POCOES("Poções"),
    MONTARIAS("Montarias"),
    SKINS("Skins"),
    EFEITOS("Efeitos"),
    EVENTO("Evento"),
    BAUS("Baús")
}

enum class PetFamily(val label: String) {
    COMUM("Animais Comuns"),
    FANTASTICA("Criaturas Fantásticas"),
    ESPECIAL("Criaturas Especiais")
}

enum class PetStage(val label: String, val requiredXp: Int) {
    OVO("Ovo", 0),
    FILHOTE("Filhote", 1),
    DESENVOLVIDO("Desenvolvido", 120),
    FORMA_ESPECIAL("Forma Especial", 320);

    companion object {
        fun forXp(xp: Int): PetStage = when {
            xp >= FORMA_ESPECIAL.requiredXp -> FORMA_ESPECIAL
            xp >= DESENVOLVIDO.requiredXp -> DESENVOLVIDO
            xp >= FILHOTE.requiredXp -> FILHOTE
            else -> OVO
        }
    }
}

enum class WeaponShape { NONE, SWORD, AXE, STAFF, DAGGER, BOW, SPEAR, HAMMER, SHIELD }
enum class ArmorStyle { ADVENTURER, MEDIEVAL, DRAGON, SHADOW, MAGE, CYBER }

data class RpgCatalogItem(
    val id: String,
    val name: String,
    val description: String,
    val category: RpgItemCategory,
    val rarity: ItemRarity,
    val priceGold: Int,
    val slot: EquipmentSlot? = null,
    val setId: String? = null,
    val armorStyle: ArmorStyle = ArmorStyle.ADVENTURER,
    val weaponShape: WeaponShape = WeaponShape.NONE,
    val primaryColorHex: Long = 0xFF792CFF,
    val accentColorHex: Long = 0xFFFFC447,
    val bonusLabel: String = "",
    val minLevel: Int = 1,
    val stackable: Boolean = false,
    val effectValue: Int = 0
)

data class PetSpeciesDef(
    val id: String,
    val name: String,
    val family: PetFamily,
    val rarity: ItemRarity,
    val personality: String,
    val description: String,
    val favoriteFoodId: String,
    val primaryColorHex: Long,
    val accentColorHex: Long,
    val buyPriceGold: Int? = null // Some direct buy, rarer via Eggs/Events
)

data class EggDef(
    val id: String,
    val name: String,
    val rarity: ItemRarity,
    val priceGold: Int,
    val description: String,
    val primaryColorHex: Long,
    val spotColorHex: Long,
    val questsToIncubate: Int,
    val dropTable: List<Pair<String, Int>> // speciesId to weight% (sums 100)
)

data class MountDef(
    val id: String,
    val name: String,
    val species: String,
    val rarity: ItemRarity,
    val priceGold: Int,
    val description: String,
    val bonusLabel: String,
    val primaryColorHex: Long,
    val accentColorHex: Long
)

data class ThematicSetDef(
    val id: String,
    val name: String,
    val description: String,
    val bonusLabel: String,
    val auraColorHex: Long,
    val requiredItemIds: List<String>
)

/**
 * Complete original ADM RPG Catalog — inspired by Habitica's depth, 100% original ADM art & naming.
 */
object RpgCatalog {

    val sets: List<ThematicSetDef> = listOf(
        ThematicSetDef(
            id = "set_dragon",
            name = "Conjunto do Dragão",
            description = "Escamas forjadas em chamas ancestrais.",
            bonusLabel = "+15% XP em Boss Quests • Aura de Fogo",
            auraColorHex = 0xFFFF6B35,
            requiredItemIds = listOf("head_dragon", "body_dragon", "hands_flame", "feet_dragon", "wpn_sword_flame", "back_fire_cape")
        ),
        ThematicSetDef(
            id = "set_imperial",
            name = "Conjunto Cavaleiro Real",
            description = "Armadura reluzente dos guardiões da cidadela.",
            bonusLabel = "+12% Gold em Dailies • Aura Dourada",
            auraColorHex = 0xFFFFC447,
            requiredItemIds = listOf("head_royal_crown", "body_royal", "legs_steel", "feet_steel", "wpn_sword_legend", "off_shield_royal")
        ),
        ThematicSetDef(
            id = "set_shadow",
            name = "Conjunto das Sombras",
            description = "Traje silencioso de quem fecha quests sem alarde.",
            bonusLabel = "+15% XP em Modo Foco • Aura Sombria",
            auraColorHex = 0xFF9B4DFF,
            requiredItemIds = listOf("head_shadow_mask", "body_shadow", "legs_shadow", "wpn_dagger_shadow", "back_shadow_cloak")
        ),
        ThematicSetDef(
            id = "set_arcane",
            name = "Conjunto Mago Arcano",
            description = "Vestes encantadas de sabedoria profunda.",
            bonusLabel = "+15% XP em Estudos • Aura Ciano",
            auraColorHex = 0xFF35C7F5,
            requiredItemIds = listOf("head_mage_hat", "body_mage", "wpn_staff_arcane", "neck_arcane_amulet")
        ),
        ThematicSetDef(
            id = "set_cyber",
            name = "Conjunto Cyber Neon",
            description = "Exoesqueleto futurista de alta frequência.",
            bonusLabel = "+10% XP e Gold Geral • Aura Neon",
            auraColorHex = 0xFF36D99A,
            requiredItemIds = listOf("head_cyber_visor", "body_cyber", "hands_cyber", "feet_cyber", "wpn_sword_crystal")
        )
    )

    val items: List<RpgCatalogItem> = listOf(
        // === ARMAS: ESPADAS (7) ===
        RpgCatalogItem("wpn_sword_basic", "Espada Básica", "Lâmina inicial de treinamento do lobby.", RpgItemCategory.ARMAS, ItemRarity.COMUM, 80, EquipmentSlot.MAIN_WEAPON, weaponShape = WeaponShape.SWORD, primaryColorHex = 0xFFB8C4DC, accentColorHex = 0xFF8C5A3C, bonusLabel = "+2 Foco"),
        RpgCatalogItem("wpn_sword_iron", "Espada de Ferro", "Fio confiável para encarar dailies.", RpgItemCategory.ARMAS, ItemRarity.COMUM, 140, EquipmentSlot.MAIN_WEAPON, weaponShape = WeaponShape.SWORD, primaryColorHex = 0xFF9AA7BD, accentColorHex = 0xFF6B4226, bonusLabel = "+4 Foco"),
        RpgCatalogItem("wpn_sword_steel", "Espada de Aço", "Forjada em aço temperado de cavaleiro.", RpgItemCategory.ARMAS, ItemRarity.INCOMUM, 240, EquipmentSlot.MAIN_WEAPON, weaponShape = WeaponShape.SWORD, primaryColorHex = 0xFFE2ECFF, accentColorHex = 0xFF287DFA, bonusLabel = "+6 Foco"),
        RpgCatalogItem("wpn_sword_crystal", "Espada de Cristal", "Lâmina translúcida que brilha com energia pura.", RpgItemCategory.ARMAS, ItemRarity.RARO, 420, EquipmentSlot.MAIN_WEAPON, setId = "set_cyber", weaponShape = WeaponShape.SWORD, primaryColorHex = 0xFF35C7F5, accentColorHex = 0xFF792CFF, bonusLabel = "+10% XP Foco"),
        RpgCatalogItem("wpn_sword_flame", "Espada Flamejante", "Fogo perpétuo forjado para derreter procrastinação.", RpgItemCategory.ARMAS, ItemRarity.EPICO, 680, EquipmentSlot.MAIN_WEAPON, setId = "set_dragon", weaponShape = WeaponShape.SWORD, primaryColorHex = 0xFFFF6B35, accentColorHex = 0xFFFFC447, bonusLabel = "+12% XP Difícil"),
        RpgCatalogItem("wpn_sword_shadow", "Espada Sombria", "Lâmina violeta que corta distrações instantaneamente.", RpgItemCategory.ARMAS, ItemRarity.EPICO, 740, EquipmentSlot.MAIN_WEAPON, weaponShape = WeaponShape.SWORD, primaryColorHex = 0xFF792CFF, accentColorHex = 0xFFE85ACB, bonusLabel = "+12% Disciplina"),
        RpgCatalogItem("wpn_sword_legend", "Espada Lendária do ADM", "Relíquia dourada dos verdadeiros Chads da disciplina.", RpgItemCategory.ARMAS, ItemRarity.LENDARIO, 1350, EquipmentSlot.MAIN_WEAPON, setId = "set_imperial", weaponShape = WeaponShape.SWORD, primaryColorHex = 0xFFFFC447, accentColorHex = 0xFF35C7F5, bonusLabel = "+18% XP & Gold"),

        // === ARMAS: MACHADOS (5) ===
        RpgCatalogItem("wpn_axe_wood", "Machado de Madeira", "Simples, mas já derruba tarefas paradas.", RpgItemCategory.ARMAS, ItemRarity.COMUM, 90, EquipmentSlot.MAIN_WEAPON, weaponShape = WeaponShape.AXE, primaryColorHex = 0xFFA6744C, accentColorHex = 0xFF8A94A8, bonusLabel = "+2 Energia"),
        RpgCatalogItem("wpn_axe_battle", "Machado de Batalha", "Lâmina dupla pesada de guerreiro.", RpgItemCategory.ARMAS, ItemRarity.INCOMUM, 250, EquipmentSlot.MAIN_WEAPON, weaponShape = WeaponShape.AXE, primaryColorHex = 0xFFB0BCD4, accentColorHex = 0xFFF35A70, bonusLabel = "+6 Energia"),
        RpgCatalogItem("wpn_axe_runic", "Machado Rúnico", "Runas violetas gravadas na lâmina.", RpgItemCategory.ARMAS, ItemRarity.RARO, 440, EquipmentSlot.MAIN_WEAPON, weaponShape = WeaponShape.AXE, primaryColorHex = 0xFF8C52FF, accentColorHex = 0xFF35C7F5, bonusLabel = "+10% Boss DMG"),
        RpgCatalogItem("wpn_axe_ice", "Machado de Gelo", "Gelo eterno que mantém a mente fria sob pressão.", RpgItemCategory.ARMAS, ItemRarity.EPICO, 690, EquipmentSlot.MAIN_WEAPON, weaponShape = WeaponShape.AXE, primaryColorHex = 0xFF7CE8FF, accentColorHex = 0xFF287DFA, bonusLabel = "+12% Foco"),
        RpgCatalogItem("wpn_axe_legend", "Machado Lendário Titã", "Machado mítico capaz de partir qualquer Boss.", RpgItemCategory.ARMAS, ItemRarity.LENDARIO, 1300, EquipmentSlot.MAIN_WEAPON, weaponShape = WeaponShape.AXE, primaryColorHex = 0xFFFFC447, accentColorHex = 0xFFF35A70, bonusLabel = "+20% Boss XP"),

        // === ARMAS: CAJADOS (5) ===
        RpgCatalogItem("wpn_staff_magic", "Cajado Mágico", "Canaliza concentração para estudos.", RpgItemCategory.ARMAS, ItemRarity.COMUM, 120, EquipmentSlot.MAIN_WEAPON, weaponShape = WeaponShape.STAFF, primaryColorHex = 0xFF8C5A3C, accentColorHex = 0xFFA84AFF, bonusLabel = "+4 Sabedoria"),
        RpgCatalogItem("wpn_staff_fire", "Cajado de Fogo", "Orbe solar ardente no topo.", RpgItemCategory.ARMAS, ItemRarity.RARO, 390, EquipmentSlot.MAIN_WEAPON, weaponShape = WeaponShape.STAFF, primaryColorHex = 0xFF6B3A2E, accentColorHex = 0xFFFF6B35, bonusLabel = "+10% Energia"),
        RpgCatalogItem("wpn_staff_ice", "Cajado de Gelo", "Cristal glacial de clareza mental.", RpgItemCategory.ARMAS, ItemRarity.RARO, 410, EquipmentSlot.MAIN_WEAPON, weaponShape = WeaponShape.STAFF, primaryColorHex = 0xFF2E4A6B, accentColorHex = 0xFF35C7F5, bonusLabel = "+10% Sabedoria"),
        RpgCatalogItem("wpn_staff_arcane", "Cajado Arcano", "Artefato púrpura de alto nível intelectual.", RpgItemCategory.ARMAS, ItemRarity.EPICO, 720, EquipmentSlot.MAIN_WEAPON, setId = "set_arcane", weaponShape = WeaponShape.STAFF, primaryColorHex = 0xFF5A21B5, accentColorHex = 0xFF35C7F5, bonusLabel = "+15% Estudos"),
        RpgCatalogItem("wpn_staff_ancestral", "Cajado Ancestral", "Relíquia cósmica dos mestres do tempo.", RpgItemCategory.ARMAS, ItemRarity.MITICO, 1950, EquipmentSlot.MAIN_WEAPON, weaponShape = WeaponShape.STAFF, primaryColorHex = 0xFFFFC447, accentColorHex = 0xFFFF4D94, bonusLabel = "+22% XP Geral"),

        // === ARMAS ALTERNATIVAS (4) ===
        RpgCatalogItem("wpn_dagger_shadow", "Adaga Sombria", "Ágil e letal para micro-quests rápidas.", RpgItemCategory.ARMAS, ItemRarity.RARO, 350, EquipmentSlot.MAIN_WEAPON, setId = "set_shadow", weaponShape = WeaponShape.DAGGER, primaryColorHex = 0xFF3F2B63, accentColorHex = 0xFFE85ACB, bonusLabel = "+10% Quests Rápidas"),
        RpgCatalogItem("wpn_bow_elven", "Arco Élfico", "Precisão absoluta em metas semanais.", RpgItemCategory.ARMAS, ItemRarity.RARO, 400, EquipmentSlot.MAIN_WEAPON, weaponShape = WeaponShape.BOW, primaryColorHex = 0xFF36D99A, accentColorHex = 0xFFFFC447, bonusLabel = "+10% Semanais"),
        RpgCatalogItem("wpn_spear_celestial", "Lança Celestial", "Alcança objetivos distantes com brilho dourado.", RpgItemCategory.ARMAS, ItemRarity.EPICO, 670, EquipmentSlot.MAIN_WEAPON, weaponShape = WeaponShape.SPEAR, primaryColorHex = 0xFFFFD86B, accentColorHex = 0xFF35C7F5, bonusLabel = "+12% Campanhas"),
        RpgCatalogItem("wpn_hammer_titan", "Martelo do Titã", "Impacto brutal contra procrastinação crônica.", RpgItemCategory.ARMAS, ItemRarity.LENDARIO, 1220, EquipmentSlot.MAIN_WEAPON, weaponShape = WeaponShape.HAMMER, primaryColorHex = 0xFF6B7B99, accentColorHex = 0xFFFFC447, bonusLabel = "+18% Disciplina"),

        // === ARMA SECUNDÁRIA / ESCUDOS (4) ===
        RpgCatalogItem("off_shield_iron", "Escudo de Ferro", "Proteção clássica contra distrações.", RpgItemCategory.ARMADURAS, ItemRarity.COMUM, 130, EquipmentSlot.OFF_HAND, weaponShape = WeaponShape.SHIELD, primaryColorHex = 0xFF8C9BB5, accentColorHex = 0xFF287DFA, bonusLabel = "+4 Defesa AFK"),
        RpgCatalogItem("off_shield_royal", "Escudo Real Dourado", "Brasão de ouro dos campeões.", RpgItemCategory.ARMADURAS, ItemRarity.EPICO, 620, EquipmentSlot.OFF_HAND, setId = "set_imperial", weaponShape = WeaponShape.SHIELD, primaryColorHex = 0xFF287DFA, accentColorHex = 0xFFFFC447, bonusLabel = "+12% Streak"),
        RpgCatalogItem("off_shield_cyber", "Escudo Holográfico", "Barreira de plasma ciano anti-notificações.", RpgItemCategory.ARMADURAS, ItemRarity.RARO, 430, EquipmentSlot.OFF_HAND, weaponShape = WeaponShape.SHIELD, primaryColorHex = 0xFF35C7F5, accentColorHex = 0xFF792CFF, bonusLabel = "+10% Modo Foco"),
        RpgCatalogItem("off_dagger_twin", "Adaga Gêmea", "Par perfeito para builds de assassino.", RpgItemCategory.ARMAS, ItemRarity.RARO, 360, EquipmentSlot.OFF_HAND, weaponShape = WeaponShape.DAGGER, primaryColorHex = 0xFF4F2E85, accentColorHex = 0xFFFF4D94, bonusLabel = "+8% Velocidade"),

        // === CAPACETES / CABEÇA (7) ===
        RpgCatalogItem("head_iron", "Capacete de Ferro", "Elmo medieval básico resistente.", RpgItemCategory.CAPACETES, ItemRarity.COMUM, 120, EquipmentSlot.HEAD, armorStyle = ArmorStyle.MEDIEVAL, primaryColorHex = 0xFF8C9BB5, accentColorHex = 0xFF4E5B73, bonusLabel = "+3 Disciplina"),
        RpgCatalogItem("head_royal_crown", "Coroa Imperial", "Coroa dourada digna de quem lidera a própria vida.", RpgItemCategory.CAPACETES, ItemRarity.LENDARIO, 1150, EquipmentSlot.HEAD, setId = "set_imperial", armorStyle = ArmorStyle.MEDIEVAL, primaryColorHex = 0xFFFFC447, accentColorHex = 0xFF35C7F5, bonusLabel = "+15% Aura"),
        RpgCatalogItem("head_dragon", "Capacete de Dragão", "Elmo com chifres forjado em escamas rubras.", RpgItemCategory.CAPACETES, ItemRarity.EPICO, 680, EquipmentSlot.HEAD, setId = "set_dragon", armorStyle = ArmorStyle.DRAGON, primaryColorHex = 0xFFD9384A, accentColorHex = 0xFFFFC447, bonusLabel = "+12% Foco"),
        RpgCatalogItem("head_shadow_mask", "Capuz das Sombras", "Capuz sombrio com olhos violetas brilhantes.", RpgItemCategory.CAPACETES, ItemRarity.RARO, 380, EquipmentSlot.HEAD, setId = "set_shadow", armorStyle = ArmorStyle.SHADOW, primaryColorHex = 0xFF281945, accentColorHex = 0xFFA84AFF, bonusLabel = "+8% Foco"),
        RpgCatalogItem("head_mage_hat", "Chapéu de Mago Arcano", "Chapéu pontudo clássico com faixa dourada.", RpgItemCategory.CAPACETES, ItemRarity.RARO, 360, EquipmentSlot.HEAD, setId = "set_arcane", armorStyle = ArmorStyle.MAGE, primaryColorHex = 0xFF4B20A6, accentColorHex = 0xFFFFC447, bonusLabel = "+10% Sabedoria"),
        RpgCatalogItem("head_cyber_visor", "Visor Cyber Neon", "Óculos táticos com HUD luminoso verde-ciano.", RpgItemCategory.CAPACETES, ItemRarity.EPICO, 580, EquipmentSlot.HEAD, setId = "set_cyber", armorStyle = ArmorStyle.CYBER, primaryColorHex = 0xFF1A2238, accentColorHex = 0xFF36D99A, bonusLabel = "+12% Foco Tech"),
        RpgCatalogItem("head_explorer", "Bandana de Explorador", "Leve e estilosa para aventureiros.", RpgItemCategory.CAPACETES, ItemRarity.COMUM, 95, EquipmentSlot.HEAD, armorStyle = ArmorStyle.ADVENTURER, primaryColorHex = 0xFFE05263, accentColorHex = 0xFFFFC447, bonusLabel = "+3 Energia"),

        // === ARMADURAS & ROUPAS / CORPO (9) ===
        RpgCatalogItem("body_adventurer", "Túnica de Explorador", "Roupa clássica azul de aventureiro.", RpgItemCategory.ROUPAS, ItemRarity.COMUM, 100, EquipmentSlot.BODY, armorStyle = ArmorStyle.ADVENTURER, primaryColorHex = 0xFF287DFA, accentColorHex = 0xFFFFC447, bonusLabel = "+3 Geral"),
        RpgCatalogItem("body_iron", "Armadura de Ferro", "Placas medievais sólidas para iniciantes.", RpgItemCategory.ARMADURAS, ItemRarity.COMUM, 160, EquipmentSlot.BODY, armorStyle = ArmorStyle.MEDIEVAL, primaryColorHex = 0xFF8896AE, accentColorHex = 0xFF4F5D75, bonusLabel = "+5 Disciplina"),
        RpgCatalogItem("body_royal", "Armadura Real", "Aço polido com adornos em ouro puro.", RpgItemCategory.ARMADURAS, ItemRarity.LENDARIO, 1280, EquipmentSlot.BODY, setId = "set_imperial", armorStyle = ArmorStyle.MEDIEVAL, primaryColorHex = 0xFFDCE6FA, accentColorHex = 0xFFFFC447, bonusLabel = "+16% XP & Gold"),
        RpgCatalogItem("body_elven", "Armadura Élfica", "Leve, elegante e verde-esmeralda.", RpgItemCategory.ARMADURAS, ItemRarity.RARO, 430, EquipmentSlot.BODY, armorStyle = ArmorStyle.ADVENTURER, primaryColorHex = 0xFF228B6B, accentColorHex = 0xFFFFD86B, bonusLabel = "+10% Energia"),
        RpgCatalogItem("body_dragon", "Armadura de Dragão", "Escamas impenetráveis com núcleo flamejante.", RpgItemCategory.ARMADURAS, ItemRarity.EPICO, 790, EquipmentSlot.BODY, setId = "set_dragon", armorStyle = ArmorStyle.DRAGON, primaryColorHex = 0xFFB8263C, accentColorHex = 0xFFFFA834, bonusLabel = "+14% Boss XP"),
        RpgCatalogItem("body_shadow", "Armadura das Sombras", "Placa do cavaleiro negro com linhas neon violeta.", RpgItemCategory.ARMADURAS, ItemRarity.EPICO, 760, EquipmentSlot.BODY, setId = "set_shadow", armorStyle = ArmorStyle.SHADOW, primaryColorHex = 0xFF1F1638, accentColorHex = 0xFFA84AFF, bonusLabel = "+14% Foco"),
        RpgCatalogItem("body_mage", "Robe de Mago Arcano", "Manto profundo com runas cósmicas brilhantes.", RpgItemCategory.ROUPAS, ItemRarity.RARO, 450, EquipmentSlot.BODY, setId = "set_arcane", armorStyle = ArmorStyle.MAGE, primaryColorHex = 0xFF4C22B0, accentColorHex = 0xFF35C7F5, bonusLabel = "+12% Sabedoria"),
        RpgCatalogItem("body_cyber", "Traje Cyber Neon", "Armadura tecnológica preta com trilhas ciano-neon.", RpgItemCategory.ARMADURAS, ItemRarity.EPICO, 780, EquipmentSlot.BODY, setId = "set_cyber", armorStyle = ArmorStyle.CYBER, primaryColorHex = 0xFF141B2D, accentColorHex = 0xFF36D99A, bonusLabel = "+14% Produtividade"),
        RpgCatalogItem("body_celestial", "Armadura Celestial Mítica", "Forjada em luz estelar para lendas do ADM.", RpgItemCategory.SKINS, ItemRarity.MITICO, 2100, EquipmentSlot.BODY, armorStyle = ArmorStyle.DRAGON, primaryColorHex = 0xFF6B38FF, accentColorHex = 0xFFFFD659, bonusLabel = "+25% Aura & XP"),

        // === PERNAS, PÉS & MÃOS (7) ===
        RpgCatalogItem("legs_traveler", "Calças de Viajante", "Confortáveis para longas jornadas.", RpgItemCategory.ROUPAS, ItemRarity.COMUM, 85, EquipmentSlot.LEGS, primaryColorHex = 0xFF2D4B7A, accentColorHex = 0xFF8C5A3C, bonusLabel = "+2 Energia"),
        RpgCatalogItem("legs_steel", "Grevas de Aço Real", "Proteção articulada de cavaleiro.", RpgItemCategory.ARMADURAS, ItemRarity.RARO, 320, EquipmentSlot.LEGS, setId = "set_imperial", primaryColorHex = 0xFFB8C4DC, accentColorHex = 0xFFFFC447, bonusLabel = "+6 Disciplina"),
        RpgCatalogItem("legs_shadow", "Calças Sombrias", "Tecido leve para movimentos ágeis.", RpgItemCategory.ROUPAS, ItemRarity.RARO, 310, EquipmentSlot.LEGS, setId = "set_shadow", primaryColorHex = 0xFF1A1230, accentColorHex = 0xFFA84AFF, bonusLabel = "+6 Foco"),
        RpgCatalogItem("feet_steel", "Botas de Aço", "Passos firmes rumo às metas.", RpgItemCategory.BOTAS, ItemRarity.INCOMUM, 210, EquipmentSlot.FEET, setId = "set_imperial", primaryColorHex = 0xFF7B8BB5, accentColorHex = 0xFFFFC447, bonusLabel = "+5 Disciplina"),
        RpgCatalogItem("feet_dragon", "Botas de Batalha do Dragão", "Rastro incandescente de determinação.", RpgItemCategory.BOTAS, ItemRarity.EPICO, 540, EquipmentSlot.FEET, setId = "set_dragon", primaryColorHex = 0xFFA32035, accentColorHex = 0xFFFFA834, bonusLabel = "+10% Energia"),
        RpgCatalogItem("feet_cyber", "Botas Gravitacionais", "Propulsores neon para acelerar entregas.", RpgItemCategory.BOTAS, ItemRarity.RARO, 390, EquipmentSlot.FEET, setId = "set_cyber", primaryColorHex = 0xFF1B2742, accentColorHex = 0xFF36D99A, bonusLabel = "+8% Velocidade"),
        RpgCatalogItem("hands_flame", "Luvas Flamejantes", "Manoplas de fogo do conjunto do dragão.", RpgItemCategory.ACESSORIOS, ItemRarity.EPICO, 510, EquipmentSlot.HANDS, setId = "set_dragon", primaryColorHex = 0xFFD9384A, accentColorHex = 0xFFFFC447, bonusLabel = "+10% Foco"),
        RpgCatalogItem("hands_cyber", "Luvas Cibernéticas", "Precisão cirúrgica em cada tarefa.", RpgItemCategory.ACESSORIOS, ItemRarity.RARO, 340, EquipmentSlot.HANDS, setId = "set_cyber", primaryColorHex = 0xFF1C2947, accentColorHex = 0xFF35C7F5, bonusLabel = "+8% Foco"),

        // === COSTAS, PESCOÇO & ACESSÓRIOS (8) ===
        RpgCatalogItem("back_red_cape", "Capa Vermelha Clássica", "A icônica capa do aventureiro ADM.", RpgItemCategory.ROUPAS, ItemRarity.COMUM, 110, EquipmentSlot.BACK, primaryColorHex = 0xFFD6324A, accentColorHex = 0xFFFFC447, bonusLabel = "+4 Aura"),
        RpgCatalogItem("back_fire_cape", "Capa de Fogo do Dragão", "Manto flamejante que tremula com energia.", RpgItemCategory.EFEITOS, ItemRarity.EPICO, 640, EquipmentSlot.BACK, setId = "set_dragon", primaryColorHex = 0xFFFF5E2B, accentColorHex = 0xFFFFD15C, bonusLabel = "+12% Aura"),
        RpgCatalogItem("back_shadow_cloak", "Manto das Sombras", "Envolve o personagem em névoa violeta.", RpgItemCategory.ROUPAS, ItemRarity.RARO, 370, EquipmentSlot.BACK, setId = "set_shadow", primaryColorHex = 0xFF28164A, accentColorHex = 0xFFA84AFF, bonusLabel = "+9% Foco"),
        RpgCatalogItem("back_angel_wings", "Asas Celestiais", "Asas pixeladas luminosas de raridade mítica.", RpgItemCategory.EFEITOS, ItemRarity.MITICO, 1850, EquipmentSlot.BACK, primaryColorHex = 0xFFF8F6FF, accentColorHex = 0xFF35C7F5, bonusLabel = "+20% Aura Mítica"),
        RpgCatalogItem("neck_arcane_amulet", "Amuleto Arcano", "Cristal flutuante de sabedoria.", RpgItemCategory.ACESSORIOS, ItemRarity.RARO, 340, EquipmentSlot.NECK, setId = "set_arcane", primaryColorHex = 0xFF35C7F5, accentColorHex = 0xFFFFC447, bonusLabel = "+9% Sabedoria"),
        RpgCatalogItem("acc_ring_clutch", "Anel do Clutch", "Concede moedas extras em entregas difíceis.", RpgItemCategory.ACESSORIOS, ItemRarity.LENDARIO, 950, EquipmentSlot.ACCESSORY, primaryColorHex = 0xFFFFC447, accentColorHex = 0xFFF35A70, bonusLabel = "+15% Gold"),
        RpgCatalogItem("acc_event_halo", "Aura de Evento Estelar", "Efeito cósmico exclusivo de temporada.", RpgItemCategory.EVENTO, ItemRarity.LENDARIO, 1100, EquipmentSlot.ACCESSORY, primaryColorHex = 0xFFE85ACB, accentColorHex = 0xFF35C7F5, bonusLabel = "+15% XP Evento"),
        RpgCatalogItem("chest_mystery", "Baú do Tesouro ADM", "Contém 1 item raro ou 250–500 Gold (drop transparente).", RpgItemCategory.BAUS, ItemRarity.EPICO, 480, stackable = true, primaryColorHex = 0xFFFFC447, accentColorHex = 0xFF792CFF, bonusLabel = "55% Item Raro • 30% Épico • 15% Lendário"),

        // === ALIMENTOS PARA MASCOTES (9) ===
        RpgCatalogItem("food_meat", "Carne Fresca", "Favorita de Lobos, Cachorros e Dragões.", RpgItemCategory.ALIMENTOS, ItemRarity.COMUM, 20, stackable = true, effectValue = 25, primaryColorHex = 0xFFD94A58, accentColorHex = 0xFFF5D5C8, bonusLabel = "+25 XP Pet (2x se favorita)"),
        RpgCatalogItem("food_fish", "Peixe Dourado", "Irresistível para Gatos, Grifos e Corujas.", RpgItemCategory.ALIMENTOS, ItemRarity.COMUM, 20, stackable = true, effectValue = 25, primaryColorHex = 0xFF35C7F5, accentColorHex = 0xFFFFD86B, bonusLabel = "+25 XP Pet (2x se favorita)"),
        RpgCatalogItem("food_carrot", "Cenoura Crocante", "Lanche saudável de Coelhos e Unicórnios.", RpgItemCategory.ALIMENTOS, ItemRarity.COMUM, 15, stackable = true, effectValue = 20, primaryColorHex = 0xFFFF8C38, accentColorHex = 0xFF36D99A, bonusLabel = "+20 XP Pet (2x se favorita)"),
        RpgCatalogItem("food_apple", "Maçã Encantada", "Fruta fresca adorada por Raposas e Cavalos.", RpgItemCategory.ALIMENTOS, ItemRarity.COMUM, 20, stackable = true, effectValue = 25, primaryColorHex = 0xFFF35A70, accentColorHex = 0xFF36D99A, bonusLabel = "+25 XP Pet (2x se favorita)"),
        RpgCatalogItem("food_magic_fruit", "Fruta Mágica", "Brilha com poeira estelar violeta.", RpgItemCategory.ALIMENTOS, ItemRarity.INCOMUM, 40, stackable = true, effectValue = 45, primaryColorHex = 0xFFA84AFF, accentColorHex = 0xFF35C7F5, bonusLabel = "+45 XP Pet (2x se favorita)"),
        RpgCatalogItem("food_gold_meat", "Carne Dourada", "Banquete luxuoso para grandes evoluções.", RpgItemCategory.ALIMENTOS, ItemRarity.RARO, 75, stackable = true, effectValue = 80, primaryColorHex = 0xFFFFC447, accentColorHex = 0xFFD98218, bonusLabel = "+80 XP Pet (2x se favorita)"),
        RpgCatalogItem("food_sweet", "Doce Encantado", "Favorito de Slimes e Espíritos Mágicos.", RpgItemCategory.ALIMENTOS, ItemRarity.INCOMUM, 35, stackable = true, effectValue = 40, primaryColorHex = 0xFFE85ACB, accentColorHex = 0xFFF8F6FF, bonusLabel = "+40 XP Pet (2x se favorita)"),
        RpgCatalogItem("food_nectar", "Néctar Celestial", "Alimento sagrado de Fênix e Unicórnios.", RpgItemCategory.ALIMENTOS, ItemRarity.RARO, 70, stackable = true, effectValue = 75, primaryColorHex = 0xFFFFE07D, accentColorHex = 0xFF35C7F5, bonusLabel = "+75 XP Pet (2x se favorita)"),
        RpgCatalogItem("food_elemental", "Energia Elemental", "Nutre Golens, Demônios e Criaturas Celestiais.", RpgItemCategory.ALIMENTOS, ItemRarity.EPICO, 80, stackable = true, effectValue = 120, primaryColorHex = 0xFF35C7F5, accentColorHex = 0xFFA84AFF, bonusLabel = "+120 XP Pet (2x se favorita)"),

        // === POÇÕES & CONSUMÍVEIS (8) ===
        RpgCatalogItem("pot_xp", "Poção de XP", "Aumenta +50% o XP das quests por 1 hora.", RpgItemCategory.POCOES, ItemRarity.RARO, 100, stackable = true, effectValue = 50, primaryColorHex = 0xFF287DFA, accentColorHex = 0xFFF35A70, bonusLabel = "+50% XP por 1h"),
        RpgCatalogItem("pot_energy", "Poção de Energia", "Eleva Energia e Foco em +2 permanentemente.", RpgItemCategory.POCOES, ItemRarity.INCOMUM, 120, stackable = true, effectValue = 2, primaryColorHex = 0xFF36D99A, accentColorHex = 0xFF35C7F5, bonusLabel = "+2 Energia & Foco"),
        RpgCatalogItem("pot_luck", "Poção de Sorte", "Ativa bônus de +20% Gold por 1 hora.", RpgItemCategory.POCOES, ItemRarity.RARO, 140, stackable = true, effectValue = 20, primaryColorHex = 0xFFFFC447, accentColorHex = 0xFF36D99A, bonusLabel = "+20% Gold por 1h"),
        RpgCatalogItem("pot_pet_xp", "Poção de XP de Mascote", "Concede +100 XP instantâneo ao mascote ativo.", RpgItemCategory.POCOES, ItemRarity.RARO, 130, stackable = true, effectValue = 100, primaryColorHex = 0xFFE85ACB, accentColorHex = 0xFFFFC447, bonusLabel = "+100 XP no Pet Ativo"),
        RpgCatalogItem("pot_evolution", "Poção de Evolução", "Avança imediatamente o mascote ativo para o próximo estágio!", RpgItemCategory.POCOES, ItemRarity.EPICO, 300, stackable = true, effectValue = 200, primaryColorHex = 0xFFA84AFF, accentColorHex = 0xFFFFC447, bonusLabel = "Evolução Instantânea de Pet"),
        RpgCatalogItem("pot_transform", "Poção de Aura Estelar", "Concede +5 de Carisma/Aura ao personagem.", RpgItemCategory.POCOES, ItemRarity.EPICO, 260, stackable = true, effectValue = 5, primaryColorHex = 0xFF35C7F5, accentColorHex = 0xFFE85ACB, bonusLabel = "+5 Carisma/Aura"),
        RpgCatalogItem("pot_protect", "Poção de Proteção", "Protege seu streak contra 1 dia sem quests.", RpgItemCategory.POCOES, ItemRarity.RARO, 180, stackable = true, effectValue = 1, primaryColorHex = 0xFF287DFA, accentColorHex = 0xFFF8F6FF, bonusLabel = "+1 Dia de Streak Seguro"),
        RpgCatalogItem("pot_reward", "Poção de Recompensa", "Bônus imediato de +150 XP no personagem.", RpgItemCategory.POCOES, ItemRarity.INCOMUM, 110, stackable = true, effectValue = 150, primaryColorHex = 0xFFFFC447, accentColorHex = 0xFFA84AFF, bonusLabel = "+150 XP Imediato")
    )

    val petSpecies: List<PetSpeciesDef> = listOf(
        // Comuns (7)
        PetSpeciesDef("pet_dog", "Cachorro Caramelo", PetFamily.COMUM, ItemRarity.COMUM, "Leal e empolgado", "Sempre comemora cada daily concluída.", "food_meat", 0xFFD9944A, 0xFFF5D8B3, 180),
        PetSpeciesDef("pet_cat", "Gato Místico", PetFamily.COMUM, ItemRarity.COMUM, "Elegante e observador", "Julga silenciosamente quando você abre o TikTok.", "food_fish", 0xFF7D6B9E, 0xFF35C7F5, 180),
        PetSpeciesDef("pet_fox", "Raposa Rubra", PetFamily.COMUM, ItemRarity.INCOMUM, "Esperta e ágil", "Especialista em side quests rápidas.", "food_apple", 0xFFE86A33, 0xFFF8F6FF, 260),
        PetSpeciesDef("pet_wolf", "Lobo Sombrio", PetFamily.COMUM, ItemRarity.RARO, "Focado e protetor", "Uiva quando você inicia um Boss Fight.", "food_meat", 0xFF5D6A8A, 0xFFA84AFF, 380),
        PetSpeciesDef("pet_rabbit", "Coelho Saltitante", PetFamily.COMUM, ItemRarity.COMUM, "Veloz e curioso", "Mantém seu ritmo diário leve e rápido.", "food_carrot", 0xFFEAE6F5, 0xFFE85ACB, 160),
        PetSpeciesDef("pet_owl", "Coruja Arcana", PetFamily.COMUM, ItemRarity.INCOMUM, "Sábia e noturna", "Companheira ideal para sessões de estudo.", "food_fish", 0xFF9C7248, 0xFFFFC447, 270),
        PetSpeciesDef("pet_arctic_fox", "Raposa-do-Ártico", PetFamily.COMUM, ItemRarity.RARO, "Serena e glacial", "Mantém a calma em dias de agenda lotada.", "food_magic_fruit", 0xFFDFF6FF, 0xFF35C7F5, 410),
        // Fantásticas (8)
        PetSpeciesDef("pet_dragon", "Dragão Rubro", PetFamily.FANTASTICA, ItemRarity.EPICO, "Destemido e flamejante", "Cospe faíscas cada vez que você bate uma meta.", "food_gold_meat", 0xFFD9384A, 0xFFFFC447),
        PetSpeciesDef("pet_phoenix", "Fênix Solar", PetFamily.FANTASTICA, ItemRarity.LENDARIO, "Resiliente e radiante", "Renasce ainda mais forte após qualquer tropeço.", "food_nectar", 0xFFFF7A29, 0xFFFFE07D),
        PetSpeciesDef("pet_griffin", "Grifo Real", PetFamily.FANTASTICA, ItemRarity.EPICO, "Nobre e vigilante", "Guardião das grandes campanhas.", "food_fish", 0xFFD4A24C, 0xFFF8F6FF),
        PetSpeciesDef("pet_unicorn", "Unicórnio Estelar", PetFamily.FANTASTICA, ItemRarity.EPICO, "Puro e luminoso", "Espalha brilho violeta pela sua jornada.", "food_nectar", 0xFFF8F6FF, 0xFFE85ACB),
        PetSpeciesDef("pet_slime", "Slime Cósmico", PetFamily.FANTASTICA, ItemRarity.INCOMUM, "Saltitante e caótico", "Absorve preguiça e transforma em XP.", "food_sweet", 0xFF36D99A, 0xFF35C7F5, 240),
        PetSpeciesDef("pet_imp", "Pequeno Demônio", PetFamily.FANTASTICA, ItemRarity.RARO, "Provocador estilo ADM", "Ri alto se você adiar o alarme.", "food_elemental", 0xFF9B2652, 0xFFFFC447),
        PetSpeciesDef("pet_spirit", "Espírito Mágico", PetFamily.FANTASTICA, ItemRarity.RARO, "Etéreo e calmo", "Guia sua concentração em Deep Work.", "food_sweet", 0xFF35C7F5, 0xFFA84AFF),
        PetSpeciesDef("pet_golem", "Golem de Cristal", PetFamily.FANTASTICA, ItemRarity.EPICO, "Inabalável", "Pura constância: nunca quebra um streak.", "food_elemental", 0xFF6B7B99, 0xFF35C7F5),
        // Especial / Mítica (1)
        PetSpeciesDef("pet_celestial_dragon", "Dragão Celestial", PetFamily.ESPECIAL, ItemRarity.MITICO, "Soberano cósmico", "Criatura secreta lendária de aura estelar.", "food_elemental", 0xFF792CFF, 0xFFFFC447)
    )

    val eggs: List<EggDef> = listOf(
        EggDef("egg_common", "Ovo Comum", ItemRarity.COMUM, 120, "Choca animais companheiros leais.", 0xFFE5DFC5, 0xFF8C5A3C, 0, listOf("pet_dog" to 30, "pet_cat" to 30, "pet_rabbit" to 25, "pet_owl" to 15)),
        EggDef("egg_rare", "Ovo Raro", ItemRarity.RARO, 280, "Alta chance de criaturas ágeis e raras.", 0xFF287DFA, 0xFF35C7F5, 0, listOf("pet_fox" to 30, "pet_wolf" to 30, "pet_arctic_fox" to 25, "pet_slime" to 15)),
        EggDef("egg_epic", "Ovo Épico", ItemRarity.EPICO, 500, "Contém criaturas fantásticas poderosas.", 0xFF792CFF, 0xFFE85ACB, 0, listOf("pet_dragon" to 30, "pet_griffin" to 25, "pet_unicorn" to 25, "pet_golem" to 20)),
        EggDef("egg_elemental", "Ovo Elemental", ItemRarity.EPICO, 600, "Vibra com fogo, gelo e magia pura.", 0xFF35C7F5, 0xFFFF6B35, 0, listOf("pet_spirit" to 35, "pet_imp" to 25, "pet_golem" to 20, "pet_phoenix" to 20)),
        EggDef("egg_mystery", "Ovo Misterioso", ItemRarity.RARO, 450, "Qualquer espécie pode nascer — inclusive a Mítica!", 0xFF432180, 0xFFFFC447, 0, listOf("pet_slime" to 25, "pet_fox" to 25, "pet_imp" to 20, "pet_dragon" to 18, "pet_phoenix" to 8, "pet_celestial_dragon" to 4)),
        EggDef("egg_legendary", "Ovo Lendário", ItemRarity.LENDARIO, 900, "Garante criatura Épica, Lendária ou Mítica.", 0xFFFFC447, 0xFFFF4D94, 0, listOf("pet_dragon" to 35, "pet_phoenix" to 35, "pet_unicorn" to 18, "pet_celestial_dragon" to 12)),
        EggDef("egg_event", "Ovo de Evento Estelar", ItemRarity.MITICO, 1100, "Edição especial da Temporada Era do Farm.", 0xFFFF4D94, 0xFF35C7F5, 0, listOf("pet_phoenix" to 40, "pet_celestial_dragon" to 35, "pet_dragon" to 25))
    )

    val mounts: List<MountDef> = listOf(
        MountDef("mount_horse", "Cavalo Real", "Cavalo", ItemRarity.COMUM, 500, "Montaria clássica dos cavaleiros da cidadela.", "+5% Velocidade de Progresso", 0xFF9E663B, 0xFFFFC447),
        MountDef("mount_wolf", "Lobo Gigante", "Lobo", ItemRarity.RARO, 750, "Lobo alfa sombrio das montanhas roxas.", "+8% Foco Noturno", 0xFF4D5978, 0xFFA84AFF),
        MountDef("mount_fox", "Raposa Gigante", "Raposa", ItemRarity.RARO, 820, "Raposa mística de caudas brilhantes.", "+8% Gold em Quests", 0xFFE86A33, 0xFFFFE07D),
        MountDef("mount_griffin", "Grifo Dourado", "Grifo", ItemRarity.EPICO, 1200, "Domina os céus acima do castelo ADM.", "+12% XP em Campanhas", 0xFFD9A648, 0xFF35C7F5),
        MountDef("mount_dragon", "Dragão de Ametista", "Dragão", ItemRarity.LENDARIO, 1550, "Montaria alada lendária que impõe respeito.", "+15% XP em Bosses", 0xFF792CFF, 0xFFFFC447),
        MountDef("mount_shadow_steed", "Corcel Estelar", "Celestial", ItemRarity.MITICO, 1800, "Criatura forjada em constelações.", "+18% Aura Mítica", 0xFF1D1540, 0xFFFF4D94)
    )

    val skinTones = listOf(
        "Claro" to 0xFFFFDBBDL,
        "Médio Claro" to 0xFFF1C29BL,
        "Dourado" to 0xFFD99E6CL,
        "Moreno" to 0xFFB07246L,
        "Escuro" to 0xFF7D4B2BL,
        "Élfico Místico" to 0xFFD7C8F5L
    )

    val hairStyles = listOf("Espetado", "Curto", "Longo", "Moicano", "Franja", "Rabo")
    val hairColors = listOf(
        "Castanho" to 0xFF6B3E26L,
        "Preto" to 0xFF1C1829L,
        "Loiro" to 0xFFFFC94DL,
        "Ruivo" to 0xFFD94A38L,
        "Prata" to 0xFFD0D9EDL,
        "Roxo Neon" to 0xFFA84AFFL,
        "Ciano" to 0xFF35C7F5L
    )
    val eyeColors = listOf(
        "Escuro" to 0xFF1A122EL,
        "Azul" to 0xFF287DFAL,
        "Ciano" to 0xFF35C7F5L,
        "Verde" to 0xFF36D99AL,
        "Dourado" to 0xFFFFC447L,
        "Violeta" to 0xFFA84AFFL
    )
    val expressions = listOf("Confiante", "Feliz", "Sério", "Determinado", "Lendário")

    fun findItem(id: String): RpgCatalogItem? = items.firstOrNull { it.id == id }
    fun findSpecies(id: String): PetSpeciesDef? = petSpecies.firstOrNull { it.id == id }
    fun findEgg(id: String): EggDef? = eggs.firstOrNull { it.id == id }
    fun findMount(id: String): MountDef? = mounts.firstOrNull { it.id == id }

    /** Deterministic daily rotating Loot of the Day (3 featured deals with 20% discount). */
    fun lootOfTheDay(epochDay: Long): List<RpgCatalogItem> {
        val pool = items.filter { it.rarity in setOf(ItemRarity.RARO, ItemRarity.EPICO, ItemRarity.LENDARIO) }
        if (pool.size <= 3) return pool
        val start = ((epochDay * 3) % pool.size).toInt().let { if (it < 0) it + pool.size else it }
        return listOf(
            pool[start % pool.size],
            pool[(start + 4) % pool.size],
            pool[(start + 9) % pool.size]
        )
    }

    fun activeSetBonus(equippedItemIds: Set<String>): ThematicSetDef? =
        sets.firstOrNull { set -> set.requiredItemIds.all { it in equippedItemIds } }
}
