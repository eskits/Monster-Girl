package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.example.R
import com.example.model.EnvironmentAssetCategory
import com.example.model.EnvironmentAssetEntry
import com.example.model.EnvironmentPropFixture
import com.example.model.MonsterGirlSpecies
import com.example.model.RestaurantArchetype
import com.example.model.StationCategory
import com.example.model.StationFixture
import com.example.model.StationRole
import com.example.model.UniversalStylePalette

enum class IsoDirection(val dx: Int, val dy: Int) {
    SW(1, 0),   // Sprite 'a': front face / oven door points down-right (+X)
    SE(0, 1),   // Sprite 'b': front face / oven door points down-left (+Y)
    NW(0, -1),  // Sprite 'c': front face points up-right (-Y)
    NE(-1, 0);  // Sprite 'd': front face points up-left (-X)

    fun next(): IsoDirection = entries[(ordinal + 1) % entries.size]
}

enum class FurnitureCategory(val displayLabel: String) {
    STRUCTURE("Structure"),
    PREP("Prep"),
    COOKING("Cooking"),
    STORAGE("Storage"),
    APPLIANCE("Appliance"),
    SEATING("Seating"),
    TABLE("Table"),
    RECREATION("Recreation"),
    TABLETOP_DECOR("Tabletop Decor"),
    WALL_DECOR("Wall Decor"),
    FLOOR_DECOR("Floor Decor");

    companion object {
        /**
         * QoL Polish Phase Section 4 — Build Menu Sub-Categories:
         * Breaks "Appliances" into 3 distinct sub-categories in the UI:
         * - PREP (Cutting boards, mixers, graters, counters)
         * - COOKING (Stoves, fryers/grills, espresso machines)
         * - STORAGE (Fridges, shelves, cryo racks)
         */
        val shopFilterCategories: List<FurnitureCategory> = listOf(
            STRUCTURE,
            PREP,
            COOKING,
            STORAGE,
            SEATING,
            TABLE,
            RECREATION,
            TABLETOP_DECOR,
            WALL_DECOR,
            FLOOR_DECOR
        )
    }
}

data class AssetDefinition(
    val directionalSprites: Map<IsoDirection, Int>,
    val category: FurnitureCategory,
    val stationRole: StationRole = StationRole.NONE,
    val xOffset: Float = 0f,
    val yOffset: Float = 0f,
    val scale: Float = 1.0f,
    val gridWidth: Int = 1,
    val gridHeight: Int = 1,
    val price: Int = 150,
    val displayName: String = "",
    val rotationSprites: List<Int> = emptyList(),
    val activeInteractionSprites: Map<IsoDirection, Int> = emptyMap(),
    val activeInteractionRotationSprites: List<Int> = emptyList()
) {
    @DrawableRes
    fun getDrawableResId(
        direction: IsoDirection = IsoDirection.SW,
        rotationStep: Int = -1,
        isInteracting: Boolean = false
    ): Int {
        if (isInteracting) {
            if (activeInteractionSprites.isNotEmpty()) {
                return activeInteractionSprites[direction]
                    ?: activeInteractionSprites[IsoDirection.SW]
                    ?: activeInteractionSprites.values.firstOrNull()
                    ?: 0
            }
            if (rotationStep >= 0 && activeInteractionRotationSprites.isNotEmpty()) {
                return activeInteractionRotationSprites[rotationStep.mod(activeInteractionRotationSprites.size)]
            }
        }
        if (rotationStep >= 0 && rotationSprites.size > 4) {
            return rotationSprites[rotationStep.mod(rotationSprites.size)]
        }
        return directionalSprites[direction]
            ?: directionalSprites[IsoDirection.SW]
            ?: directionalSprites.values.firstOrNull()
            ?: 0
    }

    @get:DrawableRes
    val drawableResId: Int
        get() = getDrawableResId(IsoDirection.SW)
}

object AssetRegistry {
    /**
     * Strict Isometric Anchoring:
     * All hardcoded manual `yOffset` values are removed (0f) because cropped floor sprites anchor
     * directly at `(tileScreenX - image.width / 2, tileScreenY - image.height)`, and `TABLETOP_DECOR`
     * items apply `counterSurfaceHeight` in the rendering loop.
     */
    const val GLOBAL_APPLIANCE_STRUCTURE_Y_OFFSET: Float = 0f

    private val _allAssets = LinkedHashMap<String, AssetDefinition>()
    val allAssets: Map<String, AssetDefinition>
        get() = _allAssets

    @Volatile
    private var isInitialized = false

    private data class BaseBundleSpec(
        val baseName: String,
        val category: FurnitureCategory,
        val yOffset: Float = 0f,
        val xOffset: Float = 0f,
        val scale: Float = 1.0f,
        val gridWidth: Int = 1,
        val gridHeight: Int = 1,
        val stationRole: StationRole = resolveStationRole(baseName, category)
    )

    // Direction suffix candidates: a=SW, b=SE, c=NW, d=NE (plus _a.._d and bare baseName fallback)
    private val directionSuffixCandidates = listOf(
        IsoDirection.SW to listOf("a", "_a", ""),
        IsoDirection.SE to listOf("b", "_b"),
        IsoDirection.NW to listOf("c", "_c"),
        IsoDirection.NE to listOf("d", "_d")
    )

    /**
     * Milestone 11 StationRole Classifier:
     * - Fridges & Shelves -> [StationRole.STORAGE]
     * - Counters & Cutting Boards (and food prep processors/mixers/blenders) -> [StationRole.PREP]
     * - Stoves & Microwaves (and hotplates/grills/toasters/ricecookers) -> [StationRole.COOK]
     * - Everything else -> [StationRole.NONE]
     */
    fun resolveStationRole(baseName: String, category: FurnitureCategory? = null): StationRole {
        val key = baseName.lowercase()
        return when {
            // STORAGE: Fridges, Shelves, Racks, Spice Racks, Cabinets, Kegs
            key.startsWith("fridge") ||
                key.startsWith("shelf") ||
                key.startsWith("spicerack") ||
                key.startsWith("cabinet") ||
                key.startsWith("rack") ||
                key.startsWith("keg") -> StationRole.STORAGE

            // Milestone 14 Specific Tabletop Prep Tools:
            // - Cutting Board (Tag: PREP_CHOP)
            // - Cheese Grater (Tag: PREP_GRATE)
            // - Pestle & Mortar (Tag: PREP_CRUSH)
            key.startsWith("board") || key == "cutting_board" -> StationRole.PREP_CHOP
            key.startsWith("grater") || key == "cheese_grater" -> StationRole.PREP_GRATE
            key.startsWith("pestle") || key == "pestle_mortar" -> StationRole.PREP_CRUSH

            // Milestone 14 Specific Appliance:
            // - Espresso Machine (Tag: BREW)
            key.startsWith("coffeemachine") || key == "espresso_machine" -> StationRole.BREW

            // PREP: Counters, Food Processors, Mixers, Blenders
            key.startsWith("counter") ||
                key.startsWith("processor") ||
                key.startsWith("mixer") ||
                key.startsWith("blender") -> StationRole.PREP

            // COOK: Stoves/Cookers (excluding cookerhood), Microwaves, Hotplates, Grills, Toasters, Rice Cookers
            (key.startsWith("cooker") && !key.startsWith("cookerhood")) ||
                key.startsWith("microwave") ||
                key.startsWith("hotplate") ||
                key.startsWith("portablecooker") ||
                key.startsWith("minigrill") ||
                key.startsWith("sg_") ||
                key.startsWith("toaster") ||
                key.startsWith("ricecooker") -> StationRole.COOK

            else -> StationRole.NONE
        }
    }

