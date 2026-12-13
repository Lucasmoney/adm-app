package com.admlabs.adm.core.designsystem

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.admlabs.adm.core.domain.*

data class AvatarVisualState(
    val skinColorHex: Long = 0xFFF1C29BL,
    val hairStyleIndex: Int = 0,
    val hairColorHex: Long = 0xFF6B3E26L,
    val eyeColorHex: Long = 0xFF1A122EL,
    val expressionIndex: Int = 0,
    val equippedBySlot: Map<EquipmentSlot, RpgCatalogItem> = emptyMap(),
    val activeSet: ThematicSetDef? = null
)

private val OUTLINE = Color(0xFF140B29)

private fun DrawScope.px(grid: Int, x: Int, y: Int, w: Int = 1, h: Int = 1, color: Color) {
    val u = size.width / grid
    drawRect(
        color = color,
        topLeft = Offset(x * u, y * u),
        size = Size(w * u + 0.6f, h * u + 0.6f)
    )
}

/**
 * Real 11-layer composable 28x28 pixel-art RPG avatar renderer.
 * Every physical trait and equipped slot visibly updates on the hero in real time.
 */
@Composable
fun AdmLayeredPixelAvatar(
    state: AvatarVisualState,
    modifier: Modifier = Modifier,
    size: Dp = 156.dp,
    animateIdle: Boolean = true
) {
    val infinite = rememberInfiniteTransition(label = "avatarIdle")
    val bobY by infinite.animateFloat(
        initialValue = if (animateIdle) -2.5f else 0f,
        targetValue = if (animateIdle) 2.5f else 0f,
        animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bobY"
    )
    val auraPulse by infinite.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "aura"
    )

    val skin = Color(state.skinColorHex)
    val skinShadow = Color(
        red = (skin.red * 0.84f).coerceIn(0f, 1f),
        green = (skin.green * 0.80f).coerceIn(0f, 1f),
        blue = (skin.blue * 0.82f).coerceIn(0f, 1f)
    )
    val hair = Color(state.hairColorHex)
    val eye = Color(state.eyeColorHex)

    val backItem = state.equippedBySlot[EquipmentSlot.BACK]
    val bodyItem = state.equippedBySlot[EquipmentSlot.BODY]
    val legsItem = state.equippedBySlot[EquipmentSlot.LEGS]
    val feetItem = state.equippedBySlot[EquipmentSlot.FEET]
    val handsItem = state.equippedBySlot[EquipmentSlot.HANDS]
    val headItem = state.equippedBySlot[EquipmentSlot.HEAD]
    val neckItem = state.equippedBySlot[EquipmentSlot.NECK]
    val accItem = state.equippedBySlot[EquipmentSlot.ACCESSORY]
    val mainWeapon = state.equippedBySlot[EquipmentSlot.MAIN_WEAPON]
    val offHand = state.equippedBySlot[EquipmentSlot.OFF_HAND]

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer { translationY = bobY }
    ) {
        val g = 28

        // Layer 1: Set Bonus or Mythic Aura Glow
        val auraCol = state.activeSet?.let { Color(it.auraColorHex) }
            ?: accItem?.let { Color(it.primaryColorHex) }
            ?: AdmColors.PurplePrimary
        drawCircle(
            brush = Brush.radialGradient(
                listOf(auraCol.copy(alpha = auraPulse), Color.Transparent),
                center = center,
                radius = this.size.minDimension * 0.52f
            ),
            radius = this.size.minDimension * 0.52f,
            center = center
        )

        // Ground pixel shadow
        px(g, 9, 25, 10, 2, Color(0x5508051C))

        // Layer 2: Back (Cape / Wings / Cloak)
        if (backItem != null) {
            val c1 = Color(backItem.primaryColorHex)
            val c2 = Color(backItem.accentColorHex)
            if (backItem.id.contains("wings")) {
                // Pixel Angel / Celestial Wings
                px(g, 3, 9, 5, 2, c1); px(g, 2, 11, 6, 3, c1); px(g, 4, 14, 4, 3, c2)
                px(g, 20, 9, 5, 2, c1); px(g, 20, 11, 6, 3, c1); px(g, 20, 14, 4, 3, c2)
            } else {
                // Flowing Cape behind shoulders
                px(g, 6, 13, 16, 10, OUTLINE)
                px(g, 7, 14, 14, 8, c1)
                px(g, 6, 20, 3, 3, c2)
                px(g, 19, 20, 3, 3, c2)
            }
        }

        // Layer 3: Legs & Feet
        val legCol = legsItem?.let { Color(it.primaryColorHex) } ?: Color(0xFF283A63)
        val footCol = feetItem?.let { Color(it.primaryColorHex) } ?: Color(0xFF6E4327)
        val footAcc = feetItem?.let { Color(it.accentColorHex) } ?: Color(0xFFFFC447)
        px(g, 10, 19, 3, 4, OUTLINE); px(g, 15, 19, 3, 4, OUTLINE)
        px(g, 10, 19, 3, 3, legCol); px(g, 15, 19, 3, 3, legCol)
        // Boots
        px(g, 9, 22, 4, 3, OUTLINE); px(g, 15, 22, 4, 3, OUTLINE)
        px(g, 10, 22, 3, 2, footCol); px(g, 15, 22, 3, 2, footCol)
        px(g, 10, 22, 3, 1, footAcc); px(g, 15, 22, 3, 1, footAcc)

        // Layer 4: Torso / Armor / Robe
        val bodyCol = bodyItem?.let { Color(it.primaryColorHex) } ?: Color(0xFF287DFA)
        val bodyAcc = bodyItem?.let { Color(it.accentColorHex) } ?: Color(0xFFFFC447)
        px(g, 9, 13, 10, 7, OUTLINE)
        px(g, 10, 14, 8, 5, bodyCol)
        when (bodyItem?.armorStyle) {
            ArmorStyle.DRAGON -> {
                px(g, 11, 14, 6, 1, bodyAcc)
                px(g, 12, 15, 4, 2, bodyAcc)
                px(g, 13, 16, 2, 1, Color(0xFFFFE680))
            }
            ArmorStyle.CYBER -> {
                px(g, 11, 15, 6, 1, bodyAcc)
                px(g, 13, 14, 2, 5, bodyAcc)
            }
            ArmorStyle.MAGE -> {
                px(g, 10, 18, 8, 3, bodyCol)
                px(g, 13, 14, 2, 7, bodyAcc)
            }
            ArmorStyle.SHADOW -> {
                px(g, 10, 15, 8, 1, bodyAcc)
                px(g, 12, 17, 4, 1, bodyAcc)
            }
            else -> {
                // Belt & Buckle
                px(g, 10, 18, 8, 1, Color(0xFF3A2418))
                px(g, 13, 18, 2, 1, bodyAcc)
            }
        }

        // Layer 5: Arms & Hands/Gloves
        val gloveCol = handsItem?.let { Color(it.primaryColorHex) } ?: skin
        val gloveAcc = handsItem?.let { Color(it.accentColorHex) } ?: skinShadow
        px(g, 7, 14, 2, 5, OUTLINE); px(g, 19, 14, 2, 5, OUTLINE)
        px(g, 7, 14, 2, 3, bodyCol); px(g, 19, 14, 2, 3, bodyCol)
        px(g, 7, 17, 2, 2, gloveCol); px(g, 19, 17, 2, 2, gloveCol)
        if (handsItem != null) {
            px(g, 7, 17, 2, 1, gloveAcc); px(g, 19, 17, 2, 1, gloveAcc)
        }

        // Layer 6: Neck Amulet
        if (neckItem != null) {
            px(g, 12, 13, 4, 1, Color(neckItem.accentColorHex))
            px(g, 13, 14, 2, 2, Color(neckItem.primaryColorHex))
        }

        // Layer 7: Head Base + Face + Expression
        px(g, 9, 5, 10, 8, OUTLINE)
        px(g, 10, 6, 8, 7, skin)
        px(g, 10, 12, 8, 1, skinShadow) // chin shading
        // Eyes
        val eyeCol = if (state.expressionIndex == 4) AdmColors.Cyan else eye
        px(g, 11, 9, 2, 2, eyeCol)
        px(g, 15, 9, 2, 2, eyeCol)
        px(g, 11, 9, 1, 1, Color.White)
        px(g, 15, 9, 1, 1, Color.White)
        // Eyebrows
        when (state.expressionIndex) {
            2, 3 -> { // Serious / Determined
                px(g, 11, 8, 2, 1, hair); px(g, 15, 8, 2, 1, hair)
            }
            else -> {
                px(g, 11, 8, 2, 1, hair.copy(alpha = 0.75f))
                px(g, 15, 8, 2, 1, hair.copy(alpha = 0.75f))
            }
        }
        // Mouth / Expression
        when (state.expressionIndex) {
            1 -> { // Happy
                px(g, 12, 11, 4, 1, OUTLINE); px(g, 13, 12, 2, 1, Color(0xFFF35A70))
            }
            2 -> px(g, 12, 11, 4, 1, OUTLINE) // Serious
            3 -> px(g, 13, 11, 3, 1, OUTLINE) // Determined
            4 -> px(g, 12, 11, 4, 1, AdmColors.Gold) // Legendary grin
            else -> { // Confident smile
                px(g, 12, 11, 3, 1, OUTLINE); px(g, 15, 10, 1, 1, OUTLINE)
            }
        }

        // Layer 8: Hair Styles (6 distinct shapes)
        when (state.hairStyleIndex % 6) {
            0 -> { // Espetado (Hero default)
                px(g, 9, 4, 10, 3, hair)
                px(g, 10, 3, 2, 2, hair); px(g, 13, 2, 3, 3, hair); px(g, 17, 3, 2, 2, hair)
                px(g, 9, 6, 1, 3, hair); px(g, 18, 6, 1, 3, hair)
            }
            1 -> { // Curto
                px(g, 9, 5, 10, 2, hair); px(g, 10, 4, 8, 2, hair)
            }
            2 -> { // Longo
                px(g, 8, 5, 12, 3, hair); px(g, 8, 7, 2, 8, hair); px(g, 18, 7, 2, 8, hair)
            }
            3 -> { // Moicano
                px(g, 12, 2, 4, 5, hair); px(g, 13, 1, 2, 2, hair)
            }
            4 -> { // Franja lateral
                px(g, 9, 4, 10, 3, hair); px(g, 10, 6, 5, 2, hair); px(g, 18, 6, 1, 4, hair)
            }
            5 -> { // Rabo de cavalo
                px(g, 9, 4, 10, 3, hair); px(g, 19, 6, 2, 6, hair); px(g, 20, 10, 2, 3, hair)
            }
        }

        // Layer 9: Headgear (distinct shapes!)
        if (headItem != null) {
            val h1 = Color(headItem.primaryColorHex)
            val h2 = Color(headItem.accentColorHex)
            when {
                headItem.id.contains("crown") -> {
                    px(g, 10, 3, 8, 3, h1)
                    px(g, 10, 1, 2, 2, h1); px(g, 13, 1, 2, 2, h1); px(g, 16, 1, 2, 2, h1)
                    px(g, 13, 4, 2, 1, h2)
                }
                headItem.id.contains("dragon") -> {
                    px(g, 9, 4, 10, 4, h1)
                    px(g, 7, 2, 2, 4, h2); px(g, 19, 2, 2, 4, h2) // dragon horns!
                    px(g, 13, 5, 2, 3, h2)
                }
                headItem.id.contains("mage") -> {
                    px(g, 7, 5, 14, 2, h1)
                    px(g, 10, 3, 8, 2, h1)
                    px(g, 12, 1, 4, 2, h1)
                    px(g, 10, 5, 8, 1, h2)
                }
                headItem.id.contains("cyber") -> {
                    px(g, 9, 8, 10, 3, h1)
                    px(g, 10, 9, 8, 1, h2) // glowing neon visor
                }
                headItem.id.contains("shadow") -> {
                    px(g, 8, 4, 12, 5, h1)
                    px(g, 11, 9, 2, 1, h2); px(g, 15, 9, 2, 1, h2)
                }
                headItem.id.contains("explorer") -> {
                    px(g, 9, 6, 10, 2, h1); px(g, 18, 7, 3, 2, h1); px(g, 13, 6, 2, 2, h2)
                }
                else -> { // Iron/Knight helm
                    px(g, 9, 4, 10, 4, h1); px(g, 13, 4, 2, 5, h2)
                }
            }
        }

        // Layer 10: Off-Hand (Left hand on viewer's right: Shield or Twin Dagger)
        if (offHand != null) {
            val s1 = Color(offHand.primaryColorHex)
            val s2 = Color(offHand.accentColorHex)
            if (offHand.weaponShape == WeaponShape.SHIELD) {
                px(g, 19, 14, 6, 7, OUTLINE)
                px(g, 20, 15, 4, 5, s1)
                px(g, 21, 16, 2, 3, s2)
            } else {
                px(g, 20, 13, 2, 6, s1); px(g, 20, 18, 2, 2, s2)
            }
        }

        // Layer 11: Main-Hand Weapon (Right hand on viewer's left — 7 DISTINCT silhouettes!)
        if (mainWeapon != null) {
            val w1 = Color(mainWeapon.primaryColorHex)
            val w2 = Color(mainWeapon.accentColorHex)
            when (mainWeapon.weaponShape) {
                WeaponShape.SWORD -> {
                    px(g, 4, 6, 2, 11, OUTLINE)
                    px(g, 4, 7, 2, 9, w1)
                    px(g, 2, 16, 6, 2, w2) // crossguard
                    px(g, 4, 18, 2, 2, Color(0xFF6B4226))
                }
                WeaponShape.AXE -> {
                    px(g, 5, 8, 2, 12, Color(0xFF7A4B2A))
                    px(g, 2, 7, 4, 6, w1)
                    px(g, 1, 8, 2, 4, w2)
                }
                WeaponShape.STAFF -> {
                    px(g, 4, 7, 2, 14, w1)
                    px(g, 3, 4, 4, 4, w2) // glowing orb
                    px(g, 4, 5, 2, 2, Color.White)
                }
                WeaponShape.DAGGER -> {
                    px(g, 4, 12, 2, 5, w1)
                    px(g, 3, 17, 4, 1, w2)
                    px(g, 4, 18, 2, 2, OUTLINE)
                }
                WeaponShape.BOW -> {
                    px(g, 3, 8, 2, 11, w1)
                    px(g, 5, 7, 2, 2, w2); px(g, 5, 18, 2, 2, w2)
                    px(g, 6, 9, 1, 9, Color.White.copy(alpha = 0.7f))
                }
                WeaponShape.SPEAR -> {
                    px(g, 4, 8, 2, 14, Color(0xFF7A4B2A))
                    px(g, 3, 4, 4, 4, w1); px(g, 4, 2, 2, 2, w2)
                }
                WeaponShape.HAMMER -> {
                    px(g, 5, 10, 2, 10, Color(0xFF7A4B2A))
                    px(g, 2, 6, 7, 5, w1)
                    px(g, 3, 7, 5, 3, w2)
                }
                else -> {}
            }
        }

        // Accessory sparkle pixel
        if (accItem != null) {
            px(g, 22, 6, 2, 2, Color(accItem.primaryColorHex))
            px(g, 23, 5, 1, 1, Color.White)
        }
    }
}

