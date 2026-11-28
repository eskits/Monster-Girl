package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.example.R
import com.example.ui.FurnitureCategory
import com.example.ui.IsoDirection
import kotlin.math.roundToInt

/**
 * Canonical 30x30 Grid Constants, Parcel Partitioning & Roster Caps.
 */
object GridConstants {
    const val MAX_GRID_W = 40
    const val MAX_GRID_H = 40
    const val TOTAL_CELLS = MAX_GRID_W * MAX_GRID_H // 1,600 cells (40x40)
    const val PARCEL_SIZE = 5
    const val PARCELS_PER_AXIS = MAX_GRID_W / PARCEL_SIZE // 8x8 = 64 parcels

    // Default starter 5x10 diner occupies Parcel(2,2) and Parcel(2,3) -> x in 10..14, y in 10..19
    const val STARTER_PARCEL_X = 2
    const val STARTER_PARCEL_Y_NORTH = 2
    const val STARTER_PARCEL_Y_SOUTH = 3

    // Milestone 15.6 4-Lane Road (4 tiles wide) & 2-Tile Sidewalk strip at the West edge of the restaurant
    const val ROAD_LANE_COUNT = 4
    const val SIDEWALK_WIDTH_TILES = 2

    // Phase 3 Hiring & Roster Constants
    const val STARTER_DRAFT_POOL_SIZE = 6
    const val STARTER_DRAFT_PICK_COUNT = 2
    const val MAX_ROSTER_CAPACITY = 48

    fun toFlatIndex(x: Int, y: Int): Int = y * MAX_GRID_W + x
    fun toCoord(flatIndex: Int): GridCoord = GridCoord(
        x = flatIndex % MAX_GRID_W,
        y = flatIndex / MAX_GRID_W
    )
    fun isInMasterBounds(x: Int, y: Int): Boolean =
        x in 0 until MAX_GRID_W && y in 0 until MAX_GRID_H
}

@Immutable
data class GridCoord(
    val x: Int,
    val y: Int
) {
    val flatIndex: Int get() = GridConstants.toFlatIndex(x, y)
    val parcelX: Int get() = x / GridConstants.PARCEL_SIZE
    val parcelY: Int get() = y / GridConstants.PARCEL_SIZE
    val depthKey: Int get() = (x + y) * 100
}

/**
 * Physical Room Zones painted on the isometric floor.
 */
enum class RoomZoneType(
    val displayName: String,
    val shortCode: String,
    val baseFillColorHex: Long,
    val borderColorHex: Long,
    val description: String
) {
    DINING_HALL(
        displayName = "Dining Hall",
        shortCode = "DINE",
        baseFillColorHex = 0xFF342840,
        borderColorHex = 0xFFF4C44E,
        description = "Customer seating & table service zone"
    ),
    KITCHEN_LINE(
        displayName = "Kitchen Line",
        shortCode = "COOK",
        baseFillColorHex = 0xFF3B2428,
        borderColorHex = 0xFFFF6B4A,
        description = "Multi-station prep, cooking & plating line"
    ),
    WALK_IN_FREEZER(
        displayName = "Walk-In Freezer (-18°C)",
        shortCode = "CRYO",
        baseFillColorHex = 0xFF1A3648,
        borderColorHex = 0xFF56CCF2,
        description = "Powered cold storage halting perishable spoilage"
    ),
    DRY_STORAGE(
        displayName = "Dry Pantry",
        shortCode = "PANT",
        baseFillColorHex = 0xFF332B22,
        borderColorHex = 0xFFD9A05B,
        description = "Shelf-stable crate racks & spice vault"
    ),
    LOADING_DOCK(
        displayName = "Loading Dock",
        shortCode = "DOCK",
        baseFillColorHex = 0xFF282B34,
        borderColorHex = 0xFF9BA5B8,
        description = "3-day delivery arrival bay & crate hauling origin"
    ),
    STAFF_BREAK_ROOM(
        displayName = "Staff Break Room",
        shortCode = "REST",
        baseFillColorHex = 0xFF1E3834,
        borderColorHex = 0xFF4CE0B3,
        description = "Staff lounge & morale zone"
    ),
    UTILITY_POWER(
        displayName = "Power & Breaker Bay",
        shortCode = "PWR",
        baseFillColorHex = 0xFF3A1F2D,
        borderColorHex = 0xFFFF4769,
        description = "Breaker box & backup generator (Saboteur target)"
    );

    val buildPaintButtonLabel: String
        get() = when (this) {
            DINING_HALL -> "DINING"
            KITCHEN_LINE -> "KITCHEN"
            WALK_IN_FREEZER -> "FREEZER"
            STAFF_BREAK_ROOM -> "BREAK_ROOM"
            LOADING_DOCK -> "LOADING_DOCK"
            else -> shortCode
        }

    companion object {
        val DINING: RoomZoneType get() = DINING_HALL
        val KITCHEN: RoomZoneType get() = KITCHEN_LINE
        val FREEZER: RoomZoneType get() = WALK_IN_FREEZER
        val BREAK_ROOM: RoomZoneType get() = STAFF_BREAK_ROOM

        val buildModePaintableZones: List<RoomZoneType> = listOf(
            DINING_HALL,
            KITCHEN_LINE,
            WALK_IN_FREEZER,
            LOADING_DOCK
        )
    }
}

/**
 * Milestone 11 Station Roles for Multi-Stage Recipe Assembly Line Routing:
 * - STORAGE: Fridges & Shelves (`fridge*`, `shelf*`, `spicerack*`, `cabinet*`, `rack*`, `keg*`)
 * - PREP: Counters & Cutting Boards (`counter*`, `board*`, `processor*`, `mixer*`, `blender*`)
 * - COOK: Stoves & Microwaves (`cooker*` [non-hood], `microwave*`, `hotplate*`, `portablecooker*`, `minigrill*`, `sg_*`, `toaster*`, `ricecooker*`)
 * - NONE: Tables, Chairs, Decor, Walls, Doors, Sinks, etc.
 */
enum class StationRole(val displayLabel: String, val badgeColorHex: Long) {
    STORAGE("STORAGE", 0xFF56CCF2),
    PREP_CHOP("PREP_CHOP", 0xFF6FCF97),
    PREP_GRATE("PREP_GRATE", 0xFFF2C94C),
    PREP_CRUSH("PREP_CRUSH", 0xFFBB6BD9),
    BREW("BREW", 0xFFD9A05B),
    PREP("PREP", 0xFF4CE0B3),
    COOK("COOK", 0xFFFF6B4A),
    NONE("NONE", 0xFF9BA5B8);

    val isPrepToolOrCounter: Boolean
        get() = this == PREP_CHOP || this == PREP_GRATE || this == PREP_CRUSH || this == PREP
}

typealias RecipeToolTag = StationRole

/**
 * Milestone 8.5 Universal Style Palette:
 * Replaces the legacy `FurnitureStyleTheme` enum so all furniture and architecture belong
 * to one unified, universal style across the codebase.
 */
object UniversalStylePalette {
    const val DISPLAY_NAME: String = "Universal Bistro"
    const val FLOOR_PRIMARY_HEX: Long = 0xFF2E2738L
    const val FLOOR_SECONDARY_HEX: Long = 0xFF3E354BL
    const val WALL_COLOR_HEX: Long = 0xFFB03042L
    const val TRIM_ACCENT_HEX: Long = 0xFFF25C70L
}

/**
 * The 5 customizable architectural/furniture slots inside each room zone.
 */
enum class FurnitureSlotType(val displayName: String) {
    FLOOR_TILES("Flooring"),
    WALLPAPER("Wallpaper"),
    WINDOWS("Windows"),
    PRIMARY_FURNITURE("Tables & Counters"),
    DECOR_LIGHTING("Lighting & Decor")
}

@Immutable
data class EquippedFurnitureSlot(
    val slotType: FurnitureSlotType,
    val qualityLevel: Int = 1, // 1..5 stars, scales purchase price & prestige appeal
    val purchaseCost: Int = 150
)

/**
 * Milestone 7 & 8.5 Strict Environment Asset Categorization Enum:
 * Categorizes all pre-rendered 2.5D high-res environment assets into 5 groups,
 * each with its own default isometric dynamic Y-anchor offset (`defaultYOffset`) and Z-layer bias.
 */
enum class EnvironmentAssetCategory(
    val displayName: String,
    val defaultYOffset: Float,
    val zLayerOrderBias: Int
) {
    Appliance(
        displayName = "Appliance",
        defaultYOffset = 0f,
        zLayerOrderBias = 0
    ),
    Seating(
        displayName = "Seating",
        defaultYOffset = 0f,
        zLayerOrderBias = 0
    ),
    Table(
        displayName = "Table",
        defaultYOffset = 0f,
        zLayerOrderBias = 0
    ),
    WallDecor(
        displayName = "WallDecor",
        defaultYOffset = 0f,
        zLayerOrderBias = -1
    ),
    FloorDecor(
        displayName = "FloorDecor",
        defaultYOffset = 0f,
        zLayerOrderBias = -2
    ),
    TabletopDecor(
        displayName = "TabletopDecor",
        defaultYOffset = 0f,
        zLayerOrderBias = 1
    ),
    Structure(
        displayName = "Structure",
        defaultYOffset = 0f,
        zLayerOrderBias = 0
    ),
    Recreation(
        displayName = "Recreation",
        defaultYOffset = 0f,
        zLayerOrderBias = 0
    )
}

/**
 * Milestone 9 & 11 AssetRegistry Entry:
 * Maps an [EnvironmentAssetCategory] item to a drawable ID from [com.example.ui.AssetRegistry],
 * custom `yOffset` for dynamic bottom-center tile anchoring, multi-tile `gridWidth`/`gridHeight`,
 * and [stationRole] (`STORAGE`, `PREP`, `COOK`, `NONE`).
 */
@Immutable
data class EnvironmentAssetEntry(
    val itemKey: String,
    val displayName: String,
    val category: EnvironmentAssetCategory,
    val drawableResId: Int,
    val xOffset: Float = 0f,
    val yOffset: Float = category.defaultYOffset,
    val scale: Float = 1.0f,
    val widthScaleToTile: Float = 1.0f,
    val heightToWidthRatio: Float = 1.125f,
    val gridWidth: Int = 1,
    val gridHeight: Int = 1,
    val stationRole: StationRole = StationRole.NONE
)

typealias FurnitureEntity = EnvironmentPropFixture
typealias ApplianceEntity = StationFixture

/**
 * Milestone 9, 11 & 14 Placed Furniture / Structure / Environment Prop Entity on the Isometric Grid
 * (Seating, WallDecor, FloorDecor, TabletopDecor, Structure [Wall/Door], etc.).
 * Includes [gridWidth] and [gridHeight] for multi-tile support, [stationRole] for multi-stage recipe
 * routing, [customXOffsetDelta] / [customYOffsetDelta] for centered tabletop alignment, and [getInteractionTile].
 */
@Immutable
data class EnvironmentPropFixture(
    val id: String,
    val category: EnvironmentAssetCategory,
    val tileX: Int,
    val tileY: Int,
    val gridWidth: Int = 1,
    val gridHeight: Int = 1,
    val customXOffsetDelta: Float = 0f,
    val customYOffsetDelta: Float = 0f,
    val assetKey: String? = null,
    val direction: IsoDirection = IsoDirection.SW,
    val rotationStep: Int = 0,
    val stationRole: StationRole = StationRole.NONE,
    val isValidForPatrons: Boolean = false,
    val adjacentTableOrCounterCoord: GridCoord? = null,
    val preppedOutputBuffer: List<String> = emptyList(),
    val maxPreppedBufferCapacity: Int = 3,
    val storedIngredients: Map<CulinaryIngredient, Int> = emptyMap()
) {
    val isWallStructure: Boolean
        get() = category == EnvironmentAssetCategory.Structure &&
            (assetKey ?: "").lowercase().startsWith("wall")

    val isDoorStructure: Boolean
        get() = category == EnvironmentAssetCategory.Structure &&
            (assetKey ?: "").lowercase().startsWith("door")

    val isCounterProp: Boolean
        get() = (assetKey ?: "").lowercase().startsWith("counter")

    val storageCategory: StorageCategory?
        get() = StorageCategory.fromAssetKey(assetKey)

    val maxStorageCapacity: Int
        get() = storageCategory?.defaultMaxCapacity ?: 0

    val currentStoredUnits: Int
        get() = storedIngredients.values.sum()

    val remainingStorageCapacity: Int
        get() = (maxStorageCapacity - currentStoredUnits).coerceAtLeast(0)

    val widthInTiles: Int
        get() = gridWidth

    val heightInTiles: Int
        get() = gridHeight

    /**
     * Milestone 15.3 Dynamic Multi-Tile Rotation (X/Y Swap):
     * Rotates the entity 90 degrees and swaps its internal grid footprint if asymmetrical.
     */
    fun rotate90Degrees(): EnvironmentPropFixture {
        val nextDir = direction.next()
        var widthInTiles = gridWidth
        var heightInTiles = gridHeight
        if (widthInTiles != heightInTiles) {
            val temp = widthInTiles
            widthInTiles = heightInTiles
            heightInTiles = temp
        }
        return copy(
            direction = nextDir,
            rotationStep = rotationStep + 1,
            gridWidth = widthInTiles,
            gridHeight = heightInTiles
        )
    }

    fun getInteractionTile(): GridCoord {
        val rawX = when {
            direction.dx > 0 -> tileX + gridWidth - 1 + direction.dx
            direction.dx < 0 -> tileX + direction.dx
            else -> tileX
        }
        val rawY = when {
            direction.dy > 0 -> tileY + gridHeight - 1 + direction.dy
            direction.dy < 0 -> tileY + direction.dy
            else -> tileY
        }
        return GridCoord(
            x = rawX.coerceIn(0, GridConstants.MAX_GRID_W - 1),
            y = rawY.coerceIn(0, GridConstants.MAX_GRID_H - 1)
        )
    }
}

/**
 * Milestone 8.5 Valid Seating Registration Entry:
 * Represents a placed chair or stool (`Seating`) that passed the cardinal (N, S, E, W)
 * adjacency check against a placed Table or Counter entity.
 */
@Immutable
data class ValidPatronSeat(
    val seatPropId: String,
    val seatCoord: GridCoord,
    val adjacentSurfaceId: String,
    val adjacentSurfaceCoord: GridCoord,
    val isCounterSeat: Boolean = false
)

/**
 * Computed result of a Room's Universal Quality Set Bonus.
 */
@Immutable
data class RoomStyleSetBonusResult(
    val zoneType: RoomZoneType,
    val matchingSlotCount: Int, // Out of 5 slots
    val totalSlots: Int = 5,
    val averageQualityLevel: Float = 1.0f,
    val isMinorSetActive: Boolean, // >= 3 slots
    val isFullSetActive: Boolean,  // == 5 slots
    val passiveTipBonusPercent: Int,
    val resonantOrigins: List<MonsterOrigin>,
    val uncomfortableOrigins: List<MonsterOrigin>
) {
    val setTierLabel: String
        get() = when {
            isFullSetActive -> "5/5 FULL SET (${UniversalStylePalette.DISPLAY_NAME})"
            isMinorSetActive -> "$matchingSlotCount/5 PARTIAL SET (${UniversalStylePalette.DISPLAY_NAME})"
            else -> "$matchingSlotCount/5 Standard Setup"
        }
}

/**
 * Sealed Class hierarchy for the 6 Monster Girl Origins (Factions):
 * Feral, Arcane, Abyssal, Celestial, Undead, Mechanical.
 */
sealed class MonsterOrigin(
    val id: String,
    val displayName: String,
    val badgeColorHex: Long,
    val factionPassive: String
) {
    data object Feral : MonsterOrigin(
        id = "FERAL",
        displayName = "Feral",
        badgeColorHex = 0xFFF2994A,
        factionPassive = "High velocity & physical kitchen power"
    )

    data object Arcane : MonsterOrigin(
        id = "ARCANE",
        displayName = "Arcane",
        badgeColorHex = 0xFFBB6BD9,
        factionPassive = "Thermal & culinary precision"
    )

    data object Abyssal : MonsterOrigin(
        id = "ABYSSAL",
        displayName = "Abyssal",
        badgeColorHex = 0xFF2D9CDB,
        factionPassive = "Fluid movement & rapid table sanitation"
    )

    data object Celestial : MonsterOrigin(
        id = "CELESTIAL",
        displayName = "Celestial",
        badgeColorHex = 0xFFF2C94C,
        factionPassive = "Refined hospitality & morale stability"
    )

    data object Undead : MonsterOrigin(
        id = "UNDEAD",
        displayName = "Undead",
        badgeColorHex = 0xFFEB5757,
        factionPassive = "Tireless shifts & economical payroll"
    )

    data object Mechanical : MonsterOrigin(
        id = "MECHANICAL",
        displayName = "Mechanical",
        badgeColorHex = 0xFF56CCF2,
        factionPassive = "Consistent execution & heavy logistics"
    )

    companion object {
        val allOrigins: List<MonsterOrigin>
            get() = listOf(
                Feral, Arcane, Abyssal, Celestial, Undead, Mechanical
            )
    }
}

/**
 * Milestone 16.4 Section 3 — Monster Girl Species Catalog with Simplified Passive Species Buffs:
 * - Centaur: +20% Movement Speed (`moveSpeedMultiplier = 1.20f`)
 * - Orc: +20% Prep/Cooking Speed (`prepCookSpeedMultiplier = 1.20f`)
 * - Slime: +30% Table Cleaning Speed (`tableCleaningSpeedMultiplier = 1.30f`)
 * - Jiangshi: -20% Base Wage Cost (`wageCostMultiplier = 0.80f`)
 */
enum class MonsterGirlSpecies(
    val speciesNumber: Int,
    val displayName: String,
    val origin: MonsterOrigin,
    val baseCookingSkill: Int,   // 1..100 scale
    val baseServiceSkill: Int,   // 1..100 scale
    val moveSpeedMultiplier: Float,
    val carryCapacity: Int,
    val squeezePenaltyFactor: Float,
    val interactionReachTiles: Float,
    val baseHourlyWage: Int,
    val primaryAffinity: String,
    val stressQuirkName: String = "Focused Worker",
    val stressQuirkEffect: String = "Works steadily throughout scheduled shifts"
) {
    // 1. FERAL ORIGIN
    CENTAUR(
        speciesNumber = 1,
        displayName = "Centaur Outrider",
        origin = MonsterOrigin.Feral,
        baseCookingSkill = 48,
        baseServiceSkill = 72,
        moveSpeedMultiplier = 1.20f, // +20% Movement Speed
        carryCapacity = 4,
        squeezePenaltyFactor = 1.00f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 18,
        primaryAffinity = "+20% Movement Speed"
    ),
    ORC(
        speciesNumber = 25,
        displayName = "Orc Sous-Brawler",
        origin = MonsterOrigin.Feral,
        baseCookingSkill = 86,
        baseServiceSkill = 60,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 3,
        squeezePenaltyFactor = 1.00f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 16,
        primaryAffinity = "+20% Prep/Cooking Speed"
    ),
    HARPY(
        speciesNumber = 2,
        displayName = "Harpy Sky-Runner",
        origin = MonsterOrigin.Feral,
        baseCookingSkill = 52,
        baseServiceSkill = 84,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 2,
        squeezePenaltyFactor = 0.50f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 17,
        primaryAffinity = "Standard Species Trait"
    ),
    WEREWOLF(
        speciesNumber = 3,
        displayName = "Werewolf Grillmaster",
        origin = MonsterOrigin.Feral,
        baseCookingSkill = 82,
        baseServiceSkill = 58,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 3,
        squeezePenaltyFactor = 1.00f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 20,
        primaryAffinity = "Standard Species Trait"
    ),
    NEKOMATA(
        speciesNumber = 4,
        displayName = "Nekomata Barista",
        origin = MonsterOrigin.Feral,
        baseCookingSkill = 68,
        baseServiceSkill = 88,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 2,
        squeezePenaltyFactor = 0.40f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 10,
        primaryAffinity = "Standard Species Trait"
    ),

    // 2. ARCANE ORIGIN
    DRAGONKIN(
        speciesNumber = 5,
        displayName = "Dragonkin Flame Chef",
        origin = MonsterOrigin.Arcane,
        baseCookingSkill = 92,
        baseServiceSkill = 60,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 2,
        squeezePenaltyFactor = 1.00f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 19,
        primaryAffinity = "Standard Species Trait"
    ),
    KITSUNE(
        speciesNumber = 6,
        displayName = "Kitsune Nine-Tail Hostess",
        origin = MonsterOrigin.Arcane,
        baseCookingSkill = 64,
        baseServiceSkill = 94,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 2,
        squeezePenaltyFactor = 0.80f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 17,
        primaryAffinity = "Standard Species Trait"
    ),
    HOMUNCULUS(
        speciesNumber = 7,
        displayName = "Alchemical Homunculus",
        origin = MonsterOrigin.Arcane,
        baseCookingSkill = 88,
        baseServiceSkill = 62,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 2,
        squeezePenaltyFactor = 0.60f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 15,
        primaryAffinity = "Standard Species Trait"
    ),
    GARGOYLE(
        speciesNumber = 8,
        displayName = "Gargoyle Stone Warden",
        origin = MonsterOrigin.Arcane,
        baseCookingSkill = 70,
        baseServiceSkill = 55,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 4,
        squeezePenaltyFactor = 1.00f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 10,
        primaryAffinity = "Standard Species Trait"
    ),

    // 3. ABYSSAL ORIGIN
    SLIME(
        speciesNumber = 9,
        displayName = "Gelatinous Slime Steward",
        origin = MonsterOrigin.Abyssal,
        baseCookingSkill = 62,
        baseServiceSkill = 76,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 2,
        squeezePenaltyFactor = 0.00f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 10,
        primaryAffinity = "+30% Table Cleaning Speed"
    ),
    ARACHNE(
        speciesNumber = 10,
        displayName = "Arachne Silk Plater",
        origin = MonsterOrigin.Abyssal,
        baseCookingSkill = 86,
        baseServiceSkill = 70,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 3,
        squeezePenaltyFactor = 1.00f,
        interactionReachTiles = 1.5f,
        baseHourlyWage = 16,
        primaryAffinity = "Standard Species Trait"
    ),
    SCYLLA(
        speciesNumber = 11,
        displayName = "Scylla Octo-Sous Chef",
        origin = MonsterOrigin.Abyssal,
        baseCookingSkill = 85,
        baseServiceSkill = 66,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 4,
        squeezePenaltyFactor = 1.00f,
        interactionReachTiles = 1.5f,
        baseHourlyWage = 13,
        primaryAffinity = "Standard Species Trait"
    ),
    LAMIA(
        speciesNumber = 12,
        displayName = "Lamia Thermal Server",
        origin = MonsterOrigin.Abyssal,
        baseCookingSkill = 65,
        baseServiceSkill = 85,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 3,
        squeezePenaltyFactor = 1.00f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 11,
        primaryAffinity = "Standard Species Trait"
    ),

    // 4. CELESTIAL ORIGIN
    VALKYRIE(
        speciesNumber = 13,
        displayName = "Valkyrie Banquet Captain",
        origin = MonsterOrigin.Celestial,
        baseCookingSkill = 74,
        baseServiceSkill = 89,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 3,
        squeezePenaltyFactor = 0.90f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 15,
        primaryAffinity = "Standard Species Trait"
    ),
    SERAPH(
        speciesNumber = 14,
        displayName = "Seraph Six-Wing Maître D'",
        origin = MonsterOrigin.Celestial,
        baseCookingSkill = 78,
        baseServiceSkill = 96,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 2,
        squeezePenaltyFactor = 0.70f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 21,
        primaryAffinity = "Standard Species Trait"
    ),
    UNICORN(
        speciesNumber = 15,
        displayName = "Unicorn Pâtissière",
        origin = MonsterOrigin.Celestial,
        baseCookingSkill = 90,
        baseServiceSkill = 80,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 2,
        squeezePenaltyFactor = 1.00f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 19,
        primaryAffinity = "Standard Species Trait"
    ),
    DRYAD(
        speciesNumber = 16,
        displayName = "Dryad Botanical Chef",
        origin = MonsterOrigin.Celestial,
        baseCookingSkill = 87,
        baseServiceSkill = 75,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 2,
        squeezePenaltyFactor = 0.85f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 15,
        primaryAffinity = "Standard Species Trait"
    ),

    // 5. UNDEAD ORIGIN
    VAMPIRE(
        speciesNumber = 17,
        displayName = "Vampire Grand Sommelier",
        origin = MonsterOrigin.Undead,
        baseCookingSkill = 80,
        baseServiceSkill = 93,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 2,
        squeezePenaltyFactor = 0.75f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 20,
        primaryAffinity = "Standard Species Trait"
    ),
    DULLAHAN(
        speciesNumber = 18,
        displayName = "Dullahan Dual-Zone Expediter",
        origin = MonsterOrigin.Undead,
        baseCookingSkill = 76,
        baseServiceSkill = 82,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 3,
        squeezePenaltyFactor = 0.90f,
        interactionReachTiles = 1.5f,
        baseHourlyWage = 17,
        primaryAffinity = "Standard Species Trait"
    ),
    BANSHEE(
        speciesNumber = 19,
        displayName = "Banshee Sonic Sanitizer",
        origin = MonsterOrigin.Undead,
        baseCookingSkill = 58,
        baseServiceSkill = 78,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 2,
        squeezePenaltyFactor = 0.50f,
        interactionReachTiles = 1.5f,
        baseHourlyWage = 13,
        primaryAffinity = "Standard Species Trait"
    ),
    JIANGSHI(
        speciesNumber = 20,
        displayName = "Jiangshi Cryo-Hauler",
        origin = MonsterOrigin.Undead,
        baseCookingSkill = 55,
        baseServiceSkill = 60,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 4,
        squeezePenaltyFactor = 1.00f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 10,
        primaryAffinity = "-20% Base Wage Cost"
    ),

    // 6. MECHANICAL ORIGIN
    AUTOMATON(
        speciesNumber = 21,
        displayName = "Aegis Culinary Automaton",
        origin = MonsterOrigin.Mechanical,
        baseCookingSkill = 88,
        baseServiceSkill = 74,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 3,
        squeezePenaltyFactor = 1.00f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 16,
        primaryAffinity = "Standard Species Trait"
    ),
    CYBORG(
        speciesNumber = 22,
        displayName = "Cyborg Line Overclocker",
        origin = MonsterOrigin.Mechanical,
        baseCookingSkill = 86,
        baseServiceSkill = 72,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 3,
        squeezePenaltyFactor = 1.00f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 18,
        primaryAffinity = "Standard Species Trait"
    ),
    CLOCKWORK_DOLL(
        speciesNumber = 23,
        displayName = "Clockwork Patisserie Doll",
        origin = MonsterOrigin.Mechanical,
        baseCookingSkill = 84,
        baseServiceSkill = 88,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 2,
        squeezePenaltyFactor = 0.70f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 14,
        primaryAffinity = "Standard Species Trait"
    ),
    GOLEM(
        speciesNumber = 24,
        displayName = "Obsidian Hearth Golem",
        origin = MonsterOrigin.Mechanical,
        baseCookingSkill = 75,
        baseServiceSkill = 52,
        moveSpeedMultiplier = 1.00f,
        carryCapacity = 5,
        squeezePenaltyFactor = 1.00f,
        interactionReachTiles = 1.0f,
        baseHourlyWage = 17,
        primaryAffinity = "Standard Species Trait"
    );

    /**
     * Milestone 16.4 Section 3 — Simplified Passive Buff System tied strictly to Monster Species:
     * - Centaur: +20% Movement Speed (`moveSpeedMultiplier = 1.20f`)
     * - Orc: +20% Prep/Cooking Speed (`prepCookSpeedMultiplier = 1.20f`)
     * - Slime: +30% Table Cleaning Speed (`tableCleaningSpeedMultiplier = 1.30f`)
     * - Jiangshi: -20% Base Wage Cost (`wageCostMultiplier = 0.80f`)
     */
    val prepCookSpeedMultiplier: Float
        get() = if (this == ORC) 1.20f else 1.00f

    val tableCleaningSpeedMultiplier: Float
        get() = if (this == SLIME) 1.30f else 1.00f

    val wageCostMultiplier: Float
        get() = if (this == JIANGSHI) 0.80f else 1.00f

    val effectiveBaseHourlyWage: Int
        get() = (baseHourlyWage * wageCostMultiplier).roundToInt().coerceAtLeast(1)

    val passiveSpeciesBuffLabel: String
        get() = when (this) {
            CENTAUR -> "+20% Movement Speed"
            ORC -> "+20% Prep/Cooking Speed"
            SLIME -> "+30% Table Cleaning Speed"
            JIANGSHI -> "-20% Base Wage Cost"
            else -> "No Special Modifier"
        }
}

/**
 * Recruitment Channel for the Phase 3 Hiring Pipeline (Milestone 4).
 */
enum class RecruitmentChannel(val displayName: String) {
    STARTER_DRAFT("Founding 2-of-6 Draft"),
    ONLINE_APPLICATION("Online Application (HR Inbox)"),
    IN_PERSON_WALK_IN("In-Person Walk-In (On Floor)")
}

/**
 * Represents a Monster Girl candidate in the 2-of-6 Starter Draft Pool, the Online Applications
 * Inbox, or standing on the sidewalk/entrance as a spontaneous In-Person Walk-In (`ApplicantEntity`).
 */
@Immutable
data class ApplicantCandidate(
    val candidateId: String,
    val name: String,
    val species: MonsterGirlSpecies,
    val channel: RecruitmentChannel,
    val cookingSkill: Int,
    val serviceSkill: Int,
    val requestedHourlyWage: Int,
    val walkInCoord: GridCoord? = null, // Current tile coordinate on sidewalk/dining room
    val renderX: Float = (walkInCoord?.x ?: 10).toFloat(),
    val renderY: Float = (walkInCoord?.y ?: 18).toFloat(),
    val targetDiningCoord: GridCoord? = null,
    val pathWaypoints: List<GridCoord> = emptyList(),
    val isMoving: Boolean = false,
    val hasReachedDiningRoom: Boolean = false,
    val expiresInHours: Int = 24,
    val hasExclamationMark: Boolean = true, // Floating (!) above Walk-In sprite once inside DINING; consumed when tapped
    val remainingWaitSec: Float = 45f,      // Walk-In despawn countdown timer if ignored
    val maxWaitSec: Float = 45f
) {
    val requestedWage: Int
        get() = requestedHourlyWage

    val preferredRole: StaffRole
        get() = if (cookingSkill >= serviceSkill) StaffRole.BOH_COOK else StaffRole.FOH_SERVER
}

typealias JobApplicant = ApplicantCandidate
typealias ApplicantEntity = ApplicantCandidate

/**
 * Milestone 15.4 Section 2 — PTO & Time-Off Request Data Structures:
 */
enum class TimeOffRequestStatus(val displayLabel: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    DENIED("Denied")
}

@Immutable
data class TimeOffRequest(
    val id: String,
    val staffId: String,
    val staffName: String,
    val requestDate: String, // Formatted Month/Day (e.g., "Aug 14")
    val targetDayNumber: Int = 1,
    val targetDayOfWeek: DayOfWeekCalendar = DayOfWeekCalendar.MONDAY,
    val isPaid: Boolean,
    val status: TimeOffRequestStatus = TimeOffRequestStatus.PENDING
)

/**
 * Complete Hiring & Roster Pipeline State (Max Capacity = 48).
 */
@Immutable
data class HiringPipelineState(
    val maxRosterCapacity: Int = GridConstants.MAX_ROSTER_CAPACITY, // Hard cap: 48
    val currentRosterCount: Int = 0,
    val starterDraftPool: List<ApplicantCandidate> = emptyList(), // Pool of 6
    val selectedStarterIds: Set<String> = emptySet(),             // 2 selected from the 6
    val isStarterDraftComplete: Boolean = false,
    val unlockedSpecies: Set<MonsterGirlSpecies> = emptySet(),    // Milestone 14.7 Codex Discovery Set
    val onlineApplications: List<ApplicantCandidate> = emptyList(),
    val walkInApplicants: List<ApplicantCandidate> = emptyList(),
    val timeOffRequests: List<TimeOffRequest> = emptyList(),      // Milestone 15.4 PTO & Time-Off Requests
    val hasPendingApplication: Boolean = false,                   // Milestone 14.9 Online Notification Badge (!)
    val activeReviewCandidateId: String? = null,                  // Milestone 14.9 Active Wage Negotiation Candidate ID
    val lastRecruitmentLog: String = "Select 2 Founding Monster Girls from the randomized pool of 6!"
)

/**
 * Cooking & Restaurant Station Categories.
 */
enum class StationCategory(
    val displayName: String,
    val shortLabel: String,
    val colorHex: Long
) {
    PREP_COUNTER("Prep & Chopping Counter", "PREP", 0xFF4CE0B3),
    FLAME_STOVE("Commercial 2x1 Cooking Station", "STOVE", 0xFFFF6B4A),
    PLATING_PASS("Expedite & Plating Pass", "PLATE", 0xFFF4C44E),
    DISH_PIT("Sanitation & Dish Pit", "WASH", 0xFF56CCF2),
    DINING_TABLE("Customer Dining Booth", "TABLE", 0xFFBB6BD9),
    FREEZER_RACK("Cryo Storage Rack", "CRYO", 0xFF2D9CDB),
    BREAK_COUCH("Staff Recovery Lounge", "REST", 0xFF6FCF97),
    POWER_BREAKER("Main Power Breaker", "PWR", 0xFFFF4769)
}

/**
 * Milestone 14 Time-Gated & Exponential Station Upgrades (No Modular Attachments):
 * - Tier 1: 1x1 footprint, 0% task time reduction (1.00f multiplier), unlocked Day 1, Cost $0
 * - Tier 2: 1x1 footprint, -15% task time (0.85f duration multiplier), unlocks on Day 5, Cost $500
 * - Tier 3: 2x1 footprint, -30% task time (0.70f duration multiplier), unlocks on Day 12, Cost $2,500
 * - Tier 4: 2x2 footprint, -50% task time (0.50f duration multiplier), unlocks on Day 25, Cost $12,000
 */