    private val baseItemSpecs = listOf(
        // === STRUCTURES ===
        BaseBundleSpec("wall01", FurnitureCategory.STRUCTURE, stationRole = StationRole.NONE),
        BaseBundleSpec("door01", FurnitureCategory.STRUCTURE, stationRole = StationRole.NONE),

        // === TABLES (2x1 = scale 1.0f, 1x1 = scale 0.85f) ===
        BaseBundleSpec("table01", FurnitureCategory.TABLE, scale = 1.0f, gridWidth = 2, gridHeight = 1),
        BaseBundleSpec("table02", FurnitureCategory.TABLE, scale = 1.0f, gridWidth = 2, gridHeight = 1),
        BaseBundleSpec("table03", FurnitureCategory.TABLE, scale = 1.0f, gridWidth = 2, gridHeight = 1),
        BaseBundleSpec("table04", FurnitureCategory.TABLE, scale = 1.0f, gridWidth = 2, gridHeight = 1),
        BaseBundleSpec("table02c", FurnitureCategory.TABLE, scale = 0.85f, gridWidth = 1, gridHeight = 1),
        BaseBundleSpec("table03c", FurnitureCategory.TABLE, scale = 0.85f, gridWidth = 1, gridHeight = 1),
        BaseBundleSpec("table04c", FurnitureCategory.TABLE, scale = 0.85f, gridWidth = 1, gridHeight = 1),
        BaseBundleSpec("table05a", FurnitureCategory.TABLE, scale = 0.85f, gridWidth = 1, gridHeight = 1),
        BaseBundleSpec("table06", FurnitureCategory.TABLE, scale = 0.85f, gridWidth = 1, gridHeight = 1),
        BaseBundleSpec("table06b", FurnitureCategory.TABLE, scale = 0.85f, gridWidth = 1, gridHeight = 1),

        // === SEATING ===
        BaseBundleSpec("chair01", FurnitureCategory.SEATING),
        BaseBundleSpec("chair02", FurnitureCategory.SEATING),
        BaseBundleSpec("chair03", FurnitureCategory.SEATING),
        BaseBundleSpec("chair04", FurnitureCategory.SEATING),
        BaseBundleSpec("stool01", FurnitureCategory.SEATING),
        BaseBundleSpec("stool02", FurnitureCategory.SEATING),
        BaseBundleSpec("stool03", FurnitureCategory.SEATING),

        // === RECREATION (Break Room Recovery Furniture) ===
        BaseBundleSpec("break_couch01", FurnitureCategory.RECREATION),
        BaseBundleSpec("break_coffee01", FurnitureCategory.RECREATION),
        BaseBundleSpec("break_table01", FurnitureCategory.RECREATION, scale = 0.8f),
        BaseBundleSpec("break_snack01", FurnitureCategory.RECREATION),

        // === COUNTERS (PREP) & SINKS ===
        BaseBundleSpec("counter01", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("counter01_c", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("counter01_e", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("counter02", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("counter02_c", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("counter02_e", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("counter03", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("counter03_c", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("counter03_e", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("counter04", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("counter04_c", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("counter04_e", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("counter05", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("counter05_c", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("counter05_e", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("counter06", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("counter06_c", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("counter06_e", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("sink01", FurnitureCategory.APPLIANCE, stationRole = StationRole.NONE),
        BaseBundleSpec("sink02", FurnitureCategory.APPLIANCE, stationRole = StationRole.NONE),
        BaseBundleSpec("sink03", FurnitureCategory.APPLIANCE, stationRole = StationRole.NONE),
        BaseBundleSpec("sink04", FurnitureCategory.APPLIANCE, stationRole = StationRole.NONE),
        BaseBundleSpec("sink05", FurnitureCategory.APPLIANCE, stationRole = StationRole.NONE),

        // === MAJOR APPLIANCES ===
        BaseBundleSpec("fridge01", FurnitureCategory.APPLIANCE, stationRole = StationRole.STORAGE),
        BaseBundleSpec("fridge02", FurnitureCategory.APPLIANCE, stationRole = StationRole.STORAGE),
        BaseBundleSpec("fridge03", FurnitureCategory.APPLIANCE, stationRole = StationRole.STORAGE),
        BaseBundleSpec("cookeryellow01", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("cookeryellow02", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("cookerblack01", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("cookerblack02", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("cookerred01", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("cookerred02", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("cookersteel01", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("cookersteel02", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("cookerwhite01", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("cookerwhite02", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),

        // === SMALL APPLIANCES ===
        BaseBundleSpec("hotplate01", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("hotplate02", FurnitureCategory.TABLETOP_DECOR, stationRole = StationRole.COOK),
        BaseBundleSpec("portablecooker", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("microwave01", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("microwave02", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("microwave03", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("microwave04", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("minigrill01", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("minigrill02", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("toaster01", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("toaster02", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("steamkettle01", FurnitureCategory.APPLIANCE),
        BaseBundleSpec("steamkettle02", FurnitureCategory.APPLIANCE),
        BaseBundleSpec("electrickettle01", FurnitureCategory.APPLIANCE),
        BaseBundleSpec("electrickettle02", FurnitureCategory.APPLIANCE),
        BaseBundleSpec("electrickettle03", FurnitureCategory.APPLIANCE),
        BaseBundleSpec("electrickettle04", FurnitureCategory.APPLIANCE),
        BaseBundleSpec("ricecooker01", FurnitureCategory.APPLIANCE, stationRole = StationRole.COOK),
        BaseBundleSpec("coffeemachine01", FurnitureCategory.TABLETOP_DECOR, stationRole = StationRole.BREW),
        BaseBundleSpec("coffeemachine02", FurnitureCategory.TABLETOP_DECOR, stationRole = StationRole.BREW),
        BaseBundleSpec("coffeemachine03", FurnitureCategory.TABLETOP_DECOR, stationRole = StationRole.BREW),
        BaseBundleSpec("coffeepot01", FurnitureCategory.APPLIANCE),
        BaseBundleSpec("pot02", FurnitureCategory.APPLIANCE),
        BaseBundleSpec("processor01", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("processor02", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("processor03", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("processor04", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("blender01", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("blender02", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("blender03", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("blender04", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("blender05", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("blender06", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("blender07", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("blender08", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("blender09", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("mixer01", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("mixer02", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("mixer03", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("mixer04", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("mixer05", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("mixer06", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("mixer07", FurnitureCategory.APPLIANCE, stationRole = StationRole.PREP),
        BaseBundleSpec("scales01", FurnitureCategory.APPLIANCE),

        // === WALL DECOR (Shelves & Spice Racks = STORAGE) ===
        BaseBundleSpec("cookerhood01", FurnitureCategory.WALL_DECOR, stationRole = StationRole.NONE),
        BaseBundleSpec("cookerhood02", FurnitureCategory.WALL_DECOR, stationRole = StationRole.NONE),
        BaseBundleSpec("shelf01", FurnitureCategory.WALL_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("shelf02", FurnitureCategory.WALL_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("shelf03", FurnitureCategory.WALL_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("shelf04", FurnitureCategory.WALL_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("shelf05", FurnitureCategory.WALL_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("shelf06", FurnitureCategory.WALL_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("shelf07", FurnitureCategory.WALL_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("shelf08", FurnitureCategory.WALL_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("shelf09", FurnitureCategory.WALL_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("shelf10", FurnitureCategory.WALL_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("shelf12", FurnitureCategory.WALL_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("shelf13", FurnitureCategory.WALL_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("shelf14", FurnitureCategory.WALL_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("spicerack01", FurnitureCategory.WALL_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("spicerack02", FurnitureCategory.WALL_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("spicerack03", FurnitureCategory.WALL_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("spicerack04", FurnitureCategory.WALL_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("spicerack05", FurnitureCategory.WALL_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("panrack01", FurnitureCategory.WALL_DECOR, stationRole = StationRole.NONE),
        BaseBundleSpec("panrack02", FurnitureCategory.WALL_DECOR, stationRole = StationRole.NONE),

        // === FLOOR DECOR & MISC KITCHENWARE (Cabinets & Racks = STORAGE) ===
        BaseBundleSpec("cabinet01", FurnitureCategory.FLOOR_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("cabinet01c", FurnitureCategory.FLOOR_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("cabinet01e", FurnitureCategory.FLOOR_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("cabinet01g", FurnitureCategory.FLOOR_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("cabinet02", FurnitureCategory.FLOOR_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("cabinet02c", FurnitureCategory.FLOOR_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("cabinet02e", FurnitureCategory.FLOOR_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("cabinet02g", FurnitureCategory.FLOOR_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("keg01", FurnitureCategory.FLOOR_DECOR, stationRole = StationRole.STORAGE),
        BaseBundleSpec("wastebin01", FurnitureCategory.FLOOR_DECOR, stationRole = StationRole.NONE),
        BaseBundleSpec("wastebin02", FurnitureCategory.FLOOR_DECOR, stationRole = StationRole.NONE),
        BaseBundleSpec("rack01", FurnitureCategory.FLOOR_DECOR, stationRole = StationRole.STORAGE),

        // === TABLETOP DECOR (Cutting Board = PREP_CHOP, Cheese Grater = PREP_GRATE, Pestle & Mortar = PREP_CRUSH, Espresso Machine = BREW) ===
        BaseBundleSpec("board01", FurnitureCategory.TABLETOP_DECOR, stationRole = StationRole.PREP_CHOP),
        BaseBundleSpec("board02", FurnitureCategory.TABLETOP_DECOR, stationRole = StationRole.PREP_CHOP),
        BaseBundleSpec("board03", FurnitureCategory.TABLETOP_DECOR, stationRole = StationRole.PREP_CHOP),
        BaseBundleSpec("board04a", FurnitureCategory.TABLETOP_DECOR, stationRole = StationRole.PREP_CHOP),
        BaseBundleSpec("breadbin01", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("breadbin02", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("breadbin03", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("breadbin04", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("knives01", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("papertowel01", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("pestlemortar01", FurnitureCategory.TABLETOP_DECOR, stationRole = StationRole.PREP_CRUSH),
        BaseBundleSpec("spoonpot", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("coaster", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("grater", FurnitureCategory.TABLETOP_DECOR, stationRole = StationRole.PREP_GRATE),
        BaseBundleSpec("traywood01", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("traywood02", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("tray01", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("tray02", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("green", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("ketchup", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("mustard", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("soy", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("sugarbowl", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("pepper01", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("pepper02", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("salt01", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("salt02", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("mug01", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("plate01", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("bowl01", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("bowl02", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("bowl04", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("fruitbowl01", FurnitureCategory.TABLETOP_DECOR),
        BaseBundleSpec("fruitbowl02", FurnitureCategory.TABLETOP_DECOR)
    )

    private val baseSpecMap: Map<String, BaseBundleSpec> = baseItemSpecs.associateBy { it.baseName }

    fun computePriceForItem(baseName: String, category: FurnitureCategory, gridWidth: Int = 1): Int {
        return when {
            baseName == "wall01" -> 75
            baseName == "door01" -> 115
            baseName.startsWith("cooker") && !baseName.startsWith("cookerhood") -> 420
            baseName.startsWith("fridge") -> 380
            baseName.startsWith("counter") -> 220
            baseName.startsWith("sink") -> 250
            baseName.startsWith("table") -> if (gridWidth >= 2) 320 else 190
            baseName.startsWith("chair") || baseName.startsWith("stool") -> 110
            baseName.startsWith("cookerhood") -> 230
            baseName.startsWith("shelf") || baseName.startsWith("spicerack") || baseName.startsWith("panrack") -> 145
            baseName.startsWith("cabinet") || baseName.startsWith("keg") || baseName.startsWith("rack") -> 185
            baseName.startsWith("wastebin") -> 95
            category == FurnitureCategory.STRUCTURE -> 85
            category == FurnitureCategory.APPLIANCE -> 165
            category == FurnitureCategory.TABLE -> 240
            category == FurnitureCategory.RECREATION -> 195
            category == FurnitureCategory.TABLETOP_DECOR -> 65
            category == FurnitureCategory.SEATING -> 110
            category == FurnitureCategory.WALL_DECOR -> 150
            category == FurnitureCategory.FLOOR_DECOR -> 130
            else -> 120
        }
    }

    fun formatShopDisplayName(baseName: String): String {
        if (baseName == "wall01") {
            return "Cutaway Partition Wall (Blocks Path)"
        }
        if (baseName == "door01") {
            return "Passable Room Doorway (Passable)"
        }
        if (baseName == "board01" || baseName == "cutting_board") {
            return "Cutting Board [PREP_CHOP]"
        }
        if (baseName.startsWith("board")) {
            val suffix = baseName.removePrefix("board")
            return "Cutting Board #$suffix [PREP_CHOP]"
        }
        if (baseName == "grater" || baseName == "cheese_grater") {
            return "Cheese Grater [PREP_GRATE]"
        }
        if (baseName.startsWith("pestlemortar") || baseName == "pestle_mortar") {
            return "Pestle & Mortar [PREP_CRUSH]"
        }
        if (baseName == "coffeemachine01" || baseName == "espresso_machine") {
            return "Espresso Machine [BREW]"
        }
        if (baseName.startsWith("coffeemachine")) {
            val suffix = baseName.removePrefix("coffeemachine")
            return "Espresso Machine #$suffix [BREW]"
        }
        if (baseName.startsWith("wastebin")) {
            val suffix = baseName.removePrefix("wastebin")
            return "Trash Bin #$suffix ($baseName)"
        }
        val cleaned = baseName.replace("_", " ")
        val split = cleaned.replace(Regex("([a-zA-Z])([0-9])"), "$1 #$2")
        return split.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }

    /**
     * Milestone 11.6 Manual Asset Overrides:
     * Explicitly defines:
     * 1. 2x1 Tables (`scale = 1.0f`, `gridWidth = 2`, `gridHeight = 1`): `table01a/b`, `table02a/b`, `table03a/b`, `table04a/b`
     * 2. 1x1 Tables (`scale = 0.5f` to shrink them, `gridWidth = 1`, `gridHeight = 1`): `table02c`, `table03c`, `table04c`, `table05a`, `table06`, `table06b`
     * 3. Distinct Cabinets & Counters that were previously merged by the auto-loader.
     */
    private fun registerManualOverrides() {
        fun singleSpriteMap(@DrawableRes resId: Int): Map<IsoDirection, Int> = mapOf(
            IsoDirection.SW to resId,
            IsoDirection.SE to resId,
            IsoDirection.NW to resId,
            IsoDirection.NE to resId
        )

        fun pairSpriteMap(@DrawableRes swRes: Int, @DrawableRes seRes: Int): Map<IsoDirection, Int> = mapOf(
            IsoDirection.SW to swRes,
            IsoDirection.SE to seRes,
            IsoDirection.NW to swRes,
            IsoDirection.NE to seRes
        )

        fun quadSpriteMap(
            @DrawableRes aRes: Int,
            @DrawableRes bRes: Int,
            @DrawableRes cRes: Int,
            @DrawableRes dRes: Int
        ): Map<IsoDirection, Int> = mapOf(
            IsoDirection.SW to aRes,
            IsoDirection.SE to bRes,
            IsoDirection.NW to cRes,
            IsoDirection.NE to dRes
        )

        // 1. 2x1 Tables (Scale 1.0f): Group table01a/b, table02a/b, table03a/b, table04a/b ONLY (do not merge c!)
        _allAssets["table01"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.table01a, R.drawable.table01b),
            category = FurnitureCategory.TABLE,
            stationRole = StationRole.NONE,
            yOffset = 0f,
            scale = 1.0f,
            gridWidth = 2,
            gridHeight = 1,
            price = 320,
            displayName = "2x1 Banquet Table #01 (a/b)"
        )
        _allAssets["table02"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.table02a, R.drawable.table02b),
            category = FurnitureCategory.TABLE,
            stationRole = StationRole.NONE,
            yOffset = 0f,
            scale = 1.0f,
            gridWidth = 2,
            gridHeight = 1,
            price = 320,
            displayName = "2x1 Classic Diner Table #02 (a/b)"
        )
        _allAssets["table03"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.table03a, R.drawable.table03b),
            category = FurnitureCategory.TABLE,
            stationRole = StationRole.NONE,
            yOffset = 0f,
            scale = 1.0f,
            gridWidth = 2,
            gridHeight = 1,
            price = 320,
            displayName = "2x1 Bistro Booth Table #03 (a/b)"
        )
        _allAssets["table04"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.table04a, R.drawable.table04b),
            category = FurnitureCategory.TABLE,
            stationRole = StationRole.NONE,
            yOffset = 0f,
            scale = 1.0f,
            gridWidth = 2,
            gridHeight = 1,
            price = 320,
            displayName = "2x1 Sommelier Table #04 (a/b)"
        )

        // 2. 1x1 Tables (Scale 0.85f): Explicitly map table02c, table03c, table04c, table05a, table06, table06b
        _allAssets["table02c"] = AssetDefinition(
            directionalSprites = singleSpriteMap(R.drawable.table02c),
            category = FurnitureCategory.TABLE,
            stationRole = StationRole.NONE,
            yOffset = 0f,
            scale = 0.85f,
            gridWidth = 1,
            gridHeight = 1,
            price = 190,
            displayName = "1x1 Compact Table (table02c • 0.85x)"
        )
        _allAssets["table03c"] = AssetDefinition(
            directionalSprites = singleSpriteMap(R.drawable.table03c),
            category = FurnitureCategory.TABLE,
            stationRole = StationRole.NONE,
            yOffset = 0f,
            scale = 0.85f,
            gridWidth = 1,
            gridHeight = 1,
            price = 190,
            displayName = "1x1 Compact Table (table03c • 0.85x)"
        )
        _allAssets["table04c"] = AssetDefinition(
            directionalSprites = singleSpriteMap(R.drawable.table04c),
            category = FurnitureCategory.TABLE,
            stationRole = StationRole.NONE,
            yOffset = 0f,
            scale = 0.85f,
            gridWidth = 1,
            gridHeight = 1,
            price = 190,
            displayName = "1x1 Compact Table (table04c • 0.85x)"
        )
        _allAssets["table05a"] = AssetDefinition(
            directionalSprites = singleSpriteMap(R.drawable.table05a),
            category = FurnitureCategory.TABLE,
            stationRole = StationRole.NONE,
            yOffset = 0f,
            scale = 0.85f,
            gridWidth = 1,
            gridHeight = 1,
            price = 190,
            displayName = "1x1 Round Cafe Table (table05a • 0.85x)"
        )
        _allAssets["table06"] = AssetDefinition(
            directionalSprites = singleSpriteMap(R.drawable.table06),
            category = FurnitureCategory.TABLE,
            stationRole = StationRole.NONE,
            yOffset = 0f,
            scale = 0.85f,
            gridWidth = 1,
            gridHeight = 1,
            price = 190,
            displayName = "1x1 Square Bistro Table (table06 • 0.85x)"
        )
        _allAssets["table06b"] = AssetDefinition(
            directionalSprites = singleSpriteMap(R.drawable.table06b),
            category = FurnitureCategory.TABLE,
            stationRole = StationRole.NONE,
            yOffset = 0f,
            scale = 0.85f,
            gridWidth = 1,
            gridHeight = 1,
            price = 190,
            displayName = "1x1 Dark Bistro Table (table06b • 0.85x)"
        )

        // 2A. SEATING Category Items: Align chair directional sprites so visual seat facing matches Rotation (N/S/E/W):
        // - NORTH (IsoDirection.NW: x, y - 1) -> dRes (seat faces Up-Right / North)
        // - SOUTH (IsoDirection.SE: x, y + 1) -> aRes (seat faces Down-Left / South)
        // - EAST  (IsoDirection.SW: x + 1, y) -> bRes (seat faces Down-Right / East)
        // - WEST  (IsoDirection.NE: x - 1, y) -> cRes (seat faces Up-Left / West)
        fun chairQuadSpriteMap(
            @DrawableRes aRes: Int,
            @DrawableRes bRes: Int,
            @DrawableRes cRes: Int,
            @DrawableRes dRes: Int
        ): Map<IsoDirection, Int> = mapOf(
            IsoDirection.NW to dRes, // NORTH -> (x, y - 1)
            IsoDirection.SE to aRes, // SOUTH -> (x, y + 1)
            IsoDirection.SW to bRes, // EAST  -> (x + 1, y)
            IsoDirection.NE to cRes  // WEST  -> (x - 1, y)
        )

        _allAssets["chair01"] = AssetDefinition(
            directionalSprites = chairQuadSpriteMap(R.drawable.chair01a, R.drawable.chair01b, R.drawable.chair01c, R.drawable.chair01d),
            rotationSprites = emptyList(),
            category = FurnitureCategory.SEATING,
            stationRole = StationRole.NONE,
            yOffset = 0f,
            scale = 1.0f,
            gridWidth = 1,
            gridHeight = 1,
            price = 110,
            displayName = "Classic Diner Chair #01"
        )
        _allAssets["chair02"] = AssetDefinition(
            directionalSprites = chairQuadSpriteMap(R.drawable.chair02a, R.drawable.chair02b, R.drawable.chair02c, R.drawable.chair02d),
            rotationSprites = emptyList(),
            category = FurnitureCategory.SEATING,
            stationRole = StationRole.NONE,
            yOffset = 0f,
            scale = 1.0f,
            gridWidth = 1,
            gridHeight = 1,
            price = 110,
            displayName = "Teal Bistro Chair #02"
        )
        _allAssets["chair03"] = AssetDefinition(
            directionalSprites = chairQuadSpriteMap(R.drawable.chair03a, R.drawable.chair03b, R.drawable.chair03c, R.drawable.chair03d),
            rotationSprites = emptyList(),
            category = FurnitureCategory.SEATING,
            stationRole = StationRole.NONE,
            yOffset = 0f,
            scale = 1.0f,
            gridWidth = 1,
            gridHeight = 1,
            price = 110,
            displayName = "Slate Café Chair #03"
        )
        _allAssets["chair04"] = AssetDefinition(
            directionalSprites = chairQuadSpriteMap(R.drawable.chair04a, R.drawable.chair04b, R.drawable.chair04c, R.drawable.chair04d),
            rotationSprites = emptyList(),
            category = FurnitureCategory.SEATING,
            stationRole = StationRole.NONE,
            yOffset = 0f,
            scale = 1.0f,
            gridWidth = 1,
            gridHeight = 1,
            price = 110,
            displayName = "Maple Dining Chair #04"
        )

        // 2B. RECREATION Category Items (for Break Room Zone)
        _allAssets["break_couch01"] = AssetDefinition(
            directionalSprites = chairQuadSpriteMap(R.drawable.chair04a, R.drawable.chair04b, R.drawable.chair04c, R.drawable.chair04d),
            category = FurnitureCategory.RECREATION,
            stationRole = StationRole.NONE,
            yOffset = 0f,
            scale = 1.0f,
            gridWidth = 1,
            gridHeight = 1,
            price = 210,
            displayName = "Break Room Recovery Lounge Chair"
        )
        _allAssets["break_coffee01"] = AssetDefinition(
            directionalSprites = quadSpriteMap(R.drawable.coffeemachine01a, R.drawable.coffeemachine01b, R.drawable.coffeemachine01c, R.drawable.coffeemachine01d),
            category = FurnitureCategory.RECREATION,
            stationRole = StationRole.NONE,
            yOffset = 0f,
            scale = 1.0f,
            gridWidth = 1,
            gridHeight = 1,
            price = 240,
            displayName = "Break Room Espresso Station"
        )
        _allAssets["break_table01"] = AssetDefinition(
            directionalSprites = singleSpriteMap(R.drawable.table05a),
            category = FurnitureCategory.RECREATION,
            stationRole = StationRole.NONE,
            yOffset = 0f,
            scale = 0.8f,
            gridWidth = 1,
            gridHeight = 1,
            price = 180,
            displayName = "Break Room Card & Tea Table (0.8x)"
        )
        _allAssets["break_snack01"] = AssetDefinition(
            directionalSprites = singleSpriteMap(R.drawable.fruitbowl01),
            category = FurnitureCategory.RECREATION,
            stationRole = StationRole.NONE,
            yOffset = 0f,
            scale = 1.0f,
            gridWidth = 1,
            gridHeight = 1,
            price = 140,
            displayName = "Staff Refreshment Snack Bowl"
        )

        // 3. Cabinets: Hardcode distinct types/colors that were accidentally merged by the auto-loader
        _allAssets["cabinet01"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.cabinet01a, R.drawable.cabinet01b),
            category = FurnitureCategory.FLOOR_DECOR,
            stationRole = StationRole.STORAGE,
            yOffset = 0f,
            scale = 1.0f,
            price = 185,
            displayName = "Oak Pantry Cabinet (cabinet01a/b)"
        )
        _allAssets["cabinet01c"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.cabinet01c, R.drawable.cabinet01d),
            category = FurnitureCategory.FLOOR_DECOR,
            stationRole = StationRole.STORAGE,
            yOffset = 0f,
            scale = 1.0f,
            price = 185,
            displayName = "Walnut Pantry Cabinet (cabinet01c/d)"
        )
        _allAssets["cabinet01e"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.cabinet01e, R.drawable.cabinet01f),
            category = FurnitureCategory.FLOOR_DECOR,
            stationRole = StationRole.STORAGE,
            yOffset = 0f,
            scale = 1.0f,
            price = 185,
            displayName = "Cream Pantry Cabinet (cabinet01e/f)"
        )
        _allAssets["cabinet01g"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.cabinet01g, R.drawable.cabinet01h),
            category = FurnitureCategory.FLOOR_DECOR,
            stationRole = StationRole.STORAGE,
            yOffset = 0f,
            scale = 1.0f,
            price = 185,
            displayName = "Slate Pantry Cabinet (cabinet01g/h)"
        )
        _allAssets["cabinet02"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.cabinet02a, R.drawable.cabinet02b),
            category = FurnitureCategory.FLOOR_DECOR,
            stationRole = StationRole.STORAGE,
            yOffset = 0f,
            scale = 1.0f,
            price = 195,
            displayName = "Tall Display Cabinet (cabinet02a/b)"
        )
        _allAssets["cabinet02c"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.cabinet02c, R.drawable.cabinet02d),
            category = FurnitureCategory.FLOOR_DECOR,
            stationRole = StationRole.STORAGE,
            yOffset = 0f,
            scale = 1.0f,
            price = 195,
            displayName = "Mahogany Display Cabinet (cabinet02c/d)"
        )
        _allAssets["cabinet02e"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.cabinet02e, R.drawable.cabinet02f),
            category = FurnitureCategory.FLOOR_DECOR,
            stationRole = StationRole.STORAGE,
            yOffset = 0f,
            scale = 1.0f,
            price = 195,
            displayName = "Ivory Display Cabinet (cabinet02e/f)"
        )
        _allAssets["cabinet02g"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.cabinet02g, R.drawable.cabinet02h),
            category = FurnitureCategory.FLOOR_DECOR,
            stationRole = StationRole.STORAGE,
            yOffset = 0f,
            scale = 1.0f,
            price = 195,
            displayName = "Crimson Display Cabinet (cabinet02g/h)"
        )

        // 4. Modular Counters (Milestone 16.3 Explicit 5-Sprite Rotation Mapping):
        // Each counter group maps [front1, front2, G, H, I] in rotationSprites and maps SW/SE/NW/NE to the first 4.
        fun registerCounterVariant(
            key: String,
            displayLabel: String,
            @DrawableRes s1: Int,
            @DrawableRes s2: Int,
            @DrawableRes gRes: Int,
            @DrawableRes hRes: Int,
            @DrawableRes iRes: Int
        ) {
            val fiveSprites = listOf(s1, s2, gRes, hRes, iRes)
            _allAssets[key] = AssetDefinition(
                directionalSprites = quadSpriteMap(s1, s2, gRes, hRes),
                rotationSprites = fiveSprites,
                category = FurnitureCategory.APPLIANCE,
                stationRole = StationRole.PREP,
                yOffset = 0f,
                scale = 1.0f,
                price = 220,
                displayName = displayLabel
            )
        }

        // Counter 01:
        // Group 1: Counter01_a, Counter01_B, Counter01_G, Counter01_H, Counter01_I
        // Group 2: Counter01_C, Counter01_d, Counter01_G, Counter01_H, Counter01_I
        // Group 3: Counter01_E, Counter01_F, Counter01_G, Counter01_H, Counter01_I
        registerCounterVariant(
            key = "counter01",
            displayLabel = "Prep Counter #01 (a, B, G, H, I)",
            s1 = R.drawable.counter01_a,
            s2 = R.drawable.counter01_b,
            gRes = R.drawable.counter01_g,
            hRes = R.drawable.counter01_h,
            iRes = R.drawable.counter01_i
        )
        registerCounterVariant(
            key = "counter01_c",
            displayLabel = "Prep Counter #01 Variant C/d (C, d, G, H, I)",
            s1 = R.drawable.counter01_c,
            s2 = R.drawable.counter01_d,
            gRes = R.drawable.counter01_g,
            hRes = R.drawable.counter01_h,
            iRes = R.drawable.counter01_i
        )
        registerCounterVariant(
            key = "counter01_e",
            displayLabel = "Prep Counter #01 Variant E/F (E, F, G, H, I)",
            s1 = R.drawable.counter01_e,
            s2 = R.drawable.counter01_f,
            gRes = R.drawable.counter01_g,
            hRes = R.drawable.counter01_h,
            iRes = R.drawable.counter01_i
        )

        // Counter 02:
        // Group 1: Counter02_a, Counter02_B, Counter02_G, Counter02_H, Counter02_I
        // Group 2: Counter02_C, Counter02_d, Counter02_G, Counter02_H, Counter02_I
        // Group 3: Counter02_E, Counter02_F, Counter02_G, Counter02_H, Counter02_I
        registerCounterVariant(
            key = "counter02",
            displayLabel = "Prep Counter #02 (a, B, G, H, I)",
            s1 = R.drawable.counter02_a,
            s2 = R.drawable.counter02_b,
            gRes = R.drawable.counter02_g,
            hRes = R.drawable.counter02_h,
            iRes = R.drawable.counter02_i
        )
        registerCounterVariant(
            key = "counter02_c",
            displayLabel = "Prep Counter #02 Variant C/d (C, d, G, H, I)",
            s1 = R.drawable.counter02_c,
            s2 = R.drawable.counter02_d,
            gRes = R.drawable.counter02_g,
            hRes = R.drawable.counter02_h,
            iRes = R.drawable.counter02_i
        )
        registerCounterVariant(
            key = "counter02_e",
            displayLabel = "Prep Counter #02 Variant E/F (E, F, G, H, I)",
            s1 = R.drawable.counter02_e,
            s2 = R.drawable.counter02_f,
            gRes = R.drawable.counter02_g,
            hRes = R.drawable.counter02_h,
            iRes = R.drawable.counter02_i
        )

        // Counter 03:
        // Group 1: Counter03_a, Counter03_B, Counter03_G, Counter03_H, Counter03_I
        // Group 2: Counter03_C, Counter03_d, Counter03_G, Counter03_H, Counter03_I
        // Group 3: Counter03_E, Counter03_F, Counter03_G, Counter03_H, Counter03_I
        registerCounterVariant(
            key = "counter03",
            displayLabel = "Prep Counter #03 (a, B, G, H, I)",
            s1 = R.drawable.counter03_a,
            s2 = R.drawable.counter03_b,
            gRes = R.drawable.counter03_g,
            hRes = R.drawable.counter03_h,
            iRes = R.drawable.counter03_i
        )
        registerCounterVariant(
            key = "counter03_c",
            displayLabel = "Prep Counter #03 Variant C/d (C, d, G, H, I)",
            s1 = R.drawable.counter03_c,
            s2 = R.drawable.counter03_d,
            gRes = R.drawable.counter03_g,
            hRes = R.drawable.counter03_h,
            iRes = R.drawable.counter03_i
        )
        registerCounterVariant(
            key = "counter03_e",
            displayLabel = "Prep Counter #03 Variant E/F (E, F, G, H, I)",
            s1 = R.drawable.counter03_e,
            s2 = R.drawable.counter03_f,
            gRes = R.drawable.counter03_g,
            hRes = R.drawable.counter03_h,
            iRes = R.drawable.counter03_i
        )

        // Counter 04:
        // Group 1: Counter04_a, Counter04_B, Counter04_G, Counter04_H, Counter04_I
        // Group 2: Counter04_C, Counter04_d, Counter04_G, Counter04_H, Counter04_I
        // Group 3: Counter04_E, Counter04_F, Counter04_G, Counter04_H, Counter04_I
        registerCounterVariant(
            key = "counter04",
            displayLabel = "Prep Counter #04 (a, B, G, H, I)",
            s1 = R.drawable.counter04_a,
            s2 = R.drawable.counter04_b,
            gRes = R.drawable.counter04_g,
            hRes = R.drawable.counter04_h,
            iRes = R.drawable.counter04_i
        )
        registerCounterVariant(
            key = "counter04_c",
            displayLabel = "Prep Counter #04 Variant C/d (C, d, G, H, I)",
            s1 = R.drawable.counter04_c,
            s2 = R.drawable.counter04_d,
            gRes = R.drawable.counter04_g,
            hRes = R.drawable.counter04_h,
            iRes = R.drawable.counter04_i
        )
        registerCounterVariant(
            key = "counter04_e",
            displayLabel = "Prep Counter #04 Variant E/F (E, F, G, H, I)",
            s1 = R.drawable.counter04_e,
            s2 = R.drawable.counter04_f,
            gRes = R.drawable.counter04_g,
            hRes = R.drawable.counter04_h,
            iRes = R.drawable.counter04_i
        )

        // Counter 05:
        // Group 1: Counter05_a, Counter05_B, Counter05_G, Counter05_H, Counter05_I
        // Group 2: Counter05_C, Counter05_d, Counter05_G, Counter05_H, Counter05_I
        // Group 3: Counter05_E, Counter05_F, Counter05_G, Counter05_H, Counter05_I
        registerCounterVariant(
            key = "counter05",
            displayLabel = "Prep Counter #05 (a, B, G, H, I)",
            s1 = R.drawable.counter05_a,
            s2 = R.drawable.counter05_b,
            gRes = R.drawable.counter05_g,
            hRes = R.drawable.counter05_h,
            iRes = R.drawable.counter05_i
        )
        registerCounterVariant(
            key = "counter05_c",
            displayLabel = "Prep Counter #05 Variant C/d (C, d, G, H, I)",
            s1 = R.drawable.counter05_c,
            s2 = R.drawable.counter05_d,
            gRes = R.drawable.counter05_g,
            hRes = R.drawable.counter05_h,
            iRes = R.drawable.counter05_i
        )
        registerCounterVariant(
            key = "counter05_e",
            displayLabel = "Prep Counter #05 Variant E/F (E, F, G, H, I)",
            s1 = R.drawable.counter05_e,
            s2 = R.drawable.counter05_f,
            gRes = R.drawable.counter05_g,
            hRes = R.drawable.counter05_h,
            iRes = R.drawable.counter05_i
        )

        // Counter 06:
        // Group 1: Counter06_a (fallback counter06b), Counter06_B, Counter06_G, Counter06_H, Counter06_I
        // Group 2: Counter06_C, Counter06_d, Counter06_G, Counter06_H, Counter06_I
        // Group 3: Counter06_E, Counter06_F, Counter06_G, Counter06_H, Counter06_I
        registerCounterVariant(
            key = "counter06",
            displayLabel = "Prep Counter #06 (a/B, G, H, I)",
            s1 = R.drawable.counter06b,
            s2 = R.drawable.counter06b,
            gRes = R.drawable.counter06g,
            hRes = R.drawable.counter06h,
            iRes = R.drawable.counter06i
        )
        registerCounterVariant(
            key = "counter06_c",
            displayLabel = "Prep Counter #06 Variant C/d (C, d, G, H, I)",
            s1 = R.drawable.counter06c,
            s2 = R.drawable.counter06d,
            gRes = R.drawable.counter06g,
            hRes = R.drawable.counter06h,
            iRes = R.drawable.counter06i
        )
        registerCounterVariant(
            key = "counter06_e",
            displayLabel = "Prep Counter #06 Variant E/F (E, F, G, H, I)",
            s1 = R.drawable.counter06e,
            s2 = R.drawable.counter06f,
            gRes = R.drawable.counter06g,
            hRes = R.drawable.counter06h,
            iRes = R.drawable.counter06i
        )

        // 5. Milestone 16.3 Section 1 — Trays, Pots & Boards:
        // - Tray01# (a..d), Tray02# (a..b), coffeepotpot01# / coffeepot01# (a..b)
        // - board01# (a..d), board02# (a..b), board03# (a..b), Board04a (singular)
        _allAssets["tray01"] = AssetDefinition(
            directionalSprites = quadSpriteMap(
                R.drawable.tray01a,
                R.drawable.tray01b,
                R.drawable.tray01c,
                R.drawable.tray01d
            ),
            rotationSprites = listOf(
                R.drawable.tray01a,
                R.drawable.tray01b,
                R.drawable.tray01c,
                R.drawable.tray01d
            ),
            category = FurnitureCategory.TABLETOP_DECOR,
            stationRole = StationRole.NONE,
            price = 65,
            displayName = "Serving Tray #01 (a-d)"
        )
        _allAssets["tray02"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.tray02a, R.drawable.tray02b),
            rotationSprites = listOf(R.drawable.tray02a, R.drawable.tray02b),
            category = FurnitureCategory.TABLETOP_DECOR,
            stationRole = StationRole.NONE,
            price = 65,
            displayName = "Serving Tray #02 (a-b)"
        )
        val coffeePotDef = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.coffeepot01a, R.drawable.coffeepot01b),
            rotationSprites = listOf(R.drawable.coffeepot01a, R.drawable.coffeepot01b),
            category = FurnitureCategory.APPLIANCE,
            stationRole = StationRole.NONE,
            price = 120,
            displayName = "Coffee Pot #01 (a-b)"
        )
        _allAssets["coffeepot01"] = coffeePotDef
        _allAssets["coffeepotpot01"] = coffeePotDef

        _allAssets["board01"] = AssetDefinition(
            directionalSprites = quadSpriteMap(
                R.drawable.board01a,
                R.drawable.board01b,
                R.drawable.board01c,
                R.drawable.board01d
            ),
            rotationSprites = listOf(
                R.drawable.board01a,
                R.drawable.board01b,
                R.drawable.board01c,
                R.drawable.board01d
            ),
            category = FurnitureCategory.TABLETOP_DECOR,
            stationRole = StationRole.PREP_CHOP,
            yOffset = 0f,
            scale = 1.0f,
            price = 75,
            displayName = "Cutting Board #01 [PREP_CHOP]"
        )
        _allAssets["board02"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.board02a, R.drawable.board02b),
            rotationSprites = listOf(R.drawable.board02a, R.drawable.board02b),
            category = FurnitureCategory.TABLETOP_DECOR,
            stationRole = StationRole.PREP_CHOP,
            yOffset = 0f,
            scale = 1.0f,
            price = 75,
            displayName = "Cutting Board #02 [PREP_CHOP]"
        )
        _allAssets["board03"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.board03a, R.drawable.board03b),
            rotationSprites = listOf(R.drawable.board03a, R.drawable.board03b),
            category = FurnitureCategory.TABLETOP_DECOR,
            stationRole = StationRole.PREP_CHOP,
            yOffset = 0f,
            scale = 1.0f,
            price = 75,
            displayName = "Cutting Board #03 [PREP_CHOP]"
        )
        val board04SingularDef = AssetDefinition(
            directionalSprites = singleSpriteMap(R.drawable.board04a),
            rotationSprites = listOf(R.drawable.board04a),
            category = FurnitureCategory.TABLETOP_DECOR,
            stationRole = StationRole.PREP_CHOP,
            yOffset = 0f,
            scale = 1.0f,
            price = 75,
            displayName = "Cutting Board #04a (Singular) [PREP_CHOP]"
        )
        _allAssets["board04a"] = board04SingularDef
        _allAssets["board04"] = board04SingularDef

        _allAssets["grater"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.grater_a, R.drawable.grater_b),
            rotationSprites = listOf(R.drawable.grater_a, R.drawable.grater_b),
            category = FurnitureCategory.TABLETOP_DECOR,
            stationRole = StationRole.PREP_GRATE,
            yOffset = 0f,
            scale = 1.0f,
            price = 80,
            displayName = "Cheese Grater [PREP_GRATE]"
        )
        _allAssets["pestlemortar01"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.pestlemortar01a, R.drawable.pestlemortar01b),
            rotationSprites = listOf(R.drawable.pestlemortar01a, R.drawable.pestlemortar01b),
            category = FurnitureCategory.TABLETOP_DECOR,
            stationRole = StationRole.PREP_CRUSH,
            yOffset = 0f,
            scale = 1.0f,
            price = 85,
            displayName = "Pestle & Mortar [PREP_CRUSH]"
        )

        // 6. Milestone 16.3 Section 2 — Interactive Coffee Machines (Idle vs. Active States):
        // - Machine 1: Idle (coffeemachine01a, coffeemachine01b) -> Active (coffeemachine01c, coffeemachine01d) (a->c, b->d)
        // - Machine 2: Idle (coffeemachine02a, coffeemachine02b) -> Active (coffeemachine02c, coffeemachine02d) (a->c, b->d)
        // - Machine 3: Idle (coffeemachine03a, coffeemachine03d) -> Active (coffeemachine03c, coffeemachine03f) (a->c, d->f)
        _allAssets["coffeemachine01"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.coffeemachine01a, R.drawable.coffeemachine01b),
            rotationSprites = listOf(R.drawable.coffeemachine01a, R.drawable.coffeemachine01b),
            activeInteractionSprites = pairSpriteMap(R.drawable.coffeemachine01c, R.drawable.coffeemachine01d),
            activeInteractionRotationSprites = listOf(R.drawable.coffeemachine01c, R.drawable.coffeemachine01d),
            category = FurnitureCategory.TABLETOP_DECOR,
            stationRole = StationRole.BREW,
            yOffset = 0f,
            scale = 1.0f,
            price = 340,
            displayName = "Espresso Machine #01 [BREW]"
        )
        _allAssets["coffeemachine02"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.coffeemachine02a, R.drawable.coffeemachine02b),
            rotationSprites = listOf(R.drawable.coffeemachine02a, R.drawable.coffeemachine02b),
            activeInteractionSprites = pairSpriteMap(R.drawable.coffeemachine02c, R.drawable.coffeemachine02d),
            activeInteractionRotationSprites = listOf(R.drawable.coffeemachine02c, R.drawable.coffeemachine02d),
            category = FurnitureCategory.TABLETOP_DECOR,
            stationRole = StationRole.BREW,
            yOffset = 0f,
            scale = 1.0f,
            price = 340,
            displayName = "Espresso Machine #02 [BREW]"
        )
        _allAssets["coffeemachine03"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.coffeemachine03a, R.drawable.coffeemachine03d),
            rotationSprites = listOf(R.drawable.coffeemachine03a, R.drawable.coffeemachine03d),
            activeInteractionSprites = pairSpriteMap(R.drawable.coffeemachine03c, R.drawable.coffeemachine03f),
            activeInteractionRotationSprites = listOf(R.drawable.coffeemachine03c, R.drawable.coffeemachine03f),
            category = FurnitureCategory.TABLETOP_DECOR,
            stationRole = StationRole.BREW,
            yOffset = 0f,
            scale = 1.0f,
            price = 340,
            displayName = "Espresso Machine #03 [BREW]"
        )

        // 7. Milestone 16.3 Section 3 — Hotplates & Cookers:
        // - Hotplate01# (a..d)
        // - Hotoplate02# / hotplate02# (a..d, classified specifically as a tabletop appliance)
        // - Cookers grouped strictly by exact Color + Number string prefix (a, b, c, d)
        _allAssets["hotplate01"] = AssetDefinition(
            directionalSprites = quadSpriteMap(
                R.drawable.hotplate01a,
                R.drawable.hotplate01b,
                R.drawable.hotplate01c,
                R.drawable.hotplate01d
            ),
            rotationSprites = listOf(
                R.drawable.hotplate01a,
                R.drawable.hotplate01b,
                R.drawable.hotplate01c,
                R.drawable.hotplate01d
            ),
            category = FurnitureCategory.APPLIANCE,
            stationRole = StationRole.COOK,
            price = 185,
            displayName = "Hotplate #01 (a-d) [COOK]"
        )
        val hotplate02TabletopDef = AssetDefinition(
            directionalSprites = quadSpriteMap(
                R.drawable.hotplate02a,
                R.drawable.hotplate02b,
                R.drawable.hotplate02c,
                R.drawable.hotplate02d
            ),
            rotationSprites = listOf(
                R.drawable.hotplate02a,
                R.drawable.hotplate02b,
                R.drawable.hotplate02c,
                R.drawable.hotplate02d
            ),
            category = FurnitureCategory.TABLETOP_DECOR,
            stationRole = StationRole.COOK,
            price = 165,
            displayName = "Tabletop Hotplate #02 (a-d) [COOK]"
        )
        _allAssets["hotplate02"] = hotplate02TabletopDef
        _allAssets["hotoplate02"] = hotplate02TabletopDef

        fun registerCookerGroup(
            key: String,
            displayLabel: String,
            @DrawableRes aRes: Int,
            @DrawableRes bRes: Int,
            @DrawableRes cRes: Int,
            @DrawableRes dRes: Int
        ) {
            _allAssets[key] = AssetDefinition(
                directionalSprites = quadSpriteMap(aRes, bRes, cRes, dRes),
                rotationSprites = listOf(aRes, bRes, cRes, dRes),
                category = FurnitureCategory.APPLIANCE,
                stationRole = StationRole.COOK,
                yOffset = 0f,
                scale = 1.0f,
                price = 420,
                displayName = displayLabel
            )
        }

        registerCookerGroup(
            "cookerblack01",
            "Black Commercial Cooker #01 (a-d)",
            R.drawable.cookerblack01a,
            R.drawable.cookerblack01b,
            R.drawable.cookerblack01c,
            R.drawable.cookerblack01d
        )
        registerCookerGroup(
            "cookerblack02",
            "Black Commercial Cooker #02 (a-d)",
            R.drawable.cookerblack02a,
            R.drawable.cookerblack02b,
            R.drawable.cookerblack02c,
            R.drawable.cookerblack02d
        )
        registerCookerGroup(
            "cookerred01",
            "Red Commercial Cooker #01 (a-d)",
            R.drawable.cookerred01a,
            R.drawable.cookerred01b,
            R.drawable.cookerred01c,
            R.drawable.cookerred01d
        )
        registerCookerGroup(
            "cookerred02",
            "Red Commercial Cooker #02 (a-d)",
            R.drawable.cookerred02a,
            R.drawable.cookerred02b,
            R.drawable.cookerred02c,
            R.drawable.cookerred02d
        )
        registerCookerGroup(
            "cookersteel01",
            "Steel Commercial Cooker #01 (a-d)",
            R.drawable.cookersteel01a,
            R.drawable.cookersteel01b,
            R.drawable.cookersteel01c,
            R.drawable.cookersteel01d
        )
        registerCookerGroup(
            "cookersteel02",
            "Steel Commercial Cooker #02 (a-d)",
            R.drawable.cookersteel02a,
            R.drawable.cookersteel02b,
            R.drawable.cookersteel02c,
            R.drawable.cookersteel02d
        )
        registerCookerGroup(
            "cookerwhite01",
            "White Commercial Cooker #01 (a-d)",
            R.drawable.cookerwhite01a,
            R.drawable.cookerwhite01b,
            R.drawable.cookerwhite01c,
            R.drawable.cookerwhite01d
        )
        registerCookerGroup(
            "cookerwhite02",
            "White Commercial Cooker #02 (a-d)",
            R.drawable.cookerwhite02a,
            R.drawable.cookerwhite02b,
            R.drawable.cookerwhite02c,
            R.drawable.cookerwhite02d
        )
        registerCookerGroup(
            "cookeryellow01",
            "Yellow Commercial Cooker #01 (a-d)",
            R.drawable.cookeryellow01a,
            R.drawable.cookeryellow01b,
            R.drawable.cookeryellow01c,
            R.drawable.cookeryellow01d
        )
        registerCookerGroup(
            "cookeryellow02",
            "Yellow Commercial Cooker #02 (a-d)",
            R.drawable.cookeryellow02a,
            R.drawable.cookeryellow02b,
            R.drawable.cookeryellow02c,
            R.drawable.cookeryellow02d
        )

        // Milestone 18.3 Section 2 — Archetype-Specific Equipment & Station Mapping:
        // Coffee Shop: EspressoMachine & PastryDisplay
        _allAssets["espresso_machine"] = AssetDefinition(
            directionalSprites = quadSpriteMap(
                R.drawable.coffeemachine01a,
                R.drawable.coffeemachine01b,
                R.drawable.coffeemachine01c,
                R.drawable.coffeemachine01d
            ),
            rotationSprites = listOf(
                R.drawable.coffeemachine01a,
                R.drawable.coffeemachine01b,
                R.drawable.coffeemachine01c,
                R.drawable.coffeemachine01d
            ),
            category = FurnitureCategory.COOKING,
            stationRole = StationRole.PREP,
            yOffset = 0f,
            scale = 0.85f,
            gridWidth = 1,
            gridHeight = 1,
            price = 380,
            displayName = "Espresso Machine (Coffee Shop)"
        )
        _allAssets["pastry_display"] = AssetDefinition(
            directionalSprites = pairSpriteMap(R.drawable.breadbin01a, R.drawable.breadbin01b),
            rotationSprites = listOf(R.drawable.breadbin01a, R.drawable.breadbin01b),
            category = FurnitureCategory.PREP,
            stationRole = StationRole.PREP,
            yOffset = 0f,
            scale = 0.90f,
            gridWidth = 1,
            gridHeight = 1,
            price = 290,
            displayName = "Pastry Display Case (Coffee Shop)"
        )

        // Pizzeria: PizzaOven (2x2 grid space) & DoughPrepCounter
        _allAssets["pizza_oven"] = AssetDefinition(
            directionalSprites = quadSpriteMap(
                R.drawable.cookerred01a,
                R.drawable.cookerred01b,
                R.drawable.cookerred01c,
                R.drawable.cookerred01d
            ),
            rotationSprites = listOf(
                R.drawable.cookerred01a,
                R.drawable.cookerred01b,
                R.drawable.cookerred01c,
                R.drawable.cookerred01d
            ),
            category = FurnitureCategory.COOKING,
            stationRole = StationRole.COOK,
            yOffset = 0f,
            scale = 1.35f,
            gridWidth = 2,
            gridHeight = 2,
            price = 850,
            displayName = "2x2 Brick Pizza Oven (Pizzeria)"
        )
        _allAssets["dough_prep_counter"] = AssetDefinition(
            directionalSprites = quadSpriteMap(
                R.drawable.counter01_a,
                R.drawable.counter01_b,
                R.drawable.counter01_g,
                R.drawable.counter01_h
            ),
            rotationSprites = listOf(
                R.drawable.counter01_a,
                R.drawable.counter01_b,
                R.drawable.counter01_g,
                R.drawable.counter01_h,
                R.drawable.counter01_i
            ),
            category = FurnitureCategory.PREP,
            stationRole = StationRole.PREP_CHOP,
            yOffset = 0f,
            scale = 1.0f,
            gridWidth = 1,
            gridHeight = 1,
            price = 340,
            displayName = "Dough Prep Counter (Pizzeria)"
        )

        // Fine Dining: SauteStation & PlatingTable
        _allAssets["saute_station"] = AssetDefinition(
            directionalSprites = quadSpriteMap(
                R.drawable.cookersteel01a,
                R.drawable.cookersteel01b,
                R.drawable.cookersteel01c,
                R.drawable.cookersteel01d
            ),
            rotationSprites = listOf(
                R.drawable.cookersteel01a,
                R.drawable.cookersteel01b,
                R.drawable.cookersteel01c,
                R.drawable.cookersteel01d
            ),
            category = FurnitureCategory.COOKING,
            stationRole = StationRole.COOK,
            yOffset = 0f,
            scale = 1.05f,
            gridWidth = 1,
            gridHeight = 1,
            price = 680,
            displayName = "Sauté Station (Fine Dining)"
        )
        _allAssets["plating_table"] = AssetDefinition(
            directionalSprites = quadSpriteMap(
                R.drawable.counter04_a,
                R.drawable.counter04_b,
                R.drawable.counter04_g,
                R.drawable.counter04_h
            ),
            rotationSprites = listOf(
                R.drawable.counter04_a,
                R.drawable.counter04_b,
                R.drawable.counter04_g,
                R.drawable.counter04_h,
                R.drawable.counter04_i
            ),
            category = FurnitureCategory.PREP,
            stationRole = StationRole.PREP,
            yOffset = 0f,
            scale = 1.0f,
            gridWidth = 1,
            gridHeight = 1,
            price = 480,
            displayName = "Chef's Plating Table (Fine Dining)"
        )

        // Fast Food: DeepFryer & FlatGrill
        _allAssets["deep_fryer"] = AssetDefinition(
            directionalSprites = quadSpriteMap(
                R.drawable.cookeryellow01a,
                R.drawable.cookeryellow01b,
                R.drawable.cookeryellow01c,
                R.drawable.cookeryellow01d
            ),
            rotationSprites = listOf(
                R.drawable.cookeryellow01a,
                R.drawable.cookeryellow01b,
                R.drawable.cookeryellow01c,
                R.drawable.cookeryellow01d
            ),
            category = FurnitureCategory.COOKING,
            stationRole = StationRole.COOK,
            yOffset = 0f,
            scale = 1.0f,
            gridWidth = 1,
            gridHeight = 1,
            price = 420,
            displayName = "Commercial Deep Fryer (Fast Food)"
        )
        _allAssets["flat_grill"] = AssetDefinition(
            directionalSprites = quadSpriteMap(
                R.drawable.cookerblack01a,
                R.drawable.cookerblack01b,
                R.drawable.cookerblack01c,
                R.drawable.cookerblack01d
            ),
            rotationSprites = listOf(
                R.drawable.cookerblack01a,
                R.drawable.cookerblack01b,
                R.drawable.cookerblack01c,
                R.drawable.cookerblack01d
            ),
            category = FurnitureCategory.COOKING,
            stationRole = StationRole.COOK,
            yOffset = 0f,
            scale = 1.0f,
            gridWidth = 1,
            gridHeight = 1,
            price = 440,
            displayName = "Commercial Flat Grill (Fast Food)"
        )
    }

    /**
     * Dynamically checks if the `a`, `b`, `c`, and `d` (and their underscore variants `_a`, `_b`, `_c`, `_d`)
     * versions of [baseName] exist in `res/drawable` using [android.content.res.Resources.getIdentifier].
     * GLOBAL RULE: Ignores any PNG files that contain the word `"all"` in the filename.
     */
    fun loadFurnitureBundle(
        context: Context,
        baseName: String,
        category: FurnitureCategory,
        yOffset: Float,
        xOffset: Float = 0f,
        scale: Float = 1.0f,
        gridWidth: Int = 1,
        gridHeight: Int = 1,
        stationRole: StationRole = resolveStationRole(baseName, category)
    ): AssetDefinition? {
        if (baseName.contains("all", ignoreCase = true)) {
            return null
        }
        if (_allAssets.containsKey(baseName)) {
            return _allAssets[baseName]
        }
        val res = context.resources
        val pkg = context.packageName
        val directionalMap = LinkedHashMap<IsoDirection, Int>(4)

        for ((direction, suffixes) in directionSuffixCandidates) {
            for (suffix in suffixes) {
                val candidateName = if (suffix.isEmpty()) baseName else "$baseName$suffix"
                if (candidateName.contains("all", ignoreCase = true)) continue
                val resId = res.getIdentifier(candidateName, "drawable", pkg)
                if (resId != 0) {
                    directionalMap[direction] = resId
                    break
                }
            }
        }

        // Fallback for Milestone 11 procedural STRUCTURE items (Cutaway Wall & Passable Door)
        if (directionalMap.isEmpty() && category == FurnitureCategory.STRUCTURE) {
            val structureFallbackRes = R.drawable.counter01_a
            for (dir in IsoDirection.entries) {
                directionalMap[dir] = structureFallbackRes
            }
        }

        if (directionalMap.isEmpty()) return null

        val definition = AssetDefinition(
            directionalSprites = directionalMap,
            category = category,
            stationRole = stationRole,
            xOffset = xOffset,
            yOffset = yOffset,
            scale = scale,
            gridWidth = gridWidth,
            gridHeight = gridHeight,
            price = computePriceForItem(baseName, category, gridWidth),
            displayName = formatShopDisplayName(baseName)
        )
        _allAssets[baseName] = definition
        return definition
    }

    /**
     * Initializes [allAssets] by registering manual overrides first (2x1 tables, 1x1 0.5x tables,
     * separated cabinets & counters) and then auto-loading the remaining items from [baseItemSpecs].
     */
    @Synchronized
    fun initialize(context: Context): Map<String, AssetDefinition> {
        if (isInitialized && _allAssets.isNotEmpty()) return _allAssets
        _allAssets.clear()
        registerManualOverrides()
        for (spec in baseItemSpecs) {
            if (_allAssets.containsKey(spec.baseName)) continue
            loadFurnitureBundle(
                context = context,
                baseName = spec.baseName,
                category = spec.category,
                yOffset = spec.yOffset,
                xOffset = spec.xOffset,
                scale = spec.scale,
                gridWidth = spec.gridWidth,
                gridHeight = spec.gridHeight,
                stationRole = spec.stationRole
            )
        }
        isInitialized = true
        return _allAssets
    }

    /**
     * Milestone 18.3 Section 2 — Equipment & Station Mapping Filter:
     * Ensures the build menu filters equipment based on the chosen [RestaurantArchetype]:
     * - COFFEE_SHOP: EspressoMachine, PastryDisplay, Counters/Sinks.
     * - PIZZERIA: PizzaOven (2x2), DoughPrepCounter, Counters/Sinks.
     * - FINE_DINING: SauteStation, PlatingTable, Prep Counters/Sinks.
     * - FAST_FOOD: DeepFryer, FlatGrill, Blender, Prep Counters/Sinks.
     */
    fun matchesArchetypeEquipment(assetKey: String, archetype: RestaurantArchetype?): Boolean {
        if (archetype == null) return true
        val lower = assetKey.lowercase()
        val isSharedCounterOrSink = lower.startsWith("counter") || lower.startsWith("sink")
        return when (archetype) {
            RestaurantArchetype.COFFEE_SHOP ->
                lower == "espresso_machine" ||
                    lower == "pastry_display" ||
                    lower.startsWith("coffeemachine") ||
                    lower.startsWith("breadbin") ||
                    isSharedCounterOrSink
            RestaurantArchetype.PIZZERIA ->
                lower == "pizza_oven" ||
                    lower == "dough_prep_counter" ||
                    lower.startsWith("board") ||
                    isSharedCounterOrSink
            RestaurantArchetype.FINE_DINING ->
                lower == "saute_station" ||
                    lower == "plating_table" ||
                    lower.startsWith("board") ||
                    isSharedCounterOrSink
            RestaurantArchetype.FAST_FOOD ->
                lower == "deep_fryer" ||
                    lower == "flat_grill" ||
                    lower.startsWith("minigrill") ||
                    lower.startsWith("sandwichgrill") ||
                    lower.startsWith("blender") ||
                    lower.startsWith("board") ||
                    isSharedCounterOrSink
        }
    }

    /**
     * Milestone 9, QoL Polish Phase Section 4 & Milestone 18.3 Section 2 Shop Catalog Filter:
     * Filters registered items in [AssetRegistry] by [FurnitureCategory] and optional [RestaurantArchetype].
     */
    fun getShopCatalogByCategory(
        category: FurnitureCategory,
        archetype: RestaurantArchetype? = null
    ): List<Pair<String, AssetDefinition>> {
        return _allAssets.entries
            .filter { (key, def) ->
                val lower = key.lowercase()
                val matchesCat = when (category) {
                    FurnitureCategory.PREP ->
                        def.category == FurnitureCategory.PREP ||
                            def.stationRole == StationRole.PREP ||
                            def.stationRole == StationRole.PREP_CHOP ||
                            def.stationRole == StationRole.PREP_GRATE ||
                            def.stationRole == StationRole.PREP_CRUSH ||
                            lower.startsWith("counter") ||
                            lower.startsWith("sink") ||
                            lower.startsWith("scales")
                    FurnitureCategory.COOKING ->
                        def.category == FurnitureCategory.COOKING ||
                            def.stationRole == StationRole.COOK ||
                            def.stationRole == StationRole.BREW ||
                            lower.startsWith("steamkettle") ||
                            lower.startsWith("electrickettle") ||
                            lower.startsWith("coffeepot") ||
                            lower == "pot02"
                    FurnitureCategory.STORAGE ->
                        def.stationRole == StationRole.STORAGE
                    else -> def.category == category
                }
                if (!matchesCat) return@filter false
                if (category == FurnitureCategory.PREP ||
                    category == FurnitureCategory.COOKING ||
                    category == FurnitureCategory.APPLIANCE
                ) {
                    matchesArchetypeEquipment(key, archetype)
                } else {
                    true
                }
            }
            .map { it.key to it.value }
    }

    val allAssetKeys: List<String>
        get() = if (_allAssets.isNotEmpty()) {
            _allAssets.keys.toList()
        } else {
            baseItemSpecs.map { it.baseName }
        }

    /**
     * Normalizes either a base name (`"counter01"`, `"chair01"`) or a legacy directional key
     * (`"counter01_a"`, `"chair01b"`) into `(baseName, IsoDirection)`.
     * Preserves explicitly overridden keys like `"table02c"`, `"table03c"`, `"table04c"`, `"table05a"`, `"table06b"`, `"cabinet01c"`, `"counter01_e"`, etc.
     */
    fun resolveBaseNameAndDirection(
        rawKey: String?,
        fallbackDirection: IsoDirection = IsoDirection.SW
    ): Pair<String?, IsoDirection> {
        if (rawKey.isNullOrBlank()) return null to fallbackDirection
        val lower = rawKey.lowercase()
        if (lower.contains("all")) return null to fallbackDirection
        if (lower == "table05") return "table05a" to fallbackDirection
        if (lower == "board04" || lower == "board04a" || lower == "board04b") return "board04a" to fallbackDirection
        if (lower == "coffeepotpot01" || lower.startsWith("coffeepotpot01")) return "coffeepot01" to fallbackDirection
        if (lower == "hotoplate02" || lower.startsWith("hotoplate02")) return "hotplate02" to fallbackDirection
        if (lower == "counter06_f") return "counter06_e" to fallbackDirection
        if (lower.endsWith("_i") && lower.startsWith("counter0")) {
            return lower.removeSuffix("_i") to fallbackDirection
        }
        if (_allAssets.containsKey(rawKey) || baseSpecMap.containsKey(rawKey)) {
            return rawKey to fallbackDirection
        }
        val suffixRules = listOf(
            "_a" to IsoDirection.SW,
            "_b" to IsoDirection.SE,
            "_c" to IsoDirection.NW,
            "_d" to IsoDirection.NE,
            "a" to IsoDirection.SW,
            "b" to IsoDirection.SE,
            "c" to IsoDirection.NW,
            "d" to IsoDirection.NE
        )
        for ((suffix, dir) in suffixRules) {
            if (rawKey.endsWith(suffix) && rawKey.length > suffix.length) {
                val stripped = rawKey.removeSuffix(suffix)
                if (_allAssets.containsKey(stripped) || baseSpecMap.containsKey(stripped)) {
                    return stripped to dir
                }
            }
        }
        return rawKey to fallbackDirection
    }

    fun toEnvironmentCategory(
        cat: FurnitureCategory,
        assetKey: String? = null
    ): EnvironmentAssetCategory {
        val key = assetKey?.lowercase().orEmpty()
        if (key.startsWith("wall") || key.startsWith("door")) {
            return EnvironmentAssetCategory.Structure
        }
        if (key.startsWith("chair") || key.startsWith("stool")) {
            return EnvironmentAssetCategory.Seating
        }
        return when (cat) {
            FurnitureCategory.STRUCTURE -> EnvironmentAssetCategory.Structure
            FurnitureCategory.PREP,
            FurnitureCategory.COOKING,
            FurnitureCategory.STORAGE,
            FurnitureCategory.APPLIANCE -> EnvironmentAssetCategory.Appliance
            FurnitureCategory.SEATING -> EnvironmentAssetCategory.Seating
            FurnitureCategory.TABLE -> EnvironmentAssetCategory.Table
            FurnitureCategory.RECREATION -> EnvironmentAssetCategory.Recreation
            FurnitureCategory.TABLETOP_DECOR -> EnvironmentAssetCategory.TabletopDecor
            FurnitureCategory.WALL_DECOR -> EnvironmentAssetCategory.WallDecor
            FurnitureCategory.FLOOR_DECOR -> EnvironmentAssetCategory.FloorDecor
        }
    }

    fun toFurnitureCategory(cat: EnvironmentAssetCategory): FurnitureCategory = when (cat) {
        EnvironmentAssetCategory.Structure -> FurnitureCategory.STRUCTURE
        EnvironmentAssetCategory.Appliance -> FurnitureCategory.APPLIANCE
        EnvironmentAssetCategory.Seating -> FurnitureCategory.SEATING
        EnvironmentAssetCategory.Table -> FurnitureCategory.TABLE
        EnvironmentAssetCategory.Recreation -> FurnitureCategory.RECREATION
        EnvironmentAssetCategory.TabletopDecor -> FurnitureCategory.TABLETOP_DECOR
        EnvironmentAssetCategory.WallDecor -> FurnitureCategory.WALL_DECOR
        EnvironmentAssetCategory.FloorDecor -> FurnitureCategory.FLOOR_DECOR
    }

    fun keysForCategory(category: FurnitureCategory): List<String> =
        if (_allAssets.isNotEmpty()) {
            getShopCatalogByCategory(category).map { it.first }
        } else {
            baseItemSpecs.filter { it.category == category }.map { it.baseName }
        }

    fun defaultKeyForCategory(
        category: EnvironmentAssetCategory,
        sliceIndex: Int = 0
    ): String {
        return when (category) {
            EnvironmentAssetCategory.Structure -> "wall01"
            EnvironmentAssetCategory.Appliance -> if (sliceIndex % 2 == 0) "counter01" else "cookerred01"
            EnvironmentAssetCategory.Table -> "table02"
            EnvironmentAssetCategory.Recreation -> "break_couch01"
            EnvironmentAssetCategory.TabletopDecor -> "mug01"
            EnvironmentAssetCategory.Seating -> "chair01"
            EnvironmentAssetCategory.WallDecor -> "cookerhood01"
            EnvironmentAssetCategory.FloorDecor -> "cabinet01"
        }
    }

    fun widthScaleForAssetKey(assetKey: String, category: FurnitureCategory): Float {
        return when {
            assetKey.startsWith("wall") || assetKey.startsWith("door") -> 1.00f
            assetKey.startsWith("table") -> 1.15f
            assetKey.startsWith("board") -> 0.55f
            assetKey.startsWith("chair") || assetKey.startsWith("stool") -> 0.78f
            assetKey.startsWith("counter") || assetKey.startsWith("sink") -> 1.02f
            assetKey.startsWith("fridge") -> 1.06f
            assetKey.startsWith("cookerhood") -> 1.02f
            assetKey.startsWith("cooker") -> 1.02f
            assetKey.startsWith("cabinet") || assetKey.startsWith("rack") -> 0.96f
            assetKey.startsWith("keg") || assetKey.startsWith("wastebin") -> 0.68f
            assetKey.startsWith("shelf") || assetKey.startsWith("spicerack") || assetKey.startsWith("panrack") -> 0.92f
            category == FurnitureCategory.STRUCTURE -> 1.00f
            category == FurnitureCategory.TABLETOP_DECOR -> 0.52f
            else -> 0.72f
        }
    }

    fun getEntry(
        category: EnvironmentAssetCategory,
        customAssetKey: String? = null,
        direction: IsoDirection = IsoDirection.SW,
        sliceIndex: Int = 0,
        rotationStep: Int = -1,
        isInteracting: Boolean = false
    ): EnvironmentAssetEntry {
        val (normalizedKey, parsedDirection) = resolveBaseNameAndDirection(customAssetKey, direction)
        val resolvedKey = normalizedKey?.takeIf {
            _allAssets.containsKey(it) || baseSpecMap.containsKey(it)
        } ?: defaultKeyForCategory(category, sliceIndex)

        val def = _allAssets[resolvedKey]
        val spec = baseSpecMap[resolvedKey]
        val resolvedCategory = def?.category ?: spec?.category ?: toFurnitureCategory(category)
        val resolvedRole = def?.stationRole ?: spec?.stationRole ?: resolveStationRole(resolvedKey, resolvedCategory)
        val resolvedXOffset = def?.xOffset ?: spec?.xOffset ?: 0f
        val resolvedYOffset = def?.yOffset ?: spec?.yOffset ?: category.defaultYOffset
        val resolvedScale = def?.scale ?: spec?.scale ?: 1.0f
        val resolvedGridW = def?.gridWidth ?: spec?.gridWidth ?: 1
        val resolvedGridH = def?.gridHeight ?: spec?.gridHeight ?: 1
        val resolvedResId = def?.getDrawableResId(
            direction = parsedDirection,
            rotationStep = rotationStep,
            isInteracting = isInteracting
        ) ?: R.drawable.table01a
        val envCategory = toEnvironmentCategory(resolvedCategory, resolvedKey)

        return EnvironmentAssetEntry(
            itemKey = resolvedKey,
            displayName = "${def?.displayName?.ifBlank { resolvedKey } ?: resolvedKey} [${parsedDirection.name}]",
            category = envCategory,
            drawableResId = resolvedResId,
            xOffset = resolvedXOffset,
            yOffset = resolvedYOffset,
            scale = resolvedScale,
            widthScaleToTile = widthScaleForAssetKey(resolvedKey, resolvedCategory),
            heightToWidthRatio = 1.125f,
            gridWidth = resolvedGridW,
            gridHeight = resolvedGridH,
            stationRole = resolvedRole
        )
    }

    fun getEntryForStation(
        station: StationFixture,
        sliceIndex: Int = 0,
        isInteracting: Boolean = false
    ): EnvironmentAssetEntry {
        val customKey = if (sliceIndex == 0) {
            station.assetKey
        } else {
            station.secondarySliceAssetKey ?: station.assetKey
        }
        return getEntry(
            category = station.environmentAssetCategory,
            customAssetKey = customKey,
            direction = station.direction,
            sliceIndex = sliceIndex,
            rotationStep = station.rotationStep,
            isInteracting = isInteracting
        )
    }

    fun getEntryForProp(
        prop: EnvironmentPropFixture,
        isInteracting: Boolean = false
    ): EnvironmentAssetEntry {
        return getEntry(
            category = prop.category,
            customAssetKey = prop.assetKey,
            direction = prop.direction,
            rotationStep = prop.rotationStep,
            isInteracting = isInteracting
        )
    }
}

/**
 * Milestone 3, 7 & 8.5 Asset Management Scaffold:
 * - Leaves 2D Monster Girl and Customer billboard sprites as crisp `32x48` pixel-art bitmaps
 *   drawn with `FilterQuality.None`.
 * - Dynamically bundles directional 2.5D furniture PNG assets via [AssetRegistry.initialize]
 *   under one universal style and renders them with `FilterQuality.High` and dynamic `yOffset`.
 */
class SpriteAssetRegistry(
    private val context: Context
) {
    init {
        AssetRegistry.initialize(context)
    }

    val customSpeciesDrawableMap: Map<MonsterGirlSpecies, Int> = emptyMap()

    val useRawBitmapResourceForEnvironment: Boolean = true

    private val speciesSpriteCache = mutableMapOf<MonsterGirlSpecies, ImageBitmap>()
    private var ownerSilhouetteSpriteCache: ImageBitmap? = null
    private val customerSpriteCache = mutableMapOf<Int, ImageBitmap>()
    private val drawableBitmapCache = mutableMapOf<Int, ImageBitmap>()
    private val fallbackSliceCache = mutableMapOf<EnvironmentSliceCacheKey, ImageBitmap>()
    private val fallbackPropCache = mutableMapOf<EnvironmentAssetCategory, ImageBitmap>()
    private val structureBitmapCache = mutableMapOf<Pair<String, IsoDirection>, ImageBitmap>()

    private data class EnvironmentSliceCacheKey(
        val category: StationCategory,
        val sliceIndex: Int,
        val tier: Int
    )

    fun getCustomerBillboardSprite(paletteVariant: Int): ImageBitmap {
        val key = paletteVariant.mod(4)
        return customerSpriteCache.getOrPut(key) {
            generatePixelArtCustomerBitmap(key)
        }
    }

    /**
     * Milestone 14.6 The Owner Entity Sprite:
     * Renders The Owner (3rd starter worker) as a solid black silhouette sprite.
     */
    fun getOwnerSilhouetteSprite(): ImageBitmap {
        ownerSilhouetteSpriteCache?.let { return it }
        val generated = generateOwnerBlackSilhouetteBitmap()
        ownerSilhouetteSpriteCache = generated
        return generated
    }

    fun getMonsterGirlBillboardSprite(species: MonsterGirlSpecies): ImageBitmap {
        return speciesSpriteCache.getOrPut(species) {
            val customResId = customSpeciesDrawableMap[species]
            if (customResId != null) {
                loadDrawableAsImageBitmap(customResId) ?: generatePixelArtMonsterGirlBitmap(species)
            } else {
                generatePixelArtMonsterGirlBitmap(species)
            }
        }
    }

    private fun generateOwnerBlackSilhouetteBitmap(): ImageBitmap {
        val widthPx = 32
        val heightPx = 48
        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bmp)
        val p = Paint().apply {
            isAntiAlias = false
            style = Paint.Style.FILL
            color = 0xFF060609.toInt()
        }

        fun px(x: Int, y: Int, w: Int, h: Int, argb: Long = 0xFF060609L) {
            p.color = argb.toInt()
            canvas.drawRect(
                x.toFloat(),
                y.toFloat(),
                (x + w).toFloat(),
                (y + h).toFloat(),
                p
            )
        }

        // Solid Black Silhouette Head, Chef Hat/Hair Silhouette, Torso, Apron, Arms, and Boots
        px(11, 3, 10, 5, 0xFF050508L)   // Crown / toque silhouette
        px(9, 8, 14, 12, 0xFF050508L)   // Head & hair silhouette
        px(10, 19, 12, 3, 0xFF050508L)  // Neck & collar silhouette
        px(8, 21, 16, 14, 0xFF050508L)  // Shoulders, arms, and coat torso silhouette
        px(9, 25, 14, 12, 0xFF050508L)  // Lower apron silhouette
        px(10, 36, 5, 11, 0xFF050508L)  // Left leg silhouette
        px(17, 36, 5, 11, 0xFF050508L)  // Right leg silhouette
        px(9, 44, 6, 4, 0xFF000000L)    // Left boot base
        px(17, 44, 6, 4, 0xFF000000L)   // Right boot base

        return bmp.asImageBitmap()
    }

    fun getStationTileSliceSprite(
        category: StationCategory,
        sliceIndex: Int,
        tier: Int,
        customAssetKey: String? = null,
        direction: IsoDirection = IsoDirection.SW,
        rotationStep: Int = -1,
        isInteracting: Boolean = false
    ): ImageBitmap {
        val envCategory = if (category == StationCategory.DINING_TABLE) {
            EnvironmentAssetCategory.Table
        } else {
            EnvironmentAssetCategory.Appliance
        }
        val registryEntry = AssetRegistry.getEntry(
            category = envCategory,
            customAssetKey = customAssetKey,
            direction = direction,
            sliceIndex = sliceIndex,
            rotationStep = rotationStep,
            isInteracting = isInteracting
        )
        if (useRawBitmapResourceForEnvironment && registryEntry.drawableResId != 0) {
            loadDrawableAsImageBitmap(registryEntry.drawableResId)?.let { return it }
        }
        val key = EnvironmentSliceCacheKey(category, sliceIndex, tier)
        return fallbackSliceCache.getOrPut(key) {
            generateHighRes25DStationSliceBitmap(category, sliceIndex, tier)
        }
    }

    fun getEnvironmentPropSprite(
        category: EnvironmentAssetCategory,
        customAssetKey: String? = null,
        direction: IsoDirection = IsoDirection.SW,
        rotationStep: Int = -1,
        isInteracting: Boolean = false
    ): ImageBitmap {
        val normalizedKey = customAssetKey?.lowercase().orEmpty()
        if (category == EnvironmentAssetCategory.Structure ||
            normalizedKey.startsWith("wall") ||
            normalizedKey.startsWith("door")
        ) {
            val structKey = if (normalizedKey.startsWith("door")) "door01" else "wall01"
            return structureBitmapCache.getOrPut(structKey to direction) {
                generateHighRes25DStructureBitmap(
                    isDoor = structKey == "door01",
                    direction = direction
                )
            }
        }

        val registryEntry = AssetRegistry.getEntry(
            category = category,
            customAssetKey = customAssetKey,
            direction = direction,
            rotationStep = rotationStep,
            isInteracting = isInteracting
        )
        if (useRawBitmapResourceForEnvironment && registryEntry.drawableResId != 0) {
            loadDrawableAsImageBitmap(registryEntry.drawableResId)?.let { return it }
        }
        return fallbackPropCache.getOrPut(category) {
            generateHighRes25DEnvironmentPropBitmap(category)
        }
    }

    private val floorTextureBitmapCache = mutableMapOf<Int, ImageBitmap>()

    /**
     * Milestone 15.2 Section 1 — Custom Isometric Floor Texture Loader:
     * Decodes [resId] (e.g., `R.drawable.floor_wood_1`, `floor_wood_2`, `floor_wood_3`),
     * automatically trims any transparent outer border padding so the non-transparent
     * isometric diamond fills its bounding box tightly, and caches the resulting [ImageBitmap].
     */
    fun getFloorTextureBitmap(@DrawableRes resId: Int): ImageBitmap? {
        if (resId == 0) return null
        floorTextureBitmapCache[resId]?.let { return it }
        val options = BitmapFactory.Options().apply {
            inScaled = false
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeResource(context.resources, resId, options) ?: return null
        val trimmed = trimTransparentBounds(decoded)
        val imageBitmap = trimmed.asImageBitmap()
        floorTextureBitmapCache[resId] = imageBitmap
        return imageBitmap
    }

    private fun trimTransparentBounds(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        if (w <= 1 || h <= 1) return src
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)

        var minX = w
        var minY = h
        var maxX = -1
        var maxY = -1

        for (y in 0 until h) {
            val rowOffset = y * w
            for (x in 0 until w) {
                val alpha = (pixels[rowOffset + x] ushr 24) and 0xFF
                if (alpha > 12) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }

        if (maxX < minX || maxY < minY) return src
        val cropW = (maxX - minX + 1).coerceAtLeast(1)
        val cropH = (maxY - minY + 1).coerceAtLeast(1)
        if (cropW == w && cropH == h) return src
        return Bitmap.createBitmap(src, minX, minY, cropW, cropH)
    }

    fun loadDrawableAsImageBitmap(@DrawableRes resId: Int): ImageBitmap? {
        if (resId == 0) return null
        drawableBitmapCache[resId]?.let { return it }
        val options = BitmapFactory.Options().apply {
            inScaled = false
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeResource(context.resources, resId, options) ?: return null
        val imageBitmap = decoded.asImageBitmap()
        drawableBitmapCache[resId] = imageBitmap
        return imageBitmap
    }

    private fun generatePixelArtMonsterGirlBitmap(species: MonsterGirlSpecies): ImageBitmap {
        val widthPx = 32
        val heightPx = 48
        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bmp)
        val p = Paint().apply {
            isAntiAlias = false
            style = Paint.Style.FILL
        }

        fun px(x: Int, y: Int, w: Int, h: Int, argb: Long) {
            p.color = argb.toInt()
            canvas.drawRect(
                x.toFloat(),
                y.toFloat(),
                (x + w).toFloat(),
                (y + h).toFloat(),
                p
            )
        }

        val outline = 0xFF140E1CL
        val skin = when (species) {
            MonsterGirlSpecies.SLIME -> 0xFF56CCF2L
            MonsterGirlSpecies.AUTOMATON, MonsterGirlSpecies.GOLEM -> 0xFFD0D8E8L
            MonsterGirlSpecies.VAMPIRE, MonsterGirlSpecies.BANSHEE, MonsterGirlSpecies.JIANGSHI -> 0xFFF2EAF8L
            else -> 0xFFFFDFC4L
        }
        val primaryColor = (0xFF000000L or (species.origin.badgeColorHex and 0x00FFFFFFL))
        val hairColor = when (species) {
            MonsterGirlSpecies.DRAGONKIN -> 0xFFFF5252L
            MonsterGirlSpecies.CENTAUR -> 0xFFD99B66L
            MonsterGirlSpecies.SLIME -> 0xFF2D9CDBL
            MonsterGirlSpecies.KITSUNE -> 0xFFF2C94CL
            MonsterGirlSpecies.ARACHNE -> 0xFFE0D7EC0L
            else -> primaryColor
        }

        when (species) {
            MonsterGirlSpecies.CENTAUR -> {
                px(7, 30, 19, 10, 0xFF8B5A2BL)
                px(6, 29, 21, 1, outline)
                px(8, 40, 3, 7, 0xFF8B5A2BL)
                px(12, 40, 3, 7, 0xFF6E4720L)
                px(19, 40, 3, 7, 0xFF6E4720L)
                px(23, 40, 3, 7, 0xFF8B5A2BL)
                px(8, 45, 3, 3, outline)
                px(12, 45, 3, 3, outline)
                px(19, 45, 3, 3, outline)
                px(23, 45, 3, 3, outline)
                px(25, 31, 4, 8, hairColor)
                px(9, 23, 10, 12, 0xFFF7F3FAL)
            }
            MonsterGirlSpecies.SLIME -> {
                px(6, 38, 20, 9, 0xFF2D9CDBL)
                px(8, 28, 16, 11, 0xFF56CCF2L)
                px(5, 45, 22, 3, 0xFF1B75A8L)
                px(9, 30, 3, 6, 0xFFB8ECFFL)
            }
            MonsterGirlSpecies.ARACHNE -> {
                px(8, 31, 16, 11, 0xFF2C1E38L)
                px(3, 34, 4, 13, outline)
                px(7, 36, 3, 11, primaryColor)
                px(22, 36, 3, 11, primaryColor)
                px(25, 34, 4, 13, outline)
            }
            else -> {
                px(22, 32, 6, 4, primaryColor)
                px(26, 29, 4, 4, 0xFFFF6B4AL)
                px(11, 36, 4, 11, 0xFF2A2335L)
                px(17, 36, 4, 11, 0xFF2A2335L)
                px(10, 44, 5, 4, outline)
                px(17, 44, 5, 4, outline)
                px(9, 24, 14, 13, 0xFFF7F3FAL)
                px(10, 25, 12, 10, primaryColor)
                px(12, 25, 8, 11, 0xFFF7F3FAL)
            }
        }

        px(10, 20, 12, 10, outline)
        px(11, 21, 10, 8, primaryColor)
        px(13, 22, 6, 7, 0xFFF7F3FAL)
        px(8, 21, 3, 8, skin)
        px(21, 21, 3, 8, skin)

        px(9, 8, 14, 12, outline)
        px(10, 9, 12, 10, hairColor)
        px(11, 11, 10, 8, skin)
        px(9, 11, 2, 10, hairColor)
        px(21, 11, 2, 10, hairColor)
        px(12, 14, 2, 3, outline)
        px(18, 14, 2, 3, outline)
        px(12, 14, 1, 1, 0xFFFFFFFFL)
        px(18, 14, 1, 1, 0xFFFFFFFFL)
        px(11, 16, 2, 1, 0xFFFF8A80L)
        px(19, 16, 2, 1, 0xFFFF8A80L)
        px(15, 17, 2, 1, outline)

        when (species) {
            MonsterGirlSpecies.DRAGONKIN -> {
                px(6, 4, 4, 5, 0xFF3D334DL)
                px(5, 2, 3, 3, 0xFFF4C44EL)
                px(22, 4, 4, 5, 0xFF3D334DL)
                px(24, 2, 3, 3, 0xFFF4C44EL)
                px(12, 3, 8, 5, 0xFFFFFFFFL)
            }
            MonsterGirlSpecies.CENTAUR, MonsterGirlSpecies.KITSUNE, MonsterGirlSpecies.WEREWOLF, MonsterGirlSpecies.NEKOMATA -> {
                px(8, 4, 4, 5, hairColor)
                px(9, 5, 2, 3, 0xFFFFB4A2L)
                px(20, 4, 4, 5, hairColor)
                px(21, 5, 2, 3, 0xFFFFB4A2L)
            }
            else -> {
                px(13, 3, 6, 4, primaryColor)
            }
        }

        return bmp.asImageBitmap()
    }

    private fun generateHighRes25DStationSliceBitmap(
        category: StationCategory,
        sliceIndex: Int,
        tier: Int
    ): ImageBitmap {
        val w = 256
        val h = 288
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            isFilterBitmap = true
            style = Paint.Style.FILL
        }

        val topX = 128f
        val topY = 160f
        val rightX = 248f
        val rightY = 220f
        val bottomX = 128f
        val bottomY = 280f
        val leftX = 8f
        val leftY = 220f

        val trimHex = UniversalStylePalette.TRIM_ACCENT_HEX
        val tr = ((trimHex shr 16) and 0xFF).toInt()
        val tg = ((trimHex shr 8) and 0xFF).toInt()
        val tb = (trimHex and 0xFF).toInt()

        val wallHex = UniversalStylePalette.WALL_COLOR_HEX
        val wr = ((wallHex shr 16) and 0xFF).toInt()
        val wg = ((wallHex shr 8) and 0xFF).toInt()
        val wb = (wallHex and 0xFF).toInt()

        fun drawSmoothPoly(pts: FloatArray, shader: Shader? = null, solidColor: Int = 0) {
            val path = android.graphics.Path().apply {
                moveTo(pts[0], pts[1])
                var i = 2
                while (i < pts.size) {
                    lineTo(pts[i], pts[i + 1])
                    i += 2
                }
                close()
            }
            paint.shader = shader
            if (shader == null) paint.color = solidColor
            paint.style = Paint.Style.FILL
            canvas.drawPath(path, paint)
            paint.shader = null
        }

        if (category == StationCategory.DINING_TABLE) {
            val tableTopHeight = 84f
            paint.color = android.graphics.Color.argb(95, 10, 8, 16)
            canvas.drawOval(64f, 194f, 192f, 250f, paint)
            drawSmoothPoly(
                floatArrayOf(
                    topX, topY - tableTopHeight + 8f,
                    rightX - 16f, rightY - tableTopHeight,
                    bottomX, bottomY - tableTopHeight - 8f,
                    leftX + 16f, leftY - tableTopHeight
                ),
                shader = LinearGradient(
                    topX, topY - tableTopHeight,
                    bottomX, bottomY - tableTopHeight,
                    android.graphics.Color.rgb(252, 247, 240),
                    android.graphics.Color.rgb(226, 216, 204),
                    Shader.TileMode.CLAMP
                )
            )
            return bmp.asImageBitmap()
        }

        val blockHeight = 112f
        drawSmoothPoly(
            floatArrayOf(
                leftX, leftY,
                bottomX, bottomY,
                bottomX, bottomY - blockHeight,
                leftX, leftY - blockHeight
            ),
            solidColor = android.graphics.Color.rgb((wr + 40).coerceAtMost(220), (wg + 40).coerceAtMost(220), (wb + 40).coerceAtMost(220))
        )
        drawSmoothPoly(
            floatArrayOf(
                bottomX, bottomY,
                rightX, rightY,
                rightX, rightY - blockHeight,
                bottomX, bottomY - blockHeight
            ),
            solidColor = android.graphics.Color.rgb(tr, tg, tb)
        )
        return bmp.asImageBitmap()
    }

    private fun generateHighRes25DEnvironmentPropBitmap(
        category: EnvironmentAssetCategory
    ): ImageBitmap {
        return generateHighRes25DStationSliceBitmap(
            category = if (category == EnvironmentAssetCategory.Table) StationCategory.DINING_TABLE else StationCategory.FLAME_STOVE,
            sliceIndex = 0,
            tier = 1
        )
    }

    /**
     * Milestone 11 Procedural 2.5D Isometric Structure Bitmap Generator for:
     * - `wall01` ("Cutaway Partition Wall" — blocks pathfinding)
     * - `door01` ("Passable Room Doorway" — passable)
     */
    private fun generateHighRes25DStructureBitmap(
        isDoor: Boolean,
        direction: IsoDirection
    ): ImageBitmap {
        val w = 256
        val h = 288
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            isFilterBitmap = true
            style = Paint.Style.FILL
        }

        val topX = 128f
        val topY = 160f
        val rightX = 248f
        val rightY = 220f
        val bottomX = 128f
        val bottomY = 280f
        val leftX = 8f
        val leftY = 220f

        fun drawPoly(pts: FloatArray, argb: Int) {
            val path = android.graphics.Path().apply {
                moveTo(pts[0], pts[1])
                var i = 2
                while (i < pts.size) {
                    lineTo(pts[i], pts[i + 1])
                    i += 2
                }
                close()
            }
            paint.color = argb
            paint.style = Paint.Style.FILL
            canvas.drawPath(path, paint)
        }

        val wallHeight = 148f
        if (!isDoor) {
            // Milestone 14 Red Wall Placeholders:
            // Skinny isometric crimson-red wall aesthetic matching the exterior walls of the restaurant!
            val halfThickX = 18f
            val halfThickY = 9f
            val isNWSEAxis = direction == IsoDirection.SW || direction == IsoDirection.NW

            if (isNWSEAxis) {
                // Skinny red wall slab oriented along the SW-NE / NW-SE isometric axis
                val p0x = leftX + 20f
                val p0y = leftY - 10f
                val p1x = rightX - 20f
                val p1y = rightY - 10f
                // Front face (Bright Crimson Red)
                drawPoly(
                    floatArrayOf(
                        p0x, p0y + halfThickY,
                        p1x, p1y + halfThickY,
                        p1x, p1y + halfThickY - wallHeight,
                        p0x, p0y + halfThickY - wallHeight
                    ),
                    android.graphics.Color.argb(255, 194, 52, 72)
                )
                // Side edge face (Deep Crimson Shadow)
                drawPoly(
                    floatArrayOf(
                        p1x, p1y + halfThickY,
                        p1x + halfThickX, p1y,
                        p1x + halfThickX, p1y - wallHeight,
                        p1x, p1y + halfThickY - wallHeight
                    ),
                    android.graphics.Color.argb(255, 142, 34, 50)
                )
                // Top cap (Rose Red Trim matching exterior walls)
                drawPoly(
                    floatArrayOf(
                        p0x, p0y + halfThickY - wallHeight,
                        p1x, p1y + halfThickY - wallHeight,
                        p1x + halfThickX, p1y - wallHeight,
                        p0x + halfThickX, p0y - wallHeight
                    ),
                    android.graphics.Color.argb(255, 242, 92, 112)
                )
            } else {
                // Skinny red wall slab oriented along the perpendicular axis
                val p0x = topX - 10f
                val p0y = topY + 10f
                val p1x = bottomX - 10f
                val p1y = bottomY - 10f
                drawPoly(
                    floatArrayOf(
                        p0x, p0y,
                        p1x, p1y,
                        p1x, p1y - wallHeight,
                        p0x, p0y - wallHeight
                    ),
                    android.graphics.Color.argb(255, 194, 52, 72)
                )
                drawPoly(
                    floatArrayOf(
                        p1x, p1y,
                        p1x + halfThickX, p1y - halfThickY,
                        p1x + halfThickX, p1y - halfThickY - wallHeight,
                        p1x, p1y - wallHeight
                    ),
                    android.graphics.Color.argb(255, 142, 34, 50)
                )
                drawPoly(
                    floatArrayOf(
                        p0x, p0y - wallHeight,
                        p1x, p1y - wallHeight,
                        p1x + halfThickX, p1y - halfThickY - wallHeight,
                        p0x + halfThickX, p0y - halfThickY - wallHeight
                    ),
                    android.graphics.Color.argb(255, 242, 92, 112)
                )
            }
        } else {
            // Passable Doorway threshold sill on floor + open arch pillars
            drawPoly(
                floatArrayOf(
                    topX, topY,
                    rightX, rightY,
                    bottomX, bottomY,
                    leftX, leftY
                ),
                android.graphics.Color.argb(180, 76, 224, 179)
            )
            val pillarH = 132f
            // Left jamb pillar
            drawPoly(
                floatArrayOf(
                    leftX, leftY,
                    leftX + 36f, leftY + 18f,
                    leftX + 36f, leftY + 18f - pillarH,
                    leftX, leftY - pillarH
                ),
                android.graphics.Color.argb(235, 76, 224, 179)
            )
            // Right jamb pillar
            drawPoly(
                floatArrayOf(
                    rightX - 36f, rightY + 18f,
                    rightX, rightY,
                    rightX, rightY - pillarH,
                    rightX - 36f, rightY + 18f - pillarH
                ),
                android.graphics.Color.argb(235, 56, 182, 144)
            )
        }

        return bmp.asImageBitmap()
    }

    private fun generatePixelArtCustomerBitmap(variant: Int): ImageBitmap {
        val widthPx = 32
        val heightPx = 48
        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bmp)
        val p = Paint().apply {
            isAntiAlias = false
            style = Paint.Style.FILL
        }

        fun px(x: Int, y: Int, w: Int, h: Int, argb: Long) {
            p.color = argb.toInt()
            canvas.drawRect(
                x.toFloat(),
                y.toFloat(),
                (x + w).toFloat(),
                (y + h).toFloat(),
                p
            )
        }

        val outline = 0xFF140E1CL
        val skin = 0xFFFFDFC4L
        val jacketColor = when (variant) {
            0 -> 0xFF3A7BD5L
            1 -> 0xFF27AE60L
            2 -> 0xFFE67E22L
            else -> 0xFF8E44ADL
        }
        val hairColor = when (variant) {
            0 -> 0xFF4A3525L
            1 -> 0xFF2C221EL
            2 -> 0xFFD4AC0DL
            else -> 0xFF6E2C00L
        }

        px(11, 35, 4, 11, 0xFF2C3E50L)
        px(17, 35, 4, 11, 0xFF2C3E50L)
        px(10, 44, 5, 4, outline)
        px(17, 44, 5, 4, outline)

        px(9, 20, 14, 15, outline)
        px(10, 21, 12, 13, jacketColor)
        px(14, 21, 4, 12, 0xFFF5F7FAL)
        px(7, 22, 3, 10, jacketColor)
        px(22, 22, 3, 10, jacketColor)
        px(7, 30, 3, 3, skin)
        px(22, 30, 3, 3, skin)

        px(9, 8, 14, 12, outline)
        px(10, 9, 12, 5, hairColor)
        px(11, 12, 10, 8, skin)
        px(12, 14, 2, 2, outline)
        px(18, 14, 2, 2, outline)
        px(14, 17, 4, 1, outline)

        return bmp.asImageBitmap()
    }
}

@Composable
fun rememberSpriteAssetRegistry(): SpriteAssetRegistry {
    val context = LocalContext.current
    return remember(context) {
        SpriteAssetRegistry(context.applicationContext)
    }
}
