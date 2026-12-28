package com.dan.countdownwallpaper.model

import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.util.UUID

@Serializable
enum class EdgePosition(val labelVi: String) {
    TOP("Cạnh trên"),
    RIGHT("Cạnh phải"),
    BOTTOM("Cạnh dưới"),
    LEFT("Cạnh trái")
}

@Serializable
enum class BorderLayoutMode(val labelVi: String) {
    CONCENTRIC("Viền lồng nhau (4 cạnh)"),
    PER_EDGE("Gán riêng từng cạnh")
}

@Serializable
enum class BorderSortOrder(val labelVi: String) {
    LONGEST_OUTSIDE("Cao → Thấp"),
    SHORTEST_OUTSIDE("Thấp → Cao"),
    MANUAL("Tự sắp xếp")
}

@Serializable
enum class DrainMode(val labelVi: String) {
    DAILY_STEP("Giảm theo từng ngày"),
    CONTINUOUS("Giảm mượt liên tục")
}

@Serializable
enum class BackgroundType(val labelVi: String) {
    SOLID("Màu đơn sắc"),
    GRADIENT("Chuyển sắc"),
    IMAGE("Ảnh từ máy")
}

@Serializable
enum class CenterTextMode(val labelVi: String) {
    HIDDEN("Ẩn chữ"),
    PRIMARY_ONLY("Sự kiện chính"),
    ACTIVE_LIST("Danh sách đang bật")
}

@Serializable
data class CountdownEvent(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val startDateEpochDay: Long,
    val targetDateEpochDay: Long,
    val colorArgb: Long = 0xFFFF5252,
    val isEnabled: Boolean = true,
    val repeatYearly: Boolean = false,
    val edgePosition: EdgePosition = EdgePosition.TOP,
    val sortOrder: Int = 0
)

@Serializable
data class WallpaperConfig(
    val configVersion: Int = 1,
    val layoutMode: BorderLayoutMode = BorderLayoutMode.CONCENTRIC,
    val borderSortOrder: BorderSortOrder = BorderSortOrder.LONGEST_OUTSIDE,
    val borderWidthDp: Float = 3.5f,
    val borderGapDp: Float = 0f,
    val cornerRadiusDp: Float = 36f,
    val showUnfilledTrack: Boolean = true,
    val glowEnabled: Boolean = true,
    val drainMode: DrainMode = DrainMode.DAILY_STEP,
    val showEdgeLabels: Boolean = false,
    val backgroundType: BackgroundType = BackgroundType.GRADIENT,
    val backgroundColorArgb: Long = 0xFF05070D,
    val gradientEndColorArgb: Long = 0xFF0D1326,
    val backgroundImagePath: String? = null,
    val backgroundDimAlpha: Float = 0.45f,
    val centerTextMode: CenterTextMode = CenterTextMode.ACTIVE_LIST,
    val centerVerticalBias: Float = 0.5f
)

@Serializable
data class WallpaperState(
    val events: List<CountdownEvent> = emptyList(),
    val config: WallpaperConfig = WallpaperConfig()
)

object CountdownPresets {
    val colorPalette: List<Long> = listOf(
        0xFFFF5252, // Coral Red (Tết)
        0xFFFFAB40, // Warm Amber
        0xFFFFD740, // Gold
        0xFF69F0AE, // Mint Green
        0xFF00E5FF, // Neon Cyan
        0xFF448AFF, // Electric Blue
        0xFFB388FF, // Soft Violet
        0xFFFF4081, // Hot Pink
        0xFFFFFFFF  // Pure White
    )

    val backgroundPalette: List<Long> = listOf(
        0xFF000000, // Pure AMOLED Black
        0xFF05070D, // Deep Obsidian
        0xFF0D1326, // Midnight Indigo
        0xFF150E24, // Deep Plum
        0xFF091A18, // Deep Emerald Night
        0xFF1A2234, // Cool Slate
        0xFFFFFFFF, // Pure Alabaster
        0xFFF3F6FA, // Soft Porcelain
        0xFFFAF6EE  // Warm Ivory
    )

    fun companionGradientColor(primaryArgb: Long): Long = when (primaryArgb) {
        0xFFFF5252L -> 0xFFFFB74DL // Coral Red -> Warm Gold
        0xFFFFAB40L -> 0xFFFF5252L // Amber -> Coral
        0xFFFFD740L -> 0xFFFF8A65L // Gold -> Peach
        0xFF69F0AEL -> 0xFF00BFA5L // Mint -> Deep Teal
        0xFF00E5FFL -> 0xFF536DFEL // Neon Cyan -> Electric Indigo
        0xFF448AFFL -> 0xFF7C4DFFL // Electric Blue -> Violet
        0xFFB388FFL -> 0xFFFF80ABL // Soft Violet -> Rose
        0xFFFF4081L -> 0xFFFFAB40L // Hot Pink -> Warm Amber
        0xFFFFFFFFL -> 0xFF90CAF9L // White -> Ice Blue
        else -> primaryArgb
    }

    private val lunarNewYearDates: List<LocalDate> = listOf(
        LocalDate.of(2026, 2, 17),
        LocalDate.of(2027, 2, 6),
        LocalDate.of(2028, 1, 26),
        LocalDate.of(2029, 2, 13),
        LocalDate.of(2030, 2, 3),
        LocalDate.of(2031, 1, 23),
        LocalDate.of(2032, 2, 11)
    )

    fun nextLunarNewYear(today: LocalDate = LocalDate.now()): LocalDate {
        return lunarNewYearDates.firstOrNull { !it.isBefore(today) }
            ?: LocalDate.of(today.year + 1, 2, 1)
    }

    fun nextSolarNewYear(today: LocalDate = LocalDate.now()): LocalDate {
        val candidate = LocalDate.of(today.year + 1, 1, 1)
        return candidate
    }

    fun defaultEvents(today: LocalDate = LocalDate.now()): List<CountdownEvent> {
        val tet = nextLunarNewYear(today)
        val tetStart = tet.minusDays(50).let { if (it.isAfter(today)) today else it }
        val newYear = nextSolarNewYear(today)
        val newYearStart = newYear.minusDays(30).let { if (it.isAfter(today)) today else it }

        return listOf(
            CountdownEvent(
                title = "Tết Nguyên Đán",
                startDateEpochDay = tetStart.toEpochDay(),
                targetDateEpochDay = tet.toEpochDay(),
                colorArgb = 0xFFFF5252,
                isEnabled = true,
                repeatYearly = false,
                edgePosition = EdgePosition.TOP,
                sortOrder = 0
            ),
            CountdownEvent(
                title = "Năm mới ${newYear.year}",
                startDateEpochDay = newYearStart.toEpochDay(),
                targetDateEpochDay = newYear.toEpochDay(),
                colorArgb = 0xFF00E5FF,
                isEnabled = true,
                repeatYearly = true,
                edgePosition = EdgePosition.RIGHT,
                sortOrder = 1
            )
        )
    }
}
