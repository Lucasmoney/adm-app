package com.admlabs.adm.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Crisp 12x12 pixel-art RPG sprites rendered directly on Canvas (FilterQuality.None equivalent —
 * razor sharp at every density, matching every illustrated item in REFERENCE_OFFICIAL.jpg).
 */
enum class PixelIconType {
    CROWN, COIN, POTION_XP, BOLT, STAR, DIAMOND, BOOK, SWORD, SHIELD,
    RING, TROPHY, GIFT, CHEST, BACKPACK, BELL, FLAME, HELMET, CALENDAR, QUEST_SHIELD
}

private val PALETTE = mapOf(
    'K' to Color(0xFF140B29), // dark pixel outline
    'G' to Color(0xFFFFC447), // gold
    'Y' to Color(0xFFFFE680), // light gold highlight
    'O' to Color(0xFFD98218), // amber/orange shade
    'B' to Color(0xFF287DFA), // vibrant blue
    'C' to Color(0xFF35C7F5), // cyan glow
    'W' to Color(0xFFF8F6FF), // white specular
    'P' to Color(0xFF9B4DFF), // purple
    'V' to Color(0xFF5A21B5), // deep purple
    'R' to Color(0xFFF35A70), // crimson/coral red
    'D' to Color(0xFFAD2845), // dark red
    'E' to Color(0xFF36D99A), // emerald green
    'M' to Color(0xFF8C5A3C), // leather/wood brown
    'L' to Color(0xFFC28B5B), // light wood
    'S' to Color(0xFFC9D4F0), // steel silver
    'T' to Color(0xFF7B8BB5)  // steel shadow
)