@Immutable
data class StationTierSpec(
    val tier: Int,
    val title: String,
    val footprintW: Int,
    val footprintH: Int,
    val bufferCapacity: Int,
    val taskTimeReductionPercent: Int,
    val taskTimeMultiplier: Float,
    val speedMultiplier: Float,
    val unlockDay: Int,
    val upgradeCost: Int
) {
    companion object {
        const val MAX_TIER = 4

        fun forTier(tier: Int, baseW: Int = 1, baseH: Int = 1): StationTierSpec {
            return when (tier.coerceIn(1, MAX_TIER)) {
                1 -> StationTierSpec(
                    tier = 1,
                    title = "Tier 1 • ${baseW}x${baseH} Starter Station",
                    footprintW = baseW.coerceAtLeast(1),
                    footprintH = baseH.coerceAtLeast(1),
                    bufferCapacity = 2,
                    taskTimeReductionPercent = 0,
                    taskTimeMultiplier = 1.00f,
                    speedMultiplier = 1.00f,
                    unlockDay = 1,
                    upgradeCost = 0
                )
                2 -> StationTierSpec(
                    tier = 2,
                    title = "Tier 2 • 1x1 (-15% Task Time)",
                    footprintW = maxOf(1, baseW),
                    footprintH = maxOf(1, baseH),
                    bufferCapacity = 3,
                    taskTimeReductionPercent = 15,
                    taskTimeMultiplier = 0.85f,
                    speedMultiplier = 1.0f / 0.85f,
                    unlockDay = 5,
                    upgradeCost = 500
                )
                3 -> StationTierSpec(
                    tier = 3,
                    title = "Tier 3 • 2x1 (-30% Task Time)",
                    footprintW = 2,
                    footprintH = maxOf(1, baseH),
                    bufferCapacity = 4,
                    taskTimeReductionPercent = 30,
                    taskTimeMultiplier = 0.70f,
                    speedMultiplier = 1.0f / 0.70f,
                    unlockDay = 12,
                    upgradeCost = 2500
                )
                else -> StationTierSpec(
                    tier = 4,
                    title = "Tier 4 • 2x2 (-50% Task Time)",
                    footprintW = 2,
                    footprintH = 2,
                    bufferCapacity = 6,
                    taskTimeReductionPercent = 50,
                    taskTimeMultiplier = 0.50f,
                    speedMultiplier = 2.00f,
                    unlockDay = 25,
                    upgradeCost = 12000
                )
            }
        }
    }
}

/**
 * Milestone 13 Physical Supply Chain Ingredient Crate Types:
 * - Standard Delivery: Base cash cost, arrives in exactly 3 in-game days.
 * - Emergency Courier: Strictly 5.0x base cash cost, arrives instantly on the LOADING_DOCK.
 */
enum class SupplyIngredientType(
    val displayLabel: String,
    val shortCode: String,
    val unitsPerCrate: Int,
    val baseCostPerCrate: Int,
    val emergencyCostPerCrate: Int, // 5.0x baseCostPerCrate
    val badgeColorHex: Long
) {
    MEAT(
        displayLabel = "Bulk Meat Crate",
        shortCode = "Meat",
        unitsPerCrate = 38, // 1.5x delivery buff (base 25 -> 38)
        baseCostPerCrate = 60,
        emergencyCostPerCrate = 300, // 5.0x base cost ($60 * 5.0)
        badgeColorHex = 0xFFFF6B4A
    ),
    PRODUCE(
        displayLabel = "Fresh Produce Crate",
        shortCode = "Produce",
        unitsPerCrate = 38, // 1.5x delivery buff (base 25 -> 38)
        baseCostPerCrate = 40,
        emergencyCostPerCrate = 200, // 5.0x base cost ($40 * 5.0)
        badgeColorHex = 0xFF4CE0B3
    );

    val displayName: String
        get() = shortCode

    val baseCrateCost: Int
        get() = baseCostPerCrate

    val emergencyCourierCost: Int
        get() = emergencyCostPerCrate
}

/**
 * Milestone 15.7 Section 4 — Strict Storage Categorization & Capacity Limits:
 * - [PERISHABLE_COLD]: Fridges (`fridge*`) — only accept perishable/cold items (Meat, Cheese, Lettuce, Tomato, Dough).
 * - [NON_PERISHABLE]: Pantry Cabinets (`cabinet*`, `shelf*`, `rack*`) — only accept dry/shelf-stable items (Buns, Pasta, CoffeeBeans, TacoShell, Potato, PineNuts).
 * - [CONDIMENT]: Spice Racks (`spicerack*`) — only accept condiments/herbs (Basil, TomatoSauce).
 */
enum class StorageCategory(
    val displayLabel: String,
    val applianceLabel: String,
    val defaultMaxCapacity: Int
) {
    PERISHABLE_COLD("Perishable / Cold", "Fridge", 60),
    NON_PERISHABLE("Non-Perishable / Dry", "Pantry Cabinet", 60),
    CONDIMENT("Condiments & Spices", "Spice Rack", 40);

    companion object {
        fun fromAssetKey(assetKey: String?): StorageCategory? {
            val key = (assetKey ?: "").lowercase()
            return when {
                key.startsWith("fridge") -> PERISHABLE_COLD
                key.startsWith("spicerack") -> CONDIMENT
                key.startsWith("cabinet") || key.startsWith("shelf") || key.startsWith("rack") -> NON_PERISHABLE
                else -> null
            }
        }
    }
}

/**
 * Milestone 15.7 Section 4 — Physical Box Types in Walk-In Freezer / Loading Dock:
 * - [DELIVERY_BOX]: Arrives from supply delivery, moved into Walk-In Freezer, and only despawns
 *   once every ingredient inside is stocked into a matching Fridge, Pantry Cabinet, or Spice Rack.
 * - [STORAGE_BOX]: Created at End of Shift (22:00 Closing Phase) containing ONLY perishable/cold items
 *   removed from kitchen prep fridges/counters and stored overnight in the Walk-In Freezer.
 */
enum class CrateBoxType(val displayLabel: String) {
    DELIVERY_BOX("Delivery Box"),
    STORAGE_BOX("Overnight Storage Box")
}

/**
 * Milestone 13, 14 & 15.7 Physical Supply Crate Entity (`CrateEntity`) on the Isometric Grid:
 * Dropped onto the outdoor `LOADING_DOCK` zone by the animated `DeliveryDriverEntity`
 * (or spawned via supply delivery), moved into the `WALK_IN_FREEZER`, and only despawns
 * when all ingredients in [ingredientPayload] are stocked into their matching storage appliances.
 */
@Immutable
data class CrateEntity(
    val id: String,
    val ingredientType: SupplyIngredientType,
    val quantity: Int = ingredientType.unitsPerCrate,
    val tileX: Int,
    val tileY: Int,
    val crateLabel: String = "${quantity}x ${ingredientType.shortCode}",
    val ingredientPayload: Map<CulinaryIngredient, Int> = emptyMap(),
    val claimedByStaffId: String? = null,
    val boxType: CrateBoxType = CrateBoxType.DELIVERY_BOX,
    val isInFreezer: Boolean = false
) {
    val coord: GridCoord
        get() = GridCoord(tileX, tileY)
}

/**
 * Milestone 14 Granular Supply UI Offer Category:
 * - [INDIVIDUAL]: Single ingredient crate (e.g., `10x Tomato for $15`)
 * - [BULK_PACKAGE]: Assorted bulk shipment (e.g., `50x Produce Assortment for $60`)
 */
enum class SupplyOfferCategory(val displayTitle: String) {
    INDIVIDUAL("Individual"),
    BULK_PACKAGE("Bulk Package");

    val displayLabel: String
        get() = displayTitle
}

/**
 * Milestone 14.5 Supplies Shop Category Headers:
 * Categorizes both Individual and Bulk supply items into Meats, Produce, and Dry Goods.
 */
enum class SupplyDepartmentHeader(
    val displayTitle: String,
    val badgeColorHex: Long
) {
    MEATS("Meats & Dairy", 0xFFFF6B4A),
    PRODUCE("Produce", 0xFF4CE0B3),
    DRY_GOODS("Dry Goods", 0xFFF4C44E)
}

/**
 * QoL Polish Phase Section 4 — Supplies Catalog Dropdown Filter Categories:
 * Options for the "Category: [All]" DropdownMenu in SupplyOrderingModalDialog.
 */
enum class SupplyFilterCategory(val displayLabel: String) {
    ALL("All"),
    MEAT("Meat"),
    PRODUCE("Produce"),
    DAIRY("Dairy"),
    DRY_GOODS("Dry Goods"),
    BULK("Bulk")
}

/**
 * Milestone 14 & 14.5 Granular Supply Catalog Offer Item:
 * Defines an Individual ingredient purchase or a Bulk Package with its exact yield breakdown,
 * department header (Meats, Produce, Dry Goods), Standard Delivery (3-day) cash price,
 * and Rush Delivery (Emergency 5.0x cost) cash price.
 */
@Immutable
data class SupplyOfferItem(
    val offerId: String,
    val title: String,
    val category: SupplyOfferCategory,
    val department: SupplyDepartmentHeader = SupplyDepartmentHeader.PRODUCE,
    val price: Int,
    val totalUnitsYielded: Int,
    val crateCount: Int = 1,
    val ingredientYieldMap: Map<CulinaryIngredient, Int>,
    val primarySupplyType: SupplyIngredientType = SupplyIngredientType.PRODUCE,
    val badgeColorHex: Long = 0xFF4CE0B3
) {
    val standardPrice: Int
        get() = price

    val rushPrice: Int
        get() = price * 5

    fun standardPriceFor(archetype: RestaurantArchetype): Int =
        (price * archetype.ingredientCostMultiplier).roundToInt().coerceAtLeast(1)

    fun rushPriceFor(archetype: RestaurantArchetype): Int =
        (price * archetype.ingredientCostMultiplier * archetype.emergencyDeliveryMultiplier).roundToInt().coerceAtLeast(1)

    /**
     * Milestone 17.3 Section 1 — 1.5x Delivery Box Yield Buff:
     * Every time ingredients are ordered/delivered, the DeliveryBox yield is multiplied by 1.5x.
     */
    val ingredientQuantities: Map<CulinaryIngredient, Int>
        get() = ingredientYieldMap.mapValues { (_, qty) ->
            (qty * InventoryManager.DELIVERY_BOX_YIELD_MULTIPLIER).roundToInt().coerceAtLeast(1)
        }

    val boostedTotalUnitsYielded: Int
        get() = ingredientQuantities.values.sum().coerceAtLeast(
            (totalUnitsYielded * InventoryManager.DELIVERY_BOX_YIELD_MULTIPLIER).roundToInt().coerceAtLeast(1)
        )

    val exactYieldDescription: String
        get() = ingredientQuantities.entries.joinToString(", ") { "${it.value}x ${it.key.displayName}" }

    val yieldSummary: String
        get() = exactYieldDescription

    val cratesPerOrder: Int
        get() = crateCount

    val legacySupplyType: SupplyIngredientType
        get() = primarySupplyType
}

/**
 * Milestone 14 Animated Delivery Van Phase on the Asphalt Street:
 */
enum class DeliveryVanPhase(val displayLabel: String) {
    DRIVING_IN("Van Arriving on Street"),
    PARKED_UNLOADING("Unloading Crates to Dock"),
    DRIVING_AWAY("Delivery Complete • Departing")
}

/**
 * Single crate cargo specification queued inside the animated Delivery Van.
 */
@Immutable
data class PendingVanCrateCargo(
    val crateLabel: String,
    val totalUnits: Int,
    val ingredientType: SupplyIngredientType = SupplyIngredientType.PRODUCE,
    val legacyType: SupplyIngredientType = ingredientType,
    val ingredientPayload: Map<CulinaryIngredient, Int> = emptyMap()
)

/**
 * Milestone 14 Animated Isometric Rectangular Delivery Van State on the Asphalt Street (`streetTileX`):
 */
@Immutable
data class DeliveryVanState(
    val vanId: String = "delivery_van_1",
    val phase: DeliveryVanPhase = DeliveryVanPhase.DRIVING_IN,
    val streetTileX: Float = 8f,
    val renderY: Float = 7f,
    val parkTileY: Float = 11.5f,
    val entryTileY: Float = 21f,
    val exitTileY: Float = 8f,
    val pendingCargos: List<PendingVanCrateCargo> = emptyList(),
    val totalTripsPlanned: Int = 1,
    val tripsCompleted: Int = 0,
    val currentOrderTitle: String = "Supply Delivery"
)

/**
 * Milestone 14 Delivery Driver State Machine:
 * Pathfinds back and forth between the parked Delivery Van on the Street and the outdoor `LOADING_DOCK`,
 * dropping one [CrateEntity] per trip until the order is fulfilled.
 */
enum class DeliveryDriverState(val displayLabel: String) {
    WALKING_TO_DOCK("To Loading Dock (Carrying Crate)"),
    DROPPING_CRATE("Dropping Crate on Loading Dock"),
    RETURNING_TO_VAN("Returning to Delivery Van"),
    WALKING_TO_VAN("Returning to Delivery Van")
}

@Immutable
data class DeliveryDriverEntity(
    val driverId: String = "driver_1",
    val gridX: Int,
    val gridY: Int,
    val renderX: Float = gridX.toFloat(),
    val renderY: Float = gridY.toFloat(),
    val state: DeliveryDriverState = DeliveryDriverState.WALKING_TO_DOCK,
    val targetDockCoord: GridCoord,
    val vanCoord: GridCoord = GridCoord(8, 11),
    val vanDoorCoord: GridCoord = vanCoord,
    val carryingCargo: PendingVanCrateCargo? = null,
    val dropTimerSec: Float = 0.25f,
    val pathWaypoints: List<GridCoord> = emptyList(),
    val isMoving: Boolean = false
) {
    val currentLogicalCoord: GridCoord
        get() = GridCoord(renderX.roundToInt(), renderY.roundToInt())
}

/**
 * Milestone 13 Pending 3-Day Standard Supply Delivery Order:
 * Counts down `daysRemaining` (starts at 3) at each day transition; when it hits 0,
 * dispatches the animated Delivery Van to unload [crateCount] [CrateEntity] objects onto `LOADING_DOCK`.
 */
@Immutable
data class PendingSupplyOrder(
    val orderId: String,
    val ingredientType: SupplyIngredientType,
    val crateCount: Int = 1,
    val daysRemaining: Int = 3,
    val orderedOnDay: Int = 1,
    val customTitle: String = "${ingredientType.displayName} Order",
    val customTotalUnits: Int = crateCount * ingredientType.unitsPerCrate,
    val ingredientPayloadPerCrate: Map<CulinaryIngredient, Int> = emptyMap()
) {
    val totalUnits: Int
        get() = customTotalUnits
}

/**
 * Milestone 5, 11, 13 & 14 Task Types for Supply Hauling, Multi-Stage Culinary Tools & Table Service:
 * - Supply Hauling: [UNLOAD_CRATE] (highest priority: Hauler picks up `CrateEntity` on `LOADING_DOCK` -> deposits at `STORAGE` in `FREEZER`)
 * - Stage 1: [FETCH] (requires [StationRole.STORAGE] — Fridge / Shelf)
 * - Stage 2: [PREP] (requires specific tool tag: `PREP_CHOP` Cutting Board, `PREP_GRATE` Cheese Grater, or `PREP_CRUSH` Pestle & Mortar)
 * - Stage 2/3: [BREW] (requires [StationRole.BREW] — Espresso Machine)
 * - Stage 3: [COOK] (requires [StationRole.COOK] — Stove)
 * - Delivery: [SERVE] (delivers finished dish to Patron's Chair)
 */
enum class TaskType(
    val code: String,
    val displayName: String,
    val basePriority: Int,
    val badgeColorHex: Long
) {
    UNLOAD_CRATE("UNLOAD_CRATE", "Unload Supply Crate (Dock -> Freezer)", 160, 0xFFFFB74D),
    STORE_INGREDIENT("STORE_INGREDIENT", "Closing Duty: Store Pre-Prep in Fridge", 150, 0xFF56CCF2),
    CLEAN_TRASH("CLEAN_TRASH", "Clean Floor Trash", 145, 0xFF8BC34A),
    FETCH("FETCH", "Stage 1: Fetch Ingredients from Storage", 90, 0xFF56CCF2),
    PREP("PREP", "Stage 2: Prep at Specific Culinary Tool", 100, 0xFF4CE0B3),
    BREW("BREW", "Stage 2: Brew at Espresso Machine", 108, 0xFFD9A05B),
    COOK("COOK", "Stage 3: Cook at Appliance", 110, 0xFFFF6B4A),
    PLATE("PLATE", "Stage 4: Plate at Counter / Plating Table", 118, 0xFF6FCF97),
    SERVE("SERVE", "Serve Table Order", 125, 0xFFF4C44E);

    companion object {
        val FETCH_INGREDIENT: TaskType get() = FETCH
        val CHOP: TaskType get() = PREP
    }
}

typealias BlackboardTaskType = TaskType
typealias CleanTrashTask = BlackboardTask

/**
 * Milestone 17.3 Section 3 — Dynamic Waste System (`TrashEntity`):
 * Spawned randomly on walkable interior floor tiles; generates a high-priority `CleanTrashTask` (`TaskType.CLEAN_TRASH`)
 * that both BOH (Cooks) and FOH (Servers) can claim when idle or between high-priority jobs (2s clean time).
 */
@Immutable
data class TrashEntity(
    val id: String,
    val tileX: Int,
    val tileY: Int,
    val trashLabel: String = "Floor Trash",
    val variantIndex: Int = 0,
    val spawnedAtInGameMinutes: Int = 8 * 60,
    val claimedByStaffId: String? = null
) {
    val coord: GridCoord
        get() = GridCoord(tileX, tileY)
}

/**
 * Milestone 14 & 17.8 Deep Ingredient Expansion (35 Granular Raw Ingredients):
 * Expands the raw ingredient registry with 22+ new ingredients (including Chicken, Pork, Fish,
 * Shrimp, Lobster, Flour, Sugar, Eggs, Milk, Cheese, Pasta, Rice, Coffee Beans, Tortillas,
 * Spices, Chocolate, Strawberries, Garlic, Butter, Mushrooms, Lamb, Duck, Crab, Oysters, Caviar)
 * integrated with StorageBox (max 250 cap per tile) and DeliveryBox systems.
 */
enum class CulinaryIngredient(
    val displayName: String,
    val shortCode: String,
    val individualPriceFor10: Int = 15,
    val isMeatOrDairyCategory: Boolean = false,
    val storageCategory: StorageCategory = StorageCategory.NON_PERISHABLE
) {
    Meat("Meat", "Meat", individualPriceFor10 = 20, isMeatOrDairyCategory = true, storageCategory = StorageCategory.PERISHABLE_COLD),
    Buns("Buns", "Buns", individualPriceFor10 = 12, isMeatOrDairyCategory = false, storageCategory = StorageCategory.NON_PERISHABLE),
    Lettuce("Lettuce", "Lett", individualPriceFor10 = 12, isMeatOrDairyCategory = false, storageCategory = StorageCategory.PERISHABLE_COLD),
    Tomato("Tomato", "Tom", individualPriceFor10 = 15, isMeatOrDairyCategory = false, storageCategory = StorageCategory.PERISHABLE_COLD),
    Cheese("Cheese", "Chz", individualPriceFor10 = 18, isMeatOrDairyCategory = true, storageCategory = StorageCategory.PERISHABLE_COLD),
    CoffeeBeans("Coffee Beans", "Bean", individualPriceFor10 = 16, isMeatOrDairyCategory = false, storageCategory = StorageCategory.NON_PERISHABLE),
    Pasta("Pasta", "Pasta", individualPriceFor10 = 14, isMeatOrDairyCategory = false, storageCategory = StorageCategory.NON_PERISHABLE),
    Basil("Basil", "Basil", individualPriceFor10 = 12, isMeatOrDairyCategory = false, storageCategory = StorageCategory.CONDIMENT),
    PineNuts("PineNuts", "Pine", individualPriceFor10 = 16, isMeatOrDairyCategory = false, storageCategory = StorageCategory.NON_PERISHABLE),
    Dough("Dough", "Dough", individualPriceFor10 = 14, isMeatOrDairyCategory = false, storageCategory = StorageCategory.PERISHABLE_COLD),
    TomatoSauce("TomatoSauce", "Sauce", individualPriceFor10 = 14, isMeatOrDairyCategory = false, storageCategory = StorageCategory.CONDIMENT),
    TacoShell("TacoShell", "Shell", individualPriceFor10 = 14, isMeatOrDairyCategory = false, storageCategory = StorageCategory.NON_PERISHABLE),
    Potato("Potato", "Pot", individualPriceFor10 = 12, isMeatOrDairyCategory = false, storageCategory = StorageCategory.NON_PERISHABLE),
    // Milestone 17.8 New Raw Ingredients (22 Added)
    Chicken("Chicken", "Chk", individualPriceFor10 = 18, isMeatOrDairyCategory = true, storageCategory = StorageCategory.PERISHABLE_COLD),
    Pork("Pork", "Pork", individualPriceFor10 = 19, isMeatOrDairyCategory = true, storageCategory = StorageCategory.PERISHABLE_COLD),
    Fish("Fish", "Fish", individualPriceFor10 = 20, isMeatOrDairyCategory = true, storageCategory = StorageCategory.PERISHABLE_COLD),
    Shrimp("Shrimp", "Shrmp", individualPriceFor10 = 22, isMeatOrDairyCategory = true, storageCategory = StorageCategory.PERISHABLE_COLD),
    Lobster("Lobster", "Lbst", individualPriceFor10 = 32, isMeatOrDairyCategory = true, storageCategory = StorageCategory.PERISHABLE_COLD),
    Flour("Flour", "Flr", individualPriceFor10 = 10, isMeatOrDairyCategory = false, storageCategory = StorageCategory.NON_PERISHABLE),
    Sugar("Sugar", "Sug", individualPriceFor10 = 10, isMeatOrDairyCategory = false, storageCategory = StorageCategory.NON_PERISHABLE),
    Eggs("Eggs", "Eggs", individualPriceFor10 = 14, isMeatOrDairyCategory = true, storageCategory = StorageCategory.PERISHABLE_COLD),
    Milk("Milk", "Milk", individualPriceFor10 = 14, isMeatOrDairyCategory = true, storageCategory = StorageCategory.PERISHABLE_COLD),
    Rice("Rice", "Rice", individualPriceFor10 = 12, isMeatOrDairyCategory = false, storageCategory = StorageCategory.NON_PERISHABLE),
    Tortillas("Tortillas", "Tort", individualPriceFor10 = 12, isMeatOrDairyCategory = false, storageCategory = StorageCategory.NON_PERISHABLE),
    Spices("Spices", "Spc", individualPriceFor10 = 14, isMeatOrDairyCategory = false, storageCategory = StorageCategory.CONDIMENT),
    Chocolate("Chocolate", "Choc", individualPriceFor10 = 16, isMeatOrDairyCategory = false, storageCategory = StorageCategory.NON_PERISHABLE),
    Strawberries("Strawberries", "Strw", individualPriceFor10 = 15, isMeatOrDairyCategory = false, storageCategory = StorageCategory.PERISHABLE_COLD),
    Garlic("Garlic", "Grlc", individualPriceFor10 = 12, isMeatOrDairyCategory = false, storageCategory = StorageCategory.CONDIMENT),
    Butter("Butter", "Btr", individualPriceFor10 = 15, isMeatOrDairyCategory = true, storageCategory = StorageCategory.PERISHABLE_COLD),
    Mushrooms("Mushrooms", "Mush", individualPriceFor10 = 16, isMeatOrDairyCategory = false, storageCategory = StorageCategory.PERISHABLE_COLD),
    Lamb("Lamb", "Lamb", individualPriceFor10 = 28, isMeatOrDairyCategory = true, storageCategory = StorageCategory.PERISHABLE_COLD),
    Duck("Duck", "Duck", individualPriceFor10 = 26, isMeatOrDairyCategory = true, storageCategory = StorageCategory.PERISHABLE_COLD),
    Crab("Crab", "Crab", individualPriceFor10 = 28, isMeatOrDairyCategory = true, storageCategory = StorageCategory.PERISHABLE_COLD),
    Oysters("Oysters", "Oyst", individualPriceFor10 = 26, isMeatOrDairyCategory = true, storageCategory = StorageCategory.PERISHABLE_COLD),
    Caviar("Caviar", "Cav", individualPriceFor10 = 35, isMeatOrDairyCategory = true, storageCategory = StorageCategory.PERISHABLE_COLD),
    // Milestone 18.5 Additional Raw Ingredients for the 92-Recipe Pool
    Truffles("Truffles", "Truf", individualPriceFor10 = 32, isMeatOrDairyCategory = false, storageCategory = StorageCategory.PERISHABLE_COLD),
    Avocado("Avocado", "Avoc", individualPriceFor10 = 16, isMeatOrDairyCategory = false, storageCategory = StorageCategory.PERISHABLE_COLD),
    Wine("Wine", "Wine", individualPriceFor10 = 30, isMeatOrDairyCategory = false, storageCategory = StorageCategory.NON_PERISHABLE),
    EspressoBeans("Espresso Beans", "Espr", individualPriceFor10 = 18, isMeatOrDairyCategory = false, storageCategory = StorageCategory.NON_PERISHABLE);

    companion object {
        fun fromNameOrNull(raw: String): CulinaryIngredient? {
            val cleaned = raw.replace(" x2", "").trim()
            entries.firstOrNull {
                it.name.equals(cleaned, ignoreCase = true) ||
                    it.displayName.equals(cleaned, ignoreCase = true) ||
                    it.shortCode.equals(cleaned, ignoreCase = true)
            }?.let { return it }

            val lower = cleaned.lowercase()
            return when {
                "truffle" in lower -> Truffles
                "avocado" in lower -> Avocado
                "wine" in lower || "champagne" in lower -> Wine
                "espresso" in lower -> EspressoBeans
                "lobster" in lower -> Lobster
                "shrimp" in lower || "scallop" in lower -> Shrimp
                "caviar" in lower -> Caviar
                "oyster" in lower || "clam" in lower -> Oysters
                "crab" in lower -> Crab
                "duck" in lower || "foie gras" in lower -> Duck
                "lamb" in lower -> Lamb
                "chicken" in lower -> Chicken
                "pork" in lower || "bacon" in lower || "ham" in lower || "pepperoni" in lower || "sausage" in lower || "bratwurst" in lower -> Pork
                "fish" in lower || "salmon" in lower || "cod" in lower -> Fish
                "beef" in lower || "ribeye" in lower || "filet" in lower || "wagyu" in lower || "meat" in lower || "broth" in lower -> Meat
                "tortilla" in lower -> Tortillas
                "taco shell" in lower || "tacoshell" in lower -> TacoShell
                "flour" in lower -> Flour
                "sugar" in lower || "syrup" in lower -> Sugar
                "egg" in lower -> Eggs
                "milk" in lower || "cream" in lower && "cheese" !in lower -> Milk
                "butter" in lower -> Butter
                "cheese" in lower || "mozzarella" in lower || "parmesan" in lower || "gruyere" in lower || "ricotta" in lower -> Cheese
                "rice" in lower -> Rice
                "pasta" in lower -> Pasta
                "coffee" in lower -> CoffeeBeans
                "chocolate" in lower || "cocoa" in lower -> Chocolate
                "strawberr" in lower || "berry" in lower || "cherry" in lower || "fruit" in lower || "apple" in lower || "lemon" in lower -> Strawberries
                "garlic" in lower || "escargot" in lower -> Garlic
                "mushroom" in lower -> Mushrooms
                "spice" in lower || "cinnamon" in lower || "pepper" in lower || "salt" in lower || "chili" in lower || "tea" in lower -> Spices
                "basil" in lower || "rosemary" in lower || "herb" in lower -> Basil
                "dough" in lower -> Dough
                "tomato sauce" in lower || "tomatosauce" in lower || "marinara" in lower || "bbq" in lower -> TomatoSauce
                "tomato" in lower -> Tomato
                "potato" in lower || "fries" in lower -> Potato
                "bun" in lower || "bread" in lower || "roll" in lower || "crouton" in lower || "toast" in lower || "bagel" in lower -> Buns
                "lettuce" in lower || "romaine" in lower || "salad" in lower || "onion" in lower || "cucumber" in lower || "celery" in lower || "asparagus" in lower || "carrot" in lower || "corn" in lower -> Lettuce
                "pine" in lower -> PineNuts
                else -> null
            }
        }
    }
}

typealias Ingredient = CulinaryIngredient

/**
 * Milestone 14, 17.8 & 18.5 Granular Supply Catalog:
 * Provides both **Individual** ingredient crates and **Bulk Package** assortments for all raw ingredients,
 * with dynamic filtering (`filterByCategoryAndIngredients`) so ONLY ingredients required by the active
 * restaurant's available/unlocked recipes are displayed in the Supply/Order Delivery UI.
 */