/**
 * Animated 16x16 pixel-art companion pet sprite supporting all 16 species, 4 evolution stages,
 * idle hop, blinking, and happy hearts reaction when fed!
 */
@Composable
fun AdmPixelPetSprite(
    species: PetSpeciesDef,
    stage: PetStage = PetStage.FILHOTE,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    happyPulse: Boolean = false
) {
    val infinite = rememberInfiniteTransition(label = "petAnim")
    val hop by infinite.animateFloat(
        initialValue = 0f,
        targetValue = if (happyPulse) -10f else -4f,
        animationSpec = infiniteRepeatable(
            tween(if (happyPulse) 320 else 850, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "hop"
    )
    val blinkTick by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "blink"
    )
    val isBlinking = blinkTick > 0.92f

    val c1 = Color(species.primaryColorHex)
    val c2 = Color(species.accentColorHex)

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer { translationY = hop }
    ) {
        val g = 16
        // Special evolution aura
        if (stage == PetStage.FORMA_ESPECIAL) {
            drawCircle(
                brush = Brush.radialGradient(listOf(AdmColors.Gold.copy(alpha = 0.42f), Color.Transparent)),
                radius = this.size.minDimension * 0.52f,
                center = center
            )
        }
        // Ground shadow
        px(g, 4, 14, 8, 1, Color(0x6608051C))

        when (species.id) {
            "pet_slime" -> {
                px(g, 4, 7, 8, 6, OUTLINE)
                px(g, 3, 9, 10, 4, c1)
                px(g, 5, 7, 6, 5, c1)
                px(g, 5, 8, 2, 1, c2)
            }
            "pet_dragon", "pet_celestial_dragon", "pet_phoenix", "pet_griffin" -> {
                // Wings + body + crest
                px(g, 1, 6, 3, 5, c2); px(g, 12, 6, 3, 5, c2)
                px(g, 4, 5, 8, 8, OUTLINE)
                px(g, 5, 6, 6, 6, c1)
                px(g, 4, 3, 2, 2, c2); px(g, 10, 3, 2, 2, c2) // horns/crest
                px(g, 6, 10, 4, 2, c2) // belly
            }
            "pet_rabbit" -> {
                px(g, 5, 1, 2, 5, c1); px(g, 9, 1, 2, 5, c1)
                px(g, 6, 2, 1, 3, c2); px(g, 9, 2, 1, 3, c2)
                px(g, 4, 6, 8, 7, c1)
            }
            "pet_unicorn" -> {
                px(g, 7, 1, 2, 4, AdmColors.Gold) // horn
                px(g, 4, 5, 8, 8, c1)
                px(g, 11, 5, 2, 5, c2) // mane
            }
            "pet_owl" -> {
                px(g, 3, 4, 10, 9, c1)
                px(g, 5, 9, 6, 3, c2)
                px(g, 7, 8, 2, 2, AdmColors.Gold) // beak
            }
            "pet_golem" -> {
                px(g, 3, 4, 10, 9, OUTLINE)
                px(g, 4, 5, 8, 7, c1)
                px(g, 6, 5, 4, 2, c2) // crystal core
            }
            "pet_spirit" -> {
                px(g, 5, 3, 6, 8, c1)
                px(g, 4, 5, 8, 5, c1)
                px(g, 6, 11, 4, 2, c2)
            }
            else -> { // Dog, Cat, Fox, Wolf, Arctic Fox, Imp
                px(g, 4, 3, 2, 3, c1); px(g, 10, 3, 2, 3, c1) // pointy ears
                px(g, 4, 5, 8, 8, OUTLINE)
                px(g, 5, 6, 6, 6, c1)
                px(g, 6, 10, 4, 2, c2) // snout/chest
                px(g, 12, 8, 2, 4, c2) // wagging tail
            }
        }

        // Eyes (blinking animation!)
        if (!isBlinking) {
            px(g, 6, 7, 1, 2, OUTLINE)
            px(g, 9, 7, 1, 2, OUTLINE)
            px(g, 6, 7, 1, 1, Color.White)
            px(g, 9, 7, 1, 1, Color.White)
        } else {
            px(g, 5, 8, 2, 1, OUTLINE)
            px(g, 9, 8, 2, 1, OUTLINE)
        }

        // Evolution Crown for Stage 3/4
        if (stage == PetStage.DESENVOLVIDO || stage == PetStage.FORMA_ESPECIAL) {
            val crownCol = if (stage == PetStage.FORMA_ESPECIAL) AdmColors.Gold else AdmColors.Cyan
            px(g, 6, 2, 4, 2, crownCol)
            px(g, 7, 1, 2, 1, Color.White)
        }

        // Floating Pixel Heart when happy / fed!
        if (happyPulse) {
            px(g, 12, 1, 1, 1, AdmColors.Pink); px(g, 14, 1, 1, 1, AdmColors.Pink)
            px(g, 12, 2, 3, 1, AdmColors.Pink); px(g, 13, 3, 1, 1, AdmColors.Pink)
        }
    }
}