private fun gridFor(type: PixelIconType): List<String> = when (type) {
    PixelIconType.CROWN -> listOf(
        ".....KK.....",
        "....KYYK....",
        ".KK.KGGK.KK.",
        "KYYKKGGKKYYK",
        "KGGGKGGKGGGK",
        "KGGGGGGGGGGK",
        "KGCKGGRGKCGK",
        "KGGGGGGGGGGK",
        "KOOOOOOOOOOK",
        ".KKKKKKKKKK.",
        "............",
        "............"
    )
    PixelIconType.COIN -> listOf(
        "...KKKKKK...",
        "..KYYYYYYK..",
        ".KYYGGGGYYK.",
        "KYYGGOOGGYYK",
        "KYGGOGGOGGYK",
        "KYGGOGGOGGYK",
        "KYGGOGGOGGYK",
        "KYYGGOOGGYYK",
        ".KYYGGGGYYK.",
        "..KOOOOOOK..",
        "...KKKKKK...",
        "............"
    )
    PixelIconType.POTION_XP -> listOf(
        "....KKKK....",
        "....KLLK....",
        "....KMMK....",
        "...KWWWWK...",
        "..KWWCCWWK..",
        ".KWCCCCCCWK.",
        "KWCBBBBBBCCK",
        "KWBBRRRRBBWK",
        "KWBRRRRRRBWK",
        ".KWRRRRRRWK.",
        "..KKKKKKKK..",
        "............"
    )
    PixelIconType.BOLT -> listOf(
        "......KKKK..",
        ".....KYYYK..",
        "....KYYGK...",
        "...KYYGK....",
        "..KYYGKKKK..",
        ".KYYYYGGGGK.",
        ".KKKKGGYGK..",
        "....KGGGK...",
        "...KGGOK....",
        "..KGOOK.....",
        "..KKKK......",
        "............"
    )
    PixelIconType.STAR -> listOf(
        ".....KK.....",
        "....KYYK....",
        "....KGGK....",
        ".KKKKGGKKKK.",
        "KYYYYGGYYYYK",
        ".KGGGGGGGGK.",
        "..KGGGGGOK..",
        "..KGGOOGGK..",
        ".KGGOKKOGGK.",
        ".KOOOKKOOOK.",
        ".KKKK..KKKK.",
        "............"
    )
    PixelIconType.DIAMOND -> listOf(
        "...KKKKKK...",
        "..KWWCCWWK..",
        ".KWCCCCCCWK.",
        "KWCCWWWWCCWK",
        "KCCBBBBBBCCK",
        ".KCBWWWWBCK.",
        "..KCBWWBCK..",
        "...KCBBCK...",
        "....KBBK....",
        ".....KK.....",
        "............",
        "............"
    )
    PixelIconType.BOOK -> listOf(
        "..KKKKKKKK..",
        ".KPPPPPPPPK.",
        "KPPVVVVVVPPK",
        "KPVPPGGPPPVK",
        "KPVPPGGPPPVK",
        "KPVPPPPPPPVK",
        "KPVVVVVVVVVK",
        "KWWWWWWWWWWK",
        "KVVVVVVVVVVK",
        ".KKKKKKKKKK.",
        "............",
        "............"
    )
    PixelIconType.SWORD -> listOf(
        ".........KK.",
        "........KWWK",
        ".......KWSWK",
        "......KWSWK.",
        ".....KWSWK..",
        "....KWSWK...",
        "..KKKTSK....",
        "..KGGGK.....",
        ".KGGMK......",
        "KMMKK.......",
        "KGGK........",
        ".KK........."
    )
    PixelIconType.SHIELD -> listOf(
        "..KKKKKKKK..",
        ".KSSSSSSSSK.",
        "KSBBBBBBBBSK",
        "KSBBCCCCBBSK",
        "KSBBWWWWBBSK",
        "KSBBCCCCBBSK",
        "KSBBBBBBBBSK",
        ".KSBBBBBBKS.",
        "..KSBBBBKS..",
        "...KSBBKS...",
        "....KKKK....",
        "............"
    )
    PixelIconType.RING -> listOf(
        "....KKKK....",
        "...KRRRRK...",
        "...KRRWRK...",
        "..KKGGGGKK..",
        ".KYYKKKKYYK.",
        "KYGK....KGYK",
        "KOGK....KGOK",
        "KOGK....KGOK",
        ".KOGKKKKGOK.",
        "..KOOOOOOK..",
        "...KKKKKK...",
        "............"
    )
    PixelIconType.TROPHY -> listOf(
        "..KKKKKKKK..",
        "KKYYYYYYYYKK",
        "K.KGGGGGGK.K",
        "K.KGGWWGGK.K",
        ".KKGGGGGGKK.",
        "...KGGGGK...",
        "....KGGK....",
        "....KOOK....",
        "...KGGGGK...",
        "..KOOOOOOK..",
        "..KKKKKKKK..",
        "............"
    )
    PixelIconType.GIFT -> listOf(
        "..KKK..KKK..",
        ".KYYK..KYYK.",
        ".KKKKKKKKKK.",
        "KRRRYGGRRRRK",
        "KRRRYGGRRRRK",
        "KGGGGGGGGGGK",
        ".KDDYGGRDDK.",
        ".KDDYGGRDDK.",
        ".KDDYGGRDDK.",
        ".KKKKKKKKKK.",
        "............",
        "............"
    )
    PixelIconType.CHEST -> listOf(
        "..KKKKKKKK..",
        ".KGGGGGGGGK.",
        "KGMMMMMMMMGK",
        "KGLLLLLLLLGK",
        "KGGGGYYGGGGK",
        "KGMMKYYKMMGK",
        "KGMMKKKKMMGK",
        "KGMMMMMMMMGK",
        "KGGGGGGGGGGK",
        ".KKKKKKKKKK.",
        "............",
        "............"
    )
    PixelIconType.BACKPACK -> listOf(
        "....KKKK....",
        "...KMMMMK...",
        "..KLLLLLLK..",
        ".KLLMMMMLLK.",
        ".KLMGGGGMLK.",
        ".KMMMMMMMMK.",
        ".KMLLLLLLMK.",
        ".KMLLGGLLMK.",
        ".KMMMMMMMMK.",
        "..KKKKKKKK..",
        "............",
        "............"
    )
    PixelIconType.BELL -> listOf(
        ".....KK.....",
        "....KGGK....",
        "...KYYYYK...",
        "..KYYGGYYK..",
        "..KYGGGGYK..",
        ".KYGGGGGGYK.",
        ".KGGGGGGGGK.",
        "KOOOOOOOOOOK",
        ".KKKKKKKKKK.",
        "....KGGK....",
        ".....KK.....",
        "............"
    )
    PixelIconType.FLAME -> listOf(
        ".....KK.....",
        "....KRRK....",
        "...KRRRK....",
        "..KRRORKK...",
        ".KRROOORRK..",
        ".KROYYOORK..",
        "KROYYYYOORK.",
        "KROYYWYYORK.",
        ".KROOYYORK..",
        "..KRRRRRK...",
        "...KKKKK....",
        "............"
    )
    PixelIconType.HELMET -> listOf(
        "...KKKKKK...",
        "..KPPPPPPK..",
        ".KPPWWWWPPK.",
        "KPPVVVVVVPPK",
        "KPVVGGGGVVPK",
        "KPVKCCCCKVPK",
        "KPVKCCCCKVPK",
        "KPPVVVVVVPPK",
        ".KPPKKKKPPK.",
        "..KK....KK..",
        "............",
        "............"
    )
    PixelIconType.CALENDAR -> listOf(
        "..KK....KK..",
        ".KKKKKKKKKK.",
        "KRRRRRRRRRRK",
        "KRRRRRRRRRRK",
        "KWWWWWWWWWWK",
        "KWWBWWBWWBWK",
        "KWWWWWWWWWWK",
        "KWWBWWCWWBWK",
        "KWWWWWWWWWWK",
        ".KKKKKKKKKK.",
        "............",
        "............"
    )
    PixelIconType.QUEST_SHIELD -> listOf(
        "..KKKKKKKK..",
        ".KGGGGGGGGK.",
        "KGRRRRRRRRGK",
        "KGRRYYYYRRGK",
        "KGRRYGGYRRGK",
        "KGRRYYYYRRGK",
        "KGRRRRRRRRGK",
        ".KGRRRRRRGK.",
        "..KGRRRRGK..",
        "...KGRRGK...",
        "....KKKK....",
        "............"
    )
}

@Composable
fun PixelIcon(
    type: PixelIconType,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    val grid = gridFor(type)
    Canvas(modifier = modifier.size(size)) {
        val rows = grid.size
        val cols = grid[0].length
        val pxW = this.size.width / cols
        val pxH = this.size.height / rows
        for (r in 0 until rows) {
            val row = grid[r]
            for (c in 0 until cols) {
                val ch = row[c]
                val color = PALETTE[ch] ?: continue
                drawRect(
                    color = color,
                    topLeft = Offset(c * pxW, r * pxH),
                    size = Size(pxW + 0.5f, pxH + 0.5f)
                )
            }
        }
    }
}