object SupplyCatalog {
    val individualOffers: List<SupplyOfferItem> = listOf(
        // === MEATS, SEAFOOD & DAIRY ===
        SupplyOfferItem(
            offerId = "ind_meat_10",
            title = "10x Meat",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.MEATS,
            price = 20,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Meat to 10),
            primarySupplyType = SupplyIngredientType.MEAT,
            badgeColorHex = 0xFFFF6B4A
        ),
        SupplyOfferItem(
            offerId = "ind_chicken_10",
            title = "10x Chicken",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.MEATS,
            price = 18,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Chicken to 10),
            primarySupplyType = SupplyIngredientType.MEAT,
            badgeColorHex = 0xFFFF8A65
        ),
        SupplyOfferItem(
            offerId = "ind_pork_10",
            title = "10x Pork",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.MEATS,
            price = 19,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Pork to 10),
            primarySupplyType = SupplyIngredientType.MEAT,
            badgeColorHex = 0xFFFF7043
        ),
        SupplyOfferItem(
            offerId = "ind_fish_10",
            title = "10x Fish",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.MEATS,
            price = 20,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Fish to 10),
            primarySupplyType = SupplyIngredientType.MEAT,
            badgeColorHex = 0xFF56CCF2
        ),
        SupplyOfferItem(
            offerId = "ind_shrimp_10",
            title = "10x Shrimp",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.MEATS,
            price = 22,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Shrimp to 10),
            primarySupplyType = SupplyIngredientType.MEAT,
            badgeColorHex = 0xFFFF80AB
        ),
        SupplyOfferItem(
            offerId = "ind_lobster_10",
            title = "10x Lobster",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.MEATS,
            price = 32,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Lobster to 10),
            primarySupplyType = SupplyIngredientType.MEAT,
            badgeColorHex = 0xFFEB5757
        ),
        SupplyOfferItem(
            offerId = "ind_lamb_10",
            title = "10x Lamb",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.MEATS,
            price = 28,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Lamb to 10),
            primarySupplyType = SupplyIngredientType.MEAT,
            badgeColorHex = 0xFFE57373
        ),
        SupplyOfferItem(
            offerId = "ind_duck_10",
            title = "10x Duck",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.MEATS,
            price = 26,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Duck to 10),
            primarySupplyType = SupplyIngredientType.MEAT,
            badgeColorHex = 0xFFD9A05B
        ),
        SupplyOfferItem(
            offerId = "ind_crab_10",
            title = "10x Crab",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.MEATS,
            price = 28,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Crab to 10),
            primarySupplyType = SupplyIngredientType.MEAT,
            badgeColorHex = 0xFFFF5252
        ),
        SupplyOfferItem(
            offerId = "ind_oysters_10",
            title = "10x Oysters",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.MEATS,
            price = 26,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Oysters to 10),
            primarySupplyType = SupplyIngredientType.MEAT,
            badgeColorHex = 0xFF80DEEA
        ),
        SupplyOfferItem(
            offerId = "ind_caviar_10",
            title = "10x Caviar",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.MEATS,
            price = 35,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Caviar to 10),
            primarySupplyType = SupplyIngredientType.MEAT,
            badgeColorHex = 0xFFBB6BD9
        ),
        SupplyOfferItem(
            offerId = "ind_cheese_10",
            title = "10x Cheese",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.MEATS,
            price = 18,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Cheese to 10),
            primarySupplyType = SupplyIngredientType.MEAT,
            badgeColorHex = 0xFFF4C44E
        ),
        SupplyOfferItem(
            offerId = "ind_eggs_10",
            title = "10x Eggs",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.MEATS,
            price = 14,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Eggs to 10),
            primarySupplyType = SupplyIngredientType.MEAT,
            badgeColorHex = 0xFFFFE082
        ),
        SupplyOfferItem(
            offerId = "ind_milk_10",
            title = "10x Milk",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.MEATS,
            price = 14,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Milk to 10),
            primarySupplyType = SupplyIngredientType.MEAT,
            badgeColorHex = 0xFF90CAF9
        ),
        SupplyOfferItem(
            offerId = "ind_butter_10",
            title = "10x Butter",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.MEATS,
            price = 15,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Butter to 10),
            primarySupplyType = SupplyIngredientType.MEAT,
            badgeColorHex = 0xFFFFD54F
        ),
        // === PRODUCE ===
        SupplyOfferItem(
            offerId = "ind_tomato_10",
            title = "10x Tomato",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.PRODUCE,
            price = 15,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Tomato to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFFF6B4A
        ),
        SupplyOfferItem(
            offerId = "ind_lettuce_10",
            title = "10x Lettuce",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.PRODUCE,
            price = 12,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Lettuce to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFF4CE0B3
        ),
        SupplyOfferItem(
            offerId = "ind_avocado_10",
            title = "10x Avocado",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.PRODUCE,
            price = 16,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Avocado to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFF6FCF97
        ),
        SupplyOfferItem(
            offerId = "ind_truffles_10",
            title = "10x Truffles",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.PRODUCE,
            price = 32,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Truffles to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFD9A05B
        ),
        SupplyOfferItem(
            offerId = "ind_potato_10",
            title = "10x Potato",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.PRODUCE,
            price = 12,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Potato to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFD9A05B
        ),
        SupplyOfferItem(
            offerId = "ind_strawberries_10",
            title = "10x Strawberries",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.PRODUCE,
            price = 15,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Strawberries to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFFF5252
        ),
        SupplyOfferItem(
            offerId = "ind_garlic_10",
            title = "10x Garlic",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.PRODUCE,
            price = 12,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Garlic to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFE6EE9C
        ),
        SupplyOfferItem(
            offerId = "ind_mushrooms_10",
            title = "10x Mushrooms",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.PRODUCE,
            price = 16,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Mushrooms to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFBCAAA4
        ),
        SupplyOfferItem(
            offerId = "ind_basil_10",
            title = "10x Basil",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.PRODUCE,
            price = 12,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Basil to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFF6FCF97
        ),
        SupplyOfferItem(
            offerId = "ind_pine_nuts_10",
            title = "10x PineNuts",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.PRODUCE,
            price = 16,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.PineNuts to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFF56CCF2
        ),
        // === DRY GOODS ===
        SupplyOfferItem(
            offerId = "ind_flour_10",
            title = "10x Flour",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.DRY_GOODS,
            price = 10,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Flour to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFFFF59D
        ),
        SupplyOfferItem(
            offerId = "ind_sugar_10",
            title = "10x Sugar",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.DRY_GOODS,
            price = 10,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Sugar to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFF8BBD0
        ),
        SupplyOfferItem(
            offerId = "ind_rice_10",
            title = "10x Rice",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.DRY_GOODS,
            price = 12,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Rice to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFCFD8DC
        ),
        SupplyOfferItem(
            offerId = "ind_tortillas_10",
            title = "10x Tortillas",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.DRY_GOODS,
            price = 12,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Tortillas to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFFFCC80
        ),
        SupplyOfferItem(
            offerId = "ind_spices_10",
            title = "10x Spices",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.DRY_GOODS,
            price = 14,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Spices to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFFF8A65
        ),
        SupplyOfferItem(
            offerId = "ind_chocolate_10",
            title = "10x Chocolate",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.DRY_GOODS,
            price = 16,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Chocolate to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFA1887F
        ),
        SupplyOfferItem(
            offerId = "ind_dough_10",
            title = "10x Dough",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.DRY_GOODS,
            price = 14,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Dough to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFD9A05B
        ),
        SupplyOfferItem(
            offerId = "ind_tomato_sauce_10",
            title = "10x TomatoSauce",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.DRY_GOODS,
            price = 14,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.TomatoSauce to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFEB5757
        ),
        SupplyOfferItem(
            offerId = "ind_taco_shell_10",
            title = "10x TacoShell",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.DRY_GOODS,
            price = 14,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.TacoShell to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFF2C94C
        ),
        SupplyOfferItem(
            offerId = "ind_buns_10",
            title = "10x Buns",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.DRY_GOODS,
            price = 12,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Buns to 10),
            primarySupplyType = SupplyIngredientType.MEAT,
            badgeColorHex = 0xFFD9A05B
        ),
        SupplyOfferItem(
            offerId = "ind_pasta_10",
            title = "10x Pasta",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.DRY_GOODS,
            price = 14,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Pasta to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFF4C44E
        ),
        SupplyOfferItem(
            offerId = "ind_coffee_beans_10",
            title = "10x Coffee Beans",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.DRY_GOODS,
            price = 16,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.CoffeeBeans to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFBB6BD9
        ),
        SupplyOfferItem(
            offerId = "ind_espresso_beans_10",
            title = "10x Espresso Beans",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.DRY_GOODS,
            price = 18,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.EspressoBeans to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFF9B51E0
        ),
        SupplyOfferItem(
            offerId = "ind_wine_10",
            title = "10x Wine",
            category = SupplyOfferCategory.INDIVIDUAL,
            department = SupplyDepartmentHeader.DRY_GOODS,
            price = 30,
            totalUnitsYielded = 10,
            crateCount = 1,
            ingredientYieldMap = mapOf(CulinaryIngredient.Wine to 10),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFE57373
        )
    )

    val bulkPackageOffers: List<SupplyOfferItem> = listOf(
        SupplyOfferItem(
            offerId = "bulk_butcher_fiesta_50",
            title = "50x Fast Food & Burger Bulk",
            category = SupplyOfferCategory.BULK_PACKAGE,
            department = SupplyDepartmentHeader.MEATS,
            price = 75,
            totalUnitsYielded = 50,
            crateCount = 2,
            ingredientYieldMap = mapOf(
                CulinaryIngredient.Meat to 10,
                CulinaryIngredient.Buns to 10,
                CulinaryIngredient.Lettuce to 10,
                CulinaryIngredient.Tomato to 10,
                CulinaryIngredient.Potato to 10
            ),
            primarySupplyType = SupplyIngredientType.MEAT,
            badgeColorHex = 0xFFFF6B4A
        ),
        SupplyOfferItem(
            offerId = "bulk_seafood_fine_dining_50",
            title = "50x Fine Dining & Risotto Bulk",
            category = SupplyOfferCategory.BULK_PACKAGE,
            department = SupplyDepartmentHeader.MEATS,
            price = 115,
            totalUnitsYielded = 50,
            crateCount = 2,
            ingredientYieldMap = mapOf(
                CulinaryIngredient.Meat to 10,
                CulinaryIngredient.Rice to 10,
                CulinaryIngredient.Mushrooms to 10,
                CulinaryIngredient.Butter to 10,
                CulinaryIngredient.Garlic to 10
            ),
            primarySupplyType = SupplyIngredientType.MEAT,
            badgeColorHex = 0xFF56CCF2
        ),
        SupplyOfferItem(
            offerId = "bulk_pizzeria_pantry_50",
            title = "50x Pizzeria & Oven Bulk",
            category = SupplyOfferCategory.BULK_PACKAGE,
            department = SupplyDepartmentHeader.DRY_GOODS,
            price = 68,
            totalUnitsYielded = 50,
            crateCount = 2,
            ingredientYieldMap = mapOf(
                CulinaryIngredient.Dough to 10,
                CulinaryIngredient.TomatoSauce to 10,
                CulinaryIngredient.Cheese to 10,
                CulinaryIngredient.Garlic to 10,
                CulinaryIngredient.Butter to 10
            ),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFF4C44E
        ),
        SupplyOfferItem(
            offerId = "bulk_bakery_cafe_50",
            title = "50x Cafe & Patisserie Bulk",
            category = SupplyOfferCategory.BULK_PACKAGE,
            department = SupplyDepartmentHeader.DRY_GOODS,
            price = 64,
            totalUnitsYielded = 50,
            crateCount = 2,
            ingredientYieldMap = mapOf(
                CulinaryIngredient.EspressoBeans to 10,
                CulinaryIngredient.Flour to 10,
                CulinaryIngredient.Sugar to 10,
                CulinaryIngredient.Milk to 10,
                CulinaryIngredient.Butter to 10
            ),
            primarySupplyType = SupplyIngredientType.PRODUCE,
            badgeColorHex = 0xFFBB6BD9
        )
    )

    val allOffers: List<SupplyOfferItem> = bulkPackageOffers + individualOffers

    fun byId(offerId: String): SupplyOfferItem? = allOffers.firstOrNull { it.offerId == offerId }

    fun findById(offerId: String): SupplyOfferItem? = byId(offerId)

    fun byCategory(category: SupplyOfferCategory): List<SupplyOfferItem> =
        allOffers.filter { it.category == category }

    fun groupedByDepartment(category: SupplyOfferCategory): Map<SupplyDepartmentHeader, List<SupplyOfferItem>> =
        SupplyDepartmentHeader.entries.associateWith { dept ->
            allOffers.filter { it.category == category && it.department == dept }
        }.filterValues { it.isNotEmpty() }

    private val meatSeafoodSet = setOf(
        CulinaryIngredient.Meat,
        CulinaryIngredient.Chicken,
        CulinaryIngredient.Pork,
        CulinaryIngredient.Fish,
        CulinaryIngredient.Shrimp,
        CulinaryIngredient.Lobster,
        CulinaryIngredient.Lamb,
        CulinaryIngredient.Duck,
        CulinaryIngredient.Crab,
        CulinaryIngredient.Oysters,
        CulinaryIngredient.Caviar
    )

    private val dairyEggSet = setOf(
        CulinaryIngredient.Cheese,
        CulinaryIngredient.Eggs,
        CulinaryIngredient.Milk,
        CulinaryIngredient.Butter
    )

    fun filterByCategory(filter: SupplyFilterCategory): List<SupplyOfferItem> = when (filter) {
        SupplyFilterCategory.ALL -> allOffers
        SupplyFilterCategory.MEAT -> individualOffers.filter { offer ->
            offer.ingredientYieldMap.keys.any { it in meatSeafoodSet }
        }
        SupplyFilterCategory.PRODUCE -> individualOffers.filter {
            it.department == SupplyDepartmentHeader.PRODUCE
        }
        SupplyFilterCategory.DAIRY -> individualOffers.filter { offer ->
            offer.ingredientYieldMap.keys.any { it in dairyEggSet }
        }
        SupplyFilterCategory.DRY_GOODS -> individualOffers.filter {
            it.department == SupplyDepartmentHeader.DRY_GOODS
        }
        SupplyFilterCategory.BULK -> bulkPackageOffers
    }

    /**
     * Milestone 18.5 Section 3 — Dynamic Ingredient Supply Filtering:
     * Filters purchasable delivery offers so ONLY ingredients present in the active restaurant's
     * dynamic `Set<CulinaryIngredient>` ([allowedIngredients]) are rendered in the Supply UI.
     */
    fun filterByCategoryAndIngredients(
        filter: SupplyFilterCategory,
        allowedIngredients: Set<CulinaryIngredient>
    ): List<SupplyOfferItem> {
        val base = filterByCategory(filter)
        if (allowedIngredients.isEmpty()) return base
        return base.filter { offer ->
            offer.ingredientYieldMap.keys.isNotEmpty() &&
                offer.ingredientYieldMap.keys.all { it in allowedIngredients }
        }
    }
}

/**
 * Milestone 11, 14 & 17.8 Multi-Stage Recipe Stage Specification:
 * Links a [taskType] (`FETCH`, `PREP`, `BREW`, `COOK`) to the exact specific tool/appliance tag
 * [requiredToolTag] (`STORAGE`, `PREP_CHOP`, `PREP_GRATE`, `PREP_CRUSH`, `BREW`, `COOK`)
 * and [durationTicks] required at that tool/station.
 */
@Immutable
data class RecipeStage(
    val taskType: TaskType,
    val requiredToolTag: StationRole,
    val durationTicks: Int,
    val stageDescription: String = ""
) {
    val requiredRole: StationRole
        get() = requiredToolTag

    val baseDurationSec: Float
        get() = (durationTicks * 0.016f).coerceIn(0.65f, 20.0f)

    val durationSeconds: Float
        get() = baseDurationSec
}

/**
 * Milestone 16.1 Section 1 — Flexible Appliance Mapping:
 * Restricted strictly to the 17 allowed appliance types in the asset catalog.
 */
@Immutable
enum class ApplianceType(
    val id: String,
    val displayName: String,
    val assetPrefixes: List<String>,
    val stationRole: StationRole
) {
    COOKER("cooker", "Cooker", listOf("cooker"), StationRole.COOK),
    COFFEE_MACHINE("coffee machine", "Coffee Machine", listOf("coffeemachine"), StationRole.BREW),
    BOARD("board", "Board", listOf("board"), StationRole.PREP_CHOP),
    SANDWICH_GRILL("sandwich grill", "Sandwich Grill", listOf("sandwichgrill", "minigrill"), StationRole.COOK),
    RICE_COOKER("rice cooker", "Rice Cooker", listOf("ricecooker"), StationRole.COOK),
    GRATER("grater", "Grater", listOf("grater"), StationRole.PREP_GRATE),
    BREAD_BIN("bread bin", "Bread Bin", listOf("breadbin"), StationRole.PREP),
    PESTLEMORTAR("pestlemortar", "Pestle & Mortar", listOf("pestlemortar"), StationRole.PREP_CRUSH),
    MINI_GRILL("mini grill", "Mini Grill", listOf("minigrill"), StationRole.COOK),
    MICROWAVE("microwave", "Microwave", listOf("microwave"), StationRole.COOK),
    ELECTRIC_KETTLE("electric kettle", "Electric Kettle", listOf("electrickettle"), StationRole.BREW),
    STEAM_KETTLE("steam kettle", "Steam Kettle", listOf("steamkettle"), StationRole.COOK),
    TOASTER("toaster", "Toaster", listOf("toaster"), StationRole.PREP),
    SPICE_RACK("spice rack", "Spice Rack", listOf("spicerack"), StationRole.STORAGE),
    MIXER("mixer", "Mixer", listOf("mixer"), StationRole.PREP),
    PROCESSOR("processor", "Processor", listOf("processor"), StationRole.PREP_CHOP),
    BLENDER("blender", "Blender", listOf("blender"), StationRole.BREW),
    // Milestone 18.3 Archetype-Specific Equipment & Station Mapping
    ESPRESSO_MACHINE("espresso machine", "Espresso Machine", listOf("espressomachine", "espresso_machine", "coffeemachine"), StationRole.PREP),
    PASTRY_DISPLAY("pastry display", "Pastry Display", listOf("pastrydisplay", "pastry_display", "breadbin", "mixer", "toaster"), StationRole.PREP),
    PIZZA_OVEN("pizza oven", "Pizza Oven", listOf("pizzaoven", "pizza_oven", "cooker"), StationRole.COOK),
    DOUGH_PREP_COUNTER("dough prep counter", "Dough Prep Counter", listOf("doughprepcounter", "dough_prep_counter", "board", "counter"), StationRole.PREP_CHOP),
    SAUTE_STATION("saute station", "Saute Station", listOf("sautestation", "saute_station", "cooker", "minigrill"), StationRole.COOK),
    PLATING_TABLE("plating table", "Plating Table", listOf("platingtable", "plating_table", "counter", "board"), StationRole.PREP),
    DEEP_FRYER("deep fryer", "Deep Fryer", listOf("deepfryer", "deep_fryer", "cooker"), StationRole.COOK),
    FLAT_GRILL("flat grill", "Flat Grill", listOf("flatgrill", "flat_grill", "minigrill", "sandwichgrill", "cooker"), StationRole.COOK),
    PREP_COUNTER("prep counter", "Counter", listOf("prepcounter", "prep_counter", "counter", "board"), StationRole.PREP_CHOP);

    fun matchesAssetKey(assetKey: String?): Boolean {
        val norm = assetKey?.trim()?.lowercase() ?: return false
        return assetPrefixes.any { norm.startsWith(it) }
    }
}

@Immutable
enum class RecipeCategory(val displayName: String) {
    FAST_FOOD_DINER("Fast Food & Diner"),
    ITALIAN_PIZZA("Italian & Pizza"),
    CAFE_BAKERY("Cafe & Bakery"),
    FINE_DINING_SEAFOOD("Fine Dining & Seafood"),
    STREET_FOOD_BUFFET("Street Food & Buffet Trays"),
    BURGERS_SANDWICHES("Burgers & Sandwiches"),
    SIDES_APPETIZERS("Sides & Appetizers"),
    SALADS("Salads"),
    STEAKHOUSE_MAINS("Steakhouse & Mains"),
    SOUPS("Soups"),
    BREAKFAST("Breakfast"),
    DESSERTS("Desserts"),
    BEVERAGES("Beverages")
}