/**
 * Crisp pixel-art Magical Egg with shake + cracking animation for Egg Hatch screen.
 */
@Composable
fun AdmPixelEggSprite(
    egg: EggDef,
    crackStage: Int = 0, // 0..3
    modifier: Modifier = Modifier,
    size: Dp = 84.dp
) {
    val infinite = rememberInfiniteTransition(label = "eggShake")
    val shake by infinite.animateFloat(
        initialValue = if (crackStage > 0) -6f else -1.5f,
        targetValue = if (crackStage > 0) 6f else 1.5f,
        animationSpec = infiniteRepeatable(tween(if (crackStage > 0) 110 else 900), RepeatMode.Reverse),
        label = "rot"
    )
    val base = Color(egg.primaryColorHex)
    val spot = Color(egg.spotColorHex)

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer { rotationZ = shake }
    ) {
        val g = 14
        px(g, 5, 2, 4, 1, OUTLINE)
        px(g, 4, 3, 6, 2, OUTLINE)
        px(g, 3, 5, 8, 6, OUTLINE)
        px(g, 4, 11, 6, 2, OUTLINE)

        px(g, 5, 3, 4, 9, base)
        px(g, 4, 5, 6, 6, base)
        // Magical spots
        px(g, 5, 5, 2, 2, spot)
        px(g, 8, 7, 2, 2, spot)
        px(g, 5, 9, 2, 2, spot)
        px(g, 6, 4, 1, 1, Color.White)

        // Crack lines when hatching!
        if (crackStage >= 1) {
            px(g, 6, 6, 1, 1, OUTLINE); px(g, 7, 7, 1, 1, OUTLINE)
        }
        if (crackStage >= 2) {
            px(g, 5, 7, 1, 1, OUTLINE); px(g, 8, 6, 1, 1, OUTLINE); px(g, 6, 8, 2, 1, AdmColors.Gold)
        }
        if (crackStage >= 3) {
            px(g, 4, 7, 6, 1, AdmColors.Gold); px(g, 6, 5, 2, 4, Color.White)
        }
    }
}

