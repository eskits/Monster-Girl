package com.example.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.Image
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AgentAiState
import com.example.model.AmbientPedestrian
import com.example.model.ApplicantCandidate
import com.example.model.BlackboardTaskStatus
import com.example.model.BlackboardTaskType
import com.example.model.BuildMenuTab
import com.example.model.CallOutEvent
import com.example.model.CarEntity
import com.example.model.CrateEntity
import com.example.model.CustomerPatronState
import com.example.model.CustomerPatronToken
import com.example.model.DayOfWeekCalendar
import com.example.model.DeliveryDriverEntity
import com.example.model.DeliveryDriverState
import com.example.model.DeliveryVanPhase
import com.example.model.DeliveryVanState
import com.example.model.EnvironmentAssetCategory
import com.example.model.EnvironmentPropFixture
import com.example.model.GameState
import com.example.model.GridConstants
import com.example.model.GridCoord
import com.example.model.GridTileCell
import com.example.model.InputMode
import com.example.model.IsometricViewportUiState
import com.example.R
import com.example.model.DayOfWeek
import com.example.model.LandParcelState
import com.example.model.MonsterGirlSpecies
import com.example.model.MonsterOrigin
import com.example.model.PatienceArchetype
import com.example.model.PendingSupplyOrder
import com.example.model.PlacedEntityOutlinerItem
import com.example.model.CityMapLotSpec
import com.example.model.Recipe
import com.example.model.RecipeCategory
import com.example.model.RestaurantArchetype
import com.example.model.RestaurantInstance
import com.example.model.RoomZoneType
import com.example.model.ShiftBlock
import com.example.model.ShiftPhase
import com.example.model.StaffEntity
import com.example.model.StaffGridToken
import com.example.model.StaffRole
import com.example.model.StationCategory
import com.example.model.StationFixture
import com.example.model.StationRole
import com.example.model.StationTierSpec
import com.example.model.SupplyCatalog
import com.example.model.SupplyDepartmentHeader
import com.example.model.SupplyFilterCategory
import com.example.model.SupplyIngredientType
import com.example.model.SupplyOfferCategory
import com.example.model.SupplyOfferItem
import com.example.model.TileTerrainType
import com.example.model.TimeOffRequest
import com.example.model.TimeOffRequestStatus
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import com.example.model.AreaEvent
import com.example.model.CodexCategory
import com.example.model.Season
import com.example.model.UniversalStylePalette
import com.example.model.VIPType
import com.example.model.WeatherEvent
import com.example.model.WeeklySchedule
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Milestone 3, 6, 7 & 13 Renderable Entity Hierarchy for Painter's Algorithm Z-Sorting:
 * Every vertical object on the isometric floor (each 1x1 slice of the 2x1 Cooking Station,
 * the 1x1/2x1 Diner Table, Environment Props [Seating, WallDecor, FloorDecor, Recreation],
 * Physical Supply Crates on the Loading Dock, moving 2D Monster Girl billboard sprites,
 * and Human Customers) is sorted by:
 * 1. `sortDepth = anchorWorldX + anchorWorldY` (isometric front-to-back depth plane)
 * 2. `worldY` (tie-breaker ensuring entities at smaller Y / further back are drawn first
 *    when diagonally adjacent to a multi-tile station slice)
 * 3. `layerOrder` (deterministic tie-breaker; FloorDecor uses -2 so rugs stay under feet)
 */
/**
 * Base unscaled pixel height (`44f`) matching the top surface elevation of 1x1 counter sprites
 * above the isometric tile floor center before [COUNTER_AND_TABLE_SCALE] is applied.
 */
const val COUNTER_SURFACE_HEIGHT: Float = 44f

/**
 * QoL Polish Phase Section 1 — Visual Scaling & Clutter Removal Overrides:
 * - [COUNTER_SCALE] (`1.05f`): Dynamically/explicitly applied to Prep Counters, Sinks, and Stoves so counters
 *   completely fill their grid footprint and seamlessly connect edge-to-edge without gaps.
 * - [TABLE_SCALE] (`0.85f`) & [CHAIR_SEATING_SCALE] (`0.85f`): Shrunk slightly so tables and chairs fit cleanly.
 * - [TABLE_Z_HEIGHT_DROP_FACTOR] (`0.14f`): Decreases the height Z-offset of tables specifically so they sit lower to the ground.
 * - [FRIDGE_LARGE_APPLIANCE_SCALE] (`0.70f`): Applied to Fridges & Large Storage Appliances so they don't tower over walls.
 * - [TABLETOP_DECOR_SCALE] (`0.48f`): Applied to Tabletop Decor items while retaining `(baseCounterHeight * counterScale)` Z-elevation.
 * - [DEFAULT_CHARACTER_SCALE] (`1.28f`): Applied to `StaffEntity`.
 * - [PATRON_CHARACTER_SCALE] (`1.36f`): Increased `patronScale` so patrons look taller than the `0.85f` chairs.
 */
const val COUNTER_SCALE: Float = 1.05f
const val COUNTER_AND_TABLE_SCALE: Float = COUNTER_SCALE
const val TABLE_SCALE: Float = 0.85f
const val CHAIR_SEATING_SCALE: Float = 0.85f
const val TABLE_Z_HEIGHT_DROP_FACTOR: Float = 0.14f
const val FRIDGE_LARGE_APPLIANCE_SCALE: Float = 0.70f
const val TABLETOP_DECOR_SCALE: Float = 0.48f
const val DEFAULT_FURNITURE_SCALE: Float = 0.85f
const val DEFAULT_CHARACTER_SCALE: Float = 1.28f
const val PATRON_CHARACTER_SCALE: Float = 1.36f

fun resolveAssetSpecificScale(
    assetKey: String?,
    category: EnvironmentAssetCategory
): Float {
    val key = assetKey?.lowercase().orEmpty()
    return when {
        category == EnvironmentAssetCategory.TabletopDecor ||
            key.startsWith("board") ||
            key.startsWith("grater") ||
            key.startsWith("pestle") ||
            key.startsWith("coffeemachine") ||
            key.startsWith("hotplate02") ||
            key.startsWith("hotoplate02") -> TABLETOP_DECOR_SCALE

        key.startsWith("counter") ||
            key.startsWith("sink") ||
            (key.startsWith("cooker") && !key.startsWith("cookerhood")) -> COUNTER_SCALE

        category == EnvironmentAssetCategory.Table ||
            key.startsWith("table") -> TABLE_SCALE

        category == EnvironmentAssetCategory.Seating ||
            key.startsWith("chair") ||
            key.startsWith("stool") -> CHAIR_SEATING_SCALE

        key.startsWith("fridge") ||
            key.startsWith("cabinet") ||
            key.startsWith("rack") ||
            key.startsWith("keg") ||
            category == EnvironmentAssetCategory.Appliance -> FRIDGE_LARGE_APPLIANCE_SCALE

        else -> DEFAULT_FURNITURE_SCALE
    }
}

private sealed interface DepthDrawable : Comparable<DepthDrawable> {
    val sortDepth: Float
    val worldY: Float
    val layerOrder: Int

    override fun compareTo(other: DepthDrawable): Int {
        val depthDiff = this.sortDepth.compareTo(other.sortDepth)
        if (depthDiff != 0) return depthDiff
        val yDiff = this.worldY.compareTo(other.worldY)
        if (yDiff != 0) return yDiff
        return this.layerOrder.compareTo(other.layerOrder)
    }
}

private data class StationSliceDrawable(
    val cell: GridTileCell,
    val station: StationFixture,
    val sliceIndex: Int,
    val hasServedPlate: Boolean = false,
    override val sortDepth: Float,
    override val worldY: Float,
    override val layerOrder: Int = 0
) : DepthDrawable

private data class EnvironmentPropDrawable(
    val prop: EnvironmentPropFixture,
    override val sortDepth: Float,
    override val worldY: Float,
    override val layerOrder: Int = prop.category.zLayerOrderBias
) : DepthDrawable

private data class SupplyCrateDrawable(
    val crate: CrateEntity,
    override val sortDepth: Float,
    override val worldY: Float,
    override val layerOrder: Int = 0
) : DepthDrawable

private data class MonsterGirlBillboardDrawable(
    val staff: StaffGridToken,
    val isSelectedStaff: Boolean,
    override val sortDepth: Float,
    override val worldY: Float,
    override val layerOrder: Int = 1
) : DepthDrawable

private data class CustomerPatronDrawable(
    val patron: CustomerPatronToken,
    override val sortDepth: Float,
    override val worldY: Float,
    override val layerOrder: Int = 2
) : DepthDrawable

private data class DeliveryVanDrawable(
    val van: DeliveryVanState,
    override val sortDepth: Float,
    override val worldY: Float,
    override val layerOrder: Int = 3
) : DepthDrawable

private data class DeliveryDriverDrawable(
    val driver: DeliveryDriverEntity,
    override val sortDepth: Float,
    override val worldY: Float,
    override val layerOrder: Int = 2
) : DepthDrawable

private data class WalkInApplicantDrawable(
    val applicant: ApplicantCandidate,
    val coord: GridCoord,
    val anchorWorldX: Float,
    val anchorWorldY: Float,
    override val sortDepth: Float,
    override val worldY: Float,
    override val layerOrder: Int = 2
) : DepthDrawable

private data class RoadCarDrawable(
    val car: CarEntity,
    override val sortDepth: Float,
    override val worldY: Float,
    override val layerOrder: Int = 3
) : DepthDrawable

private data class AmbientPedestrianDrawable(
    val pedestrian: AmbientPedestrian,
    override val sortDepth: Float,
    override val worldY: Float,
    override val layerOrder: Int = 2
) : DepthDrawable

private data class WallStructureDrawable(
    val cell: GridTileCell,
    override val sortDepth: Float,
    override val worldY: Float,
    override val layerOrder: Int = -1
) : DepthDrawable

/**
 * Milestone 12 & 14.9 Hitbox Z-Sorting Entry:
 * Stores the screen-space bounding box [rect] and isometric Z-depth ([zDepth] = y + x)
 * of an active entity so touch/click detection in Build Mode and Selection Mode can sort
 * all active entities by `y + x` descending and intercept the front-most bounding box first.
 */
private data class DrawnEntityHitbox(
    val rect: Rect,
    val tileX: Int,
    val tileY: Int,
    val zDepth: Float,
    val staffId: String? = null,
    val applicantId: String? = null,
    val isFurnitureOrStructure: Boolean = true
)

/**
 * Milestone 7, 12 & 13 Root Screen:
 * - Renders 2.5D high-res environment/furniture assets via [AssetRegistry] using `FilterQuality.High`
 *   and per-item dynamic `yOffset` bottom-center tile anchoring.
 * - Preserves 2D flat pixel-art Monster Girl & Customer billboard sprites with `FilterQuality.None`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Milestone1IsometricScreen(
    uiState: IsometricViewportUiState,
    onSelectTile: (Int, Int) -> Unit,
    onSelectStaff: (String) -> Unit,
    onAnnexParcel: (Int, Int) -> Unit,
    onAnnexNextParcel: () -> Unit,
    onUpgradeSelectedStation: () -> Unit,
    onPaintZone: (RoomZoneType) -> Unit,
    onCycleStyleTheme: () -> Unit,
    onToggleParcelOverlay: () -> Unit,
    onToggleGridCoords: () -> Unit,
    onToggleSpeciesCodex: (Boolean) -> Unit,
    onToggleStarterCandidate: (String) -> Unit = {},
    onConfirmStarterDraft: () -> Unit = {},
    onRerollStarterDraft: () -> Unit = {},
    onSpawnOnlineApp: () -> Unit = {},
    onSpawnWalkIn: () -> Unit = {},
    onAcceptApplicant: (String) -> Unit = {},
    onRejectApplicant: (String) -> Unit = {},
    onToggleAutonomousAi: () -> Unit = {},
    onNudgeYOffset: (Float) -> Unit = {},
    onCycleAsset: (Int) -> Unit = {},
    onRotateAsset: () -> Unit = {},
    onToggleBuildMode: () -> Unit = {},
    onToggleBuildShop: () -> Unit = {},
    onSelectShopCategory: (FurnitureCategory) -> Unit = {},
    onBuyFurnitureItem: (String) -> Unit = {},
    onRotatePendingPlacement: () -> Unit = {},
    onCancelPlacement: () -> Unit = {},
    onStartNextDayShift: () -> Unit = {},
    onToggleShiftSpeed: () -> Unit = {},
    onFastForwardToClosing: () -> Unit = {},
    onToggleZonePaintMode: () -> Unit = {},
    onSelectBuildPaintZone: (RoomZoneType) -> Unit = {},
    onPaintTileOnDrag: (Int, Int) -> Unit = { _, _ -> },
    onDeselectStaff: () -> Unit = {},
    onToggleStaffRole: (String) -> Unit = {},
    onSetStaffRole: (String, StaffRole) -> Unit = { _, _ -> },
    onSkipDayFive: () -> Unit = {},
    onToggleHrDashboard: () -> Unit = {},
    onToggleSupplyModal: () -> Unit = {},
    onOrderSupplyCrates: (SupplyIngredientType, Boolean) -> Unit = { _, _ -> },
    onOrderSupplyOffer: (String, Boolean) -> Unit = { _, _ -> },
    onToggleVerticalMenu: () -> Unit = {},
    onConfirmParcelExpansion: () -> Unit = {},
    onDismissParcelExpansion: () -> Unit = {},
    onDragPlacementStartOrMove: (Int, Int) -> Unit = { _, _ -> },
    onDragPlacementRelease: (Int, Int) -> Unit = { _, _ -> },
    onOpenPlacedItemsDirectory: () -> Unit = {},
    onSelectBuildMenuTab: (BuildMenuTab) -> Unit = {},
    onSelectPlacedEntityFromOutliner: (String) -> Unit = {},
    onClearSelectedPlacedEntity: () -> Unit = {},
    onRotateSelectedPlacedEntity: () -> Unit = {},
    onMoveSelectedPlacedEntity: () -> Unit = {},
    onDeleteSelectedPlacedEntity: () -> Unit = {},
    onSelectInputMode: (InputMode) -> Unit = {},
    onSelectWalkInApplicant: (String) -> Unit = {},
    onReviewApplicant: (String) -> Unit = {},
    onDismissApplicantReview: () -> Unit = {},
    onOfferJobToApplicant: (String, Int, StaffRole) -> Unit = { _, _, _ -> },
    onToggleMenuPricing: () -> Unit = {},
    onAdjustRecipePrice: (String, Int) -> Unit = { _, _ -> },
    onResetRecipePrices: () -> Unit = {},
    onConfirmInitialSchedule: () -> Unit = {},
    onToggleZoneOverlay: () -> Unit = {},
    onCycleFloorTexture: () -> Unit = {},
    onOpenScheduleMaker: (Boolean) -> Unit = {},
    onCloseScheduleMaker: () -> Unit = {},
    onUpdateStaffDayShifts: (String, DayOfWeek, List<ShiftBlock>) -> Unit = { _, _, _ -> },
    onConfirmAndSaveSchedule: (Map<String, WeeklySchedule>) -> Unit = {},
    onRunAutoScheduler: () -> Map<String, WeeklySchedule>? = { null },
    onApproveTimeOffRequest: (String) -> Unit = {},
    onDenyTimeOffRequest: (String) -> Unit = {},
    onTerminateStaff: (String) -> Unit = {},
    onResolveCallOutCoverage: () -> Unit = {},
    onResolveCallOutTempAgency: () -> Unit = {},
    onResolveCallOutManualOverride: () -> Unit = {},
    onSaveGame: () -> Unit = {},
    onToggleRecipeShop: () -> Unit = {},
    onUnlockRecipe: (String) -> Unit = {},
    onToggleRecipeOnActiveMenu: (String) -> Unit = {},
    onStartNewGame: (String, RestaurantArchetype) -> Unit = { _, _ -> },
    onToggleCityMap: () -> Unit = {},
    onSwitchRestaurant: (Int) -> Unit = {},
    onCycleActiveRestaurant: (Int) -> Unit = {},
    onPurchaseFranchiseLot: (Int, RestaurantArchetype, String) -> Unit = { _, _, _ -> },
    onToggleFoodTrends: () -> Unit = {},
    onToggleDailySpecial: () -> Unit = {},
    onSelectDailySpecial: (String?) -> Unit = {},
    onToggleGlobalInventory: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Milestone 18.1 Section 2 — The Boot UI Sequence:
    // If no save file exists (new game), halt at the full-screen "Choose Your Concept" UI menu before loading the grid.
    if (uiState.gameState == GameState.NEW_GAME_SETUP) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            NewGameSetupScreen(
                initialRestaurantName = uiState.restaurantName,
                initialArchetype = uiState.restaurantArchetype,
                onStartGame = onStartNewGame
            )
        }
        return
    }

    var zoom by remember { mutableFloatStateOf(1.15f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var showActiveTasksSubMenu by remember { mutableStateOf(false) }
    val spriteRegistry = rememberSpriteAssetRegistry()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 1. Full-Bleed 2:1 Isometric Projection Viewport Canvas with True Drag-and-Drop & Hitbox Raycasting
        IsometricGridCanvas(
            uiState = uiState,
            spriteRegistry = spriteRegistry,
            zoom = zoom,
            panOffset = panOffset,
            onTransformGesture = { panChange, zoomChange ->
                zoom = (zoom * zoomChange).coerceIn(0.45f, 2.60f)
                panOffset += panChange
            },
            onResetCamera = {
                zoom = 1.15f
                panOffset = Offset.Zero
            },
            onTileTapped = onSelectTile,
            onPaintTileOnDrag = onPaintTileOnDrag,
            onDragPlacementStartOrMove = onDragPlacementStartOrMove,
            onDragPlacementRelease = onDragPlacementRelease,
            onSelectStaff = onSelectStaff,
            onSelectWalkInApplicant = onSelectWalkInApplicant,
            onDeselectStaff = onDeselectStaff,
            modifier = Modifier
                .fillMaxSize()
                .testTag("isometric_viewport_canvas")
        )

        // 1B. Milestone 17.1 Section 1 — Day/Night Cycle & Interior Lighting Mask (BlendMode.Clear)
        DayNightLightingMaskOverlay(
            uiState = uiState,
            zoom = zoom,
            panOffset = panOffset,
            modifier = Modifier
                .fillMaxSize()
                .testTag("day_night_lighting_mask_canvas")
        )

        // 1C. Milestone 17.1 Sections 2 & 3 — Lightweight Weather Particle & Global Tint Overlay (32 Weather Events)
        WeatherOverlay(
            activeWeatherEvent = uiState.shiftCycle.activeWeatherEvent,
            modifier = Modifier
                .fillMaxSize()
                .testTag("weather_particle_overlay_canvas")
        )

        // 2. Top Telemetry & Single Hamburger "Menu" Button Bar (Safe Drawing Insets)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .fillMaxWidth()
        ) {
            TopEngineTelemetryBar(
                uiState = uiState,
                isActiveTasksOpen = showActiveTasksSubMenu || uiState.showActiveTasksModal,
                onToggleActiveTasks = { showActiveTasksSubMenu = !showActiveTasksSubMenu },
                onToggleHrDashboard = onToggleHrDashboard,
                onToggleShiftSpeed = onToggleShiftSpeed,
                onToggleVerticalMenu = onToggleVerticalMenu
            )
        }

        // 3. Bottom A* Movement, Build Placement Banner & Dynamic Grid Control Deck
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .fillMaxWidth()
        ) {
            BottomGridControlDeck(
                uiState = uiState,
                onSelectStaff = onSelectStaff,
                onDeselectStaff = onDeselectStaff,
                onToggleStaffRole = onToggleStaffRole,
                onToggleHrDashboard = onToggleHrDashboard,
                onPaintZone = onPaintZone,
                onAcceptApplicant = onAcceptApplicant,
                onRejectApplicant = onRejectApplicant,
                onNudgeYOffset = onNudgeYOffset,
                onCycleAsset = onCycleAsset,
                onRotateAsset = onRotateAsset,
                onToggleBuildMode = onToggleBuildMode,
                onToggleBuildShop = onToggleBuildShop,
                onOpenPlacedItemsDirectory = onOpenPlacedItemsDirectory,
                onClearSelectedPlacedEntity = onClearSelectedPlacedEntity,
                onRotateSelectedPlacedEntity = onRotateSelectedPlacedEntity,
                onMoveSelectedPlacedEntity = onMoveSelectedPlacedEntity,
                onDeleteSelectedPlacedEntity = onDeleteSelectedPlacedEntity,
                onRotatePendingPlacement = onRotatePendingPlacement,
                onCancelPlacement = onCancelPlacement,
                onToggleZonePaintMode = onToggleZonePaintMode,
                onSelectBuildPaintZone = onSelectBuildPaintZone,
                onSelectInputMode = onSelectInputMode,
                onToggleZoneOverlay = onToggleZoneOverlay,
                onCycleFloorTexture = onCycleFloorTexture
            )
        }

        // 3B. Milestone 18.4 Section 4 — Quick-Switch Arrows (On-Screen Navigation):
        // Translucent North/Up and South/Down arrow buttons on the edges of the screen when ownedRestaurants.size > 1
        if (uiState.ownedRestaurants.size > 1) {
            val totalOwned = uiState.ownedRestaurants.size
            val prevIndex = ((uiState.activeRestaurantIndex - 1) % totalOwned + totalOwned) % totalOwned
            val nextIndex = (uiState.activeRestaurantIndex + 1) % totalOwned
            val prevInstance = uiState.ownedRestaurants.getOrNull(prevIndex)
            val nextInstance = uiState.ownedRestaurants.getOrNull(nextIndex)

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp)
                    .testTag("franchise_quick_switch_arrows_container")
            ) {
                Surface(
                    onClick = { onCycleActiveRestaurant(-1) },
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0x99181424),
                    border = BorderStroke(1.5.dp, Color(0xAA4CE0B3)),
                    modifier = Modifier
                        .size(width = 56.dp, height = 56.dp)
                        .testTag("quick_switch_north_up_button")
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = "Previous Franchise Restaurant (North)",
                            tint = Color(0xFF4CE0B3),
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = prevInstance?.restaurantArchetype?.iconEmoji ?: "⬆",
                            fontSize = 12.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xAA100D18),
                    border = BorderStroke(1.dp, Color(0x66F4C44E)),
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    Text(
                        text = "${uiState.activeRestaurantIndex + 1}/$totalOwned",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF4C44E),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    onClick = { onCycleActiveRestaurant(1) },
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0x99181424),
                    border = BorderStroke(1.5.dp, Color(0xAA4CE0B3)),
                    modifier = Modifier
                        .size(width = 56.dp, height = 56.dp)
                        .testTag("quick_switch_south_down_button")
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = nextInstance?.restaurantArchetype?.iconEmoji ?: "⬇",
                            fontSize = 12.sp
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = "Next Franchise Restaurant (South)",
                            tint = Color(0xFF4CE0B3),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // 4B. Founding 2-of-6 Starter Pool Selection Overlay (Shown at game start until 2 are picked)
        if (!uiState.hiringPipeline.isStarterDraftComplete) {
            StarterDraftOverlayDialog(
                pool = uiState.hiringPipeline.starterDraftPool,
                selectedIds = uiState.hiringPipeline.selectedStarterIds,
                onToggleCandidate = onToggleStarterCandidate,
                onConfirmSelection = onConfirmStarterDraft,
                onRerollPool = onRerollStarterDraft
            )
        }

        // 4b. Milestone 15.2 Section 4 — The Friday Morning (06:00) Pause Hook Overlay ("Schedule Next Week's Shifts")
        if (uiState.hiringPipeline.isStarterDraftComplete &&
            uiState.isFridaySchedulePromptVisible &&
            !uiState.showScheduleMakerScreen
        ) {
            FridayMorningSchedulePromptOverlay(
                uiState = uiState,
                onScheduleNextWeekClicked = { onOpenScheduleMaker(true) }
            )
        }

        // 4c. Milestone 15.2 Section 2 & 3 — Full-Screen ScheduleMakerScreen
        // Shown during INITIAL_SCHEDULING (after Starter Draft) or when opened from the Friday 06:00 hook / Command Menu
        if (uiState.hiringPipeline.isStarterDraftComplete &&
            (uiState.gameState == GameState.INITIAL_SCHEDULING || uiState.showScheduleMakerScreen)
        ) {
            ScheduleMakerScreen(
                uiState = uiState,
                onUpdateStaffDayShifts = onUpdateStaffDayShifts,
                onRunAutoScheduler = onRunAutoScheduler,
                onConfirmAndSaveSchedule = { updatedSchedules ->
                    onConfirmAndSaveSchedule(updatedSchedules)
                },
                onClose = if (uiState.gameState == GameState.INITIAL_SCHEDULING) {
                    null
                } else {
                    onCloseScheduleMaker
                }
            )
        }

        // 4d. Milestone 15.5 Section 4 — Call-Out Resolution Modal Overlay
        if (uiState.gameState == GameState.CALL_OUT_RESOLUTION && uiState.activeCallOutEvent != null) {
            CallOutModal(
                callOutEvent = uiState.activeCallOutEvent,
                cashBalance = uiState.cashBalance,
                offDutyStaffCount = uiState.foundingStaff.count {
                    !it.isOwner &&
                        !it.isTempWorker &&
                        !it.isTerminatedWalkingOff &&
                        !it.isSpawnedOnGrid &&
                        it.id != uiState.activeCallOutEvent.staffId
                },
                onCallInCoverage = onResolveCallOutCoverage,
                onHireTempAgency = onResolveCallOutTempAgency,
                onManualOverride = onResolveCallOutManualOverride
            )
        }

        // 5. Milestone 8 End-of-Shift (22:00) Summary Overlay
        if (uiState.hiringPipeline.isStarterDraftComplete &&
            uiState.shiftCycle.phase == ShiftPhase.CLOSED_SUMMARY
        ) {
            ShiftSummaryOverlayDialog(
                uiState = uiState,
                onStartNextDayShift = onStartNextDayShift
            )
        }

        // 6. Milestone 14.5 Vertical Sidebar / Full-Screen Navigation Menu Overlay
        if (uiState.showVerticalMainMenu) {
            VerticalNavigationMenuOverlay(
                uiState = uiState,
                onClose = onToggleVerticalMenu,
                onOpenActiveTasks = {
                    onToggleVerticalMenu()
                    showActiveTasksSubMenu = true
                },
                onToggleHrDashboard = {
                    onToggleVerticalMenu()
                    onToggleHrDashboard()
                },
                onToggleSupplyModal = {
                    onToggleVerticalMenu()
                    onToggleSupplyModal()
                },
                onToggleBuildShop = {
                    onToggleVerticalMenu()
                    onToggleBuildShop()
                },
                onOpenPlacedItemsDirectory = {
                    onOpenPlacedItemsDirectory()
                },
                onToggleBuildMode = {
                    onToggleVerticalMenu()
                    onToggleBuildMode()
                },
                onToggleZonePaintMode = {
                    onToggleVerticalMenu()
                    onToggleZonePaintMode()
                },
                onSkipDayFive = {
                    onToggleVerticalMenu()
                    onSkipDayFive()
                },
                onToggleShiftSpeed = onToggleShiftSpeed,
                onFastForwardToClosing = {
                    onToggleVerticalMenu()
                    onFastForwardToClosing()
                },
                onDeselectStaff = onDeselectStaff,
                onToggleAutonomousAi = onToggleAutonomousAi,
                onSpawnOnlineApp = onSpawnOnlineApp,
                onSpawnWalkIn = onSpawnWalkIn,
                onOpenSpeciesCodex = {
                    onToggleVerticalMenu()
                    onToggleSpeciesCodex(true)
                },
                onOpenMenuPricing = {
                    onToggleMenuPricing()
                },
                onOpenScheduleMaker = {
                    onOpenScheduleMaker(uiState.shiftCycle.dayOfWeek == DayOfWeekCalendar.FRIDAY)
                },
                onResetCamera = {
                    zoom = 1.15f
                    panOffset = Offset.Zero
                    onToggleVerticalMenu()
                },
                onToggleParcelOverlay = onToggleParcelOverlay,
                onToggleGridCoords = onToggleGridCoords,
                onSaveGame = onSaveGame,
                onToggleRecipeShop = {
                    onToggleVerticalMenu()
                    onToggleRecipeShop()
                },
                onOpenCityMap = {
                    onToggleVerticalMenu()
                    onToggleCityMap()
                },
                onOpenFoodTrends = {
                    onToggleVerticalMenu()
                    onToggleFoodTrends()
                },
                onOpenDailySpecial = {
                    onToggleVerticalMenu()
                    onToggleDailySpecial()
                },
                onOpenGlobalInventory = {
                    onToggleVerticalMenu()
                    onToggleGlobalInventory()
                }
            )
        }

        // 6A. Milestone 18.4 Section 2 & 3 — The City Map & Franchise Expansion Modal
        if (uiState.showCityMapModal) {
            CityMapModalOverlay(
                uiState = uiState,
                onSelectOwnedRestaurant = { index ->
                    onSwitchRestaurant(index)
                },
                onPurchaseEmptyLot = { lotIndex, archetype, customName ->
                    onPurchaseFranchiseLot(lotIndex, archetype, customName)
                },
                onClose = onToggleCityMap
            )
        }

        // 6A-2. Milestone 18.6 Section 4 — Food Trends UI (30-Day Custom Compose Canvas Line Graph)
        if (uiState.showFoodTrendsModal) {
            FoodTrendsScreenModal(
                uiState = uiState,
                onClose = onToggleFoodTrends
            )
        }

        // 6A-3. Milestone 18.6 Section 1 — Daily Special Selection Modal
        if (uiState.showDailySpecialModal) {
            DailySpecialModalDialog(
                uiState = uiState,
                onSelectDailySpecial = onSelectDailySpecial,
                onClose = onToggleDailySpecial
            )
        }

        // 6A-4. Milestone 18.6 Section 1 — Global Inventory Overview Modal
        if (uiState.showGlobalInventoryModal) {
            GlobalInventoryModalDialog(
                uiState = uiState,
                onOpenSupplyOrdering = {
                    onToggleGlobalInventory()
                    onToggleSupplyModal()
                },
                onClose = onToggleGlobalInventory
            )
        }

        // 6B. Milestone 14.86 Section 3 — Relocated "Active Tasks" Sub-Menu Modal
        if (showActiveTasksSubMenu || uiState.showActiveTasksModal) {
            ActiveTasksSubMenuModal(
                uiState = uiState,
                onClose = { showActiveTasksSubMenu = false }
            )
        }

        // 6C. Milestone 15.0 & 17.8 — Menu Configuration & Pricing Dashboard Modal
        if (uiState.showMenuPricingModal) {
            MenuPricingDashboardModal(
                uiState = uiState,
                onAdjustRecipePrice = onAdjustRecipePrice,
                onResetPricesToBase = onResetRecipePrices,
                onUnlockRecipe = onUnlockRecipe,
                onToggleRecipeOnActiveMenu = onToggleRecipeOnActiveMenu,
                onClose = onToggleMenuPricing
            )
        }

        // 6D. Milestone 16.1 & 17.8 — The Recipe Shop UI (98-Recipe Global Master Pool)
        if (uiState.showRecipeShopScreen) {
            RecipeShopScreen(
                uiState = uiState,
                onUnlockRecipe = onUnlockRecipe,
                onToggleRecipeOnActiveMenu = onToggleRecipeOnActiveMenu,
                onClose = onToggleRecipeShop
            )
        }

        // 7. Milestone 14.5 Glowing Boundary Expansion Confirmation Popup ("Expand Property for $X?")
        uiState.pendingExpansionParcel?.let { pendingParcel ->
            ParcelExpansionConfirmationDialog(
                parcel = pendingParcel,
                cashBalance = uiState.cashBalance,
                onConfirm = onConfirmParcelExpansion,
                onDismiss = onDismissParcelExpansion
            )
        }

        // 8. Milestone 12, 14.9 & 15.4 HR Dashboard Overlay Modal (Roster, Online Apps, Scheduling, Time-Off & Terminations)
        if (uiState.showHrDashboardModal) {
            HrDashboardModalDialog(
                uiState = uiState,
                onSetStaffRole = onSetStaffRole,
                onReviewApplicant = onReviewApplicant,
                onRejectApplicant = onRejectApplicant,
                onApproveTimeOffRequest = onApproveTimeOffRequest,
                onDenyTimeOffRequest = onDenyTimeOffRequest,
                onTerminateStaff = onTerminateStaff,
                onOpenScheduleMaker = {
                    onToggleHrDashboard()
                    onOpenScheduleMaker(uiState.shiftCycle.dayOfWeek == DayOfWeekCalendar.FRIDAY)
                },
                onClose = onToggleHrDashboard
            )
        }

        // 8B. Milestone 14.9 Section 4 — Custom Wage Setting & Hiring Negotiation Popup ("Review Application")
        uiState.activeReviewCandidate?.let { reviewCandidate ->
            ReviewApplicationDialog(
                candidate = reviewCandidate,
                onOfferJob = { offeredWage, chosenRole ->
                    onOfferJobToApplicant(reviewCandidate.candidateId, offeredWage, chosenRole)
                },
                onReject = {
                    onRejectApplicant(reviewCandidate.candidateId)
                },
                onDismiss = onDismissApplicantReview
            )
        }

        // 9. Milestone 13, 14 & 14.5 Categorized Supply Chain Ordering Modal (Standard 3-Day + Rush 5.0x)
        if (uiState.showSupplyOrderModal) {
            SupplyOrderingModalDialog(
                uiState = uiState,
                onOrderSupplyCrates = onOrderSupplyCrates,
                onOrderSupplyOffer = onOrderSupplyOffer,
                onClose = onToggleSupplyModal
            )
        }

        // 10. Milestone 8 & 14.7 Toggleable Build Mode Shop & Placed Items Directory Sheet
        if (uiState.buildPlacement.isShopOpen) {
            ModalBottomSheet(
                onDismissRequest = onToggleBuildShop,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                BuildModeShopSheetContent(
                    uiState = uiState,
                    onSelectTab = onSelectBuildMenuTab,
                    onSelectCategory = onSelectShopCategory,
                    onBuyItem = onBuyFurnitureItem,
                    onSelectPlacedEntity = onSelectPlacedEntityFromOutliner,
                    onRotatePlacement = onRotatePendingPlacement,
                    onToggleZoneOverlay = onToggleZoneOverlay,
                    onCycleFloorTexture = onCycleFloorTexture,
                    onClose = onToggleBuildShop
                )
            }
        }

        // 11. Milestone 17.4 Unified Master Codex Modal Sheet (Staff/Species, Weather, Area Events, VIPs)
        if (uiState.showSpeciesCodexSheet) {
            ModalBottomSheet(
                onDismissRequest = { onToggleSpeciesCodex(false) },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                SpeciesCodexSheetContent(
                    discoveredSpecies = uiState.discoveredSpecies,
                    discoveredVips = uiState.discoveredVips,
                    onClose = { onToggleSpeciesCodex(false) }
                )
            }
        }
    }
}

/**
 * Milestone 17.1 Section 1 — Day/Night Cycle Alpha Lerp:
 * - Sunrise: Lerps from 0.6f to 0.0f between 06:00 and 08:00.
 * - Daytime: 0.0f between 08:00 and 18:00.
 * - Sunset: Lerps from 0.0f to 0.6f between 18:00 and 20:00.
 * - Nighttime: 0.6f from 20:00 to 06:00.
 */
fun calculateNightAlpha(timeOfDay: String): Float {
    val parts = timeOfDay.trim().split(":")
    val hours = parts.getOrNull(0)?.toIntOrNull() ?: 6
    val minutes = parts.getOrNull(1)?.toIntOrNull() ?: 0
    val totalMinutes = (hours * 60 + minutes).coerceIn(0, 24 * 60)

    val sunriseStart = 6 * 60   // 06:00
    val sunriseEnd = 8 * 60     // 08:00
    val sunsetStart = 18 * 60   // 18:00
    val sunsetEnd = 20 * 60     // 20:00

    return when {
        totalMinutes in sunriseStart..sunriseEnd -> {
            val progress = (totalMinutes - sunriseStart).toFloat() / (sunriseEnd - sunriseStart).toFloat()
            (0.6f * (1f - progress)).coerceIn(0f, 0.6f)
        }
        totalMinutes in sunriseEnd until sunsetStart -> 0.0f
        totalMinutes in sunsetStart..sunsetEnd -> {
            val progress = (totalMinutes - sunsetStart).toFloat() / (sunsetEnd - sunsetStart).toFloat()
            (0.6f * progress).coerceIn(0f, 0.6f)
        }
        else -> 0.6f
    }
}

/**
 * Milestone 17.1 Section 1 — The Masking Magic:
 * Overlays a full-screen offscreen-composited Canvas above the main game grid, draws a dark navy-blue
 * rectangle with [calculateNightAlpha], and iterates through active grid coordinates to punch out
 * isometric diamonds over every `RESTAURANT` tile using [BlendMode.Clear].
 */
@Composable
fun DayNightLightingMaskOverlay(
    uiState: IsometricViewportUiState,
    zoom: Float,
    panOffset: Offset,
    modifier: Modifier = Modifier
) {
    val nightAlpha = calculateNightAlpha(uiState.formattedInGameTime)
    if (nightAlpha <= 0.001f) return

    val baseTileWidth = 76f
    val baseTileHeight = 38f

    Canvas(
        modifier = modifier.graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    ) {
        // 1. Draw full-screen dark navy-blue night overlay
        drawRect(
            color = Color(0xFF0A1128).copy(alpha = nightAlpha),
            size = size
        )

        val tileW = baseTileWidth * zoom
        val tileH = baseTileHeight * zoom
        val halfW = tileW / 2f
        val halfH = tileH / 2f
        val wallClearHeight = 46f * zoom

        val centerGridX = (uiState.activeBounds.minX + uiState.activeBounds.maxX + 1) / 2f
        val centerGridY = (uiState.activeBounds.minY + uiState.activeBounds.maxY + 1) / 2f
        val originX = (size.width / 2f) + panOffset.x - (centerGridX - centerGridY) * halfW
        val originY = (size.height * 0.44f) + panOffset.y - (centerGridX + centerGridY) * halfH

        fun projectIso(gx: Float, gy: Float): Offset {
            return Offset(
                x = originX + (gx - gy) * halfW,
                y = originY + (gx + gy) * halfH
            )
        }

        fun isInteriorRestaurantCoord(gx: Int, gy: Int): Boolean {
            if (!GridConstants.isInMasterBounds(gx, gy)) return false
            return uiState.cells[GridConstants.toFlatIndex(gx, gy)].terrainType == TileTerrainType.RESTAURANT
        }

        val cutoutPath = Path()

        // 2. Punch a hole in the darkness over every RESTAURANT interior floor tile AND its exterior North/West walls
        for (cell in uiState.cells) {
            if (cell.terrainType == TileTerrainType.RESTAURANT) {
                val gx = cell.x.toFloat()
                val gy = cell.y.toFloat()
                val top = projectIso(gx, gy)
                val right = Offset(top.x + halfW, top.y + halfH)
                val bottom = Offset(top.x, top.y + tileH)
                val left = Offset(top.x - halfW, top.y + halfH)

                // Clear floor diamond
                cutoutPath.reset()
                cutoutPath.moveTo(top.x, top.y)
                cutoutPath.lineTo(right.x, right.y)
                cutoutPath.lineTo(bottom.x, bottom.y)
                cutoutPath.lineTo(left.x, left.y)
                cutoutPath.close()
                drawPath(
                    path = cutoutPath,
                    color = Color.Transparent,
                    style = Fill,
                    blendMode = BlendMode.Clear
                )

                // Clear North cutaway restaurant wall (along top-right edge) so walls & wall decor are never tinted blue
                if (cell.hasNorthWall) {
                    cutoutPath.reset()
                    cutoutPath.moveTo(top.x, top.y - wallClearHeight)
                    cutoutPath.lineTo(right.x, right.y - wallClearHeight)
                    cutoutPath.lineTo(right.x, right.y + (4f * zoom))
                    cutoutPath.lineTo(top.x, top.y + (4f * zoom))
                    cutoutPath.close()
                    drawPath(
                        path = cutoutPath,
                        color = Color.Transparent,
                        style = Fill,
                        blendMode = BlendMode.Clear
                    )
                }

                // Clear West cutaway restaurant wall (along top-left edge) so walls & doorway are never tinted blue
                if (cell.hasWestWall) {
                    cutoutPath.reset()
                    cutoutPath.moveTo(left.x, left.y - wallClearHeight)
                    cutoutPath.lineTo(top.x, top.y - wallClearHeight)
                    cutoutPath.lineTo(top.x, top.y + (4f * zoom))
                    cutoutPath.lineTo(left.x, left.y + (4f * zoom))
                    cutoutPath.close()
                    drawPath(
                        path = cutoutPath,
                        color = Color.Transparent,
                        style = Fill,
                        blendMode = BlendMode.Clear
                    )
                }
            }
        }

        // 3. Clear vertical sprite bounds for interior stations & furniture props on RESTAURANT tiles
        val furnitureClearW = tileW * 0.92f
        val furnitureClearH = tileH * 2.15f
        for (st in uiState.stations.values) {
            if (isInteriorRestaurantCoord(st.anchorX, st.anchorY)) {
                for (dx in 0 until st.gridWidth.coerceAtLeast(1)) {
                    for (dy in 0 until st.gridHeight.coerceAtLeast(1)) {
                        val center = projectIso(st.anchorX + dx + 0.5f, st.anchorY + dy + 0.5f)
                        drawRoundRect(
                            color = Color.Transparent,
                            topLeft = Offset(center.x - furnitureClearW * 0.5f, center.y - furnitureClearH * 0.82f),
                            size = Size(furnitureClearW, furnitureClearH),
                            cornerRadius = CornerRadius(10f * zoom, 10f * zoom),
                            blendMode = BlendMode.Clear
                        )
                    }
                }
            }
        }
        for (prop in uiState.environmentProps) {
            if (isInteriorRestaurantCoord(prop.tileX, prop.tileY)) {
                val center = projectIso(prop.tileX + 0.5f, prop.tileY + 0.5f)
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(center.x - furnitureClearW * 0.5f, center.y - furnitureClearH * 0.82f),
                    size = Size(furnitureClearW, furnitureClearH),
                    cornerRadius = CornerRadius(10f * zoom, 10f * zoom),
                    blendMode = BlendMode.Clear
                )
            }
        }

        // 4. Clear vertical sprite bounds for all worker (StaffEntity) and patron sprites inside the RESTAURANT
        val spriteClearW = tileW * 0.86f
        val spriteClearH = tileH * 2.45f
        for (staff in uiState.foundingStaff) {
            if (!staff.isSpawnedOnGrid) continue
            if (isInteriorRestaurantCoord(staff.gridX, staff.gridY)) {
                val center = projectIso(staff.renderX + 0.5f, staff.renderY + 0.5f)
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(center.x - spriteClearW * 0.5f, center.y - spriteClearH * 0.86f),
                    size = Size(spriteClearW, spriteClearH),
                    cornerRadius = CornerRadius(14f * zoom, 14f * zoom),
                    blendMode = BlendMode.Clear
                )
            }
        }
        for (patron in uiState.patrons) {
            if (isInteriorRestaurantCoord(patron.gridX, patron.gridY)) {
                val center = projectIso(patron.renderX + 0.5f, patron.renderY + 0.5f)
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(center.x - spriteClearW * 0.5f, center.y - spriteClearH * 0.86f),
                    size = Size(spriteClearW, spriteClearH),
                    cornerRadius = CornerRadius(14f * zoom, 14f * zoom),
                    blendMode = BlendMode.Clear
                )
            }
        }
    }
}

/**
 * Milestone 17.1 Section 2 — Lightweight Weather Particle Types & Data Class:
 */
enum class ParticleType {
    RAIN,
    SNOW,
    POLLEN
}

data class WeatherParticle(
    var x: Float,
    var y: Float,
    var speed: Float,
    var angle: Float,
    val type: ParticleType
)

/**
 * Milestone 17.1 Sections 2 & 3 — WeatherOverlay Composable Canvas:
 * Maps the 32 WeatherEvents from Milestone 17.0 to Rain streaks, Snow circles, Pollen particles,
 * Fog/Heatwave global tints, and 50ms Thunderstorm lightning flashes.
 */
@Composable
fun WeatherOverlay(
    activeWeatherEvent: WeatherEvent?,
    modifier: Modifier = Modifier
) {
    if (activeWeatherEvent == null) return

    val isRainEvent = activeWeatherEvent in setOf(
        WeatherEvent.LIGHT_RAIN,
        WeatherEvent.SUMMER_STORM,
        WeatherEvent.HEAVY_RAIN,
        WeatherEvent.FREEZING_RAIN,
        WeatherEvent.SLEET_STORM,
        WeatherEvent.TROPICAL_DEPRESSION,
        WeatherEvent.THUNDERSTORM
    )
    val isSnowEvent = activeWeatherEvent in setOf(
        WeatherEvent.LIGHT_SNOW,
        WeatherEvent.WINTER_WONDERLAND,
        WeatherEvent.BLIZZARD,
        WeatherEvent.WHITEOUT_CONDITIONS
    )
    val isFogEvent = activeWeatherEvent in setOf(
        WeatherEvent.MORNING_FOG,
        WeatherEvent.DENSE_AUTUMN_FOG,
        WeatherEvent.HUMID_AND_MUGGY,
        WeatherEvent.OVERCAST_GLOOMY
    )
    val isPollenEvent = activeWeatherEvent == WeatherEvent.POLLEN_BLOOM
    val isHeatwaveEvent = activeWeatherEvent == WeatherEvent.HEATWAVE
    val isThunderstorm = activeWeatherEvent == WeatherEvent.THUNDERSTORM

    if (!isRainEvent && !isSnowEvent && !isFogEvent && !isPollenEvent && !isHeatwaveEvent) {
        // Clear/Standard Days: No visual overlay
        return
    }

    val particleCount = when (activeWeatherEvent) {
        WeatherEvent.BLIZZARD -> 240
        WeatherEvent.WHITEOUT_CONDITIONS -> 320
        WeatherEvent.LIGHT_SNOW, WeatherEvent.WINTER_WONDERLAND -> 80
        WeatherEvent.HEAVY_RAIN, WeatherEvent.TROPICAL_DEPRESSION, WeatherEvent.THUNDERSTORM -> 140
        WeatherEvent.FREEZING_RAIN, WeatherEvent.SLEET_STORM, WeatherEvent.SUMMER_STORM -> 120
        WeatherEvent.LIGHT_RAIN -> 85
        WeatherEvent.POLLEN_BLOOM -> 70
        else -> 0
    }

    val particles = remember(activeWeatherEvent) {
        if (particleCount == 0) {
            emptyList()
        } else {
            val pType = when {
                isRainEvent -> ParticleType.RAIN
                isSnowEvent -> ParticleType.SNOW
                else -> ParticleType.POLLEN
            }
            List(particleCount) {
                val baseSpeed = when (activeWeatherEvent) {
                    WeatherEvent.FREEZING_RAIN -> Random.nextFloat() * 12f + 22f
                    WeatherEvent.SLEET_STORM, WeatherEvent.TROPICAL_DEPRESSION -> Random.nextFloat() * 10f + 18f
                    WeatherEvent.LIGHT_RAIN, WeatherEvent.SUMMER_STORM,
                    WeatherEvent.HEAVY_RAIN, WeatherEvent.THUNDERSTORM -> Random.nextFloat() * 8f + 14f
                    WeatherEvent.BLIZZARD, WeatherEvent.WHITEOUT_CONDITIONS -> Random.nextFloat() * 5f + 7f
                    WeatherEvent.LIGHT_SNOW, WeatherEvent.WINTER_WONDERLAND -> Random.nextFloat() * 2.2f + 2.0f
                    WeatherEvent.POLLEN_BLOOM -> Random.nextFloat() * 1.4f + 1.0f
                    else -> 8f
                }
                val baseAngle = when (activeWeatherEvent) {
                    WeatherEvent.BLIZZARD, WeatherEvent.WHITEOUT_CONDITIONS -> 0.68f // Fast horizontal wind angle
                    WeatherEvent.FREEZING_RAIN, WeatherEvent.SLEET_STORM, WeatherEvent.TROPICAL_DEPRESSION -> 0.32f
                    WeatherEvent.LIGHT_RAIN, WeatherEvent.SUMMER_STORM,
                    WeatherEvent.HEAVY_RAIN, WeatherEvent.THUNDERSTORM -> 0.22f
                    WeatherEvent.POLLEN_BLOOM -> (Random.nextFloat() - 0.5f) * 0.45f
                    else -> (Random.nextFloat() - 0.5f) * 0.25f
                }
                WeatherParticle(
                    x = Random.nextFloat() * 1400f,
                    y = Random.nextFloat() * 2400f,
                    speed = baseSpeed,
                    angle = baseAngle,
                    type = pType
                )
            }
        }
    }

    var frameTick by remember { mutableIntStateOf(0) }
    var isLightningFlashActive by remember(activeWeatherEvent) { mutableStateOf(false) }

    LaunchedEffect(activeWeatherEvent) {
        var lightningFlashTimerMs = 0L
        while (true) {
            for (p in particles) {
                p.y += p.speed * cos(p.angle)
                p.x += p.speed * sin(p.angle)
                if (p.y > 2400f) {
                    p.y = -20f
                    p.x = Random.nextFloat() * 1400f
                }
                if (p.x > 1450f) p.x = -20f
                if (p.x < -30f) p.x = 1420f
            }

            if (isThunderstorm) {
                if (lightningFlashTimerMs > 0L) {
                    lightningFlashTimerMs -= 16L
                    if (lightningFlashTimerMs <= 0L) {
                        isLightningFlashActive = false
                    }
                } else if (Random.nextFloat() < 0.008f) {
                    isLightningFlashActive = true
                    lightningFlashTimerMs = 50L
                }
            } else {
                isLightningFlashActive = false
            }

            frameTick++
            delay(16L)
        }
    }

    Canvas(modifier = modifier) {
        // Read frameTick so Compose invalidates and redraws the particle canvas each frame
        val tickRead = frameTick
        if (tickRead < 0) return@Canvas

        val canvasW = size.width.coerceAtLeast(1f)
        val canvasH = size.height.coerceAtLeast(1f)

        // 1. Global Tints (Fog, Whiteout Conditions, Heatwave)
        when {
            activeWeatherEvent == WeatherEvent.WHITEOUT_CONDITIONS -> {
                drawRect(
                    color = Color(0xFFEFF4FA).copy(alpha = 0.45f),
                    size = size
                )
            }
            isFogEvent -> {
                drawRect(
                    color = Color(0xFFD8E0E8).copy(alpha = 0.28f),
                    size = size
                )
            }
            isHeatwaveEvent -> {
                drawRect(
                    color = Color(0xFFFF8C24).copy(alpha = 0.15f),
                    size = size
                )
            }
        }

        // 2. Particle Rendering Pass (Rain streaks, Snow circles, Pollen circles)
        for (p in particles) {
            val drawX = (p.x % canvasW + canvasW) % canvasW
            val drawY = (p.y % canvasH + canvasH) % canvasH

            when (p.type) {
                ParticleType.RAIN -> {
                    val streakLen = if (activeWeatherEvent == WeatherEvent.FREEZING_RAIN) 26f else 18f
                    val dx = sin(p.angle) * streakLen
                    val dy = cos(p.angle) * streakLen
                    drawLine(
                        color = Color(0xFFD6E4F0).copy(alpha = 0.62f),
                        start = Offset(drawX, drawY),
                        end = Offset(drawX + dx, drawY + dy),
                        strokeWidth = 2.0f
                    )
                }
                ParticleType.SNOW -> {
                    val radius = if (activeWeatherEvent == WeatherEvent.BLIZZARD ||
                        activeWeatherEvent == WeatherEvent.WHITEOUT_CONDITIONS
                    ) {
                        3.6f
                    } else {
                        4.2f
                    }
                    drawCircle(
                        color = Color.White.copy(alpha = 0.80f),
                        radius = radius,
                        center = Offset(drawX, drawY)
                    )
                }
                ParticleType.POLLEN -> {
                    drawCircle(
                        color = Color(0xFFD4E157).copy(alpha = 0.72f),
                        radius = 3.8f,
                        center = Offset(drawX, drawY)
                    )
                }
            }
        }

        // 3. Thunderstorm 50ms Full-Screen Lightning Flash
        if (isLightningFlashActive) {
            drawRect(
                color = Color.White.copy(alpha = 0.78f),
                size = size
            )
        }
    }
}

/**
 * Core 2:1 Isometric Projection Canvas:
 * - Renders the floor tiles and back walls
 * - Collects all vertical entities (2x1 station slices + 2D Monster Girl billboard sprites),
 *   sorts them via Painter's Algorithm (`DepthDrawable`), and draws each sprite with its
 *   bottom-center foot anchor aligned to the center of its isometric diamond tile.
 */
@Composable
fun IsometricGridCanvas(
    uiState: IsometricViewportUiState,
    spriteRegistry: SpriteAssetRegistry,
    zoom: Float,
    panOffset: Offset,
    onTransformGesture: (panChange: Offset, zoomChange: Float) -> Unit,
    onResetCamera: () -> Unit,
    onTileTapped: (Int, Int) -> Unit,
    onPaintTileOnDrag: (Int, Int) -> Unit = { _, _ -> },
    onDragPlacementStartOrMove: (Int, Int) -> Unit = { _, _ -> },
    onDragPlacementRelease: (Int, Int) -> Unit = { _, _ -> },
    onSelectStaff: (String) -> Unit = {},
    onSelectWalkInApplicant: (String) -> Unit = {},
    onDeselectStaff: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val baseTileWidth = 76f
    val baseTileHeight = 38f // Strict 2:1 isometric projection ratio

    val currentZoom by rememberUpdatedState(zoom)
    val currentPanOffset by rememberUpdatedState(panOffset)
    val currentUiState by rememberUpdatedState(uiState)
    val currentOnPaintTileOnDrag by rememberUpdatedState(onPaintTileOnDrag)
    val currentOnDragPlacementStartOrMove by rememberUpdatedState(onDragPlacementStartOrMove)
    val currentOnDragPlacementRelease by rememberUpdatedState(onDragPlacementRelease)
    val currentOnTransformGesture by rememberUpdatedState(onTransformGesture)
    val currentOnSelectWalkInApplicant by rememberUpdatedState(onSelectWalkInApplicant)

    // Milestone 14.5 True Drag-and-Drop Screen Pointer Tracking:
    // While the player drags a selected item across the screen, `activeDragScreenOffset` tracks the
    // exact finger position for smooth floating ghost rendering, then snaps to the grid tile on release.
    var activeDragScreenOffset by remember { mutableStateOf<Offset?>(null) }
    var lastDragGridCoord by remember { mutableStateOf<GridCoord?>(null) }

    // Milestone 11.6 Hitbox Click Detection:
    // Stores drawn entity bounding boxes in Painter's Z-order (lowest to highest).
    // Reversed during tap/drag testing so the highest Z-index (frontmost) entity is selected first.
    val latestHitboxes = remember { ArrayList<DrawnEntityHitbox>(64) }

    val labelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.MONOSPACE
        }
    }

    val badgePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    // Milestone 14.75 Section 1 — Input Modes & Gesture Conflict Resolution:
    // Exclusively activates ONE gesture handler at a time based on `activeInputMode`:
    // - State 1 (`CAMERA_PAN`): Exclusively handles camera translation & zooming. Dragging & painting disabled.
    // - State 2 (`DRAG_PLACE`): Camera locked in place. `detectDragGestures` strictly raycasts to the grid to drag & drop `selectedEntity`.
    // - State 3 (`SWIPE_PAINT`): Camera locked in place. `detectDragGestures` strictly raycasts to the grid for swipe-to-paint zoning.
    val activeInputMode = when {
        uiState.buildPlacement.isPlacingItem -> InputMode.DRAG_PLACE
        uiState.buildPlacement.isBuildModeActive -> uiState.buildPlacement.inputMode
        else -> InputMode.CAMERA_PAN
    }

    Canvas(
        modifier = modifier
            .pointerInput(activeInputMode) {
                fun screenToIsoGrid(pointerPos: Offset, activeState: IsometricViewportUiState): GridCoord {
                    val tileW = baseTileWidth * currentZoom
                    val tileH = baseTileHeight * currentZoom
                    val halfW = tileW / 2f
                    val halfH = tileH / 2f

                    val centerGridX = (activeState.activeBounds.minX + activeState.activeBounds.maxX + 1) / 2f
                    val centerGridY = (activeState.activeBounds.minY + activeState.activeBounds.maxY + 1) / 2f
                    val originX = (size.width / 2f) + currentPanOffset.x - (centerGridX - centerGridY) * halfW
                    val originY = (size.height * 0.44f) + currentPanOffset.y - (centerGridX + centerGridY) * halfH

                    val relX = (pointerPos.x - originX) / halfW
                    val relY = (pointerPos.y - originY) / halfH
                    val dragGridX = floor((relX + relY) / 2f).toInt()
                    val dragGridY = floor((relY - relX) / 2f).toInt()
                    return GridCoord(dragGridX, dragGridY)
                }

                when (activeInputMode) {
                    InputMode.CAMERA_PAN -> {
                        // State 1: CAMERA_PAN — Exclusively handles camera translation and zooming.
                        // Object dragging and swipe-painting are completely disabled.
                        activeDragScreenOffset = null
                        lastDragGridCoord = null
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            currentOnTransformGesture(pan, gestureZoom)
                        }
                    }

                    InputMode.DRAG_PLACE -> {
                        // State 2: DRAG_PLACE — Camera is locked in place.
                        // detectDragGestures strictly handles raycasting to the grid so the player can
                        // drag the selectedEntity (or pending placement item) smoothly across tiles and drop it.
                        detectDragGestures(
                            onDragStart = { startPos ->
                                val activeState = currentUiState
                                activeDragScreenOffset = startPos
                                if (!activeState.buildPlacement.isPlacingItem) {
                                    // If a specific entity is not yet picked up, check front-most hitbox first
                                    if (activeState.buildPlacement.selectedEntityId == null) {
                                        val hitEntity = latestHitboxes
                                            .sortedByDescending { it.zDepth }
                                            .firstOrNull { it.isFurnitureOrStructure && it.rect.contains(startPos) }
                                        if (hitEntity != null) {
                                            val hitCoord = GridCoord(hitEntity.tileX, hitEntity.tileY)
                                            lastDragGridCoord = hitCoord
                                            currentOnDragPlacementStartOrMove(hitCoord.x, hitEntity.tileY)
                                            return@detectDragGestures
                                        }
                                    }
                                }
                                val coord = screenToIsoGrid(startPos, activeState)
                                if (GridConstants.isInMasterBounds(coord.x, coord.y)) {
                                    lastDragGridCoord = coord
                                    currentOnDragPlacementStartOrMove(coord.x, coord.y)
                                }
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val activeState = currentUiState
                                val pointerPos = change.position
                                activeDragScreenOffset = pointerPos
                                val coord = screenToIsoGrid(pointerPos, activeState)
                                if (GridConstants.isInMasterBounds(coord.x, coord.y)) {
                                    lastDragGridCoord = coord
                                    currentOnDragPlacementStartOrMove(coord.x, coord.y)
                                }
                            },
                            onDragEnd = {
                                val activeState = currentUiState
                                if (activeState.buildPlacement.isPlacingItem) {
                                    val releaseCoord = lastDragGridCoord ?: activeState.selectedCoord
                                    currentOnDragPlacementRelease(releaseCoord.x, releaseCoord.y)
                                }
                                activeDragScreenOffset = null
                                lastDragGridCoord = null
                            },
                            onDragCancel = {
                                activeDragScreenOffset = null
                                lastDragGridCoord = null
                            }
                        )
                    }

                    InputMode.SWIPE_PAINT -> {
                        // State 3: SWIPE_PAINT — Camera is locked in place.
                        // detectDragGestures strictly handles raycasting to the grid for swipe-to-paint zoning.
                        activeDragScreenOffset = null
                        lastDragGridCoord = null
                        detectDragGestures(
                            onDragStart = { startPos ->
                                val activeState = currentUiState
                                val coord = screenToIsoGrid(startPos, activeState)
                                if (GridConstants.isInMasterBounds(coord.x, coord.y)) {
                                    currentOnPaintTileOnDrag(coord.x, coord.y)
                                }
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val activeState = currentUiState
                                val coord = screenToIsoGrid(change.position, activeState)
                                if (GridConstants.isInMasterBounds(coord.x, coord.y)) {
                                    currentOnPaintTileOnDrag(coord.x, coord.y)
                                }
                            },
                            onDragEnd = {},
                            onDragCancel = {}
                        )
                    }
                }
            }
            .pointerInput(
                zoom,
                panOffset,
                uiState.activeBounds,
                uiState.buildPlacement.isBuildModeActive,
                uiState.buildPlacement.isPlacingItem,
                uiState.buildPlacement.isZonePaintModeActive,
                uiState.buildPlacement.inputMode
            ) {
                detectTapGestures(
                    onDoubleTap = { onResetCamera() },
                    onTap = { tapOffset ->
                        // 1. Milestone 12 & 14.9 Hitbox Z-Sorting Fix (Build Mode, Walk-In Applicants & Selection Mode):
                        // Sort all active entity hitboxes by their isometric Z-depth (y + x descending)
                        // so the touch event intercepts the front-most bounding box first.
                        if (!uiState.buildPlacement.isPlacingItem && !uiState.buildPlacement.isZonePaintModeActive) {
                            val sortedFrontToBack = latestHitboxes.sortedByDescending { it.zDepth }
                            val hitEntity = sortedFrontToBack.firstOrNull { hitbox ->
                                if (uiState.buildPlacement.isBuildModeActive) {
                                    hitbox.isFurnitureOrStructure && hitbox.rect.contains(tapOffset)
                                } else {
                                    hitbox.rect.contains(tapOffset)
                                }
                            }
                            if (hitEntity != null) {
                                if (!uiState.buildPlacement.isBuildModeActive && hitEntity.applicantId != null) {
                                    currentOnSelectWalkInApplicant(hitEntity.applicantId)
                                } else if (!uiState.buildPlacement.isBuildModeActive && hitEntity.staffId != null) {
                                    onSelectStaff(hitEntity.staffId)
                                } else {
                                    onTileTapped(hitEntity.tileX, hitEntity.tileY)
                                }
                                return@detectTapGestures
                            }
                        }

                        // 2. Fallback: Inverse 2:1 Isometric Projection from screen tap to flat (gridX, gridY)
                        val tileW = baseTileWidth * zoom
                        val tileH = baseTileHeight * zoom
                        val halfW = tileW / 2f
                        val halfH = tileH / 2f

                        val centerGridX = (uiState.activeBounds.minX + uiState.activeBounds.maxX + 1) / 2f
                        val centerGridY = (uiState.activeBounds.minY + uiState.activeBounds.maxY + 1) / 2f
                        val originX = (size.width / 2f) + panOffset.x - (centerGridX - centerGridY) * halfW
                        val originY = (size.height * 0.44f) + panOffset.y - (centerGridX + centerGridY) * halfH

                        val relX = (tapOffset.x - originX) / halfW
                        val relY = (tapOffset.y - originY) / halfH
                        val tappedX = floor((relX + relY) / 2f).toInt()
                        val tappedY = floor((relY - relX) / 2f).toInt()

                        if (GridConstants.isInMasterBounds(tappedX, tappedY)) {
                            onTileTapped(tappedX, tappedY)
                        } else {
                            onDeselectStaff()
                        }
                    }
                )
            }
    ) {
        val tileW = baseTileWidth * zoom
        val tileH = baseTileHeight * zoom
        val halfW = tileW / 2f
        val halfH = tileH / 2f
        val slabThickness = 8f * zoom
        val wallHeight = 32f * zoom

        val centerGridX = (uiState.activeBounds.minX + uiState.activeBounds.maxX + 1) / 2f
        val centerGridY = (uiState.activeBounds.minY + uiState.activeBounds.maxY + 1) / 2f
        val originX = (size.width / 2f) + panOffset.x - (centerGridX - centerGridY) * halfW
        val originY = (size.height * 0.44f) + panOffset.y - (centerGridX + centerGridY) * halfH

        fun projectIso(gx: Float, gy: Float): Offset {
            return Offset(
                x = originX + (gx - gy) * halfW,
                y = originY + (gx + gy) * halfH
            )
        }

        val cullMarginX = tileW * 2.5f
        val cullMarginY = tileH * 3.5f
        fun isScreenPointInFrustum(pt: Offset): Boolean {
            return pt.x in -cullMarginX..(size.width + cullMarginX) &&
                pt.y in -cullMarginY..(size.height + cullMarginY)
        }

        // 1. Base Pass: Render ALL 40x40 Environment Tiles (GRASS, 4-Lane ROAD, SIDEWALK, and RESTAURANT Floor Tiles)
        //    so there is zero empty black space, plus Back-Facing Isometric Cutaway Walls on unlocked restaurant tiles
        for (depth in 0..(GridConstants.MAX_GRID_W + GridConstants.MAX_GRID_H - 2)) {
            val minX = maxOf(0, depth - (GridConstants.MAX_GRID_H - 1))
            val maxX = minOf(GridConstants.MAX_GRID_W - 1, depth)

            for (gx in minX..maxX) {
                val gy = depth - gx
                val cell = uiState.cells[GridConstants.toFlatIndex(gx, gy)]
                val isSelected = uiState.selectedCoord.x == gx && uiState.selectedCoord.y == gy

                val topVertex = projectIso(gx.toFloat(), gy.toFloat())
                if (!isScreenPointInFrustum(topVertex)) continue

                val rightVertex = projectIso(gx + 1f, gy.toFloat())
                val bottomVertex = projectIso(gx + 1f, gy + 1f)
                val leftVertex = projectIso(gx.toFloat(), gy + 1f)

                drawIsometricFloorTile(
                    cell = cell,
                    top = topVertex,
                    right = rightVertex,
                    bottom = bottomVertex,
                    left = leftVertex,
                    slabThickness = slabThickness,
                    spriteRegistry = spriteRegistry,
                    showZoneOverlay = uiState.showZoneOverlay
                )

                if (cell.isUnlocked) {
                    // Exterior & Interior Walls are depth-sorted in Step 4 (WallStructureDrawable)
                    // so they properly occlude PatronEntity and AmbientPedestrian sprites standing behind them.

                    if (uiState.showGridCoordinates && zoom >= 0.70f) {
                        labelPaint.textSize = (9f * zoom).coerceIn(8f, 16f)
                        labelPaint.color = android.graphics.Color.argb(175, 235, 228, 245)
                        drawContext.canvas.nativeCanvas.drawText(
                            "${gx},${gy}",
                            topVertex.x,
                            topVertex.y + halfH + (3f * zoom),
                            labelPaint
                        )
                    }

                    // Milestone 8, 9 & 14 Build Mode Placement Highlight Overlay (supports 1x1/2x1 footprints & Tabletop Tools on Counters)
                    if (uiState.buildPlacement.isPlacingItem) {
                        val pendingCat = uiState.buildPlacement.pendingCategory
                        val pendingW = uiState.buildPlacement.pendingGridWidth.coerceAtLeast(1)
                        val pendingH = uiState.buildPlacement.pendingGridHeight.coerceAtLeast(1)
                        val isPartOfSelectedFootprint = gx in uiState.selectedCoord.x until (uiState.selectedCoord.x + pendingW) &&
                            gy in uiState.selectedCoord.y until (uiState.selectedCoord.y + pendingH)

                        val isValidPlacementTile = when (pendingCat) {
                            FurnitureCategory.WALL_DECOR -> {
                                (cell.hasNorthWall || cell.hasWestWall) &&
                                    uiState.environmentProps.none {
                                        it.tileX == gx && it.tileY == gy && it.category == EnvironmentAssetCategory.WallDecor
                                    }
                            }
                            FurnitureCategory.TABLETOP_DECOR -> {
                                val hasPrepCounter = uiState.environmentProps.any { prop ->
                                    prop.isCounterProp &&
                                        gx in prop.tileX until (prop.tileX + prop.gridWidth.coerceAtLeast(1)) &&
                                        gy in prop.tileY until (prop.tileY + prop.gridHeight.coerceAtLeast(1))
                                } || (cell.stationId?.let { uiState.stations[it]?.category == StationCategory.PREP_COUNTER } == true)
                                val hasExistingTabletopTool = uiState.environmentProps.any { prop ->
                                    prop.tileX == gx && prop.tileY == gy && prop.category == EnvironmentAssetCategory.TabletopDecor
                                }
                                hasPrepCounter && !hasExistingTabletopTool
                            }
                            else -> {
                                !(gx == uiState.entranceDoorCoord.x && gy == uiState.entranceDoorCoord.y) &&
                                    cell.stationId == null &&
                                    uiState.environmentProps.none { prop ->
                                        prop.category != EnvironmentAssetCategory.WallDecor &&
                                            gx in prop.tileX until (prop.tileX + prop.gridWidth.coerceAtLeast(1)) &&
                                            gy in prop.tileY until (prop.tileY + prop.gridHeight.coerceAtLeast(1))
                                    }
                            }
                        }
                        if (isValidPlacementTile || isPartOfSelectedFootprint) {
                            val highlightPath = Path().apply {
                                moveTo(topVertex.x, topVertex.y)
                                lineTo(rightVertex.x, rightVertex.y)
                                lineTo(bottomVertex.x, bottomVertex.y)
                                lineTo(leftVertex.x, leftVertex.y)
                                close()
                            }
                            val tint = when {
                                isPartOfSelectedFootprint && !isValidPlacementTile -> Color(0xFFFF5252)
                                isPartOfSelectedFootprint -> Color(0xFFF4C44E)
                                pendingCat == FurnitureCategory.WALL_DECOR -> Color(0xFF56CCF2)
                                else -> Color(0xFF4CE0B3)
                            }
                            val fillAlpha = if (isPartOfSelectedFootprint) 0.34f else 0.20f
                            drawPath(path = highlightPath, color = tint.copy(alpha = fillAlpha), style = Fill)
                            drawPath(
                                path = highlightPath,
                                color = tint.copy(alpha = 0.85f),
                                style = Stroke(width = (if (isPartOfSelectedFootprint) 2.4f else 1.4f) * zoom)
                            )
                        }
                    }
                }

                // Milestone 14.7 & 15.3 Selected Entity Footprint Highlight on Grid:
                val selectedEntityId = uiState.buildPlacement.selectedEntityId
                val fallbackStationIdAtSelectedCoord = uiState.cells.getOrNull(uiState.selectedCoord.flatIndex)?.stationId
                val activeStationIdForFootprint = selectedEntityId?.takeIf { uiState.stations.containsKey(it) }
                    ?: fallbackStationIdAtSelectedCoord
                val isPartOfSelectedEntityFootprint = when {
                    activeStationIdForFootprint != null -> {
                        val selSt = uiState.stations[activeStationIdForFootprint]
                        selSt != null &&
                            gx in selSt.anchorX until (selSt.anchorX + selSt.gridWidth.coerceAtLeast(1)) &&
                            gy in selSt.anchorY until (selSt.anchorY + selSt.gridHeight.coerceAtLeast(1))
                    }
                    selectedEntityId != null -> {
                        val selProp = uiState.environmentProps.firstOrNull { it.id == selectedEntityId }
                        selProp != null &&
                            gx in selProp.tileX until (selProp.tileX + selProp.gridWidth.coerceAtLeast(1)) &&
                            gy in selProp.tileY until (selProp.tileY + selProp.gridHeight.coerceAtLeast(1))
                    }
                    else -> false
                }

                if (isSelected || isPartOfSelectedEntityFootprint) {
                    if (isPartOfSelectedEntityFootprint) {
                        val entityHighlightPath = Path().apply {
                            moveTo(topVertex.x, topVertex.y)
                            lineTo(rightVertex.x, rightVertex.y)
                            lineTo(bottomVertex.x, bottomVertex.y)
                            lineTo(leftVertex.x, leftVertex.y)
                            close()
                        }
                        drawPath(
                            path = entityHighlightPath,
                            color = Color(0xFF4CE0B3).copy(alpha = 0.32f),
                            style = Fill
                        )
                    }
                    drawSelectionDiamond(
                        top = topVertex,
                        right = rightVertex,
                        bottom = bottomVertex,
                        left = leftVertex,
                        isUnlocked = cell.isUnlocked
                    )
                }
            }
        }

        // 2. Master 40x40 Lot Blueprint Perimeter & Purchasable Adjacent 5x5 Parcels (rendered over GRASS tiles)
        if (uiState.showParcelExpansionOverlay) {
            drawMaster30x30LotOutline(::projectIso)
            for (parcel in uiState.parcels) {
                if (!parcel.isUnlocked && parcel.isAdjacentToUnlocked) {
                    val centerPt = projectIso(
                        parcel.startTileX + 2.5f,
                        parcel.startTileY + 2.5f
                    )
                    if (isScreenPointInFrustum(centerPt)) {
                        drawPurchasableParcelBlueprint(
                            parcel = parcel,
                            selectedCoord = uiState.selectedCoord,
                            projectIso = ::projectIso,
                            zoom = zoom,
                            badgePaint = badgePaint
                        )
                    }
                }
            }
        }

        // 3. A* Waypoint Trail Pass (drawn on the floor beneath standing sprites & stations)
        for (staff in uiState.foundingStaff) {
            if (staff.pathWaypoints.isNotEmpty()) {
                val trailColor = Color(staff.species.origin.badgeColorHex)
                var prevCenter = projectIso(staff.renderX + 0.5f, staff.renderY + 0.5f)
                for (wp in staff.pathWaypoints) {
                    val wpCenter = projectIso(wp.x + 0.5f, wp.y + 0.5f)
                    drawLine(
                        color = trailColor.copy(alpha = 0.85f),
                        start = prevCenter,
                        end = wpCenter,
                        strokeWidth = 3.0f * zoom,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f * zoom, 6f * zoom), 0f)
                    )
                    drawCircle(
                        color = trailColor,
                        radius = 4.0f * zoom,
                        center = wpCenter
                    )
                    prevCenter = wpCenter
                }
            }
        }

        // Customer Patron A* Waypoint Trail Pass
        for (patron in uiState.patrons) {
            if (patron.pathWaypoints.isNotEmpty()) {
                val patronTrailColor = Color(0xFF56CCF2)
                var prevCenter = projectIso(patron.renderX + 0.5f, patron.renderY + 0.5f)
                for (wp in patron.pathWaypoints) {
                    val wpCenter = projectIso(wp.x + 0.5f, wp.y + 0.5f)
                    drawLine(
                        color = patronTrailColor.copy(alpha = 0.70f),
                        start = prevCenter,
                        end = wpCenter,
                        strokeWidth = 2.4f * zoom,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f * zoom, 5f * zoom), 0f)
                    )
                    prevCenter = wpCenter
                }
            }
        }

        // 4. Strict Painter's Algorithm Z-Sorting Pass (Stations + Tables + Environment Props + Supply Crates + Monster Girls + Patrons)
        val drawables = ArrayList<DepthDrawable>(
            uiState.stations.size * 2 +
                uiState.environmentProps.size +
                uiState.activeCrates.size +
                uiState.foundingStaff.size +
                uiState.patrons.size
        )

        // Add each Station (`Appliance`) and `DINING_TABLE` (`1x1` or `2x1` stretched across both tiles)
        for (cell in uiState.cells) {
            if (!cell.isUnlocked) continue
            val stId = cell.stationId ?: continue
            val st = uiState.stations[stId] ?: continue

            val isMultiTileTable = st.category == StationCategory.DINING_TABLE &&
                (st.gridWidth > 1 || st.gridHeight > 1)
            if (isMultiTileTable) {
                // Render a 2x1 table once from its anchor tile, stretched across both isometric tiles
                if (cell.x != st.anchorX || cell.y != st.anchorY) continue
                val centerWorldX = st.anchorX + st.gridWidth * 0.5f
                val centerWorldY = st.anchorY + st.gridHeight * 0.5f
                drawables.add(
                    StationSliceDrawable(
                        cell = cell,
                        station = st,
                        sliceIndex = 0,
                        hasServedPlate = st.hasServedFoodOnTable,
                        sortDepth = centerWorldX + centerWorldY,
                        worldY = centerWorldY
                    )
                )
            } else {
                val sliceIdx = (cell.x - st.anchorX) + (cell.y - st.anchorY) * 2
                val anchorX = cell.x + 0.5f
                val anchorY = cell.y + 0.5f
                drawables.add(
                    StationSliceDrawable(
                        cell = cell,
                        station = st,
                        sliceIndex = sliceIdx.coerceAtLeast(0),
                        hasServedPlate = st.hasServedFoodOnTable,
                        sortDepth = anchorX + anchorY,
                        worldY = anchorY
                    )
                )
            }
        }

        // Milestone 15.7 Section 1 — Wall Z-Sorting Fix:
        // Add exterior/perimeter North & West WallStructures into the Painter's Algorithm Z-sort pass
        // with sortDepth = (cell.x + cell.y) + 0.15f so they render AFTER (occluding) PatronEntity and
        // AmbientPedestrian sprites standing behind them on the exterior sidewalk/grass (sortDepth <= cell.x + cell.y + 0.05f),
        // while rendering BEFORE interior furniture/characters on tile (cell.x, cell.y) (sortDepth >= cell.x + cell.y + 0.65f).
        for (cell in uiState.cells) {
            if (!cell.isUnlocked) continue
            if (cell.hasNorthWall || cell.hasWestWall) {
                drawables.add(
                    WallStructureDrawable(
                        cell = cell,
                        sortDepth = (cell.x + cell.y) + 0.15f,
                        worldY = cell.y.toFloat()
                    )
                )
            }
        }

        // Add each Environment Prop / FurnitureEntity (`Seating`, `TabletopDecor`, `WallDecor`, `FloorDecor`, `Recreation`, `Appliance`)
        for (prop in uiState.environmentProps) {
            val anchorX = prop.tileX + 0.5f
            val anchorY = prop.tileY + 0.5f
            val resolvedCat = AssetRegistry.getEntryForProp(prop).category
            val isTabletopDecor = prop.category == EnvironmentAssetCategory.TabletopDecor ||
                resolvedCat == EnvironmentAssetCategory.TabletopDecor
            // Ensure Z-index depth sorting strictly renders TABLETOP_DECOR after the counter it sits on,
            // and WallStructures/WallDecor flush with the back wall plane so they occlude exterior entities behind them.
            val depthBias = when {
                isTabletopDecor -> 0.12f
                prop.isWallStructure -> -0.78f
                prop.category == EnvironmentAssetCategory.FloorDecor -> -0.35f
                prop.category == EnvironmentAssetCategory.WallDecor -> -0.68f
                prop.category == EnvironmentAssetCategory.Seating -> -0.05f
                else -> 0f
            }
            drawables.add(
                EnvironmentPropDrawable(
                    prop = prop,
                    sortDepth = (anchorX + anchorY) + depthBias,
                    worldY = anchorY,
                    layerOrder = if (isTabletopDecor) 1 else prop.category.zLayerOrderBias
                )
            )
        }

        // Add each Milestone 13 Physical Supply Crate (`CrateEntity`) on the LOADING_DOCK
        for (crate in uiState.activeCrates) {
            val anchorX = crate.tileX + 0.5f
            val anchorY = crate.tileY + 0.5f
            drawables.add(
                SupplyCrateDrawable(
                    crate = crate,
                    sortDepth = anchorX + anchorY,
                    worldY = anchorY
                )
            )
        }

        // Add each moving 2D Monster Girl Billboard Sprite (`StaffEntity`) anchored at (renderX + 0.5f, renderY + 0.5f)
        // Milestone 15.5 Section 1: Only draw staff members who are currently clocked-in / spawned on the active grid!
        for (staff in uiState.foundingStaff) {
            if (!staff.isSpawnedOnGrid) continue
            val anchorX = staff.renderX + 0.5f
            val anchorY = staff.renderY + 0.5f
            drawables.add(
                MonsterGirlBillboardDrawable(
                    staff = staff,
                    isSelectedStaff = staff.id == uiState.selectedStaffId,
                    sortDepth = anchorX + anchorY,
                    worldY = anchorY
                )
            )
        }

        // Add each Human Customer Patron Sprite anchored at (renderX + 0.5f, renderY + 0.5f)
        for (patron in uiState.patrons) {
            val anchorX = patron.renderX + 0.5f
            val anchorY = patron.renderY + 0.5f
            drawables.add(
                CustomerPatronDrawable(
                    patron = patron,
                    sortDepth = anchorX + anchorY,
                    worldY = anchorY
                )
            )
        }

        // Milestone 14 Animated Delivery Van & Delivery Driver on Exterior Street / Loading Dock
        uiState.deliveryVan?.let { van ->
            val vanAnchorX = van.streetTileX + 0.5f
            val vanAnchorY = van.renderY + 0.8f
            drawables.add(
                DeliveryVanDrawable(
                    van = van,
                    sortDepth = vanAnchorX + vanAnchorY,
                    worldY = vanAnchorY
                )
            )
        }
        uiState.deliveryDriver?.let { driver ->
            val drvAnchorX = driver.renderX + 0.5f
            val drvAnchorY = driver.renderY + 0.5f
            drawables.add(
                DeliveryDriverDrawable(
                    driver = driver,
                    sortDepth = drvAnchorX + drvAnchorY,
                    worldY = drvAnchorY
                )
            )
        }

        // Milestone 15.0 Section 2 — Physical Walk-In Applicant Entities Pathfinding from Sidewalk into DINING Zone
        for (walkIn in uiState.hiringPipeline.walkInApplicants) {
            val coord = walkIn.walkInCoord ?: uiState.entranceDoorCoord
            val appAnchorX = walkIn.renderX + 0.5f
            val appAnchorY = walkIn.renderY + 0.5f
            drawables.add(
                WalkInApplicantDrawable(
                    applicant = walkIn,
                    coord = coord,
                    anchorWorldX = appAnchorX,
                    anchorWorldY = appAnchorY,
                    sortDepth = appAnchorX + appAnchorY + 0.05f,
                    worldY = appAnchorY
                )
            )
        }

        // Milestone 15.6 Section 3 — Animated 4-Lane Road Cars (Painter's Algorithm Z-sorted)
        for (car in uiState.activeCars) {
            val carAnchorX = car.currentX + 0.5f
            val carAnchorY = car.currentY + 0.5f
            drawables.add(
                RoadCarDrawable(
                    car = car,
                    sortDepth = carAnchorX + carAnchorY,
                    worldY = carAnchorY
                )
            )
        }

        // Milestone 15.6 Section 4 — Sidewalk Ambient Pedestrians (Painter's Algorithm Z-sorted)
        for (pedestrian in uiState.ambientPedestrians) {
            val pedAnchorX = pedestrian.currentX + 0.5f
            val pedAnchorY = pedestrian.currentY + 0.5f
            drawables.add(
                AmbientPedestrianDrawable(
                    pedestrian = pedestrian,
                    sortDepth = pedAnchorX + pedAnchorY,
                    worldY = pedAnchorY
                )
            )
        }

        // Sort strictly back-to-front via Painter's Algorithm
        drawables.sort()
        latestHitboxes.clear()
        val characterScale = DEFAULT_CHARACTER_SCALE
        val patronScale = PATRON_CHARACTER_SCALE
        val baseCounterHeight = COUNTER_SURFACE_HEIGHT * zoom
        val counterScale = COUNTER_SCALE

        // Render sorted vertical entities and record their visual Rect hitboxes in Painter's Z-order
        for (item in drawables) {
            when (item) {
                is StationSliceDrawable -> {
                    val gx = item.cell.x.toFloat()
                    val gy = item.cell.y.toFloat()
                    val tileCenter = projectIso(gx + 0.5f, gy + 0.5f)
                    if (isScreenPointInFrustum(tileCenter)) {
                        val customKey = if (item.sliceIndex == 0) {
                            item.station.assetKey
                        } else {
                            item.station.secondarySliceAssetKey ?: item.station.assetKey
                        }
                        val isStationInteracting = item.station.activeProcessProgress > 0f ||
                            uiState.foundingStaff.any { staff ->
                                staff.aiState == AgentAiState.PROCESSING_TASK &&
                                    (uiState.blackboard.tasks.any { task ->
                                        task.taskId == staff.activeTaskId &&
                                            (task.stationId == item.station.id || task.targetStationOrPropId == item.station.id)
                                    } ||
                                        (abs(staff.gridX - item.station.anchorX) <= 1 && abs(staff.gridY - item.station.anchorY) <= 1))
                            }
                        val sliceBitmap = spriteRegistry.getStationTileSliceSprite(
                            category = item.station.category,
                            sliceIndex = item.sliceIndex,
                            tier = item.station.tier,
                            customAssetKey = customKey,
                            direction = item.station.direction,
                            rotationStep = item.station.rotationStep,
                            isInteracting = isStationInteracting
                        )
                        val stationScale = resolveAssetSpecificScale(
                            assetKey = customKey,
                            category = item.station.environmentAssetCategory
                        )
                        val hitRect = drawStationSliceSprite(
                            cell = item.cell,
                            station = item.station,
                            sliceIndex = item.sliceIndex,
                            sliceBitmap = sliceBitmap,
                            hasServedPlate = item.hasServedPlate,
                            tileCenter = tileCenter,
                            tileWidthPx = tileW,
                            tileHeightPx = tileH,
                            assetScale = stationScale,
                            zoom = zoom,
                            projectIso = ::projectIso,
                            showDepthLabel = uiState.showGridCoordinates,
                            sortDepth = item.sortDepth,
                            badgePaint = badgePaint
                        )
                        val stationFrontX = (item.station.anchorX + item.station.gridWidth - 1).toFloat()
                        val stationFrontY = (item.station.anchorY + item.station.gridHeight - 1).toFloat()
                        latestHitboxes.add(
                            DrawnEntityHitbox(
                                rect = hitRect,
                                tileX = item.station.anchorX,
                                tileY = item.station.anchorY,
                                zDepth = stationFrontY + stationFrontX,
                                isFurnitureOrStructure = true
                            )
                        )
                    }
                }
                is EnvironmentPropDrawable -> {
                    val gx = item.prop.tileX.toFloat()
                    val gy = item.prop.tileY.toFloat()
                    val tileCenter = projectIso(gx + 0.5f, gy + 0.5f)
                    if (isScreenPointInFrustum(tileCenter)) {
                        val isPropInteracting = uiState.foundingStaff.any { staff ->
                            staff.aiState == AgentAiState.PROCESSING_TASK &&
                                (uiState.blackboard.tasks.any { task ->
                                    task.taskId == staff.activeTaskId &&
                                        (task.targetStationOrPropId == item.prop.id || task.stationId == item.prop.id)
                                } ||
                                    (abs(staff.gridX - item.prop.tileX) <= 1 &&
                                        abs(staff.gridY - item.prop.tileY) <= 1 &&
                                        (staff.activeTaskType == BlackboardTaskType.BREW ||
                                            staff.activeTaskType == BlackboardTaskType.COOK ||
                                            staff.activeTaskType == BlackboardTaskType.PREP)))
                        }
                        val propBitmap = spriteRegistry.getEnvironmentPropSprite(
                            category = item.prop.category,
                            customAssetKey = item.prop.assetKey,
                            direction = item.prop.direction,
                            rotationStep = item.prop.rotationStep,
                            isInteracting = isPropInteracting
                        )
                        val hasCounterOnTile = uiState.environmentProps.any { other ->
                            other.id != item.prop.id &&
                                other.isCounterProp &&
                                item.prop.tileX in other.tileX until (other.tileX + other.gridWidth.coerceAtLeast(1)) &&
                                item.prop.tileY in other.tileY until (other.tileY + other.gridHeight.coerceAtLeast(1))
                        } || (uiState.cells.getOrNull(GridConstants.toFlatIndex(item.prop.tileX, item.prop.tileY))
                            ?.stationId
                            ?.let { uiState.stations[it]?.category == StationCategory.PREP_COUNTER } == true)

                        val propScale = resolveAssetSpecificScale(
                            assetKey = item.prop.assetKey,
                            category = item.prop.category
                        )
                        val hitRect = drawEnvironmentPropSprite(
                            prop = item.prop,
                            propBitmap = propBitmap,
                            hasCounterOnTile = hasCounterOnTile,
                            tileCenter = tileCenter,
                            tileWidthPx = tileW,
                            tileHeightPx = tileH,
                            assetScale = propScale,
                            counterScale = counterScale,
                            zoom = zoom,
                            baseCounterHeight = baseCounterHeight,
                            projectIso = ::projectIso,
                            showDepthLabel = uiState.showGridCoordinates,
                            badgePaint = badgePaint
                        )
                        val propFrontX = (item.prop.tileX + item.prop.gridWidth - 1).toFloat()
                        val propFrontY = (item.prop.tileY + item.prop.gridHeight - 1).toFloat()
                        val isTabletop = item.prop.category == EnvironmentAssetCategory.TabletopDecor ||
                            AssetRegistry.getEntryForProp(item.prop).category == EnvironmentAssetCategory.TabletopDecor
                        val tabletopHitBias = if (isTabletop) 0.12f else 0f
                        latestHitboxes.add(
                            DrawnEntityHitbox(
                                rect = hitRect,
                                tileX = item.prop.tileX,
                                tileY = item.prop.tileY,
                                zDepth = propFrontY + propFrontX + tabletopHitBias,
                                isFurnitureOrStructure = true
                            )
                        )
                    }
                }
                is SupplyCrateDrawable -> {
                    val gx = item.crate.tileX.toFloat()
                    val gy = item.crate.tileY.toFloat()
                    val tileCenter = projectIso(gx + 0.5f, gy + 0.5f)
                    if (isScreenPointInFrustum(tileCenter)) {
                        val hitRect = drawSupplyCrateEntity(
                            crate = item.crate,
                            tileCenter = tileCenter,
                            tileWidthPx = tileW,
                            zoom = zoom,
                            badgePaint = badgePaint
                        )
                        latestHitboxes.add(
                            DrawnEntityHitbox(
                                rect = hitRect,
                                tileX = item.crate.tileX,
                                tileY = item.crate.tileY,
                                zDepth = gy + gx,
                                isFurnitureOrStructure = false
                            )
                        )
                    }
                }
                is MonsterGirlBillboardDrawable -> {
                    val tileCenter = projectIso(
                        item.staff.renderX + 0.5f,
                        item.staff.renderY + 0.5f
                    )
                    if (isScreenPointInFrustum(tileCenter)) {
                        val spriteBitmap = if (item.staff.isOwner) {
                            spriteRegistry.getOwnerSilhouetteSprite()
                        } else {
                            spriteRegistry.getMonsterGirlBillboardSprite(item.staff.species)
                        }
                        val hitRect = drawMonsterGirlBillboardSprite(
                            staff = item.staff,
                            spriteBitmap = spriteBitmap,
                            isSelected = item.isSelectedStaff,
                            tileCenter = tileCenter,
                            tileHeightPx = tileH,
                            characterScale = characterScale,
                            zoom = zoom,
                            showDepthLabel = uiState.showGridCoordinates,
                            sortDepth = item.sortDepth,
                            badgePaint = badgePaint
                        )
                        latestHitboxes.add(
                            DrawnEntityHitbox(
                                rect = hitRect,
                                tileX = item.staff.gridX,
                                tileY = item.staff.gridY,
                                zDepth = item.staff.renderY + item.staff.renderX,
                                staffId = item.staff.id,
                                isFurnitureOrStructure = false
                            )
                        )
                    }
                }
                is CustomerPatronDrawable -> {
                    val tileCenter = projectIso(
                        item.patron.renderX + 0.5f,
                        item.patron.renderY + 0.5f
                    )
                    if (isScreenPointInFrustum(tileCenter)) {
                        val customerBitmap = spriteRegistry.getCustomerBillboardSprite(item.patron.paletteVariant)
                        drawCustomerPatronSprite(
                            patron = item.patron,
                            spriteBitmap = customerBitmap,
                            tileCenter = tileCenter,
                            tileHeightPx = tileH,
                            characterScale = patronScale,
                            zoom = zoom,
                            badgePaint = badgePaint
                        )
                    }
                }
                is DeliveryVanDrawable -> {
                    val vanCenter = projectIso(
                        item.van.streetTileX + 0.5f,
                        item.van.renderY + 0.5f
                    )
                    if (isScreenPointInFrustum(vanCenter)) {
                        drawDeliveryVanEntity(
                            van = item.van,
                            projectIso = ::projectIso,
                            tileWidthPx = tileW,
                            tileHeightPx = tileH,
                            zoom = zoom,
                            badgePaint = badgePaint
                        )
                    }
                }
                is DeliveryDriverDrawable -> {
                    val driverCenter = projectIso(
                        item.driver.renderX + 0.5f,
                        item.driver.renderY + 0.5f
                    )
                    if (isScreenPointInFrustum(driverCenter)) {
                        drawDeliveryDriverEntity(
                            driver = item.driver,
                            tileCenter = driverCenter,
                            zoom = zoom,
                            badgePaint = badgePaint
                        )
                    }
                }
                is WalkInApplicantDrawable -> {
                    val tileCenter = projectIso(
                        item.anchorWorldX,
                        item.anchorWorldY
                    )
                    if (isScreenPointInFrustum(tileCenter)) {
                        val spriteBitmap = spriteRegistry.getMonsterGirlBillboardSprite(item.applicant.species)
                        val hitRect = drawWalkInApplicantBillboardSprite(
                            applicant = item.applicant,
                            spriteBitmap = spriteBitmap,
                            tileCenter = tileCenter,
                            tileHeightPx = tileH,
                            characterScale = characterScale,
                            zoom = zoom,
                            badgePaint = badgePaint
                        )
                        latestHitboxes.add(
                            DrawnEntityHitbox(
                                rect = hitRect,
                                tileX = item.coord.x,
                                tileY = item.coord.y,
                                zDepth = item.anchorWorldY + item.anchorWorldX,
                                applicantId = item.applicant.candidateId,
                                isFurnitureOrStructure = false
                            )
                        )
                    }
                }
                is RoadCarDrawable -> {
                    val tileCenter = projectIso(
                        item.car.currentX + 0.5f,
                        item.car.currentY + 0.5f
                    )
                    if (isScreenPointInFrustum(tileCenter)) {
                        drawRoadCarEntity(
                            car = item.car,
                            tileCenter = tileCenter,
                            tileWidthPx = tileW,
                            tileHeightPx = tileH,
                            zoom = zoom
                        )
                    }
                }
                is AmbientPedestrianDrawable -> {
                    val tileCenter = projectIso(
                        item.pedestrian.currentX + 0.5f,
                        item.pedestrian.currentY + 0.5f
                    )
                    if (isScreenPointInFrustum(tileCenter)) {
                        val pedVariant = (item.pedestrian.id.hashCode() and 0x7FFFFFFF) % 4
                        val pedBitmap = spriteRegistry.getCustomerBillboardSprite(pedVariant)
                        drawAmbientPedestrianSprite(
                            pedestrian = item.pedestrian,
                            spriteBitmap = pedBitmap,
                            tileCenter = tileCenter,
                            tileHeightPx = tileH,
                            patronScale = patronScale,
                            zoom = zoom
                        )
                    }
                }
                is WallStructureDrawable -> {
                    val cell = item.cell
                    val gx = cell.x
                    val gy = cell.y
                    val topVertex = projectIso(gx.toFloat(), gy.toFloat())
                    if (isScreenPointInFrustum(topVertex)) {
                        val rightVertex = Offset(topVertex.x + halfW, topVertex.y + halfH)
                        val leftVertex = Offset(topVertex.x - halfW, topVertex.y + halfH)
                        if (cell.hasNorthWall) {
                            drawIsometricBackWall(
                                startBase = topVertex,
                                endBase = rightVertex,
                                wallHeight = wallHeight,
                                wallColor = Color(UniversalStylePalette.WALL_COLOR_HEX),
                                trimColor = Color(UniversalStylePalette.TRIM_ACCENT_HEX),
                                isDoorway = cell.isNorthDoorway
                            )
                        }
                        if (cell.hasWestWall) {
                            drawIsometricBackWall(
                                startBase = leftVertex,
                                endBase = topVertex,
                                wallHeight = wallHeight,
                                wallColor = Color(UniversalStylePalette.WALL_COLOR_HEX).copy(alpha = 0.88f),
                                trimColor = Color(UniversalStylePalette.TRIM_ACCENT_HEX),
                                isDoorway = cell.isWestDoorway
                            )
                            if (cell.isWestDoorway && zoom >= 0.55f) {
                                badgePaint.textSize = (8.8f * zoom).coerceIn(7.5f, 13f)
                                badgePaint.color = android.graphics.Color.rgb(76, 224, 179)
                                drawContext.canvas.nativeCanvas.drawText(
                                    "DOOR (${gx},${gy})",
                                    (leftVertex.x + topVertex.x) * 0.5f,
                                    (leftVertex.y + topVertex.y) * 0.5f - wallHeight - (4f * zoom),
                                    badgePaint
                                )
                            }
                        }
                    }
                }
            }
        }

        // Milestone 17.3 Section 3 — Dynamic Waste System Floor Trash Pile Rendering
        for (trash in uiState.activeTrash) {
            val trashCenter = projectIso(trash.tileX + 0.5f, trash.tileY + 0.5f)
            if (isScreenPointInFrustum(trashCenter)) {
                val r = (9.5f * zoom).coerceAtLeast(4f)
                drawOval(
                    color = Color(0xFF3E2723).copy(alpha = 0.65f),
                    topLeft = Offset(trashCenter.x - r * 1.2f, trashCenter.y - r * 0.55f),
                    size = Size(r * 2.4f, r * 1.1f)
                )
                drawCircle(
                    color = Color(0xFF8D6E63),
                    radius = r * 0.68f,
                    center = Offset(trashCenter.x - r * 0.25f, trashCenter.y - r * 0.2f)
                )
                drawCircle(
                    color = Color(0xFFA5D6A7),
                    radius = r * 0.48f,
                    center = Offset(trashCenter.x + r * 0.3f, trashCenter.y - r * 0.1f)
                )
                if (zoom >= 0.55f) {
                    badgePaint.textSize = (8.5f * zoom).coerceIn(7f, 12f)
                    badgePaint.color = android.graphics.Color.rgb(255, 213, 79)
                    drawContext.canvas.nativeCanvas.drawText(
                        "🗑 TRASH",
                        trashCenter.x,
                        trashCenter.y - r * 1.15f,
                        badgePaint
                    )
                }
            }
        }

        // 5. Milestone 14.5 & 15.3 Drag-and-Drop Ghost Preview Sprite (with Asset-Specific Scale & Counter Surface Z-Offset Math)
        if (uiState.buildPlacement.isPlacingItem) {
            val ghostKey = uiState.buildPlacement.pendingAssetKey
            val ghostCat = uiState.buildPlacement.pendingCategory
            val ghostDir = uiState.buildPlacement.pendingDirection
            val ghostCoord = uiState.selectedCoord
            val ghostW = uiState.buildPlacement.pendingGridWidth.coerceAtLeast(1)
            val ghostH = uiState.buildPlacement.pendingGridHeight.coerceAtLeast(1)
            if (ghostKey != null && ghostCat != null) {
                val snappedTileCenter = projectIso(
                    ghostCoord.x + ghostW * 0.5f,
                    ghostCoord.y + ghostH * 0.5f
                )
                val ghostCenter = activeDragScreenOffset?.let { pointerPos ->
                    Offset(
                        x = pointerPos.x * 0.35f + snappedTileCenter.x * 0.65f,
                        y = pointerPos.y * 0.35f + snappedTileCenter.y * 0.65f
                    )
                } ?: snappedTileCenter

                if (isScreenPointInFrustum(ghostCenter)) {
                    val envCat = AssetRegistry.toEnvironmentCategory(ghostCat, ghostKey)
                    val ghostBitmap = spriteRegistry.getEnvironmentPropSprite(
                        category = envCat,
                        customAssetKey = ghostKey,
                        direction = ghostDir,
                        rotationStep = uiState.buildPlacement.pendingRotationStep
                    )
                    val def = AssetRegistry.allAssets[ghostKey]
                    val nativeAspect = ghostBitmap.height.toFloat() / ghostBitmap.width.toFloat().coerceAtLeast(1f)
                    val isTabletopGhost = ghostCat == FurnitureCategory.TABLETOP_DECOR ||
                        def?.category == FurnitureCategory.TABLETOP_DECOR ||
                        envCat == EnvironmentAssetCategory.TabletopDecor
                    val isCounterOrTableGhost = ghostKey.lowercase().startsWith("counter") ||
                        ghostKey.lowercase().startsWith("sink") ||
                        ghostKey.lowercase().startsWith("table") ||
                        envCat == EnvironmentAssetCategory.Table
                    val itemScale = (def?.scale ?: 1.0f).coerceAtLeast(0.25f)
                    val widthScale = AssetRegistry.widthScaleForAssetKey(ghostKey, ghostCat)
                    val ghostAssetScale = resolveAssetSpecificScale(ghostKey, envCat)

                    val tileScreenX = ghostCenter.x
                    val tileScreenY = ghostCenter.y
                    val baseW: Float
                    val baseH: Float

                    if (ghostW > 1 || ghostH > 1) {
                        val leftPt = projectIso(ghostCoord.x.toFloat(), (ghostCoord.y + ghostH).toFloat())
                        val rightPt = projectIso((ghostCoord.x + ghostW).toFloat(), ghostCoord.y.toFloat())
                        val topPt = projectIso(ghostCoord.x.toFloat(), ghostCoord.y.toFloat())
                        val bottomPt = projectIso((ghostCoord.x + ghostW).toFloat(), (ghostCoord.y + ghostH).toFloat())
                        val spanW = (rightPt.x - leftPt.x).coerceAtLeast(tileW * 1.45f) * itemScale
                        val spanH = (bottomPt.y - topPt.y).coerceAtLeast(tileH * 1.45f) * itemScale
                        baseW = spanW.coerceAtLeast(24f)
                        baseH = maxOf(baseW * nativeAspect, spanH * 1.22f).coerceAtLeast(20f)
                    } else if (isTabletopGhost) {
                        baseW = (tileW * 0.85f * itemScale).coerceAtLeast(14f)
                        baseH = (baseW * nativeAspect).coerceAtLeast(12f)
                    } else if (isCounterOrTableGhost) {
                        baseW = (tileW * itemScale).coerceAtLeast(14f)
                        baseH = (baseW * nativeAspect).coerceAtLeast(12f)
                    } else {
                        baseW = (tileW * widthScale * itemScale).coerceAtLeast(14f)
                        baseH = (baseW * nativeAspect).coerceAtLeast(12f)
                    }

                    val scaledWidth = (baseW * ghostAssetScale).roundToInt().coerceAtLeast(10)
                    val scaledHeight = (baseH * ghostAssetScale).roundToInt().coerceAtLeast(10)
                    val floorCenterY = tileScreenY + (tileH / 2f)
                    val scaledCounterSurfaceHeight = baseCounterHeight * counterScale
                    val drawX = (tileScreenX - (scaledWidth / 2f)).roundToInt()
                    val drawY = if (isTabletopGhost) {
                        (floorCenterY - (baseH * ghostAssetScale) - scaledCounterSurfaceHeight).roundToInt()
                    } else {
                        (floorCenterY - scaledHeight).roundToInt()
                    }

                    val isSkinnyRedWallGhost = ghostKey.lowercase().startsWith("wall") && ghostCat == FurnitureCategory.STRUCTURE
                    if (isSkinnyRedWallGhost) {
                        drawPlaceableSkinnyRedWall(
                            tileX = ghostCoord.x.toFloat(),
                            tileY = ghostCoord.y.toFloat(),
                            direction = ghostDir,
                            wallHeight = wallHeight,
                            projectIso = ::projectIso,
                            alpha = 0.80f
                        )
                    } else {
                        drawImage(
                            image = ghostBitmap,
                            dstOffset = IntOffset(drawX, drawY),
                            dstSize = IntSize(scaledWidth, scaledHeight),
                            alpha = 0.72f,
                            filterQuality = FilterQuality.High
                        )
                    }

                    uiState.buildPlacement.attachedChildTabletopPropSnapshot?.let { childTool ->
                        val childKey = childTool.assetKey ?: "board01"
                        val childBitmap = spriteRegistry.getEnvironmentPropSprite(
                            category = EnvironmentAssetCategory.TabletopDecor,
                            customAssetKey = childKey,
                            direction = childTool.direction
                        )
                        val childAspect = childBitmap.height.toFloat() / childBitmap.width.toFloat().coerceAtLeast(1f)
                        val childEntry = AssetRegistry.getEntryForProp(childTool)
                        val childScale = resolveAssetSpecificScale(childKey, EnvironmentAssetCategory.TabletopDecor)
                        val childBaseW = (tileW * 0.85f * childEntry.scale.coerceAtLeast(0.25f)).coerceAtLeast(14f)
                        val childBaseH = (childBaseW * childAspect).coerceAtLeast(12f)
                        val childScaledW = (childBaseW * childScale).roundToInt().coerceAtLeast(10)
                        val childScaledH = (childBaseH * childScale).roundToInt().coerceAtLeast(10)
                        val childDrawX = (tileScreenX - (childScaledW / 2f)).roundToInt()
                        val childDrawY = (floorCenterY - (childBaseH * childScale) - scaledCounterSurfaceHeight).roundToInt()
                        drawImage(
                            image = childBitmap,
                            dstOffset = IntOffset(childDrawX, childDrawY),
                            dstSize = IntSize(childScaledW, childScaledH),
                            alpha = 0.85f,
                            filterQuality = FilterQuality.High
                        )
                    }

                    badgePaint.textSize = (9.5f * zoom).coerceIn(8f, 14f)
                    badgePaint.color = android.graphics.Color.rgb(76, 224, 179)
                    val childSuffix = uiState.buildPlacement.attachedChildTabletopPropSnapshot?.let {
                        " + [${(it.assetKey ?: "TOOL").uppercase()}]"
                    } ?: ""
                    val ghostTag = if (uiState.buildPlacement.isRelocatingExisting) {
                        "DRAG & RELEASE TO DROP ${ghostW}x${ghostH} [${ghostDir.name}]$childSuffix"
                    } else {
                        "DRAG & RELEASE TO PLACE ${ghostW}x${ghostH} [${ghostDir.name}]"
                    }
                    drawContext.canvas.nativeCanvas.drawText(
                        ghostTag,
                        tileScreenX,
                        drawY - (6f * zoom),
                        badgePaint
                    )
                }
            }
        }

        // 6. Milestone 6, 9 & 11 Floating Cash, Impatience, 86'd & Red "Unhappy" Popups Pass
        for (popup in uiState.floatingCashPopups) {
            val anchorScreen = projectIso(popup.worldX, popup.worldY)
            if (isScreenPointInFrustum(anchorScreen)) {
                val floatY = anchorScreen.y - (34f * zoom) - (popup.progress * 38f * zoom)
                val alpha = ((1f - popup.progress * 0.85f) * 255).toInt().coerceIn(0, 255)
                val isUnhappyPopup = popup.text.contains("Unhappy", ignoreCase = true) ||
                    popup.text.contains("86'd", ignoreCase = true)

                // Dark pill backdrop for crisp legibility
                val pillW = (if (isUnhappyPopup) 96f else 68f) * zoom
                val pillH = 20f * zoom
                drawOval(
                    color = Color(0xFF141118).copy(alpha = (alpha / 255f) * 0.84f),
                    topLeft = Offset(anchorScreen.x - pillW / 2f, floatY - pillH * 0.78f),
                    size = Size(pillW, pillH)
                )

                badgePaint.textSize = (14.5f * zoom).coerceIn(11f, 22f)
                badgePaint.color = when {
                    isUnhappyPopup -> android.graphics.Color.argb(alpha, 255, 68, 68)
                    popup.text.startsWith("-") -> android.graphics.Color.argb(alpha, 255, 107, 74)
                    else -> android.graphics.Color.argb(alpha, 76, 224, 179)
                }
                drawContext.canvas.nativeCanvas.drawText(
                    popup.text,
                    anchorScreen.x,
                    floatY,
                    badgePaint
                )
            }
        }
    }
}

/**
 * High-Res 2.5D Station (`ApplianceEntity`) & Multi-Tile Table Renderer:
 * - Uses category/asset-specific [assetScale]:
 *   - Tables (1x1 & 2x1/1x2): [COUNTER_AND_TABLE_SCALE] (`1.08f`)
 *   - Fridges & Large Appliances: [FRIDGE_LARGE_APPLIANCE_SCALE] (`0.70f`)
 * - Uses strict Half-Tile Isometric Gravity math:
 *   `val floorCenterY = tileScreenY + (TILE_HEIGHT / 2)`
 *   `val drawX = tileScreenX - (scaledWidth / 2)`
 *   `val drawY = floorCenterY - scaledHeight`
 */
private fun DrawScope.drawStationSliceSprite(
    cell: GridTileCell,
    station: StationFixture,
    sliceIndex: Int,
    sliceBitmap: ImageBitmap,
    hasServedPlate: Boolean,
    tileCenter: Offset,
    tileWidthPx: Float,
    tileHeightPx: Float = tileWidthPx * 0.5f,
    assetScale: Float = resolveAssetSpecificScale(station.assetKey, station.environmentAssetCategory),
    zoom: Float,
    projectIso: (Float, Float) -> Offset,
    showDepthLabel: Boolean,
    sortDepth: Float,
    badgePaint: Paint
): Rect {
    val registryEntry = AssetRegistry.getEntryForStation(station, sliceIndex)
    val nativeAspect = sliceBitmap.height.toFloat() / sliceBitmap.width.toFloat().coerceAtLeast(1f)
    val itemScale = registryEntry.scale.coerceAtLeast(0.25f)

    val isMultiTileTable = station.category == StationCategory.DINING_TABLE &&
        (station.gridWidth > 1 || station.gridHeight > 1)
    val isSingleTileTable = station.category == StationCategory.DINING_TABLE && !isMultiTileTable
    val stationKeyLower = (station.assetKey ?: registryEntry.itemKey).lowercase()
    val isStoveOrCounterStation = station.category == StationCategory.FLAME_STOVE ||
        station.category == StationCategory.PREP_COUNTER ||
        (stationKeyLower.startsWith("cooker") && !stationKeyLower.startsWith("cookerhood")) ||
        stationKeyLower.startsWith("counter") ||
        stationKeyLower.startsWith("sink")
    val isTableStation = station.category == StationCategory.DINING_TABLE || stationKeyLower.startsWith("table")
    val effectiveStationScale = when {
        isStoveOrCounterStation -> COUNTER_SCALE
        isTableStation -> TABLE_SCALE
        else -> assetScale
    }

    val renderCenter: Offset
    val baseW: Float
    val baseH: Float

    if (isMultiTileTable) {
        val leftVertex = projectIso(station.anchorX.toFloat(), (station.anchorY + station.gridHeight).toFloat())
        val rightVertex = projectIso((station.anchorX + station.gridWidth).toFloat(), station.anchorY.toFloat())
        val topVertex = projectIso(station.anchorX.toFloat(), station.anchorY.toFloat())
        val bottomVertex = projectIso((station.anchorX + station.gridWidth).toFloat(), (station.anchorY + station.gridHeight).toFloat())
        renderCenter = projectIso(
            station.anchorX + station.gridWidth * 0.5f,
            station.anchorY + station.gridHeight * 0.5f
        )

        val multiTileSpanWidthPx = (rightVertex.x - leftVertex.x).coerceAtLeast(tileWidthPx * 1.45f) * itemScale
        val multiTileSpanHeightPx = (bottomVertex.y - topVertex.y).coerceAtLeast(tileWidthPx * 0.72f) * itemScale
        baseW = multiTileSpanWidthPx.coerceAtLeast(24f)
        baseH = maxOf(baseW * nativeAspect, multiTileSpanHeightPx * 1.22f).coerceAtLeast(20f)
    } else if (isSingleTileTable || isStoveOrCounterStation) {
        // Stoves & Prep Counters explicitly use tileWidthPx and COUNTER_SCALE (1.05f) so they connect edge-to-edge without gaps
        renderCenter = tileCenter
        baseW = (tileWidthPx * itemScale).coerceAtLeast(14f)
        baseH = (baseW * nativeAspect).coerceAtLeast(12f)
    } else {
        renderCenter = tileCenter
        baseW = (tileWidthPx * registryEntry.widthScaleToTile * itemScale).coerceAtLeast(14f)
        baseH = (baseW * nativeAspect).coerceAtLeast(12f)
    }

    val scaledWidth = (baseW * effectiveStationScale).roundToInt().coerceAtLeast(10)
    val scaledHeight = (baseH * effectiveStationScale).roundToInt().coerceAtLeast(10)

    // Milestone 15.7 Section 1 — Appliance Alignment (Flush Against Back Walls):
    // Offset drawing coordinates for Fridges, Pantry Cabinets, and Spice Racks so they sit flush against the back walls.
    val isFlushBackWallStorageStation = station.category == StationCategory.FREEZER_RACK ||
        stationKeyLower.startsWith("fridge") ||
        stationKeyLower.startsWith("cabinet") ||
        stationKeyLower.startsWith("spicerack") ||
        stationKeyLower.startsWith("shelf") ||
        stationKeyLower.startsWith("rack")
    val wallFlushOffsetX = if (isFlushBackWallStorageStation) {
        when {
            cell.hasNorthWall && !cell.hasWestWall -> tileWidthPx * 0.16f
            cell.hasWestWall && !cell.hasNorthWall -> -tileWidthPx * 0.16f
            station.direction == IsoDirection.NW || station.direction == IsoDirection.SW -> -tileWidthPx * 0.14f
            else -> tileWidthPx * 0.14f
        }
    } else 0f
    val wallFlushOffsetY = if (isFlushBackWallStorageStation) -tileHeightPx * 0.24f else 0f

    // Strict Half-Tile Isometric Gravity Math + Decreased Table Z-Offset so tables sit lower to the ground:
    val tileScreenX = renderCenter.x + wallFlushOffsetX
    val tileScreenY = renderCenter.y + wallFlushOffsetY
    val floorCenterY = tileScreenY + (tileHeightPx / 2f)
    val tableZDropOffset = if (isTableStation) tileHeightPx * TABLE_Z_HEIGHT_DROP_FACTOR else 0f
    val drawX = (tileScreenX - (scaledWidth / 2f)).roundToInt()
    val drawY = (floorCenterY - scaledHeight + tableZDropOffset).roundToInt()

    val visualHitbox = Rect(
        left = drawX.toFloat(),
        top = drawY.toFloat(),
        right = (drawX + scaledWidth).toFloat(),
        bottom = (drawY + scaledHeight).toFloat()
    )

    drawImage(
        image = sliceBitmap,
        dstOffset = IntOffset(drawX, drawY),
        dstSize = IntSize(scaledWidth, scaledHeight),
        filterQuality = FilterQuality.High
    )

    if (station.category == StationCategory.DINING_TABLE) {
        // Draw plated meal(s) on top of the 1x1 or 2x1 Diner Table when served!
        val servedCount = station.servedSeatCoords.size.coerceAtLeast(if (hasServedPlate) 1 else 0)
        if (servedCount > 0) {
            for (plateIdx in 0 until servedCount.coerceAtMost(2)) {
                val xSpread = if (servedCount == 2) {
                    if (plateIdx == 0) -10f * zoom * effectiveStationScale else 10f * zoom * effectiveStationScale
                } else {
                    0f
                }
                val plateCenter = Offset(
                    x = renderCenter.x + xSpread,
                    y = drawY + scaledHeight * 0.45f
                )
                drawCircle(
                    color = Color(0xFFF5F0FA),
                    radius = 6.5f * zoom * effectiveStationScale,
                    center = plateCenter
                )
                drawCircle(
                    color = Color(0xFFD97724),
                    radius = 4.4f * zoom * effectiveStationScale,
                    center = Offset(plateCenter.x, plateCenter.y - 1.2f * zoom * effectiveStationScale)
                )
                drawCircle(
                    color = Color(0xFF4CE0B3),
                    radius = 2.0f * zoom * effectiveStationScale,
                    center = Offset(plateCenter.x, plateCenter.y - 2.0f * zoom * effectiveStationScale)
                )
            }
        }
        return visualHitbox
    }

    // Active Station Processing Bar (when PREP or COOK is running) — no floating debug names/roles
    if (cell.x == station.anchorX && cell.y == station.anchorY && zoom >= 0.55f && station.activeProcessProgress > 0f) {
        val headerX = tileCenter.x
        val barW = 64f * zoom
        val barH = 5f * zoom
        val barLeft = headerX - barW / 2f
        val barTop = drawY - (10f * zoom)
        drawRect(
            color = Color(0xFF1E1926),
            topLeft = Offset(barLeft, barTop),
            size = Size(barW, barH)
        )
        drawRect(
            color = Color(0xFFFF6B4A),
            topLeft = Offset(barLeft, barTop),
            size = Size(barW * station.activeProcessProgress.coerceIn(0f, 1f), barH)
        )
    }
    return visualHitbox
}

/**
 * High-Res 2.5D Environment Prop (`FurnitureEntity`) & Tabletop Elevation Renderer:
 * - Uses category/ID-specific [assetScale] overrides:
 *   - Counters & Tables: [COUNTER_AND_TABLE_SCALE] (`1.08f`) matched to [tileWidthPx] so counters connect seamlessly.
 *   - Fridges & Large Appliances: [FRIDGE_LARGE_APPLIANCE_SCALE] (`0.70f`) so they don't tower over walls.
 *   - Tabletop Decor (Espresso, Grater, Cutting Board, Pestle): [TABLETOP_DECOR_SCALE] (`0.60f`).
 * - Tabletop Z-Offset Math Correction:
 *   Subtracts `baseCounterHeight * counterScale` (`COUNTER_AND_TABLE_SCALE = 1.08f`) so tabletop items sit accurately
 *   on top of the newly scaled counters beneath them:
 *   `drawY = floorCenterY - (baseH * assetScale) - (baseCounterHeight * counterScale)`
 */
private fun DrawScope.drawEnvironmentPropSprite(
    prop: EnvironmentPropFixture,
    propBitmap: ImageBitmap,
    hasCounterOnTile: Boolean = false,
    tileCenter: Offset,
    tileWidthPx: Float,
    tileHeightPx: Float = tileWidthPx * 0.5f,
    assetScale: Float = resolveAssetSpecificScale(prop.assetKey, prop.category),
    counterScale: Float = COUNTER_AND_TABLE_SCALE,
    zoom: Float,
    baseCounterHeight: Float = COUNTER_SURFACE_HEIGHT * zoom,
    projectIso: (Float, Float) -> Offset,
    showDepthLabel: Boolean,
    badgePaint: Paint
): Rect {
    val entry = AssetRegistry.getEntryForProp(prop)
    val nativeAspect = propBitmap.height.toFloat() / propBitmap.width.toFloat().coerceAtLeast(1f)
    val isTabletopDecor = prop.category == EnvironmentAssetCategory.TabletopDecor ||
        entry.category == EnvironmentAssetCategory.TabletopDecor
    val keyLower = (prop.assetKey ?: entry.itemKey).lowercase()
    val isCounterOrStove = prop.isCounterProp ||
        keyLower.startsWith("counter") ||
        keyLower.startsWith("sink") ||
        (keyLower.startsWith("cooker") && !keyLower.startsWith("cookerhood"))
    val isTableProp = keyLower.startsWith("table") || prop.category == EnvironmentAssetCategory.Table
    val isChairOrStool = prop.category == EnvironmentAssetCategory.Seating ||
        keyLower.startsWith("chair") ||
        keyLower.startsWith("stool")
    val itemScale = entry.scale.coerceAtLeast(0.25f)

    val renderCenter: Offset
    val baseW: Float
    val baseH: Float

    if (prop.gridWidth > 1 || prop.gridHeight > 1) {
        val leftPt = projectIso(prop.tileX.toFloat(), (prop.tileY + prop.gridHeight).toFloat())
        val rightPt = projectIso((prop.tileX + prop.gridWidth).toFloat(), prop.tileY.toFloat())
        val topPt = projectIso(prop.tileX.toFloat(), prop.tileY.toFloat())
        val bottomPt = projectIso((prop.tileX + prop.gridWidth).toFloat(), (prop.tileY + prop.gridHeight).toFloat())
        renderCenter = projectIso(prop.tileX + prop.gridWidth * 0.5f, prop.tileY + prop.gridHeight * 0.5f)
        val spanW = (rightPt.x - leftPt.x).coerceAtLeast(tileWidthPx * 1.45f) * itemScale
        val spanH = (bottomPt.y - topPt.y).coerceAtLeast(tileWidthPx * 0.72f) * itemScale
        baseW = spanW.coerceAtLeast(24f)
        baseH = maxOf(baseW * nativeAspect, spanH * 1.22f).coerceAtLeast(20f)
    } else if (isTabletopDecor) {
        renderCenter = tileCenter
        baseW = (tileWidthPx * 0.85f * itemScale).coerceAtLeast(14f)
        baseH = (baseW * nativeAspect).coerceAtLeast(12f)
    } else if (isCounterOrStove || isTableProp) {
        // Match TILE_WIDTH directly so 1.05f counter & stove scale connects adjacent units seamlessly edge-to-edge
        renderCenter = tileCenter
        baseW = (tileWidthPx * itemScale).coerceAtLeast(14f)
        baseH = (baseW * nativeAspect).coerceAtLeast(12f)
    } else {
        renderCenter = tileCenter
        baseW = (tileWidthPx * entry.widthScaleToTile * itemScale).coerceAtLeast(14f)
        baseH = (baseW * nativeAspect).coerceAtLeast(12f)
    }

    val effectivePropScale = when {
        isTabletopDecor -> TABLETOP_DECOR_SCALE
        isCounterOrStove -> counterScale
        isTableProp -> TABLE_SCALE
        isChairOrStool -> CHAIR_SEATING_SCALE
        else -> assetScale
    }
    val scaledWidth = (baseW * effectivePropScale).roundToInt().coerceAtLeast(10)
    val scaledHeight = (baseH * effectivePropScale).roundToInt().coerceAtLeast(10)

    // Milestone 15.7 Section 1 — Appliance Alignment (Flush Against Back Walls):
    // Offset drawing coordinates for Fridges, Pantry Cabinets, and Spice Racks so they sit completely flush
    // against the visual back walls rather than floating in the center of the grid square.
    val isFlushBackWallStorageProp = keyLower.startsWith("fridge") ||
        keyLower.startsWith("cabinet") ||
        keyLower.startsWith("spicerack") ||
        keyLower.startsWith("shelf") ||
        keyLower.startsWith("rack")
    val propFlushOffsetX = if (isFlushBackWallStorageProp) {
        when (prop.direction) {
            IsoDirection.NW, IsoDirection.SW -> -tileWidthPx * 0.15f
            IsoDirection.NE, IsoDirection.SE -> tileWidthPx * 0.15f
        }
    } else 0f
    val propFlushOffsetY = if (isFlushBackWallStorageProp) -tileHeightPx * 0.24f else 0f

    // Strict Half-Tile Isometric Gravity, Decreased Table Z-Offset & Tabletop Z-Offset Math:
    val tileScreenX = renderCenter.x + propFlushOffsetX
    val tileScreenY = renderCenter.y + propFlushOffsetY
    val floorCenterY = tileScreenY + (tileHeightPx / 2f)
    val tableZDropOffset = if (isTableProp) tileHeightPx * TABLE_Z_HEIGHT_DROP_FACTOR else 0f
    val drawX = (tileScreenX - (scaledWidth / 2f)).roundToInt()
    val drawY = when {
        isTabletopDecor ->
            (floorCenterY - (baseH * effectivePropScale) - (baseCounterHeight * counterScale)).roundToInt()
        isTableProp ->
            (floorCenterY - scaledHeight + tableZDropOffset).roundToInt()
        else ->
            (floorCenterY - scaledHeight).roundToInt()
    }

    val visualHitbox: Rect
    if (prop.isWallStructure) {
        visualHitbox = drawPlaceableSkinnyRedWall(
            tileX = prop.tileX.toFloat(),
            tileY = prop.tileY.toFloat(),
            direction = prop.direction,
            wallHeight = 32f * zoom,
            projectIso = projectIso,
            alpha = 1.0f
        )
    } else {
        visualHitbox = Rect(
            left = drawX.toFloat(),
            top = drawY.toFloat(),
            right = (drawX + scaledWidth).toFloat(),
            bottom = (drawY + scaledHeight).toFloat()
        )
        drawImage(
            image = propBitmap,
            dstOffset = IntOffset(drawX, drawY),
            dstSize = IntSize(scaledWidth, scaledHeight),
            filterQuality = FilterQuality.High
        )
    }

    return visualHitbox
}

/**
 * Milestone 6, 14 & QoL Polish Phase Human Customer 2D Billboard Sprite Renderer (`PatronEntity`):
 * - Uses increased [PATRON_CHARACTER_SCALE] (`1.36f`) so patrons look taller than the `0.85f` chairs.
 * - Removes floating name and origin/archetype text above `PatronEntity`, keeping ONLY the visual patience/progress bar.
 */
private fun DrawScope.drawCustomerPatronSprite(
    patron: CustomerPatronToken,
    spriteBitmap: ImageBitmap,
    tileCenter: Offset,
    tileHeightPx: Float,
    characterScale: Float = PATRON_CHARACTER_SCALE,
    zoom: Float,
    badgePaint: Paint
) {
    val tileScreenX = tileCenter.x
    val tileScreenY = tileCenter.y
    val floorCenterY = tileScreenY + (tileHeightPx / 2f)

    val shadowRx = 11.5f * zoom * characterScale
    val shadowRy = 5.5f * zoom * characterScale

    drawOval(
        color = Color.Black.copy(alpha = 0.40f),
        topLeft = Offset(tileScreenX - shadowRx, floorCenterY - shadowRy),
        size = Size(shadowRx * 2f, shadowRy * 2f)
    )

    val scaledWidth = (42f * zoom * characterScale).roundToInt().coerceAtLeast(14)
    val scaledHeight = (63f * zoom * characterScale).roundToInt().coerceAtLeast(21)
    val drawX = (tileScreenX - (scaledWidth / 2f)).roundToInt()
    val drawY = (floorCenterY - scaledHeight).roundToInt()

    // Milestone 17.3 Section 4 — Distinct colored outline and overhead star icon for VIP Guests
    val vip = patron.vipType
    if (vip != null) {
        val vipColor = Color(vip.outlineColorHex)
        drawOval(
            color = vipColor.copy(alpha = 0.55f),
            topLeft = Offset(tileScreenX - shadowRx * 1.35f, floorCenterY - shadowRy * 1.35f),
            size = Size(shadowRx * 2.7f, shadowRy * 2.7f),
            style = Stroke(width = (2.4f * zoom).coerceAtLeast(1.5f))
        )
        drawRoundRect(
            color = vipColor.copy(alpha = 0.85f),
            topLeft = Offset(drawX - 2f * zoom, drawY - 2f * zoom),
            size = Size(scaledWidth + 4f * zoom, scaledHeight + 4f * zoom),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f * zoom, 6f * zoom),
            style = Stroke(width = (2.2f * zoom).coerceAtLeast(1.5f))
        )
    }

    drawImage(
        image = spriteBitmap,
        dstOffset = IntOffset(drawX, drawY),
        dstSize = IntSize(scaledWidth, scaledHeight),
        filterQuality = FilterQuality.None
    )

    if (vip != null) {
        val starY = drawY - (14f * zoom)
        badgePaint.textSize = (10.5f * zoom).coerceIn(8.5f, 15f)
        badgePaint.color = vip.outlineColorHex.toInt()
        drawContext.canvas.nativeCanvas.drawText(
            "★ VIP: ${vip.displayName}",
            tileScreenX,
            starY,
            badgePaint
        )
    }

    if (zoom >= 0.55f) {
        if (patron.state == CustomerPatronState.QUEUED_AT_ENTRANCE ||
            patron.state == CustomerPatronState.WAITING_FOR_ORDER
        ) {
            val patienceFrac = (patron.patienceRemainingSec / patron.patienceMaxSec.coerceAtLeast(1f)).coerceIn(0f, 1f)
            val barW = 38f * zoom
            val barH = 4.5f * zoom
            val barLeft = tileScreenX - barW / 2f
            val barTop = drawY - (8f * zoom)
            drawRect(
                color = Color(0xFF1E1926),
                topLeft = Offset(barLeft, barTop),
                size = Size(barW, barH)
            )
            val barColor = when {
                patienceFrac > 0.55f -> Color(0xFF4CE0B3)
                patienceFrac > 0.28f -> Color(0xFFF4C44E)
                else -> Color(0xFFFF5252)
            }
            drawRect(
                color = barColor,
                topLeft = Offset(barLeft, barTop),
                size = Size(barW * patienceFrac, barH)
            )
        } else if (patron.state == CustomerPatronState.EATING || patron.state == CustomerPatronState.PAYING) {
            val barW = 38f * zoom
            val barH = 4.5f * zoom
            val barLeft = tileScreenX - barW / 2f
            val barTop = drawY - (8f * zoom)
            drawRect(
                color = Color(0xFF1E1926),
                topLeft = Offset(barLeft, barTop),
                size = Size(barW, barH)
            )
            drawRect(
                color = if (patron.state == CustomerPatronState.PAYING) Color(0xFF4CE0B3) else Color(0xFFF4C44E),
                topLeft = Offset(barLeft, barTop),
                size = Size(barW * patron.stateProgress.coerceIn(0f, 1f), barH)
            )
        }
    }
}

/**
 * Milestone 14 Animated Isometric Rectangular Delivery Van Renderer:
 * Draws a 3D isometric delivery van driving along the outer asphalt Street tiles (`van.streetTileX, van.renderY`).
 */
private fun DrawScope.drawDeliveryVanEntity(
    van: DeliveryVanState,
    projectIso: (Float, Float) -> Offset,
    tileWidthPx: Float,
    tileHeightPx: Float,
    zoom: Float,
    badgePaint: Paint
) {
    val gx = van.streetTileX
    val gy = van.renderY
    val vanLengthTiles = 1.65f
    val vanWidthTiles = 0.86f
    val boxHeightPx = 36f * zoom

    val pFrontLeft = projectIso(gx + 0.07f, gy)
    val pFrontRight = projectIso(gx + 0.07f + vanWidthTiles, gy)
    val pBackRight = projectIso(gx + 0.07f + vanWidthTiles, gy + vanLengthTiles)
    val pBackLeft = projectIso(gx + 0.07f, gy + vanLengthTiles)

    // Ground shadow under van
    val shadowPath = Path().apply {
        moveTo(pFrontLeft.x, pFrontLeft.y + 4f * zoom)
        lineTo(pFrontRight.x, pFrontRight.y + 4f * zoom)
        lineTo(pBackRight.x, pBackRight.y + 4f * zoom)
        lineTo(pBackLeft.x, pBackLeft.y + 4f * zoom)
        close()
    }
    drawPath(path = shadowPath, color = Color.Black.copy(alpha = 0.45f), style = Fill)

    // Left Side Face of Van Box
    val leftWall = Path().apply {
        moveTo(pFrontLeft.x, pFrontLeft.y)
        lineTo(pBackLeft.x, pBackLeft.y)
        lineTo(pBackLeft.x, pBackLeft.y - boxHeightPx)
        lineTo(pFrontLeft.x, pFrontLeft.y - boxHeightPx)
        close()
    }
    // Right/Rear Face of Van Box
    val backWall = Path().apply {
        moveTo(pBackLeft.x, pBackLeft.y)
        lineTo(pBackRight.x, pBackRight.y)
        lineTo(pBackRight.x, pBackRight.y - boxHeightPx)
        lineTo(pBackLeft.x, pBackLeft.y - boxHeightPx)
        close()
    }
    // East Side Face (facing the sidewalk & Loading Dock)
    val dockSideWall = Path().apply {
        moveTo(pFrontRight.x, pFrontRight.y)
        lineTo(pBackRight.x, pBackRight.y)
        lineTo(pBackRight.x, pBackRight.y - boxHeightPx)
        lineTo(pFrontRight.x, pFrontRight.y - boxHeightPx)
        close()
    }
    // Roof of Van Box
    val roofPath = Path().apply {
        moveTo(pFrontLeft.x, pFrontLeft.y - boxHeightPx)
        lineTo(pFrontRight.x, pFrontRight.y - boxHeightPx)
        lineTo(pBackRight.x, pBackRight.y - boxHeightPx)
        lineTo(pBackLeft.x, pBackLeft.y - boxHeightPx)
        close()
    }

    drawPath(path = leftWall, color = Color(0xFFD9822B), style = Fill)
    drawPath(path = dockSideWall, color = Color(0xFFF2994A), style = Fill)
    drawPath(path = backWall, color = Color(0xFFB8651B), style = Fill)
    drawPath(path = roofPath, color = Color(0xFFFFC371), style = Fill)

    // Windshield & Cab stripe on front-top
    drawLine(
        color = Color(0xFF2D3748),
        start = Offset(pFrontLeft.x, pFrontLeft.y - boxHeightPx * 0.68f),
        end = Offset(pFrontRight.x, pFrontRight.y - boxHeightPx * 0.68f),
        strokeWidth = 5f * zoom
    )
    // Wheels
    drawCircle(
        color = Color(0xFF1A202C),
        radius = 5.5f * zoom,
        center = Offset(
            (pFrontRight.x * 0.7f + pBackRight.x * 0.3f),
            (pFrontRight.y * 0.7f + pBackRight.y * 0.3f)
        )
    )
    drawCircle(
        color = Color(0xFF1A202C),
        radius = 5.5f * zoom,
        center = Offset(
            (pFrontRight.x * 0.25f + pBackRight.x * 0.75f),
            (pFrontRight.y * 0.25f + pBackRight.y * 0.75f)
        )
    )

    drawPath(path = roofPath, color = Color(0xFF4A2508), style = Stroke(width = 1.6f * zoom))

    if (zoom >= 0.50f) {
        val centerTopX = (pFrontLeft.x + pBackRight.x) * 0.5f
        val centerTopY = minOf(pFrontLeft.y, pFrontRight.y) - boxHeightPx - (8f * zoom)
        badgePaint.textSize = (9.5f * zoom).coerceIn(8f, 14f)
        badgePaint.color = android.graphics.Color.rgb(255, 195, 113)
        val statusText = when (van.phase) {
            DeliveryVanPhase.DRIVING_IN -> "🚚 DELIVERY VAN [ARRIVING]"
            DeliveryVanPhase.PARKED_UNLOADING -> "🚚 VAN UNLOADING (${van.tripsCompleted}/${van.totalTripsPlanned})"
            DeliveryVanPhase.DRIVING_AWAY -> "🚚 DELIVERY VAN [DEPARTING]"
        }
        drawContext.canvas.nativeCanvas.drawText(
            statusText,
            centerTopX,
            centerTopY,
            badgePaint
        )
    }
}

/**
 * Milestone 14 Delivery Driver Entity Renderer:
 * Renders the `DeliveryDriverEntity` walking back and forth between the Delivery Van on the street
 * and the `LOADING_DOCK` zone on the sidewalk, carrying crates on outbound trips.
 */
private fun DrawScope.drawDeliveryDriverEntity(
    driver: DeliveryDriverEntity,
    tileCenter: Offset,
    zoom: Float,
    badgePaint: Paint
) {
    val shadowRx = 11f * zoom
    val shadowRy = 5.2f * zoom
    drawOval(
        color = Color.Black.copy(alpha = 0.42f),
        topLeft = Offset(tileCenter.x - shadowRx, tileCenter.y - shadowRy),
        size = Size(shadowRx * 2f, shadowRy * 2f)
    )

    val bodyW = 20f * zoom
    val bodyH = 34f * zoom
    val left = tileCenter.x - bodyW * 0.5f
    val top = tileCenter.y - bodyH

    // Driver uniform torso (Courier Navy + High-Vis Amber vest)
    drawRect(
        color = Color(0xFF2B4C7E),
        topLeft = Offset(left, top + 10f * zoom),
        size = Size(bodyW, bodyH - 10f * zoom)
    )
    drawRect(
        color = Color(0xFFF2994A),
        topLeft = Offset(left + 2f * zoom, top + 12f * zoom),
        size = Size(bodyW - 4f * zoom, 13f * zoom)
    )
    // Driver head & courier cap
    drawCircle(
        color = Color(0xFFFAD3B4),
        radius = 6.5f * zoom,
        center = Offset(tileCenter.x, top + 6f * zoom)
    )
    drawOval(
        color = Color(0xFFD9822B),
        topLeft = Offset(tileCenter.x - 7.5f * zoom, top - 1f * zoom),
        size = Size(15f * zoom, 6f * zoom)
    )

    // Carried crate in arms when walking to LOADING_DOCK
    if (driver.carryingCargo != null) {
        drawRect(
            color = Color(0xFFB37846),
            topLeft = Offset(tileCenter.x - 8f * zoom, top + 14f * zoom),
            size = Size(16f * zoom, 11f * zoom)
        )
        drawRect(
            color = Color(0xFFFFC371),
            topLeft = Offset(tileCenter.x - 8f * zoom, top + 14f * zoom),
            size = Size(16f * zoom, 11f * zoom),
            style = Stroke(width = 1.4f * zoom)
        )
    }

    if (zoom >= 0.55f) {
        badgePaint.textSize = (8.8f * zoom).coerceIn(7.5f, 13f)
        badgePaint.color = android.graphics.Color.rgb(255, 195, 113)
        val driverLabel = if (driver.carryingCargo != null) {
            "👷 DRIVER [📦 ${driver.carryingCargo.crateLabel}]"
        } else {
            "👷 DRIVER [TO VAN]"
        }
        drawContext.canvas.nativeCanvas.drawText(
            driverLabel,
            tileCenter.x,
            top - (5f * zoom),
            badgePaint
        )
    }
}

/**
 * Milestone 14.9 & 15.26 Walk-In Physical Entity Renderer (`ApplicantEntity`):
 * - Scales character sprite ONLY by [characterScale] (`1.05f`) and anchors at `floorCenterY = tileScreenY + (tileHeightPx / 2f)`.
 */
private fun DrawScope.drawWalkInApplicantBillboardSprite(
    applicant: ApplicantCandidate,
    spriteBitmap: ImageBitmap,
    tileCenter: Offset,
    tileHeightPx: Float,
    characterScale: Float = DEFAULT_CHARACTER_SCALE,
    zoom: Float,
    badgePaint: Paint
): Rect {
    val originColor = Color(applicant.species.origin.badgeColorHex)
    val shadowRx = 13.5f * zoom * characterScale
    val shadowRy = 6.8f * zoom * characterScale

    val tileScreenX = tileCenter.x
    val tileScreenY = tileCenter.y
    val floorCenterY = tileScreenY + (tileHeightPx / 2f)

    // Glowing recruitment ring under feet
    drawOval(
        color = Color(0xFFFF3B30).copy(alpha = 0.26f),
        topLeft = Offset(tileScreenX - shadowRx * 1.35f, floorCenterY - shadowRy * 1.35f),
        size = Size(shadowRx * 2.7f, shadowRy * 2.7f)
    )
    drawOval(
        color = if (applicant.hasExclamationMark) Color(0xFFFF3B30) else originColor,
        topLeft = Offset(tileScreenX - shadowRx * 1.35f, floorCenterY - shadowRy * 1.35f),
        size = Size(shadowRx * 2.7f, shadowRy * 2.7f),
        style = Stroke(width = 2.0f * zoom)
    )

    val scaledWidth = (46f * zoom * characterScale).roundToInt().coerceAtLeast(14)
    val scaledHeight = (69f * zoom * characterScale).roundToInt().coerceAtLeast(21)
    val drawX = (tileScreenX - (scaledWidth / 2f)).roundToInt()
    val drawY = (floorCenterY - scaledHeight).roundToInt()

    drawImage(
        image = spriteBitmap,
        dstOffset = IntOffset(drawX, drawY),
        dstSize = IntSize(scaledWidth, scaledHeight),
        filterQuality = FilterQuality.None
    )

    // Floating Exclamation Mark (!) directly above their sprite once inside the DINING zone
    val showExclamation = applicant.hasExclamationMark && applicant.hasReachedDiningRoom && !applicant.isMoving
    val exclRadius = (13f * zoom).coerceAtLeast(9f)
    val exclCenterY = drawY - (26f * zoom)
    if (showExclamation) {
        drawCircle(
            color = Color(0xFFFF3B30),
            radius = exclRadius,
            center = Offset(tileScreenX, exclCenterY)
        )
        drawCircle(
            color = Color.White,
            radius = exclRadius,
            center = Offset(tileScreenX, exclCenterY),
            style = Stroke(width = 2.0f * zoom)
        )
        badgePaint.textSize = (15f * zoom).coerceIn(11f, 22f)
        badgePaint.color = android.graphics.Color.WHITE
        drawContext.canvas.nativeCanvas.drawText(
            "!",
            tileScreenX,
            exclCenterY + (5.2f * zoom),
            badgePaint
        )
    }

    if (zoom >= 0.55f) {
        badgePaint.textSize = (9.5f * zoom).coerceIn(8f, 14f)
        badgePaint.color = android.graphics.Color.rgb(244, 196, 78)
        val waitSecs = applicant.remainingWaitSec.roundToInt().coerceAtLeast(1)
        val statusText = if (applicant.isMoving || !applicant.hasReachedDiningRoom) {
            "WALK-IN: ${applicant.name} [ENTERING DINING]"
        } else {
            "WALK-IN: ${applicant.name} ($${applicant.requestedHourlyWage}/hr • ${waitSecs}s)"
        }
        drawContext.canvas.nativeCanvas.drawText(
            statusText,
            tileScreenX,
            drawY - (5f * zoom),
            badgePaint
        )
    }

    // Include floating (!) badge inside the clickable hitbox
    return Rect(
        left = (drawX - 8f * zoom),
        top = (exclCenterY - exclRadius - 6f * zoom),
        right = (drawX + scaledWidth + 8f * zoom),
        bottom = (drawY + scaledHeight + 4f * zoom)
    )
}

/**
 * Milestone 3, 5 & 15.26 2D Billboard Sprite Renderer (`StaffEntity`):
 * - Scales width & height ONLY by [characterScale] (`1.05f`).
 * - Uses strict Half-Tile Isometric Gravity math:
 *   `val floorCenterY = tileScreenY + (TILE_HEIGHT / 2)`
 *   `val drawX = tileScreenX - (scaledWidth / 2)`
 *   `val drawY = floorCenterY - scaledHeight`
 * - Renders Autonomous AI Task State, Carried Ingredients/Dishes, and Task Progress Bars.
 */
private fun DrawScope.drawMonsterGirlBillboardSprite(
    staff: StaffGridToken,
    spriteBitmap: ImageBitmap,
    isSelected: Boolean,
    tileCenter: Offset,
    tileHeightPx: Float,
    characterScale: Float = DEFAULT_CHARACTER_SCALE,
    zoom: Float,
    showDepthLabel: Boolean,
    sortDepth: Float,
    badgePaint: Paint
): Rect {
    val originColor = Color(staff.species.origin.badgeColorHex)
    val shadowRx = 13f * zoom * characterScale
    val shadowRy = 6.5f * zoom * characterScale

    val tileScreenX = tileCenter.x
    val tileScreenY = tileCenter.y
    val floorCenterY = tileScreenY + (tileHeightPx / 2f)

    // 1. Ground Shadow & Foot-Anchor Verification Ring centered at (tileScreenX, floorCenterY)
    if (isSelected) {
        drawOval(
            color = Color(0xFF4CE0B3).copy(alpha = 0.28f),
            topLeft = Offset(tileScreenX - shadowRx * 1.35f, floorCenterY - shadowRy * 1.35f),
            size = Size(shadowRx * 2.7f, shadowRy * 2.7f)
        )
        drawOval(
            color = Color(0xFF4CE0B3),
            topLeft = Offset(tileScreenX - shadowRx * 1.35f, floorCenterY - shadowRy * 1.35f),
            size = Size(shadowRx * 2.7f, shadowRy * 2.7f),
            style = Stroke(width = 2.2f * zoom)
        )
    } else {
        drawOval(
            color = Color.Black.copy(alpha = 0.42f),
            topLeft = Offset(tileScreenX - shadowRx, floorCenterY - shadowRy),
            size = Size(shadowRx * 2f, shadowRy * 2f)
        )
    }

    // Exact center anchor dot under feet
    drawCircle(
        color = originColor,
        radius = 2.5f * zoom,
        center = Offset(tileScreenX, floorCenterY)
    )

    // 2. 2D Billboard Sprite Dimensions scaled by characterScale
    val scaledWidth = (46f * zoom * characterScale).roundToInt().coerceAtLeast(14)
    val scaledHeight = (69f * zoom * characterScale).roundToInt().coerceAtLeast(21)

    // Strict Half-Tile Isometric Gravity Math:
    val drawX = (tileScreenX - (scaledWidth / 2f)).roundToInt()
    val drawY = (floorCenterY - scaledHeight).roundToInt()

    val visualHitbox = Rect(
        left = drawX.toFloat(),
        top = drawY.toFloat(),
        right = (drawX + scaledWidth).toFloat(),
        bottom = (drawY + scaledHeight).toFloat()
    )

    drawImage(
        image = spriteBitmap,
        dstOffset = IntOffset(drawX, drawY),
        dstSize = IntSize(scaledWidth, scaledHeight),
        filterQuality = FilterQuality.None,
        colorFilter = when {
            staff.isOwner -> ColorFilter.tint(Color(0xFF050508), BlendMode.SrcIn)
            staff.isTempWorker -> ColorFilter.tint(Color(0xFF6E7785), BlendMode.SrcIn)
            else -> null
        }
    )

    // 3. Floating Nameplate, Autonomous AI Task Telemetry, Carried Batch & Progress Bar
    if (zoom >= 0.55f) {
        badgePaint.textSize = (10f * zoom).coerceIn(8.5f, 15f)
        badgePaint.color = when {
            isSelected -> android.graphics.Color.rgb(76, 224, 179)
            staff.isOwner -> android.graphics.Color.rgb(244, 196, 78)
            staff.isTempWorker -> android.graphics.Color.rgb(180, 196, 216)
            else -> android.graphics.Color.WHITE
        }
        val depthSuffix = if (showDepthLabel) " [Z:${"%.1f".format(sortDepth)}]" else ""
        val ownerTag = when {
            staff.isOwner -> " (Lv.${staff.skillLevel} • $0/hr)"
            staff.isTempWorker -> " (Cook 5 • Serve 5)"
            else -> ""
        }
        val nameLabel = (if (isSelected) "★ ${staff.name}" else staff.name) + ownerTag + depthSuffix
        drawContext.canvas.nativeCanvas.drawText(
            nameLabel,
            tileScreenX,
            drawY - (4f * zoom),
            badgePaint
        )

        // Autonomous Task / Role Tag above nameplate
        val aiTagText = when {
            staff.aiState == AgentAiState.CLOCKING_OUT ->
                "[CLOCKING OUT]"
            staff.aiState == AgentAiState.PROCESSING_TASK && staff.activeTaskType != null ->
                "[${staff.role.shortCode}:${staff.activeTaskType.code} ${(staff.taskProgress * 100).toInt()}%]"
            staff.carriedItemLabel != null ->
                "[${staff.role.shortCode}:${staff.carriedItemLabel}]"
            staff.activeTaskType != null ->
                "[${staff.role.shortCode}:${staff.activeTaskType.code}]"
            staff.aiState == AgentAiState.MANUAL_OVERRIDE ->
                "[MANUAL MOVE]"
            else ->
                "[${staff.role.shortCode} • READY]"
        }
        badgePaint.textSize = (8.8f * zoom).coerceIn(7.5f, 13f)
        badgePaint.color = when {
            staff.aiState == AgentAiState.CLOCKING_OUT ->
                android.graphics.Color.rgb(180, 196, 216)
            else -> android.graphics.Color.rgb(244, 196, 78)
        }
        drawContext.canvas.nativeCanvas.drawText(
            aiTagText,
            tileScreenX,
            drawY - (15f * zoom),
            badgePaint
        )

        // Progress Bar when actively processing a task at a station
        if (staff.aiState == AgentAiState.PROCESSING_TASK) {
            val barW = 42f * zoom
            val barH = 4.5f * zoom
            val barLeft = tileScreenX - barW / 2f
            val barTop = drawY - (23f * zoom)
            drawRect(
                color = Color(0xFF1E1926),
                topLeft = Offset(barLeft, barTop),
                size = Size(barW, barH)
            )
            drawRect(
                color = Color(0xFF4CE0B3),
                topLeft = Offset(barLeft, barTop),
                size = Size(barW * staff.taskProgress.coerceIn(0f, 1f), barH)
            )
        }

        if (staff.isSqueezing) {
            badgePaint.textSize = (8.5f * zoom).coerceIn(7.5f, 12.5f)
            val squeezeLabel = if (staff.species.squeezePenaltyFactor == 0f) {
                "SLIME 0% SQUEEZE!"
            } else {
                "SQUEEZE -${(25 * staff.species.squeezePenaltyFactor).toInt()}%"
            }
            badgePaint.color = android.graphics.Color.rgb(255, 107, 74)
            drawContext.canvas.nativeCanvas.drawText(
                squeezeLabel,
                tileScreenX,
                drawY - (28f * zoom),
                badgePaint
            )
        }
    }
    return visualHitbox
}

private fun DrawScope.drawMaster30x30LotOutline(
    projectIso: (Float, Float) -> Offset
) {
    val maxW = GridConstants.MAX_GRID_W.toFloat()
    val maxH = GridConstants.MAX_GRID_H.toFloat()
    val lotPath = Path().apply {
        val p0 = projectIso(0f, 0f)
        val p1 = projectIso(maxW, 0f)
        val p2 = projectIso(maxW, maxH)
        val p3 = projectIso(0f, maxH)
        moveTo(p0.x, p0.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        lineTo(p3.x, p3.y)
        close()
    }
    drawPath(
        path = lotPath,
        color = Color(0xFF3D334D).copy(alpha = 0.45f),
        style = Stroke(width = 2f)
    )
}

private fun DrawScope.drawPurchasableParcelBlueprint(
    parcel: LandParcelState,
    selectedCoord: GridCoord,
    projectIso: (Float, Float) -> Offset,
    zoom: Float,
    badgePaint: Paint
) {
    val sx = parcel.startTileX.toFloat()
    val sy = parcel.startTileY.toFloat()
    val pSize = GridConstants.PARCEL_SIZE.toFloat()

    val top = projectIso(sx, sy)
    val right = projectIso(sx + pSize, sy)
    val bottom = projectIso(sx + pSize, sy + pSize)
    val left = projectIso(sx, sy + pSize)

    val isParcelSelected = selectedCoord.parcelX == parcel.parcelX &&
        selectedCoord.parcelY == parcel.parcelY

    val path = Path().apply {
        moveTo(top.x, top.y)
        lineTo(right.x, right.y)
        lineTo(bottom.x, bottom.y)
        lineTo(left.x, left.y)
        close()
    }

    val fillTint = if (isParcelSelected) {
        Color(0xFF4CE0B3).copy(alpha = 0.16f)
    } else {
        Color(0xFF56CCF2).copy(alpha = 0.07f)
    }
    val strokeTint = if (isParcelSelected) {
        Color(0xFF4CE0B3).copy(alpha = 0.85f)
    } else {
        Color(0xFF56CCF2).copy(alpha = 0.40f)
    }

    drawPath(path = path, color = fillTint, style = Fill)
    drawPath(path = path, color = strokeTint, style = Stroke(width = if (isParcelSelected) 3f else 1.5f))

    if (zoom >= 0.55f) {
        val center = Offset((top.x + bottom.x) / 2f, (top.y + bottom.y) / 2f)
        badgePaint.textSize = (11f * zoom).coerceIn(9f, 16f)
        badgePaint.color = if (isParcelSelected) {
            android.graphics.Color.rgb(76, 224, 179)
        } else {
            android.graphics.Color.argb(190, 86, 204, 242)
        }
        drawContext.canvas.nativeCanvas.drawText(
            "+5x5 ($${parcel.unlockCost})",
            center.x,
            center.y + (4f * zoom),
            badgePaint
        )
    }
}

/**
 * Milestone 15.6 Section 3 — Animated Road Car Renderer:
 * Draws a `CarEntity` in the Painter's Algorithm Z-sorted rendering loop using the exact
 * bottom-center isometric anchor math:
 * `floorCenterY = tileScreenY + (tileHeightPx / 2f)`
 * `drawX = tileScreenX - (scaledWidth / 2f)`
 * `drawY = floorCenterY - scaledHeight`
 */
private fun DrawScope.drawRoadCarEntity(
    car: CarEntity,
    tileCenter: Offset,
    tileWidthPx: Float,
    tileHeightPx: Float,
    zoom: Float
) {
    val tileScreenX = tileCenter.x
    val tileScreenY = tileCenter.y
    val floorCenterY = tileScreenY + (tileHeightPx / 2f)

    val scaledWidth = (tileWidthPx * 0.72f).coerceAtLeast(24f)
    val scaledHeight = (tileHeightPx * 0.82f).coerceAtLeast(18f)
    val drawX = tileScreenX - (scaledWidth / 2f)
    val drawY = floorCenterY - scaledHeight

    // Ground shadow anchored to floorCenterY
    drawOval(
        color = Color.Black.copy(alpha = 0.42f),
        topLeft = Offset(tileScreenX - scaledWidth * 0.44f, floorCenterY - scaledHeight * 0.24f),
        size = Size(scaledWidth * 0.88f, scaledHeight * 0.42f)
    )

    val bodyColor = Color(car.bodyColorHex)
    val roofColor = Color(
        red = (bodyColor.red * 1.15f).coerceAtMost(1f),
        green = (bodyColor.green * 1.15f).coerceAtMost(1f),
        blue = (bodyColor.blue * 1.15f).coerceAtMost(1f),
        alpha = 1f
    )
    val chassisHeight = scaledHeight * 0.48f
    val cabinHeight = scaledHeight * 0.36f
    val chassisTopY = floorCenterY - chassisHeight - (2.5f * zoom)

    // Lower isometric car body
    val bodyPath = Path().apply {
        moveTo(drawX + scaledWidth * 0.10f, chassisTopY + chassisHeight * 0.35f)
        lineTo(drawX + scaledWidth * 0.56f, chassisTopY)
        lineTo(drawX + scaledWidth * 0.92f, chassisTopY + chassisHeight * 0.38f)
        lineTo(drawX + scaledWidth * 0.46f, floorCenterY - (2.5f * zoom))
        close()
    }
    drawPath(path = bodyPath, color = bodyColor, style = Fill)
    drawPath(path = bodyPath, color = Color(0xFF141820), style = Stroke(width = 1.4f * zoom))

    // Upper cabin / windshield roof
    val cabinPath = Path().apply {
        moveTo(drawX + scaledWidth * 0.24f, chassisTopY + chassisHeight * 0.12f)
        lineTo(drawX + scaledWidth * 0.54f, chassisTopY - cabinHeight * 0.55f)
        lineTo(drawX + scaledWidth * 0.78f, chassisTopY + chassisHeight * 0.14f)
        lineTo(drawX + scaledWidth * 0.48f, chassisTopY + chassisHeight * 0.45f)
        close()
    }
    drawPath(path = cabinPath, color = roofColor, style = Fill)
    drawPath(path = cabinPath, color = Color(0xFF90CAF9).copy(alpha = 0.75f), style = Stroke(width = 1.2f * zoom))

    // Wheels
    val wheelRadius = (3.6f * zoom).coerceAtLeast(2.2f)
    drawCircle(
        color = Color(0xFF181B20),
        radius = wheelRadius,
        center = Offset(drawX + scaledWidth * 0.30f, floorCenterY - wheelRadius)
    )
    drawCircle(
        color = Color(0xFF181B20),
        radius = wheelRadius,
        center = Offset(drawX + scaledWidth * 0.66f, floorCenterY - wheelRadius * 1.4f)
    )

    // Headlight / Taillight indicator based on direction
    val lightColor = if (car.isSouthbound) Color(0xFFFFF59D) else Color(0xFFFF5252)
    drawCircle(
        color = lightColor,
        radius = (2.2f * zoom).coerceAtLeast(1.5f),
        center = Offset(
            if (car.isSouthbound) drawX + scaledWidth * 0.22f else drawX + scaledWidth * 0.80f,
            chassisTopY + chassisHeight * 0.45f
        )
    )
}

/**
 * Milestone 15.6 Section 4 — Ambient Sidewalk Pedestrian Renderer:
 * Draws an `AmbientPedestrian` scaled to match [patronScale] (`PATRON_CHARACTER_SCALE`)
 * using the exact bottom-center isometric anchor math (`floorCenterY = tileScreenY + tileHeightPx / 2f`),
 * without any debug text or restaurant UI clutter.
 */
private fun DrawScope.drawAmbientPedestrianSprite(
    pedestrian: AmbientPedestrian,
    spriteBitmap: ImageBitmap,
    tileCenter: Offset,
    tileHeightPx: Float,
    patronScale: Float = PATRON_CHARACTER_SCALE,
    zoom: Float
) {
    val tileScreenX = tileCenter.x
    val tileScreenY = tileCenter.y
    val floorCenterY = tileScreenY + (tileHeightPx / 2f)

    val shadowRx = 11.5f * zoom * patronScale
    val shadowRy = 5.5f * zoom * patronScale
    drawOval(
        color = Color.Black.copy(alpha = 0.35f),
        topLeft = Offset(tileScreenX - shadowRx, floorCenterY - shadowRy),
        size = Size(shadowRx * 2f, shadowRy * 2f)
    )

    val scaledWidth = (42f * zoom * patronScale).roundToInt().coerceAtLeast(14)
    val scaledHeight = (63f * zoom * patronScale).roundToInt().coerceAtLeast(21)
    val drawX = (tileScreenX - (scaledWidth / 2f)).roundToInt()
    val drawY = (floorCenterY - scaledHeight).roundToInt()

    drawImage(
        image = spriteBitmap,
        dstOffset = IntOffset(drawX, drawY),
        dstSize = IntSize(scaledWidth, scaledHeight),
        filterQuality = FilterQuality.None,
        alpha = 0.95f
    )
}

/**
 * Milestone 15.2 & 15.6 Section 2, 3 & 4 — 40x40 Environment Floor & Terrain Renderer:
 * - [TileTerrainType.RESTAURANT]: Draws `cell.floorTextureResId` (e.g., `floor_wood_1`) using
 *   exact bottom-center anchor math (`drawX = tileScreenX - imageWidth / 2`, `drawY = tileScreenY - imageHeight`).
 * - [TileTerrainType.ROAD]: Draws the 4-tile wide dark asphalt 4-lane road with dashed lane dividers.
 * - [TileTerrainType.SIDEWALK]: Draws the 2-tile wide concrete sidewalk between the road and grass/restaurant.
 * - [TileTerrainType.GRASS]: Draws lush isometric green grass tiles across all remaining 40x40 tiles
 *   so there is zero empty black space.
 */
private fun DrawScope.drawIsometricFloorTile(
    cell: GridTileCell,
    top: Offset,
    right: Offset,
    bottom: Offset,
    left: Offset,
    slabThickness: Float,
    spriteRegistry: SpriteAssetRegistry,
    showZoneOverlay: Boolean
) {
    val isCheckerAlt = (cell.x + cell.y) % 2 == 0
    val surfacePath = Path().apply {
        moveTo(top.x, top.y)
        lineTo(right.x, right.y)
        lineTo(bottom.x, bottom.y)
        lineTo(left.x, left.y)
        close()
    }

    if (cell.terrainType == TileTerrainType.RESTAURANT && !cell.isExteriorTile) {
        // Interior Restaurant Tile: Render Custom Isometric Wood Floor Texture using exact bottom-center anchor math
        val floorBitmap = spriteRegistry.getFloorTextureBitmap(cell.floorTextureResId)
        val tileWidthPx = (right.x - left.x).roundToInt().coerceAtLeast(1)
        val tileHeightPx = (bottom.y - top.y).roundToInt().coerceAtLeast(1)
        val tileScreenX = bottom.x
        val tileScreenY = bottom.y
        val drawX = (tileScreenX - (tileWidthPx / 2f)).roundToInt()
        val drawY = (tileScreenY - tileHeightPx).roundToInt()

        if (floorBitmap != null) {
            drawImage(
                image = floorBitmap,
                dstOffset = IntOffset(drawX, drawY),
                dstSize = IntSize(tileWidthPx, tileHeightPx),
                filterQuality = FilterQuality.Medium
            )
        } else {
            val fallbackWood = if (isCheckerAlt) Color(0xFF7B5233) else Color(0xFF6E472B)
            drawPath(path = surfacePath, color = fallbackWood, style = Fill)
        }

        if (showZoneOverlay) {
            val zoneTint = Color(cell.zoneType.baseFillColorHex).copy(alpha = 0.46f)
            drawPath(path = surfacePath, color = zoneTint, style = Fill)
            drawPath(
                path = surfacePath,
                color = Color(cell.zoneType.borderColorHex).copy(alpha = 0.72f),
                style = Stroke(width = 1.4f)
            )
        } else {
            drawPath(
                path = surfacePath,
                color = Color(0xFF2B1C12).copy(alpha = 0.22f),
                style = Stroke(width = 0.8f)
            )
        }

        val woodSlabLeft = if (showZoneOverlay) {
            Color(cell.zoneType.baseFillColorHex).copy(alpha = 0.75f)
        } else {
            Color(0xFF53351F)
        }
        val woodSlabRight = if (showZoneOverlay) {
            Color(cell.zoneType.baseFillColorHex).copy(alpha = 0.60f)
        } else {
            Color(0xFF3E2716)
        }

        val leftSlab = Path().apply {
            moveTo(left.x, left.y)
            lineTo(bottom.x, bottom.y)
            lineTo(bottom.x, bottom.y + slabThickness)
            lineTo(left.x, left.y + slabThickness)
            close()
        }
        drawPath(path = leftSlab, color = woodSlabLeft, style = Fill)

        val rightSlab = Path().apply {
            moveTo(bottom.x, bottom.y)
            lineTo(right.x, right.y)
            lineTo(right.x, right.y + slabThickness)
            lineTo(bottom.x, bottom.y + slabThickness)
            close()
        }
        drawPath(path = rightSlab, color = woodSlabRight, style = Fill)
        return
    }

    if (cell.terrainType == TileTerrainType.GRASS) {
        val grassFill = if (isCheckerAlt) Color(0xFF2F5E38) else Color(0xFF295331)
        drawPath(path = surfacePath, color = grassFill, style = Fill)
        drawPath(
            path = surfacePath,
            color = Color(0xFF3D7548).copy(alpha = 0.35f),
            style = Stroke(width = 0.8f)
        )
        return
    }

    // Exterior 4-Lane ROAD & 2-Tile Wide SIDEWALK / Loading Dock Tiles
    val isRoadTile = cell.terrainType == TileTerrainType.ROAD || cell.isExteriorStreet
    val exteriorFloorColor = when {
        isRoadTile -> {
            if (isCheckerAlt) Color(0xFF23252C) else Color(0xFF1E2027)
        }
        cell.zoneType == RoomZoneType.LOADING_DOCK -> {
            if (isCheckerAlt) Color(0xFF6E6A63) else Color(0xFF635E56)
        }
        else -> {
            if (isCheckerAlt) Color(0xFF9EA4B0) else Color(0xFF9197A3)
        }
    }

    drawPath(path = surfacePath, color = exteriorFloorColor, style = Fill)

    val borderStrokeColor = when {
        isRoadTile -> Color(0xFF3A3F4B).copy(alpha = 0.45f)
        cell.zoneType == RoomZoneType.LOADING_DOCK -> Color(0xFFFFB74D).copy(alpha = 0.78f)
        else -> Color(0xFFBCC2CE).copy(alpha = 0.65f)
    }
    drawPath(
        path = surfacePath,
        color = borderStrokeColor,
        style = Stroke(width = if (cell.zoneType == RoomZoneType.LOADING_DOCK) 1.8f else 1.0f)
    )

    if (isRoadTile && cell.y % 2 == 0) {
        val midTop = Offset((top.x + right.x) * 0.5f, (top.y + right.y) * 0.5f)
        val midBottom = Offset((left.x + bottom.x) * 0.5f, (left.y + bottom.y) * 0.5f)
        drawLine(
            color = Color(0xFFF4C44E).copy(alpha = 0.72f),
            start = midTop,
            end = midBottom,
            strokeWidth = 2.0f
        )
    } else if (!isRoadTile && cell.zoneType == RoomZoneType.LOADING_DOCK) {
        val diagStart = Offset((top.x + left.x) * 0.5f, (top.y + left.y) * 0.5f)
        val diagEnd = Offset((right.x + bottom.x) * 0.5f, (right.y + bottom.y) * 0.5f)
        drawLine(
            color = Color(0xFFFFB74D).copy(alpha = 0.55f),
            start = diagStart,
            end = diagEnd,
            strokeWidth = 2.0f
        )
    }
}

private fun DrawScope.drawIsometricBackWall(
    startBase: Offset,
    endBase: Offset,
    wallHeight: Float,
    wallColor: Color,
    trimColor: Color,
    isDoorway: Boolean
) {
    val actualHeight = if (isDoorway) wallHeight * 0.25f else wallHeight
    val wallPath = Path().apply {
        moveTo(startBase.x, startBase.y)
        lineTo(endBase.x, endBase.y)
        lineTo(endBase.x, endBase.y - actualHeight)
        lineTo(startBase.x, startBase.y - actualHeight)
        close()
    }
    drawPath(path = wallPath, color = wallColor, style = Fill)
    drawLine(
        color = trimColor,
        start = Offset(startBase.x, startBase.y - actualHeight),
        end = Offset(endBase.x, endBase.y - actualHeight),
        strokeWidth = 2.4f
    )
}

/**
 * Milestone 14.5 Red Walls:
 * Renders placeable `STRUCTURE` walls (`wall01`) using the exact skinny crimson-red aesthetic
 * (`UniversalStylePalette.WALL_COLOR_HEX` + `UniversalStylePalette.TRIM_ACCENT_HEX` top trim)
 * as the exterior boundary walls, aligned along the tile edge for [direction].
 */
private fun DrawScope.drawPlaceableSkinnyRedWall(
    tileX: Float,
    tileY: Float,
    direction: IsoDirection,
    wallHeight: Float,
    projectIso: (Float, Float) -> Offset,
    alpha: Float = 1.0f
): Rect {
    val topVertex = projectIso(tileX, tileY)
    val rightVertex = projectIso(tileX + 1f, tileY)
    val bottomVertex = projectIso(tileX + 1f, tileY + 1f)
    val leftVertex = projectIso(tileX, tileY + 1f)

    val (startBase, endBase) = when (direction) {
        IsoDirection.NW -> topVertex to rightVertex
        IsoDirection.NE -> leftVertex to topVertex
        IsoDirection.SW -> leftVertex to bottomVertex
        IsoDirection.SE -> bottomVertex to rightVertex
    }

    val wallColor = Color(UniversalStylePalette.WALL_COLOR_HEX).copy(alpha = 0.92f * alpha)
    val trimColor = Color(UniversalStylePalette.TRIM_ACCENT_HEX).copy(alpha = alpha)

    drawIsometricBackWall(
        startBase = startBase,
        endBase = endBase,
        wallHeight = wallHeight,
        wallColor = wallColor,
        trimColor = trimColor,
        isDoorway = false
    )

    val minX = minOf(startBase.x, endBase.x) - 6f
    val maxX = maxOf(startBase.x, endBase.x) + 6f
    val minY = minOf(startBase.y, endBase.y) - wallHeight - 4f
    val maxY = maxOf(startBase.y, endBase.y) + 4f
    return Rect(left = minX, top = minY, right = maxX, bottom = maxY)
}

private fun DrawScope.drawSelectionDiamond(
    top: Offset,
    right: Offset,
    bottom: Offset,
    left: Offset,
    isUnlocked: Boolean
) {
    val path = Path().apply {
        moveTo(top.x, top.y)
        lineTo(right.x, right.y)
        lineTo(bottom.x, bottom.y)
        lineTo(left.x, left.y)
        close()
    }
    val highlightColor = if (isUnlocked) Color(0xFFF4C44E) else Color(0xFF4CE0B3)
    drawPath(
        path = path,
        color = highlightColor.copy(alpha = 0.22f),
        style = Fill
    )
    drawPath(
        path = path,
        color = highlightColor,
        style = Stroke(width = 3f)
    )
}

/**
 * Milestone 14.9 Section 2 — Red Notification Badge (`!`) overlaid on Top HUD "Menu"
 * and dedicated "Staff/HR" buttons when `hasPendingApplication == true`.
 */
@Composable
private fun NotificationExclamationBadge(
    modifier: Modifier = Modifier,
    badgeColor: Color = Color(0xFFFF3B30),
    testTag: String = "pending_application_badge"
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(18.dp)
            .clip(CircleShape)
            .background(badgeColor)
            .border(1.5.dp, Color.White, CircleShape)
            .testTag(testTag)
    ) {
        Text(
            text = "!",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun TopEngineTelemetryBar(
    uiState: IsometricViewportUiState,
    isActiveTasksOpen: Boolean = false,
    onToggleActiveTasks: () -> Unit = {},
    onToggleHrDashboard: () -> Unit = {},
    onToggleShiftSpeed: () -> Unit = {},
    onToggleVerticalMenu: () -> Unit = {}
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .testTag("tycoon_hud_top_bar")
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            // 1. Milestone 15.0 Section 1: HUD Clipping Fix (No Main HUD Scroll)
            // Reduced fontSize of Cash, Reputation, and Time by 2sp-4sp, reduced horizontal padding
            // between Icon and Text, with maxLines = 1 and softWrap = false (no horizontalScroll).
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val isCashNegative = uiState.cashBalance < 0
                val cashColor = if (isCashNegative) Color(0xFFEF5350) else Color(0xFF4CE0B3)
                Box(
                    modifier = Modifier
                        .weight(0.95f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, cashColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .testTag("hud_cash_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AttachMoney,
                            contentDescription = "Cash Balance",
                            tint = cashColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${uiState.cashBalance}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = cashColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(0.85f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, Color(0xFFF4C44E).copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .testTag("hud_reputation_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Reputation Rating",
                            tint = Color(0xFFF4C44E),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "%.2f".format(uiState.reputationStars),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF4C44E),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1.55f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, Color(uiState.shiftCycle.phase.badgeHex).copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .clickable(onClick = onToggleShiftSpeed)
                        .testTag("hud_time_pill")
                ) {
                    Column {
                        Text(
                            text = "${uiState.shiftCycle.hudDateBannerText} • ${uiState.shiftCycle.currentSeason.displayName}",
                            fontSize = 9.sp,
                            lineHeight = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(uiState.shiftCycle.phase.badgeHex),
                            maxLines = 2,
                            softWrap = true,
                            overflow = TextOverflow.Visible
                        )
                        Text(
                            text = "${uiState.formattedInGameTime} • ${"%.1f".format(uiState.gameSpeedMultiplier)}x • Traffic ${"%.1f".format(uiState.shiftCycle.daysMultiplier)}x",
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF56CCF2),
                            maxLines = 2,
                            softWrap = true,
                            overflow = TextOverflow.Visible
                        )
                        val activeWeather = uiState.shiftCycle.activeWeatherEvent
                        val activeArea = uiState.shiftCycle.activeAreaEvent
                        if (activeWeather != null || activeArea != null) {
                            val eventBadges = buildList {
                                if (activeWeather != null) {
                                    add("${activeWeather.displayName} ${activeWeather.directionArrow} (${activeWeather.formattedModifierText})")
                                }
                                if (activeArea != null) {
                                    add("${activeArea.displayName} ${activeArea.directionArrow} (${activeArea.formattedModifierText})")
                                }
                            }.joinToString(" • ")
                            val netEventDelta = uiState.shiftCycle.weatherModifier + uiState.shiftCycle.areaEventModifier
                            val eventBadgeColor = when {
                                netEventDelta > 0.001f -> Color(0xFF4CE0B3)
                                netEventDelta < -0.001f -> Color(0xFFFF7A7A)
                                else -> Color(0xFFF4C44E)
                            }
                            Text(
                                text = eventBadges,
                                fontSize = 9.sp,
                                lineHeight = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = eventBadgeColor,
                                maxLines = 2,
                                softWrap = true,
                                overflow = TextOverflow.Visible
                            )
                        }
                    }
                }

                // Single "Menu" Hamburger Button with Red HR Alert Badge (!) & Blue Low-Stock Alert Badge (!)
                Box {
                    Button(
                        onClick = onToggleVerticalMenu,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (uiState.showVerticalMainMenu) {
                                Color(0xFF4CE0B3)
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            contentColor = if (uiState.showVerticalMainMenu) {
                                Color(0xFF10221C)
                            } else {
                                MaterialTheme.colorScheme.onPrimary
                            }
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("top_hamburger_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Open Navigation Menu",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Menu",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.showVerticalMainMenu) {
                                Color(0xFF10221C)
                            } else {
                                MaterialTheme.colorScheme.onPrimary
                            },
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    if (uiState.hasPendingApplication || uiState.hasLowStockAlert) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            if (uiState.hasPendingApplication) {
                                NotificationExclamationBadge(
                                    badgeColor = Color(0xFFFF3B30),
                                    testTag = "menu_pending_application_badge"
                                )
                            }
                            if (uiState.hasLowStockAlert) {
                                NotificationExclamationBadge(
                                    badgeColor = Color(0xFF2D9CDB),
                                    testTag = "menu_low_stock_alert_badge"
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 2. Status Row + Dedicated "Staff" (HR) Button with Notification Badge (!) + "Active Tasks" Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Milestone 15.7 Section 3 — Top HUD Cleanup:
                    // Removed debug m:# and Chz # text block and stretched the Day/Traffic Multiplier widget
                    // horizontally to fill the vacated space.
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(uiState.shiftCycle.phase.badgeHex).copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                            .testTag("hud_day_traffic_multiplier_widget")
                    ) {
                        Text(
                            text = "${uiState.shiftCycle.activeRushLabel} • Served ${uiState.shiftCycle.shiftCustomersServed}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 12.sp,
                            color = Color(uiState.shiftCycle.phase.badgeHex),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Dedicated "Staff" (HR) Button with Milestone 14.9 Online Application Notification Badge (!)
                Box {
                    Button(
                        onClick = onToggleHrDashboard,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (uiState.showHrDashboardModal) {
                                Color(0xFFF4C44E)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = if (uiState.showHrDashboardModal) {
                                Color(0xFF221A08)
                            } else {
                                Color(0xFFF4C44E)
                            }
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(26.dp)
                            .testTag("hud_staff_hr_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = "Open Staff HR Dashboard",
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Staff (${uiState.foundingStaff.size})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.showHrDashboardModal) {
                                Color(0xFF221A08)
                            } else {
                                Color(0xFFF4C44E)
                            },
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    if (uiState.hasPendingApplication) {
                        NotificationExclamationBadge(
                            modifier = Modifier.align(Alignment.TopEnd),
                            testTag = "top_staff_pending_application_badge"
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Button(
                    onClick = onToggleActiveTasks,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isActiveTasksOpen) {
                            Color(0xFF56CCF2)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        contentColor = if (isActiveTasksOpen) {
                            Color(0xFF0E1B24)
                        } else {
                            Color(0xFF56CCF2)
                        }
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .height(26.dp)
                        .testTag("hud_active_tasks_toggle_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = "Active Tasks Sub-Menu",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Active Tasks (${uiState.blackboard.tasks.size})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isActiveTasksOpen) {
                            Color(0xFF0E1B24)
                        } else {
                            Color(0xFF56CCF2)
                        },
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomGridControlDeck(
    uiState: IsometricViewportUiState,
    onSelectStaff: (String) -> Unit,
    onDeselectStaff: () -> Unit = {},
    onToggleStaffRole: (String) -> Unit = {},
    onToggleHrDashboard: () -> Unit = {},
    onPaintZone: (RoomZoneType) -> Unit,
    onAcceptApplicant: (String) -> Unit,
    onRejectApplicant: (String) -> Unit,
    onNudgeYOffset: (Float) -> Unit,
    onCycleAsset: (Int) -> Unit = {},
    onRotateAsset: () -> Unit = {},
    onToggleBuildMode: () -> Unit = {},
    onToggleBuildShop: () -> Unit = {},
    onOpenPlacedItemsDirectory: () -> Unit = {},
    onClearSelectedPlacedEntity: () -> Unit = {},
    onRotateSelectedPlacedEntity: () -> Unit = {},
    onMoveSelectedPlacedEntity: () -> Unit = {},
    onDeleteSelectedPlacedEntity: () -> Unit = {},
    onRotatePendingPlacement: () -> Unit = {},
    onCancelPlacement: () -> Unit = {},
    onToggleZonePaintMode: () -> Unit = {},
    onSelectBuildPaintZone: (RoomZoneType) -> Unit = {},
    onSelectInputMode: (InputMode) -> Unit = {},
    onToggleZoneOverlay: () -> Unit = {},
    onCycleFloorTexture: () -> Unit = {}
) {
    val selectedCell = uiState.cells.getOrNull(uiState.selectedCoord.flatIndex)
    val selectedStation = selectedCell?.stationId?.let { uiState.stations[it] }
    val selectedSliceIndex = if (selectedStation != null && selectedCell != null) {
        ((selectedCell.x - selectedStation.anchorX) + (selectedCell.y - selectedStation.anchorY) * 2).coerceAtLeast(0)
    } else 0
    val selectedProp = uiState.environmentProps
        .filter { it.tileX == uiState.selectedCoord.x && it.tileY == uiState.selectedCoord.y }
        .maxByOrNull { if (it.category == EnvironmentAssetCategory.TabletopDecor) 1 else 0 }
    val selectedRegistryEntry = when {
        selectedStation != null -> AssetRegistry.getEntryForStation(selectedStation, selectedSliceIndex)
        selectedProp != null -> AssetRegistry.getEntryForProp(selectedProp)
        else -> null
    }
    val selectedEffectiveYOffset = when {
        selectedStation != null && selectedRegistryEntry != null ->
            selectedRegistryEntry.yOffset + selectedStation.customYOffsetDelta
        selectedProp != null && selectedRegistryEntry != null ->
            selectedRegistryEntry.yOffset + selectedProp.customYOffsetDelta
        else -> null
    }
    val primaryStove = uiState.stations["st_cooking_2x1"]

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Milestone 8, 11 & 14.5 Active Build Mode True Drag-and-Drop / Parent-Child Relocation Banner
            if (uiState.buildPlacement.isPlacingItem) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF4CE0B3).copy(alpha = 0.16f))
                        .border(1.dp, Color(0xFF4CE0B3), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("active_placement_banner")
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val childBoundSuffix = uiState.buildPlacement.attachedChildTabletopPropSnapshot?.let {
                            " + [${(it.assetKey ?: "Tool").uppercase()}]"
                        } ?: ""
                        val headerText = if (uiState.buildPlacement.isRelocatingExisting) {
                            "DRAG & RELEASE TO MOVE: ${uiState.buildPlacement.pendingDisplayName}$childBoundSuffix"
                        } else {
                            "DRAG & RELEASE TO PLACE: ${uiState.buildPlacement.pendingDisplayName} (-$${uiState.buildPlacement.pendingPrice})"
                        }
                        Text(
                            text = headerText,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4CE0B3)
                        )
                        val ruleLabel = when {
                            uiState.buildPlacement.pendingCategory == FurnitureCategory.TABLETOP_DECOR ->
                                "Drag across screen & release on any tile with a PREP Counter • Dir: ${uiState.buildPlacement.pendingDirection.name}"
                            uiState.buildPlacement.pendingCategory == FurnitureCategory.WALL_DECOR ->
                                "Drag across screen & release on highlighted North/West wall tile • Dir: ${uiState.buildPlacement.pendingDirection.name}"
                            uiState.buildPlacement.pendingCategory == FurnitureCategory.STRUCTURE &&
                                (uiState.buildPlacement.pendingAssetKey ?: "").startsWith("wall") ->
                                "Skinny Red Wall (Matches Exterior Walls): Drag & release on tile to block A* pathfinding!"
                            else ->
                                "Drag across screen & release finger to snap to highlighted tile • Dir: ${uiState.buildPlacement.pendingDirection.name}"
                        }
                        Text(
                            text = ruleLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = onRotatePendingPlacement,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                            modifier = Modifier.testTag("rotate_pending_placement_button")
                        ) {
                            Text(
                                text = "Rot (${uiState.buildPlacement.pendingDirection.name})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Button(
                            onClick = onCancelPlacement,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.testTag("cancel_placement_button")
                        ) {
                            Text("Cancel", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            } else if (uiState.buildPlacement.isBuildModeActive) {
                val currentInputMode = uiState.buildPlacement.inputMode
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF4C44E).copy(alpha = 0.16f))
                        .border(1.dp, Color(0xFFF4C44E), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("build_mode_move_banner")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (currentInputMode) {
                                    InputMode.CAMERA_PAN ->
                                        "BUILD MODE [CAMERA PAN] • PAN & ZOOM ONLY (DRAG/PAINT LOCKED)"
                                    InputMode.DRAG_PLACE ->
                                        "BUILD MODE [DRAG PLACE] • CAMERA LOCKED • DRAG FURNITURE TO MOVE"
                                    InputMode.SWIPE_PAINT ->
                                        "BUILD MODE [SWIPE PAINT: ${uiState.buildPlacement.selectedBuildPaintZone.buildPaintButtonLabel}] • CAMERA LOCKED"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF4C44E)
                            )
                            Text(
                                text = when (currentInputMode) {
                                    InputMode.CAMERA_PAN ->
                                        "Camera Pan & Pinch-Zoom active. Switch to Place or Paint to lock camera and interact with tiles."
                                    InputMode.DRAG_PLACE ->
                                        "Camera locked. Drag selected or placed furniture smoothly across tiles and release to drop!"
                                    InputMode.SWIPE_PAINT ->
                                        "Camera locked. Drag across floor tiles to continuously paint DINING, KITCHEN, FREEZER, or BREAK_ROOM."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Milestone 15.2 Section 1 — Zone Overlay Toggle Button (Eye Icon) in Build Menu
                            IconButton(
                                onClick = onToggleZoneOverlay,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (uiState.showZoneOverlay) Color(0xFF4CE0B3)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .testTag("build_menu_zone_overlay_eye_button")
                            ) {
                                Icon(
                                    imageVector = if (uiState.showZoneOverlay) {
                                        Icons.Default.Visibility
                                    } else {
                                        Icons.Default.VisibilityOff
                                    },
                                    contentDescription = if (uiState.showZoneOverlay) {
                                        "Hide Zone Overlay"
                                    } else {
                                        "Show Zone Overlay"
                                    },
                                    tint = if (uiState.showZoneOverlay) {
                                        Color(0xFF10221C)
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Button(
                                onClick = onCycleFloorTexture,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                ),
                                modifier = Modifier.testTag("cycle_floor_wood_texture_button")
                            ) {
                                val woodIdx = when (uiState.selectedFloorTextureResId) {
                                    R.drawable.floor_wood_2 -> "Wood 2"
                                    R.drawable.floor_wood_3 -> "Wood 3"
                                    else -> "Wood 1"
                                }
                                Text(
                                    text = woodIdx,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Button(
                                onClick = onToggleBuildMode,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.testTag("exit_build_mode_banner_button")
                            ) {
                                Text("Done", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    // Milestone 14.75 Section 1 — Build Mode 3-Way InputMode Toggle Group (CAMERA_PAN / DRAG_PLACE / SWIPE_PAINT)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("build_input_mode_toggle_group")
                    ) {
                        InputMode.entries.forEach { mode ->
                            val isSelected = currentInputMode == mode
                            val activeColor = when (mode) {
                                InputMode.CAMERA_PAN -> Color(0xFF64B5F6)
                                InputMode.DRAG_PLACE -> Color(0xFFF4C44E)
                                InputMode.SWIPE_PAINT -> Color(0xFF4CE0B3)
                            }
                            val modeIcon = when (mode) {
                                InputMode.CAMERA_PAN -> Icons.Default.CenterFocusStrong
                                InputMode.DRAG_PLACE -> Icons.Default.OpenWith
                                InputMode.SWIPE_PAINT -> Icons.Default.Palette
                            }
                            Button(
                                onClick = { onSelectInputMode(mode) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) activeColor else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (isSelected) Color(0xFF141118) else MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_mode_${mode.name.lowercase()}_button")
                            ) {
                                Icon(
                                    imageVector = modeIcon,
                                    contentDescription = mode.displayLabel,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = mode.displayLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.horizontalScroll(rememberScrollState())
                                )
                            }
                        }
                    }

                    // Milestone 14.85 Section 5 — Zone Paint buttons hidden by default; ONLY shown when SWIPE_PAINT mode is active
                    if (currentInputMode == InputMode.SWIPE_PAINT) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("swipe_paint_zone_selector_row")
                        ) {
                            RoomZoneType.buildModePaintableZones.forEach { zone ->
                                val isSelectedZone = uiState.buildPlacement.selectedBuildPaintZone == zone
                                Button(
                                    onClick = {
                                        onSelectBuildPaintZone(zone)
                                        onPaintZone(zone)
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSelectedZone) {
                                            Color(zone.borderColorHex)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        contentColor = if (isSelectedZone) {
                                            Color(0xFF141118)
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("zone_paint_${zone.buildPaintButtonLabel.lowercase()}_button")
                                ) {
                                    Text(
                                        text = zone.buildPaintButtonLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.horizontalScroll(rememberScrollState())
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            // Live Task Blackboard Queue & Scrolling Feed relocated to ActiveTasksSubMenuModal (Milestone 14.86 Section 3)

            // Milestone 14.9 Section 2: Debug / Instant Hire banner removed from Bottom HUD.
            // Online Applications are reviewed inside the HR Dashboard, and Walk-Ins are tapped on the grid.

            // 2. Selected Tile / AssetRegistry Inspector / Dynamic Y-Anchor Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val coordText = if (selectedRegistryEntry != null && selectedEffectiveYOffset != null) {
                        "Tile (${uiState.selectedCoord.x}, ${uiState.selectedCoord.y}) • [${selectedRegistryEntry.category.name}] • yOffset: ${selectedEffectiveYOffset.toInt()}px • Valid Seats: ${uiState.availableSeating.size}"
                    } else {
                        "Target Tile (${uiState.selectedCoord.x}, ${uiState.selectedCoord.y}) • Valid Seats: ${uiState.availableSeating.size} • Z-Depth ${uiState.selectedCoord.x + uiState.selectedCoord.y + 1}"
                    }
                    Text(
                        text = coordText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val detailTitle = when {
                        selectedCell == null -> "Out of Bounds"
                        !selectedCell.isUnlocked -> "Locked 5x5 Land Parcel • Tap glowing boundary on grid to expand!"
                        selectedRegistryEntry != null -> "${selectedRegistryEntry.displayName} (${selectedRegistryEntry.itemKey})"
                        else -> "${selectedCell.zoneType.displayName} • Tap glowing boundary to expand or use Build Mode"
                    }
                    Text(
                        text = detailTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (selectedRegistryEntry != null) {
                        Button(
                            onClick = onRotateAsset,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("rotate_selected_asset_button")
                        ) {
                            Text("Rot", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val placedOutlinerItems = remember(uiState.stations, uiState.environmentProps) {
                buildPlacedEntityOutlinerList(uiState)
            }
            val selectedOutlinerEntity = remember(uiState.buildPlacement.selectedEntityId, placedOutlinerItems) {
                val id = uiState.buildPlacement.selectedEntityId ?: return@remember null
                placedOutlinerItems.firstOrNull { it.entityId == id }
            }

            // Milestone 14.7 Contextual Menu for Selected Placed Entity (Rotate, Move, Delete)
            if (selectedOutlinerEntity != null && !uiState.buildPlacement.isPlacingItem) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF4CE0B3).copy(alpha = 0.14f))
                        .border(1.5.dp, Color(0xFF4CE0B3), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("selected_entity_contextual_menu")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val childBadge = selectedOutlinerEntity.attachedChildLabel?.let { " + [$it]" } ?: ""
                            Text(
                                text = "SELECTED: ${selectedOutlinerEntity.displayName}$childBadge",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4CE0B3),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${selectedOutlinerEntity.categoryLabel} • Coord (${selectedOutlinerEntity.tileX}, ${selectedOutlinerEntity.tileY}) • ${selectedOutlinerEntity.gridWidth}×${selectedOutlinerEntity.gridHeight} • Dir: ${selectedOutlinerEntity.direction.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onClearSelectedPlacedEntity,
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("close_selected_entity_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Deselect Placed Item",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = onRotateSelectedPlacedEntity,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("contextual_rotate_entity_button")
                        ) {
                            Icon(Icons.Default.RotateRight, contentDescription = "Rotate", modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Rotate (${selectedOutlinerEntity.direction.name})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            )
                        }

                        Button(
                            onClick = onMoveSelectedPlacedEntity,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFF4C44E),
                                contentColor = Color(0xFF221A08)
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("contextual_move_entity_button")
                        ) {
                            Icon(Icons.Default.OpenWith, contentDescription = "Move", modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Move",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            )
                        }

                        Button(
                            onClick = onDeleteSelectedPlacedEntity,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("contextual_sell_entity_button")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Sell", modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Sell (+\$${selectedOutlinerEntity.refundValue})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // 3. Primary Main HUD Action Bar: Dedicated "Staff" (HR Dashboard), Build Move, Shop & Placed Items
            // Milestone 15.0 Section 1: Bottom HUD button texts wrapped in Modifier.horizontalScroll(rememberScrollState())
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    Button(
                        onClick = onToggleHrDashboard,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (uiState.showHrDashboardModal) {
                                Color(0xFFF4C44E)
                            } else {
                                MaterialTheme.colorScheme.tertiaryContainer
                            },
                            contentColor = if (uiState.showHrDashboardModal) {
                                Color(0xFF221A08)
                            } else {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            }
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bottom_hud_staff_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = "Staff HR Dashboard",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Staff (${uiState.foundingStaff.size})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.showHrDashboardModal) {
                                Color(0xFF221A08)
                            } else {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            },
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        )
                    }
                    if (uiState.hasPendingApplication) {
                        NotificationExclamationBadge(
                            modifier = Modifier.align(Alignment.TopEnd),
                            testTag = "bottom_staff_pending_application_badge"
                        )
                    }
                }

                Button(
                    onClick = onToggleBuildMode,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.buildPlacement.isBuildModeActive) {
                            Color(0xFFF4C44E)
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        contentColor = if (uiState.buildPlacement.isBuildModeActive) {
                            Color(0xFF221A08)
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        }
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("toggle_build_mode_button")
                ) {
                    Text(
                        text = if (uiState.buildPlacement.isBuildModeActive) "Move: ON" else "Build Move",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (uiState.buildPlacement.isBuildModeActive) {
                            Color(0xFF221A08)
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    )
                }

                Button(
                    onClick = onToggleBuildShop,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CE0B3),
                        contentColor = Color(0xFF10221C)
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("toggle_build_shop_button")
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = "Build Mode Shop", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Shop",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF10221C),
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    )
                }

                Button(
                    onClick = onOpenPlacedItemsDirectory,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_placed_items_button")
                ) {
                    Icon(Icons.Default.List, contentDescription = "Placed Items Directory", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Placed (${placedOutlinerItems.size})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryPill(
    label: String,
    value: String,
    valueColor: Color
) {
    Column(
        horizontalAlignment = Alignment.End,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = valueColor
        )
    }
}

@Composable
private fun SmallActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = if (active) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .border(
                width = 1.dp,
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(10.dp)
            )
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Milestone 17.4 — Unified Master Codex UI:
 * - Renamed to "Codex" with a top `ScrollableTabRow` category filter:
 *   1. `Staff/Species` (24 Monster Girl species with discovery mechanic & Origin filter chips)
 *   2. `Weather` (All 32 seasonal weather events visible by default: Event Name, Season, Traffic Impact, Recipe Effects)
 *   3. `Area Events` (All 34 guaranteed & RNG area events visible by default: Event Name, Active Hours, Traffic Impact, Occurrence)
 *   4. `VIPs` (All 55 VIPs with discovery mechanic `hasBeenDiscovered`, `"Discovered: X/55"` counter, Spawn Condition, Mechanical Bonus, or darkened silhouette `"???"` + `"Keep playing to discover this VIP."`)
 * - All 4 categories reuse the exact same Jetpack Compose `Card` UI aesthetic.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpeciesCodexSheetContent(
    discoveredSpecies: Set<MonsterGirlSpecies>,
    discoveredVips: Set<VIPType> = emptySet(),
    onClose: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(CodexCategory.STAFF_SPECIES) }
    var selectedOrigin by remember { mutableStateOf<MonsterOrigin?>(null) }

    val allSpecies = MonsterGirlSpecies.entries
    val filteredSpecies = remember(selectedOrigin, discoveredSpecies) {
        if (selectedOrigin == null) {
            allSpecies
        } else {
            allSpecies.filter { it in discoveredSpecies && it.origin == selectedOrigin }
        }
    }
    val discoveredSpeciesCount = discoveredSpecies.size
    val totalSpeciesCount = allSpecies.size

    val allWeatherEvents = WeatherEvent.entries
    val allAreaEvents = AreaEvent.entries
    val allVips = VIPType.entries
    val discoveredVipCount = discoveredVips.size
    val totalVipCount = allVips.size

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp)
            .testTag("species_codex_sheet")
    ) {
        // Header Row with Dynamic Category Subtitle / Discovery Counter
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Codex",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = when (selectedCategory) {
                        CodexCategory.STAFF_SPECIES ->
                            "Discovered Species: $discoveredSpeciesCount / $totalSpeciesCount • Hire new Monster Girls to unlock entries"
                        CodexCategory.WEATHER ->
                            "Seasonal Weather Catalog (${allWeatherEvents.size}/32 Visible) • Dynamic Traffic & Recipe Modifiers"
                        CodexCategory.AREA_EVENTS ->
                            "Guaranteed Holidays & RNG Area Events (${allAreaEvents.size}/${allAreaEvents.size} Visible)"
                        CodexCategory.VIPS ->
                            "Discovered: $discoveredVipCount/$totalVipCount"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF4CE0B3),
                    modifier = Modifier.testTag("codex_header_counter_text")
                )
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("close_codex_sheet_button")
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close Codex")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Milestone 17.4 Section 1 — Category Filter ScrollableTabRow (Staff/Species, Weather, Area Events, VIPs)
        ScrollableTabRow(
            selectedTabIndex = selectedCategory.ordinal,
            edgePadding = 0.dp,
            containerColor = Color(0xFF1A1624),
            contentColor = Color(0xFF4CE0B3),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .testTag("codex_category_tab_row")
        ) {
            CodexCategory.entries.forEach { category ->
                val isSelected = selectedCategory == category
                Tab(
                    selected = isSelected,
                    onClick = { selectedCategory = category },
                    text = {
                        Text(
                            text = when (category) {
                                CodexCategory.STAFF_SPECIES -> "Staff/Species ($discoveredSpeciesCount/$totalSpeciesCount)"
                                CodexCategory.WEATHER -> "Weather (${allWeatherEvents.size})"
                                CodexCategory.AREA_EVENTS -> "Area Events (${allAreaEvents.size})"
                                CodexCategory.VIPS -> "VIPs ($discoveredVipCount/$totalVipCount)"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (isSelected) Color(0xFF4CE0B3) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier.testTag("codex_tab_${category.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Category-Specific Sub-Header (Origin Filter Chips for Staff/Species, or Discovered Counter Banner for VIPs)
        if (selectedCategory == CodexCategory.STAFF_SPECIES) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = selectedOrigin == null,
                    onClick = { selectedOrigin = null },
                    label = {
                        Text(
                            text = "All ($totalSpeciesCount)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    modifier = Modifier.testTag("codex_filter_all")
                )
                MonsterOrigin.allOrigins.forEach { origin ->
                    val unlockedInOrigin = allSpecies.count { it.origin == origin && it in discoveredSpecies }
                    FilterChip(
                        selected = selectedOrigin == origin,
                        onClick = { selectedOrigin = origin },
                        label = {
                            Text(
                                text = "${origin.displayName} ($unlockedInOrigin/4)",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        modifier = Modifier.testTag("codex_filter_${origin.id}")
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        } else if (selectedCategory == CodexCategory.VIPS) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF221C30))
                    .border(1.dp, Color(0xFFFFD700).copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("codex_vip_discovered_banner")
            ) {
                Text(
                    text = "Discovered: $discoveredVipCount/$totalVipCount",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFFD700)
                )
                Text(
                    text = "Seasonal (12) • Area Event (12) • General (31)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Unified Card List reusing the exact Monster Girl Codex Card aesthetic across all 4 categories
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 32.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(440.dp)
                .testTag("codex_species_lazy_column")
        ) {
            when (selectedCategory) {
                CodexCategory.STAFF_SPECIES -> {
                    items(filteredSpecies, key = { "species_${it.name}" }) { species ->
                        val isDiscovered = species in discoveredSpecies
                        val accentColor = if (isDiscovered) {
                            Color(species.origin.badgeColorHex)
                        } else {
                            MaterialTheme.colorScheme.outline
                        }

                        UnifiedCodexEntryCard(
                            accentColor = accentColor,
                            isDiscovered = isDiscovered,
                            iconVector = if (isDiscovered) Icons.Default.Person else Icons.Default.Lock,
                            iconCaption = if (isDiscovered) "PORTRAIT" else "LOCKED",
                            iconContentDescription = if (isDiscovered) {
                                "${species.displayName} Portrait Placeholder"
                            } else {
                                "Undiscovered Monster Girl Silhouette"
                            },
                            titleText = if (isDiscovered) {
                                "#%02d %s".format(species.speciesNumber, species.displayName)
                            } else {
                                "#%02d ???".format(species.speciesNumber)
                            },
                            badgeText = if (isDiscovered) {
                                "${species.origin.displayName} • \$${species.baseHourlyWage}/hr"
                            } else {
                                "Origin: ???"
                            },
                            primaryLineText = if (isDiscovered) {
                                "Speed ${species.moveSpeedMultiplier}x  •  Carry ${species.carryCapacity}  •  Squeeze ${species.squeezePenaltyFactor}x  •  Reach ${species.interactionReachTiles}t"
                            } else {
                                "Stats: ???  •  Carry: ???  •  Affinity: ???"
                            },
                            secondaryLineText = if (isDiscovered) {
                                "Affinity: ${species.primaryAffinity}"
                            } else {
                                "Undiscovered Monster Girl — Hire this species via Online Applications or Walk-Ins to reveal her Origin, stats, and culinary affinities."
                            },
                            tertiaryLineText = if (isDiscovered) {
                                "Trait (${species.stressQuirkName}): ${species.stressQuirkEffect}"
                            } else {
                                null
                            },
                            tertiaryLineColor = Color(0xFF4CE0B3),
                            cardTestTag = "codex_entry_${species.speciesNumber}",
                            portraitTestTag = "codex_portrait_box_${species.speciesNumber}"
                        )
                    }
                }

                CodexCategory.WEATHER -> {
                    items(allWeatherEvents, key = { "weather_${it.name}" }) { weather ->
                        val seasonColor = when (weather.season) {
                            Season.SPRING -> Color(0xFF6FCF97)
                            Season.SUMMER -> Color(0xFFF2C94C)
                            Season.FALL -> Color(0xFFF2994A)
                            Season.WINTER -> Color(0xFF56CCF2)
                        }
                        val impactColor = when {
                            weather.trafficModifier > 0f -> Color(0xFF4CE0B3)
                            weather.trafficModifier < 0f -> Color(0xFFFF6B6B)
                            else -> Color(0xFFF4C44E)
                        }
                        UnifiedCodexEntryCard(
                            accentColor = seasonColor,
                            isDiscovered = true,
                            iconVector = Icons.Default.CalendarMonth,
                            iconCaption = weather.season.displayName.uppercase(),
                            iconContentDescription = "${weather.displayName} Weather Icon",
                            titleText = "#%02d %s".format(weather.eventNumber, weather.displayName),
                            badgeText = "Season: ${weather.season.displayName}",
                            primaryLineText = "Traffic Impact: ${weather.formattedModifierText} (${weather.directionArrow})",
                            secondaryLineText = "Recipe Effects: ${weather.recipeEffectsLabel}",
                            tertiaryLineText = "Duration: 1–4 Days (50% daily persistence • 3-day cooldown)",
                            tertiaryLineColor = impactColor,
                            cardTestTag = "codex_weather_entry_${weather.eventNumber}",
                            portraitTestTag = "codex_weather_icon_${weather.eventNumber}"
                        )
                    }
                }

                CodexCategory.AREA_EVENTS -> {
                    items(allAreaEvents, key = { "area_event_${it.name}" }) { areaEvent ->
                        val accentColor = when {
                            areaEvent.isStoreClosedHoliday -> Color(0xFFFF6B6B)
                            areaEvent.isGuaranteedCalendarEvent -> Color(0xFFFFD700)
                            areaEvent.trafficModifier > 0f -> Color(0xFF4CE0B3)
                            else -> Color(0xFFF2994A)
                        }
                        UnifiedCodexEntryCard(
                            accentColor = accentColor,
                            isDiscovered = true,
                            iconVector = Icons.Default.AutoAwesome,
                            iconCaption = if (areaEvent.isGuaranteedCalendarEvent) "HOLIDAY" else "RNG EVENT",
                            iconContentDescription = "${areaEvent.displayName} Area Event Icon",
                            titleText = "#%02d %s".format(areaEvent.eventNumber, areaEvent.displayName),
                            badgeText = areaEvent.occurrenceLabel,
                            primaryLineText = "Active Hours: ${areaEvent.activeHoursLabel}  •  Traffic Impact: ${areaEvent.formattedModifierText}",
                            secondaryLineText = "Occurrence: ${areaEvent.occurrenceLabel} (${if (areaEvent.isGuaranteedCalendarEvent) "100% Guaranteed Calendar Date" else "Weekly Friday RNG Pool"})",
                            tertiaryLineText = "Special Effect: ${areaEvent.specialEffectsLabel}",
                            tertiaryLineColor = accentColor,
                            cardTestTag = "codex_area_event_entry_${areaEvent.eventNumber}",
                            portraitTestTag = "codex_area_event_icon_${areaEvent.eventNumber}"
                        )
                    }
                }

                CodexCategory.VIPS -> {
                    items(allVips, key = { "vip_${it.name}" }) { vip ->
                        val hasBeenDiscovered = vip in discoveredVips
                        val accentColor = if (hasBeenDiscovered) {
                            Color(vip.outlineColorHex)
                        } else {
                            MaterialTheme.colorScheme.outline
                        }
                        UnifiedCodexEntryCard(
                            accentColor = accentColor,
                            isDiscovered = hasBeenDiscovered,
                            iconVector = if (hasBeenDiscovered) Icons.Default.Star else Icons.Default.Lock,
                            iconCaption = if (hasBeenDiscovered) "VIP #${vip.vipNumber}" else "???",
                            iconContentDescription = if (hasBeenDiscovered) {
                                "${vip.displayName} VIP Portrait"
                            } else {
                                "Undiscovered VIP Silhouette"
                            },
                            titleText = if (hasBeenDiscovered) {
                                "#%02d %s".format(vip.vipNumber, vip.displayName)
                            } else {
                                "???"
                            },
                            badgeText = if (hasBeenDiscovered) {
                                vip.spawnConditionLabel
                            } else {
                                "Locked VIP"
                            },
                            primaryLineText = if (hasBeenDiscovered) {
                                "Spawn Condition: ${vip.spawnConditionLabel}"
                            } else {
                                "Spawn Condition: ???"
                            },
                            secondaryLineText = if (hasBeenDiscovered) {
                                "Mechanical Bonus: ${vip.effectSummary}"
                            } else {
                                "Keep playing to discover this VIP."
                            },
                            tertiaryLineText = if (hasBeenDiscovered) {
                                "Category: ${vip.category.displayLabel}"
                            } else {
                                null
                            },
                            tertiaryLineColor = Color(0xFFFFD700),
                            cardTestTag = "codex_vip_entry_${vip.vipNumber}",
                            portraitTestTag = "codex_vip_icon_${vip.vipNumber}"
                        )
                    }
                }
            }
        }
    }
}

/**
 * Milestone 17.4 Section 2 — Reusable Codex Card Composable:
 * Preserves the exact Jetpack Compose Card UI aesthetic of the original Monster Girl Codex
 * (corner radius `16.dp`, border, surface colors, `72.dp x 80.dp` left icon/portrait box, and weighted right info column)
 * while swapping data fields dynamically per category.
 */
@Composable
private fun UnifiedCodexEntryCard(
    accentColor: Color,
    isDiscovered: Boolean,
    iconVector: androidx.compose.ui.graphics.vector.ImageVector,
    iconCaption: String,
    iconContentDescription: String,
    titleText: String,
    badgeText: String,
    primaryLineText: String,
    secondaryLineText: String,
    tertiaryLineText: String?,
    tertiaryLineColor: Color,
    cardTestTag: String,
    portraitTestTag: String
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isDiscovered) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            }
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = accentColor.copy(alpha = if (isDiscovered) 0.65f else 0.35f),
                shape = RoundedCornerShape(16.dp)
            )
            .testTag(cardTestTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Fixed-Width Character Portrait / Category Icon Box / Darkened Silhouette Placeholder
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(72.dp)
                    .height(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isDiscovered) {
                            accentColor.copy(alpha = 0.16f)
                        } else {
                            Color(0xFF121018)
                        }
                    )
                    .border(
                        width = 1.5.dp,
                        color = accentColor.copy(alpha = if (isDiscovered) 0.85f else 0.4f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .testTag(portraitTestTag)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = iconContentDescription,
                        tint = if (isDiscovered) accentColor else Color(0xFF6E6A7C),
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = iconCaption,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isDiscovered) accentColor else Color(0xFF6E6A7C),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Entry Details Column with weight(1f) for full horizontal expansion
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDiscovered) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(accentColor.copy(alpha = 0.18f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isDiscovered) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = primaryLineText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isDiscovered) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = secondaryLineText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDiscovered) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (!tertiaryLineText.isNullOrBlank()) {
                    Text(
                        text = tertiaryLineText,
                        style = MaterialTheme.typography.bodySmall,
                        color = tertiaryLineColor,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

/**
 * Milestone 14.87 Section 3 — Roster Draft UI (Codex Mirror):
 * Mirrors the exact SpeciesCodexSheetContent card structure (fixed-width 72.dp × 80.dp portrait/Origin box
 * + Column(modifier = Modifier.weight(1f))).
 */
@Composable
private fun StarterDraftOverlayDialog(
    pool: List<ApplicantCandidate>,
    selectedIds: Set<String>,
    onToggleCandidate: (String) -> Unit,
    onConfirmSelection: () -> Unit,
    onRerollPool: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.76f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
            .testTag("starter_draft_overlay")
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Founding Roster Draft (Pick 2 of 6)",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "Select 2 starting Monster Girls from this randomized pool of 6 (${selectedIds.size}/2 selected)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = onRerollPool,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("reroll_starter_pool_button")
                    ) {
                        Text(
                            text = "Re-Roll 6",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                ) {
                    items(pool, key = { it.candidateId }) { candidate ->
                        val isPicked = candidate.candidateId in selectedIds
                        CandidateCard(
                            candidate = candidate,
                            isPicked = isPicked,
                            onToggleCandidate = onToggleCandidate
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onConfirmSelection,
                    enabled = selectedIds.size == GridConstants.STARTER_DRAFT_PICK_COUNT,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("confirm_starter_draft_button")
                ) {
                    Text(
                        text = if (selectedIds.size == 2) {
                            "Deploy 2 Selected Monster Girls to Grid"
                        } else {
                            "Select ${2 - selectedIds.size} More Candidate(s) (${selectedIds.size}/2)"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiary,
                        maxLines = 2,
                        softWrap = true,
                        overflow = TextOverflow.Visible
                    )
                }
            }
        }
    }
}

/**
 * Milestone 15.3 Section 3 — Founding Roster Draft UI Polish (`CandidateCard`):
 * - Uses `verticalAlignment = Alignment.Top` on the main Row.
 * - Shrinks the Origin/Portrait Box down to `52.dp` (`Modifier.size(52.dp).align(Alignment.Top)`)
 *   and explicitly aligns it to the top-left corner.
 * - Uses `modifier = Modifier.weight(1f)` on the text Column with `softWrap = true` so stats and traits
 *   have maximum horizontal breathing room to wrap cleanly underneath.
 */
@Composable
private fun CandidateCard(
    candidate: ApplicantCandidate,
    isPicked: Boolean,
    onToggleCandidate: (String) -> Unit
) {
    val species = candidate.species
    val accentColor = Color(species.origin.badgeColorHex)
    val primaryRoleLabel = if (candidate.cookingSkill >= candidate.serviceSkill) {
        "COOK Specialist (Cook ${candidate.cookingSkill})"
    } else {
        "SERVE Specialist (Serve ${candidate.serviceSkill})"
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isPicked) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onToggleCandidate(candidate.candidateId) }
            .border(
                width = if (isPicked) 2.dp else 1.dp,
                color = if (isPicked) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    accentColor.copy(alpha = 0.65f)
                },
                shape = RoundedCornerShape(16.dp)
            )
            .testTag("starter_candidate_${candidate.candidateId}")
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Top-Left Compact Character Portrait & Origin Box (52.dp × 52.dp)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(52.dp)
                    .align(Alignment.Top)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = if (isPicked) 0.28f else 0.16f))
                    .border(
                        width = if (isPicked) 2.dp else 1.5.dp,
                        color = if (isPicked) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            accentColor.copy(alpha = 0.85f)
                        },
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 3.dp, vertical = 2.dp)
                    .testTag("starter_portrait_box_${candidate.candidateId}")
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "${candidate.name} (${species.displayName}) Portrait",
                        tint = if (isPicked) MaterialTheme.colorScheme.tertiary else accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = species.origin.displayName.uppercase(),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPicked) MaterialTheme.colorScheme.tertiary else accentColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = true,
                        overflow = TextOverflow.Visible
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Candidate Stats & Details Column with weight(1f) for full horizontal wrapping room
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "#%02d %s • %s".format(
                            species.speciesNumber,
                            candidate.name,
                            species.displayName
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        softWrap = true,
                        overflow = TextOverflow.Visible,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isPicked) {
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.22f)
                                } else {
                                    accentColor.copy(alpha = 0.18f)
                                }
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (isPicked) {
                                "✓ SELECTED • \$${candidate.requestedHourlyWage}/hr"
                            } else {
                                "${species.origin.displayName} • \$${candidate.requestedHourlyWage}/hr"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isPicked) MaterialTheme.colorScheme.tertiary else accentColor,
                            maxLines = 2,
                            softWrap = true,
                            overflow = TextOverflow.Visible
                        )
                    }
                }

                Text(
                    text = "Cook ${candidate.cookingSkill}  •  Serve ${candidate.serviceSkill}  •  Speed ${species.moveSpeedMultiplier}x  •  Carry ${species.carryCapacity}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    maxLines = 2,
                    softWrap = true,
                    overflow = TextOverflow.Visible,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "$primaryRoleLabel  •  Affinity: ${species.primaryAffinity}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    softWrap = true,
                    overflow = TextOverflow.Visible,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Species Buff: ${species.passiveSpeciesBuffLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    softWrap = true,
                    overflow = TextOverflow.Visible,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Milestone 8 Build Mode Shop Sheet:
 * Dynamically reads from [AssetRegistry], displaying registered items grouped by [FurnitureCategory]
 * (Tables, Appliances, Seating, Wall Decor, Floor Decor) with assigned cash prices and rotation preview.
 */
/**
 * Helper that builds the sorted list of all placed furniture & appliances on the grid
 * for Milestone 14.7 Section 1 — The "Placed Items" Directory (Entity Outliner).
 */
private fun buildPlacedEntityOutlinerList(uiState: IsometricViewportUiState): List<PlacedEntityOutlinerItem> {
    val items = mutableListOf<PlacedEntityOutlinerItem>()

    for (station in uiState.stations.values) {
        val entry = AssetRegistry.getEntryForStation(station, 0)
        val furnCategory = AssetRegistry.toFurnitureCategory(station.environmentAssetCategory)
        val displayName = entry.displayName.ifBlank { station.assetKey ?: station.id }
        val basePrice = AssetRegistry.allAssets[station.assetKey ?: entry.itemKey]?.price ?: 150
        val refund = (basePrice / 2).coerceAtLeast(25)
        items.add(
            PlacedEntityOutlinerItem(
                entityId = station.id,
                isStation = true,
                displayName = displayName,
                category = furnCategory,
                categoryLabel = furnCategory.displayLabel,
                assetKey = station.assetKey ?: entry.itemKey,
                tileX = station.anchorX,
                tileY = station.anchorY,
                gridWidth = station.gridWidth.coerceAtLeast(1),
                gridHeight = station.gridHeight.coerceAtLeast(1),
                direction = station.direction,
                refundValue = refund
            )
        )
    }

    for (prop in uiState.environmentProps) {
        val entry = AssetRegistry.getEntryForProp(prop)
        val furnCategory = AssetRegistry.toFurnitureCategory(prop.category)
        val displayName = entry.displayName.ifBlank { prop.assetKey ?: prop.id }
        val childTool = if (prop.isCounterProp) {
            uiState.environmentProps.firstOrNull {
                it.id != prop.id &&
                    it.category == EnvironmentAssetCategory.TabletopDecor &&
                    it.tileX == prop.tileX &&
                    it.tileY == prop.tileY
            }
        } else null
        val childLabel = childTool?.let {
            val childEntry = AssetRegistry.getEntryForProp(it)
            childEntry.displayName.ifBlank { it.assetKey ?: "Tool" }
        }
        val childRefund = childTool?.let {
            val childEntry = AssetRegistry.getEntryForProp(it)
            val childPrice = AssetRegistry.allAssets[it.assetKey ?: childEntry.itemKey]?.price ?: 80
            (childPrice / 2).coerceAtLeast(15)
        } ?: 0
        val basePrice = AssetRegistry.allAssets[prop.assetKey ?: entry.itemKey]?.price ?: 100
        val refund = (basePrice / 2).coerceAtLeast(20) + childRefund
        items.add(
            PlacedEntityOutlinerItem(
                entityId = prop.id,
                isStation = false,
                displayName = displayName,
                category = furnCategory,
                categoryLabel = furnCategory.displayLabel,
                assetKey = prop.assetKey ?: entry.itemKey,
                tileX = prop.tileX,
                tileY = prop.tileY,
                gridWidth = prop.gridWidth.coerceAtLeast(1),
                gridHeight = prop.gridHeight.coerceAtLeast(1),
                direction = prop.direction,
                refundValue = refund,
                attachedChildLabel = childLabel
            )
        )
    }

    return items.sortedWith(
        compareBy<PlacedEntityOutlinerItem> { it.category.ordinal }
            .thenBy { it.tileY }
            .thenBy { it.tileX }
            .thenBy { it.displayName }
    )
}

/**
 * Milestone 8 & 14.7 Build Mode Shop & "Placed Items" Directory (Entity Outliner) Sheet:
 * Includes a top-level tab switcher between:
 * 1. `SHOP_CATALOG`: Buy new Furniture, Appliances, Counters, Tabletop Tools, and Structures.
 * 2. `PLACED_ITEMS`: A scrolling `LazyColumn` of every furniture/appliance entity currently placed on the grid
 *    displaying Name, Category, and current Grid Coordinates `(X, Y)`. Tapping a row sets it as `selectedEntity`,
 *    highlights it on the grid, and opens the contextual Rotate / Move / Delete menu without touching the canvas.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BuildModeShopSheetContent(
    uiState: IsometricViewportUiState,
    onSelectTab: (BuildMenuTab) -> Unit,
    onSelectCategory: (FurnitureCategory) -> Unit,
    onBuyItem: (String) -> Unit,
    onSelectPlacedEntity: (String) -> Unit,
    onRotatePlacement: () -> Unit,
    onToggleZoneOverlay: () -> Unit = {},
    onCycleFloorTexture: () -> Unit = {},
    onClose: () -> Unit
) {
    val activeTab = uiState.buildPlacement.activeBuildTab
    val activeCategory = uiState.buildPlacement.selectedCategory
    val activeDirection = uiState.buildPlacement.pendingDirection
    val catalogItems = remember(activeCategory, uiState.restaurantArchetype, AssetRegistry.allAssets.size) {
        AssetRegistry.getShopCatalogByCategory(activeCategory, uiState.restaurantArchetype)
    }
    val placedEntities = remember(uiState.stations, uiState.environmentProps) {
        buildPlacedEntityOutlinerList(uiState)
    }
    val shopLazyListState = rememberLazyListState()
    var isCategoryHeaderCollapsed by remember(activeCategory) { mutableStateOf(false) }

    LaunchedEffect(activeCategory) {
        shopLazyListState.scrollToItem(0)
        isCategoryHeaderCollapsed = false
    }

    LaunchedEffect(
        shopLazyListState.firstVisibleItemIndex,
        shopLazyListState.firstVisibleItemScrollOffset
    ) {
        val idx = shopLazyListState.firstVisibleItemIndex
        val offset = shopLazyListState.firstVisibleItemScrollOffset
        if (!isCategoryHeaderCollapsed && (idx >= 1 || offset > 64)) {
            isCategoryHeaderCollapsed = true
        } else if (isCategoryHeaderCollapsed && idx == 0 && offset == 0 && !shopLazyListState.isScrollInProgress) {
            isCategoryHeaderCollapsed = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("build_mode_shop_sheet")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (activeTab == BuildMenuTab.PLACED_ITEMS) {
                        "Build Mode • Placed Items Directory"
                    } else {
                        "Build Mode • Furniture & Appliance Shop"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Balance: $${uiState.cashBalance} • Placed on Grid: ${placedEntities.size} Items",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF4CE0B3)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                // Milestone 15.2 Section 1 — Eye Icon Toggle for Zone Overlay inside Build Menu Sheet
                IconButton(
                    onClick = onToggleZoneOverlay,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (uiState.showZoneOverlay) Color(0xFF4CE0B3)
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .testTag("shop_toggle_zone_overlay_button")
                ) {
                    Icon(
                        imageVector = if (uiState.showZoneOverlay) {
                            Icons.Default.Visibility
                        } else {
                            Icons.Default.VisibilityOff
                        },
                        contentDescription = if (uiState.showZoneOverlay) {
                            "Hide Zone Overlay"
                        } else {
                            "Show Zone Overlay"
                        },
                        tint = if (uiState.showZoneOverlay) {
                            Color(0xFF10221C)
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
                Button(
                    onClick = onCycleFloorTexture,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("shop_cycle_floor_texture_button")
                ) {
                    val woodName = when (uiState.selectedFloorTextureResId) {
                        R.drawable.floor_wood_2 -> "Wood 2"
                        R.drawable.floor_wood_3 -> "Wood 3"
                        else -> "Wood 1"
                    }
                    Text(
                        text = woodName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                if (activeTab == BuildMenuTab.SHOP_CATALOG) {
                    Button(
                        onClick = onRotatePlacement,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("shop_rotate_preview_button")
                    ) {
                        Text(
                            text = "Facing: ${activeDirection.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                IconButton(onClick = onClose, modifier = Modifier.testTag("close_build_shop_button")) {
                    Icon(Icons.Default.Close, contentDescription = "Close Build Shop")
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Milestone 14.7 Top-Level Build Mode Tabs: "Shop Catalog" vs "Placed Items"
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = { onSelectTab(BuildMenuTab.SHOP_CATALOG) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeTab == BuildMenuTab.SHOP_CATALOG) {
                        Color(0xFF4CE0B3)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    contentColor = if (activeTab == BuildMenuTab.SHOP_CATALOG) {
                        Color(0xFF10221C)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("build_tab_shop_catalog")
            ) {
                Icon(Icons.Default.ShoppingCart, contentDescription = "Shop Catalog", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Shop Catalog",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = { onSelectTab(BuildMenuTab.PLACED_ITEMS) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeTab == BuildMenuTab.PLACED_ITEMS) {
                        Color(0xFFF4C44E)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    contentColor = if (activeTab == BuildMenuTab.PLACED_ITEMS) {
                        Color(0xFF221A08)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("build_tab_placed_items")
            ) {
                Icon(Icons.Default.List, contentDescription = "Placed Items", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Placed Items (${placedEntities.size})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (activeTab == BuildMenuTab.PLACED_ITEMS) {
            PlacedItemsDirectoryContent(
                placedEntities = placedEntities,
                selectedEntityId = uiState.buildPlacement.selectedEntityId,
                onSelectPlacedEntity = onSelectPlacedEntity
            )
        } else {
            if (isCategoryHeaderCollapsed) {
                // Milestone 15.7 Section 3 & 16.2 Section 4 — Consolidated Single-Line Category Bar without scroll jump
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { isCategoryHeaderCollapsed = false }
                        .border(1.dp, Color(0xFF4CE0B3), RoundedCornerShape(10.dp))
                        .testTag("consolidated_shop_category_header")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Category: ${activeCategory.displayLabel} (${catalogItems.size} items)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4CE0B3),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Tap to expand categories",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Expand Shop Categories",
                                tint = Color(0xFF4CE0B3),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            } else {
                // Milestone 8.6 Category Filter Tabs: APPLIANCE, SEATING, TABLE, WALL_DECOR, FLOOR_DECOR
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FurnitureCategory.shopFilterCategories.forEach { category ->
                        val count = AssetRegistry.getShopCatalogByCategory(category).size
                        FilterChip(
                            selected = activeCategory == category,
                            onClick = { onSelectCategory(category) },
                            label = {
                                Text(
                                    text = "${category.displayLabel} ($count)",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier.testTag("shop_category_tab_${category.name}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                val categoryRuleDescription = when (activeCategory) {
                    FurnitureCategory.STRUCTURE ->
                        "Structures (`wall01` Skinny Red Wall [matches exterior walls, blocks pathfinding], `door01` Passable Doorway [staff & patrons walk through])!"
                    FurnitureCategory.PREP ->
                        "Prep Appliances (`counter01..06` Prep Counters, `board01..04` Cutting Boards [PREP_CHOP], `grater` Cheese Grater [PREP_GRATE], `pestlemortar01` Pestle [PREP_CRUSH], Mixers & Blenders)!"
                    FurnitureCategory.COOKING ->
                        "Cooking Appliances (`cooker*` Stoves, `minigrill*` Fryers/Grills, `coffeemachine*` Espresso Machines [BREW], Microwaves, Hotplates & Kettles)!"
                    FurnitureCategory.STORAGE ->
                        "Storage Appliances (`fridge01..03` Fridges [Perishable/Cold], `cabinet*` Pantry Cabinets [Non-Perishable], `spicerack*` Spice Racks [Condiments])!"
                    FurnitureCategory.APPLIANCE ->
                        "Appliances: Fridges = STORAGE (FETCH), Counters (`counter01..06`) = Parent Counter Surface for Tabletop Tools, Stoves = COOK!"
                    FurnitureCategory.SEATING ->
                        "Chairs & Stools (`chair01..04`, `stool01..03`) • Valid seat ONLY when adjacent to a Table/Counter AND rotated to explicitly face it!"
                    FurnitureCategory.TABLE ->
                        "Dining Tables ONLY (`table01..04` are 2x1 [2 chairs], `table05..06` are 1x1 [1 chair]) • Block pathfinding across their footprint."
                    FurnitureCategory.TABLETOP_DECOR ->
                        "Tabletop Tools (`board01..04` Cutting Board = PREP_CHOP, `grater` Grater = PREP_GRATE, `pestlemortar01` Pestle = PREP_CRUSH, `coffeemachine*` Espresso = BREW) • Must be placed on a PREP Counter!"
                    FurnitureCategory.WALL_DECOR ->
                        "Wall Decor (`shelf*`, `spicerack*` = STORAGE Role; `cookerhood*`, `panrack*`) • Snaps exclusively to upper North/West wall boundaries!"
                    FurnitureCategory.FLOOR_DECOR ->
                        "Floor Decor (`cabinet*`, `keg01`, `rack01` = STORAGE Role; `wastebin01..02` Trash Bins) • Places on any unlocked floor tile."
                    FurnitureCategory.RECREATION ->
                        "Break Room Recreation (`break_couch01`, `break_coffee01`, `break_table01`, `break_snack01`) • Place in BREAK_ROOM zones for staff stamina recovery!"
                }
                Text(
                    text = categoryRuleDescription,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            LazyColumn(
                state = shopLazyListState,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .testTag("shop_items_lazy_column")
            ) {
                items(catalogItems, key = { it.first }) { (baseName, def) ->
                    val canAfford = uiState.cashBalance >= def.price
                    val resId = def.getDrawableResId(
                        direction = activeDirection,
                        rotationStep = uiState.buildPlacement.pendingRotationStep
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = if (canAfford) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.error.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .testTag("shop_item_card_$baseName")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.background)
                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                                ) {
                                    if (resId != 0) {
                                        Image(
                                            painter = painterResource(id = resId),
                                            contentDescription = def.displayName.ifBlank { baseName },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .padding(4.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = def.displayName.ifBlank { baseName },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    val roleSuffix = if (def.stationRole != StationRole.NONE) {
                                        " • Role: ${def.stationRole.displayLabel}"
                                    } else {
                                        ""
                                    }
                                    Text(
                                        text = "ID: $baseName • ${def.gridWidth}x${def.gridHeight} Tile(s) • ${def.category.displayLabel}$roleSuffix",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    val placementBadge = when (def.category) {
                                        FurnitureCategory.STRUCTURE ->
                                            if (baseName.startsWith("wall")) {
                                                "Skinny Red Wall (Matches Exterior Walls) • Blocks Pathfinding"
                                            } else {
                                                "Passable Room Doorway • Staff & Customers Walk Through"
                                            }
                                        FurnitureCategory.WALL_DECOR ->
                                            "Snaps to Upper Walls (North/West)$roleSuffix"
                                        FurnitureCategory.SEATING ->
                                            "Valid Patron Seat ONLY when rotated to face an adjacent Table/Counter"
                                        FurnitureCategory.TABLE ->
                                            if (def.gridWidth * def.gridHeight >= 2) {
                                                "2x1 Multi-Tile Table • Validates up to 2 Facing Chairs"
                                            } else {
                                                "1x1 Table • Validates 1 Facing Chair"
                                            }
                                        FurnitureCategory.TABLETOP_DECOR ->
                                            "Requires PREP Counter Tile • Moves & Rotates with Counter$roleSuffix"
                                        FurnitureCategory.FLOOR_DECOR ->
                                            "Floor Decor Prop$roleSuffix"
                                        FurnitureCategory.PREP,
                                        FurnitureCategory.COOKING,
                                        FurnitureCategory.STORAGE,
                                        FurnitureCategory.APPLIANCE ->
                                            "Blocks A* Pathfinding$roleSuffix"
                                        FurnitureCategory.RECREATION ->
                                            "Break Room Recreation Prop • Boosts Break Room Comfort"
                                    }
                                    Text(
                                        text = placementBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFF4C44E)
                                    )
                                }
                            }

                            Button(
                                onClick = { onBuyItem(baseName) },
                                enabled = canAfford,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF4CE0B3),
                                    contentColor = Color(0xFF10221C)
                                ),
                                modifier = Modifier.testTag("buy_item_button_$baseName")
                            ) {
                                Text(
                                    text = "Buy $${def.price}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Milestone 14.7 Section 1 — The "Placed Items" Directory (Entity Outliner):
 * - Generates a scrolling list (`LazyColumn`) of every furniture/appliance entity currently placed on the grid.
 * - Each row displays the item's **Name**, **Category**, and **Current Grid Coordinates (`X, Y`)**.
 * - Tapping an item in this list automatically sets it as `selectedEntity`, highlighting it on the grid
 *   and opening the standard contextual menu to Rotate, Move, or Delete it without touching the canvas directly.
 */
@Composable
private fun PlacedItemsDirectoryContent(
    placedEntities: List<PlacedEntityOutlinerItem>,
    selectedEntityId: String?,
    onSelectPlacedEntity: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Tap any placed item below to select & highlight it on the grid and open its Rotate / Move / Delete menu:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(390.dp)
                .testTag("placed_items_lazy_column")
        ) {
            items(placedEntities, key = { it.entityId }) { item ->
                val isSelected = item.entityId == selectedEntityId
                val childNote = item.attachedChildLabel?.let { " + Bound Tool [$it]" } ?: ""
                val footprintTag = if (item.gridWidth > 1 || item.gridHeight > 1) {
                    " (${item.gridWidth}×${item.gridHeight})"
                } else {
                    ""
                }
                val assetDef = AssetRegistry.allAssets[item.assetKey]
                val spriteResId = assetDef?.getDrawableResId(item.direction) ?: 0
                val facingRotationDegrees = when (item.direction) {
                    IsoDirection.SW -> 0f
                    IsoDirection.NW -> 90f
                    IsoDirection.NE -> 180f
                    IsoDirection.SE -> 270f
                }

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) {
                            Color(0xFF4CE0B3).copy(alpha = 0.20f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectPlacedEntity(item.entityId) }
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) Color(0xFF4CE0B3) else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .testTag("placed_item_row_${item.entityId}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        // Milestone 14.85 Section 5 — Directory Thumbnail rendering entity's sprite with graphicsLayer rotationZ
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.background)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                                .testTag("placed_item_thumbnail_${item.entityId}")
                        ) {
                            if (spriteResId != 0) {
                                Image(
                                    painter = painterResource(id = spriteResId),
                                    contentDescription = "${item.displayName} (${item.direction.name})",
                                    modifier = Modifier
                                        .size(44.dp)
                                        .padding(4.dp)
                                        .graphicsLayer {
                                            rotationZ = facingRotationDegrees
                                        }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${item.displayName}$footprintTag$childNote",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Category: ${item.categoryLabel}  •  Grid Coord: (${item.tileX}, ${item.tileY})  •  Facing: ${item.direction.name}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFF4C44E),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) Color(0xFF4CE0B3) else MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isSelected) "SELECTED" else "Select (${item.tileX},${item.tileY})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color(0xFF10221C) else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Milestone 10, 14.8 & 14.9: The End-of-Day Shift Summary & Wage Economy
 * - Triggered ONLY when 1) clock >= 22:00, 2) 0 customers on grid, and 3) TaskBlackboard is completely empty.
 */
@Composable
private fun ShiftSummaryOverlayDialog(
    uiState: IsometricViewportUiState,
    onStartNextDayShift: () -> Unit
) {
    val shift = uiState.shiftCycle
    val isSundayWeeklyReport = shift.isWeeklyReportTriggered || shift.isSunday
    val nextDayNumber = shift.currentDay + 1
    val nextDayOfWeek = DayOfWeekCalendar.fromDayNumber(nextDayNumber)
    val isCashNegative = uiState.cashBalance < 0
    val cashBalanceColor = if (isCashNegative) Color(0xFFEF5350) else Color(0xFF4CE0B3)
    val repDeltaText = "%+.2f ★".format(shift.shiftReputationGained)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .padding(20.dp)
            .testTag("shift_summary_overlay")
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 2.dp,
                    color = if (isSundayWeeklyReport) Color(0xFFEF5350) else Color(0xFFF4C44E),
                    shape = RoundedCornerShape(22.dp)
                )
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp)
            ) {
                if (isSundayWeeklyReport) {
                    val weeklyRev = shift.weeklyReportRevenue
                    val weeklyPayroll = shift.weeklyReportPayroll
                    val weeklyTaxes = shift.weeklyReportTaxes
                    val totalSundayDeduction = weeklyPayroll + weeklyTaxes
                    val weeklyNet = shift.weeklyReportNetProfit
                    val isWeeklyNetNegative = weeklyNet < 0
                    val weeklyNetColor = if (isWeeklyNetNegative) Color(0xFFEF5350) else Color(0xFF4CE0B3)
                    val weeklyNetText = if (isWeeklyNetNegative) "-$${abs(weeklyNet)}" else "+$$weeklyNet"

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFEF5350).copy(alpha = 0.22f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("weekly_financial_report_badge")
                    ) {
                        Text(
                            text = "SUNDAY NIGHT RESOLUTION • WEEKLY FINANCIAL REPORT",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFEF5350),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Weekly Financial Report (${shift.hudDayBannerText})",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false
                    )

                    Text(
                        text = "End of Week Settlement: All accrued Mon–Sun payroll & taxes deducted from bank!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Itemized Weekly Ledger: Total Weekly Revenue, Total Payroll, Total Taxes
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, Color(0xFFF4C44E).copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                            .padding(14.dp)
                            .testTag("weekly_financial_report_ledger")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Total Weekly Revenue (Mon–Sun)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "+$$weeklyRev",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4CE0B3),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.testTag("weekly_report_total_revenue")
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Total Payroll (Deducted Now)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = "Includes Sunday Wages (-$${shift.totalWagesPaid})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "-$$weeklyPayroll",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFEF5350),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.testTag("weekly_report_total_payroll")
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Total Taxes (Deducted Now)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = "15% Gross Revenue Tax + 8% Employer Payroll Tax",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "-$$weeklyTaxes",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFEF5350),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.testTag("weekly_report_total_taxes")
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        )

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Sunday Night Lump-Sum Deduction",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFEF5350),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "-$$totalSundayDeduction",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFEF5350),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Bottom Row: Weekly Net Profit & Updated Bank Account Balance (Red if < $0)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.5.dp, weeklyNetColor, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                                .testTag("shift_summary_net_profit")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "WEEKLY NET PROFIT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = weeklyNetText,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = weeklyNetColor,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = "Sunday Rep: $repDeltaText",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFF4C44E),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.5.dp, cashBalanceColor, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                                .testTag("weekly_report_bank_balance")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "BANK ACCOUNT BALANCE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = uiState.formattedCashBalance,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = cashBalanceColor,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = if (isCashNegative) {
                                        "OVERDRAWN (Negative Balance)"
                                    } else {
                                        "Accruals Reset to $0 for Mon"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = cashBalanceColor,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                } else {
                    val grossRevenue = shift.grossRevenue
                    val totalWages = shift.totalWagesPaid
                    val dailyTaxes = shift.dailyAccruedTaxes

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFBB6BD9).copy(alpha = 0.22f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "22:00 CLOSING BELL • DAILY SHIFT SUMMARY (MON–SAT ACCRUAL)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFBB6BD9),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${shift.hudDayBannerText} Shift Complete",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false
                    )

                    Text(
                        text = if (shift.autoResolvedSummary.isNotBlank()) {
                            "Shift skipped to 22:00 closing bell with simulated customer earnings!"
                        } else {
                            "Daily wages and taxes accrued as Pending for Sunday Night settlement."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )

                    if (shift.autoResolvedSummary.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF56CCF2).copy(alpha = 0.16f))
                                .border(1.dp, Color(0xFF56CCF2), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("shift_summary_auto_resolved_banner")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "AUTO-RESOLVED SHIFT SUMMARY",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF56CCF2),
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = shift.autoResolvedSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Top Row: Gross Revenue vs Pending Daily Wages & Pending Daily Taxes
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, Color(0xFF4CE0B3), RoundedCornerShape(12.dp))
                                .padding(10.dp)
                                .testTag("shift_summary_gross_revenue")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "GROSS REVENUE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = "+$$grossRevenue",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4CE0B3),
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = "${shift.shiftCustomersServed} Served",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, Color(0xFFF4C44E), RoundedCornerShape(12.dp))
                                .padding(10.dp)
                                .testTag("shift_summary_total_wages")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "WAGES (PENDING)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = "$$totalWages",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF4C44E),
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = "Pending (${shift.shiftHoursWorked}h)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFF4C44E),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, Color(0xFFF2994A), RoundedCornerShape(12.dp))
                                .padding(10.dp)
                                .testTag("shift_summary_daily_taxes")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "TAXES (PENDING)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = "$$dailyTaxes",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF2994A),
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = "15% Rev + 8% Pay",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFF2994A),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Cumulative Weekly Accrual Banner (Pending Payroll & Accrued Taxes due Sunday Night)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                            .border(1.dp, Color(0xFFF4C44E).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                            .testTag("shift_summary_weekly_accrual_box")
                    ) {
                        Text(
                            text = "WEEKLY ACCRUED OBLIGATIONS (DUE SUNDAY NIGHT)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF4C44E),
                            maxLines = 1,
                            softWrap = false
                        )
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Pending Weekly Payroll:",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "$${shift.pendingPayroll} (Pending)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF4C44E),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Accrued Weekly Taxes (15% Rev + 8% Payroll):",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "$${shift.accruedTaxes} (Pending)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF2994A),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Staff Roster Wage Breakdown
                    if (shift.staffWageBreakdown.isNotEmpty()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(10.dp)
                                .testTag("shift_summary_wage_breakdown")
                        ) {
                            Text(
                                text = "DAILY STAFF PAYROLL ACCRUAL (PENDING)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF4C44E),
                                maxLines = 1,
                                softWrap = false
                            )
                            shift.staffWageBreakdown.forEach { line ->
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${line.name} (${line.speciesName})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "$${line.expectedWage}/hr × ${line.hoursWorked}h = $${line.totalWage} (Pending)",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF4C44E),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Bottom Row: Current Bank Balance & Reputation Delta
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.5.dp, cashBalanceColor, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                                .testTag("shift_summary_net_profit")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "CURRENT CASH BALANCE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = uiState.formattedCashBalance,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = cashBalanceColor,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = "No Daily Wage Deduction",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, Color(0xFFF4C44E), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                                .testTag("shift_summary_reputation_gained")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "REPUTATION DELTA",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = repDeltaText,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF4C44E),
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = "Rating: ★ ${"%.2f".format(uiState.reputationStars)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onStartNextDayShift,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CE0B3),
                        contentColor = Color(0xFF10221C)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_next_day_shift_button")
                ) {
                    Text(
                        text = "Start Next Day (${nextDayOfWeek.displayName}, Day $nextDayNumber • 06:00)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF10221C),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

/**
 * Milestone 13 Physical Supply Crate Renderer (`CrateEntity` on `LOADING_DOCK`):
 * Renders an isometric 3D wooden supply crate with ingredient color-coding (`Meat` vs `Produce`)
 * and floating `[CRATE: MEAT +25]` / `[CRATE: PRODUCE +25]` label.
 */
private fun DrawScope.drawSupplyCrateEntity(
    crate: CrateEntity,
    tileCenter: Offset,
    tileWidthPx: Float,
    zoom: Float,
    badgePaint: Paint
): Rect {
    val crateW = tileWidthPx * 0.56f
    val crateH = crateW * 0.82f
    val halfW = crateW * 0.5f
    val quarterH = crateH * 0.28f
    val bodyH = crateH * 0.58f

    val baseBottomY = tileCenter.y + 6f * zoom
    val topCenterY = baseBottomY - bodyH

    val topDiamond = Path().apply {
        moveTo(tileCenter.x, topCenterY - quarterH)
        lineTo(tileCenter.x + halfW, topCenterY)
        lineTo(tileCenter.x, topCenterY + quarterH)
        lineTo(tileCenter.x - halfW, topCenterY)
        close()
    }
    val leftFace = Path().apply {
        moveTo(tileCenter.x - halfW, topCenterY)
        lineTo(tileCenter.x, topCenterY + quarterH)
        lineTo(tileCenter.x, baseBottomY + quarterH * 0.5f)
        lineTo(tileCenter.x - halfW, baseBottomY - quarterH * 0.5f)
        close()
    }
    val rightFace = Path().apply {
        moveTo(tileCenter.x, topCenterY + quarterH)
        lineTo(tileCenter.x + halfW, topCenterY)
        lineTo(tileCenter.x + halfW, baseBottomY - quarterH * 0.5f)
        lineTo(tileCenter.x, baseBottomY + quarterH * 0.5f)
        close()
    }

    val crateTint = Color(crate.ingredientType.badgeColorHex)
    drawPath(path = leftFace, color = Color(0xFF8D5B34), style = Fill)
    drawPath(path = rightFace, color = Color(0xFF6E4423), style = Fill)
    drawPath(path = topDiamond, color = Color(0xFFB37846), style = Fill)

    // Ingredient band stripe across the top of the crate
    drawCircle(
        color = crateTint,
        radius = (5.5f * zoom).coerceAtLeast(3f),
        center = Offset(tileCenter.x, topCenterY)
    )
    drawPath(
        path = topDiamond,
        color = crateTint.copy(alpha = 0.90f),
        style = Stroke(width = (1.8f * zoom).coerceAtLeast(1f))
    )

    if (zoom >= 0.55f) {
        badgePaint.textSize = (8.8f * zoom).coerceIn(7.5f, 13f)
        badgePaint.color = if (crate.ingredientType == SupplyIngredientType.MEAT) {
            android.graphics.Color.rgb(255, 138, 128)
        } else {
            android.graphics.Color.rgb(105, 240, 174)
        }
        val crateTitle = crate.crateLabel.ifBlank {
            "${crate.ingredientType.displayName.uppercase()} +${crate.quantity}"
        }
        drawContext.canvas.nativeCanvas.drawText(
            "📦 $crateTitle",
            tileCenter.x,
            topCenterY - quarterH - (5f * zoom),
            badgePaint
        )
    }

    return Rect(
        left = tileCenter.x - halfW,
        top = topCenterY - quarterH,
        right = tileCenter.x + halfW,
        bottom = baseBottomY + quarterH * 0.5f
    )
}

/**
 * Milestone 12 & 14.9 HR Dashboard Overlay Modal:
 * - Displays hired staff (`uiState.foundingStaff`) with Stamina, Morale, and Role selector.
 * - Includes the Milestone 14.9 "Online Applications" list where the player can review
 *   candidates and open the Hiring Negotiation (`ReviewApplicationDialog`) popup.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HrDashboardModalDialog(
    uiState: IsometricViewportUiState,
    onSetStaffRole: (String, StaffRole) -> Unit,
    onReviewApplicant: (String) -> Unit = {},
    onRejectApplicant: (String) -> Unit = {},
    onApproveTimeOffRequest: (String) -> Unit = {},
    onDenyTimeOffRequest: (String) -> Unit = {},
    onTerminateStaff: (String) -> Unit = {},
    onOpenScheduleMaker: () -> Unit = {},
    onClose: () -> Unit
) {
    val activeRoster = remember(uiState.foundingStaff) {
        uiState.foundingStaff.filter { !it.isTerminatedWalkingOff }
    }
    val allTimeOffRequests = remember(uiState.timeOffRequests, uiState.hiringPipeline.timeOffRequests) {
        uiState.timeOffRequests.ifEmpty { uiState.hiringPipeline.timeOffRequests }
    }
    val pendingTimeOffCount = remember(allTimeOffRequests) {
        allTimeOffRequests.count { it.status == TimeOffRequestStatus.PENDING }
    }

    var selectedHrTab by remember {
        mutableIntStateOf(
            when {
                uiState.hiringPipeline.onlineApplications.isNotEmpty() -> 1
                pendingTimeOffCount > 0 -> 3
                else -> 0
            }
        )
    }
    var pendingTerminationStaff by remember { mutableStateOf<StaffGridToken?>(null) }

    // Milestone 15.4 Section 4 — Termination Confirmation AlertDialog
    pendingTerminationStaff?.let { staffToFire ->
        AlertDialog(
            onDismissRequest = { pendingTerminationStaff = null },
            title = {
                Text(
                    text = "Terminate Employment",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF5252)
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to fire ${staffToFire.name}? This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    softWrap = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onTerminateStaff(staffToFire.id)
                        pendingTerminationStaff = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD32F2F),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_terminate_staff_button_${staffToFire.id}")
                ) {
                    Text(
                        text = "Fire ${staffToFire.name}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingTerminationStaff = null },
                    modifier = Modifier.testTag("cancel_terminate_staff_button")
                ) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC0E0B14))
            .padding(horizontal = 16.dp, vertical = 24.dp)
            .testTag("hr_dashboard_modal_overlay")
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, Color(0xFF56CCF2), RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "MONSTER GIRL HR & RECRUITMENT",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF56CCF2)
                        )
                        Text(
                            text = "Manage Staff Roster, Online Apps, Schedules, Time-Off (PTO) & Terminations",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            softWrap = true,
                            maxLines = 2
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_hr_dashboard_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close HR Dashboard",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Milestone 15.4 Section 3 — Horizontally Scrollable HR Dashboard Tabs:
                // Roster | Online Apps | Scheduling | Time-Off
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .testTag("hr_dashboard_tabs_scroll_row")
                ) {
                    Button(
                        onClick = { selectedHrTab = 0 },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedHrTab == 0) {
                                Color(0xFF56CCF2)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = if (selectedHrTab == 0) {
                                Color(0xFF0E1B24)
                            } else {
                                Color(0xFF56CCF2)
                            }
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("hr_roster_tab_button")
                    ) {
                        Text(
                            text = "Roster (${activeRoster.size})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Button(
                        onClick = { selectedHrTab = 1 },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedHrTab == 1) {
                                Color(0xFF4CE0B3)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = if (selectedHrTab == 1) {
                                Color(0xFF10221C)
                            } else {
                                Color(0xFF4CE0B3)
                            }
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("hr_online_applications_tab_button")
                    ) {
                        Text(
                            text = "Online Apps (${uiState.hiringPipeline.onlineApplications.size})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Button(
                        onClick = {
                            selectedHrTab = 2
                            onOpenScheduleMaker()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedHrTab == 2) {
                                Color(0xFFBB6BD9)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = if (selectedHrTab == 2) {
                                Color(0xFF1A0E24)
                            } else {
                                Color(0xFFBB6BD9)
                            }
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("hr_scheduling_tab_button")
                    ) {
                        Text(
                            text = "Scheduling",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Button(
                        onClick = { selectedHrTab = 3 },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedHrTab == 3) {
                                Color(0xFFF4C44E)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = if (selectedHrTab == 3) {
                                Color(0xFF241B08)
                            } else {
                                Color(0xFFF4C44E)
                            }
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("hr_time_off_tab_button")
                    ) {
                        val badgeSuffix = if (pendingTimeOffCount > 0) " ($pendingTimeOffCount)" else ""
                        Text(
                            text = "Time-Off$badgeSuffix",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                when (selectedHrTab) {
                    1 -> {
                        // Milestone 14.9 Section 2: "Online Applications" list inside the HR Menu
                        Text(
                            text = "ONLINE APPLICATIONS (${uiState.hiringPipeline.onlineApplications.size})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4CE0B3)
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        if (uiState.hiringPipeline.onlineApplications.isEmpty()) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(320.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                    .padding(16.dp)
                                    .testTag("hr_online_applications_empty")
                            ) {
                                Text(
                                    text = "No pending Online Applications right now.\nNew applicants periodically apply online or walk up to the restaurant entrance with an '!' above their head.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    softWrap = true
                                )
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(320.dp)
                                    .testTag("hr_online_applications_list")
                            ) {
                                items(
                                    uiState.hiringPipeline.onlineApplications,
                                    key = { it.candidateId }
                                ) { candidate ->
                                    val species = candidate.species
                                    val accentColor = Color(species.origin.badgeColorHex)
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, accentColor.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                                            .testTag("online_applicant_row_${candidate.candidateId}")
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "${candidate.name} • ${species.displayName}",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        softWrap = true,
                                                        maxLines = 2
                                                    )
                                                    Text(
                                                        text = "Origin: ${species.origin.displayName} • Requested Wage: $${candidate.requestedHourlyWage}/hr",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = accentColor,
                                                        softWrap = true,
                                                        maxLines = 2
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color(0xFF4CE0B3).copy(alpha = 0.20f))
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = "ONLINE",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF4CE0B3)
                                                    )
                                                }
                                            }

                                            Text(
                                                text = "Cook ${candidate.cookingSkill} • Serve ${candidate.serviceSkill} • Speed ${species.moveSpeedMultiplier}x • Buff: ${species.passiveSpeciesBuffLabel}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                softWrap = true,
                                                maxLines = 2
                                            )

                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Button(
                                                    onClick = { onReviewApplicant(candidate.candidateId) },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = Color(0xFF4CE0B3),
                                                        contentColor = Color(0xFF10221C)
                                                    ),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("review_online_applicant_${candidate.candidateId}")
                                                ) {
                                                    Text(
                                                        text = "Review Application ($${candidate.requestedHourlyWage}/hr)",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        softWrap = true,
                                                        maxLines = 2
                                                    )
                                                }
                                                Button(
                                                    onClick = { onRejectApplicant(candidate.candidateId) },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = MaterialTheme.colorScheme.error,
                                                        contentColor = MaterialTheme.colorScheme.onError
                                                    ),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                    modifier = Modifier.testTag("reject_online_applicant_${candidate.candidateId}")
                                                ) {
                                                    Text(
                                                        text = "Dismiss",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        // Milestone 15.4 Section 3 — Time-Off (PTO & Unpaid Leave) Tab
                        TimeOffRequestsTabContent(
                            requests = allTimeOffRequests,
                            roster = activeRoster,
                            onApproveRequest = onApproveTimeOffRequest,
                            onDenyRequest = onDenyTimeOffRequest
                        )
                    }

                    else -> {
                        // Roster Inspection & Termination Tab
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(340.dp)
                                .testTag("hr_roster_list")
                        ) {
                            items(activeRoster, key = { it.id }) { staff ->
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f)
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            1.dp,
                                            Color(staff.role.badgeColorHex).copy(alpha = 0.65f),
                                            RoundedCornerShape(14.dp)
                                        )
                                        .testTag("hr_staff_card_${staff.id}")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${staff.name} • ${staff.species.displayName}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    softWrap = true,
                                                    maxLines = 2
                                                )
                                                val ptoFormatted = "%.1fh".format(staff.accruedPtoHours)
                                                Text(
                                                    text = "Cook ${staff.cookingSkill} • Serve ${staff.serviceSkill} • Wage $${staff.expectedWage}/hr • PTO: $ptoFormatted • State: ${staff.aiState.name}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    softWrap = true,
                                                    maxLines = 2
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(staff.role.badgeColorHex).copy(alpha = 0.22f))
                                                    .border(1.dp, Color(staff.role.badgeColorHex), RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = staff.role.displayLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(staff.role.badgeColorHex)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Morale Bar & Species Buff
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                val moraleColor = when {
                                                    staff.morale >= 50f -> Color(0xFF56CCF2)
                                                    staff.morale >= 15f -> Color(0xFFF4C44E)
                                                    else -> Color(0xFFFF5252)
                                                }
                                                Text(
                                                    text = "Morale: ${staff.moralePercent}%  •  ${staff.species.passiveSpeciesBuffLabel}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = moraleColor
                                                )
                                                Spacer(modifier = Modifier.height(3.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(7.dp)
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(Color(0xFF1E1926))
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth((staff.morale / 100f).coerceIn(0f, 1f))
                                                            .height(7.dp)
                                                            .background(moraleColor)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Instant Role Dropdown / Toggle Row (FOH_SERVER, BOH_COOK, HAULER, ANY)
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            StaffRole.entries.forEach { roleOption ->
                                                val isSelectedRole = staff.role == roleOption
                                                FilterChip(
                                                    selected = isSelectedRole,
                                                    onClick = { onSetStaffRole(staff.id, roleOption) },
                                                    label = {
                                                        Text(
                                                            text = roleOption.name,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = if (isSelectedRole) FontWeight.Bold else FontWeight.Normal
                                                        )
                                                    },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = Color(roleOption.badgeColorHex).copy(alpha = 0.26f),
                                                        selectedLabelColor = Color(roleOption.badgeColorHex)
                                                    ),
                                                    modifier = Modifier.testTag("hr_role_chip_${staff.id}_${roleOption.name}")
                                                )
                                            }
                                        }

                                        // Milestone 15.4 Section 4 — Prominent Red "Terminate Employment" Button at bottom of Roster Inspection Card
                                        if (!staff.isOwner) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Button(
                                                onClick = { pendingTerminationStaff = staff },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFFD32F2F),
                                                    contentColor = Color.White
                                                ),
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("terminate_employment_button_${staff.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Terminate Employment",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Terminate Employment",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    softWrap = true,
                                                    maxLines = 2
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
        }
    }
}

/**
 * Milestone 15.4 Section 3 — Time-Off (PTO & Unpaid Leave) Tab UI:
 * - Displays each [TimeOffRequest] in a modern, rounded [Card].
 * - Shows Staff Name, Date (`requestDate`), and a `"PAID"` or `"UNPAID"` badge.
 * - Includes green `"Approve"` and red `"Deny"` buttons (`softWrap = true`, `maxLines = 2`).
 * - Approving inserts a `"DAY OFF"` into the staff member's schedule and deducts `8f` hours from `accruedPtoHours` if paid.
 */
@Composable
private fun TimeOffRequestsTabContent(
    requests: List<TimeOffRequest>,
    roster: List<StaffGridToken>,
    onApproveRequest: (String) -> Unit,
    onDenyRequest: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp)
            .testTag("hr_time_off_tab_content")
    ) {
        Text(
            text = "STAFF TIME-OFF & PTO REQUESTS (${requests.size})",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFF4C44E),
            softWrap = true,
            maxLines = 2
        )
        Text(
            text = "Accrual: +0.05h PTO per hour worked (settled Sunday midnight). Approving a PAID request deducts 8.0h PTO and assigns a DAY OFF.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            softWrap = true,
            maxLines = 2
        )

        if (requests.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(16.dp)
                    .testTag("hr_time_off_requests_empty")
            ) {
                Text(
                    text = "No Time-Off Requests submitted yet.\nEach day at 08:00, active staff have a 5% chance to request a day off 7–28 days in advance.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    softWrap = true,
                    maxLines = 3
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("hr_time_off_requests_list")
            ) {
                items(requests, key = { it.id }) { request ->
                    val staffMember = roster.firstOrNull { it.id == request.staffId }
                    val ptoBalanceText = staffMember?.let { "%.1fh accrued".format(it.accruedPtoHours) } ?: "0.0h accrued"
                    val isPaidBadgeColor = if (request.isPaid) Color(0xFF4CE0B3) else Color(0xFFF4C44E)

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                isPaidBadgeColor.copy(alpha = 0.65f),
                                RoundedCornerShape(14.dp)
                            )
                            .testTag("time_off_request_card_${request.id}")
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = request.staffName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        softWrap = true,
                                        maxLines = 2
                                    )
                                    Text(
                                        text = "Requested Date: ${request.requestDate} (${request.targetDayOfWeek.displayName}) • Balance: $ptoBalanceText",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        softWrap = true,
                                        maxLines = 2
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(isPaidBadgeColor.copy(alpha = 0.22f))
                                        .border(1.dp, isPaidBadgeColor, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (request.isPaid) "PAID" else "UNPAID",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = isPaidBadgeColor,
                                        softWrap = true,
                                        maxLines = 2
                                    )
                                }
                            }

                            if (request.status == TimeOffRequestStatus.PENDING) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Button(
                                        onClick = { onApproveRequest(request.id) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF2E7D32),
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("approve_time_off_button_${request.id}")
                                    ) {
                                        Text(
                                            text = "Approve",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            softWrap = true,
                                            maxLines = 2
                                        )
                                    }
                                    Button(
                                        onClick = { onDenyRequest(request.id) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFC62828),
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("deny_time_off_button_${request.id}")
                                    ) {
                                        Text(
                                            text = "Deny",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            softWrap = true,
                                            maxLines = 2
                                        )
                                    }
                                }
                            } else {
                                val statusColor = if (request.status == TimeOffRequestStatus.APPROVED) {
                                    Color(0xFF4CE0B3)
                                } else {
                                    Color(0xFFFF5252)
                                }
                                Text(
                                    text = "Status: ${request.status.displayLabel.uppercase()}" +
                                        if (request.status == TimeOffRequestStatus.APPROVED) {
                                            " • ${request.targetDayOfWeek.displayName} set to DAY OFF"
                                        } else {
                                            ""
                                        },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor,
                                    softWrap = true,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Milestone 14.9 Section 4 — Custom Wage Setting & Hiring UI ("Review Application" Popup):
 * - Opened when reviewing any applicant (Walk-In tapped on the isometric grid or Online from the HR Menu).
 * - Shows stats, origin, and `requestedHourlyWage`.
 * - Provides a custom wage input field (`OutlinedTextField`) + slider + `-/+` adjusters for `offeredWage`.
 * - Lets the player assign the hired applicant as `BOH_COOK` or `FOH_SERVER`.
 * - Evaluates the offer when tapping "Offer Job":
 *   - `offeredWage >= candidate.requestedHourlyWage` -> 100% acceptance.
 *   - `offeredWage < candidate.requestedHourlyWage` -> heavily weighted RNG chance to decline and walk away insulted.
 */
@Composable
private fun ReviewApplicationDialog(
    candidate: ApplicantCandidate,
    onOfferJob: (Int, StaffRole) -> Unit,
    onReject: () -> Unit,
    onDismiss: () -> Unit
) {
    val species = candidate.species
    val accentColor = Color(species.origin.badgeColorHex)
    var offeredWageText by remember(candidate.candidateId) {
        mutableStateOf(candidate.requestedHourlyWage.toString())
    }
    val parsedOfferedWage = offeredWageText.toIntOrNull()?.coerceIn(1, 200) ?: candidate.requestedHourlyWage
    var selectedRole by remember(candidate.candidateId) {
        mutableStateOf(
            if (candidate.preferredRole == StaffRole.BOH_COOK || candidate.preferredRole == StaffRole.FOH_SERVER) {
                candidate.preferredRole
            } else if (candidate.cookingSkill >= candidate.serviceSkill) {
                StaffRole.BOH_COOK
            } else {
                StaffRole.FOH_SERVER
            }
        )
    }

    val isMeetingRequestedWage = parsedOfferedWage >= candidate.requestedHourlyWage
    val acceptancePreviewLabel = if (isMeetingRequestedWage) {
        "Guaranteed 100% Acceptance (Meets or exceeds $${candidate.requestedHourlyWage}/hr request)"
    } else {
        val wageRatio = parsedOfferedWage.toFloat() / candidate.requestedHourlyWage.coerceAtLeast(1).toFloat()
        val estAcceptPct = ((wageRatio * wageRatio * 0.35f) * 100f).toInt().coerceIn(5, 35)
        "Lowball Warning (~$estAcceptPct% Accept / ${100 - estAcceptPct}% Walk Away Insulted)"
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD80A0810))
            .padding(horizontal = 18.dp, vertical = 24.dp)
            .testTag("review_application_dialog")
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, accentColor, RoundedCornerShape(22.dp))
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "REVIEW APPLICATION • ${candidate.channel.displayName.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                        Text(
                            text = "${candidate.name} (${species.displayName})",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_review_application_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Review Application",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Candidate Stats, Origin, and Requested Hourly Wage Card
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, accentColor.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Origin: ${species.origin.displayName}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                        Text(
                            text = "Requested Wage: $${candidate.requestedHourlyWage}/hr",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF4C44E),
                            modifier = Modifier.testTag("candidate_requested_wage_text")
                        )
                    }
                    Text(
                        text = "Cook Skill: ${candidate.cookingSkill}  •  Serve Skill: ${candidate.serviceSkill}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Move Speed: ${species.moveSpeedMultiplier}x  •  Carry Cap: ${species.carryCapacity}  •  Affinity: ${species.primaryAffinity}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = "Species Buff: ${species.passiveSpeciesBuffLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Role Assignment Selector (BOH_COOK or FOH_SERVER) + Wage / Tip Policy Info
                Text(
                    text = "ASSIGN STARTING ROLE (BOH_COOK vs FOH_SERVER)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF4C44E)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(StaffRole.BOH_COOK, StaffRole.FOH_SERVER).forEach { roleOption ->
                        val isSelected = selectedRole == roleOption
                        val roleAccent = Color(roleOption.badgeColorHex)
                        Button(
                            onClick = { selectedRole = roleOption },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) roleAccent else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isSelected) Color(0xFF121018) else MaterialTheme.colorScheme.onSurface
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("assign_role_${roleOption.name.lowercase()}_button")
                        ) {
                            Text(
                                text = "${roleOption.name} (${roleOption.displayLabel})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
                Text(
                    text = if (selectedRole == StaffRole.FOH_SERVER) {
                        "FOH_SERVER Perk: Customer tips add directly to cash!"
                    } else {
                        "BOH_COOK Note: Cooks focus on kitchen prep and cooking stations."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF4CE0B3)
                )

                // Custom Hourly Wage Input & Slider
                Text(
                    text = "SET CUSTOM HOURLY WAGE OFFER ($/HR)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF4C44E)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            val next = (parsedOfferedWage - 1).coerceAtLeast(1)
                            offeredWageText = next.toString()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("decrease_wage_offer_button")
                    ) {
                        Text("-$1", fontWeight = FontWeight.Bold)
                    }

                    OutlinedTextField(
                        value = offeredWageText,
                        onValueChange = { raw ->
                            val filtered = raw.filter { it.isDigit() }.take(3)
                            offeredWageText = filtered
                        },
                        singleLine = true,
                        label = { Text("Offered Wage ($/hr)") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_wage_input_field")
                    )

                    Button(
                        onClick = {
                            val next = (parsedOfferedWage + 1).coerceAtMost(200)
                            offeredWageText = next.toString()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("increase_wage_offer_button")
                    ) {
                        Text("+$1", fontWeight = FontWeight.Bold)
                    }
                }

                Slider(
                    value = parsedOfferedWage.toFloat().coerceIn(5f, 50f),
                    onValueChange = { sliderVal ->
                        offeredWageText = sliderVal.roundToInt().toString()
                    },
                    valueRange = 5f..50f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_wage_slider")
                )

                Text(
                    text = acceptancePreviewLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isMeetingRequestedWage) Color(0xFF4CE0B3) else Color(0xFFFF5252)
                )

                // Offer Job vs Reject Buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onReject,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reject_reviewed_applicant_button")
                    ) {
                        Text(
                            text = "Pass / Decline",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = { onOfferJob(parsedOfferedWage, selectedRole) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CE0B3),
                            contentColor = Color(0xFF10221C)
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("offer_job_button")
                    ) {
                        Text(
                            text = "Offer Job ($${parsedOfferedWage}/hr)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Milestone 13, 14 & 14.5 Categorized Supply UI with Standard (3-Day) & Rush (Emergency 5.0x) Delivery:
 * - Categorizes the shop into department headers (`Meats & Dairy`, `Produce`, `Dry Goods`).
 * - Places the **"Rush Delivery"** (Emergency `5.0x` cost) button right next to the **"Standard Delivery"**
 *   (`3-day`, `1.0x` cost) button for both Individual and Bulk items.
 */
@Composable
private fun SupplyOrderingModalDialog(
    uiState: IsometricViewportUiState,
    onOrderSupplyCrates: (SupplyIngredientType, Boolean) -> Unit,
    onOrderSupplyOffer: (String, Boolean) -> Unit = { _, _ -> },
    onClose: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf(SupplyFilterCategory.ALL) }
    var isCategoryDropdownExpanded by remember { mutableStateOf(false) }

    // Milestone 18.5 Section 3 — Dynamic Ingredient Supply Filtering:
    // Generate a dynamic Set<Ingredient> by iterating through the current active restaurant's
    // available/unlocked recipes, extracting the required raw ingredients for those dishes,
    // and ONLY rendering those specific ingredients as purchasable options in the delivery menu.
    val dynamicSupplyIngredients = remember(
        uiState.activeRestaurantIndex,
        uiState.activeRestaurantArchetype,
        uiState.unlockedRecipeIds,
        uiState.ownedRestaurants
    ) {
        uiState.dynamicSupplyIngredients
    }
    val filteredOffers = remember(selectedFilter, dynamicSupplyIngredients) {
        SupplyCatalog.filterByCategoryAndIngredients(selectedFilter, dynamicSupplyIngredients)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC0E0B14))
            .padding(horizontal = 14.dp, vertical = 16.dp)
            .testTag("supply_ordering_modal_overlay")
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, Color(0xFFFFB74D), RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "SUPPLIES & LOGISTICS (${uiState.activeRestaurantArchetype.displayName.uppercase()})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFB74D)
                            )
                            if (uiState.hasLowStockAlert) {
                                NotificationExclamationBadge(
                                    badgeColor = Color(0xFF2D9CDB),
                                    testTag = "supply_modal_low_stock_badge"
                                )
                            }
                        }
                        Text(
                            text = "Cash: $${uiState.cashBalance} • ${uiState.inventory.detailedStockSummaryFor(dynamicSupplyIngredients)}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            softWrap = true
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("close_supply_modal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Supplies Menu",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // QoL Polish Phase Section 4 — Clean DropdownMenu labeled "Category: [All]"
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { isCategoryDropdownExpanded = true },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFFFFB74D)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .testTag("supply_category_dropdown_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Category: [${selectedFilter.displayLabel}] (${filteredOffers.size} items)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFB74D)
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Select Supply Category",
                                tint = Color(0xFFFFB74D)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = isCategoryDropdownExpanded,
                        onDismissRequest = { isCategoryDropdownExpanded = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        SupplyFilterCategory.entries.forEach { filterOption ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Category: [${filterOption.displayLabel}]",
                                        fontSize = 12.sp,
                                        fontWeight = if (selectedFilter == filterOption) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selectedFilter == filterOption) Color(0xFFFFB74D) else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                onClick = {
                                    selectedFilter = filterOption
                                    isCategoryDropdownExpanded = false
                                },
                                modifier = Modifier.testTag("supply_dropdown_option_${filterOption.name.lowercase()}")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Compact Ingredient Cards so more fit on screen simultaneously
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(370.dp)
                ) {
                    items(filteredOffers, key = { it.offerId }) { offer ->
                        val stdPrice = offer.standardPriceFor(uiState.restaurantArchetype)
                        val rshPrice = offer.rushPriceFor(uiState.restaurantArchetype)
                        val canAffordStandard = uiState.cashBalance >= stdPrice
                        val canAffordRush = uiState.cashBalance >= rshPrice
                        val isLowStockItem = offer.ingredientYieldMap.keys.any { ing ->
                            uiState.inventory.getCount(ing) < 5
                        }
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    if (isLowStockItem) Color(0xFF2D9CDB) else Color(offer.badgeColorHex).copy(alpha = 0.55f),
                                    RoundedCornerShape(10.dp)
                                )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color(offer.badgeColorHex).copy(alpha = 0.22f))
                                            .border(1.dp, Color(offer.badgeColorHex), CircleShape)
                                    ) {
                                        Text(
                                            text = if (isLowStockItem) "!" else "${offer.totalUnitsYielded}",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isLowStockItem) Color(0xFF56CCF2) else Color(offer.badgeColorHex)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = offer.title,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(offer.badgeColorHex),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${offer.yieldSummary} • ${offer.cratesPerOrder} Trip${if (offer.cratesPerOrder > 1) "s" else ""}",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = { onOrderSupplyOffer(offer.offerId, false) },
                                        enabled = canAffordStandard,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF4CE0B3),
                                            contentColor = Color(0xFF10221C)
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .height(28.dp)
                                            .testTag("order_standard_${offer.offerId}_button")
                                    ) {
                                        Text(
                                            text = "3d $$stdPrice",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Button(
                                        onClick = { onOrderSupplyOffer(offer.offerId, true) },
                                        enabled = canAffordRush,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFFF6B4A),
                                            contentColor = Color(0xFF1E100C)
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .height(28.dp)
                                            .testTag("order_rush_${offer.offerId}_button")
                                    ) {
                                        Text(
                                            text = "Rush $$rshPrice",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Live Animated Delivery Van, En-Route Standard Orders & Outdoor Loading Dock Status
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        val vanStatus = uiState.deliveryVan?.let { van ->
                            "🚚 Delivery Van Active: ${van.phase.name} • Trips: ${van.tripsCompleted}/${van.totalTripsPlanned} (Pending Crates: ${van.pendingCargos.size})"
                        } ?: "🚚 Delivery Van: Idle • En-Route 3-Day Orders: ${uiState.pendingSupplyOrders.size}"
                        Text(
                            text = vanStatus,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFB74D)
                        )
                        Text(
                            text = "OUTDOOR LOADING_DOCK CRATES: ${uiState.activeCrates.size} waiting for Hauler/Any unload to Freezer STORAGE",
                            fontSize = 10.sp,
                            color = Color(0xFF4CE0B3)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Milestone 18.6 Section 1 — Main Menu Consolidation (Accordion UI):
 * Overhauls the main HUD navigation menu into a vertical expandable "Accordion" menu using
 * Compose [AnimatedVisibility] grouped into 4 expandable parent headers:
 * 1) HR & Staff (Worker Codex, Weekly Schedule, Hiring)
 * 2) Operations (Menu/Recipe Unlocks, Daily Special, Food Trends, Build/Shift)
 * 3) Logistics (Global Inventory, Supply Ordering)
 * 4) Franchise (City Map / Lot Purchasing)
 */
@Composable
private fun VerticalNavigationMenuOverlay(
    uiState: IsometricViewportUiState,
    onClose: () -> Unit,
    onOpenActiveTasks: () -> Unit = {},
    onToggleHrDashboard: () -> Unit,
    onToggleSupplyModal: () -> Unit,
    onToggleBuildShop: () -> Unit,
    onOpenPlacedItemsDirectory: () -> Unit,
    onToggleBuildMode: () -> Unit,
    onToggleZonePaintMode: () -> Unit,
    onSkipDayFive: () -> Unit,
    onToggleShiftSpeed: () -> Unit,
    onFastForwardToClosing: () -> Unit,
    onDeselectStaff: () -> Unit,
    onToggleAutonomousAi: () -> Unit,
    onSpawnOnlineApp: () -> Unit,
    onSpawnWalkIn: () -> Unit,
    onOpenSpeciesCodex: () -> Unit,
    onOpenMenuPricing: () -> Unit = {},
    onOpenScheduleMaker: () -> Unit = {},
    onResetCamera: () -> Unit,
    onToggleParcelOverlay: () -> Unit,
    onToggleGridCoords: () -> Unit,
    onSaveGame: () -> Unit = {},
    onToggleRecipeShop: () -> Unit = {},
    onOpenCityMap: () -> Unit = {},
    onOpenFoodTrends: () -> Unit = {},
    onOpenDailySpecial: () -> Unit = {},
    onOpenGlobalInventory: () -> Unit = {}
) {
    var isHrStaffExpanded by remember { mutableStateOf(true) }
    var isOperationsExpanded by remember { mutableStateOf(true) }
    var isLogisticsExpanded by remember { mutableStateOf(false) }
    var isFranchiseExpanded by remember { mutableStateOf(false) }

    Box(
        contentAlignment = Alignment.CenterEnd,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB80B0911))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .clickable(onClick = onClose)
            .testTag("vertical_navigation_menu_overlay")
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(topStart = 22.dp, bottomStart = 22.dp),
            modifier = Modifier
                .width(336.dp)
                .fillMaxSize()
                .clickable(enabled = false, onClick = {})
                .border(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(topStart = 22.dp, bottomStart = 22.dp)
                )
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = "RESTAURANT COMMAND MENU",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4CE0B3)
                        )
                        Text(
                            text = "${uiState.restaurantName} (${uiState.activeRestaurantArchetype.iconEmoji} ${uiState.activeRestaurantArchetype.displayName}) • Cash $${uiState.cashBalance}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_vertical_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Menu",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Manual Save Game Button
                VerticalMenuButton(
                    icon = Icons.Default.AutoAwesome,
                    title = "Save Game",
                    subtitle = "${uiState.lastSavedTimestampText} • Auto-saves every 2m",
                    accentColor = Color(0xFF4CE0B3),
                    onClick = onSaveGame,
                    testTag = "save_game_menu_button"
                )

                // =========================================================================
                // ACCORDION HEADER 1: HR & Staff (Worker Codex, Weekly Schedule, Hiring)
                // =========================================================================
                AccordionParentHeader(
                    title = "HR & Staff",
                    subtitle = "Worker Codex • Weekly Schedule • Hiring (${uiState.foundingStaff.size} Staff)",
                    accentColor = Color(0xFF56CCF2),
                    isExpanded = isHrStaffExpanded,
                    onClick = { isHrStaffExpanded = !isHrStaffExpanded },
                    testTag = "accordion_header_hr_staff"
                )
                AnimatedVisibility(
                    visible = isHrStaffExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp)
                    ) {
                        VerticalMenuButton(
                            icon = Icons.Default.Groups,
                            title = "Worker Codex",
                            subtitle = "Staff/Species (${uiState.discoveredSpecies.size}/24) • Weather • Area Events • VIPs (${uiState.discoveredVips.size}/55)",
                            accentColor = Color(0xFFF4C44E),
                            onClick = onOpenSpeciesCodex,
                            testTag = "open_species_codex_button"
                        )
                        VerticalMenuButton(
                            icon = Icons.Default.CalendarMonth,
                            title = if (uiState.pendingNextWeekSchedule != null) {
                                "Weekly Schedule (Next Week Queued ✓)"
                            } else {
                                "Weekly Schedule & $50 Auto-Scheduler"
                            },
                            subtitle = "7-Day Shift Grid • Split Shifts • Break Rule Enforcement",
                            accentColor = Color(0xFFF4C44E),
                            onClick = onOpenScheduleMaker,
                            testTag = "open_schedule_maker_menu_button"
                        )
                        VerticalMenuButton(
                            icon = Icons.Default.Groups,
                            title = "Hiring & HR Dashboard (${uiState.foundingStaff.size} Staff)",
                            subtitle = "Applications, Morale, Time-Off & Role Assignment",
                            accentColor = Color(0xFF56CCF2),
                            onClick = onToggleHrDashboard,
                            testTag = "hr_dashboard_toggle_button"
                        )
                        VerticalMenuButton(
                            icon = Icons.Default.List,
                            title = "Active Tasks (${uiState.blackboard.tasks.size} Queue)",
                            subtitle = "Inspect what every staff member is doing & live task log",
                            accentColor = Color(0xFF56CCF2),
                            onClick = onOpenActiveTasks,
                            testTag = "menu_active_tasks_button"
                        )
                    }
                }

                // =========================================================================
                // ACCORDION HEADER 2: Operations (Menu/Recipe Unlocks, Daily Special, Food Trends)
                // =========================================================================
                AccordionParentHeader(
                    title = "Operations",
                    subtitle = "Menu/Recipe Unlocks • Daily Special • Food Trends",
                    accentColor = Color(0xFFF4C44E),
                    isExpanded = isOperationsExpanded,
                    onClick = { isOperationsExpanded = !isOperationsExpanded },
                    testTag = "accordion_header_operations"
                )
                AnimatedVisibility(
                    visible = isOperationsExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp)
                    ) {
                        val markupPct = ((uiState.averageMarkup - 1f) * 100f).roundToInt()
                        val markupSign = if (markupPct >= 0) "+" else ""
                        VerticalMenuButton(
                            icon = Icons.Filled.AttachMoney,
                            title = "Menu & Pricing ($markupSign$markupPct% • ${"%.2f".format(uiState.averageMarkup)}x)",
                            subtitle = "Set dish prices (-50% to +200%) • Controls traffic & trends",
                            accentColor = Color(0xFF4CE0B3),
                            onClick = onOpenMenuPricing,
                            testTag = "menu_pricing_dashboard_button"
                        )
                        VerticalMenuButton(
                            icon = Icons.Default.ShoppingCart,
                            title = "Recipe Unlocks (${uiState.allUnlockedRecipes.size}/${uiState.availableCatalogRecipes.size} Dishes)",
                            subtitle = "Unlock dishes for ${uiState.activeRestaurantArchetype.displayName}",
                            accentColor = Color(0xFFF4C44E),
                            onClick = onToggleRecipeShop,
                            testTag = "recipe_shop_menu_button"
                        )
                        val activeSpecialName = uiState.activeDailySpecialRecipe?.name ?: "None Selected"
                        VerticalMenuButton(
                            icon = Icons.Default.Star,
                            title = "Daily Special ($activeSpecialName)",
                            subtitle = "Feature an unlocked dish for +35% order demand",
                            accentColor = Color(0xFFFFB74D),
                            onClick = onOpenDailySpecial,
                            testTag = "daily_special_menu_button"
                        )
                        val viralCount = uiState.allUnlockedRecipes.count { uiState.getRecipeTrendMultiplier(it) > 1.5f }
                        VerticalMenuButton(
                            icon = Icons.Default.AutoAwesome,
                            title = "Food Trends ($viralCount Viral 🔥)",
                            subtitle = "30-Day Trend Line Graph (0.5x–2.5x) • >1.5x Forgives Price Hikes",
                            accentColor = Color(0xFFBB6BD9),
                            onClick = onOpenFoodTrends,
                            testTag = "food_trends_menu_button"
                        )
                        VerticalMenuButton(
                            icon = Icons.Default.ShoppingCart,
                            title = "Build Mode Shop",
                            subtitle = "Buy Counters, Appliances, Red Walls & Tables",
                            accentColor = Color(0xFF4CE0B3),
                            onClick = onToggleBuildShop,
                            testTag = "top_toggle_build_shop_button"
                        )
                        VerticalMenuButton(
                            icon = Icons.Default.List,
                            title = "Placed Items Directory (${uiState.stations.size + uiState.environmentProps.size})",
                            subtitle = "Select placed furniture/appliances to Rotate, Move or Delete",
                            accentColor = Color(0xFFF4C44E),
                            onClick = onOpenPlacedItemsDirectory,
                            testTag = "top_open_placed_items_button"
                        )
                        VerticalMenuButton(
                            icon = Icons.Default.Layers,
                            title = if (uiState.buildPlacement.isBuildModeActive) "Build Move Mode: ON" else "Build Move Mode: OFF",
                            subtitle = "Drag-and-Drop furniture & parent-child counters",
                            accentColor = Color(0xFFF4C44E),
                            onClick = onToggleBuildMode,
                            testTag = "top_toggle_build_mode_button"
                        )
                        VerticalMenuButton(
                            icon = Icons.Default.Palette,
                            title = if (uiState.buildPlacement.isZonePaintModeActive) {
                                "Swipe Zone Paint: ${uiState.buildPlacement.selectedBuildPaintZone.buildPaintButtonLabel}"
                            } else {
                                "Swipe-to-Paint Room Zones"
                            },
                            subtitle = "Paint DINING, KITCHEN, FREEZER & BREAK_ROOM",
                            accentColor = Color(0xFFBB6BD9),
                            onClick = onToggleZonePaintMode,
                            testTag = "top_toggle_zone_paint_button"
                        )
                        VerticalMenuButton(
                            icon = Icons.Default.DirectionsWalk,
                            title = "Shift Speed: ${"%.1f".format(uiState.gameSpeedMultiplier)}x",
                            subtitle = "Cycle 1.0x / 2.0x / 3.0x simulation speed",
                            accentColor = Color(0xFF56CCF2),
                            onClick = onToggleShiftSpeed,
                            testTag = "toggle_shift_speed_button"
                        )
                        if (uiState.shiftCycle.phase == ShiftPhase.OPEN) {
                            VerticalMenuButton(
                                icon = Icons.Default.ArrowUpward,
                                title = "Skip to 22:00 Closing Bell",
                                subtitle = "Auto-resolve remaining shift traffic",
                                accentColor = Color(0xFFBB6BD9),
                                onClick = onFastForwardToClosing,
                                testTag = "fast_forward_closing_button"
                            )
                        }
                    }
                }

                // =========================================================================
                // ACCORDION HEADER 3: Logistics (Global Inventory, Supply Ordering)
                // =========================================================================
                AccordionParentHeader(
                    title = "Logistics",
                    subtitle = "Global Inventory • Supply Ordering (${uiState.dynamicSupplyIngredients.size} Ingredients)",
                    accentColor = Color(0xFFFFB74D),
                    isExpanded = isLogisticsExpanded,
                    onClick = { isLogisticsExpanded = !isLogisticsExpanded },
                    testTag = "accordion_header_logistics"
                )
                AnimatedVisibility(
                    visible = isLogisticsExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp)
                    ) {
                        VerticalMenuButton(
                            icon = Icons.Default.Layers,
                            title = "Global Inventory (${uiState.activeCrates.size} Freezer/Dock Boxes)",
                            subtitle = "Inspect active stock & StorageBox capacities for ${uiState.restaurantName}",
                            accentColor = Color(0xFF4CE0B3),
                            onClick = onOpenGlobalInventory,
                            testTag = "global_inventory_menu_button"
                        )
                        val suppliesLabel = when {
                            uiState.activeCrates.isNotEmpty() ->
                                "Supply Ordering (${uiState.activeCrates.size} Boxes Active)"
                            uiState.pendingSupplyOrders.isNotEmpty() ->
                                "Supply Ordering (${uiState.pendingSupplyOrders.size} 3-Day En Route)"
                            else -> "Supply Ordering"
                        }
                        VerticalMenuButton(
                            icon = Icons.Default.ShoppingCart,
                            title = suppliesLabel,
                            subtitle = "Order archetype-filtered ingredients (Standard 3d & Rush)",
                            accentColor = Color(0xFFFFB74D),
                            onClick = onToggleSupplyModal,
                            testTag = "supplies_modal_toggle_button"
                        )
                    }
                }

                // =========================================================================
                // ACCORDION HEADER 4: Franchise (City Map / Lot Purchasing)
                // =========================================================================
                AccordionParentHeader(
                    title = "Franchise",
                    subtitle = "City Map • Lot Purchasing (${uiState.ownedRestaurants.size}/${CityMapLotSpec.defaultCityLots.size} Owned)",
                    accentColor = Color(0xFF4CE0B3),
                    isExpanded = isFranchiseExpanded,
                    onClick = { isFranchiseExpanded = !isFranchiseExpanded },
                    testTag = "accordion_header_franchise"
                )
                AnimatedVisibility(
                    visible = isFranchiseExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp)
                    ) {
                        VerticalMenuButton(
                            icon = Icons.Default.AddBusiness,
                            title = "City Map / Lot Purchasing (${uiState.ownedRestaurants.size}/${CityMapLotSpec.defaultCityLots.size} Lots)",
                            subtitle = "Switch active location or buy new franchise lots",
                            accentColor = Color(0xFFF4C44E),
                            onClick = onOpenCityMap,
                            testTag = "city_map_menu_button"
                        )
                        VerticalMenuButton(
                            icon = Icons.Default.Layers,
                            title = if (uiState.showParcelExpansionOverlay) {
                                "Glowing Expansion Boundaries: ON"
                            } else {
                                "Glowing Expansion Boundaries: OFF"
                            },
                            subtitle = "Tap glowing boundary on grid to expand current lot",
                            accentColor = Color(0xFF4CE0B3),
                            onClick = onToggleParcelOverlay,
                            testTag = "toggle_parcels_button"
                        )
                        VerticalMenuButton(
                            icon = Icons.Default.CenterFocusStrong,
                            title = "Reset & Center Camera",
                            subtitle = "Re-center isometric viewport on restaurant",
                            accentColor = Color(0xFF56CCF2),
                            onClick = onResetCamera,
                            testTag = "reset_camera_button"
                        )
                        VerticalMenuButton(
                            icon = Icons.Default.GridOn,
                            title = if (uiState.showGridCoordinates) "Grid Coords & Z-Depth: ON" else "Grid Coords & Z-Depth: OFF",
                            subtitle = "Toggle isometric tile coordinate labels",
                            accentColor = Color(0xFF4CE0B3),
                            onClick = onToggleGridCoords,
                            testTag = "toggle_coords_button"
                        )
                    }
                }

                if (uiState.selectedStaffId.isNotEmpty()) {
                    VerticalMenuButton(
                        icon = Icons.Default.Close,
                        title = "Deselect Active Worker",
                        subtitle = "Return selected worker to autonomous AI",
                        accentColor = Color(0xFFFF6B4A),
                        onClick = onDeselectStaff,
                        testTag = "hud_deselect_worker_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun AccordionParentHeader(
    title: String,
    subtitle: String,
    accentColor: Color,
    isExpanded: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = accentColor.copy(alpha = if (isExpanded) 0.22f else 0.12f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = if (isExpanded) 0.85f else 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = if (isExpanded) "▲" else "▼",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

/**
 * Milestone 18.6 Section 4 — Food Trends UI (The Line Graph):
 * Renders a custom Jetpack Compose [Canvas] 30-day line graph under Operations:
 * - X-Axis: Past 30 in-game days (`Day -29` to `Today`).
 * - Y-Axis: Trend multiplier (`0.5x` Hated to `2.5x` Viral).
 * - ONLY plots lines for currently unlocked recipes in the active restaurant with a scrollable color legend.
 */
@Composable
private fun FoodTrendsScreenModal(
    uiState: IsometricViewportUiState,
    onClose: () -> Unit
) {
    val activeArchetype = uiState.activeRestaurantArchetype
    val unlockedRecipes = remember(
        uiState.activeRestaurantIndex,
        activeArchetype,
        uiState.unlockedRecipeIds
    ) {
        uiState.allUnlockedRecipes
    }

    val linePalette = remember {
        listOf(
            Color(0xFF4CE0B3),
            Color(0xFFF4C44E),
            Color(0xFFFF6B8B),
            Color(0xFF56CCF2),
            Color(0xFFBB6BD9),
            Color(0xFFFF9F43),
            Color(0xFF2ECC71),
            Color(0xFFFF5252),
            Color(0xFF00D2D3),
            Color(0xFFFECA57),
            Color(0xFFA29BFE),
            Color(0xFFFF7979)
        )
    }

    Dialog(onDismissRequest = onClose) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF171321)),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.5.dp, Color(0xFFBB6BD9)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 500.dp, max = 720.dp)
                .testTag("food_trends_modal")
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "📈 FOOD TRENDS (30-DAY LINE GRAPH)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFBB6BD9)
                        )
                        Text(
                            text = "${uiState.restaurantName} (${activeArchetype.iconEmoji} ${activeArchetype.displayName}) • ${unlockedRecipes.size} Unlocked Dishes",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFBDB6C9)
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_food_trends_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Food Trends",
                            tint = Color.White
                        )
                    }
                }

                // Forgiveness Perk Banner
                Surface(
                    color = Color(0xFF241D33),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFF4CE0B3).copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "🔥 Viral Forgiveness Perk: Dishes with Trend > 1.5x override priceTolerance walkout penalties (hike prices with ZERO penalty)! Pricing below base pushes trends ↑; pricing above base pushes trends ↓.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF4CE0B3),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }

                // Custom Compose Canvas 30-Day Line Graph (Y: 0.5x..2.5x, X: Past 30 Days)
                Surface(
                    color = Color(0xFF100D18),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFF3A314C)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(235.dp)
                        .testTag("food_trends_line_graph_canvas")
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 42.dp, end = 16.dp, top = 16.dp, bottom = 28.dp)
                    ) {
                        val plotWidth = size.width.coerceAtLeast(1f)
                        val plotHeight = size.height.coerceAtLeast(1f)
                        val minY = 0.5f
                        val maxY = 2.5f
                        val yRange = maxY - minY // 2.0f

                        fun valueToY(mult: Float): Float {
                            val clamped = mult.coerceIn(minY, maxY)
                            val norm = (clamped - minY) / yRange
                            return plotHeight * (1f - norm)
                        }

                        // Draw Y-Axis horizontal gridlines & labels (0.5x, 1.0x, 1.5x, 2.0x, 2.5x)
                        val yLevels = listOf(0.5f, 1.0f, 1.5f, 2.0f, 2.5f)
                        val labelPaint = Paint().apply {
                            isAntiAlias = true
                            color = android.graphics.Color.argb(210, 200, 195, 220)
                            textSize = 22f
                            textAlign = Paint.Align.RIGHT
                        }
                        for (lvl in yLevels) {
                            val yPos = valueToY(lvl)
                            val isForgivenessThreshold = kotlin.math.abs(lvl - 1.5f) < 0.01f
                            val isBaseline = kotlin.math.abs(lvl - 1.0f) < 0.01f
                            drawLine(
                                color = when {
                                    isForgivenessThreshold -> Color(0xFF4CE0B3).copy(alpha = 0.65f)
                                    isBaseline -> Color(0xFFF4C44E).copy(alpha = 0.45f)
                                    else -> Color.White.copy(alpha = 0.14f)
                                },
                                start = Offset(0f, yPos),
                                end = Offset(plotWidth, yPos),
                                strokeWidth = if (isForgivenessThreshold || isBaseline) 2f else 1f,
                                pathEffect = if (isForgivenessThreshold) {
                                    PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                } else null
                            )
                            drawContext.canvas.nativeCanvas.drawText(
                                "%.1fx".format(lvl),
                                -8f,
                                yPos + 7f,
                                labelPaint
                            )
                        }

                        // Draw X-Axis Day Ticks (-30d, -20d, -10d, Today)
                        val xTickPaint = Paint().apply {
                            isAntiAlias = true
                            color = android.graphics.Color.argb(200, 190, 185, 210)
                            textSize = 21f
                            textAlign = Paint.Align.CENTER
                        }
                        val xTicks = listOf(
                            0 to "-29d",
                            9 to "-20d",
                            19 to "-10d",
                            29 to "Today"
                        )
                        for ((dayIdx, label) in xTicks) {
                            val xPos = (dayIdx.toFloat() / 29f) * plotWidth
                            drawLine(
                                color = Color.White.copy(alpha = 0.10f),
                                start = Offset(xPos, 0f),
                                end = Offset(xPos, plotHeight),
                                strokeWidth = 1f
                            )
                            drawContext.canvas.nativeCanvas.drawText(
                                label,
                                xPos,
                                plotHeight + 23f,
                                xTickPaint
                            )
                        }

                        // Plot 30-day trend line for ONLY currently unlocked recipes in the active restaurant
                        unlockedRecipes.forEachIndexed { idx, recipe ->
                            val lineColor = linePalette[idx % linePalette.size]
                            val history = uiState.getRecipeTrendHistory(recipe)
                            if (history.isNotEmpty()) {
                                val path = Path()
                                history.forEachIndexed { ptIdx, mult ->
                                    val x = (ptIdx.toFloat() / (history.size - 1).coerceAtLeast(1).toFloat()) * plotWidth
                                    val y = valueToY(mult)
                                    if (ptIdx == 0) {
                                        path.moveTo(x, y)
                                    } else {
                                        path.lineTo(x, y)
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = lineColor,
                                    style = Stroke(width = 3.2f)
                                )
                                // Draw endpoint dot on Day 30 (Today)
                                val lastMult = history.last()
                                val lastY = valueToY(lastMult)
                                drawCircle(
                                    color = lineColor,
                                    radius = 5.2f,
                                    center = Offset(plotWidth, lastY)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "UNLOCKED RECIPE COLOR LEGEND (${unlockedRecipes.size} DISHES)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF4C44E)
                )

                // Scrollable Color Legend for unlocked recipes in the active restaurant
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .testTag("food_trends_legend_scroll")
                ) {
                    unlockedRecipes.forEachIndexed { idx, recipe ->
                        val swatchColor = linePalette[idx % linePalette.size]
                        val currentTrend = uiState.getRecipeTrendMultiplier(recipe)
                        val basePrice = uiState.getRecipeBasePrice(recipe)
                        val currentPrice = uiState.getRecipeCurrentPrice(recipe)
                        val isForgiven = uiState.isRecipePriceToleranceForgiven(recipe)
                        val priceDriftLabel = when {
                            currentPrice > basePrice -> "Priced Above Base ($$currentPrice vs $$basePrice) -> Trend Drifting ↓"
                            currentPrice < basePrice -> "Priced Below Base ($$currentPrice vs $$basePrice) -> Trend Pushing ↑"
                            else -> "At Base Price ($$currentPrice) -> Neutral Drift"
                        }
                        val statusBadge = when {
                            currentTrend >= 1.8f -> "🔥 VIRAL"
                            currentTrend > 1.5f -> "✨ TRENDING (FORGIVEN)"
                            currentTrend < 0.8f -> "❄️ COLD"
                            else -> "STEADY"
                        }

                        Surface(
                            color = Color(0xFF221C30),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isForgiven) Color(0xFF4CE0B3) else swatchColor.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                    )
                                    Column {
                                        Text(
                                            text = "${recipe.name} ($statusBadge)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = priceDriftLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFBDB6C9)
                                        )
                                    }
                                }
                                Surface(
                                    color = swatchColor.copy(alpha = 0.20f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, swatchColor)
                                ) {
                                    Text(
                                        text = "${"%.2f".format(currentTrend)}x",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = swatchColor,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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

/**
 * Milestone 18.6 Section 1 & 18.5 Section 2 — Daily Special Modal UI:
 * Filtered strictly to unlocked recipes belonging to the active restaurant's [RestaurantArchetype].
 */
@Composable
private fun DailySpecialModalDialog(
    uiState: IsometricViewportUiState,
    onSelectDailySpecial: (String?) -> Unit,
    onClose: () -> Unit
) {
    val activeArchetype = uiState.activeRestaurantArchetype
    val unlockedRecipes = remember(
        uiState.activeRestaurantIndex,
        activeArchetype,
        uiState.unlockedRecipeIds
    ) {
        uiState.allUnlockedRecipes
    }
    val currentSpecialId = uiState.dailySpecialRecipeId ?: unlockedRecipes.firstOrNull()?.id

    Dialog(onDismissRequest = onClose) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF171321)),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.5.dp, Color(0xFFF4C44E)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 380.dp, max = 620.dp)
                .testTag("daily_special_modal")
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "⭐ DAILY SPECIAL (${activeArchetype.displayName.uppercase()})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF4C44E)
                        )
                        Text(
                            text = "${uiState.restaurantName} • Boosts featured dish order weight by +35%",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFBDB6C9)
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Daily Special",
                            tint = Color.White
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    for (recipe in unlockedRecipes) {
                        val isSelected = recipe.id == currentSpecialId
                        val trend = uiState.getRecipeTrendMultiplier(recipe)
                        val price = uiState.getRecipeCurrentPrice(recipe)
                        Surface(
                            color = if (isSelected) Color(0xFF2D243B) else Color(0xFF201A2C),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) Color(0xFFF4C44E) else Color(0xFF3B324D)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectDailySpecial(recipe.id) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isSelected) "★ ${recipe.name} (ACTIVE SPECIAL)" else recipe.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color(0xFFF4C44E) else Color.White
                                    )
                                    Text(
                                        text = "Price: $$price • Trend: ${"%.2f".format(trend)}x • ${recipe.ingredients.joinToString(", ")}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFBDB6C9)
                                    )
                                }
                                Button(
                                    onClick = { onSelectDailySpecial(recipe.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSelected) Color(0xFF4CE0B3) else Color(0xFFF4C44E),
                                        contentColor = Color(0xFF171321)
                                    )
                                ) {
                                    Text(
                                        text = if (isSelected) "Featured" else "Select",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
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

/**
 * Milestone 18.6 Section 1 — Global Inventory Modal UI under Logistics:
 * Displays active ingredient stock and StorageBox capacities filtered for the active restaurant.
 */
@Composable
private fun GlobalInventoryModalDialog(
    uiState: IsometricViewportUiState,
    onOpenSupplyOrdering: () -> Unit,
    onClose: () -> Unit
) {
    val relevantIngredients = remember(
        uiState.activeRestaurantIndex,
        uiState.activeRestaurantArchetype,
        uiState.unlockedRecipeIds
    ) {
        uiState.dynamicSupplyIngredients.toList()
    }

    Dialog(onDismissRequest = onClose) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF171321)),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.5.dp, Color(0xFF4CE0B3)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 420.dp, max = 660.dp)
                .testTag("global_inventory_modal")
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "📦 GLOBAL INVENTORY & FREEZER STOCK",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF4CE0B3)
                        )
                        Text(
                            text = "${uiState.restaurantName} (${uiState.activeRestaurantArchetype.displayName}) • ${uiState.activeCrates.size} Storage/Delivery Boxes",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFBDB6C9)
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Inventory",
                            tint = Color.White
                        )
                    }
                }

                Button(
                    onClick = onOpenSupplyOrdering,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFB74D),
                        contentColor = Color(0xFF171321)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Open Supply Ordering Menu ->",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    for (ing in relevantIngredients) {
                        val qty = uiState.inventory.getCount(ing)
                        val isLow = qty < 15
                        Surface(
                            color = Color(0xFF211B2E),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isLow) Color(0xFFFF6B4A) else Color(0xFF39304B)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "${ing.displayName} (${ing.storageCategory.displayLabel})",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "$qty units",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isLow) Color(0xFFFF6B4A) else Color(0xFF4CE0B3)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerticalMenuButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Milestone 14.5 Glowing Boundary Expansion Confirmation Popup:
 * Triggered when tapping an adjacent locked 5x5 boundary on the grid.
 * Asks `"Expand Property for $X?"` and defaults newly expanded tiles to the `DINING` zone.
 */
@Composable
private fun ParcelExpansionConfirmationDialog(
    parcel: LandParcelState,
    cashBalance: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val canAfford = cashBalance >= parcel.unlockCost
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB80B0911))
            .padding(24.dp)
            .testTag("parcel_expansion_confirmation_dialog")
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, Color(0xFF4CE0B3), RoundedCornerShape(20.dp))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Expand Property for $${parcel.unlockCost}?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CE0B3)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Annex 5×5 Parcel (${parcel.parcelX}, ${parcel.parcelY}) [Tiles (${parcel.startTileX},${parcel.startTileY})..(${parcel.startTileX + 4},${parcel.startTileY + 4})]. Newly expanded tiles automatically default to the DINING zone, and the exterior Sidewalk, Street & Loading Dock shift outward.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cancel_parcel_expansion_button")
                    ) {
                        Text("Cancel", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = onConfirm,
                        enabled = canAfford,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CE0B3),
                            contentColor = Color(0xFF10221C)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("confirm_parcel_expansion_button")
                    ) {
                        Text(
                            text = if (canAfford) "Expand ($${parcel.unlockCost})" else "Need $${parcel.unlockCost}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Milestone 14.86 Section 3 — Relocated "Active Tasks" Sub-Menu:
 * Removes the live scrolling text feed (e.g., "Qiqi claimed [PREP]") from the main Top HUD
 * and displays the current list of what every staff member is doing alongside the Task Blackboard queue.
 */
@Composable
private fun ActiveTasksSubMenuModal(
    uiState: IsometricViewportUiState,
    onClose: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC0E0B14))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 24.dp)
            .testTag("active_tasks_submenu_modal")
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, Color(0xFF56CCF2), RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ACTIVE TASKS & STAFF ACTIVITY",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF56CCF2),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Live breakdown of what every staff member is doing & Task Blackboard queue",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_active_tasks_modal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Active Tasks Sub-Menu",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Latest Blackboard / Activity Event Banner (Relocated from Top HUD)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF56CCF2).copy(alpha = 0.14f))
                        .border(1.dp, Color(0xFF56CCF2).copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("active_tasks_latest_event_banner")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "LATEST ACTIVITY FEED",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF56CCF2)
                        )
                        Text(
                            text = uiState.lastPathSummary.ifBlank { uiState.blackboard.lastBlackboardEvent },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "STAFF ROSTER CURRENT ACTIONS (${uiState.foundingStaff.size})",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF4C44E)
                )

                Spacer(modifier = Modifier.height(6.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .testTag("active_tasks_staff_list")
                ) {
                    items(uiState.foundingStaff, key = { it.id }) { staff ->
                        val roleColor = Color(staff.role.badgeColorHex)
                        val activeTask = uiState.blackboard.tasks.firstOrNull {
                            it.taskId == staff.activeTaskId || it.claimedByStaffId == staff.id
                        }
                        val currentActionDescription = when {
                            activeTask != null ->
                                "Live Grid (${staff.gridX}, ${staff.gridY}) -> Claimed [${activeTask.type.code}] ${activeTask.type.displayName} @ Target (${activeTask.targetWorkCoord.x}, ${activeTask.targetWorkCoord.y})"
                            staff.activeTaskType != null ->
                                "Live Grid (${staff.gridX}, ${staff.gridY}) -> Executing [${staff.activeTaskType.code}] (${staff.aiState.shortLabel})"
                            else ->
                                "Live Grid (${staff.gridX}, ${staff.gridY}) • ${staff.aiState.shortLabel} • Ready for Task"
                        }

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.80f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, roleColor.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                .testTag("active_task_staff_row_${staff.id}")
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${staff.name} • ${if (staff.isOwner) "The Owner" else staff.species.displayName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(roleColor.copy(alpha = 0.20f))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Coord (${staff.gridX}, ${staff.gridY}) • ${staff.role.shortCode}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = roleColor,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                                Text(
                                    text = currentActionDescription,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF4CE0B3),
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "TASK BLACKBOARD QUEUE (${uiState.blackboard.tasks.size})",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF4C44E)
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (uiState.blackboard.tasks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "No open tasks on the Blackboard right now.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .testTag("active_tasks_blackboard_list")
                    ) {
                        items(uiState.blackboard.tasks, key = { it.taskId }) { task ->
                            val badgeColor = Color(task.type.badgeColorHex)
                            val assignedStaff = uiState.foundingStaff.firstOrNull {
                                it.id == task.claimedByStaffId || it.activeTaskId == task.taskId
                            }
                            val staffLiveCoordLabel = assignedStaff?.let {
                                "${it.name} @ (${it.gridX}, ${it.gridY})"
                            } ?: (task.claimedByStaffName ?: "OPEN")
                            val sourceCoordText = task.sourceCoord?.let { "Src (${it.x}, ${it.y}) -> " } ?: ""
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .border(1.dp, badgeColor.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "[${task.type.code}] ${task.type.displayName} • ${sourceCoordText}Target (${task.targetWorkCoord.x}, ${task.targetWorkCoord.y})",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = badgeColor,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = staffLiveCoordLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (assignedStaff != null || task.claimedByStaffName != null) {
                                        Color(0xFF4CE0B3)
                                    } else {
                                        Color(0xFFF4C44E)
                                    },
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Milestone 15.0 Section 3 — The Menu Pricing Dashboard:
 * Displays a `LazyColumn` of all active recipes (`Coffee`, `Cheeseburger`, `Pesto Pasta`,
 * `House Salad`, `Pizza`, `Tacos`, `Steak Frites`) with each recipe's `basePrice`, `currentPrice`,
 * markup percentage badge, and `-` and `+` buttons to adjust `currentPrice` from a 50% discount
 * up to a 200% markup, alongside live Pricing Elasticity telemetry (`averageMarkup`, Traffic Impact,
 * and Patience Drain Impact).
 */
@Composable
private fun MenuPricingDashboardModal(
    uiState: IsometricViewportUiState,
    onAdjustRecipePrice: (String, Int) -> Unit,
    onResetPricesToBase: () -> Unit,
    onUnlockRecipe: (String) -> Unit = {},
    onToggleRecipeOnActiveMenu: (String) -> Unit = {},
    onClose: () -> Unit
) {
    var selectedCategoryFilter by remember { mutableStateOf<RecipeCategory?>(null) }
    var filterMode by remember { mutableIntStateOf(0) } // 0 = Active Menu, 1 = Unlocked, 2 = All 98 Master Pool

    val averageMarkup = uiState.averageMarkup
    val markupPct = ((averageMarkup - 1f) * 100f).roundToInt()
    val markupSign = if (markupPct >= 0) "+" else ""
    val trafficRateFactor = uiState.effectiveTrafficRateFactor
    val patienceMarkupFactor = uiState.effectivePatienceMarkupFactor
    val markupColor = when {
        averageMarkup > 1.05f -> Color(0xFFFFB74D)
        averageMarkup < 0.95f -> Color(0xFF4CE0B3)
        else -> Color(0xFF56CCF2)
    }

    val availableArchetypeCategories = remember(
        uiState.activeRestaurantIndex,
        uiState.activeRestaurantArchetype
    ) {
        uiState.availableCatalogRecipes.map { it.category }.distinct()
    }

    val displayedRecipes = remember(
        selectedCategoryFilter,
        filterMode,
        uiState.activeRestaurantIndex,
        uiState.activeRestaurantArchetype,
        uiState.unlockedRecipeIds,
        uiState.activeMenuRecipeIds
    ) {
        uiState.availableCatalogRecipes.filter { recipe ->
            val categoryMatch = selectedCategoryFilter == null || recipe.category == selectedCategoryFilter
            val modeMatch = when (filterMode) {
                0 -> uiState.isRecipeOnActiveMenu(recipe)
                1 -> uiState.isRecipeUnlocked(recipe)
                else -> true
            }
            categoryMatch && modeMatch
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC0B0911))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
            .clickable(onClick = onClose)
            .testTag("menu_pricing_dashboard_modal")
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .clickable(enabled = false, onClick = {})
                .border(1.5.dp, Color(0xFF4CE0B3), RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "MENU CONFIGURATION & PRICING",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4CE0B3),
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "Active Menu: ${uiState.unlockedMenuRecipes.size} • Unlocked: ${uiState.allUnlockedRecipes.size}/${uiState.availableCatalogRecipes.size} (${uiState.activeRestaurantArchetype.displayName}) • Cash: $${uiState.cashBalance}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = onResetPricesToBase,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = Color(0xFFF4C44E)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(30.dp)
                                .testTag("reset_menu_prices_button")
                        ) {
                            Text(
                                text = "Reset Base",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("close_menu_pricing_modal_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Menu Pricing Modal",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Filter Mode & Category Tabs filtered to the active restaurant's archetype
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    val modeLabels = listOf(
                        0 to "Active Menu (${uiState.unlockedMenuRecipes.size})",
                        1 to "Unlocked (${uiState.allUnlockedRecipes.size})",
                        2 to "All ${uiState.activeRestaurantArchetype.displayName} (${uiState.availableCatalogRecipes.size})"
                    )
                    modeLabels.forEach { (idx, label) ->
                        FilterChip(
                            selected = filterMode == idx,
                            onClick = { filterMode = idx },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (filterMode == idx) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    FilterChip(
                        selected = selectedCategoryFilter == null,
                        onClick = { selectedCategoryFilter = null },
                        label = {
                            Text(
                                text = "All Categories",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    )
                    availableArchetypeCategories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategoryFilter == cat,
                            onClick = { selectedCategoryFilter = cat },
                            label = {
                                Text(
                                    text = cat.displayName,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Pricing Elasticity Telemetry Summary Banner
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, markupColor.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("menu_pricing_elasticity_banner")
                ) {
                    Column {
                        Text(
                            text = "AVG MENU MARKUP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "${"%.2f".format(averageMarkup)}x ($markupSign$markupPct%)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = markupColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "TRAFFIC SPAWN RATE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "${"%.2f".format(trafficRateFactor)}x (${uiState.restaurantArchetype.priceToleranceLabel})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (trafficRateFactor >= 1f) Color(0xFF4CE0B3) else Color(0xFFFF6B4A),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "PATIENCE DRAIN",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "${"%.2f".format(patienceMarkupFactor * uiState.restaurantArchetype.insidePatienceDrainMultiplier)}x Drain",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (patienceMarkupFactor <= 1f) Color(0xFF4CE0B3) else Color(0xFFFF6B4A),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .testTag("menu_pricing_recipes_list")
                ) {
                    items(displayedRecipes, key = { it.id }) { recipe ->
                        val isUnlocked = uiState.isRecipeUnlocked(recipe)
                        val isOnMenu = uiState.isRecipeOnActiveMenu(recipe)
                        val currentPrice = uiState.getRecipeCurrentPrice(recipe)
                        val basePrice = uiState.getRecipeBasePrice(recipe)
                        val minPrice = uiState.getRecipeMinAllowedPrice(recipe)
                        val maxPrice = uiState.getRecipeMaxAllowedPrice(recipe)
                        val effectiveCookTime = uiState.getRecipeEffectiveCookTime(recipe)
                        val itemMarkupRatio = currentPrice.toFloat() / basePrice.coerceAtLeast(1).toFloat()
                        val itemDiffPct = ((itemMarkupRatio - 1f) * 100f).roundToInt()
                        val itemSign = if (itemDiffPct >= 0) "+" else ""
                        val itemColor = when {
                            !isUnlocked -> Color(0xFF9E9E9E)
                            itemDiffPct > 0 -> Color(0xFFFFB74D)
                            itemDiffPct < 0 -> Color(0xFF4CE0B3)
                            else -> Color(0xFF56CCF2)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, itemColor.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("menu_price_card_${recipe.id}")
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = recipe.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(itemColor.copy(alpha = 0.18f))
                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "$itemSign$itemDiffPct%",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = itemColor,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                                Text(
                                    text = "Base: $$basePrice • Prep: ${"%.1f".format(recipe.prepTime)}s / Cook: ${"%.1f".format(effectiveCookTime)}s • ${recipe.ingredientsSummary}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (!isUnlocked) {
                                    val canAfford = uiState.cashBalance >= recipe.unlockCost
                                    Button(
                                        onClick = { onUnlockRecipe(recipe.id) },
                                        enabled = canAfford,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFF4C44E),
                                            contentColor = Color(0xFF1A1408)
                                        ),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .height(28.dp)
                                            .testTag("menu_unlock_recipe_${recipe.id}")
                                    ) {
                                        Text(
                                            text = "Unlock $${recipe.unlockCost}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                } else {
                                    Button(
                                        onClick = { onToggleRecipeOnActiveMenu(recipe.id) },
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isOnMenu) Color(0xFF2E4D44) else Color(0xFF3A334C),
                                            contentColor = if (isOnMenu) Color(0xFF4CE0B3) else Color(0xFFB0A8C8)
                                        ),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .height(26.dp)
                                            .testTag("toggle_active_menu_${recipe.id}")
                                    ) {
                                        Text(
                                            text = if (isOnMenu) "On Menu" else "Off Menu",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }

                                Button(
                                    onClick = { onAdjustRecipePrice(recipe.id, -2) },
                                    enabled = currentPrice > minPrice,
                                    contentPadding = PaddingValues(0.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .size(26.dp)
                                        .testTag("recipe_price_minus_${recipe.id}")
                                ) {
                                    Text(
                                        text = "-",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }

                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .width(44.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF141118))
                                        .border(1.dp, itemColor, RoundedCornerShape(6.dp))
                                        .padding(vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "$$currentPrice",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = itemColor,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }

                                Button(
                                    onClick = { onAdjustRecipePrice(recipe.id, +2) },
                                    enabled = currentPrice < maxPrice,
                                    contentPadding = PaddingValues(0.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF4CE0B3),
                                        contentColor = Color(0xFF10221C)
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .size(26.dp)
                                        .testTag("recipe_price_plus_${recipe.id}")
                                ) {
                                    Text(
                                        text = "+",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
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

/**
 * Milestone 15.2 Section 4 — The Friday Morning (06:00) Pause Hook Overlay Prompt:
 * When the in-game clock hits `FRIDAY` at `06:00` exactly, the game automatically pauses
 * and overlays this prompt: `"Schedule Next Week's Shifts"`.
 * Tapping the button opens `ScheduleMakerScreen` in `isSchedulingNextWeek = true` mode so the
 * resulting schedule is stored in `pendingNextWeekSchedule` and rolls over at midnight on Sunday.
 */
@Composable
fun FridayMorningSchedulePromptOverlay(
    uiState: IsometricViewportUiState,
    onScheduleNextWeekClicked: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD90A080F))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp)
            .testTag("friday_morning_schedule_prompt_overlay")
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1726)),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, Color(0xFFF4C44E), RoundedCornerShape(22.dp))
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF4C44E).copy(alpha = 0.18f))
                        .border(1.dp, Color(0xFFF4C44E), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "FRIDAY 06:00 AM • GAME CLOCK PAUSED",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFF4C44E),
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Text(
                    text = "Schedule Next Week's Shifts",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Text(
                    text = "Friday morning has arrived (${uiState.shiftCycle.hudDateBannerText} • 06:00). Build or Auto-Schedule ($50) next week's shift blocks now. Your confirmed schedule will be saved to pendingNextWeekSchedule and automatically overwrite the active schedule at midnight on Sunday!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD5CBE2)
                )

                Button(
                    onClick = onScheduleNextWeekClicked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF4C44E),
                        contentColor = Color(0xFF1F1605)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("schedule_next_week_shifts_prompt_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Schedule Next Week's Shifts",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Schedule Next Week's Shifts",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        softWrap = true,
                        overflow = TextOverflow.Visible
                    )
                }
            }
        }
    }
}

/**
 * Milestone 15.2 Sections 2 & 3 — Full-Screen `ScheduleMakerScreen` Composable & $50 Auto-Scheduler UI:
 * - Displays a 7-column weekly grid (`DayOfWeekCalendar.entries`: Mon–Sun) where rows represent each
 *   hired `StaffEntity` (`foundingStaff`).
 * - Allows tapping any `(StaffEntity, DayOfWeek)` cell to add, edit, or remove `ShiftBlock`s
 *   (e.g., `06:00–12:00` and `17:00–22:00` for a split shift).
 * - Includes the `"Auto-Schedule ($50)"` button that verifies `cashBalance >= 50`, deducts `$50`,
 *   and procedurally generates a valid `WeeklySchedule` covering `08:00–22:00` with at least 1 Cook
 *   and 1 Server while strictly enforcing `maxHoursBeforeBreak` (`5..8h`).
 * - Includes the `"Confirm & Save Schedule"` button that applies the `WeeklySchedule` (or saves it
 *   to `pendingNextWeekSchedule` when triggered on Friday) and resumes the game clock.
 */
@Composable
fun ScheduleMakerScreen(
    uiState: IsometricViewportUiState,
    onUpdateStaffDayShifts: (String, DayOfWeek, List<ShiftBlock>) -> Unit,
    onRunAutoScheduler: () -> Map<String, WeeklySchedule>?,
    onConfirmAndSaveSchedule: (Map<String, WeeklySchedule>) -> Unit,
    onClose: (() -> Unit)? = null
) {
    val isNextWeekMode = uiState.isSchedulingNextWeek && uiState.gameState == GameState.ACTIVE_GAMEPLAY
    val isFridayOrNextWeekFlow = isNextWeekMode ||
        uiState.isFridaySchedulePromptVisible ||
        uiState.shiftCycle.dayOfWeek == DayOfWeekCalendar.FRIDAY

    // Milestone 17.5 Section 5 & 6 — Initial Locked View vs Planning Mode:
    // On Friday (or when opening the Weekly Schedule during active gameplay), start in the Initial Locked View
    // displaying the current week's active schedule (`staff.weeklySchedule`) with all cells locked/grayed out.
    // Only when the player clicks "Create Next Week's Schedule" (or during Week 1 INITIAL_SCHEDULING) does
    // the screen enter Planning Mode (`isPlanningMode = true`).
    var isPlanningMode by remember(uiState.gameState, uiState.showScheduleMakerScreen) {
        mutableStateOf(uiState.gameState == GameState.INITIAL_SCHEDULING)
    }

    // Snapshot of the current week's locked schedule for "Copy Previous Week"
    val previousWeekSchedules = remember(uiState.foundingStaff) {
        uiState.foundingStaff.associate { staff ->
            staff.id to staff.weeklySchedule
        }
    }

    // Local working copy of the 7-day schedule per staff ID
    var workingSchedules by remember(
        uiState.foundingStaff,
        uiState.gameState
    ) {
        mutableStateOf(
            uiState.foundingStaff.associate { staff ->
                staff.id to staff.weeklySchedule
            }
        )
    }

    var editingCell by remember { mutableStateOf<Pair<StaffEntity, DayOfWeek>?>(null) }
    var inspectedCodexStaff by remember { mutableStateOf<StaffEntity?>(null) }
    var statusBannerText by remember(isPlanningMode, isFridayOrNextWeekFlow) {
        mutableStateOf(
            when {
                isPlanningMode ->
                    "Planning Mode Unlocked • Edit next week's shifts freely, tap 'Copy Previous Week' to clone last week, or use 'Auto-Schedule ($50)'!"
                isFridayOrNextWeekFlow ->
                    "Current Week Schedule (Locked) • Tap 'Create Next Week's Schedule' below to unlock the grid and plan next week's shifts."
                else ->
                    "Current Week Schedule (Locked) • Existing staff shifts are locked mid-week. Tap 'Create Next Week's Schedule' to plan ahead."
            }
        )
    }

    // Milestone 17.2 Section 4 — Dynamic Estimated Weekly Labor Cost ($X) based on scheduled hours & wages
    val estimatedWeeklyLaborCost = remember(workingSchedules, uiState.foundingStaff) {
        uiState.foundingStaff.sumOf { staff ->
            if (staff.isOwner) {
                0
            } else {
                val weekly = workingSchedules[staff.id] ?: staff.weeklySchedule
                val totalWeeklyHours = DayOfWeekCalendar.entries.sumOf { day ->
                    weekly.shiftsForDay(day).sumOf { it.durationHours }
                }
                totalWeeklyHours * staff.hourlyWage
            }
        }
    }

    // Live validation summary across all 7 days for Service Phase (08:00..22:00) & Break Rules
    val validationReport = remember(workingSchedules, uiState.foundingStaff) {
        evaluateScheduleCoverageAndBreaks(uiState.foundingStaff, workingSchedules)
    }

    Surface(
        color = Color(0xFF110E18),
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("schedule_maker_screen")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            // 1. Top Header Bar + Estimated Weekly Labor Cost Badge
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            uiState.gameState == GameState.INITIAL_SCHEDULING ->
                                "Week 1 Schedule Maker • Founding Roster"
                            isPlanningMode ->
                                "Next Week's Schedule Maker • Planning Mode (Unlocked)"
                            else ->
                                "Current Week Schedule (Locked View)"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isPlanningMode) Color(0xFF4CE0B3) else Color(0xFFF4C44E),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${uiState.shiftCycle.hudDateBannerText} • ${uiState.formattedInGameTime} • Cash Balance: $${uiState.cashBalance} • Roster: ${uiState.foundingStaff.size} Staff",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFF4C44E),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (onClose != null) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_schedule_maker_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Schedule Maker",
                            tint = Color.White
                        )
                    }
                }
            }

            // 1B. Milestone 17.2 Section 4 — Dynamic Estimated Weekly Labor Cost Banner at top of Weekly Schedule
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF261E35))
                    .border(1.dp, Color(0xFFF4C44E).copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("estimated_weekly_labor_cost_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF4C44E).copy(alpha = 0.22f))
                    ) {
                        Text(
                            text = "$",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF4C44E)
                        )
                    }
                    Text(
                        text = "Estimated Weekly Labor Cost: $$estimatedWeeklyLaborCost",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFF4C44E)
                    )
                }
                Text(
                    text = if (isPlanningMode) "Planning Mode Active" else "🔒 Current Week Locked",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isPlanningMode) Color(0xFF4CE0B3) else Color(0xFF9E94B2)
                )
            }

            // 2. Service Coverage (08:00–22:00) & Break Limit Validation Banner
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (validationReport.isFullyValid) {
                            Color(0xFF4CE0B3).copy(alpha = 0.14f)
                        } else {
                            Color(0xFFFFB74D).copy(alpha = 0.16f)
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = if (validationReport.isFullyValid) Color(0xFF4CE0B3) else Color(0xFFFFB74D),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = validationReport.headline,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (validationReport.isFullyValid) Color(0xFF4CE0B3) else Color(0xFFFFB74D),
                        softWrap = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = statusBannerText,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD5CBE2),
                        softWrap = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 3. 7-Day x StaffEntity Interactive Schedule Grid
            val horizontalGridScroll = rememberScrollState()
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1624)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF342D46), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp)
                ) {
                    // Column Headers: STAFF MEMBER | MON | TUE | WED | THU | FRI | SAT | SUN
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(horizontalGridScroll)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF251F33))
                            .padding(vertical = 8.dp, horizontal = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(184.dp)
                                .padding(horizontal = 6.dp)
                        ) {
                            Text(
                                text = "WORKER (TAP FOR CODEX)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF4CE0B3)
                            )
                        }
                        DayOfWeekCalendar.entries.forEach { day ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .width(126.dp)
                                    .padding(horizontal = 4.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = day.shortName.uppercase(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (day == DayOfWeekCalendar.FRIDAY ||
                                            day == DayOfWeekCalendar.SATURDAY ||
                                            day == DayOfWeekCalendar.SUNDAY
                                        ) {
                                            Color(0xFFF4C44E)
                                        } else {
                                            Color.White
                                        }
                                    )
                                    Text(
                                        text = "Traffic ${"%.1f".format(day.trafficMultiplier)}x",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFB8AECA),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Staff Rows
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.foundingStaff, key = { it.id }) { staff ->
                            val staffWeekly = workingSchedules[staff.id] ?: staff.weeklySchedule
                            // Milestone 17.5 Section 5:
                            // In the initial Friday view (!isPlanningMode), the entire schedule grid is completely locked (read-only / grayed out).
                            // Once the user clicks "Create Next Week's Schedule" (isPlanningMode == true), all rows unlock!
                            // (Mid-week outside Friday, newly hired workers with !staff.isScheduleLocked can still be edited.)
                            val isLockedExistingWorker = if (isPlanningMode) {
                                false
                            } else if (isFridayOrNextWeekFlow) {
                                true
                            } else {
                                staff.isScheduleLocked
                            }
                            val rowAlpha = if (isLockedExistingWorker) 0.56f else 1.0f

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(horizontalGridScroll)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isLockedExistingWorker) Color(0xFF191622) else Color(0xFF211C2D)
                                    )
                                    .border(
                                        1.dp,
                                        when {
                                            isLockedExistingWorker -> Color(0xFF2E283B)
                                            staff.isOwner -> Color(0xFFF4C44E).copy(alpha = 0.55f)
                                            else -> Color(0xFF4CE0B3).copy(alpha = 0.55f)
                                        },
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(vertical = 8.dp, horizontal = 6.dp)
                                    .testTag("schedule_row_${staff.id}")
                            ) {
                                // Clickable Portrait + Name Cell -> Opens Detailed Worker Codex Panel
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .width(184.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            inspectedCodexStaff = staff
                                        }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                        .testTag("schedule_worker_codex_${staff.id}")
                                ) {
                                    // Portrait Badge
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Color(staff.species.origin.badgeColorHex).copy(alpha = 0.25f * rowAlpha)
                                            )
                                            .border(
                                                1.5.dp,
                                                Color(staff.species.origin.badgeColorHex).copy(alpha = rowAlpha),
                                                CircleShape
                                            )
                                    ) {
                                        Text(
                                            text = staff.name.take(2).uppercase(),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White.copy(alpha = rowAlpha)
                                        )
                                    }

                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = staff.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = (if (staff.isOwner) Color(0xFFF4C44E) else Color.White)
                                                .copy(alpha = rowAlpha),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${staff.species.displayName} • ${staff.role.shortCode} • $${staff.hourlyWage}/hr",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF56CCF2).copy(alpha = rowAlpha),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = when {
                                                isLockedExistingWorker -> "🔒 Locked • Read-Only"
                                                isPlanningMode -> "✎ Planning Mode Unlocked"
                                                else -> "✎ New Hire • Editable"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isLockedExistingWorker) {
                                                Color(0xFF9E94B2)
                                            } else {
                                                Color(0xFF4CE0B3)
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                // 7 Day Cells for this StaffEntity
                                DayOfWeekCalendar.entries.forEach { day ->
                                    val dayBlocks = staffWeekly.shiftsForDay(day)
                                    val totalDayHours = dayBlocks.sumOf { it.durationHours }

                                    val cellBorderColor = when {
                                        isLockedExistingWorker -> Color(0xFF332D42)
                                        dayBlocks.isEmpty() -> Color(0xFF4A415E)
                                        dayBlocks.size >= 2 -> Color(0xFF56CCF2)
                                        else -> Color(0xFF4CE0B3).copy(alpha = 0.75f)
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .width(126.dp)
                                            .padding(horizontal = 4.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isLockedExistingWorker) Color(0xFF120F1A) else Color(0xFF16121F)
                                            )
                                            .border(1.5.dp, cellBorderColor, RoundedCornerShape(10.dp))
                                            .clickable(enabled = !isLockedExistingWorker) {
                                                editingCell = staff to day
                                            }
                                            .padding(horizontal = 6.dp, vertical = 6.dp)
                                            .testTag("schedule_cell_${staff.id}_${day.name.lowercase()}")
                                    ) {
                                        if (dayBlocks.isEmpty()) {
                                            Text(
                                                text = "OFF DUTY",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF8E82A6).copy(alpha = rowAlpha)
                                            )
                                            Text(
                                                text = if (isLockedExistingWorker) "🔒 Locked" else "Tap to +Shift",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF6B5F82).copy(alpha = rowAlpha),
                                                fontSize = 10.sp
                                            )
                                        } else {
                                            dayBlocks.forEach { block ->
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 1.dp)
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(
                                                            if (isLockedExistingWorker) {
                                                                Color(0xFF4A425A).copy(alpha = 0.25f)
                                                            } else {
                                                                Color(0xFF4CE0B3).copy(alpha = 0.16f)
                                                            }
                                                        )
                                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = block.formattedLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White.copy(alpha = rowAlpha),
                                                        fontSize = 10.sp,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                            }
                                            Text(
                                                text = if (isLockedExistingWorker) {
                                                    "🔒 ${totalDayHours}h Locked"
                                                } else if (dayBlocks.size >= 2) {
                                                    "Split • ${totalDayHours}h"
                                                } else {
                                                    "${totalDayHours}h Shift"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFB8AECA).copy(alpha = rowAlpha),
                                                fontSize = 10.sp,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Bottom Action Buttons (Milestone 17.5):
            // - "Copy Previous Week" (Disabled/grayed out in initial locked view; clickable in Planning Mode to clone previous week's shifts)
            // - "Auto-Schedule ($50)" (Disabled/grayed out in initial locked view; clickable in Planning Mode when cashBalance >= 50)
            // - Transition / Confirm Button:
            //     * Initial Locked View: "Create Next Week's Schedule" -> unlocks grid, initializes blank/default slate for new week, enters Planning Mode
            //     * Planning Mode: "Confirm and save schedule" -> saves schedule & resumes game clock
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Button 1: Copy Previous Week
                Button(
                    onClick = {
                        val copiedMap = previousWeekSchedules.mapValues { (_, prevSched) ->
                            WeeklySchedule(
                                schedule = DayOfWeekCalendar.entries.associateWith { day ->
                                    prevSched.shiftsForDay(day).map { it.copy() }
                                }
                            )
                        }
                        workingSchedules = copiedMap
                        copiedMap.forEach { (staffId, weekly) ->
                            DayOfWeekCalendar.entries.forEach { day ->
                                onUpdateStaffDayShifts(staffId, day, weekly.shiftsForDay(day))
                            }
                        }
                        statusBannerText = "Copied Previous Week's Schedule! All shifts and roles from the ongoing week have been cloned into Next Week's grid."
                    },
                    enabled = isPlanningMode,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF56CCF2),
                        contentColor = Color(0xFF0A1D26),
                        disabledContainerColor = Color(0xFF2D2738),
                        disabledContentColor = Color(0xFF706682)
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(0.95f)
                        .heightIn(min = 56.dp)
                        .testTag("copy_previous_week_button")
                ) {
                    Text(
                        text = "Copy Previous Week",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        softWrap = true,
                        overflow = TextOverflow.Visible
                    )
                }

                // Button 2: Auto-Schedule ($50) — Disabled & grayed out until in Planning Mode
                val canAffordAutoSchedule = uiState.cashBalance >= 50
                Button(
                    onClick = {
                        val generated = onRunAutoScheduler()
                        if (generated != null) {
                            workingSchedules = generated
                            statusBannerText = "Auto-Schedule ($50) complete! 100% 08:00–22:00 Cook & Server coverage with split-shift break compliance."
                        } else {
                            statusBannerText = "Insufficient funds for Auto-Schedule ($50 required • Balance: $${uiState.cashBalance})."
                        }
                    },
                    enabled = isPlanningMode && canAffordAutoSchedule,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF4C44E),
                        contentColor = Color(0xFF1F1605),
                        disabledContainerColor = Color(0xFF2D2738),
                        disabledContentColor = Color(0xFF706682)
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(0.95f)
                        .heightIn(min = 56.dp)
                        .testTag("auto_schedule_50_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Auto-Schedule ($50)",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Auto-Schedule ($50)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        softWrap = true,
                        overflow = TextOverflow.Visible
                    )
                }

                // Button 3: Transition ("Create Next Week's Schedule") -> Confirm ("Confirm and save schedule")
                Button(
                    onClick = {
                        if (!isPlanningMode) {
                            // Transition into Planning Mode: unlock grid & start with a blank slate for the new week
                            val blankNextWeekMap = uiState.foundingStaff.associate { staff ->
                                staff.id to WeeklySchedule(
                                    schedule = DayOfWeekCalendar.entries.associateWith { emptyList<ShiftBlock>() }
                                )
                            }
                            workingSchedules = blankNextWeekMap
                            isPlanningMode = true
                            statusBannerText = "Planning Mode Active • Grid unlocked with a fresh slate for Next Week! Tap cells to assign shifts, or tap 'Copy Previous Week'."
                        } else {
                            onConfirmAndSaveSchedule(workingSchedules)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPlanningMode) Color(0xFF4CE0B3) else Color(0xFFBB6BD9),
                        contentColor = if (isPlanningMode) Color(0xFF10221C) else Color(0xFF1B0C24)
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.25f)
                        .heightIn(min = 56.dp)
                        .testTag(
                            if (isPlanningMode) {
                                "confirm_and_save_schedule_button"
                            } else {
                                "create_next_week_schedule_button"
                            }
                        )
                ) {
                    Text(
                        text = if (isPlanningMode) {
                            "Confirm and save schedule"
                        } else {
                            "Create Next Week's Schedule"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        softWrap = true,
                        overflow = TextOverflow.Visible
                    )
                }
            }
        }
    }

    // 5. Cell ShiftBlock Editor Modal (Tap any cell to add, edit, or remove ShiftBlocks)
    editingCell?.let { (targetStaff, targetDay) ->
        val currentBlocks = workingSchedules[targetStaff.id]?.shiftsForDay(targetDay).orEmpty()
        ShiftCellEditorDialog(
            staff = targetStaff,
            day = targetDay,
            initialBlocks = currentBlocks,
            onSaveDayBlocks = { updatedBlocks ->
                val currentWeekly = workingSchedules[targetStaff.id] ?: targetStaff.weeklySchedule
                val nextDayMap = currentWeekly.schedule.toMutableMap().apply {
                    put(targetDay, updatedBlocks)
                }
                val nextWeekly = WeeklySchedule(nextDayMap)
                workingSchedules = workingSchedules.toMutableMap().apply {
                    put(targetStaff.id, nextWeekly)
                }
                onUpdateStaffDayShifts(targetStaff.id, targetDay, updatedBlocks)
                statusBannerText = "Updated ${targetStaff.name}'s ${targetDay.displayName} schedule (${updatedBlocks.size} block(s))."
                editingCell = null
            },
            onCopyDayBlocksToAllWeek = { updatedBlocks ->
                val allDaysMap = DayOfWeekCalendar.entries.associateWith { updatedBlocks }
                val nextWeekly = WeeklySchedule(allDaysMap)
                workingSchedules = workingSchedules.toMutableMap().apply {
                    put(targetStaff.id, nextWeekly)
                }
                DayOfWeekCalendar.entries.forEach { d ->
                    onUpdateStaffDayShifts(targetStaff.id, d, updatedBlocks)
                }
                statusBannerText = "Applied ${targetStaff.name}'s shift blocks across all 7 days (Mon–Sun)!"
                editingCell = null
            },
            onDismiss = { editingCell = null }
        )
    }

    // 6. Milestone 17.2 Section 4 — Worker Codex Link Modal (Opens when clicking a worker's portrait or name in the Weekly Schedule)
    inspectedCodexStaff?.let { staff ->
        WorkerScheduleCodexDialog(
            staff = staff,
            weeklySchedule = workingSchedules[staff.id] ?: staff.weeklySchedule,
            onDismiss = { inspectedCodexStaff = null }
        )
    }
}

@Composable
private fun WorkerScheduleCodexDialog(
    staff: StaffEntity,
    weeklySchedule: WeeklySchedule,
    onDismiss: () -> Unit
) {
    val species = staff.species
    val originAccent = Color(species.origin.badgeColorHex)
    val totalWeeklyHours = DayOfWeekCalendar.entries.sumOf { day ->
        weeklySchedule.shiftsForDay(day).sumOf { it.durationHours }
    }
    val weeklyWageCost = if (staff.isOwner) 0 else totalWeeklyHours * staff.hourlyWage

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD909070F))
            .clickable(onClick = onDismiss)
            .padding(18.dp)
            .testTag("worker_schedule_codex_dialog")
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1728)),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false, onClick = {})
                .border(2.dp, originAccent, RoundedCornerShape(22.dp))
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(originAccent.copy(alpha = 0.24f))
                                .border(2.dp, originAccent, CircleShape)
                        ) {
                            Text(
                                text = staff.name.take(2).uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                        Column {
                            Text(
                                text = "WORKER CODEX • ${species.origin.displayName.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = originAccent
                            )
                            Text(
                                text = "${staff.name} (${species.displayName})",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_worker_codex_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Worker Codex",
                            tint = Color.White
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF130F1D))
                        .border(1.dp, originAccent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Role: ${staff.role.displayLabel} • Wage: $${staff.hourlyWage}/hr • Weekly Est: $$weeklyWageCost (${totalWeeklyHours}h)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF4C44E)
                    )
                    Text(
                        text = "Cooking Skill: ${staff.cookingSkill}/99 (XP: ${"%.2f".format(staff.cookingSkillXp)}/1.00)  •  Service Skill: ${staff.serviceSkill}/99 (XP: ${"%.2f".format(staff.serviceSkillXp)}/1.00)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
                    )
                    Text(
                        text = "Move Speed: ${species.moveSpeedMultiplier}x  •  Carry Capacity: ${species.carryCapacity}  •  Morale: ${staff.moralePercent}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF56CCF2)
                    )
                    Text(
                        text = "Passive Species Buff: ${species.passiveSpeciesBuffLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CE0B3)
                    )
                    Text(
                        text = "Origin Perk (${species.origin.displayName}): ${species.origin.factionPassive}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD5CEE4)
                    )
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = originAccent,
                        contentColor = Color(0xFF120F1A)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Back to Weekly Schedule",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

private data class ScheduleValidationReport(
    val isFullyValid: Boolean,
    val headline: String
)

private fun evaluateScheduleCoverageAndBreaks(
    roster: List<StaffEntity>,
    schedules: Map<String, WeeklySchedule>
): ScheduleValidationReport {
    if (roster.isEmpty()) {
        return ScheduleValidationReport(false, "Roster is empty")
    }

    var uncoveredServiceHours = 0
    for (day in DayOfWeekCalendar.entries) {
        for (hour in 8 until 22) {
            val activeStaff = roster.filter { staff ->
                val weekly = schedules[staff.id] ?: staff.weeklySchedule
                weekly.isScheduledAtHour(day, hour)
            }
            val hasCook = activeStaff.any {
                it.role == StaffRole.BOH_COOK || it.role == StaffRole.ANY || it.isOwner
            }
            val hasServer = activeStaff.any {
                it.role == StaffRole.FOH_SERVER || it.role == StaffRole.ANY || it.isOwner
            }
            if (!hasCook || !hasServer) {
                uncoveredServiceHours++
            }
        }
    }

    return if (uncoveredServiceHours == 0) {
        ScheduleValidationReport(
            isFullyValid = true,
            headline = "✓ All 7 Days Covered (08:00–22:00 Cook & Server)"
        )
    } else {
        ScheduleValidationReport(
            isFullyValid = false,
            headline = "⚠ $uncoveredServiceHours Service Hour(s) (08:00–22:00) Missing Cook or Server Coverage"
        )
    }
}

@Composable
private fun ShiftCellEditorDialog(
    staff: StaffEntity,
    day: DayOfWeek,
    initialBlocks: List<ShiftBlock>,
    onSaveDayBlocks: (List<ShiftBlock>) -> Unit,
    onCopyDayBlocksToAllWeek: (List<ShiftBlock>) -> Unit,
    onDismiss: () -> Unit
) {
    var blocks by remember(staff.id, day, initialBlocks) {
        mutableStateOf(initialBlocks.sortedBy { it.startTime })
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC09070D))
            .clickable(onClick = onDismiss)
            .padding(16.dp)
            .testTag("shift_cell_editor_dialog")
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E192B)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false, onClick = {})
                .border(2.dp, Color(0xFF56CCF2), RoundedCornerShape(20.dp))
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${staff.name} • ${day.displayName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Continuous Shift Worker • Role: ${staff.role.displayLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF4C44E)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Cell Editor",
                            tint = Color.White
                        )
                    }
                }

                // Quick Split-Shift & Coverage Presets
                Text(
                    text = "QUICK SHIFT PRESETS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CE0B3)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            blocks = listOf(
                                ShiftBlock(startTime = 6, endTime = 12),
                                ShiftBlock(startTime = 17, endTime = 22)
                            )
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E2640)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preset_split_6_12_17_22_button")
                    ) {
                        Text(
                            text = "Split 06–12 & 17–22",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF4CE0B3),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            softWrap = true,
                            overflow = TextOverflow.Visible
                        )
                    }
                    Button(
                        onClick = {
                            blocks = listOf(ShiftBlock(8, 16))
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E2640)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preset_break_safe_split_button")
                    ) {
                        Text(
                            text = "Standard 08–16 (8h)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF4C44E),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            softWrap = true,
                            overflow = TextOverflow.Visible
                        )
                    }
                    Button(
                        onClick = { blocks = emptyList() },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A2028)),
                        modifier = Modifier.testTag("clear_day_shifts_button")
                    ) {
                        Text(
                            text = "Day Off",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFF8A80),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            softWrap = true,
                            overflow = TextOverflow.Visible
                        )
                    }
                }

                // Individual ShiftBlock List with Start/End Hour Steppers + Delete Button
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (blocks.isEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF14111C))
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "No ShiftBlocks scheduled for ${day.displayName} (Day Off). Tap '+ Add ShiftBlock' below.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFB8AECA),
                                softWrap = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        blocks.forEachIndexed { idx, block ->
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF14111C))
                                    .border(
                                        1.5.dp,
                                        Color(0xFF4CE0B3).copy(alpha = 0.55f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                // Header Row: Shift Title + Delete Button
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Shift #${idx + 1}: ${block.formattedLabel} (${block.durationHours}h)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        softWrap = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            blocks = blocks.filterIndexed { i, _ -> i != idx }
                                        },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .testTag("remove_shift_block_${idx}_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Remove ShiftBlock",
                                            tint = Color(0xFFFF5252),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "Continuous Shift Block (${block.durationHours}h scheduled)",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF4CE0B3),
                                    softWrap = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                // Row 1: [ - 1h ]  Start: 06:00  [ + 1h ] (Arrangement.SpaceEvenly)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Button(
                                        onClick = {
                                            val nextStart = (block.startTime - 1).coerceAtLeast(0)
                                            blocks = blocks.toMutableList().apply {
                                                set(idx, block.copy(startTime = nextStart))
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF2B243A),
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .height(38.dp)
                                            .testTag("shift_block_${idx}_start_minus_1h")
                                    ) {
                                        Text(
                                            text = "- 1h",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Text(
                                        text = "Start: %02d:00".format(block.startTime),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF56CCF2)
                                    )

                                    Button(
                                        onClick = {
                                            val nextStart = (block.startTime + 1).coerceAtMost(block.endTime - 1)
                                            blocks = blocks.toMutableList().apply {
                                                set(idx, block.copy(startTime = nextStart))
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF2B243A),
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .height(38.dp)
                                            .testTag("shift_block_${idx}_start_plus_1h")
                                    ) {
                                        Text(
                                            text = "+ 1h",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                // Row 2: [ - 1h ]   End: 22:00   [ + 1h ] (Arrangement.SpaceEvenly)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Button(
                                        onClick = {
                                            val nextEnd = (block.endTime - 1).coerceAtLeast(block.startTime + 1)
                                            blocks = blocks.toMutableList().apply {
                                                set(idx, block.copy(endTime = nextEnd))
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF2B243A),
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .height(38.dp)
                                            .testTag("shift_block_${idx}_end_minus_1h")
                                    ) {
                                        Text(
                                            text = "- 1h",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Text(
                                        text = "End: %02d:00".format(block.endTime),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFF4C44E)
                                    )

                                    Button(
                                        onClick = {
                                            val nextEnd = (block.endTime + 1).coerceAtMost(24)
                                            blocks = blocks.toMutableList().apply {
                                                set(idx, block.copy(endTime = nextEnd))
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF2B243A),
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .height(38.dp)
                                            .testTag("shift_block_${idx}_end_plus_1h")
                                    ) {
                                        Text(
                                            text = "+ 1h",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Add ShiftBlock Button
                    Button(
                        onClick = {
                            val lastEnd = blocks.maxOfOrNull { it.endTime } ?: 5
                            val newStart = if (blocks.isEmpty()) 6 else (lastEnd + 2).coerceAtMost(21)
                            val newEnd = (newStart + 5).coerceAtMost(22)
                            if (newEnd > newStart) {
                                blocks = (blocks + ShiftBlock(newStart, newEnd)).sortedBy { it.startTime }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF292238),
                            contentColor = Color(0xFF56CCF2)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_shift_block_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add ShiftBlock",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add ShiftBlock",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            softWrap = true,
                            overflow = TextOverflow.Visible
                        )
                    }
                }

                // Save / Apply to All 7 Days Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { onCopyDayBlocksToAllWeek(blocks) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF332B45),
                            contentColor = Color(0xFFF4C44E)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("apply_shift_to_all_days_button")
                    ) {
                        Text(
                            text = "Apply to Mon–Sun",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            softWrap = true,
                            overflow = TextOverflow.Visible
                        )
                    }
                    Button(
                        onClick = { onSaveDayBlocks(blocks) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CE0B3),
                            contentColor = Color(0xFF10221C)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("save_day_shift_blocks_button")
                    ) {
                        Text(
                            text = "Save ${day.shortName}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            softWrap = true,
                            overflow = TextOverflow.Visible
                        )
                    }
                }
            }
        }
    }
}

/**
 * Milestone 15.5 Section 4 — Call-Out Resolution UI Modal (`CallOutModal`):
 * Appears when `GameState.CALL_OUT_RESOLUTION` is triggered at `shift.startTime` (2% RNG chance).
 * Displays `"🚨 [Staff Name] called out sick for their [Start]-[End] shift!"` and offers 3 resolution buttons:
 * 1. `Call in Coverage (2.0x Pay)`
 * 2. `Temp Agency ($100 Flat Fee)`
 * 3. `Player Manual Override`
 */
@Composable
fun CallOutModal(
    callOutEvent: CallOutEvent,
    cashBalance: Int,
    offDutyStaffCount: Int,
    onCallInCoverage: () -> Unit,
    onHireTempAgency: () -> Unit,
    onManualOverride: () -> Unit,
    modifier: Modifier = Modifier
) {
    Dialog(
        onDismissRequest = { /* Mandatory resolution choice */ }
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF171321),
            tonalElevation = 10.dp,
            border = BorderStroke(1.8.dp, Color(0xFFFF5252)),
            modifier = modifier
                .fillMaxWidth()
                .testTag("call_out_resolution_modal")
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Text(
                    text = "🚨 ${callOutEvent.staffName} called out sick for their ${callOutEvent.formattedShiftWindow} shift!",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFF6B6B),
                    softWrap = true,
                    overflow = TextOverflow.Visible,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Game Paused • Choose how to handle this open ${callOutEvent.dayOfWeek.displayName} shift (${callOutEvent.formattedShiftWindow}):",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD5CEE4),
                    softWrap = true,
                    overflow = TextOverflow.Visible,
                    modifier = Modifier.fillMaxWidth()
                )

                // Option 1: Call in Coverage (2.0x Pay)
                Button(
                    onClick = onCallInCoverage,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2D9CDB),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("callout_option_coverage_button")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Call in Coverage (2.0x Pay)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            softWrap = true,
                            overflow = TextOverflow.Visible
                        )
                        Text(
                            text = if (offDutyStaffCount > 0) {
                                "Spawns a random off-duty worker ($offDutyStaffCount available) at double hourly wage"
                            } else {
                                "No off-duty staff available — Owner will cover if selected"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.88f),
                            textAlign = TextAlign.Center,
                            softWrap = true,
                            overflow = TextOverflow.Visible
                        )
                    }
                }

                // Option 2: Temp Agency ($100 Flat Fee)
                Button(
                    onClick = onHireTempAgency,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF4C44E),
                        contentColor = Color(0xFF1A1408)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("callout_option_temp_agency_button")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Temp Agency ($100 Flat Fee)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            softWrap = true,
                            overflow = TextOverflow.Visible
                        )
                        Text(
                            text = "Deducts $100 (Cash: $$cashBalance) • Spawns generic Temp Worker (Cook 5, Serve 5)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF1A1408).copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                            softWrap = true,
                            overflow = TextOverflow.Visible
                        )
                    }
                }

                // Option 3: Player Manual Override
                OutlinedButton(
                    onClick = onManualOverride,
                    border = BorderStroke(1.4.dp, Color(0xFF9BA5B8)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFE6E1F0)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("callout_option_manual_override_button")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Player Manual Override",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            softWrap = true,
                            overflow = TextOverflow.Visible
                        )
                        Text(
                            text = "Leaves the spot empty — The Owner covers the slack",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFB5AEC4),
                            textAlign = TextAlign.Center,
                            softWrap = true,
                            overflow = TextOverflow.Visible
                        )
                    }
                }
            }
        }
    }
}

/**
 * Milestone 16.1 Section 4 — The Recipe Shop UI (`RecipeShopScreen`):
 * - Accessible from the Restaurant Command Menu.
 * - Horizontal scrolling Tabs for all 9 categories (`Burgers & Sandwiches`, `Sides & Appetizers`,
 *   `Salads`, `Italian & Pizza`, `Steakhouse & Mains`, `Soups`, `Breakfast`, `Desserts`, `Beverages`).
 * - Displays recipes as polished `Card` elements showing Recipe Name, list of Ingredients,
 *   required appliances (with speed multiplier details), base Dish Price, and a bold Unlock Cost button.
 * - If purchased (cash deducted), changes the button to a disabled `"Unlocked"` state and adds
 *   the dish to the active menu (`uiState.unlockedRecipeIds`).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipeShopScreen(
    uiState: IsometricViewportUiState,
    onUnlockRecipe: (String) -> Unit,
    onToggleRecipeOnActiveMenu: (String) -> Unit = {},
    onClose: () -> Unit
) {
    // Milestone 18.5 Section 2 — Recipe UI Filtering (Menu & Unlocks):
    // Check activeRestaurantIndex and filter displayed recipes strictly to those tagged
    // with the current active restaurant's Archetype (`allowedArchetype == activeRestaurantArchetype`).
    val archetypeRecipes = remember(
        uiState.activeRestaurantIndex,
        uiState.activeRestaurantArchetype,
        uiState.ownedRestaurants
    ) {
        uiState.availableCatalogRecipes
    }
    val categories = remember(archetypeRecipes) {
        archetypeRecipes.map { it.category }.distinct()
    }
    var selectedCategory by remember(uiState.activeRestaurantIndex, uiState.activeRestaurantArchetype) {
        mutableStateOf<RecipeCategory?>(null)
    }
    val recipesInCategory = remember(selectedCategory, archetypeRecipes) {
        if (selectedCategory == null) {
            archetypeRecipes
        } else {
            archetypeRecipes.filter { it.category == selectedCategory }
        }
    }

    Dialog(onDismissRequest = onClose) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xF5161224)),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 420.dp, max = 660.dp)
                .border(1.5.dp, Color(0xFFF4C44E), RoundedCornerShape(22.dp))
                .testTag("recipe_shop_screen")
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "RECIPE SHOP (${uiState.activeRestaurantArchetype.displayName.uppercase()})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF4C44E)
                        )
                        Text(
                            text = "Cash: $${uiState.cashBalance} • Unlocked: ${uiState.allUnlockedRecipes.size}/${archetypeRecipes.size} • On Menu: ${uiState.unlockedMenuRecipes.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF4CE0B3)
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_recipe_shop_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Recipe Shop",
                            tint = Color.White
                        )
                    }
                }

                // Horizontal Scrolling Category Tabs (Only categories present in the active Archetype)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .testTag("recipe_shop_category_tabs")
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = {
                            Text(
                                text = "All ${uiState.activeRestaurantArchetype.displayName} (${uiState.allUnlockedRecipes.size}/${archetypeRecipes.size})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selectedCategory == null) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFF4C44E),
                            selectedLabelColor = Color(0xFF1A1408),
                            containerColor = Color(0xFF241E38),
                            labelColor = Color(0xFFE6E1F0)
                        ),
                        modifier = Modifier.testTag("recipe_tab_all")
                    )
                    categories.forEach { category ->
                        val isSelected = category == selectedCategory
                        val catRecipes = archetypeRecipes.filter { it.category == category }
                        val unlockedInCat = catRecipes.count { uiState.isRecipeUnlocked(it) }
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = category },
                            label = {
                                Text(
                                    text = "${category.displayName} ($unlockedInCat/${catRecipes.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFF4C44E),
                                selectedLabelColor = Color(0xFF1A1408),
                                containerColor = Color(0xFF241E38),
                                labelColor = Color(0xFFE6E1F0)
                            ),
                            modifier = Modifier.testTag("recipe_tab_${category.name.lowercase()}")
                        )
                    }
                }

                // Recipe Cards List
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("recipe_shop_list")
                ) {
                    items(recipesInCategory, key = { it.id }) { recipe ->
                        val isUnlocked = uiState.isRecipeUnlocked(recipe)
                        val isOnMenu = uiState.isRecipeOnActiveMenu(recipe)
                        val canAfford = uiState.cashBalance >= recipe.unlockCost

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isUnlocked) Color(0xFF1F2B28) else Color(0xFF211C32)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = if (isUnlocked) Color(0xFF4CE0B3) else Color(0xFF3E355A),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .testTag("recipe_card_${recipe.id}")
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = recipe.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isUnlocked) Color(0xFF4CE0B3) else Color.White,
                                            softWrap = true,
                                            overflow = TextOverflow.Visible
                                        )
                                        Text(
                                            text = "Sell Price: $${recipe.sellPrice} • Prep: ${"%.1f".format(recipe.prepTime)}s • Cook: ${"%.1f".format(recipe.cookTime)}s",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFF4C44E)
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (isUnlocked) {
                                            Button(
                                                onClick = { onToggleRecipeOnActiveMenu(recipe.id) },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (isOnMenu) Color(0xFF2E4D44) else Color(0xFF3A334C),
                                                    contentColor = if (isOnMenu) Color(0xFF4CE0B3) else Color(0xFFB0A8C8)
                                                ),
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                modifier = Modifier.testTag("shop_toggle_menu_button_${recipe.id}")
                                            ) {
                                                Text(
                                                    text = if (isOnMenu) "On Menu ✓" else "Off Menu",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        } else {
                                            Button(
                                                onClick = { onUnlockRecipe(recipe.id) },
                                                enabled = canAfford,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFFF4C44E),
                                                    contentColor = Color(0xFF1A1408),
                                                    disabledContainerColor = Color(0xFF3A334C),
                                                    disabledContentColor = Color(0xFF8C84A3)
                                                ),
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                modifier = Modifier.testTag("unlock_recipe_button_${recipe.id}")
                                            ) {
                                                Text(
                                                    text = "Unlock • $${recipe.unlockCost}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }
                                    }
                                }

                                // Ingredients List
                                Text(
                                    text = "Ingredients: ${recipe.ingredients.joinToString(", ") { ing ->
                                        val stock = uiState.inventory.getNamedCount(ing)
                                        "$ing ($stock)"
                                    }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD5CEE4),
                                    softWrap = true,
                                    overflow = TextOverflow.Visible
                                )

                                // Required Appliances & Speed Multipliers
                                Text(
                                    text = "Appliances: ${recipe.applianceFlowSummary}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF56CCF2),
                                    softWrap = true,
                                    overflow = TextOverflow.Visible
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Milestone 16.2 & 18.1 — "Choose Your Concept" Boot UI Sequence (`NewGameSetupScreen`):
 * Displayed when no save exists in local storage, halting before loading the isometric grid.
 * Requires the player to select one of the 4 [RestaurantArchetype] options (`FAST_FOOD`,
 * `COFFEE_SHOP`, `FINE_DINING`, `PIZZERIA`), displays each archetype's starting cash, starting
 * grid shape, and tile expansion cost multiplier, and permanently locks that concept into the save file.
 */
@Composable
fun NewGameSetupScreen(
    initialRestaurantName: String = "Monster Girl Bistro",
    initialArchetype: RestaurantArchetype = RestaurantArchetype.FAST_FOOD,
    onStartGame: (String, RestaurantArchetype) -> Unit
) {
    var restaurantNameInput by remember(initialRestaurantName) {
        mutableStateOf(initialRestaurantName)
    }
    var selectedArchetype by remember(initialArchetype) {
        mutableStateOf(initialArchetype)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF50A0812))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
            .testTag("new_game_setup_screen")
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF181424)),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .border(2.dp, Color(0xFFF4C44E), RoundedCornerShape(22.dp))
                .testTag("choose_your_concept_card")
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(
                    text = "CHOOSE YOUR CONCEPT",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFF4C44E)
                )
                Text(
                    text = "Select one of the 4 restaurant archetypes to define your starting capital, initial floor layout, and parcel expansion cost. This choice is permanently saved to your establishment.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD5CEE4)
                )

                OutlinedTextField(
                    value = restaurantNameInput,
                    onValueChange = { restaurantNameInput = it },
                    label = { Text("Restaurant Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("restaurant_name_input")
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RestaurantArchetype.entries.forEach { archetype ->
                        val isSelected = archetype == selectedArchetype
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color(0xFF28203E) else Color(0xFF201A30)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) Color(0xFF4CE0B3) else Color(0xFF3E355A),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedArchetype = archetype }
                                .testTag("archetype_card_${archetype.name.lowercase()}")
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = archetype.displayName.uppercase(),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isSelected) Color(0xFF4CE0B3) else Color.White
                                    )
                                    Text(
                                        text = "Start Cash: $${archetype.startCash}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF4C44E)
                                    )
                                }
                                Text(
                                    text = "Starting Grid: ${archetype.startingGridDescription}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFD5CEE4)
                                )
                                Text(
                                    text = "Tile Expansion Cost: ${archetype.expansionCostLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF56CCF2)
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        onStartGame(
                            restaurantNameInput.trim().ifBlank { "Monster Girl Bistro" },
                            selectedArchetype
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CE0B3),
                        contentColor = Color(0xFF10221C)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("start_game_button")
                ) {
                    Text(
                        text = "Launch ${selectedArchetype.displayName} ($${selectedArchetype.startCash})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

/**
 * Milestone 18.4 Sections 2 & 3 — The City Map UI & Expansion Purchasing Logic:
 * - Displays all city lots from [CityMapLotSpec.defaultCityLots].
 * - Owned Lots: Show the Archetype icon and Name. Tapping it instantly loads that [RestaurantInstance] onto the screen.
 * - Empty Lots: Tapping an empty lot opens a Purchase Prompt allowing the player to choose a [RestaurantArchetype]
 *   and pay the global franchise fee:
 *   - COFFEE_SHOP: $75,000
 *   - FAST_FOOD: $100,000
 *   - PIZZERIA: $150,000
 *   - FINE_DINING: $350,000
 */
@Composable
private fun CityMapModalOverlay(
    uiState: IsometricViewportUiState,
    onSelectOwnedRestaurant: (Int) -> Unit,
    onPurchaseEmptyLot: (Int, RestaurantArchetype, String) -> Unit,
    onClose: () -> Unit
) {
    var selectedEmptyLotForPurchase by remember { mutableStateOf<CityMapLotSpec?>(null) }
    var purchaseArchetype by remember { mutableStateOf(RestaurantArchetype.COFFEE_SHOP) }
    var customBranchName by remember { mutableStateOf("") }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD9090710))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
            .testTag("city_map_modal_overlay")
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF171324)),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .heightIn(max = 680.dp)
                .border(2.dp, Color(0xFFF4C44E), RoundedCornerShape(22.dp))
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = "FRANCHISE CITY MAP",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF4C44E)
                        )
                        Text(
                            text = "Global Cash: $${uiState.cashBalance} • Owned Locations: ${uiState.ownedRestaurants.size}/${CityMapLotSpec.defaultCityLots.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF4CE0B3)
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_city_map_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close City Map",
                            tint = Color.White
                        )
                    }
                }

                Text(
                    text = "Tap an owned restaurant lot to instantly switch active operations, or tap an empty commercial lot to expand your franchise empire.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD5CEE4)
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                ) {
                    items(CityMapLotSpec.defaultCityLots, key = { it.lotIndex }) { lot ->
                        val ownedIndex = uiState.ownedRestaurants.indexOfFirst { it.lotIndex == lot.lotIndex }
                        val ownedInstance = if (ownedIndex >= 0) uiState.ownedRestaurants[ownedIndex] else null
                        val isActiveLot = ownedIndex == uiState.activeRestaurantIndex && ownedInstance != null

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = when {
                                    isActiveLot -> Color(0xFF282242)
                                    ownedInstance != null -> Color(0xFF211C34)
                                    else -> Color(0xFF1A1628)
                                }
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isActiveLot) 2.dp else 1.dp,
                                    color = when {
                                        isActiveLot -> Color(0xFF4CE0B3)
                                        ownedInstance != null -> Color(0xFFF4C44E)
                                        else -> Color(0xFF3E355A)
                                    },
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    if (ownedInstance != null) {
                                        onSelectOwnedRestaurant(ownedIndex)
                                    } else {
                                        purchaseArchetype = RestaurantArchetype.COFFEE_SHOP
                                        customBranchName = "${lot.districtName} ${RestaurantArchetype.COFFEE_SHOP.displayName}"
                                        selectedEmptyLotForPurchase = lot
                                    }
                                }
                                .testTag("city_lot_card_${lot.lotIndex}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (ownedInstance != null) Color(0xFF32294E) else Color(0xFF251F38)
                                            )
                                    ) {
                                        Text(
                                            text = ownedInstance?.restaurantArchetype?.iconEmoji ?: "🏗️",
                                            fontSize = 24.sp
                                        )
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "Lot #${lot.lotIndex + 1} • ${lot.districtName} (${lot.addressLabel})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFB3A8CC)
                                        )
                                        if (ownedInstance != null) {
                                            Text(
                                                text = ownedInstance.restaurantName,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                            Text(
                                                text = "${ownedInstance.restaurantArchetype.displayName} • ${ownedInstance.staffRoster.size} Staff • ★ ${"%.1f".format(ownedInstance.reputationStars)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF4CE0B3)
                                            )
                                        } else {
                                            Text(
                                                text = "EMPTY COMMERCIAL LOT",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFF4C44E)
                                            )
                                            Text(
                                                text = "Available for Franchise Expansion ($75k – $350k)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFD5CEE4)
                                            )
                                        }
                                    }
                                }

                                if (ownedInstance != null) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isActiveLot) Color(0xFF4CE0B3) else Color(0xFF352C52)
                                    ) {
                                        Text(
                                            text = if (isActiveLot) "ACTIVE" else "LOAD LOT",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isActiveLot) Color(0xFF0E221B) else Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFFF4C44E)
                                    ) {
                                        Text(
                                            text = "BUY LOT",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF1F1605),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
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

    // Empty Lot Purchase Prompt Modal
    selectedEmptyLotForPurchase?.let { targetLot ->
        val fee = purchaseArchetype.franchiseFee
        val canAfford = uiState.cashBalance >= fee

        Dialog(onDismissRequest = { selectedEmptyLotForPurchase = null }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C172B)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFFF4C44E), RoundedCornerShape(20.dp))
                    .testTag("purchase_franchise_lot_dialog")
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp)
                ) {
                    Text(
                        text = "PURCHASE LOT #${targetLot.lotIndex + 1}: ${targetLot.districtName.uppercase()}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFF4C44E)
                    )
                    Text(
                        text = "Select the restaurant archetype to construct on ${targetLot.addressLabel}. Each location maintains its own independent grid, staff roster, and local inventory.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD5CEE4)
                    )

                    OutlinedTextField(
                        value = customBranchName,
                        onValueChange = { customBranchName = it },
                        label = { Text("Franchise Location Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("franchise_branch_name_input")
                    )

                    val orderedArchetypes = listOf(
                        RestaurantArchetype.COFFEE_SHOP,
                        RestaurantArchetype.FAST_FOOD,
                        RestaurantArchetype.PIZZERIA,
                        RestaurantArchetype.FINE_DINING
                    )

                    orderedArchetypes.forEach { archetype ->
                        val isSelected = purchaseArchetype == archetype
                        val affordable = uiState.cashBalance >= archetype.franchiseFee
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color(0xFF2C2346) else Color(0xFF211B34)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) Color(0xFF4CE0B3) else Color(0xFF3E355A),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    purchaseArchetype = archetype
                                    customBranchName = "${targetLot.districtName} ${archetype.displayName}"
                                }
                                .testTag("franchise_archetype_option_${archetype.name.lowercase()}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${archetype.iconEmoji} ${archetype.displayName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color(0xFF4CE0B3) else Color.White
                                    )
                                    Text(
                                        text = "Base Grid: ${archetype.startingGridDescription}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFB3A8CC)
                                    )
                                }
                                Text(
                                    text = "$${"%,d".format(archetype.franchiseFee)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (affordable) Color(0xFFF4C44E) else Color(0xFFFF6B6B)
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = { selectedEmptyLotForPurchase = null },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cancel_franchise_purchase_button")
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                onPurchaseEmptyLot(
                                    targetLot.lotIndex,
                                    purchaseArchetype,
                                    customBranchName.trim()
                                )
                                selectedEmptyLotForPurchase = null
                            },
                            enabled = canAfford,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4CE0B3),
                                contentColor = Color(0xFF0E221B)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("confirm_franchise_purchase_button")
                        ) {
                            Text(
                                text = if (canAfford) {
                                    "Buy ($${"%,d".format(fee)})"
                                } else {
                                    "Need $${"%,d".format(fee)}"
                                },
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}