@Immutable
data class Recipe(
    val id: String = "classic_burger",
    val name: String = "Classic Burger",
    val category: RecipeCategory = RecipeCategory.BURGERS_SANDWICHES,
    val allowedArchetype: RestaurantArchetype = RestaurantArchetype.FAST_FOOD,
    val isUnlocked: Boolean = false,
    val unlockCost: Int = 250,
    val ingredients: List<String> = listOf("Ground Beef", "Buns", "Lettuce", "Tomato"),
    val prepStationRequired: ApplianceType? = ApplianceType.PREP_COUNTER,
    val cookStationsAllowed: Map<ApplianceType, Float> = mapOf(
        ApplianceType.FLAT_GRILL to 1.0f,
        ApplianceType.COOKER to 1.0f,
        ApplianceType.MINI_GRILL to 0.6f
    ),
    val plateStationRequired: ApplianceType = ApplianceType.PREP_COUNTER,
    val requiredIngredients: Map<CulinaryIngredient, Int> = mapOf(
        CulinaryIngredient.Meat to 1,
        CulinaryIngredient.Buns to 1,
        CulinaryIngredient.Lettuce to 1,
        CulinaryIngredient.Tomato to 1
    ),
    val prepTime: Float = 2.0f,
    val cookTime: Float = 5.0f,
    val plateTime: Float = 1.0f,
    val stages: List<RecipeStage> = listOf(
        RecipeStage(
            taskType = TaskType.FETCH,
            requiredToolTag = StationRole.STORAGE,
            durationTicks = 55,
            stageDescription = "FETCH Ingredients"
        ),
        RecipeStage(
            taskType = TaskType.PREP,
            requiredToolTag = StationRole.PREP_CHOP,
            durationTicks = 125,
            stageDescription = "PREP at Counter"
        ),
        RecipeStage(
            taskType = TaskType.COOK,
            requiredToolTag = StationRole.COOK,
            durationTicks = 312,
            stageDescription = "COOK at Flat Grill"
        ),
        RecipeStage(
            taskType = TaskType.PLATE,
            requiredToolTag = StationRole.PREP,
            durationTicks = 62,
            stageDescription = "PLATE at Counter"
        )
    ),
    val trendMultiplier: Float = 1.0f,
    val trendHistory: List<Float> = List(30) { 1.0f },
    val dishRevenue: Int = 32
) {
    val sellPrice: Int
        get() = dishRevenue

    val meatCost: Int
        get() = (requiredIngredients[CulinaryIngredient.Meat] ?: 0) +
            (requiredIngredients[CulinaryIngredient.Chicken] ?: 0) +
            (requiredIngredients[CulinaryIngredient.Pork] ?: 0) +
            (requiredIngredients[CulinaryIngredient.Fish] ?: 0) +
            (requiredIngredients[CulinaryIngredient.Shrimp] ?: 0) +
            (requiredIngredients[CulinaryIngredient.Lobster] ?: 0) +
            (requiredIngredients[CulinaryIngredient.Lamb] ?: 0) +
            (requiredIngredients[CulinaryIngredient.Duck] ?: 0) +
            (requiredIngredients[CulinaryIngredient.Crab] ?: 0) +
            (requiredIngredients[CulinaryIngredient.Oysters] ?: 0) +
            (requiredIngredients[CulinaryIngredient.Caviar] ?: 0)

    val produceCost: Int
        get() = (requiredIngredients[CulinaryIngredient.Lettuce] ?: 0) +
            (requiredIngredients[CulinaryIngredient.Tomato] ?: 0) +
            (requiredIngredients[CulinaryIngredient.Basil] ?: 0) +
            (requiredIngredients[CulinaryIngredient.PineNuts] ?: 0) +
            (requiredIngredients[CulinaryIngredient.Potato] ?: 0) +
            (requiredIngredients[CulinaryIngredient.Strawberries] ?: 0) +
            (requiredIngredients[CulinaryIngredient.Garlic] ?: 0) +
            (requiredIngredients[CulinaryIngredient.Mushrooms] ?: 0) +
            (requiredIngredients[CulinaryIngredient.Truffles] ?: 0) +
            (requiredIngredients[CulinaryIngredient.Avocado] ?: 0)

    fun stageForTaskType(type: TaskType): RecipeStage? =
        stages.firstOrNull { it.taskType == type }

    val ingredientsSummary: String
        get() = ingredients.joinToString(", ")

    val ingredientsSummaryLabel: String
        get() = ingredientsSummary

    val applianceFlowSummary: String
        get() {
            val prepText = prepStationRequired?.displayName
            val cookText = if (cookStationsAllowed.isEmpty()) {
                null
            } else {
                cookStationsAllowed.entries
                    .sortedBy { it.value }
                    .joinToString(" OR ") { (app, mult) ->
                        if (mult < 1.0f) "${app.displayName} (${(mult * 100).roundToInt()}% time)"
                        else app.displayName
                    }
            }
            val plateText = "${plateStationRequired.displayName} (${"%.1f".format(plateTime)}s)"
            return when {
                prepText != null && cookText != null ->
                    "Prep($prepText, ${"%.1f".format(prepTime)}s) -> Cook($cookText, ${"%.1f".format(cookTime)}s) -> Plate($plateText)"
                prepText != null ->
                    "Prep($prepText, ${"%.1f".format(prepTime)}s) -> Plate($plateText)"
                cookText != null ->
                    "Cook($cookText, ${"%.1f".format(cookTime)}s) -> Plate($plateText)"
                else ->
                    "Plate($plateText)"
            }
        }

    val dishPrice: Int
        get() = dishRevenue

    val basePrice: Int
        get() = dishRevenue

    val minAllowedPrice: Int
        get() = (basePrice * 0.50f).roundToInt().coerceAtLeast(1)

    val maxAllowedPrice: Int
        get() = (basePrice * 3.00f).roundToInt()

    companion object {
        private fun buildStages(
            ingredients: List<String>,
            prepStation: ApplianceType?,
            cookStations: Map<ApplianceType, Float>,
            plateStation: ApplianceType,
            prepTimeSec: Float,
            cookTimeSec: Float,
            plateTimeSec: Float
        ): List<RecipeStage> {
            val list = mutableListOf<RecipeStage>()
            list += RecipeStage(
                taskType = TaskType.FETCH,
                requiredToolTag = StationRole.STORAGE,
                durationTicks = 50,
                stageDescription = "FETCH(${ingredients.joinToString(", ")})"
            )
            if (prepStation != null) {
                val prepTicks = (prepTimeSec / 0.016f).roundToInt().coerceAtLeast(45)
                list += RecipeStage(
                    taskType = TaskType.PREP,
                    requiredToolTag = prepStation.stationRole,
                    durationTicks = prepTicks,
                    stageDescription = "PREP(${prepStation.displayName}, ${"%.0f".format(prepTimeSec)}s)"
                )
            }
            if (cookStations.isNotEmpty() && cookTimeSec > 0f) {
                val primaryAppliance = cookStations.entries.minByOrNull { it.value }?.key ?: ApplianceType.COOKER
                val isBeverageBrew = primaryAppliance == ApplianceType.COFFEE_MACHINE ||
                    primaryAppliance == ApplianceType.ELECTRIC_KETTLE ||
                    primaryAppliance == ApplianceType.BLENDER
                val cookLabel = cookStations.keys.joinToString(" OR ") { it.displayName }
                val cookTicks = (cookTimeSec / 0.016f).roundToInt().coerceAtLeast(55)
                list += RecipeStage(
                    taskType = if (isBeverageBrew && prepStation == null) TaskType.BREW else TaskType.COOK,
                    requiredToolTag = if (isBeverageBrew && prepStation == null) StationRole.BREW else StationRole.COOK,
                    durationTicks = cookTicks,
                    stageDescription = "${if (isBeverageBrew && prepStation == null) "BREW" else "COOK"}($cookLabel, ${"%.0f".format(cookTimeSec)}s)"
                )
            }
            val plateTicks = (plateTimeSec / 0.016f).roundToInt().coerceAtLeast(30)
            list += RecipeStage(
                taskType = TaskType.PLATE,
                requiredToolTag = plateStation.stationRole,
                durationTicks = plateTicks,
                stageDescription = "PLATE(${plateStation.displayName}, ${"%.0f".format(plateTimeSec)}s)"
            )
            return list
        }

        private fun inferLegacyIngredients(ingredients: List<String>): Map<CulinaryIngredient, Int> {
            val map = LinkedHashMap<CulinaryIngredient, Int>()
            for (raw in ingredients) {
                val qty = if ("x2" in raw.lowercase()) 2 else 1
                val resolved = CulinaryIngredient.fromNameOrNull(raw) ?: CulinaryIngredient.PineNuts
                map[resolved] = (map[resolved] ?: 0) + qty
            }
            if (map.isEmpty()) map[CulinaryIngredient.Lettuce] = 1
            return map
        }

        private fun createCatalogRecipe(
            id: String,
            name: String,
            category: RecipeCategory,
            isUnlocked: Boolean,
            unlockCost: Int,
            dishRevenue: Int,
            ingredients: List<String>,
            prepStationRequired: ApplianceType?,
            cookStationsAllowed: Map<ApplianceType, Float>,
            prepTimeSec: Float = (dishRevenue * 0.11f).coerceIn(1.5f, 11.0f),
            cookTimeSec: Float = if (cookStationsAllowed.isEmpty()) 0f else (dishRevenue * 0.16f).coerceIn(2.0f, 16.0f),
            plateStationRequired: ApplianceType = ApplianceType.PREP_COUNTER,
            plateTimeSec: Float = 1.0f,
            allowedArchetype: RestaurantArchetype = RestaurantArchetype.FAST_FOOD
        ): Recipe = Recipe(
            id = id,
            name = name,
            category = category,
            allowedArchetype = allowedArchetype,
            isUnlocked = isUnlocked,
            unlockCost = unlockCost,
            ingredients = ingredients,
            prepStationRequired = prepStationRequired,
            cookStationsAllowed = cookStationsAllowed,
            plateStationRequired = plateStationRequired,
            requiredIngredients = inferLegacyIngredients(ingredients),
            prepTime = prepTimeSec,
            cookTime = cookTimeSec,
            plateTime = plateTimeSec,
            stages = buildStages(
                ingredients = ingredients,
                prepStation = prepStationRequired,
                cookStations = cookStationsAllowed,
                plateStation = plateStationRequired,
                prepTimeSec = prepTimeSec,
                cookTimeSec = cookTimeSec,
                plateTimeSec = plateTimeSec
            ),
            dishRevenue = dishRevenue
        )

        // ====================================================================
        // MILESTONE 18.5: THE 92-RECIPE EXACT MANUAL CATEGORIZATION
        // Every recipe belongs to strictly ONE allowedArchetype:
        // - FAST_FOOD (28)
        // - COFFEE_SHOP (20)
        // - PIZZERIA (20)
        // - FINE_DINING (24)
        // ====================================================================

        // --------------------------------------------------------------------
        // 1. FAST_FOOD (28 Recipes)
        // --------------------------------------------------------------------
        val ClassicBurger = createCatalogRecipe(
            id = "classic_burger",
            name = "Classic Burger",
            category = RecipeCategory.BURGERS_SANDWICHES,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = true,
            unlockCost = 0,
            dishRevenue = 28,
            ingredients = listOf("Meat", "Buns", "Lettuce", "Tomato"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.FLAT_GRILL to 1.0f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val Cheeseburger = createCatalogRecipe(
            id = "cheeseburger",
            name = "Cheeseburger",
            category = RecipeCategory.BURGERS_SANDWICHES,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 200,
            dishRevenue = 32,
            ingredients = listOf("Meat", "Buns", "Cheese"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.FLAT_GRILL to 1.0f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val DoubleCheeseburger = createCatalogRecipe(
            id = "double_cheeseburger",
            name = "Double Cheeseburger",
            category = RecipeCategory.FAST_FOOD_DINER,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 360,
            dishRevenue = 34,
            ingredients = listOf("Meat x2", "Cheese", "Buns", "Lettuce"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.FLAT_GRILL to 1.0f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val VeggieBurger = createCatalogRecipe(
            id = "veggie_burger",
            name = "Veggie Burger",
            category = RecipeCategory.FAST_FOOD_DINER,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 280,
            dishRevenue = 27,
            ingredients = listOf("Buns", "Mushrooms", "Lettuce", "Tomato"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.FLAT_GRILL to 1.0f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val ChickenNuggets = createCatalogRecipe(
            id = "chicken_nuggets",
            name = "Chicken Nuggets",
            category = RecipeCategory.FAST_FOOD_DINER,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 210,
            dishRevenue = 22,
            ingredients = listOf("Chicken", "Flour", "Eggs", "Spices"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.DEEP_FRYER to 1.0f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val FriedChickenBucket = createCatalogRecipe(
            id = "fried_chicken_bucket",
            name = "Fried Chicken Bucket",
            category = RecipeCategory.STREET_FOOD_BUFFET,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 490,
            dishRevenue = 42,
            ingredients = listOf("Chicken", "Flour", "Eggs", "Spices"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.DEEP_FRYER to 1.0f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val SpicyChickenSandwich = createCatalogRecipe(
            id = "spicy_chicken_sandwich",
            name = "Spicy Chicken Sandwich",
            category = RecipeCategory.FAST_FOOD_DINER,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 320,
            dishRevenue = 30,
            ingredients = listOf("Chicken", "Flour", "Buns", "Spices"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.DEEP_FRYER to 1.0f, ApplianceType.FLAT_GRILL to 1.1f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val FishSandwich = createCatalogRecipe(
            id = "fish_sandwich",
            name = "Fish Sandwich",
            category = RecipeCategory.FAST_FOOD_DINER,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 310,
            dishRevenue = 29,
            ingredients = listOf("Fish", "Flour", "Buns", "Lettuce"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.DEEP_FRYER to 1.0f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val HotDog = createCatalogRecipe(
            id = "hot_dog",
            name = "Hot Dog",
            category = RecipeCategory.FAST_FOOD_DINER,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 160,
            dishRevenue = 18,
            ingredients = listOf("Pork", "Buns", "TomatoSauce"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.FLAT_GRILL to 1.0f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val Bratwurst = createCatalogRecipe(
            id = "bratwurst",
            name = "Bratwurst",
            category = RecipeCategory.FAST_FOOD_DINER,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 240,
            dishRevenue = 24,
            ingredients = listOf("Pork", "Buns", "Spices", "Garlic"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.FLAT_GRILL to 1.0f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val StreetTacos = createCatalogRecipe(
            id = "street_tacos",
            name = "Street Tacos",
            category = RecipeCategory.STREET_FOOD_BUFFET,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 260,
            dishRevenue = 24,
            ingredients = listOf("Tortillas", "Pork", "Tomato", "Spices"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.FLAT_GRILL to 1.0f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val BeefBurrito = createCatalogRecipe(
            id = "beef_burrito",
            name = "Beef Burrito",
            category = RecipeCategory.STREET_FOOD_BUFFET,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 310,
            dishRevenue = 28,
            ingredients = listOf("Tortillas", "Meat", "Rice", "Cheese"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.FLAT_GRILL to 1.0f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val ChickenQuesadilla = createCatalogRecipe(
            id = "chicken_quesadilla",
            name = "Chicken Quesadilla",
            category = RecipeCategory.STREET_FOOD_BUFFET,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 290,
            dishRevenue = 27,
            ingredients = listOf("Tortillas", "Chicken", "Cheese", "Spices"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.FLAT_GRILL to 1.0f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val FrenchFries = createCatalogRecipe(
            id = "french_fries",
            name = "French Fries",
            category = RecipeCategory.SIDES_APPETIZERS,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = true,
            unlockCost = 0,
            dishRevenue = 16,
            ingredients = listOf("Potato", "Spices"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.DEEP_FRYER to 1.0f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val ChiliCheeseFries = createCatalogRecipe(
            id = "chili_cheese_fries",
            name = "Chili Cheese Fries",
            category = RecipeCategory.FAST_FOOD_DINER,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 270,
            dishRevenue = 26,
            ingredients = listOf("Potato", "Meat", "Cheese", "Spices"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.DEEP_FRYER to 1.0f, ApplianceType.FLAT_GRILL to 1.1f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val OnionRings = createCatalogRecipe(
            id = "onion_rings",
            name = "Onion Rings",
            category = RecipeCategory.FAST_FOOD_DINER,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 180,
            dishRevenue = 19,
            ingredients = listOf("Potato", "Flour", "Eggs", "Spices"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.DEEP_FRYER to 1.0f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val LoadedNachos = createCatalogRecipe(
            id = "loaded_nachos",
            name = "Loaded Nachos",
            category = RecipeCategory.STREET_FOOD_BUFFET,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 280,
            dishRevenue = 26,
            ingredients = listOf("Tortillas", "Meat", "Cheese", "Tomato"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.FLAT_GRILL to 1.0f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val Churros = createCatalogRecipe(
            id = "churros",
            name = "Churros",
            category = RecipeCategory.STREET_FOOD_BUFFET,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 210,
            dishRevenue = 19,
            ingredients = listOf("Flour", "Sugar", "Butter", "Chocolate"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.DEEP_FRYER to 1.0f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val Elote = createCatalogRecipe(
            id = "elote_street_corn",
            name = "Elote",
            category = RecipeCategory.STREET_FOOD_BUFFET,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 230,
            dishRevenue = 21,
            ingredients = listOf("Cheese", "Butter", "Spices", "Garlic"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.FLAT_GRILL to 1.0f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val ApplePie = createCatalogRecipe(
            id = "apple_pie",
            name = "Apple Pie",
            category = RecipeCategory.FAST_FOOD_DINER,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 210,
            dishRevenue = 20,
            ingredients = listOf("Flour", "Sugar", "Butter", "Strawberries"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.DEEP_FRYER to 1.0f),
            prepTimeSec = 2.0f,
            cookTimeSec = 5.0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val JelloCubes = createCatalogRecipe(
            id = "jello_cubes",
            name = "Jello Cubes",
            category = RecipeCategory.STREET_FOOD_BUFFET,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 190,
            dishRevenue = 18,
            ingredients = listOf("Sugar", "Strawberries", "Milk"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 2.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val PuddingParfait = createCatalogRecipe(
            id = "pudding_parfait",
            name = "Pudding Parfait",
            category = RecipeCategory.STREET_FOOD_BUFFET,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 250,
            dishRevenue = 23,
            ingredients = listOf("Milk", "Sugar", "Chocolate", "Strawberries"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 2.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val ChocolateShake = createCatalogRecipe(
            id = "chocolate_shake",
            name = "Chocolate Shake",
            category = RecipeCategory.FAST_FOOD_DINER,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 170,
            dishRevenue = 16,
            ingredients = listOf("Milk", "Chocolate", "Sugar"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 2.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val StrawberryShake = createCatalogRecipe(
            id = "strawberry_shake",
            name = "Strawberry Shake",
            category = RecipeCategory.FAST_FOOD_DINER,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 170,
            dishRevenue = 16,
            ingredients = listOf("Milk", "Strawberries", "Sugar"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 2.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val VanillaShake = createCatalogRecipe(
            id = "vanilla_shake",
            name = "Vanilla Shake",
            category = RecipeCategory.FAST_FOOD_DINER,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 165,
            dishRevenue = 15,
            ingredients = listOf("Milk", "Sugar", "Butter"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 2.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val Cola = createCatalogRecipe(
            id = "cola",
            name = "Cola",
            category = RecipeCategory.BEVERAGES,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 150,
            dishRevenue = 12,
            ingredients = listOf("Sugar", "Spices"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 1.5f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val DietCola = createCatalogRecipe(
            id = "diet_cola",
            name = "Diet Cola",
            category = RecipeCategory.BEVERAGES,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 150,
            dishRevenue = 12,
            ingredients = listOf("Spices", "Sugar"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 1.5f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val Lemonade = createCatalogRecipe(
            id = "lemonade",
            name = "Lemonade",
            category = RecipeCategory.BEVERAGES,
            allowedArchetype = RestaurantArchetype.FAST_FOOD,
            isUnlocked = false,
            unlockCost = 160,
            dishRevenue = 14,
            ingredients = listOf("Sugar", "Strawberries"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 1.5f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        // --------------------------------------------------------------------
        // 2. COFFEE_SHOP (20 Recipes)
        // --------------------------------------------------------------------
        val Espresso = createCatalogRecipe(
            id = "espresso",
            name = "Espresso",
            category = RecipeCategory.CAFE_BAKERY,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 140,
            dishRevenue = 12,
            ingredients = listOf("Espresso Beans", "Sugar"),
            prepStationRequired = ApplianceType.ESPRESSO_MACHINE,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val Cappuccino = createCatalogRecipe(
            id = "cappuccino",
            name = "Cappuccino",
            category = RecipeCategory.CAFE_BAKERY,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 170,
            dishRevenue = 15,
            ingredients = listOf("Espresso Beans", "Milk", "Sugar"),
            prepStationRequired = ApplianceType.ESPRESSO_MACHINE,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val Latte = createCatalogRecipe(
            id = "latte",
            name = "Latte",
            category = RecipeCategory.CAFE_BAKERY,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 180,
            dishRevenue = 16,
            ingredients = listOf("Espresso Beans", "Milk", "Butter"),
            prepStationRequired = ApplianceType.ESPRESSO_MACHINE,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val Macchiato = createCatalogRecipe(
            id = "macchiato",
            name = "Macchiato",
            category = RecipeCategory.CAFE_BAKERY,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 190,
            dishRevenue = 17,
            ingredients = listOf("Espresso Beans", "Milk", "Chocolate"),
            prepStationRequired = ApplianceType.ESPRESSO_MACHINE,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val IcedCoffee = createCatalogRecipe(
            id = "iced_coffee",
            name = "Iced Coffee",
            category = RecipeCategory.CAFE_BAKERY,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 160,
            dishRevenue = 14,
            ingredients = listOf("Coffee Beans", "Milk", "Sugar"),
            prepStationRequired = ApplianceType.ESPRESSO_MACHINE,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val BlackCoffee = createCatalogRecipe(
            id = "black_coffee",
            name = "Black Coffee",
            category = RecipeCategory.CAFE_BAKERY,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 130,
            dishRevenue = 11,
            ingredients = listOf("Coffee Beans", "Sugar"),
            prepStationRequired = ApplianceType.ESPRESSO_MACHINE,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val Tea = createCatalogRecipe(
            id = "tea",
            name = "Tea",
            category = RecipeCategory.CAFE_BAKERY,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 135,
            dishRevenue = 12,
            ingredients = listOf("Spices", "Sugar", "Milk"),
            prepStationRequired = ApplianceType.ESPRESSO_MACHINE,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val Croissant = createCatalogRecipe(
            id = "croissant",
            name = "Croissant",
            category = RecipeCategory.CAFE_BAKERY,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 200,
            dishRevenue = 18,
            ingredients = listOf("Flour", "Butter", "Eggs", "Milk"),
            prepStationRequired = ApplianceType.PASTRY_DISPLAY,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val BlueberryMuffin = createCatalogRecipe(
            id = "blueberry_muffin",
            name = "Blueberry Muffin",
            category = RecipeCategory.CAFE_BAKERY,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 190,
            dishRevenue = 17,
            ingredients = listOf("Flour", "Sugar", "Eggs", "Butter"),
            prepStationRequired = ApplianceType.PASTRY_DISPLAY,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val BagelAndCreamCheese = createCatalogRecipe(
            id = "bagel_and_cream_cheese",
            name = "Bagel & Cream Cheese",
            category = RecipeCategory.CAFE_BAKERY,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 180,
            dishRevenue = 16,
            ingredients = listOf("Buns", "Cheese", "Butter"),
            prepStationRequired = ApplianceType.PASTRY_DISPLAY,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val Biscotti = createCatalogRecipe(
            id = "biscotti",
            name = "Biscotti",
            category = RecipeCategory.CAFE_BAKERY,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 170,
            dishRevenue = 15,
            ingredients = listOf("Flour", "Sugar", "Eggs", "PineNuts"),
            prepStationRequired = ApplianceType.PASTRY_DISPLAY,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val FruitTart = createCatalogRecipe(
            id = "fruit_tart",
            name = "Fruit Tart",
            category = RecipeCategory.CAFE_BAKERY,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 250,
            dishRevenue = 22,
            ingredients = listOf("Flour", "Strawberries", "Sugar", "Butter"),
            prepStationRequired = ApplianceType.PASTRY_DISPLAY,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val FalafelWrap = createCatalogRecipe(
            id = "falafel_wrap",
            name = "Falafel Wrap",
            category = RecipeCategory.CAFE_BAKERY,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 270,
            dishRevenue = 25,
            ingredients = listOf("Tortillas", "Flour", "Lettuce", "Garlic"),
            prepStationRequired = ApplianceType.PASTRY_DISPLAY,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val Gyro = createCatalogRecipe(
            id = "gyro",
            name = "Gyro",
            category = RecipeCategory.CAFE_BAKERY,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 340,
            dishRevenue = 30,
            ingredients = listOf("Tortillas", "Lamb", "Tomato", "Lettuce"),
            prepStationRequired = ApplianceType.PASTRY_DISPLAY,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val SpringRolls = createCatalogRecipe(
            id = "spring_rolls",
            name = "Spring Rolls",
            category = RecipeCategory.CAFE_BAKERY,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 280,
            dishRevenue = 26,
            ingredients = listOf("Shrimp", "Flour", "Lettuce", "Garlic"),
            prepStationRequired = ApplianceType.PASTRY_DISPLAY,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val AvocadoToast = createCatalogRecipe(
            id = "avocado_toast",
            name = "Avocado Toast",
            category = RecipeCategory.BREAKFAST,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 200,
            dishRevenue = 22,
            ingredients = listOf("Avocado", "Buns", "Eggs", "Spices"),
            prepStationRequired = ApplianceType.PASTRY_DISPLAY,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val BreakfastSandwich = createCatalogRecipe(
            id = "breakfast_sandwich",
            name = "Breakfast Sandwich",
            category = RecipeCategory.BREAKFAST,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 220,
            dishRevenue = 23,
            ingredients = listOf("Buns", "Eggs", "Cheese", "Pork"),
            prepStationRequired = ApplianceType.PASTRY_DISPLAY,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val CinnamonRoll = createCatalogRecipe(
            id = "cinnamon_roll",
            name = "Cinnamon Roll",
            category = RecipeCategory.CAFE_BAKERY,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 210,
            dishRevenue = 19,
            ingredients = listOf("Flour", "Sugar", "Butter", "Spices"),
            prepStationRequired = ApplianceType.PASTRY_DISPLAY,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val Brownie = createCatalogRecipe(
            id = "brownie",
            name = "Brownie",
            category = RecipeCategory.DESSERTS,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 195,
            dishRevenue = 18,
            ingredients = listOf("Chocolate", "Flour", "Sugar", "Eggs"),
            prepStationRequired = ApplianceType.PASTRY_DISPLAY,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        val Macarons = createCatalogRecipe(
            id = "macarons",
            name = "Macarons",
            category = RecipeCategory.DESSERTS,
            allowedArchetype = RestaurantArchetype.COFFEE_SHOP,
            isUnlocked = false,
            unlockCost = 240,
            dishRevenue = 21,
            ingredients = listOf("Sugar", "Eggs", "Butter", "Strawberries"),
            prepStationRequired = ApplianceType.PASTRY_DISPLAY,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PREP_COUNTER,
            plateTimeSec = 1.0f
        )

        // --------------------------------------------------------------------
        // 3. PIZZERIA (20 Recipes)
        // --------------------------------------------------------------------
        val CheesePizza = createCatalogRecipe(
            id = "cheese_pizza",
            name = "Cheese Pizza",
            category = RecipeCategory.ITALIAN_PIZZA,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 330,
            dishRevenue = 32,
            ingredients = listOf("Dough", "TomatoSauce", "Cheese"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.PIZZA_OVEN to 1.0f),
            prepTimeSec = 4.0f,
            cookTimeSec = 8.0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        val PepperoniPizza = createCatalogRecipe(
            id = "pepperoni_pizza",
            name = "Pepperoni Pizza",
            category = RecipeCategory.ITALIAN_PIZZA,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 390,
            dishRevenue = 36,
            ingredients = listOf("Dough", "TomatoSauce", "Cheese", "Pork"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.PIZZA_OVEN to 1.0f),
            prepTimeSec = 4.0f,
            cookTimeSec = 8.0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        val MeatLoversPizza = createCatalogRecipe(
            id = "meat_lovers_pizza",
            name = "Meat Lover's Pizza",
            category = RecipeCategory.ITALIAN_PIZZA,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 480,
            dishRevenue = 44,
            ingredients = listOf("Dough", "TomatoSauce", "Cheese", "Meat"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.PIZZA_OVEN to 1.0f),
            prepTimeSec = 4.0f,
            cookTimeSec = 8.0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        val VeggieSupreme = createCatalogRecipe(
            id = "veggie_supreme",
            name = "Veggie Supreme",
            category = RecipeCategory.ITALIAN_PIZZA,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 410,
            dishRevenue = 38,
            ingredients = listOf("Dough", "TomatoSauce", "Mushrooms", "Tomato"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.PIZZA_OVEN to 1.0f),
            prepTimeSec = 4.0f,
            cookTimeSec = 8.0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        val HawaiianPizza = createCatalogRecipe(
            id = "hawaiian_pizza",
            name = "Hawaiian Pizza",
            category = RecipeCategory.ITALIAN_PIZZA,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 410,
            dishRevenue = 38,
            ingredients = listOf("Dough", "TomatoSauce", "Cheese", "Pork"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.PIZZA_OVEN to 1.0f),
            prepTimeSec = 4.0f,
            cookTimeSec = 8.0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        val MargheritaPizza = createCatalogRecipe(
            id = "margherita_pizza",
            name = "Margherita Pizza",
            category = RecipeCategory.ITALIAN_PIZZA,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 380,
            dishRevenue = 36,
            ingredients = listOf("Dough", "TomatoSauce", "Cheese", "Basil"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.PIZZA_OVEN to 1.0f),
            prepTimeSec = 4.0f,
            cookTimeSec = 8.0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        val BBQChickenPizza = createCatalogRecipe(
            id = "bbq_chicken_pizza",
            name = "BBQ Chicken Pizza",
            category = RecipeCategory.ITALIAN_PIZZA,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 430,
            dishRevenue = 40,
            ingredients = listOf("Dough", "Chicken", "Cheese", "TomatoSauce"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.PIZZA_OVEN to 1.0f),
            prepTimeSec = 4.0f,
            cookTimeSec = 8.0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        val WhitePizza = createCatalogRecipe(
            id = "white_pizza",
            name = "White Pizza",
            category = RecipeCategory.ITALIAN_PIZZA,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 400,
            dishRevenue = 37,
            ingredients = listOf("Dough", "Cheese", "Garlic", "Butter"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.PIZZA_OVEN to 1.0f),
            prepTimeSec = 4.0f,
            cookTimeSec = 8.0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        val Calzone = createCatalogRecipe(
            id = "calzone",
            name = "Calzone",
            category = RecipeCategory.ITALIAN_PIZZA,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 360,
            dishRevenue = 34,
            ingredients = listOf("Dough", "Cheese", "TomatoSauce", "Garlic"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.PIZZA_OVEN to 1.0f),
            prepTimeSec = 4.0f,
            cookTimeSec = 8.0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        val GarlicKnots = createCatalogRecipe(
            id = "garlic_knots",
            name = "Garlic Knots",
            category = RecipeCategory.ITALIAN_PIZZA,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 210,
            dishRevenue = 20,
            ingredients = listOf("Dough", "Garlic", "Butter", "Basil"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.PIZZA_OVEN to 1.0f),
            prepTimeSec = 4.0f,
            cookTimeSec = 8.0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        val CheeseSticks = createCatalogRecipe(
            id = "cheese_sticks",
            name = "Cheese Sticks",
            category = RecipeCategory.ITALIAN_PIZZA,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 250,
            dishRevenue = 24,
            ingredients = listOf("Dough", "Cheese", "Garlic", "Butter"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.PIZZA_OVEN to 1.0f),
            prepTimeSec = 4.0f,
            cookTimeSec = 8.0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        val MeatballSub = createCatalogRecipe(
            id = "meatball_sub",
            name = "Meatball Sub",
            category = RecipeCategory.ITALIAN_PIZZA,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 320,
            dishRevenue = 30,
            ingredients = listOf("Meat", "Buns", "TomatoSauce", "Cheese"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.PIZZA_OVEN to 1.0f),
            prepTimeSec = 4.0f,
            cookTimeSec = 8.0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        val CaesarSalad = createCatalogRecipe(
            id = "caesar_salad",
            name = "Caesar Salad",
            category = RecipeCategory.SALADS,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 210,
            dishRevenue = 24,
            ingredients = listOf("Lettuce", "Cheese", "Buns", "Garlic"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 4.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        val CinnamonTwists = createCatalogRecipe(
            id = "cinnamon_twists",
            name = "Cinnamon Twists",
            category = RecipeCategory.ITALIAN_PIZZA,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 220,
            dishRevenue = 21,
            ingredients = listOf("Dough", "Sugar", "Butter", "Spices"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.PIZZA_OVEN to 1.0f),
            prepTimeSec = 4.0f,
            cookTimeSec = 8.0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        val DinnerRolls = createCatalogRecipe(
            id = "dinner_rolls",
            name = "Dinner Rolls",
            category = RecipeCategory.ITALIAN_PIZZA,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 220,
            dishRevenue = 20,
            ingredients = listOf("Flour", "Butter", "Milk", "Eggs"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.PIZZA_OVEN to 1.0f),
            prepTimeSec = 4.0f,
            cookTimeSec = 8.0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        val HouseSalad = createCatalogRecipe(
            id = "house_salad",
            name = "House Salad",
            category = RecipeCategory.SALADS,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 180,
            dishRevenue = 20,
            ingredients = listOf("Lettuce", "Tomato", "Garlic"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 4.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        val SpaghettiBolognese = createCatalogRecipe(
            id = "spaghetti_bolognese",
            name = "Spaghetti Bolognese",
            category = RecipeCategory.ITALIAN_PIZZA,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 340,
            dishRevenue = 34,
            ingredients = listOf("Pasta", "TomatoSauce", "Meat", "Garlic"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.PIZZA_OVEN to 1.0f),
            prepTimeSec = 4.0f,
            cookTimeSec = 8.0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        val FettuccineAlfredo = createCatalogRecipe(
            id = "fettuccine_alfredo",
            name = "Fettuccine Alfredo",
            category = RecipeCategory.ITALIAN_PIZZA,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 360,
            dishRevenue = 35,
            ingredients = listOf("Pasta", "Milk", "Butter", "Cheese"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.PIZZA_OVEN to 1.0f),
            prepTimeSec = 4.0f,
            cookTimeSec = 8.0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        val MozzarellaSticks = createCatalogRecipe(
            id = "mozzarella_sticks",
            name = "Mozzarella Sticks",
            category = RecipeCategory.SIDES_APPETIZERS,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 220,
            dishRevenue = 22,
            ingredients = listOf("Cheese", "Flour", "Eggs"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.PIZZA_OVEN to 1.0f),
            prepTimeSec = 4.0f,
            cookTimeSec = 8.0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        val Cannoli = createCatalogRecipe(
            id = "cannoli",
            name = "Cannoli",
            category = RecipeCategory.DESSERTS,
            allowedArchetype = RestaurantArchetype.PIZZERIA,
            isUnlocked = false,
            unlockCost = 250,
            dishRevenue = 24,
            ingredients = listOf("Flour", "Cheese", "Sugar", "Chocolate"),
            prepStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.PIZZA_OVEN to 1.0f),
            prepTimeSec = 4.0f,
            cookTimeSec = 8.0f,
            plateStationRequired = ApplianceType.DOUGH_PREP_COUNTER,
            plateTimeSec = 2.0f
        )

        // --------------------------------------------------------------------
        // 4. FINE_DINING (24 Recipes)
        // --------------------------------------------------------------------
        val LobsterTail = createCatalogRecipe(
            id = "lobster_tail",
            name = "Lobster Tail",
            category = RecipeCategory.FINE_DINING_SEAFOOD,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 1250,
            dishRevenue = 88,
            ingredients = listOf("Lobster", "Butter", "Garlic", "Spices"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val RackOfLamb = createCatalogRecipe(
            id = "rack_of_lamb",
            name = "Rack of Lamb",
            category = RecipeCategory.FINE_DINING_SEAFOOD,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 1150,
            dishRevenue = 82,
            ingredients = listOf("Lamb", "Garlic", "Basil", "Butter"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val FiletMignon = createCatalogRecipe(
            id = "filet_mignon",
            name = "Filet Mignon",
            category = RecipeCategory.FINE_DINING_SEAFOOD,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 1050,
            dishRevenue = 78,
            ingredients = listOf("Meat", "Butter", "Garlic", "Mushrooms"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val BeefWellington = createCatalogRecipe(
            id = "beef_wellington",
            name = "Beef Wellington",
            category = RecipeCategory.FINE_DINING_SEAFOOD,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 1350,
            dishRevenue = 92,
            ingredients = listOf("Meat", "Dough", "Mushrooms", "Eggs"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val SearedScallops = createCatalogRecipe(
            id = "seared_scallops",
            name = "Seared Scallops",
            category = RecipeCategory.FINE_DINING_SEAFOOD,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 920,
            dishRevenue = 68,
            ingredients = listOf("Shrimp", "Butter", "Garlic", "Spices"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val CaviarStarter = createCatalogRecipe(
            id = "caviar_starter",
            name = "Caviar Starter",
            category = RecipeCategory.FINE_DINING_SEAFOOD,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 1450,
            dishRevenue = 96,
            ingredients = listOf("Caviar", "Eggs", "Butter", "Buns"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val DuckConfit = createCatalogRecipe(
            id = "duck_confit",
            name = "Duck Confit",
            category = RecipeCategory.FINE_DINING_SEAFOOD,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 1020,
            dishRevenue = 76,
            ingredients = listOf("Duck", "Garlic", "Butter", "Potato"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val MushroomRisotto = createCatalogRecipe(
            id = "mushroom_risotto",
            name = "Mushroom Risotto",
            category = RecipeCategory.FINE_DINING_SEAFOOD,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 820,
            dishRevenue = 62,
            ingredients = listOf("Rice", "Mushrooms", "Butter", "Cheese"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val CremeBrulee = createCatalogRecipe(
            id = "creme_brulee",
            name = "Crème Brûlée",
            category = RecipeCategory.FINE_DINING_SEAFOOD,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 720,
            dishRevenue = 56,
            ingredients = listOf("Milk", "Eggs", "Sugar", "Butter"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val OystersDish = createCatalogRecipe(
            id = "oysters",
            name = "Oysters",
            category = RecipeCategory.FINE_DINING_SEAFOOD,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 860,
            dishRevenue = 64,
            ingredients = listOf("Oysters", "Garlic", "Butter", "Spices"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val TrufflePasta = createCatalogRecipe(
            id = "truffle_pasta",
            name = "Truffle Pasta",
            category = RecipeCategory.FINE_DINING_SEAFOOD,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 560,
            dishRevenue = 48,
            ingredients = listOf("Pasta", "Truffles", "Butter", "Garlic"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val CarvingStationHam = createCatalogRecipe(
            id = "carving_station_ham",
            name = "Carving Station Ham",
            category = RecipeCategory.FINE_DINING_SEAFOOD,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 520,
            dishRevenue = 44,
            ingredients = listOf("Pork", "Sugar", "Spices", "Butter"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val CrabLegsBatch = createCatalogRecipe(
            id = "crab_legs_batch",
            name = "Crab Legs Batch",
            category = RecipeCategory.FINE_DINING_SEAFOOD,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 640,
            dishRevenue = 52,
            ingredients = listOf("Crab", "Butter", "Garlic", "Spices"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val SaladBarBowl = createCatalogRecipe(
            id = "salad_bar_bowl",
            name = "Salad Bar Bowl",
            category = RecipeCategory.SALADS,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 240,
            dishRevenue = 22,
            ingredients = listOf("Lettuce", "Tomato", "Mushrooms", "Cheese"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val SalmonFilet = createCatalogRecipe(
            id = "salmon_filet",
            name = "Salmon Filet",
            category = RecipeCategory.FINE_DINING_SEAFOOD,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 520,
            dishRevenue = 46,
            ingredients = listOf("Fish", "Butter", "Garlic", "Spices"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val WagyuSteak = createCatalogRecipe(
            id = "wagyu_steak",
            name = "Wagyu Steak",
            category = RecipeCategory.STEAKHOUSE_MAINS,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 1400,
            dishRevenue = 98,
            ingredients = listOf("Meat", "Truffles", "Butter", "Garlic"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val Escargot = createCatalogRecipe(
            id = "escargot",
            name = "Escargot",
            category = RecipeCategory.FINE_DINING_SEAFOOD,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 760,
            dishRevenue = 58,
            ingredients = listOf("Garlic", "Butter", "Basil", "Spices"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val FoieGras = createCatalogRecipe(
            id = "foie_gras",
            name = "Foie Gras",
            category = RecipeCategory.FINE_DINING_SEAFOOD,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 1180,
            dishRevenue = 86,
            ingredients = listOf("Duck", "Butter", "Buns", "Wine"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val CapreseSalad = createCatalogRecipe(
            id = "caprese_salad",
            name = "Caprese Salad",
            category = RecipeCategory.SALADS,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 380,
            dishRevenue = 34,
            ingredients = listOf("Tomato", "Cheese", "Basil", "Spices"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val LobsterBisque = createCatalogRecipe(
            id = "lobster_bisque",
            name = "Lobster Bisque",
            category = RecipeCategory.SOUPS,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 940,
            dishRevenue = 72,
            ingredients = listOf("Lobster", "Milk", "Butter", "Wine"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val FrenchOnionSoup = createCatalogRecipe(
            id = "french_onion_soup",
            name = "French Onion Soup",
            category = RecipeCategory.SOUPS,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 420,
            dishRevenue = 38,
            ingredients = listOf("Meat", "Buns", "Cheese", "Wine"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val WinePairing = createCatalogRecipe(
            id = "wine_pairing",
            name = "Wine Pairing",
            category = RecipeCategory.BEVERAGES,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 620,
            dishRevenue = 54,
            ingredients = listOf("Wine", "Cheese"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val Champagne = createCatalogRecipe(
            id = "champagne",
            name = "Champagne",
            category = RecipeCategory.BEVERAGES,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 780,
            dishRevenue = 66,
            ingredients = listOf("Wine", "Strawberries"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = emptyMap(),
            prepTimeSec = 3.0f,
            cookTimeSec = 0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        val ChocolateLavaCake = createCatalogRecipe(
            id = "chocolate_lava_cake",
            name = "Chocolate Lava Cake",
            category = RecipeCategory.DESSERTS,
            allowedArchetype = RestaurantArchetype.FINE_DINING,
            isUnlocked = false,
            unlockCost = 540,
            dishRevenue = 46,
            ingredients = listOf("Flour", "Chocolate", "Sugar", "Eggs"),
            prepStationRequired = ApplianceType.PREP_COUNTER,
            cookStationsAllowed = mapOf(ApplianceType.SAUTE_STATION to 1.0f),
            prepTimeSec = 3.0f,
            cookTimeSec = 6.0f,
            plateStationRequired = ApplianceType.PLATING_TABLE,
            plateTimeSec = 2.0f
        )

        // Backwards-compatible aliases
        val EloteStreetCorn: Recipe get() = Elote
        val CraftCola: Recipe get() = Cola
        val Oysters: Recipe get() = OystersDish
        val GrilledSalmon: Recipe get() = SalmonFilet
        val BaconDoubleSmash: Recipe get() = DoubleCheeseburger
        val CrispyChickenSandwich: Recipe get() = SpicyChickenSandwich
        val GrilledCheese: Recipe get() = BreakfastSandwich
        val BLT: Recipe get() = BreakfastSandwich
        val CobbSalad: Recipe get() = CapreseSalad
        val ChickenParmesan: Recipe get() = BBQChickenPizza
        val RibeyeSteak: Recipe get() = WagyuSteak
        val FishAndChips: Recipe get() = FishSandwich
        val RoastChicken: Recipe get() = CarvingStationHam
        val TomatoBasilSoup: Recipe get() = LobsterBisque
        val ClamChowder: Recipe get() = LobsterBisque
        val ButtermilkPancakes: Recipe get() = CinnamonRoll
        val NewYorkCheesecake: Recipe get() = Cannoli
        val IceCreamSundae: Recipe get() = PuddingParfait
        val TapWater: Recipe get() = BlackCoffee
        val DoubleEspresso: Recipe get() = Espresso
        val Tiramisu: Recipe get() = CremeBrulee
        val MacAndCheeseTray: Recipe get() = FettuccineAlfredo
        val MashedPotatoesTray: Recipe get() = MushroomRisotto
        val Coffee: Recipe get() = Espresso
        val PestoPasta: Recipe get() = SpaghettiBolognese
        val Pizza: Recipe get() = MargheritaPizza
        val Tacos: Recipe get() = StreetTacos
        val SteakFrites: Recipe get() = WagyuSteak
        val Burger: Recipe get() = ClassicBurger

        val fastFood28Catalog: List<Recipe> = listOf(
            ClassicBurger,
            Cheeseburger,
            DoubleCheeseburger,
            VeggieBurger,
            ChickenNuggets,
            FriedChickenBucket,
            SpicyChickenSandwich,
            FishSandwich,
            HotDog,
            Bratwurst,
            StreetTacos,
            BeefBurrito,
            ChickenQuesadilla,
            FrenchFries,
            ChiliCheeseFries,
            OnionRings,
            LoadedNachos,
            Churros,
            Elote,
            ApplePie,
            JelloCubes,
            PuddingParfait,
            ChocolateShake,
            StrawberryShake,
            VanillaShake,
            Cola,
            DietCola,
            Lemonade
        )

        val coffeeShop20Catalog: List<Recipe> = listOf(
            Espresso,
            Cappuccino,
            Latte,
            Macchiato,
            IcedCoffee,
            BlackCoffee,
            Tea,
            Croissant,
            BlueberryMuffin,
            BagelAndCreamCheese,
            Biscotti,
            FruitTart,
            FalafelWrap,
            Gyro,
            SpringRolls,
            AvocadoToast,
            BreakfastSandwich,
            CinnamonRoll,
            Brownie,
            Macarons
        )

        val pizzeria20Catalog: List<Recipe> = listOf(
            CheesePizza,
            PepperoniPizza,
            MeatLoversPizza,
            VeggieSupreme,
            HawaiianPizza,
            MargheritaPizza,
            BBQChickenPizza,
            WhitePizza,
            Calzone,
            GarlicKnots,
            CheeseSticks,
            MeatballSub,
            CaesarSalad,
            CinnamonTwists,
            DinnerRolls,
            HouseSalad,
            SpaghettiBolognese,
            FettuccineAlfredo,
            MozzarellaSticks,
            Cannoli
        )

        val fineDining24Catalog: List<Recipe> = listOf(
            LobsterTail,
            RackOfLamb,
            FiletMignon,
            BeefWellington,
            SearedScallops,
            CaviarStarter,
            DuckConfit,
            MushroomRisotto,
            CremeBrulee,
            OystersDish,
            TrufflePasta,
            CarvingStationHam,
            CrabLegsBatch,
            SaladBarBowl,
            SalmonFilet,
            WagyuSteak,
            Escargot,
            FoieGras,
            CapreseSalad,
            LobsterBisque,
            FrenchOnionSoup,
            WinePairing,
            Champagne,
            ChocolateLavaCake
        )

        /**
         * The Global Master Recipe Registry containing all 92 categorized recipes
         * (28 FAST_FOOD + 20 COFFEE_SHOP + 20 PIZZERIA + 24 FINE_DINING = 92 total recipes).
         */
        val masterCatalog: List<Recipe> =
            fastFood28Catalog + coffeeShop20Catalog + pizzeria20Catalog + fineDining24Catalog

        val expansion64Catalog: List<Recipe>
            get() = masterCatalog.filter { !it.isUnlocked }

        val allRecipes: List<Recipe>
            get() = masterCatalog

        val unlockedRecipes: List<Recipe>
            get() = masterCatalog.filter { it.isUnlocked }

        val defaultUnlockedRecipeIds: Set<String>
            get() = masterCatalog.filter { it.isUnlocked }.map { it.id }.toSet()

        /**
         * Milestone 18.5 Section 1 & 2 — Exact 92-Recipe Archetype Segregation:
         * Every recipe in [masterCatalog] belongs to strictly ONE [allowedArchetype]:
         * - FAST_FOOD (28 recipes)
         * - COFFEE_SHOP (20 recipes)
         * - PIZZERIA (20 recipes)
         * - FINE_DINING (24 recipes)
         */
        fun recipesForArchetype(archetype: RestaurantArchetype): List<Recipe> =
            masterCatalog.filter { it.allowedArchetype == archetype }

        fun defaultUnlockedRecipeIdsForArchetype(archetype: RestaurantArchetype): Set<String> = when (archetype) {
            RestaurantArchetype.FAST_FOOD -> setOf(ClassicBurger.id, FrenchFries.id)
            RestaurantArchetype.COFFEE_SHOP -> setOf(Espresso.id, Latte.id, Croissant.id)
            RestaurantArchetype.FINE_DINING -> setOf(FiletMignon.id, MushroomRisotto.id)
            RestaurantArchetype.PIZZERIA -> setOf(CheesePizza.id, GarlicKnots.id)
        }

        /**
         * Canonical list of all unique named ingredients across the master catalog.
         */
        val allCatalogIngredientNames: List<String> = (
            CulinaryIngredient.entries.map { it.displayName } +
                CulinaryIngredient.entries.map { it.name } +
                masterCatalog.flatMap { it.ingredients }.map { it.replace(" x2", "").trim() }
            ).distinct()

        fun byName(name: String): Recipe {
            return masterCatalog.firstOrNull {
                it.name.equals(name, ignoreCase = true) || it.id.equals(name, ignoreCase = true)
            } ?: when (name.lowercase()) {
                "elote (street corn)", "elote_street_corn" -> Elote
                "craft cola", "craft_cola" -> Cola
                "grilled salmon", "grilled_salmon" -> SalmonFilet
                "coffee", "double espresso", "double_espresso" -> Espresso
                "pesto pasta", "pesto_pasta" -> SpaghettiBolognese
                "pizza" -> MargheritaPizza
                "tacos" -> StreetTacos
                "steak frites", "steak_frites", "ribeye steak", "ribeye_steak" -> WagyuSteak
                else -> ClassicBurger
            }
        }

        fun fromName(name: String): Recipe = byName(name)

        fun defaultTrendMultipliers(): Map<String, Float> =
            masterCatalog.associate { it.id to it.trendMultiplier.coerceIn(0.5f, 2.5f) }

        fun defaultTrendHistory(): Map<String, List<Float>> =
            masterCatalog.associate { recipe ->
                val hashSeed = kotlin.math.abs(recipe.id.hashCode())
                val list = ArrayList<Float>(30)
                var cur = 1.0f
                for (day in 0 until 29) {
                    val wave = kotlin.math.sin((day + (hashSeed % 11)) * 0.42).toFloat() * 0.08f
                    cur = (1.0f + wave).coerceIn(0.75f, 1.30f)
                    list.add(cur)
                }
                list.add(recipe.trendMultiplier.coerceIn(0.5f, 2.5f))
                recipe.id to list.toList()
            }
    }
}

/**
 * Milestone 14, 16.1, 17.8 & 18.5 Deep Granular Inventory & 86'ing State & Manager:
 * Tracks all 39 granular raw ingredients and named catalog ingredients across all 92 recipes.
 */
@Immutable
data class InventoryState(
    val meat: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val buns: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val lettuce: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val tomato: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val cheese: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val coffeeBeans: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val pasta: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val basil: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val pineNuts: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val dough: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val tomatoSauce: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val tacoShell: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val potato: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val chicken: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val pork: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val fish: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val shrimp: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val lobster: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val flour: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val sugar: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val eggs: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val milk: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val rice: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val tortillas: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val spices: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val chocolate: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val strawberries: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val garlic: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val butter: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val mushrooms: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val lamb: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val duck: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val crab: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val oysters: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val caviar: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val truffles: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val avocado: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val wine: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val espressoBeans: Int = InventoryManager.INITIAL_INGREDIENT_STOCK,
    val namedIngredientStock: Map<String, Int> = InventoryManager.defaultNamedIngredientStock(),
    val mealsCompletedCount: Int = 0,
    val eightySixedItems: Set<String> = emptySet(),
    val lastInventoryLog: String = "Inventory Ready: 150 units of every catalog ingredient stocked"
) {
    fun getCount(ingredient: CulinaryIngredient): Int = when (ingredient) {
        CulinaryIngredient.Meat -> meat
        CulinaryIngredient.Buns -> buns
        CulinaryIngredient.Lettuce -> lettuce
        CulinaryIngredient.Tomato -> tomato
        CulinaryIngredient.Cheese -> cheese
        CulinaryIngredient.CoffeeBeans -> coffeeBeans
        CulinaryIngredient.Pasta -> pasta
        CulinaryIngredient.Basil -> basil
        CulinaryIngredient.PineNuts -> pineNuts
        CulinaryIngredient.Dough -> dough
        CulinaryIngredient.TomatoSauce -> tomatoSauce
        CulinaryIngredient.TacoShell -> tacoShell
        CulinaryIngredient.Potato -> potato
        CulinaryIngredient.Chicken -> chicken
        CulinaryIngredient.Pork -> pork
        CulinaryIngredient.Fish -> fish
        CulinaryIngredient.Shrimp -> shrimp
        CulinaryIngredient.Lobster -> lobster
        CulinaryIngredient.Flour -> flour
        CulinaryIngredient.Sugar -> sugar
        CulinaryIngredient.Eggs -> eggs
        CulinaryIngredient.Milk -> milk
        CulinaryIngredient.Rice -> rice
        CulinaryIngredient.Tortillas -> tortillas
        CulinaryIngredient.Spices -> spices
        CulinaryIngredient.Chocolate -> chocolate
        CulinaryIngredient.Strawberries -> strawberries
        CulinaryIngredient.Garlic -> garlic
        CulinaryIngredient.Butter -> butter
        CulinaryIngredient.Mushrooms -> mushrooms
        CulinaryIngredient.Lamb -> lamb
        CulinaryIngredient.Duck -> duck
        CulinaryIngredient.Crab -> crab
        CulinaryIngredient.Oysters -> oysters
        CulinaryIngredient.Caviar -> caviar
        CulinaryIngredient.Truffles -> truffles
        CulinaryIngredient.Avocado -> avocado
        CulinaryIngredient.Wine -> wine
        CulinaryIngredient.EspressoBeans -> espressoBeans
    }

    fun withUpdatedIngredientCounts(
        updatedCounts: Map<CulinaryIngredient, Int>,
        updatedNamed: Map<String, Int> = namedIngredientStock,
        mealsCompleted: Int = mealsCompletedCount
    ): InventoryState = copy(
        meat = updatedCounts[CulinaryIngredient.Meat] ?: meat,
        buns = updatedCounts[CulinaryIngredient.Buns] ?: buns,
        lettuce = updatedCounts[CulinaryIngredient.Lettuce] ?: lettuce,
        tomato = updatedCounts[CulinaryIngredient.Tomato] ?: tomato,
        cheese = updatedCounts[CulinaryIngredient.Cheese] ?: cheese,
        coffeeBeans = updatedCounts[CulinaryIngredient.CoffeeBeans] ?: coffeeBeans,
        pasta = updatedCounts[CulinaryIngredient.Pasta] ?: pasta,
        basil = updatedCounts[CulinaryIngredient.Basil] ?: basil,
        pineNuts = updatedCounts[CulinaryIngredient.PineNuts] ?: pineNuts,
        dough = updatedCounts[CulinaryIngredient.Dough] ?: dough,
        tomatoSauce = updatedCounts[CulinaryIngredient.TomatoSauce] ?: tomatoSauce,
        tacoShell = updatedCounts[CulinaryIngredient.TacoShell] ?: tacoShell,
        potato = updatedCounts[CulinaryIngredient.Potato] ?: potato,
        chicken = updatedCounts[CulinaryIngredient.Chicken] ?: chicken,
        pork = updatedCounts[CulinaryIngredient.Pork] ?: pork,
        fish = updatedCounts[CulinaryIngredient.Fish] ?: fish,
        shrimp = updatedCounts[CulinaryIngredient.Shrimp] ?: shrimp,
        lobster = updatedCounts[CulinaryIngredient.Lobster] ?: lobster,
        flour = updatedCounts[CulinaryIngredient.Flour] ?: flour,
        sugar = updatedCounts[CulinaryIngredient.Sugar] ?: sugar,
        eggs = updatedCounts[CulinaryIngredient.Eggs] ?: eggs,
        milk = updatedCounts[CulinaryIngredient.Milk] ?: milk,
        rice = updatedCounts[CulinaryIngredient.Rice] ?: rice,
        tortillas = updatedCounts[CulinaryIngredient.Tortillas] ?: tortillas,
        spices = updatedCounts[CulinaryIngredient.Spices] ?: spices,
        chocolate = updatedCounts[CulinaryIngredient.Chocolate] ?: chocolate,
        strawberries = updatedCounts[CulinaryIngredient.Strawberries] ?: strawberries,
        garlic = updatedCounts[CulinaryIngredient.Garlic] ?: garlic,
        butter = updatedCounts[CulinaryIngredient.Butter] ?: butter,
        mushrooms = updatedCounts[CulinaryIngredient.Mushrooms] ?: mushrooms,
        lamb = updatedCounts[CulinaryIngredient.Lamb] ?: lamb,
        duck = updatedCounts[CulinaryIngredient.Duck] ?: duck,
        crab = updatedCounts[CulinaryIngredient.Crab] ?: crab,
        oysters = updatedCounts[CulinaryIngredient.Oysters] ?: oysters,
        caviar = updatedCounts[CulinaryIngredient.Caviar] ?: caviar,
        truffles = updatedCounts[CulinaryIngredient.Truffles] ?: truffles,
        avocado = updatedCounts[CulinaryIngredient.Avocado] ?: avocado,
        wine = updatedCounts[CulinaryIngredient.Wine] ?: wine,
        espressoBeans = updatedCounts[CulinaryIngredient.EspressoBeans] ?: espressoBeans,
        namedIngredientStock = updatedNamed,
        mealsCompletedCount = mealsCompleted
    )

    fun getNamedCount(ingredientName: String): Int {
        val normalized = ingredientName.replace(" x2", "").trim()
        val exactEnum = CulinaryIngredient.entries.firstOrNull {
            it.name.equals(normalized, ignoreCase = true) ||
                it.displayName.equals(normalized, ignoreCase = true)
        }
        if (exactEnum != null) {
            return getCount(exactEnum)
        }
        return namedIngredientStock[normalized]
            ?: CulinaryIngredient.fromNameOrNull(normalized)?.let { getCount(it) }
            ?: InventoryManager.INITIAL_INGREDIENT_STOCK
    }

    val stockByIngredient: Map<CulinaryIngredient, Int>
        get() = CulinaryIngredient.entries.associateWith { getCount(it) }

    val meatStock: Int
        get() = meat

    val produceStock: Int
        get() = minOf(lettuce, tomato, basil, pineNuts, potato)

    val isAnyRecipe86d: Boolean
        get() = eightySixedItems.isNotEmpty() || Recipe.unlockedRecipes.any { recipe ->
            recipe.requiredIngredients.any { (ing, req) -> getCount(ing) < req }
        }

    val hasLowStockAlert: Boolean
        get() = stockByIngredient.values.any { it < 5 } || namedIngredientStock.values.any { it < 5 }

    val lowStockIngredients: List<CulinaryIngredient>
        get() = CulinaryIngredient.entries.filter { getCount(it) < 5 }

    val isBurger86d: Boolean
        get() = isAnyRecipe86d

    val hudSummaryLabel: String
        get() = if (isAnyRecipe86d) {
            "86'd: ${eightySixedItems.joinToString().ifBlank { "LOW STOCK" }}"
        } else {
            "M:$meat Chk:$chicken Chz:$cheese T:$tomato L:$lettuce Flr:$flour D:$dough C:$coffeeBeans"
        }

    val detailedStockSummary: String
        get() = CulinaryIngredient.entries.joinToString(" • ") { "${it.shortCode}:${getCount(it)}" }

    fun detailedStockSummaryFor(allowedIngredients: Set<CulinaryIngredient>): String {
        val list = if (allowedIngredients.isEmpty()) CulinaryIngredient.entries else allowedIngredients.toList()
        return list.joinToString(" • ") { "${it.shortCode}:${getCount(it)}" }
    }
}

object InventoryManager {
    const val INITIAL_INGREDIENT_STOCK = 150
    const val INITIAL_MEAT_STOCK = 150
    const val INITIAL_PRODUCE_STOCK = 150
    const val MAX_STORAGE_BOX_UNITS = 250
    const val DELIVERY_BOX_YIELD_MULTIPLIER = 1.5f

    fun defaultNamedIngredientStock(qty: Int = INITIAL_INGREDIENT_STOCK): Map<String, Int> =
        Recipe.allCatalogIngredientNames.associateWith { qty }

    fun createInitialInventory(): InventoryState = InventoryState(
        namedIngredientStock = defaultNamedIngredientStock(INITIAL_INGREDIENT_STOCK)
    )

    fun isRecipe86d(inventory: InventoryState, recipe: Recipe = Recipe.ClassicBurger): Boolean {
        if (recipe.name in inventory.eightySixedItems) return true
        val missingNamed = recipe.ingredients.any { raw ->
            val need = if ("x2" in raw.lowercase()) 2 else 1
            inventory.getNamedCount(raw) < need
        }
        if (missingNamed) return true
        return recipe.requiredIngredients.any { (ingredient, requiredQty) ->
            inventory.getCount(ingredient) < requiredQty
        }
    }

    fun compute86dRecipes(state: InventoryState): Set<String> {
        val set = mutableSetOf<String>()
        for (r in Recipe.allRecipes) {
            val missingNamed = r.ingredients.any { raw ->
                val need = if ("x2" in raw.lowercase()) 2 else 1
                state.getNamedCount(raw) < need
            }
            val missingLegacy = r.requiredIngredients.any { (ing, req) -> state.getCount(ing) < req }
            if (missingNamed || missingLegacy) {
                set.add(r.name)
            }
        }
        return set
    }

    private fun deductNamedIngredients(
        currentMap: Map<String, Int>,
        recipe: Recipe
    ): Map<String, Int> {
        val updated = currentMap.toMutableMap()
        for (raw in recipe.ingredients) {
            val key = raw.replace(" x2", "").trim()
            val qty = if ("x2" in raw.lowercase()) 2 else 1
            val existing = updated[key] ?: INITIAL_INGREDIENT_STOCK
            updated[key] = (existing - qty).coerceAtLeast(0)
        }
        for ((ing, qty) in recipe.requiredIngredients) {
            updated[ing.name] = ((updated[ing.name] ?: INITIAL_INGREDIENT_STOCK) - qty).coerceAtLeast(0)
            updated[ing.displayName] = ((updated[ing.displayName] ?: INITIAL_INGREDIENT_STOCK) - qty).coerceAtLeast(0)
        }
        return updated
    }

    fun deductStockForMeal(
        inventory: InventoryState,
        recipe: Recipe = Recipe.ClassicBurger
    ): InventoryState {
        val updatedCounts = LinkedHashMap<CulinaryIngredient, Int>()
        for (ing in CulinaryIngredient.entries) {
            val deduct = recipe.requiredIngredients[ing] ?: 0
            if (deduct > 0) {
                updatedCounts[ing] = (inventory.getCount(ing) - deduct).coerceAtLeast(0)
            }
        }

        val tempState = inventory.withUpdatedIngredientCounts(
            updatedCounts = updatedCounts,
            updatedNamed = deductNamedIngredients(inventory.namedIngredientStock, recipe),
            mealsCompleted = inventory.mealsCompletedCount + 1
        )
        val updated86 = compute86dRecipes(tempState)
        val deductedDesc = recipe.ingredients.joinToString(", ")
        val statusLog = if (recipe.name in updated86) {
            "86'd ${recipe.name}! ($deductedDesc -> 0 stock remaining)"
        } else {
            "Completed ${recipe.name}: Deducted $deductedDesc"
        }
        return tempState.copy(
            eightySixedItems = updated86,
            lastInventoryLog = statusLog
        )
    }

    fun deductAverageShiftConsumption(
        inventory: InventoryState,
        mealsPerRecipe: Int
    ): InventoryState {
        var current = inventory
        val count = mealsPerRecipe.coerceAtLeast(1)
        val activePool = Recipe.unlockedRecipes.ifEmpty { listOf(Recipe.ClassicBurger) }
        for (i in 0 until count) {
            val recipe = activePool[i % activePool.size]
            if (!isRecipe86d(current, recipe)) {
                current = deductStockForMeal(current, recipe)
            }
        }
        return current
    }

    fun restockIngredients(
        inventory: InventoryState = createInitialInventory(),
        addAmount: Int = INITIAL_INGREDIENT_STOCK
    ): InventoryState {
        val qty = addAmount.coerceAtLeast(1)
        val allRestocked = CulinaryIngredient.entries.associateWith { qty }
        return inventory.withUpdatedIngredientCounts(
            updatedCounts = allRestocked,
            updatedNamed = defaultNamedIngredientStock(qty)
        ).copy(
            eightySixedItems = emptySet(),
            lastInventoryLog = "Restocked All Catalog Ingredients to $qty each!"
        )
    }

    fun addCrateStock(
        inventory: InventoryState,
        ingredientType: SupplyIngredientType,
        amount: Int = ingredientType.unitsPerCrate,
        granularPayload: Map<CulinaryIngredient, Int> = emptyMap()
    ): InventoryState {
        val totalAddedAmount = granularPayload.values.sum().takeIf { it > 0 } ?: amount.coerceAtLeast(1)
        val boostedNamed = inventory.namedIngredientStock.toMutableMap()
        for ((k, v) in boostedNamed) {
            boostedNamed[k] = v + totalAddedAmount.coerceAtLeast(10)
        }
        if (granularPayload.isNotEmpty()) {
            val updatedCounts = LinkedHashMap<CulinaryIngredient, Int>()
            for ((ing, addQty) in granularPayload) {
                if (addQty > 0) {
                    val nextVal = inventory.getCount(ing) + addQty
                    updatedCounts[ing] = nextVal
                    boostedNamed[ing.name] = nextVal
                    boostedNamed[ing.displayName] = nextVal
                }
            }
            val updated = inventory.withUpdatedIngredientCounts(
                updatedCounts = updatedCounts,
                updatedNamed = boostedNamed
            )
            val updated86 = compute86dRecipes(updated)
            val payloadSummary = granularPayload.entries.joinToString(", ") { "+${it.value} ${it.key.displayName}" }
            return updated.copy(
                eightySixedItems = updated86,
                lastInventoryLog = "Unloaded DeliveryBox into Freezer & Active Inventory: $payloadSummary!"
            )
        }

        val add = totalAddedAmount.coerceAtLeast(1)
        val updatedCounts = LinkedHashMap<CulinaryIngredient, Int>()
        for (ing in CulinaryIngredient.entries) {
            val matchesBulkType = if (ingredientType == SupplyIngredientType.MEAT) {
                ing.isMeatOrDairyCategory || ing == CulinaryIngredient.Buns || ing == CulinaryIngredient.Dough || ing == CulinaryIngredient.TacoShell || ing == CulinaryIngredient.Tortillas
            } else {
                !ing.isMeatOrDairyCategory
            }
            if (matchesBulkType) {
                val nextVal = inventory.getCount(ing) + add
                updatedCounts[ing] = nextVal
                boostedNamed[ing.name] = nextVal
                boostedNamed[ing.displayName] = nextVal
            }
        }
        val updated = inventory.withUpdatedIngredientCounts(
            updatedCounts = updatedCounts,
            updatedNamed = boostedNamed
        )
        val updated86 = compute86dRecipes(updated)
        return updated.copy(
            eightySixedItems = updated86,
            lastInventoryLog = "Deposited +$add ${ingredientType.shortCode} DeliveryBox into Freezer Storage & Active Inventory!"
        )
    }

    fun deductIngredientsForPrePrep(
        inventory: InventoryState,
        recipe: Recipe = Recipe.ClassicBurger
    ): InventoryState {
        val updatedCounts = LinkedHashMap<CulinaryIngredient, Int>()
        for ((ing, req) in recipe.requiredIngredients) {
            updatedCounts[ing] = (inventory.getCount(ing) - req).coerceAtLeast(0)
        }
        val tempState = inventory.withUpdatedIngredientCounts(
            updatedCounts = updatedCounts,
            updatedNamed = deductNamedIngredients(inventory.namedIngredientStock, recipe)
        )
        val updated86 = compute86dRecipes(tempState)
        val deductedDesc = recipe.ingredients.joinToString(", ")
        return tempState.copy(
            eightySixedItems = updated86,
            lastInventoryLog = "Pre-Prepped ${recipe.name} into Counter Buffer ($deductedDesc)"
        )
    }

    fun storePrePreppedIngredient(
        inventory: InventoryState,
        recipe: Recipe = Recipe.ClassicBurger,
        itemLabel: String = "Prepped Ingredient"
    ): InventoryState {
        val updatedCounts = LinkedHashMap<CulinaryIngredient, Int>()
        val restoredNamed = inventory.namedIngredientStock.toMutableMap()
        for ((ing, req) in recipe.requiredIngredients) {
            val nextVal = inventory.getCount(ing) + req
            updatedCounts[ing] = nextVal
            restoredNamed[ing.name] = nextVal
            restoredNamed[ing.displayName] = nextVal
        }
        for (raw in recipe.ingredients) {
            val key = raw.replace(" x2", "").trim()
            val qty = if ("x2" in raw.lowercase()) 2 else 1
            restoredNamed[key] = (restoredNamed[key] ?: INITIAL_INGREDIENT_STOCK) + qty
        }

        val tempState = inventory.withUpdatedIngredientCounts(
            updatedCounts = updatedCounts,
            updatedNamed = restoredNamed
        )
        val updated86 = compute86dRecipes(tempState)
        val restoredDesc = recipe.ingredients.joinToString(", ")
        return tempState.copy(
            eightySixedItems = updated86,
            lastInventoryLog = "Stored $itemLabel back in Fridge Storage ($restoredDesc)!"
        )
    }
}

/**
 * Milestone 5, 11 & 14 Recipe Specification Wrapper:
 */
@Immutable
data class PlaceholderRecipeSpec(
    val recipeId: String = "cheeseburger",
    val displayName: String = "Cheeseburger",
    val rawIngredientLabel: String = "Raw Ingredients",
    val choppedPrepLabel: String = "Prepped Ingredients",
    val finishedDishLabel: String = "Cheeseburger",
    val baseFetchSec: Float = (55 * 0.016f),
    val baseChopSec: Float = (105 * 0.016f),
    val baseCookSec: Float = (140 * 0.016f),
    val baseServeSec: Float = 0.90f,
    val dishRevenue: Int = 32,
    val multiStageRecipe: Recipe = Recipe.Cheeseburger
)

enum class BlackboardTaskStatus {
    OPEN,
    CLAIMED,
    IN_PROGRESS,
    COMPLETED
}

/**
 * Single Task entry posted to the centralized ViewModel Task Blackboard.
 * In Milestone 14, each stage task includes [requiredRole] (`STORAGE`, `PREP_CHOP`, `PREP_GRATE`,
 * `PREP_CRUSH`, `BREW`, `COOK`), [stageIndex], and [targetStationOrPropId] so the Monster Girl
 * strictly A* pathfinds to the exact coordinate containing that specific tool or appliance!
 */
@Immutable
data class BlackboardTask(
    val taskId: String,
    val type: BlackboardTaskType,
    val stationId: String,
    val requiredRole: StationRole = StationRole.NONE,
    val stageIndex: Int = 0,
    val targetStationOrPropId: String? = null,
    val targetCounterPropId: String? = null,
    val selectedApplianceType: ApplianceType? = null,
    val cookSpeedMultiplier: Float = 1.0f,
    val isProactivePrePrep: Boolean = false,
    val preppedItemLabel: String? = null,
    val targetCrateId: String? = null,
    val targetTrashId: String? = null,
    val crateIngredientType: SupplyIngredientType? = null,
    val crateUnits: Int = 0,
    val crateGranularPayload: Map<CulinaryIngredient, Int> = emptyMap(),
    val recipeName: String = "Classic Burger",
    val sourceCoord: GridCoord? = null, // Pickup tile for SERVE, UNLOAD_CRATE, or Proactive Pre-Prep FETCH
    val targetWorkCoord: GridCoord,     // Work/dropoff tile at the specific required tool/appliance, Freezer STORAGE, or table chair
    val targetTableId: String? = null,
    val targetPatronId: String? = null,
    val priority: Int = type.basePriority,
    val baseDurationSec: Float,
    val claimedByStaffId: String? = null,
    val claimedByStaffName: String? = null,
    val status: BlackboardTaskStatus = BlackboardTaskStatus.OPEN
) {
    val requiredToolTag: StationRole
        get() = requiredRole
}

/**
 * Milestone 12, 13, 14, 17.2 & 17.3 Staff Role Assignments:
 * Controls which tasks on the [TaskBlackboardState] a Monster Girl evaluates and claims:
 * - [FOH_SERVER]: Evaluates `SERVE`, cross-role `CLEAN_TRASH`, and fallback `FETCH` / `UNLOAD_CRATE` / `STORE_INGREDIENT` tasks.
 * - [BOH_COOK]: Evaluates `PREP`, `BREW`, `COOK`, cross-role `CLEAN_TRASH`, and `FETCH` / `UNLOAD_CRATE` / `STORE_INGREDIENT` tasks.
 */
enum class StaffRole(
    val displayLabel: String,
    val shortCode: String,
    val badgeColorHex: Long
) {
    BOH_COOK("BoH Cook", "BOH", 0xFFFF6B4A),
    FOH_SERVER("FoH Server", "FOH", 0xFFF4C44E),
    GENERAL_MANAGER("General Manager", "GM", 0xFFBB6BD9);

    fun next(): StaffRole = entries[(ordinal + 1) % entries.size]

    fun matchesTaskType(taskType: TaskType): Boolean = when (this) {
        BOH_COOK -> taskType == TaskType.PREP ||
            taskType == TaskType.COOK ||
            taskType == TaskType.BREW ||
            taskType == TaskType.PLATE ||
            taskType == TaskType.CLEAN_TRASH ||
            taskType == TaskType.FETCH ||
            taskType == TaskType.UNLOAD_CRATE ||
            taskType == TaskType.STORE_INGREDIENT
        FOH_SERVER -> taskType == TaskType.SERVE ||
            taskType == TaskType.CLEAN_TRASH ||
            taskType == TaskType.FETCH ||
            taskType == TaskType.UNLOAD_CRATE ||
            taskType == TaskType.STORE_INGREDIENT
        GENERAL_MANAGER -> true
    }

    companion object {
        val ANY: StaffRole get() = BOH_COOK
    }
}

/**
 * Autonomous Agent AI State Machine for each Monster Girl on the grid.
 * Milestone 16.4 Section 1: Break & Rest states purged; workers execute tasks continuously for their shift.
 * Milestone 18.3 Section 3: Added [QUEUED_FOR_STATION] when a required appliance/station is in use by another cook.
 */
enum class AgentAiState(val shortLabel: String) {
    IDLE("IDLE (Polling)"),
    WORKING("WORKING"),
    MANUAL_OVERRIDE("MANUAL MOVE"),
    WALKING_TO_SOURCE("WALK -> PICKUP"),
    WALKING_TO_WORK_TILE("WALK -> TARGET"),
    QUEUED_FOR_STATION("QUEUED (Station Busy)"),
    PROCESSING_TASK("WORKING"),
    CLOCKING_OUT("CLOCKING OUT")
}

/**
 * Milestone 6, 8 & 14.85 Human Customer (Patron) State Machine:
 * 0. QUEUED_AT_ENTRANCE (`WAITING_OUTSIDE`): Stacked in the FIFO sidewalk queue when tables are occupied.
 * 1. ENTERING_TO_TABLE (`PATHFINDING_TO_TABLE`): Spawns or pops from queue and A* pathfinds to an empty table chair.
 * 2. WAITING_FOR_ORDER: Sits at the table, posts a table order to the Task Blackboard, and waits.
 * 3. EATING: Monster Girl delivers dish to the table -> Customer eats.
 * 4. PAYING: Customer pays (+dish revenue + tip + floating popup on the Canvas).
 * 5. IMPATIENCE_LEAVING: Patience reached 0 while queued or waiting -> storms out and decreases reputation!
 * 6. LEAVING: Customer A* pathfinds back to the exit edge and leaves the map.
 */
enum class CustomerPatronState(val displayLabel: String, val badgeHex: Long) {
    QUEUED_AT_ENTRANCE("Waiting Outside", 0xFFBB6BD9),
    ENTERING_TO_TABLE("Pathfinding to Table", 0xFF56CCF2),
    WAITING_FOR_ORDER("Waiting for Order", 0xFFF4C44E),
    EATING("Eating Meal", 0xFF4CE0B3),
    PAYING("Paying Bill", 0xFF6FCF97),
    WAITING_FOR_GROUP("Waiting for Group", 0xFF56CCF2),
    LINGERING("Lingering at Table", 0xFFBB6BD9),
    IMPATIENCE_LEAVING("Impatient Leave (-Rep!)", 0xFFEB5757),
    LEAVING("Leaving Diner", 0xFF9BA5B8);

    companion object {
        val WAITING_OUTSIDE: CustomerPatronState get() = QUEUED_AT_ENTRANCE
        val PATHFINDING_TO_TABLE: CustomerPatronState get() = ENTERING_TO_TABLE
    }
}

/**
 * Milestone 14 & 17.6 Customer Personality / Patience Archetypes:
 * Assigned to each customer on spawn (`CHILL`, `NORMAL`, `IMPATIENT`):
 * - **Out-of-Stock Walkout RNG**:
 *   - `IMPATIENT`: 60% chance to storm out (`0.60f`), 40% chance to re-order an in-stock dish.
 *   - `NORMAL`: 20% chance to storm out (`0.20f`), 80% chance to re-order an in-stock dish.
 *   - `CHILL`: 5% chance to storm out (`0.05f`), 95% chance to re-order an in-stock dish.
 * - **Outside Walkouts (`outsidePatience <= 0`)**:
 *   - ONLY `IMPATIENT` triggers a negative restaurant rating penalty; `NORMAL` and `CHILL` leave without penalty.
 * - **Inside Walkouts (`insidePatience <= 0`)**:
 *   - `CHILL`: 70% chance to NOT leave a negative rating (only 30% chance penalized).
 *   - `NORMAL`: 30% chance to NOT leave a negative rating (70% chance penalized).
 *   - `IMPATIENT`: 100% guaranteed to leave a negative rating.
 */
enum class PatienceArchetype(
    val displayLabel: String,
    val drainMultiplier: Float,
    val badgeColorHex: Long,
    val outOfStockWalkoutChance: Float,
    val outsideWalkoutPenalizesRating: Boolean,
    val insideWalkoutRatingPenaltyChance: Float
) {
    IMPATIENT(
        displayLabel = "Impatient",
        drainMultiplier = 1.5f,
        badgeColorHex = 0xFFFF5252,
        outOfStockWalkoutChance = 0.60f,
        outsideWalkoutPenalizesRating = true,
        insideWalkoutRatingPenaltyChance = 1.00f
    ),
    NORMAL(
        displayLabel = "Normal",
        drainMultiplier = 1.0f,
        badgeColorHex = 0xFFF4C44E,
        outOfStockWalkoutChance = 0.20f,
        outsideWalkoutPenalizesRating = false,
        insideWalkoutRatingPenaltyChance = 0.70f
    ),
    CHILL(
        displayLabel = "Chill",
        drainMultiplier = 0.1f,
        badgeColorHex = 0xFF4CE0B3,
        outOfStockWalkoutChance = 0.05f,
        outsideWalkoutPenalizesRating = false,
        insideWalkoutRatingPenaltyChance = 0.30f
    );

    companion object {
        const val OUTSIDE_PATIENCE_DECAY_MULTIPLIER = 1.5f
        const val INSIDE_PATIENCE_DECAY_MULTIPLIER = 1.0f
    }
}

typealias CustomerPersonality = PatienceArchetype

/**
 * Active Human Customer (Patron) on the Isometric Grid.
 * Upgraded in Milestone 17.6 with dual patience timers:
 * - [outsidePatience] (waiting in line / waiting to be seated, drains at 1.5x decay multiplier)
 * - [insidePatience] (seated at a table waiting for service/food, drains at standard 1.0x decay rate)
 */
@Immutable
data class CustomerPatronToken(
    val patronId: String,
    val name: String,
    val groupId: String = patronId,
    val groupSize: Int = 1,
    val groupMemberIndex: Int = 0,
    val moveStartDelaySec: Float = 0f,
    val patienceArchetype: PatienceArchetype = PatienceArchetype.NORMAL,
    val paletteVariant: Int = 0,
    val gridX: Int,
    val gridY: Int,
    val renderX: Float = gridX.toFloat(),
    val renderY: Float = gridY.toFloat(),
    val assignedTableId: String = "",
    val tableCoord: GridCoord = GridCoord(10, 18),
    val seatCoord: GridCoord = GridCoord(10, 18),
    val serverDropoffCoord: GridCoord = GridCoord(10, 18),
    val exitCoord: GridCoord = GridCoord(10, 18),
    val queueSlotIndex: Int = -1,
    val state: CustomerPatronState = CustomerPatronState.ENTERING_TO_TABLE,
    val pathWaypoints: List<GridCoord> = emptyList(),
    val isMoving: Boolean = false,
    val orderedRecipeName: String = "Cheeseburger",
    val hasPostedOrder: Boolean = false,
    val stateElapsedSec: Float = 0f,
    val stateTotalDurationSec: Float = 2.8f,
    val patienceRemainingSec: Float = 38f,
    val patienceMaxSec: Float = 38f,
    val outsidePatience: Float = patienceRemainingSec,
    val outsidePatienceMax: Float = patienceMaxSec,
    val insidePatience: Float = patienceRemainingSec,
    val insidePatienceMax: Float = patienceMaxSec,
    val patiencePercent: Int = 100,
    val servedByStaffId: String? = null,
    val lastMealPricePaid: Int = 0,
    val lastTipPaid: Int = 0,
    val isDissatisfied: Boolean = false,
    val vipType: VIPType? = null,
    val requiresSeating: Boolean = true
) {
    val personality: PatienceArchetype
        get() = patienceArchetype

    val isVip: Boolean
        get() = vipType != null

    val currentLogicalCoord: GridCoord
        get() = GridCoord(renderX.roundToInt(), renderY.roundToInt())

    val stateProgress: Float
        get() = (stateElapsedSec / stateTotalDurationSec.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
}

typealias PatronEntity = CustomerPatronToken

/**
 * Floating Cash Transaction Text rendered on the Isometric Canvas (e.g., "+$28")
 * when a Patron transitions from EATING -> PAYING.
 */
@Immutable
data class FloatingCashPopup(
    val id: String,
    val text: String = "+$28",
    val worldX: Float,
    val worldY: Float,
    val elapsedSec: Float = 0f,
    val durationSec: Float = 1.8f
) {
    val progress: Float
        get() = (elapsedSec / durationSec.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
}

/**
 * Centralized Task Blackboard State in the ViewModel.
 */
@Immutable
data class TaskBlackboardState(
    val isAutonomousAiEnabled: Boolean = true,
    val activeRecipe: PlaceholderRecipeSpec = PlaceholderRecipeSpec(),
    val tasks: List<BlackboardTask> = emptyList(),
    val activeTableOrdersCount: Int = 0,
    val completedTaskCount: Int = 0,
    val totalRawFetched: Int = 0,
    val totalChopped: Int = 0,
    val totalBurgersCooked: Int = 0,
    val totalBurgersServed: Int = 0,
    val lastBlackboardEvent: String = "Task Blackboard initialized for Basic Burger"
)

@Immutable
data class StationFixture(
    val id: String,
    val category: StationCategory,
    val anchorX: Int,
    val anchorY: Int,
    val baseFootprintW: Int = 1,
    val baseFootprintH: Int = 1,
    val gridWidth: Int = baseFootprintW,
    val gridHeight: Int = baseFootprintH,
    val tier: Int = 1,
    val customYOffsetDelta: Float = 0f,
    val assetKey: String? = null,
    val secondarySliceAssetKey: String? = null,
    val direction: IsoDirection = IsoDirection.SW,
    val rotationStep: Int = 0,
    val activeRecipeName: String = "Cheeseburger",
    val rawInputBuffer: Int = 0,       // Raw ingredients delivered via FETCH
    val choppedPrepBuffer: Int = 0,    // Prepped items ready for COOK/BREW
    val cookedBufferCount: Int = 0,    // Cooked/Prepped items ready for PLATE
    val outputBufferCount: Int = 0,    // Finished plated dishes ready for SERVE
    val lastCompletedRecipeName: String = "Cheeseburger",
    val ingredientPickupTile: GridCoord = GridCoord(11, 12), // Freezer/Pantry pickup tile
    val seatCoord: GridCoord = GridCoord(13, 17),            // Primary validated chair tile for DINING_TABLE
    val validatedSeatCoords: List<GridCoord> = emptyList(),  // Milestone 9: Up to 1 chair for 1x1 table, up to 2 chairs for 2x1 table
    val occupiedSeatToPatronId: Map<GridCoord, String> = emptyMap(), // Milestone 9: Maps specific chair coord -> seated patronId
    val servedSeatCoords: Set<GridCoord> = emptySet(),       // Milestone 9: Chair coords that currently have a served burger on the table
    val occupiedByPatronId: String? = null,
    val hasServedFoodOnTable: Boolean = false,
    val activeProcessProgress: Float = 0f,
    val activeProcessLabel: String? = null,
    val storedIngredients: Map<CulinaryIngredient, Int> = emptyMap(),
    val stationRole: StationRole = when (category) {
        StationCategory.FREEZER_RACK -> StationRole.STORAGE
        StationCategory.PREP_COUNTER -> StationRole.PREP
        StationCategory.FLAME_STOVE -> StationRole.COOK
        else -> StationRole.NONE
    }
) {
    val storageCategory: StorageCategory?
        get() = StorageCategory.fromAssetKey(assetKey) ?: if (category == StationCategory.FREEZER_RACK) {
            StorageCategory.PERISHABLE_COLD
        } else {
            null
        }

    val maxStorageCapacity: Int
        get() = storageCategory?.defaultMaxCapacity ?: 0

    val currentStoredUnits: Int
        get() = storedIngredients.values.sum()

    val remainingStorageCapacity: Int
        get() = (maxStorageCapacity - currentStoredUnits).coerceAtLeast(0)
    /**
     * Maximum number of adjacent chairs this table can validate:
     * - 1x1 table (`table05`, `table06`): validates up to 4 adjacent chairs
     * - 2x1 / 1x2 table (`table01`..`table04`): validates up to 6 adjacent chairs across its full occupied footprint!
     */
    val maxValidatedChairs: Int
        get() = if (widthInTiles * heightInTiles >= 2) 6 else 4

    /**
     * Milestone 14 Multi-Seating Table Capacity (`table.capacity`):
     * Number of validated adjacent chairs around this table (`validatedSeatCoords.size`).
     */
    val capacity: Int
        get() = validatedSeatCoords.size

    val availableSeatsCount: Int
        get() = (validatedSeatCoords.size - occupiedSeatToPatronId.size).coerceAtLeast(0)

    /**
     * Takes the station's root `(anchorX, anchorY)` and adds `(dx, dy)` from its current [IsoDirection].
     * For 2x1 entities when facing SW (+X), offsets past the 2-tile width so the interaction tile is outside the footprint.
     */
    val widthInTiles: Int
        get() = gridWidth

    val heightInTiles: Int
        get() = gridHeight

    /**
     * Milestone 15.3 Dynamic Multi-Tile Rotation (X/Y Swap):
     * Rotates the entity 90 degrees and swaps its internal grid footprint (2x1 <-> 1x2) if asymmetrical.
     */
    fun rotate90Degrees(): StationFixture {
        val nextDir = direction.next()
        var widthInTiles = gridWidth
        var heightInTiles = gridHeight
        if (widthInTiles != heightInTiles) {
            val temp = widthInTiles
            widthInTiles = heightInTiles
            heightInTiles = temp
        }
        val nextSeatCoord = GridCoord(
            (anchorX + nextDir.dx).coerceIn(0, GridConstants.MAX_GRID_W - 1),
            (anchorY + nextDir.dy).coerceIn(0, GridConstants.MAX_GRID_H - 1)
        )
        return copy(
            direction = nextDir,
            rotationStep = rotationStep + 1,
            baseFootprintW = widthInTiles,
            baseFootprintH = heightInTiles,
            gridWidth = widthInTiles,
            gridHeight = heightInTiles,
            seatCoord = if (category == StationCategory.DINING_TABLE) nextSeatCoord else seatCoord
        )
    }

    fun getInteractionTile(): GridCoord {
        val rawX = when {
            direction.dx > 0 -> anchorX + gridWidth - 1 + direction.dx
            direction.dx < 0 -> anchorX + direction.dx
            else -> anchorX
        }
        val rawY = when {
            direction.dy > 0 -> anchorY + gridHeight - 1 + direction.dy
            direction.dy < 0 -> anchorY + direction.dy
            else -> anchorY
        }
        return GridCoord(
            x = rawX.coerceIn(0, GridConstants.MAX_GRID_W - 1),
            y = rawY.coerceIn(0, GridConstants.MAX_GRID_H - 1)
        )
    }

    val environmentAssetCategory: EnvironmentAssetCategory
        get() = when (category) {
            StationCategory.DINING_TABLE -> EnvironmentAssetCategory.Table
            else -> EnvironmentAssetCategory.Appliance
        }

    val tierSpec: StationTierSpec
        get() = StationTierSpec.forTier(tier, baseFootprintW, baseFootprintH)

    val maxInputCapacity: Int
        get() = tierSpec.bufferCapacity * 2

    val maxOutputCapacity: Int
        get() = tierSpec.bufferCapacity * 2

    val inputBufferCount: Int
        get() = rawInputBuffer + choppedPrepBuffer
}

/**
 * Active Monster Girl Staff Member (`StaffEntity`) on the Isometric Grid (up to 48 max capacity).
 * Milestone 16.4 Section 1: Stamina, maxStamina, staminaRegen, and Break/Rest states completely purged.
 * Workers execute tasks continuously for the entire duration of their scheduled shift.
 */
@Immutable
data class StaffGridToken(
    val id: String,
    val name: String,
    val species: MonsterGirlSpecies,
    val gridX: Int,
    val gridY: Int,
    val renderX: Float = gridX.toFloat(),
    val renderY: Float = gridY.toFloat(),
    val isOwner: Boolean = false,
    val skillLevel: Int = 1,
    val skillXp: Float = 0f,
    val xpGainMultiplier: Float = if (isOwner) 0.5f else 1.0f,
    val role: StaffRole = StaffRole.ANY,
    val morale: Float = 100f,
    val cookingSkill: Int = species.baseCookingSkill,
    val serviceSkill: Int = species.baseServiceSkill,
    val hourlyWage: Int = if (isOwner) 0 else species.effectiveBaseHourlyWage,
    val expectedWage: Int = if (isOwner) 0 else hourlyWage,
    val hiredAtInGameMinutes: Int = 6 * 60,
    val pathWaypoints: List<GridCoord> = emptyList(),
    val isMoving: Boolean = false,
    val isSqueezing: Boolean = false,
    val squeezeTimerSec: Float = 0f,
    val lastPathCost: Int = 0,
    val currentRoleLabel: String,
    val weeklySchedule: WeeklySchedule = WeeklySchedule.defaultFullWeek(),
    val pendingNextWeekSchedule: WeeklySchedule? = null,
    val isScheduleLocked: Boolean = false,
    val accruedPtoHours: Float = 0f,
    val weeklyHoursWorked: Int = 0,
    val approvedDayOffDates: Set<String> = emptySet(),
    val isTerminatedWalkingOff: Boolean = false,
    val isSpawnedOnGrid: Boolean = true,
    val lastClockInShiftKey: String = "",
    val calledOutShiftKey: String = "",
    val activeCoverageShiftBlock: ShiftBlock? = null,
    val isTempWorker: Boolean = false,
    val shiftTipsEarned: Int = 0,
    val weeklyTipsEarned: Int = 0,
    val moralePercent: Int = morale.roundToInt(),
    val aiState: AgentAiState = AgentAiState.IDLE,
    val activeTaskId: String? = null,
    val activeTaskType: BlackboardTaskType? = null,
    val carriedItemLabel: String? = null,
    val carriedQuantity: Int = 0,
    val taskProgress: Float = 0f,
    val taskTotalDurationSec: Float = 1f,
    val taskElapsedSec: Float = 0f,
    val manualOverrideCooldownSec: Float = 0f,
    val cookingSkillXp: Float = 0f,
    val serviceSkillXp: Float = 0f,
    val dailyHoursWorked: Float = 0f,
    val dailyTasksCompleted: Int = 0
) {
    /**
     * Milestone 17.2 Section 2 — Skill Gain Nerf (Hard-Capped at 0.1 per In-Game Day):
     * Hard-caps worker skill progression to a maximum of `0.1f` per in-game day so that
     * scaling from 50 to 99 skill takes approximately 1 full in-game year (~365–490 days).
     */
    fun applyDailySkillProgression(
        hoursWorked: Float = dailyHoursWorked,
        tasksCompleted: Int = dailyTasksCompleted
    ): StaffGridToken {
        val effectiveHours = hoursWorked.coerceIn(0f, 16f)
        if (effectiveHours <= 0f && tasksCompleted <= 0) {
            return copy(dailyHoursWorked = 0f, dailyTasksCompleted = 0)
        }

        val rawDailyProgress = ((effectiveHours / 8f) * 0.06f + (tasksCompleted.coerceAtLeast(0) * 0.01f)) * xpGainMultiplier
        val cappedDailyGain = rawDailyProgress.coerceIn(0.02f, 0.10f)

        val cookGain = if (isOwner || role == StaffRole.BOH_COOK || role == StaffRole.GENERAL_MANAGER) {
            cappedDailyGain
        } else {
            (cappedDailyGain * 0.25f).coerceAtMost(0.10f)
        }
        val serveGain = if (isOwner || role == StaffRole.FOH_SERVER || role == StaffRole.GENERAL_MANAGER) {
            cappedDailyGain
        } else {
            (cappedDailyGain * 0.25f).coerceAtMost(0.10f)
        }

        val totalCookXp = cookingSkillXp + cookGain
        val totalServeXp = serviceSkillXp + serveGain

        val cookPointsGained = totalCookXp.toInt().coerceAtMost(1)
        val servePointsGained = totalServeXp.toInt().coerceAtMost(1)

        val remCookXp = (totalCookXp - cookPointsGained.toFloat()).coerceAtLeast(0f)
        val remServeXp = (totalServeXp - servePointsGained.toFloat()).coerceAtLeast(0f)

        val nextCookSkill = (cookingSkill + cookPointsGained).coerceIn(1, 99)
        val nextServeSkill = (serviceSkill + servePointsGained).coerceIn(1, 99)

        val totalLevelXp = skillXp + (cappedDailyGain * 10f)
        val levelsGained = (totalLevelXp / 100f).toInt()

        return copy(
            cookingSkill = nextCookSkill,
            serviceSkill = nextServeSkill,
            cookingSkillXp = remCookXp,
            serviceSkillXp = remServeXp,
            skillLevel = skillLevel + levelsGained,
            skillXp = totalLevelXp % 100f,
            dailyHoursWorked = 0f,
            dailyTasksCompleted = 0
        )
    }

    /**
     * Milestone 18.7 Section 3 — General Manager Role & Promotion Eligibility:
     * A worker can only be promoted to GM if ALL of their individual skills are at least 85.
     * GMs do not receive an hourly wage; instead they receive 10% of the restaurant's weekly Net Profit.
     */
    val isGeneralManager: Boolean
        get() = !isOwner && role == StaffRole.GENERAL_MANAGER

    val canPromoteToGeneralManager: Boolean
        get() = !isOwner && cookingSkill >= 85 && serviceSkill >= 85

    /**
     * Milestone 15.7 Section 5 — Tipped Wage Mechanics:
     * Servers (`FOH_SERVER`) earn a lower base tipped hourly wage (`$3/hr` or 40% of standard wage,
     * subsidized by customer tips). If `tippedBaseHourlyWage * hoursWorked + tipsEarned` falls below
     * `hourlyWage * hoursWorked`, the restaurant pays the difference during payroll calculation!
     */
    val isTippedServer: Boolean
        get() = !isOwner && role == StaffRole.FOH_SERVER

    val tippedBaseHourlyWage: Int
        get() = when {
            isOwner || role == StaffRole.GENERAL_MANAGER -> 0
            role == StaffRole.FOH_SERVER -> maxOf(3, (hourlyWage * 0.4f).roundToInt())
            else -> hourlyWage
        }
    val currentLogicalCoord: GridCoord
        get() = GridCoord(renderX.roundToInt(), renderY.roundToInt())
}

typealias StaffEntity = StaffGridToken

/**
 * Milestone 15.1 Section 2 — Core Scheduling Data Structures:
 * Represents a single contiguous shift block within a day, where [startTime] and [endTime]
 * are 24-hour clock integers (e.g., `ShiftBlock(startTime = 6, endTime = 12)`).
 */
@Immutable
data class ShiftBlock(
    val startTime: Int,
    val endTime: Int
) {
    val durationHours: Int
        get() = (endTime - startTime).coerceAtLeast(0)

    val formattedLabel: String
        get() = "%02d:00–%02d:00".format(startTime, endTime)
}

/**
 * Milestone 15.1 Section 2 — Weekly Schedule Data Structure:
 * Wraps a `Map<DayOfWeek, List<ShiftBlock>>` supporting single shifts or split shifts
 * (e.g., `listOf(ShiftBlock(6, 12), ShiftBlock(17, 22))`) across Monday–Sunday.
 */
@Immutable
data class WeeklySchedule(
    val schedule: Map<DayOfWeek, List<ShiftBlock>> = defaultScheduleMap()
) {
    fun shiftsForDay(day: DayOfWeek): List<ShiftBlock> =
        schedule[day].orEmpty()

    fun isScheduledAtHour(day: DayOfWeek, hourOfDay: Int): Boolean =
        shiftsForDay(day).any { block -> hourOfDay in block.startTime until block.endTime }

    companion object {
        fun defaultScheduleMap(): Map<DayOfWeek, List<ShiftBlock>> =
            DayOfWeekCalendar.entries.associateWith {
                listOf(ShiftBlock(startTime = 6, endTime = 22))
            }

        fun defaultFullWeek(): WeeklySchedule =
            WeeklySchedule(defaultScheduleMap())

        fun splitShiftExample(): WeeklySchedule =
            WeeklySchedule(
                DayOfWeekCalendar.entries.associateWith {
                    listOf(
                        ShiftBlock(startTime = 6, endTime = 12),
                        ShiftBlock(startTime = 17, endTime = 22)
                    )
                }
            )
    }
}

/**
 * Milestone 10 Individual Staff Wage Payout Line for the End-of-Day Shift Summary.
 */
@Immutable
data class StaffWagePayoutLine(
    val staffId: String,
    val name: String,
    val speciesName: String,
    val expectedWage: Int,
    val hoursWorked: Int,
    val totalWage: Int,
    val isTippedServer: Boolean = false,
    val baseTippedHourlyWage: Int = expectedWage,
    val tipsEarned: Int = 0,
    val employerMakeupPay: Int = 0
)

/**
 * Milestone 15.6 Section 2, 3 & 4 — Base Environment Terrain Types:
 * - [GRASS]: Default terrain for all tiles outside the restaurant's unlocked footprint (and outside road/sidewalk).
 * - [ROAD]: 4-tile wide strip (2 southbound lanes + 2 northbound lanes) with moving `CarEntity` traffic.
 * - [SIDEWALK]: 2-tile wide strip between the `ROAD` and the `RESTAURANT` / `GRASS` with `AmbientPedestrian` foot traffic.
 * - [RESTAURANT]: Unlocked interior tiles rendered with the active `floorTextureResId`.
 */
enum class TileTerrainType {
    GRASS,
    ROAD,
    SIDEWALK,
    RESTAURANT
}

/**
 * Milestone 15.6 Section 3 — 4-Lane Road Animated Car Entity (`CarEntity`):
 * Spawns at the edges of the 4 road lanes (`laneIndex` 0..3), moves via linear interpolation (`lerp`)
 * along the isometric road axis (`startX, startY` -> `endX, endY`), and despawns upon leaving the grid.
 */
@Immutable
data class CarEntity(
    val id: String,
    val laneIndex: Int, // 0, 1 = Southbound (+Y); 2, 3 = Northbound (-Y)
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val progress: Float = 0f,
    val speedTilesPerSec: Float = 5.2f,
    val isSouthbound: Boolean = laneIndex < 2,
    val movingSouth: Boolean = isSouthbound,
    val bodyColorHex: Long = 0xFFE53935,
    val roofColorHex: Long = 0xFFFFCDD2,
    val accentColorHex: Long = 0xFF90CAF9
) {
    val currentX: Float
        get() = startX + (endX - startX) * progress.coerceIn(0f, 1f)

    val currentY: Float
        get() = startY + (endY - startY) * progress.coerceIn(0f, 1f)
}

/**
 * Milestone 15.6 Section 4 — Sidewalk Ambient Foot Traffic (`AmbientPedestrian`):
 * Spawns randomly at the ends of the 2-tile wide `SIDEWALK` strip, moves straight down/up the sidewalk
 * via `lerp` (`startX, startY` -> `endX, endY`), and despawns at the opposite end without interacting with the restaurant.
 */
@Immutable
data class AmbientPedestrian(
    val id: String,
    val sidewalkLaneOffset: Int = 0,
    val paletteVariant: Int = 0,
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val progress: Float = 0f,
    val speedTilesPerSec: Float = 1.95f,
    val shirtColorHex: Long = 0xFF42A5F5L,
    val hairColorHex: Long = 0xFF4E342EL,
    val isSouthbound: Boolean = true,
    val movingSouth: Boolean = isSouthbound
) {
    val currentX: Float
        get() = startX + (endX - startX) * progress.coerceIn(0f, 1f)

    val currentY: Float
        get() = startY + (endY - startY) * progress.coerceIn(0f, 1f)
}

/**
 * Single Tile State inside the canonical 40x40 (1,600-cell) venue grid.
 * Milestone 14.75 Door Pathfinding Patch & Milestone 15.6 Base Environment Overhaul:
 * - [terrainType] distinguishes `GRASS`, `ROAD`, `SIDEWALK`, and `RESTAURANT` tiles so there is no empty black space.
 * - [isPassableDoor] marks any tile containing a passable `DOOR` (`STRUCTURE` with `isPassable = true`)
 *   or a designated perimeter doorway (`isNorthDoorway` / `isWestDoorway`).
 * - [pathfindingMovementPenalty] is strictly `0` for `DOOR` tiles (treated identical to a flat, empty floor tile).
 */
@Immutable
data class GridTileCell(
    val x: Int,
    val y: Int,
    val isUnlocked: Boolean = false,
    val terrainType: TileTerrainType = TileTerrainType.GRASS,
    val isExteriorSidewalk: Boolean = false,
    val isExteriorStreet: Boolean = false,
    val zoneType: RoomZoneType = RoomZoneType.DINING_HALL,
    @DrawableRes val floorTextureResId: Int = R.drawable.floor_wood_1,
    val floorQualityLevel: Int = 1,
    val hasNorthWall: Boolean = false,
    val hasWestWall: Boolean = false,
    val isNorthDoorway: Boolean = false,
    val isWestDoorway: Boolean = false,
    val isPassableDoor: Boolean = false,
    val pathfindingMovementPenalty: Int = 0,
    val stationId: String? = null,
    val isBlockedByProp: Boolean = false
) {
    val flatIndex: Int get() = GridConstants.toFlatIndex(x, y)
    val parcelX: Int get() = x / GridConstants.PARCEL_SIZE
    val parcelY: Int get() = y / GridConstants.PARCEL_SIZE
    val isAnyDoorway: Boolean get() = isPassableDoor || isNorthDoorway || isWestDoorway
    val isObstacleBlocked: Boolean get() = !isPassableDoor && (stationId != null || isBlockedByProp)
    val isExteriorTile: Boolean get() = isExteriorSidewalk || isExteriorStreet || terrainType != TileTerrainType.RESTAURANT
}

typealias GridTile = GridTileCell

@Immutable
data class ActiveGridBounds(
    val minX: Int,
    val maxX: Int,
    val minY: Int,
    val maxY: Int,
    val unlockedTileCount: Int
) {
    val activeWidth: Int get() = (maxX - minX + 1).coerceAtLeast(0)
    val activeHeight: Int get() = (maxY - minY + 1).coerceAtLeast(0)
    val dimensionLabel: String get() = "${activeWidth}x${activeHeight}"
}

@Immutable
data class LandParcelState(
    val parcelX: Int,
    val parcelY: Int,
    val isUnlocked: Boolean,
    val isAdjacentToUnlocked: Boolean,
    val unlockCost: Int
) {
    val startTileX: Int get() = parcelX * GridConstants.PARCEL_SIZE
    val startTileY: Int get() = parcelY * GridConstants.PARCEL_SIZE
    val label: String get() = "Lot (${parcelX + 1},${parcelY + 1})"
}

/**
 * Milestone 14.8 & 14.85 — The 7-Day Calendar Engine, Week 1 Static Curve & Weekend Traffic Multipliers:
 * - Day 1 explicitly starts as `MONDAY`.
 * - Uses modulo math `(currentDay - 1) % 7` to determine the current day:
 *   `0=Mon, 1=Tue, 2=Wed, 3=Thu, 4=Fri, 5=Sat, 6=Sun`.
 * - **Week 1 (Days 1–7) Static Curve**:
 *   Mon (`0.3x`), Tue (`0.4x`), Wed (`0.5x`), Thu (`0.7x`), Fri (`1.0x`), Sat (`1.5x`), Sun (`0.8x`).
 * - **Week 2+ (Day 8+)**:
 *   Day's base multiplier + random float (`-0.2f` to `+0.4f`).
 */
enum class DayOfWeekCalendar(
    val moduloIndex: Int,
    val displayName: String,
    val shortName: String,
    val trafficMultiplier: Float,
    val week1StaticMultiplier: Float
) {
    MONDAY(0, "Monday", "Mon", 0.8f, 0.3f),
    TUESDAY(1, "Tuesday", "Tue", 0.8f, 0.4f),
    WEDNESDAY(2, "Wednesday", "Wed", 0.8f, 0.5f),
    THURSDAY(3, "Thursday", "Thu", 1.0f, 0.7f),
    FRIDAY(4, "Friday", "Fri", 1.5f, 1.0f),
    SATURDAY(5, "Saturday", "Sat", 2.0f, 1.5f),
    SUNDAY(6, "Sunday", "Sun", 1.3f, 0.8f);

    fun baseTrafficMultiplierForDay(currentDay: Int): Float =
        if (currentDay <= 7) week1StaticMultiplier else trafficMultiplier

    companion object {
        fun fromDayNumber(currentDay: Int): DayOfWeekCalendar {
            val idx = ((currentDay.coerceAtLeast(1) - 1) % 7 + 7) % 7
            return entries[idx]
        }
    }
}

typealias DayOfWeek = DayOfWeekCalendar

/**
 * Milestone 15.1 Section 1 — The Macro-Calendar Engine:
 * Tracks `CurrentYear` (starts at Year 1) and `CurrentMonth` (starts at August).
 * Day 1 of the game is explicitly Monday, August 1st, Year 1 (`"Mon, Aug 1 • YR 1"`).
 */
enum class CalendarMonth(
    val monthNumber: Int,
    val displayName: String,
    val shortName: String,
    val daysInMonth: Int
) {
    JANUARY(1, "January", "Jan", 31),
    FEBRUARY(2, "February", "Feb", 28),
    MARCH(3, "March", "Mar", 31),
    APRIL(4, "April", "Apr", 30),
    MAY(5, "May", "May", 31),
    JUNE(6, "June", "Jun", 30),
    JULY(7, "July", "Jul", 31),
    AUGUST(8, "August", "Aug", 31),
    SEPTEMBER(9, "September", "Sep", 30),
    OCTOBER(10, "October", "Oct", 31),
    NOVEMBER(11, "November", "Nov", 30),
    DECEMBER(12, "December", "Dec", 31);

    fun nextMonth(): CalendarMonth = entries[(ordinal + 1) % entries.size]

    companion object {
        fun resolveDateFromDayNumber(dayNumber: Int): MacroCalendarDate {
            var remainingDays = (dayNumber.coerceAtLeast(1) - 1)
            var year = 1
            var month = AUGUST
            while (remainingDays >= month.daysInMonth) {
                remainingDays -= month.daysInMonth
                val next = month.nextMonth()
                if (next == AUGUST) {
                    year += 1
                }
                month = next
            }
            val dayOfMonth = remainingDays + 1
            val dayOfWeek = DayOfWeekCalendar.fromDayNumber(dayNumber)
            return MacroCalendarDate(
                currentYear = year,
                currentMonth = month,
                dayOfMonth = dayOfMonth,
                dayOfWeek = dayOfWeek
            )
        }
    }
}

@Immutable
data class MacroCalendarDate(
    val currentYear: Int = 1,
    val currentMonth: CalendarMonth = CalendarMonth.AUGUST,
    val dayOfMonth: Int = 1,
    val dayOfWeek: DayOfWeekCalendar = DayOfWeekCalendar.MONDAY
) {
    val season: Season
        get() = Season.fromDate(currentMonth, dayOfMonth)

    val formattedHudDate: String
        get() = "${dayOfWeek.shortName}, ${currentMonth.shortName} $dayOfMonth • YR $currentYear"

    val formattedFullDate: String
        get() = "${dayOfWeek.displayName}, ${currentMonth.displayName} $dayOfMonth, Year $currentYear"
}

/**
 * Milestone 17.0 Section 1 — The 4 Seasons:
 * - Spring: Late Mar–Early May (Mar 20 – May 14)
 * - Summer: Mid May–Early Sep (May 15 – Sep 14)
 * - Fall: Mid Sep–Late Nov (Sep 15 – Nov 20)
 * - Winter: Mid Nov–Early Mar (Nov 21 – Mar 19)
 */
enum class Season(val displayName: String, val badgeHex: Long) {
    SPRING("Spring", 0xFF6FCF97),
    SUMMER("Summer", 0xFFF2C94C),
    FALL("Fall", 0xFFF2994A),
    WINTER("Winter", 0xFF56CCF2);

    companion object {
        fun fromDate(month: CalendarMonth, dayOfMonth: Int): Season {
            return when (month) {
                CalendarMonth.JANUARY, CalendarMonth.FEBRUARY -> WINTER
                CalendarMonth.MARCH -> if (dayOfMonth >= 20) SPRING else WINTER
                CalendarMonth.APRIL -> SPRING
                CalendarMonth.MAY -> if (dayOfMonth <= 14) SPRING else SUMMER
                CalendarMonth.JUNE, CalendarMonth.JULY, CalendarMonth.AUGUST -> SUMMER
                CalendarMonth.SEPTEMBER -> if (dayOfMonth <= 14) SUMMER else FALL
                CalendarMonth.OCTOBER -> FALL
                CalendarMonth.NOVEMBER -> if (dayOfMonth <= 20) FALL else WINTER
                CalendarMonth.DECEMBER -> WINTER
            }
        }
    }
}

/**
 * Milestone 17.0 Section 2 — The 32 Weather Events Catalog (8 Per Season):
 */
enum class WeatherEvent(
    val eventNumber: Int,
    val displayName: String,
    val season: Season,
    val trafficModifier: Float,
    val biasedCategories: Set<RecipeCategory> = emptySet(),
    val biasedRecipeIds: Set<String> = emptySet(),
    val recipeWeightMultiplier: Float = 1.0f,
    val specialEffectNote: String = ""
) {
    // SPRING (1..8)
    LIGHT_RAIN(1, "Light Rain", Season.SPRING, -0.1f),
    SPRING_BREEZE(
        2,
        "Spring Breeze",
        Season.SPRING,
        +0.1f,
        biasedCategories = setOf(RecipeCategory.SALADS),
        recipeWeightMultiplier = 1.5f,
        specialEffectNote = "Salads +50%"
    ),
    POLLEN_BLOOM(3, "Pollen Bloom", Season.SPRING, -0.2f),
    THUNDERSTORM(4, "Thunderstorm", Season.SPRING, -0.4f),
    PERFECT_SPRING_DAY(5, "Perfect Spring Day", Season.SPRING, +0.3f),
    MORNING_FOG(6, "Morning Fog", Season.SPRING, -0.1f),
    FLASH_FLOOD_WARNING(7, "Flash Flood Warning", Season.SPRING, -0.7f),
    SPRING_HAIL(8, "Spring Hail", Season.SPRING, -0.3f),

    // SUMMER (9..16)
    HEATWAVE(
        9,
        "Heatwave",
        Season.SUMMER,
        -0.2f,
        biasedCategories = setOf(RecipeCategory.BEVERAGES),
        biasedRecipeIds = setOf("tap_water", "craft_cola", "ice_cream_sundae"),
        recipeWeightMultiplier = 2.0f,
        specialEffectNote = "Cold Drinks/Ice Cream +100%"
    ),
    SUMMER_STORM(10, "Summer Storm", Season.SUMMER, -0.3f),
    CLEAR_AND_SUNNY(11, "Clear & Sunny", Season.SUMMER, +0.2f),
    HUMID_AND_MUGGY(12, "Humid & Muggy", Season.SUMMER, -0.1f),
    COOL_SUMMER_NIGHT(
        13,
        "Cool Summer Night",
        Season.SUMMER,
        +0.3f,
        biasedCategories = setOf(RecipeCategory.BURGERS_SANDWICHES),
        recipeWeightMultiplier = 1.5f,
        specialEffectNote = "Burgers +50%"
    ),
    DRY_SPELL(14, "Dry Spell", Season.SUMMER, +0.1f),
    SUNSHOWER(15, "Sunshower", Season.SUMMER, 0.0f),
    TROPICAL_DEPRESSION(16, "Tropical Depression", Season.SUMMER, -0.5f),

    // FALL (17..24)
    CRISP_AUTUMN_BREEZE(
        17,
        "Crisp Autumn Breeze",
        Season.FALL,
        +0.2f,
        biasedCategories = setOf(RecipeCategory.SOUPS),
        recipeWeightMultiplier = 1.5f,
        specialEffectNote = "Hot Soups +50%"
    ),
    HEAVY_RAIN(18, "Heavy Rain", Season.FALL, -0.3f),
    EARLY_FROST(19, "Early Frost", Season.FALL, -0.1f),
    OVERCAST_GLOOMY(20, "Overcast/Gloomy", Season.FALL, -0.1f),
    PERFECT_FALL_AFTERNOON(21, "Perfect Fall Afternoon", Season.FALL, +0.3f),
    INDIAN_SUMMER(22, "Indian Summer", Season.FALL, +0.2f),
    HIGH_WINDS(23, "High Winds", Season.FALL, -0.2f),
    DENSE_AUTUMN_FOG(24, "Dense Autumn Fog", Season.FALL, -0.3f),

    // WINTER (25..32)
    LIGHT_SNOW(
        25,
        "Light Snow",
        Season.WINTER,
        +0.1f,
        biasedCategories = setOf(RecipeCategory.SOUPS),
        biasedRecipeIds = setOf("double_espresso", "tomato_basil_soup", "french_onion_soup", "clam_chowder"),
        recipeWeightMultiplier = 2.0f,
        specialEffectNote = "Coffee/Hot Soup +100%"
    ),
    BLIZZARD(26, "Blizzard", Season.WINTER, -0.6f),
    FREEZING_RAIN(27, "Freezing Rain", Season.WINTER, -0.4f),
    BITTER_COLD(28, "Bitter Cold", Season.WINTER, -0.2f),
    WINTER_WONDERLAND(29, "Winter Wonderland", Season.WINTER, +0.2f),
    WHITEOUT_CONDITIONS(30, "Whiteout Conditions", Season.WINTER, -0.8f),
    SLEET_STORM(31, "Sleet Storm", Season.WINTER, -0.5f),
    CRISP_WINTER_MORNING(32, "Crisp Winter Morning", Season.WINTER, +0.1f);

    val directionArrow: String
        get() = when {
            trafficModifier > 0f -> "↑"
            trafficModifier < 0f -> "↓"
            else -> "•"
        }

    val formattedModifierText: String
        get() = "%+.1fx".format(trafficModifier)

    val hudBadgeText: String
        get() = "$displayName $directionArrow (${formattedModifierText})"

    val recipeEffectsLabel: String
        get() = specialEffectNote.ifBlank { "Standard Menu Demand" }

    fun matchesRecipeBias(recipe: Recipe): Boolean =
        recipe.category in biasedCategories || recipe.id in biasedRecipeIds

    companion object {
        fun forSeason(season: Season): List<WeatherEvent> =
            entries.filter { it.season == season }
    }
}

/**
 * Milestone 17.0 Sections 3 & 4 — 100% Guaranteed Area Events (1–9) & RNG Area Events Catalog (10–34):
 */
enum class AreaEvent(
    val eventNumber: Int,
    val displayName: String,
    val trafficModifier: Float,
    val isGuaranteedCalendarEvent: Boolean,
    val isStoreClosedHoliday: Boolean = false,
    val seasonFilter: Season? = null,
    val biasedCategories: Set<RecipeCategory> = emptySet(),
    val biasedRecipeIds: Set<String> = emptySet(),
    val recipeWeightMultiplier: Float = 1.0f,
    val prepDurationMultiplier: Float = 1.0f,
    val specialEffectNote: String = ""
) {
    // ====================================================================
    // 100% GUARANTEED AREA EVENTS (1..9)
    // ====================================================================
    // STORE CLOSED (No Work): 1..3
    THANKSGIVING(
        1,
        "Thanksgiving",
        0.0f,
        isGuaranteedCalendarEvent = true,
        isStoreClosedHoliday = true,
        specialEffectNote = "Store Closed (Federal Holiday)"
    ),
    CHRISTMAS_DAY(
        2,
        "Christmas Day",
        0.0f,
        isGuaranteedCalendarEvent = true,
        isStoreClosedHoliday = true,
        specialEffectNote = "Store Closed (Federal Holiday)"
    ),
    NEW_YEARS_DAY(
        3,
        "New Year's Day",
        0.0f,
        isGuaranteedCalendarEvent = true,
        isStoreClosedHoliday = true,
        specialEffectNote = "Store Closed (Federal Holiday)"
    ),

    // STORE OPEN (Guaranteed Traffic Impacts): 4..9
    VALENTINES_DAY(
        4,
        "Valentine's Day",
        +0.3f,
        isGuaranteedCalendarEvent = true,
        biasedCategories = setOf(RecipeCategory.STEAKHOUSE_MAINS, RecipeCategory.DESSERTS),
        biasedRecipeIds = setOf("ribeye_steak", "filet_mignon", "chocolate_lava_cake", "new_york_cheesecake"),
        recipeWeightMultiplier = 2.0f,
        specialEffectNote = "+Steaks/Wine"
    ),
    ST_PATRICKS_DAY(
        5,
        "St. Patrick's Day",
        +0.6f,
        isGuaranteedCalendarEvent = true
    ),
    FOURTH_OF_JULY_PARADE(
        6,
        "Fourth of July Parade",
        +0.8f,
        isGuaranteedCalendarEvent = true
    ),
    HALLOWEEN(
        7,
        "Halloween",
        +0.4f,
        isGuaranteedCalendarEvent = true
    ),
    SUPER_BOWL_SUNDAY(
        8,
        "Super Bowl Sunday",
        +0.5f,
        isGuaranteedCalendarEvent = true,
        biasedCategories = setOf(RecipeCategory.SIDES_APPETIZERS),
        biasedRecipeIds = setOf("loaded_nachos", "crispy_chicken_sandwich", "mozzarella_sticks", "onion_rings"),
        recipeWeightMultiplier = 2.0f,
        specialEffectNote = "+Nachos/Wings"
    ),
    NEW_YEARS_EVE(
        9,
        "New Year's Eve",
        +0.7f,
        isGuaranteedCalendarEvent = true
    ),

    // ====================================================================
    // RNG AREA EVENTS CATALOG (25 Total: 10..34)
    // ====================================================================
    // Year-Round (10): 10..19
    LOCAL_CONCERT(10, "Local Concert", +0.5f, isGuaranteedCalendarEvent = false, seasonFilter = null),
    FACTORY_SHIFT_CHANGE(11, "Factory Shift Change", +0.3f, isGuaranteedCalendarEvent = false, seasonFilter = null),
    TRAFFIC_JAM(12, "Traffic Jam", -0.6f, isGuaranteedCalendarEvent = false, seasonFilter = null),
    RIVAL_PROMO(13, "Rival Promo", -0.3f, isGuaranteedCalendarEvent = false, seasonFilter = null),
    HEALTH_INSPECTOR_RUMORS(14, "Health Inspector Rumors", -0.2f, isGuaranteedCalendarEvent = false, seasonFilter = null),
    FOOD_BLOGGER_VISIT(15, "Food Blogger Visit", +0.8f, isGuaranteedCalendarEvent = false, seasonFilter = null),
    POWER_OUTAGE(16, "Power Outage", -1.0f, isGuaranteedCalendarEvent = false, seasonFilter = null),
    LOCAL_MARATHON(
        17,
        "Local Marathon",
        -0.2f,
        isGuaranteedCalendarEvent = false,
        seasonFilter = null,
        biasedCategories = setOf(RecipeCategory.SALADS),
        biasedRecipeIds = setOf("tap_water", "house_salad", "caesar_salad", "cobb_salad"),
        recipeWeightMultiplier = 2.0f,
        specialEffectNote = "+Water/Salads"
    ),
    VIP_POLITICIAN_VISIT(
        18,
        "VIP Politician Visit",
        +0.4f,
        isGuaranteedCalendarEvent = false,
        seasonFilter = null,
        prepDurationMultiplier = 1.25f,
        specialEffectNote = "-Prep Speed"
    ),
    DOWNTOWN_BLOCK_PARTY(19, "Downtown Block Party", +0.6f, isGuaranteedCalendarEvent = false, seasonFilter = null),

    // Spring (4): 20..23
    HIGH_SCHOOL_GRADUATION(20, "High School Graduation", +0.7f, isGuaranteedCalendarEvent = false, seasonFilter = Season.SPRING),
    SPRING_FESTIVAL(21, "Spring Festival", +0.4f, isGuaranteedCalendarEvent = false, seasonFilter = Season.SPRING),
    FARMERS_MARKET(22, "Farmers Market", -0.2f, isGuaranteedCalendarEvent = false, seasonFilter = Season.SPRING),
    BASEBALL_OPENING_DAY(23, "Baseball Opening Day", +0.5f, isGuaranteedCalendarEvent = false, seasonFilter = Season.SPRING),

    // Summer (4): 24..27
    SUMMER_CONCERT(24, "Summer Concert", +0.5f, isGuaranteedCalendarEvent = false, seasonFilter = Season.SUMMER),
    COUNTY_FAIR(25, "County Fair", -0.5f, isGuaranteedCalendarEvent = false, seasonFilter = Season.SUMMER),
    TOURIST_BUS_BREAKDOWN(26, "Tourist Bus Breakdown", +1.0f, isGuaranteedCalendarEvent = false, seasonFilter = Season.SUMMER),
    LAKE_BEACH_DAY_RUSH(27, "Lake/Beach Day Rush", -0.4f, isGuaranteedCalendarEvent = false, seasonFilter = Season.SUMMER),

    // Fall (4): 28..31
    FRIDAY_NIGHT_FOOTBALL(28, "Friday Night Football", +0.6f, isGuaranteedCalendarEvent = false, seasonFilter = Season.FALL),
    HARVEST_FESTIVAL(29, "Harvest Festival", -0.3f, isGuaranteedCalendarEvent = false, seasonFilter = Season.FALL),
    BACK_TO_SCHOOL_NIGHT(30, "Back to School Night", -0.4f, isGuaranteedCalendarEvent = false, seasonFilter = Season.FALL),
    ELECTION_DAY(31, "Election Day", -0.2f, isGuaranteedCalendarEvent = false, seasonFilter = Season.FALL),

    // Winter (3): 32..34
    HOLIDAY_SHOPPING_RUSH(32, "Holiday Shopping Rush", +0.6f, isGuaranteedCalendarEvent = false, seasonFilter = Season.WINTER),
    TREE_LIGHTING(33, "Tree Lighting", +0.4f, isGuaranteedCalendarEvent = false, seasonFilter = Season.WINTER),
    WINTER_CARNIVAL(34, "Winter Carnival", +0.3f, isGuaranteedCalendarEvent = false, seasonFilter = Season.WINTER);

    val directionArrow: String
        get() = when {
            isStoreClosedHoliday -> "🔒"
            trafficModifier > 0f -> "↑"
            trafficModifier < 0f -> "↓"
            else -> "•"
        }

    val formattedModifierText: String
        get() = if (isStoreClosedHoliday) "CLOSED" else "%+.1fx".format(trafficModifier)

    val hudBadgeText: String
        get() = "$displayName $directionArrow (${formattedModifierText})"

    val activeHoursLabel: String
        get() = when {
            isStoreClosedHoliday -> "All Day (Closed)"
            this in setOf(
                LOCAL_CONCERT,
                SUMMER_CONCERT,
                FRIDAY_NIGHT_FOOTBALL,
                TREE_LIGHTING,
                HALLOWEEN,
                NEW_YEARS_EVE,
                VALENTINES_DAY,
                BACK_TO_SCHOOL_NIGHT,
                DOWNTOWN_BLOCK_PARTY
            ) -> "18:00 - 22:00"
            else -> "08:00 - 22:00"
        }

    val occurrenceLabel: String
        get() = when (this) {
            THANKSGIVING -> "Fixed (Late Nov)"
            CHRISTMAS_DAY -> "Fixed (Dec 25)"
            NEW_YEARS_DAY -> "Fixed (Jan 1)"
            VALENTINES_DAY -> "Fixed (Feb 14)"
            ST_PATRICKS_DAY -> "Fixed (Mar 17)"
            FOURTH_OF_JULY_PARADE -> "Fixed (Jul 4)"
            HALLOWEEN -> "Fixed (Oct 31)"
            SUPER_BOWL_SUNDAY -> "Fixed (Early Feb)"
            NEW_YEARS_EVE -> "Fixed (Dec 31)"
            else -> if (seasonFilter != null) "${seasonFilter.displayName} Season" else "Year-Round"
        }

    val specialEffectsLabel: String
        get() = specialEffectNote.ifBlank { "Standard Service" }

    fun matchesRecipeBias(recipe: Recipe): Boolean =
        recipe.category in biasedCategories || recipe.id in biasedRecipeIds

    companion object {
        val rngCatalog: List<AreaEvent>
            get() = entries.filter { !it.isGuaranteedCalendarEvent }

        fun rngCandidatesForSeason(season: Season): List<AreaEvent> =
            entries.filter { !it.isGuaranteedCalendarEvent && (it.seasonFilter == null || it.seasonFilter == season) }

        /**
         * Milestone 17.0 Section 1 & 3 — Guaranteed Calendar Engine:
         * Evaluates fixed calendar dates (and late-Nov Thanksgiving / early-Feb Super Bowl Sunday)
         * and returns a 100% guaranteed AreaEvent that overrides the weekly RNG.
         */
        fun resolveGuaranteedCalendarEvent(date: MacroCalendarDate): AreaEvent? {
            return when {
                // 1. Thanksgiving: Late Nov (4th Thursday of November: day 22..28 on Thursday)
                date.currentMonth == CalendarMonth.NOVEMBER &&
                    date.dayOfWeek == DayOfWeekCalendar.THURSDAY &&
                    date.dayOfMonth in 22..28 -> THANKSGIVING

                // 2. Christmas Day: Dec 25 (Store Closed)
                date.currentMonth == CalendarMonth.DECEMBER && date.dayOfMonth == 25 -> CHRISTMAS_DAY

                // 3. New Year's Day: Jan 1 (Store Closed)
                date.currentMonth == CalendarMonth.JANUARY && date.dayOfMonth == 1 -> NEW_YEARS_DAY

                // 4. Valentine's Day: Feb 14 (+0.3x, +Steaks/Wine)
                date.currentMonth == CalendarMonth.FEBRUARY && date.dayOfMonth == 14 -> VALENTINES_DAY

                // 5. St. Patrick's Day: Mar 17 (+0.6x)
                date.currentMonth == CalendarMonth.MARCH && date.dayOfMonth == 17 -> ST_PATRICKS_DAY

                // 6. Fourth of July Parade: July 4 (+0.8x)
                date.currentMonth == CalendarMonth.JULY && date.dayOfMonth == 4 -> FOURTH_OF_JULY_PARADE

                // 7. Halloween: Oct 31 (+0.4x)
                date.currentMonth == CalendarMonth.OCTOBER && date.dayOfMonth == 31 -> HALLOWEEN

                // 8. Super Bowl Sunday: Early Feb (First Sunday of February: day 1..7 on Sunday, +0.5x, +Nachos/Wings)
                date.currentMonth == CalendarMonth.FEBRUARY &&
                    date.dayOfWeek == DayOfWeekCalendar.SUNDAY &&
                    date.dayOfMonth in 1..7 -> SUPER_BOWL_SUNDAY

                // 9. New Year's Eve: Dec 31 (+0.7x)
                date.currentMonth == CalendarMonth.DECEMBER && date.dayOfMonth == 31 -> NEW_YEARS_EVE

                else -> null
            }
        }
    }
}

/**
 * Milestone 18.1 & 18.2 — The Archetype Registry, Starting Parameters & Economy/Patron AI Overrides:
 * Defines the 4 core restaurant concepts (`FAST_FOOD`, `COFFEE_SHOP`, `FINE_DINING`, `PIZZERIA`),
 * their starting cash, starting parcel grid layout, tile expansion cost multiplier, ingredient &
 * emergency delivery cost multipliers, patron seating/patience/personality rules, tip & rating
 * multipliers, cook time scaling, and price tolerance curves.
 */
enum class RestaurantArchetype(
    val displayName: String,
    val iconEmoji: String,
    val startCash: Int,
    val franchiseFee: Int,
    val expansionCostMultiplier: Float,
    val expansionCostLabel: String,
    val startingGridDescription: String,
    val startingParcels: List<Pair<Int, Int>>,
    // Milestone 18.2 Economy & Patron AI Overrides:
    val ingredientCostMultiplier: Float,
    val emergencyDeliveryMultiplier: Float,
    val menuPriceMultiplier: Float,
    val cookTimeMultiplier: Float,
    val tipMultiplier: Float,
    val badRatingImpactMultiplier: Float,
    val badRatingBaseChance: Float,
    val requiresSeating: Boolean,
    val insidePatienceDrainMultiplier: Float,
    val forceChillPatrons: Boolean,
    val priceToleranceLabel: String
) {
    FAST_FOOD(
        displayName = "Fast Food",
        iconEmoji = "🍔",
        startCash = 15_000,
        franchiseFee = 100_000,
        expansionCostMultiplier = 1.0f,
        expansionCostLabel = "Base (1.0x)",
        startingGridDescription = "L-Shape (2 blocks high, plus 1 block extending right)",
        startingParcels = listOf(
            GridConstants.STARTER_PARCEL_X to GridConstants.STARTER_PARCEL_Y_NORTH,
            GridConstants.STARTER_PARCEL_X to GridConstants.STARTER_PARCEL_Y_SOUTH,
            (GridConstants.STARTER_PARCEL_X + 1) to GridConstants.STARTER_PARCEL_Y_SOUTH
        ),
        ingredientCostMultiplier = 1.0f,
        emergencyDeliveryMultiplier = 5.0f,
        menuPriceMultiplier = 1.0f,
        cookTimeMultiplier = 1.0f,
        tipMultiplier = 1.0f,
        badRatingImpactMultiplier = 1.0f,
        badRatingBaseChance = 0.05f,
        requiresSeating = true,
        insidePatienceDrainMultiplier = 1.0f,
        forceChillPatrons = false,
        priceToleranceLabel = "VERY LOW"
    ),
    COFFEE_SHOP(
        displayName = "Coffee Shop",
        iconEmoji = "☕",
        startCash = 10_000,
        franchiseFee = 75_000,
        expansionCostMultiplier = 0.75f,
        expansionCostLabel = "Cheap (0.75x)",
        startingGridDescription = "1x2 rectangle (2 blocks long)",
        startingParcels = listOf(
            GridConstants.STARTER_PARCEL_X to GridConstants.STARTER_PARCEL_Y_NORTH,
            GridConstants.STARTER_PARCEL_X to GridConstants.STARTER_PARCEL_Y_SOUTH
        ),
        ingredientCostMultiplier = 0.5f,
        emergencyDeliveryMultiplier = 5.0f,
        menuPriceMultiplier = 0.65f,
        cookTimeMultiplier = 1.0f,
        tipMultiplier = 1.0f,
        badRatingImpactMultiplier = 1.0f,
        badRatingBaseChance = 0.05f,
        requiresSeating = false,
        insidePatienceDrainMultiplier = 0.0f,
        forceChillPatrons = false,
        priceToleranceLabel = "MODERATE-LOW"
    ),
    FINE_DINING(
        displayName = "Fine Dining",
        iconEmoji = "🍷",
        startCash = 30_000,
        franchiseFee = 350_000,
        expansionCostMultiplier = 3.0f,
        expansionCostLabel = "Very Expensive (3.0x)",
        startingGridDescription = "2x2 square",
        startingParcels = listOf(
            GridConstants.STARTER_PARCEL_X to GridConstants.STARTER_PARCEL_Y_NORTH,
            GridConstants.STARTER_PARCEL_X to GridConstants.STARTER_PARCEL_Y_SOUTH,
            (GridConstants.STARTER_PARCEL_X + 1) to GridConstants.STARTER_PARCEL_Y_NORTH,
            (GridConstants.STARTER_PARCEL_X + 1) to GridConstants.STARTER_PARCEL_Y_SOUTH
        ),
        ingredientCostMultiplier = 2.0f,
        emergencyDeliveryMultiplier = 7.5f,
        menuPriceMultiplier = 1.0f,
        cookTimeMultiplier = 2.0f,
        tipMultiplier = 3.0f,
        badRatingImpactMultiplier = 20.0f,
        badRatingBaseChance = 0.015f,
        requiresSeating = true,
        insidePatienceDrainMultiplier = 1.0f,
        forceChillPatrons = true,
        priceToleranceLabel = "HIGH"
    ),
    PIZZERIA(
        displayName = "Pizzeria",
        iconEmoji = "🍕",
        startCash = 17_500,
        franchiseFee = 150_000,
        expansionCostMultiplier = 1.25f,
        expansionCostLabel = "Moderate (1.25x)",
        startingGridDescription = "L-Shape (2 blocks high, plus 1 block extending right)",
        startingParcels = listOf(
            GridConstants.STARTER_PARCEL_X to GridConstants.STARTER_PARCEL_Y_NORTH,
            GridConstants.STARTER_PARCEL_X to GridConstants.STARTER_PARCEL_Y_SOUTH,
            (GridConstants.STARTER_PARCEL_X + 1) to GridConstants.STARTER_PARCEL_Y_SOUTH
        ),
        ingredientCostMultiplier = 1.25f,
        emergencyDeliveryMultiplier = 5.0f,
        menuPriceMultiplier = 1.0f,
        cookTimeMultiplier = 1.0f,
        tipMultiplier = 1.0f,
        badRatingImpactMultiplier = 1.0f,
        badRatingBaseChance = 0.05f,
        requiresSeating = true,
        insidePatienceDrainMultiplier = 1.0f,
        forceChillPatrons = false,
        priceToleranceLabel = "NORMAL"
    );

    fun computeStarterParcelMask(): Long {
        var mask = 0L
        for ((px, py) in startingParcels) {
            val bitIndex = py * GridConstants.PARCELS_PER_AXIS + px
            mask = mask or (1L shl bitIndex)
        }
        return mask
    }

    /**
     * Milestone 18.2 — Archetype Price Tolerance Traffic Multiplier:
     * Given [averageMarkup] (where 1.0f = at base price, >1.0f = markup, <1.0f = markdown):
     * - [FINE_DINING] (`HIGH`): Patrons ignore price markups and markdowns entirely (`1.0f` traffic factor).
     * - [COFFEE_SHOP] (`MODERATE-LOW`): Patrons like lower prices (boosted traffic when `< 1.0f`), slight traffic penalty for high prices.
     * - [FAST_FOOD] (`VERY LOW`): Massive traffic drop if prices are raised above base, massive traffic boost if lowered.
     * - [PIZZERIA] (`NORMAL`): Baseline tolerance math (`1.0f / averageMarkup`).
     */
    fun computeTrafficRateFactor(averageMarkup: Float): Float {
        val m = averageMarkup.coerceIn(0.50f, 3.00f)
        return when (this) {
            FINE_DINING -> 1.0f
            PIZZERIA -> (1.0f / m).coerceIn(0.25f, 2.5f)
            COFFEE_SHOP -> {
                if (m < 1.0f) {
                    // Likes lower prices (e.g., 0.5x price -> ~2.55x traffic boost)
                    (1.0f + (1.0f - m) * 3.1f).coerceIn(1.0f, 3.2f)
                } else {
                    // Slight traffic penalty for high prices
                    (1.0f / (1.0f + (m - 1.0f) * 0.45f)).coerceIn(0.45f, 1.0f)
                }
            }
            FAST_FOOD -> {
                if (m > 1.0f) {
                    // Massive traffic drop if prices are raised above base (cubic drop-off)
                    (1.0f / (m * m * m)).coerceIn(0.03f, 1.0f)
                } else if (m < 1.0f) {
                    // Massive traffic boost if lowered below base
                    (1.0f / (m * m * kotlin.math.sqrt(m))).coerceIn(1.0f, 6.0f)
                } else {
                    1.0f
                }
            }
        }
    }

    /**
     * Milestone 18.2 — Archetype Price Tolerance Patience Drain Factor:
     * - [FINE_DINING] (`HIGH`): Patrons ignore price markups and markdowns entirely (`1.0f` drain factor).
     * - [COFFEE_SHOP] (`MODERATE-LOW`): Gentle drain sensitivity (`1.0f + (m - 1.0f) * 0.5f`).
     * - [FAST_FOOD] (`VERY LOW`): High drain sensitivity when overpriced (`m * m` when `> 1.0f`).
     * - [PIZZERIA] (`NORMAL`): Baseline tolerance math (`averageMarkup`).
     */
    fun computePatienceMarkupFactor(averageMarkup: Float): Float {
        val m = averageMarkup.coerceIn(0.50f, 3.00f)
        return when (this) {
            FINE_DINING -> 1.0f
            PIZZERIA -> m
            COFFEE_SHOP -> (1.0f + (m - 1.0f) * 0.5f).coerceIn(0.65f, 1.75f)
            FAST_FOOD -> if (m > 1.0f) (m * m).coerceIn(1.0f, 6.0f) else (m * 0.85f).coerceIn(0.35f, 1.0f)
        }
    }
}

/**
 * Milestone 15.1 Section 4 — Game Loop State Machine:
 * - [STARTER_DRAFT]: Initial 2-of-6 Founding Monster Girl Roster Draft.
 * - [INITIAL_SCHEDULING]: Placeholder full-screen UI overlay ("Week 1 Schedule Setup") shown
 *   immediately after confirming the 2 starter picks before active gameplay begins.
 * - [ACTIVE_GAMEPLAY]: Standard live restaurant simulation (starts at 06:00, Mon, Aug 1 • YR 1).
 */
enum class GameState {
    NEW_GAME_SETUP,
    STARTER_DRAFT,
    INITIAL_SCHEDULING,
    ACTIVE_GAMEPLAY,
    CALL_OUT_RESOLUTION
}

/**
 * Milestone 15.5 Section 3 & 4 — Active Staff Call-Out Event Data:
 * Triggered with a 2% RNG chance at `shift.startTime`, pausing simulation time and
 * displaying `CallOutModal` with 3 resolution choices.
 */
@Immutable
data class CallOutEvent(
    val id: String,
    val staffId: String,
    val staffName: String,
    val dayNumber: Int,
    val dayOfWeek: DayOfWeekCalendar,
    val shiftBlock: ShiftBlock
) {
    val formattedShiftWindow: String
        get() = "%02d:00-%02d:00".format(shiftBlock.startTime, shiftBlock.endTime)
}

/**
 * Milestone 8, 10 & 14.85 Day/Night Shift Cycle Phases:
 * - [OPENING_PREP]: `06:00` to `08:00` (Opening Phase — restaurant locked, customer spawning disabled, staff fill pre-prep counter buffers).
 * - [OPEN]: `08:00` to `22:00` (Service Phase — customers spawn normally with Time-of-Day traffic curve).
 * - [CLOSING]: `22:00` (Closing Phase — customers immediately abort meals and pathfind to exit; staff execute `STORE_INGREDIENT` tasks).
 * - [CLOSED_SUMMARY]: Triggered ONLY when clock >= `22:00` AND `TaskBlackboard` is completely empty.
 */
enum class ShiftPhase(val displayLabel: String, val badgeHex: Long) {
    OPENING_PREP("OPENING (06:00–08:00)", 0xFF56CCF2),
    OPEN("SERVICE (08:00–22:00)", 0xFF6FCF97),
    CLOSING("CLOSING (22:00 Cleanup)", 0xFFF2994A),
    CLOSED_SUMMARY("SHIFT COMPLETE", 0xFFBB6BD9)
}

/**
 * Milestone 8, 9, 10, 14.8, 14.85, 15.1 & 17.0 Shift Cycle, Macro-Calendar, Weather/Events & Weekly Payroll/Tax Engine State:
 */
@Immutable
data class ShiftCycleState(
    val dayNumber: Int = 1,
    val currentYear: Int = 1,
    val currentMonth: CalendarMonth = CalendarMonth.AUGUST,
    val dayOfMonth: Int = 1,
    val phase: ShiftPhase = ShiftPhase.OPENING_PREP,
    val shiftPrepStartMinutes: Int = 6 * 60, // 06:00 (Opening Phase)
    val shiftOpenMinutes: Int = 8 * 60,      // 08:00 (Service Phase)
    val shiftCloseMinutes: Int = 22 * 60,    // 22:00 (Closing Phase)
    val shiftCashEarned: Int = 0,            // Gross Revenue earned during the shift
    val shiftHoursWorked: Int = 16,          // 16-hour shift (06:00 to 22:00)
    val totalWagesPaid: Int = 0,             // Day's earned staff wages (accrued to pendingPayroll Mon-Sat)
    val dailyRevenueTax: Int = 0,            // 15% flat tax on the day's gross revenue
    val dailyPayrollTax: Int = 0,            // 8% employer payroll tax on the day's wages
    val dailyAccruedTaxes: Int = 0,          // dailyRevenueTax + dailyPayrollTax
    val pendingPayroll: Int = 0,             // Weekly accrued payroll tracker (reset to 0 after Sunday deduction)
    val accruedTaxes: Int = 0,               // Weekly accrued tax tracker (reset to 0 after Sunday deduction)
    val weeklyGrossRevenue: Int = 0,         // Cumulative Mon-Sun gross revenue tracker (reset to 0 after Sunday)
    val isWeeklyReportTriggered: Boolean = false, // True when shift ends on SUNDAY
    val weeklyReportRevenue: Int = 0,        // Snapshot of Total Weekly Revenue shown on Sunday Night Report
    val weeklyReportPayroll: Int = 0,        // Snapshot of Total Weekly Payroll deducted on Sunday Night
    val weeklyReportTaxes: Int = 0,          // Snapshot of Total Weekly Taxes deducted on Sunday Night
    val weeklyReportNetProfit: Int = 0,      // weeklyReportRevenue - weeklyReportPayroll - weeklyReportTaxes
    val netProfit: Int = 0,                  // Daily operating net after accrued obligations
    val isWagePayoutSettled: Boolean = false,
    val staffWageBreakdown: List<StaffWagePayoutLine> = emptyList(),
    val shiftReputationGained: Float = 0f,
    val shiftCustomersServed: Int = 0,
    val dailyCustomersSpawned: Int = 0,
    val impatientLeavesCount: Int = 0,
    val dissatisfiedCustomersCount: Int = 0,
    val autoResolvedSummary: String = "",
    val autoResolvedCustomersCount: Int = 0,
    val autoResolvedEarnings: Int = 0,
    val baseDailyMultiplier: Float = DayOfWeekCalendar.MONDAY.week1StaticMultiplier,
    val daysMultiplier: Float = DayOfWeekCalendar.MONDAY.week1StaticMultiplier, // Stacked final total: baseDailyMultiplier + weatherModifier + areaEventModifier
    val dailyRandomTrafficBase: Float = 0.0f,
    val activeWeatherEvent: WeatherEvent? = null,
    val weatherDaysActive: Int = 0,
    val weatherCooldownTimer: Int = 0,
    val activeAreaEvent: AreaEvent? = null,
    val activeWeekRngAreaEvent: AreaEvent? = null,
    val scheduledNextWeekRngAreaEvent: AreaEvent? = null,
    val lastHolidayClosureNote: String = "",
    // Milestone 17.3 Section 4 & 5 — VIP Guest Engine & Active Daily VIP Effects:
    val pendingDailyVipToSpawn: VIPType? = null,
    val hasVipSpawnedToday: Boolean = false,
    val lastVipVisitedNote: String = "",
    val vipWeatherPenaltyCancelled: Boolean = false,
    val vipReversedAreaEventPenalty: Boolean = false,
    val vipTrafficBonus: Float = 0.0f,
    val vipTripleTrafficRemainingMinutes: Int = 0,
    val vipInstantCookingRemainingMinutes: Int = 0,
    val vipStaffMoveSpeedMultiplier: Float = 1.0f,
    val vipBohSpeedMultiplier: Float = 1.0f,
    val vipFohSpeedMultiplier: Float = 1.0f,
    val vipApplianceSpeedMultiplier: Float = 1.0f,
    val vipCancelPrepPenaltyToday: Boolean = false,
    val vipNoSlowdownOrSqueezeToday: Boolean = false,
    val vipTripleFineDiningPriceToday: Boolean = false,
    val vipTripledOrderCategory: RecipeCategory? = null,
    val revealedTomorrowWeather: WeatherEvent? = null,
    val rushMultiplier: Float = 0.0f,
    val activeRushLabel: String = "Monday (0.3x) • Opening Phase (Locked)",
    val timeSpeedMultiplier: Int = 1
) {
    val currentDay: Int
        get() = dayNumber

    val dayOfWeekIndex: Int
        get() = ((dayNumber.coerceAtLeast(1) - 1) % 7 + 7) % 7

    val dayOfWeek: DayOfWeekCalendar
        get() = DayOfWeekCalendar.fromDayNumber(dayNumber)

    val macroCalendarDate: MacroCalendarDate
        get() = CalendarMonth.resolveDateFromDayNumber(dayNumber)

    val currentSeason: Season
        get() = macroCalendarDate.season

    val weatherModifier: Float
        get() {
            val raw = activeWeatherEvent?.trafficModifier ?: 0.0f
            return if (vipWeatherPenaltyCancelled && raw < 0f) 0.0f else raw
        }

    val areaEventModifier: Float
        get() {
            val raw = activeAreaEvent?.trafficModifier ?: 0.0f
            return if (vipReversedAreaEventPenalty && raw < 0f) -raw else raw
        }

    val isSunday: Boolean
        get() = dayOfWeek == DayOfWeekCalendar.SUNDAY

    /**
     * Milestone 15.1 Section 1 — Top HUD Date Display:
     * Formats the date cleanly as `"Mon, Aug 1 • YR 1"`.
     */
    val hudDateBannerText: String
        get() {
            val resolved = macroCalendarDate
            return "${dayOfWeek.shortName}, ${resolved.currentMonth.shortName} ${resolved.dayOfMonth} • YR ${resolved.currentYear}"
        }

    val hudDayBannerText: String
        get() = hudDateBannerText

    val grossRevenue: Int
        get() = shiftCashEarned

    val isShiftOpenForNewPatrons: Boolean
        get() = phase == ShiftPhase.OPEN
}

/**
 * Milestone 17.3 Section 4 & 5 — VIP Guest Categories & The 55 VIP Roster:
 * - 12 Seasonal VIPs (1..12): Spawn only in their respective [Season].
 * - 12 Area Event VIPs (13..24): Spawn only when their [AreaEvent] is active.
 * - 31 General VIPs (25..55): Can spawn on any day (and 100% guaranteed on Year 1, Week 1 First Saturday).
 */
enum class VIPCategory(val displayLabel: String) {
    SEASONAL("Seasonal VIP"),
    AREA_EVENT("Area Event VIP"),
    GENERAL("General VIP")
}

enum class VIPType(
    val vipNumber: Int,
    val displayName: String,
    val category: VIPCategory,
    val effectSummary: String,
    val outlineColorHex: Long = 0xFFFFD700,
    val seasonCondition: Season? = null,
    val areaEventCondition: AreaEvent? = null,
    val cashTipBonus: Int = 0
) {
    // ====================================================================
    // 12 SEASONAL VIPS (1..12) — Spawn only in their season
    // ====================================================================
    // SPRING (1..3)
    THE_FLORIST(1, "The Florist", VIPCategory.SEASONAL, "Cancels Pollen traffic penalty", 0xFF6FCF97, seasonCondition = Season.SPRING),
    THE_SCOUT(2, "The Scout", VIPCategory.SEASONAL, "Triples burger orders", 0xFF6FCF97, seasonCondition = Season.SPRING),
    THE_SPRING_MAIDEN(3, "The Spring Maiden", VIPCategory.SEASONAL, "Instantly cleans all trash", 0xFF6FCF97, seasonCondition = Season.SPRING),

    // SUMMER (4..6)
    THE_SURFER(4, "The Surfer", VIPCategory.SEASONAL, "Cancels Heatwave penalty", 0xFFF2C94C, seasonCondition = Season.SUMMER),
    THE_LIFEGUARD(5, "The Lifeguard", VIPCategory.SEASONAL, "Boosts all staff movement speed by 20% for the day", 0xFFF2C94C, seasonCondition = Season.SUMMER),
    THE_TOURIST(6, "The Tourist", VIPCategory.SEASONAL, "Drops $500 cash tip", 0xFFF2C94C, seasonCondition = Season.SUMMER, cashTipBonus = 500),

    // FALL (7..9)
    THE_FARMER(7, "The Farmer", VIPCategory.SEASONAL, "Instantly spawns a 250-unit veggie delivery box", 0xFFF2994A, seasonCondition = Season.FALL),
    THE_GHOST_HUNTER(8, "The Ghost Hunter", VIPCategory.SEASONAL, "Cancels Gloomy weather penalty", 0xFFF2994A, seasonCondition = Season.FALL),
    THE_TAILGATER(9, "The Tailgater", VIPCategory.SEASONAL, "Triples appetizer orders", 0xFFF2994A, seasonCondition = Season.FALL),

    // WINTER (10..12)
    THE_SANTA(10, "The Santa", VIPCategory.SEASONAL, "Drops a massive $1000 tip", 0xFF56CCF2, seasonCondition = Season.WINTER, cashTipBonus = 1000),
    THE_SNOWPLOW_DRIVER(11, "The Snowplow Driver", VIPCategory.SEASONAL, "Cancels Blizzard traffic penalty", 0xFF56CCF2, seasonCondition = Season.WINTER),
    THE_SKIER(12, "The Skier", VIPCategory.SEASONAL, "Triples hot drink/soup orders", 0xFF56CCF2, seasonCondition = Season.WINTER),

    // ====================================================================
    // 12 AREA EVENT VIPS (13..24) — Spawn only if their Area Event is active
    // ====================================================================
    THE_ROCKSTAR(13, "The Rockstar", VIPCategory.AREA_EVENT, "Adds +0.5x to traffic multiplier", 0xFFFF4769, areaEventCondition = AreaEvent.LOCAL_CONCERT),
    THE_INSPECTOR(14, "The Inspector", VIPCategory.AREA_EVENT, "Grants +5.0 skill to all working staff", 0xFF56CCF2, areaEventCondition = AreaEvent.HEALTH_INSPECTOR_RUMORS),
    THE_INFLUENCER(15, "The Influencer", VIPCategory.AREA_EVENT, "Triples traffic for 3 hours", 0xFFBB6BD9, areaEventCondition = AreaEvent.FOOD_BLOGGER_VISIT),
    THE_VALEDICTORIAN(16, "The Valedictorian", VIPCategory.AREA_EVENT, "Instantly levels up the lowest skilled worker", 0xFFF4C44E, areaEventCondition = AreaEvent.HIGH_SCHOOL_GRADUATION),
    THE_QUARTERBACK(17, "The Quarterback", VIPCategory.AREA_EVENT, "Huge boost to FOH speed", 0xFFF2994A, areaEventCondition = AreaEvent.FRIDAY_NIGHT_FOOTBALL),
    THE_MAYOR(18, "The Mayor", VIPCategory.AREA_EVENT, "Overrides the prep-speed penalty", 0xFF4CE0B3, areaEventCondition = AreaEvent.VIP_POLITICIAN_VISIT),
    THE_MARATHON_WINNER(19, "The Marathon Winner", VIPCategory.AREA_EVENT, "No staff takes breaks/slows down", 0xFF6FCF97, areaEventCondition = AreaEvent.LOCAL_MARATHON),
    THE_FAIR_QUEEN(20, "The Fair Queen", VIPCategory.AREA_EVENT, "Reverses the fair's traffic drop into a boost", 0xFFFFB74D, areaEventCondition = AreaEvent.COUNTY_FAIR),
    THE_HEAD_ELF(21, "The Head Elf", VIPCategory.AREA_EVENT, "Maxes out all tipped minimum wage tips", 0xFF56CCF2, areaEventCondition = AreaEvent.TREE_LIGHTING),
    THE_CUPID(22, "The Cupid", VIPCategory.AREA_EVENT, "Triples fine-dining recipe prices for the night", 0xFFFF6B8B, areaEventCondition = AreaEvent.VALENTINES_DAY),
    THE_VETERAN(23, "The Veteran", VIPCategory.AREA_EVENT, "Instantly restocks meat inventory", 0xFFFF6B4A, areaEventCondition = AreaEvent.FOURTH_OF_JULY_PARADE),
    THE_LEPRECHAUN(24, "The Leprechaun", VIPCategory.AREA_EVENT, "Randomly doubles your current total bank cash (up to cap)", 0xFF2ECC71, areaEventCondition = AreaEvent.ST_PATRICKS_DAY),

    // ====================================================================
    // 31 GENERAL VIPS (25..55) — Can spawn any day
    // ====================================================================
    // Cash Tip VIPs ($200-$800 bonus): 25..31
    THE_TECH_CEO(25, "The Tech CEO", VIPCategory.GENERAL, "Drops $800 bonus cash tip", 0xFFFFD700, cashTipBonus = 800),
    THE_MOBSTER(26, "The Mobster", VIPCategory.GENERAL, "Drops $700 bonus cash tip", 0xFFFFD700, cashTipBonus = 700),
    THE_LOTTERY_WINNER(27, "The Lottery Winner", VIPCategory.GENERAL, "Drops $650 bonus cash tip", 0xFFFFD700, cashTipBonus = 650),
    THE_ARISTOCRAT(28, "The Aristocrat", VIPCategory.GENERAL, "Drops $550 bonus cash tip", 0xFFFFD700, cashTipBonus = 550),
    THE_BANKER(29, "The Banker", VIPCategory.GENERAL, "Drops $500 bonus cash tip", 0xFFFFD700, cashTipBonus = 500),
    THE_STREAMER(30, "The Streamer", VIPCategory.GENERAL, "Drops $300 bonus cash tip", 0xFFFFD700, cashTipBonus = 300),
    THE_REAL_ESTATE_MOGUL(31, "The Real Estate Mogul", VIPCategory.GENERAL, "Drops $600 bonus cash tip", 0xFFFFD700, cashTipBonus = 600),

    // Inventory Restock VIPs (Spawns free delivery boxes): 32..37
    THE_WANDERING_CHEF(32, "The Wandering Chef", VIPCategory.GENERAL, "Spawns a free 250-unit Gourmet DeliveryBox", 0xFF4CE0B3),
    THE_BUTCHER(33, "The Butcher", VIPCategory.GENERAL, "Spawns a free 250-unit Meat & Cheese DeliveryBox", 0xFFFF6B4A),
    THE_BAKER(34, "The Baker", VIPCategory.GENERAL, "Spawns a free 250-unit Bakery DeliveryBox", 0xFFD9A05B),
    THE_FISHERMAN(35, "The Fisherman", VIPCategory.GENERAL, "Spawns a free 250-unit Catch & Potato DeliveryBox", 0xFF56CCF2),
    THE_BOTANIST(36, "The Botanist", VIPCategory.GENERAL, "Spawns a free 250-unit Fresh Produce DeliveryBox", 0xFF6FCF97),
    THE_SOMMELIER(37, "The Sommelier", VIPCategory.GENERAL, "Spawns a free 250-unit Artisanal Pantry DeliveryBox", 0xFFBB6BD9),

    // Skill Boost VIPs (Grants +EXP to staff): 38..42
    THE_PROFESSOR(38, "The Professor", VIPCategory.GENERAL, "Grants +1.0 Skill to all active staff", 0xFF56CCF2),
    THE_COACH(39, "The Coach", VIPCategory.GENERAL, "Grants +2.0 Service Skill to active FOH staff", 0xFFF4C44E),
    THE_SENSEI(40, "The Sensei", VIPCategory.GENERAL, "Grants +2.0 Cooking Skill to active BOH staff", 0xFFFF6B4A),
    THE_VETERAN_CHEF(41, "The Veteran Chef", VIPCategory.GENERAL, "Grants +3.0 Cooking Skill to all active cooks", 0xFFFF6B4A),
    THE_MOTIVATION_SPEAKER(42, "The Motivation Speaker", VIPCategory.GENERAL, "Grants +1.5 Skill & 100% Morale to all staff", 0xFF4CE0B3),

    // Speed/Efficiency Buff VIPs (Buffs BOH or FOH for the day): 43..49
    THE_BODYBUILDER(43, "The Bodybuilder", VIPCategory.GENERAL, "Boosts BOH & hauling speed by +30% for the day", 0xFFFF6B4A),
    THE_MAGICIAN(44, "The Magician", VIPCategory.GENERAL, "Instant cooking for 1 hour", 0xFFBB6BD9),
    THE_INVENTOR(45, "The Inventor", VIPCategory.GENERAL, "Appliances work 2x fast for the day", 0xFF56CCF2),
    THE_MINER(46, "The Miner", VIPCategory.GENERAL, "Boosts BOH prep & cooking speed by +35% for the day", 0xFFD9A05B),
    THE_LUMBERJACK(47, "The Lumberjack", VIPCategory.GENERAL, "Boosts BOH cooking speed by +40% for the day", 0xFFFF6B4A),
    THE_CAPTAIN(48, "The Captain", VIPCategory.GENERAL, "Boosts FOH server speed by +35% for the day", 0xFF4CE0B3),
    THE_PILOT(49, "The Pilot", VIPCategory.GENERAL, "Boosts all staff movement & FOH speed by +25% for the day", 0xFF56CCF2),

    // Monster Faction VIPs (Massive buffs if you have their species on staff): 50..53
    THE_ORC_WARLORD(50, "The Orc Warlord", VIPCategory.GENERAL, "Massive BOH speed & $600 tribute if Orc is on staff", 0xFFFF4769),
    THE_SLIME_MONARCH(51, "The Slime Monarch", VIPCategory.GENERAL, "Cleans all trash, +50% FOH speed & $600 tribute if Slime on staff", 0xFF4CE0B3),
    THE_JIANGSHI_NOBLE(52, "The Jiangshi Noble", VIPCategory.GENERAL, "Drops $750 tribute & +2 Skill if Jiangshi is on staff", 0xFFBB6BD9),
    THE_CENTAUR_ELDER(53, "The Centaur Elder", VIPCategory.GENERAL, "+40% Staff Move Speed & $600 tribute if Centaur is on staff", 0xFFF4C44E),

    // Utility VIPs: 54..55
    THE_DETECTIVE(54, "The Detective", VIPCategory.GENERAL, "Reveals tomorrow's weather early", 0xFF56CCF2),
    THE_MYSTERY_SHOPPER(55, "The Mystery Shopper", VIPCategory.GENERAL, "Unlocks a random locked recipe for free", 0xFFFFD700);

    val spawnConditionLabel: String
        get() = when (category) {
            VIPCategory.SEASONAL -> "Requires ${seasonCondition?.displayName ?: "Season"}"
            VIPCategory.AREA_EVENT -> "Requires ${areaEventCondition?.displayName ?: "Area Event"}"
            VIPCategory.GENERAL -> "General"
        }

    companion object {
        val generalPool: List<VIPType> = entries.filter { it.category == VIPCategory.GENERAL }

        fun seasonalPoolFor(season: Season): List<VIPType> =
            entries.filter { it.category == VIPCategory.SEASONAL && it.seasonCondition == season }

        fun areaEventPoolFor(areaEvent: AreaEvent?): List<VIPType> {
            if (areaEvent == null) return emptyList()
            return entries.filter { vip ->
                vip.category == VIPCategory.AREA_EVENT && (
                    vip.areaEventCondition == areaEvent ||
                        (vip == THE_ROCKSTAR && areaEvent == AreaEvent.SUMMER_CONCERT) ||
                        (vip == THE_QUARTERBACK && areaEvent == AreaEvent.SUPER_BOWL_SUNDAY)
                    )
            }
        }

        fun eligiblePool(season: Season, areaEvent: AreaEvent?): List<VIPType> =
            generalPool + seasonalPoolFor(season) + areaEventPoolFor(areaEvent)

        fun byNameOrNull(raw: String?): VIPType? {
            if (raw.isNullOrBlank()) return null
            return entries.firstOrNull {
                it.name.equals(raw, ignoreCase = true) || it.displayName.equals(raw, ignoreCase = true)
            }
        }
    }
}

/**
 * Milestone 17.4 — Unified Master Codex UI Category Filter:
 */
enum class CodexCategory(val displayLabel: String) {
    STAFF_SPECIES("Staff/Species"),
    WEATHER("Weather"),
    AREA_EVENTS("Area Events"),
    VIPS("VIPs")
}

/**
 * Milestone 14.75 Section 1 — Input Modes & Gesture Resolution:
 * Strictly separates Compose pointer gestures in Build Mode so camera pan, object drag-to-place,
 * and swipe-to-paint zoning never conflict:
 * - [CAMERA_PAN]: Compose `pointerInput` exclusively handles camera translation and zooming; object dragging & painting are disabled.
 * - [DRAG_PLACE]: Camera is locked in place; `detectDragGestures` strictly raycasts to the grid to drag & drop `selectedEntity` or pending items.
 * - [SWIPE_PAINT]: Camera is locked in place; `detectDragGestures` strictly handles swipe-to-paint room zoning.
 */
enum class InputMode(
    val displayLabel: String,
    val shortLabel: String
) {
    CAMERA_PAN("Camera Pan", "Camera"),
    DRAG_PLACE("Drag Place", "Place"),
    SWIPE_PAINT("Swipe Paint", "Paint")
}

/**
 * Milestone 14.7 Build Mode Menu Tabs:
 * - [SHOP_CATALOG]: Browse and purchase new furniture, appliances, counters, tabletop tools, and walls.
 * - [PLACED_ITEMS]: Entity Outliner directory listing every furniture/appliance currently placed on the grid.
 */
enum class BuildMenuTab(val displayLabel: String) {
    SHOP_CATALOG("Shop Catalog"),
    PLACED_ITEMS("Placed Items")
}

/**
 * Milestone 14.7 Placed Entity Outliner Row Model:
 * Represents a single placed station or environment prop in the "Placed Items" directory.
 */
@Immutable
data class PlacedEntityOutlinerItem(
    val entityId: String,
    val isStation: Boolean,
    val displayName: String,
    val category: FurnitureCategory,
    val categoryLabel: String,
    val assetKey: String,
    val tileX: Int,
    val tileY: Int,
    val gridWidth: Int = 1,
    val gridHeight: Int = 1,
    val direction: IsoDirection = IsoDirection.SW,
    val refundValue: Int = 50,
    val attachedChildLabel: String? = null
)

/**
 * Milestone 8, 9, 14.7 & 14.75 Build Mode, InputMode Gesture Resolution & Relocation State:
 * Controls Build Mode toggle, exclusive [inputMode] (`CAMERA_PAN`, `DRAG_PLACE`, `SWIPE_PAINT`),
 * Shop / Placed Items tabs, selected entity outliner highlighting, and interactive relocation.
 */
@Immutable
data class BuildPlacementState(
    val isBuildModeActive: Boolean = false,
    val inputMode: InputMode = InputMode.CAMERA_PAN,
    val isShopOpen: Boolean = false,
    val activeBuildTab: BuildMenuTab = BuildMenuTab.SHOP_CATALOG,
    val selectedEntityId: String? = null,
    val isZonePaintModeActive: Boolean = false,
    val selectedBuildPaintZone: RoomZoneType = RoomZoneType.WALK_IN_FREEZER,
    val selectedCategory: FurnitureCategory = FurnitureCategory.STRUCTURE,
    val pendingAssetKey: String? = null,
    val pendingCategory: FurnitureCategory? = null,
    val pendingPrice: Int = 0,
    val pendingDisplayName: String = "",
    val pendingDirection: IsoDirection = IsoDirection.SW,
    val pendingRotationStep: Int = 0,
    val pendingGridWidth: Int = 1,
    val pendingGridHeight: Int = 1,
    val isRelocatingExisting: Boolean = false,
    val isDraggingPlacement: Boolean = false,
    val relocatingStationSnapshot: StationFixture? = null,
    val relocatingPropSnapshot: EnvironmentPropFixture? = null,
    val attachedChildTabletopPropSnapshot: EnvironmentPropFixture? = null,
    val relocatingOriginalCoord: GridCoord? = null
) {
    val isPlacingItem: Boolean
        get() = pendingAssetKey != null && pendingCategory != null
}

/**
 * Milestone 18.4 Section 2 — City Map Lot Metadata:
 * Defines the purchasable real-estate lots in the city for multi-restaurant franchise expansion.
 */
@Immutable
data class CityMapLotSpec(
    val lotIndex: Int,
    val districtName: String,
    val addressLabel: String
) {
    companion object {
        val defaultCityLots: List<CityMapLotSpec> = listOf(
            CityMapLotSpec(0, "Downtown Core", "101 Main St (Flagship Lot)"),
            CityMapLotSpec(1, "Artisan Quarter", "240 Cobblestone Way"),
            CityMapLotSpec(2, "Harbor Promenade", "88 Pierfront Blvd"),
            CityMapLotSpec(3, "Tech Park Plaza", "400 Silicon Ave"),
            CityMapLotSpec(4, "University Row", "15 Campus Walk"),
            CityMapLotSpec(5, "Uptown Boulevard", "720 Grand Concourse"),
            CityMapLotSpec(6, "Old Town Square", "52 Heritage Lane"),
            CityMapLotSpec(7, "Skyview Terrace", "900 Summit Crest")
        )
    }
}

/**
 * Milestone 18.7 Section 1 — Per-Instance Daily Financial Record:
 * Tracks mathematically isolated daily revenue, expenses, netProfit, and rating snapshot for a single restaurant lot.
 */
@Immutable
data class DailyFinancialRecord(
    val dayNumber: Int,
    val revenue: Int,
    val expenses: Int,
    val netProfit: Int,
    val rating: Float = 2.5f
)

/**
 * Milestone 18.4 & 18.7 — Multi-Instance Franchise State (`RestaurantInstance`):
 * Enforces strict data isolation for every `RestaurantInstance`.
 * Each instance has its own mathematically independent `reputationStars` (`rating`), `ratingHistory`,
 * `staffRoster`, `weeklySchedule` (`pendingNextWeekSchedule`), `foodTrend` history (`recipeTrendMultipliers`,
 * `recipeTrendHistory`), `financialHistory` graphs, and General Manager automation toggles.
 * ONLY `cashBalance` (`currentCash`) is shared across the franchise.
 */
@Immutable
data class RestaurantInstance(
    val instanceId: String = "rest_lot_0",
    val lotIndex: Int = 0,
    val restaurantName: String = "Monster Girl Bistro",
    val restaurantArchetype: RestaurantArchetype = RestaurantArchetype.FAST_FOOD,
    val venueTier: Int = 1,
    val reputationStars: Float = 2.5f,
    val ratingHistory: List<Float> = List(7) { 2.5f },
    val financialHistory: List<DailyFinancialRecord> = emptyList(),
    val staffRoster: List<StaffGridToken> = emptyList(),
    val hiringPipeline: HiringPipelineState = HiringPipelineState(),
    val stations: Map<String, StationFixture> = emptyMap(),
    val environmentProps: List<EnvironmentPropFixture> = emptyList(),
    val availableSeating: List<ValidPatronSeat> = emptyList(),
    val activeInventory: InventoryState = InventoryManager.createInitialInventory(),
    val activeCrates: List<CrateEntity> = emptyList(),
    val activeTrash: List<TrashEntity> = emptyList(),
    val pendingSupplyOrders: List<PendingSupplyOrder> = emptyList(),
    val cells: List<GridTileCell> = emptyList(),
    val parcels: List<LandParcelState> = emptyList(),
    val unlockedParcelsMask: Long = 0L,
    val activeBounds: ActiveGridBounds = ActiveGridBounds(10, 14, 10, 19, 50),
    val entranceDoorCoord: GridCoord = GridCoord(10, 18),
    @DrawableRes val selectedFloorTextureResId: Int = R.drawable.floor_wood_1,
    val unlockedRecipeIds: Set<String> = Recipe.defaultUnlockedRecipeIds,
    val activeMenuRecipeIds: Set<String> = Recipe.defaultUnlockedRecipeIds,
    val recipePrices: Map<String, Int> = Recipe.masterCatalog.associate { it.id to it.basePrice },
    val recipeTrendMultipliers: Map<String, Float> = Recipe.defaultTrendMultipliers(),
    val recipeTrendHistory: Map<String, List<Float>> = Recipe.defaultTrendHistory(),
    val dailySpecialRecipeId: String? = null,
    val patrons: List<CustomerPatronToken> = emptyList(),
    val blackboard: TaskBlackboardState = TaskBlackboardState(),
    val pendingNextWeekSchedule: Map<String, WeeklySchedule>? = null,
    val timeOffRequests: List<TimeOffRequest> = emptyList(),
    val gmAutoScheduleEnabled: Boolean = false,
    val gmAutoOrderSuppliesEnabled: Boolean = false,
    val gmAutoAdjustPricingEnabled: Boolean = false,
    val shiftCashEarned: Int = 0,
    val totalWagesPaid: Int = 0,
    val dailyRevenueTax: Int = 0,
    val dailyPayrollTax: Int = 0,
    val dailyAccruedTaxes: Int = 0,
    val pendingPayroll: Int = 0,
    val accruedTaxes: Int = 0,
    val weeklyGrossRevenue: Int = 0,
    val weeklyReportRevenue: Int = 0,
    val weeklyReportPayroll: Int = 0,
    val weeklyReportTaxes: Int = 0,
    val weeklyReportNetProfit: Int = 0,
    val netProfit: Int = 0
) {
    val furnitureRegistryCount: Int
        get() = stations.size + environmentProps.size

    val generalManagerStaff: StaffGridToken?
        get() = staffRoster.firstOrNull { !it.isTerminatedWalkingOff && !it.isOwner && it.role == StaffRole.GENERAL_MANAGER }

    val hasPromotedGeneralManager: Boolean
        get() = generalManagerStaff != null
}

/**
 * Complete UI & Backend State for Milestone 14.7, 18.4 & 18.7:
 * Integrates Multi-Instance Franchise State (`ownedRestaurants`, `activeRestaurantIndex`),
 * Strict Per-Instance Compartmentalization, General Manager Autonomous Dashboard,
 * Multi-Lot Friday Scheduling Queue, City Map Navigation, and Codex Discovery.
 */
@Immutable
data class IsometricViewportUiState(
    val restaurantName: String = "Monster Girl Bistro",
    val venueName: String = restaurantName,
    val restaurantArchetype: RestaurantArchetype = RestaurantArchetype.FAST_FOOD,
    val ownedRestaurants: List<RestaurantInstance> = emptyList(),
    val activeRestaurantIndex: Int = 0,
    val showCityMapModal: Boolean = false,
    val isNewGameSetupComplete: Boolean = false,
    val venueTier: Int = 1, // 1=Diner, 2=Coffee Shop, 3=Fast Food, 4=Bar, 5=High-Class
    val gameState: GameState = GameState.STARTER_DRAFT, // Milestone 15.1 & 16.2 Game Loop State Machine
    val reputationStars: Float = 2.5f, // 1.0..5.0 stars
    val ratingHistory: List<Float> = List(7) { 2.5f },
    val financialHistory: List<DailyFinancialRecord> = emptyList(),
    val cashBalance: Int = 15000,
    val inGameMinutes: Int = 6 * 60, // Starts at 06:00 (360 minutes - Opening Phase)
    val gameSpeedMultiplier: Float = 1.0f, // 1.0f, 2.0f, 3.0f
    val shiftCycle: ShiftCycleState = ShiftCycleState(),
    val inventory: InventoryState = InventoryManager.createInitialInventory(),
    val buildPlacement: BuildPlacementState = BuildPlacementState(),
    val entranceDoorCoord: GridCoord = GridCoord(10, 18),             // Milestone 8.6 Dynamic Entrance Doorway Anchor
    val entranceQueueIds: List<String> = emptyList(),                 // FIFO entrance queue anchored at entranceDoorCoord
    val cells: List<GridTileCell> = emptyList(),
    val parcels: List<LandParcelState> = emptyList(),
    val unlockedParcelsMask: Long = 0L,
    val activeBounds: ActiveGridBounds = ActiveGridBounds(10, 14, 10, 19, 50),
    val stations: Map<String, StationFixture> = emptyMap(),
    val environmentProps: List<EnvironmentPropFixture> = emptyList(), // Milestone 7 Seating, WallDecor, FloorDecor, Structure
    val availableSeating: List<ValidPatronSeat> = emptyList(),        // Milestone 8.5 Validated N/S/E/W Adjacent Patron Seats
    val activeCrates: List<CrateEntity> = emptyList(),                // Milestone 13 Physical Supply Crates on Outdoor Loading Dock
    val activeTrash: List<TrashEntity> = emptyList(),                 // Milestone 17.3 Dynamic Waste System Trash Entities on Floor
    val pendingSupplyOrders: List<PendingSupplyOrder> = emptyList(),  // Milestone 13 3-Day Standard Delivery Queue
    val deliveryVan: DeliveryVanState? = null,                        // Milestone 14 Animated Delivery Van on Asphalt Street
    val deliveryDriver: DeliveryDriverEntity? = null,                 // Milestone 14 Delivery Driver unloading crates to Dock
    val activeCars: List<CarEntity> = emptyList(),                    // Milestone 15.6 4-Lane Road Animated Cars
    val ambientPedestrians: List<AmbientPedestrian> = emptyList(),    // Milestone 15.6 Sidewalk Ambient Foot Traffic
    val foundingStaff: List<StaffGridToken> = emptyList(),            // Active roster (up to 48)
    val patrons: List<CustomerPatronToken> = emptyList(),             // Active Human Customers (Queued + Seated)
    val floatingCashPopups: List<FloatingCashPopup> = emptyList(),    // Floating +$28 / +$Tip / -Rep popups
    val selectedStaffId: String = "founder_1",
    val selectedCoord: GridCoord = GridCoord(11, 17),
    val lastPathSummary: String = "Tap any empty tile to A* pathfind!",
    val activePaintZone: RoomZoneType = RoomZoneType.DINING_HALL,
    val roomFurnitureSlots: Map<RoomZoneType, List<EquippedFurnitureSlot>> = emptyMap(),
    val roomStyleBonuses: Map<RoomZoneType, RoomStyleSetBonusResult> = emptyMap(),
    val hiringPipeline: HiringPipelineState = HiringPipelineState(),
    val blackboard: TaskBlackboardState = TaskBlackboardState(),
    val unlockedRecipeIds: Set<String> = Recipe.defaultUnlockedRecipeIds,
    val activeMenuRecipeIds: Set<String> = Recipe.defaultUnlockedRecipeIds,
    val recipePrices: Map<String, Int> = Recipe.masterCatalog.associate { it.id to it.basePrice },
    val recipeTrendMultipliers: Map<String, Float> = Recipe.defaultTrendMultipliers(),
    val recipeTrendHistory: Map<String, List<Float>> = Recipe.defaultTrendHistory(),
    val dailySpecialRecipeId: String? = null,
    val showParcelExpansionOverlay: Boolean = true,
    val showZoneOverlay: Boolean = false,
    @DrawableRes val selectedFloorTextureResId: Int = R.drawable.floor_wood_1,
    val showGridCoordinates: Boolean = false,
    val showSpeciesCodexSheet: Boolean = false,
    val discoveredVips: Set<VIPType> = emptySet(),
    val showHrDashboardModal: Boolean = false,
    val showGmSettingsModal: Boolean = false,
    val gmAutoScheduleEnabled: Boolean = false,
    val gmAutoOrderSuppliesEnabled: Boolean = false,
    val gmAutoAdjustPricingEnabled: Boolean = false,
    val showSupplyOrderModal: Boolean = false,
    val showGlobalInventoryModal: Boolean = false,
    val showActiveTasksModal: Boolean = false,
    val showMenuPricingModal: Boolean = false,
    val showRecipeShopScreen: Boolean = false,
    val showDailySpecialModal: Boolean = false,
    val showFoodTrendsModal: Boolean = false,
    val showScheduleMakerScreen: Boolean = false,
    val isSchedulingNextWeek: Boolean = false,
    val isFridaySchedulePromptVisible: Boolean = false,
    val lastFridayPromptDayNumber: Int = -1,
    val fridaySchedulingLotQueue: List<Int> = emptyList(),
    val fridaySchedulingCurrentQueuePos: Int = 0,
    val schedulingLotIndex: Int = 0,
    val pendingNextWeekSchedule: Map<String, WeeklySchedule>? = null,
    val timeOffRequests: List<TimeOffRequest> = emptyList(),
    val lastPtoRollDayNumber: Int = 0,
    val activeCallOutEvent: CallOutEvent? = null,
    val showVerticalMainMenu: Boolean = false,
    val pendingExpansionParcel: LandParcelState? = null,
    val lastSavedTimestampText: String = "Autosave Active (Every 2m)"
) {
    val activeGeneralManager: StaffGridToken?
        get() = foundingStaff.firstOrNull { !it.isTerminatedWalkingOff && !it.isOwner && it.role == StaffRole.GENERAL_MANAGER }

    val hasActiveGeneralManager: Boolean
        get() = activeGeneralManager != null

    val canUseGeneralManagerRole: Boolean
        get() = ownedRestaurants.size >= 2

    fun toActiveRestaurantInstance(lotIndexOverride: Int? = null): RestaurantInstance {
        val existing = ownedRestaurants.getOrNull(activeRestaurantIndex)
        val resolvedLotIndex = lotIndexOverride ?: existing?.lotIndex ?: activeRestaurantIndex
        val resolvedId = existing?.instanceId ?: "rest_lot_$resolvedLotIndex"
        return RestaurantInstance(
            instanceId = resolvedId,
            lotIndex = resolvedLotIndex,
            restaurantName = restaurantName,
            restaurantArchetype = restaurantArchetype,
            venueTier = venueTier,
            reputationStars = reputationStars,
            ratingHistory = ratingHistory,
            financialHistory = financialHistory,
            staffRoster = foundingStaff,
            hiringPipeline = hiringPipeline,
            stations = stations,
            environmentProps = environmentProps,
            availableSeating = availableSeating,
            activeInventory = inventory,
            activeCrates = activeCrates,
            activeTrash = activeTrash,
            pendingSupplyOrders = pendingSupplyOrders,
            cells = cells,
            parcels = parcels,
            unlockedParcelsMask = unlockedParcelsMask,
            activeBounds = activeBounds,
            entranceDoorCoord = entranceDoorCoord,
            selectedFloorTextureResId = selectedFloorTextureResId,
            unlockedRecipeIds = unlockedRecipeIds,
            activeMenuRecipeIds = activeMenuRecipeIds,
            recipePrices = recipePrices,
            recipeTrendMultipliers = recipeTrendMultipliers,
            recipeTrendHistory = recipeTrendHistory,
            dailySpecialRecipeId = dailySpecialRecipeId,
            patrons = patrons,
            blackboard = blackboard,
            pendingNextWeekSchedule = pendingNextWeekSchedule,
            timeOffRequests = timeOffRequests,
            gmAutoScheduleEnabled = gmAutoScheduleEnabled,
            gmAutoOrderSuppliesEnabled = gmAutoOrderSuppliesEnabled,
            gmAutoAdjustPricingEnabled = gmAutoAdjustPricingEnabled,
            shiftCashEarned = shiftCycle.shiftCashEarned,
            totalWagesPaid = shiftCycle.totalWagesPaid,
            dailyRevenueTax = shiftCycle.dailyRevenueTax,
            dailyPayrollTax = shiftCycle.dailyPayrollTax,
            dailyAccruedTaxes = shiftCycle.dailyAccruedTaxes,
            pendingPayroll = shiftCycle.pendingPayroll,
            accruedTaxes = shiftCycle.accruedTaxes,
            weeklyGrossRevenue = shiftCycle.weeklyGrossRevenue,
            weeklyReportRevenue = shiftCycle.weeklyReportRevenue,
            weeklyReportPayroll = shiftCycle.weeklyReportPayroll,
            weeklyReportTaxes = shiftCycle.weeklyReportTaxes,
            weeklyReportNetProfit = shiftCycle.weeklyReportNetProfit,
            netProfit = shiftCycle.netProfit
        )
    }

    fun withSyncedActiveRestaurant(): IsometricViewportUiState {
        val currentSnap = toActiveRestaurantInstance()
        val updatedList = if (ownedRestaurants.isEmpty()) {
            listOf(currentSnap)
        } else {
            val idx = activeRestaurantIndex.coerceIn(0, ownedRestaurants.lastIndex)
            ownedRestaurants.toMutableList().also { it[idx] = currentSnap }
        }
        val safeIdx = activeRestaurantIndex.coerceIn(0, (updatedList.size - 1).coerceAtLeast(0))
        return copy(
            ownedRestaurants = updatedList,
            activeRestaurantIndex = safeIdx
        )
    }
    val formattedInGameTime: String
        get() {
            val wrapped = ((inGameMinutes % (24 * 60)) + (24 * 60)) % (24 * 60)
            val hh = wrapped / 60
            val mm = wrapped % 60
            return "%02d:%02d".format(hh, mm)
        }

    val pendingPayroll: Int
        get() = shiftCycle.pendingPayroll

    val accruedTaxes: Int
        get() = shiftCycle.accruedTaxes

    val formattedCashBalance: String
        get() = if (cashBalance < 0) "-$${kotlin.math.abs(cashBalance)}" else "$$cashBalance"

    /**
     * Milestone 18.5 Section 2 — Active Restaurant Instance & Archetype Resolution:
     * Checks `activeRestaurantIndex` against `ownedRestaurants` so the Menu UI, Recipe Unlock UI,
     * Daily Special UI, and Supply UI always reflect the active restaurant's specific archetype.
     */
    val activeRestaurantInstance: RestaurantInstance?
        get() = ownedRestaurants.getOrNull(activeRestaurantIndex)

    val activeRestaurantArchetype: RestaurantArchetype
        get() = activeRestaurantInstance?.restaurantArchetype ?: restaurantArchetype

    val availableCatalogRecipes: List<Recipe>
        get() = Recipe.recipesForArchetype(activeRestaurantArchetype)

    fun isRecipeUnlocked(recipe: Recipe): Boolean =
        recipe.allowedArchetype == activeRestaurantArchetype && (recipe.id in unlockedRecipeIds)

    fun isRecipeOnActiveMenu(recipe: Recipe): Boolean =
        isRecipeUnlocked(recipe) && (recipe.id in activeMenuRecipeIds)

    val allUnlockedRecipes: List<Recipe>
        get() {
            val archetypeRecipes = availableCatalogRecipes
            val unlocked = archetypeRecipes.filter { isRecipeUnlocked(it) }
            return unlocked.ifEmpty {
                val defaultIds = Recipe.defaultUnlockedRecipeIdsForArchetype(activeRestaurantArchetype)
                archetypeRecipes.filter { it.id in defaultIds }.ifEmpty { archetypeRecipes.take(1) }
            }
        }

    val unlockedMenuRecipes: List<Recipe>
        get() {
            val unlocked = allUnlockedRecipes
            val active = unlocked.filter { it.id in activeMenuRecipeIds }
            return active.ifEmpty { unlocked }
        }

    /**
     * Milestone 18.5 Section 3 — Dynamic Ingredient Supply Filtering:
     * Iterates through the current active restaurant's available/unlocked recipes,
     * extracts the required raw ingredients for those specific dishes, and returns
     * the dynamic `Set<CulinaryIngredient>` rendered as purchasable options in the delivery menu.
     */
    val dynamicSupplyIngredients: Set<CulinaryIngredient>
        get() {
            val activeRecipes = (allUnlockedRecipes + availableCatalogRecipes).distinctBy { it.id }
            val result = LinkedHashSet<CulinaryIngredient>()
            for (recipe in activeRecipes) {
                result.addAll(recipe.requiredIngredients.keys)
                for (raw in recipe.ingredients) {
                    CulinaryIngredient.fromNameOrNull(raw)?.let { result.add(it) }
                }
            }
            return result
        }

    fun getRecipeBasePrice(recipe: Recipe): Int =
        (recipe.basePrice * restaurantArchetype.menuPriceMultiplier).roundToInt().coerceAtLeast(1)

    fun getRecipeMinAllowedPrice(recipe: Recipe): Int =
        (getRecipeBasePrice(recipe) * 0.5f).roundToInt().coerceAtLeast(1)

    fun getRecipeMaxAllowedPrice(recipe: Recipe): Int =
        (getRecipeBasePrice(recipe) * 3.0f).roundToInt().coerceAtLeast(2)

    fun getRecipeCurrentPrice(recipe: Recipe): Int =
        recipePrices[recipe.id] ?: getRecipeBasePrice(recipe)

    fun getRecipeTrendMultiplier(recipe: Recipe): Float =
        (recipeTrendMultipliers[recipe.id] ?: recipe.trendMultiplier).coerceIn(0.5f, 2.5f)

    fun getRecipeTrendHistory(recipe: Recipe): List<Float> {
        val raw = recipeTrendHistory[recipe.id]
        if (raw == null || raw.isEmpty()) {
            val cur = getRecipeTrendMultiplier(recipe)
            return List(30) { cur }
        }
        return if (raw.size >= 30) {
            raw.takeLast(30)
        } else {
            val pad = List(30 - raw.size) { raw.first() }
            pad + raw
        }
    }

    /**
     * Milestone 18.6 Section 3 — Forgiveness Perk:
     * A high trend (`> 1.5f`) overrides the `priceTolerance` walkout logic.
     * Players can hike prices on trending foods with ZERO penalty.
     */
    fun isRecipePriceToleranceForgiven(recipe: Recipe): Boolean =
        getRecipeTrendMultiplier(recipe) > 1.5f

    val activeDailySpecialRecipe: Recipe?
        get() = dailySpecialRecipeId?.let { id ->
            allUnlockedRecipes.firstOrNull { it.id == id }
        } ?: allUnlockedRecipes.firstOrNull()

    fun getRecipeEffectiveCookTime(recipe: Recipe): Float =
        recipe.cookTime * restaurantArchetype.cookTimeMultiplier

    /**
     * Milestone 15.0, 18.2 & 18.6 Pricing Elasticity Engine:
     * Calculates average markup ratio across the active unlocked menu relative to the archetype's
     * effective base price (1.0f = all at archetype basePrice, 1.5f = +50% markup, 0.5f = 50% discount).
     */
    val averageMarkup: Float
        get() {
            val recipes = unlockedMenuRecipes.ifEmpty { Recipe.masterCatalog }
            if (recipes.isEmpty()) return 1.0f
            val sumRatios = recipes.sumOf { recipe ->
                val current = getRecipeCurrentPrice(recipe).toDouble()
                val base = getRecipeBasePrice(recipe).coerceAtLeast(1).toDouble()
                current / base
            }
            return (sumRatios / recipes.size.toDouble()).toFloat().coerceIn(0.50f, 3.00f)
        }

    /**
     * Milestone 18.6 Section 3 — Effective Markup after Viral Trend (> 1.5f) Forgiveness Perk:
     * Any recipe with `trendMultiplier > 1.5f` that is priced above base has its markup penalty
     * forgiven (`1.0f`), overriding `priceTolerance` traffic & walkout penalties.
     */
    val effectiveToleranceMarkup: Float
        get() {
            val recipes = unlockedMenuRecipes.ifEmpty { Recipe.masterCatalog }
            if (recipes.isEmpty()) return 1.0f
            val sumRatios = recipes.sumOf { recipe ->
                val current = getRecipeCurrentPrice(recipe).toDouble()
                val base = getRecipeBasePrice(recipe).coerceAtLeast(1).toDouble()
                val ratio = current / base
                if (ratio > 1.0 && isRecipePriceToleranceForgiven(recipe)) {
                    1.0
                } else {
                    ratio
                }
            }
            return (sumRatios / recipes.size.toDouble()).toFloat().coerceIn(0.50f, 3.00f)
        }

    val effectiveTrafficRateFactor: Float
        get() = restaurantArchetype.computeTrafficRateFactor(effectiveToleranceMarkup)

    val effectivePatienceMarkupFactor: Float
        get() = restaurantArchetype.computePatienceMarkupFactor(effectiveToleranceMarkup)

    /**
     * Milestone 14.7 Monster Girl Codex Discovery Set:
     * Combines all species unlocked in [HiringPipelineState.unlockedSpecies] with any non-Owner
     * Monster Girl currently on the active [foundingStaff] roster.
     */
    val discoveredSpecies: Set<MonsterGirlSpecies>
        get() = hiringPipeline.unlockedSpecies +
            foundingStaff.filter { !it.isOwner }.map { it.species }.toSet()

    fun hasVipBeenDiscovered(vip: VIPType): Boolean =
        vip in discoveredVips

    val hasPendingApplication: Boolean
        get() = hiringPipeline.hasPendingApplication || hiringPipeline.onlineApplications.isNotEmpty()

    /**
     * QoL Polish Phase Section 3 — Blue Low-Stock Alert on Top-Right Menu Button:
     * True if any ingredient in the active inventory drops below 5 units.
     */
    val hasLowStockAlert: Boolean
        get() = inventory.hasLowStockAlert

    val activeReviewCandidate: ApplicantCandidate?
        get() {
            val targetId = hiringPipeline.activeReviewCandidateId ?: return null
            return hiringPipeline.onlineApplications.firstOrNull { it.candidateId == targetId }
                ?: hiringPipeline.walkInApplicants.firstOrNull { it.candidateId == targetId }
        }
}