/**
 * Pixel-art Mount Sprite for Mount Stable & Profile showcase.
 */
@Composable
fun AdmPixelMountSprite(
    mount: MountDef,
    modifier: Modifier = Modifier,
    size: Dp = 74.dp
) {
    val c1 = Color(mount.primaryColorHex)
    val c2 = Color(mount.accentColorHex)
    Canvas(modifier = modifier.size(size)) {
        val g = 16
        px(g, 2, 13, 12, 1, Color(0x5508051C))
        // Saddle & Body
        px(g, 3, 6, 9, 5, OUTLINE)
        px(g, 4, 7, 7, 3, c1)
        px(g, 6, 6, 3, 2, c2) // golden saddle
        // Neck & Head
        px(g, 10, 3, 4, 5, c1)
        px(g, 12, 4, 1, 1, Color.White)
        px(g, 11, 2, 2, 1, c2) // horn/ears/crest
        // Wings for Dragon / Griffin
        if (mount.species in setOf("Dragão", "Grifo", "Celestial")) {
            px(g, 4, 2, 5, 4, c2)
        }
        // Legs & Tail
        px(g, 4, 10, 2, 3, c1); px(g, 9, 10, 2, 3, c1)
        px(g, 2, 7, 2, 3, c2)
    }
}

/**
 * Renders a distinct, crisp pixel sprite for any catalog item (weapon, armor, food, potion, chest, etc.).
 */
@Composable
fun AdmCatalogItemSprite(
    item: RpgCatalogItem,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val c1 = Color(item.primaryColorHex)
    val c2 = Color(item.accentColorHex)
    Canvas(modifier = modifier.size(size)) {
        val g = 12
        when {
            item.category == RpgItemCategory.POCOES -> {
                px(g, 4, 1, 4, 2, Color(0xFFC28B5B))
                px(g, 3, 4, 6, 6, OUTLINE)
                px(g, 4, 5, 4, 4, c1)
                px(g, 4, 7, 4, 2, c2)
                px(g, 5, 5, 1, 1, Color.White)
            }
            item.category == RpgItemCategory.ALIMENTOS -> {
                px(g, 3, 3, 6, 6, OUTLINE)
                px(g, 4, 4, 4, 4, c1)
                px(g, 5, 2, 2, 2, c2)
                px(g, 5, 5, 2, 1, Color.White)
            }
            item.category == RpgItemCategory.BAUS -> {
                px(g, 2, 3, 8, 7, OUTLINE)
                px(g, 3, 4, 6, 5, Color(0xFF8C5A3C))
                px(g, 2, 5, 8, 2, c1)
                px(g, 5, 6, 2, 2, c2)
            }
            item.weaponShape == WeaponShape.SWORD -> {
                px(g, 8, 1, 2, 2, c1); px(g, 6, 3, 2, 2, c1); px(g, 4, 5, 2, 2, c1)
                px(g, 2, 6, 5, 2, c2); px(g, 2, 8, 2, 2, Color(0xFF6B4226))
            }
            item.weaponShape == WeaponShape.AXE -> {
                px(g, 5, 2, 2, 9, Color(0xFF8C5A3C))
                px(g, 2, 2, 4, 4, c1); px(g, 7, 2, 3, 4, c2)
            }
            item.weaponShape == WeaponShape.STAFF -> {
                px(g, 5, 4, 2, 7, c1)
                px(g, 4, 1, 4, 4, c2); px(g, 5, 2, 2, 2, Color.White)
            }
            item.weaponShape == WeaponShape.SHIELD -> {
                px(g, 2, 2, 8, 7, OUTLINE)
                px(g, 3, 3, 6, 5, c1)
                px(g, 5, 4, 2, 3, c2)
                px(g, 4, 8, 4, 2, c1)
            }
            item.weaponShape == WeaponShape.BOW -> {
                px(g, 3, 2, 2, 8, c1); px(g, 5, 1, 2, 2, c2); px(g, 5, 9, 2, 2, c2)
                px(g, 6, 3, 1, 6, Color.White)
            }
            item.weaponShape == WeaponShape.HAMMER -> {
                px(g, 5, 5, 2, 6, Color(0xFF8C5A3C))
                px(g, 2, 2, 8, 4, c1); px(g, 3, 3, 6, 2, c2)
            }
            item.slot == EquipmentSlot.HEAD -> {
                px(g, 2, 3, 8, 6, OUTLINE); px(g, 3, 4, 6, 4, c1); px(g, 4, 2, 4, 2, c2)
            }
            item.slot == EquipmentSlot.BODY -> {
                px(g, 2, 2, 8, 8, OUTLINE); px(g, 3, 3, 6, 6, c1); px(g, 4, 5, 4, 2, c2)
            }
            item.slot == EquipmentSlot.FEET -> {
                px(g, 3, 3, 4, 6, c1); px(g, 3, 7, 6, 3, c1); px(g, 3, 7, 6, 1, c2)
            }
            item.slot == EquipmentSlot.BACK -> {
                px(g, 2, 2, 8, 8, c1); px(g, 4, 2, 4, 3, c2)
            }
            else -> {
                px(g, 3, 3, 6, 6, OUTLINE); px(g, 4, 4, 4, 4, c1); px(g, 5, 5, 2, 2, c2)
            }
        }
    }
}
